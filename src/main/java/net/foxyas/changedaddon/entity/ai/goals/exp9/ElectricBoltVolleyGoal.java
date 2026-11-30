package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * "Throw electric bolts at the target".
 * <p>
 * The boss charges for a moment, then fires bolts that fly through the air (simulated by the goal itself, so no
 * new entity type / renderer is needed). Bolts lead a moving target using its real position history, and explode on
 * the first entity or block they touch. Two patterns: SEQUENCE (one after another, each re-aimed) and FAN (all at once).
 * Later phases lead the target more accurately, and phase 3 bolts curve slightly toward the target.
 */
public class ElectricBoltVolleyGoal extends AbstractCastingAttackGoal {

    protected static final int FAIL_SAFE_TICKS = 400;
    protected static final double MIN_DISTANCE = 6.0D;
    protected static final double MAX_DISTANCE = 32.0D;
    protected static final double BOLT_SPEED = 1.1D;      // blocks per tick
    protected static final int BOLT_LIFETIME = 45;
    protected static final double BOLT_HIT_MARGIN = 0.4D;
    protected static final double BLAST_RADIUS = 2.5D;
    protected static final int SEQUENCE_INTERVAL = 6;
    protected static final double FAN_STEP_RAD = Math.toRadians(11);

    protected enum Stage {IDLE, CHARGE, FIRE, WAIT, DONE}

    protected enum Pattern {SEQUENCE, FAN}

    protected static final class Bolt {
        Vec3 pos;
        Vec3 vel;
        int age;

        Bolt(Vec3 pos, Vec3 vel) {
            this.pos = pos;
            this.vel = vel;
        }
    }

    protected final PathfinderMob holder;
    protected final RandomSource random;
    protected final IntProvider cooldownProvider;
    protected final IntProvider boltCountProvider;
    protected final IntProvider chargeProvider;
    protected final FloatProvider damageProvider;
    protected final TargetMotionTracker motion = new TargetMotionTracker();
    protected final List<Bolt> bolts = new ArrayList<>();

    protected LivingEntity target;
    protected Stage stage = Stage.IDLE;
    protected Pattern pattern = Pattern.SEQUENCE;
    protected int cooldown;
    protected int boltsToFire;
    protected int chargeTicks;
    protected int stageTick;
    protected int totalTicks;

    public ElectricBoltVolleyGoal(PathfinderMob holder, IntProvider cooldown, IntProvider boltCount, IntProvider charge, FloatProvider damage) {
        this.holder = holder;
        this.random = holder.getRandom();
        this.cooldownProvider = cooldown;
        this.boltCountProvider = boltCount;
        this.chargeProvider = charge;
        this.damageProvider = damage;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean isInterruptable() {
        return totalTicks >= FAIL_SAFE_TICKS;
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        target = holder.getTarget();
        if (!isValidTarget(target)) return false;
        double dist = holder.distanceTo(target);
        return dist >= MIN_DISTANCE && dist <= MAX_DISTANCE
                && holder.hasLineOfSight(target)
                && holder.getRandom().nextFloat() < 0.2f;
    }

    @Override
    public boolean canContinueToUse() {
        if (stage == Stage.DONE || stage == Stage.IDLE || totalTicks >= FAIL_SAFE_TICKS) return false;
        // once everything is fired, in-flight bolts may finish even if the target died
        if (stage == Stage.CHARGE || stage == Stage.FIRE) return isValidTarget(target);
        return true;
    }

    protected static boolean isValidTarget(LivingEntity t) {
        if (t == null || !t.isAlive()) return false;
        return !(t instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    @Override
    public void start() {
        boltsToFire = Math.max(1, boltCountProvider.sample(random));
        pattern = random.nextFloat() < 0.4f ? Pattern.FAN : Pattern.SEQUENCE;
        float modifier = holder instanceof Experiment009BossEntity boss ? boss.getPhase().getCastModifier(target) : 1f;
        chargeTicks = Math.max(8, Math.round(chargeProvider.sample(random) * modifier));
        stage = Stage.CHARGE;
        stageTick = 0;
        totalTicks = 0;
        bolts.clear();
        motion.reset();
        holder.getNavigation().stop();
        if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(true);
        holder.level().playSound(null, holder.getX(), holder.getY(), holder.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.0f, 1.4f);
    }

    @Override
    public void tick() {
        totalTicks++;
        if (!(holder.level() instanceof ServerLevel level)) return;
        if (target != null) motion.sample(target);

        if (stage == Stage.CHARGE || stage == Stage.FIRE) {
            holder.getNavigation().stop();
            holder.setDeltaMovement(0, holder.getDeltaMovement().y, 0);
            if (target != null) holder.getLookControl().setLookAt(target, 180f, 180f);
        }

        switch (stage) {
            case CHARGE -> tickCharge(level);
            case FIRE -> tickFire(level);
            case WAIT -> {
                if (bolts.isEmpty()) stage = Stage.DONE;
            }
            default -> {
            }
        }
        tickBolts(level);
    }

    /* ---------------------------------------------------------------- stages */

    protected void tickCharge(ServerLevel level) {
        Vec3 m = muzzle();
        if (holder.tickCount % 2 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 6, 0.35, 0.35, 0.35, 0.1);
        }
        stageTick++;
        if (stageTick >= chargeTicks) {
            stage = Stage.FIRE;
            stageTick = 0;
        }
    }

    protected void tickFire(ServerLevel level) {
        if (pattern == Pattern.FAN) {
            for (int i = 0; i < boltsToFire; i++) {
                double offset = (i - (boltsToFire - 1) / 2.0D) * FAN_STEP_RAD;
                fireBolt(level, offset);
            }
            boltsToFire = 0;
        } else if (stageTick % SEQUENCE_INTERVAL == 0) {
            fireBolt(level, Math.toRadians((random.nextDouble() - 0.5D) * 6.0D));
            boltsToFire--;
        }
        stageTick++;
        if (boltsToFire <= 0) {
            stage = Stage.WAIT;
            if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(false);
        }
    }

    /* ----------------------------------------------------------------- bolts */

    protected Vec3 muzzle() {
        return holder.getEyePosition().add(holder.getLookAngle().scale(0.6D)).add(0, -0.3D, 0);
    }

    protected double leadFactor() {
        if (holder instanceof Experiment009BossEntity boss) {
            return switch (boss.getPhase()) {
                case PHASE1 -> 0.5D;
                case PHASE2 -> 0.8D;
                case PHASE3 -> 1.0D;
            };
        }
        return 0.8D;
    }

    protected double homing() {
        if (holder instanceof Experiment009BossEntity boss && boss.getPhase() == Experiment009BossEntity.Exp9Phase.PHASE3) {
            return 0.04D;
        }
        return 0.0D;
    }

    protected void fireBolt(ServerLevel level, double yawOffset) {
        if (target == null) return;
        Vec3 origin = muzzle();
        Vec3 center = target.getBoundingBox().getCenter();
        double flightTicks = origin.distanceTo(center) / BOLT_SPEED;
        Vec3 aim = center.add(motion.lead(flightTicks, leadFactor(), 12.0D));

        Vec3 dir = aim.subtract(origin).normalize();
        double cos = Math.cos(yawOffset), sin = Math.sin(yawOffset);
        dir = new Vec3(dir.x * cos - dir.z * sin, dir.y, dir.x * sin + dir.z * cos).normalize();

        bolts.add(new Bolt(origin, dir.scale(BOLT_SPEED)));
        holder.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 0.6f, 1.6f);
    }

    protected boolean canHit(LivingEntity e) {
        return e != holder && e.isAlive() && !e.isSpectator();
    }

    protected void tickBolts(ServerLevel level) {
        double homing = homing();
        Iterator<Bolt> it = bolts.iterator();
        while (it.hasNext()) {
            Bolt b = it.next();
            b.age++;

            if (homing > 0 && isValidTarget(target)) {
                Vec3 want = target.getBoundingBox().getCenter().subtract(b.pos).normalize().scale(BOLT_SPEED);
                b.vel = b.vel.scale(1 - homing).add(want.scale(homing)).normalize().scale(BOLT_SPEED);
            }

            Vec3 from = b.pos;
            Vec3 to = from.add(b.vel);
            BlockHitResult blockHit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, holder));
            boolean hitBlock = blockHit.getType() != HitResult.Type.MISS;
            Vec3 end = hitBlock ? blockHit.getLocation() : to;

            boolean hitEntity = false;
            double best = Double.MAX_VALUE;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(0.6D), this::canHit)) {
                Optional<Vec3> clip = e.getBoundingBox().inflate(BOLT_HIT_MARGIN).clip(from, end);
                if (clip.isPresent()) {
                    double d = from.distanceToSqr(clip.get());
                    if (d < best) {
                        best = d;
                        end = clip.get();
                        hitEntity = true;
                    }
                }
            }

            if (hitEntity || hitBlock) {
                detonate(level, end);
                it.remove();
            } else if (b.age >= BOLT_LIFETIME) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 8, 0.2, 0.2, 0.2, 0.1);
                it.remove();
            } else {
                b.pos = to;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 3, 0.05, 0.05, 0.05, 0.02);
                if (b.age % 2 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    protected void detonate(ServerLevel level, Vec3 p) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 30, 0.5, 0.5, 0.5, 0.4);
        level.playSound(null, p.x, p.y, p.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.6f, 1.6f);
        if (random.nextFloat() < 0.25f) ThunderAttackUtil.spawnVisualBolt(level, p, 0.6f);

        DamageSource source = ThunderAttackUtil.damageSource(holder, level);
        AABB box = new AABB(p.x - BLAST_RADIUS, p.y - BLAST_RADIUS, p.z - BLAST_RADIUS, p.x + BLAST_RADIUS, p.y + BLAST_RADIUS, p.z + BLAST_RADIUS);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, this::canHit)) {
            if (e.getBoundingBox().getCenter().distanceToSqr(p) > BLAST_RADIUS * BLAST_RADIUS) continue;
            boolean blocked = e.isDamageSourceBlocked(source);
            e.hurt(source, damageProvider.sample(random));
            ThunderAttackUtil.push(e, p, blocked ? 0.3D : 1.0D, 0.2D);
        }
    }

    @Override
    public void stop() {
        target = null;
        cooldown = cooldownProvider.sample(random);
        stage = Stage.IDLE;
        bolts.clear();
        boltsToFire = 0;
        motion.reset();
        if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(false);
    }
}