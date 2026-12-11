package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.ai.goals.IReactiveGoal;
import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Replaces LightningComboAttackGoal.
 * <p>
 * 1. MARK:   a row of "thunder marks" appears one by one on the ground, from the boss toward where the target is heading.
 * 2. STRIKE: after a short hold, the marks detonate in sequence (domino effect), the last one being a bigger finale.
 *            BLITZ variant: the boss teleports to each mark as it detonates (speed blitz through the row).
 * 3. GAP:    short pause, then the next row is aimed again (a "combo" is 1-3 rows).
 */
public class ThunderDominoGoal extends AbstractCastingAttackGoal implements IReactiveGoal {

    protected static final int FAIL_SAFE_TICKS = 600;
    protected static final double MAX_TRIGGER_DISTANCE = 28.0D;

    protected static final double START_OFFSET = 3.0D;   // first mark distance from the boss
    protected static final double SPACING = 2.5D;        // distance between marks
    protected static final double OVERSHOOT = 3.0D;      // row goes this far past the target
    protected static final double MIN_LENGTH = 9.0D;
    protected static final double MAX_LENGTH = 28.0D;
    protected static final int MAX_NODES = 12;
    protected static final int REVEAL_INTERVAL = 2;      // ticks between marks appearing
    protected static final int GAP_TICKS = 14;
    protected static final double PREDICT_TICKS = 30.0D; // how far ahead the row aims at a moving target
    protected static final double NODE_RADIUS = 2.2D;
    protected static final double FINALE_RADIUS = 5.0D;
    protected static final float NODE_DAMAGE_MUL = 0.75f;
    protected static final float FINALE_DAMAGE_MUL = 1.5f;

    protected enum Stage {IDLE, MARK, STRIKE, GAP, DONE}

    protected enum Variant {DOMINO, BLITZ}

    protected final PathfinderMob holder;
    protected final RandomSource random;
    protected final IntProvider cooldownProvider;
    protected final IntProvider rowCountProvider;
    protected final IntProvider holdProvider;
    protected final FloatProvider damageProvider;
    protected final float blitzChance;
    protected final TargetMotionTracker motion = new TargetMotionTracker();

    protected final List<Vec3> nodes = new ArrayList<>();
    protected final Set<LivingEntity> hitThisRow = new HashSet<>();

    protected LivingEntity target;
    protected Stage stage = Stage.IDLE;
    protected Variant variant = Variant.DOMINO;
    protected Vec3 rowDir = new Vec3(1, 0, 0);
    protected int cooldown;
    protected int rowsLeft;
    protected int stageTick;
    protected int holdTicks;
    protected int revealed;
    protected int nextStrike;
    protected int totalTicks;
    protected int hurtTimes;
    protected boolean canceled;

    /**
     * @param rowCount    how many rows one use of the attack chains (1-3 recommended)
     * @param hold        ticks the finished row stays visible before it detonates (scaled by the phase cast modifier)
     * @param blitzChance chance (0-1) that a use is the teleporting BLITZ variant
     */
    public ThunderDominoGoal(PathfinderMob holder, IntProvider cooldown, IntProvider rowCount, IntProvider hold, FloatProvider damage, float blitzChance) {
        this.holder = holder;
        this.random = holder.getRandom();
        this.cooldownProvider = cooldown;
        this.rowCountProvider = rowCount;
        this.holdProvider = hold;
        this.damageProvider = damage;
        this.blitzChance = blitzChance;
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
        return holder.distanceToSqr(target) <= MAX_TRIGGER_DISTANCE * MAX_TRIGGER_DISTANCE
                && holder.getRandom().nextFloat() < 0.15f;
    }

    @Override
    public boolean canContinueToUse() {
        if (canceled || stage == Stage.DONE || stage == Stage.IDLE) return false;
        return isValidTarget(target) && totalTicks < FAIL_SAFE_TICKS;
    }

    protected static boolean isValidTarget(LivingEntity t) {
        if (t == null || !t.isAlive()) return false;
        return !(t instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    @Override
    public void start() {
        rowsLeft = Math.max(1, rowCountProvider.sample(random));
        variant = random.nextFloat() < blitzChance ? Variant.BLITZ : Variant.DOMINO;
        canceled = false;
        hurtTimes = 0;
        totalTicks = 0;
        motion.reset();
        holder.getNavigation().stop();
        if (holder.level() instanceof ServerLevel level) {
            beginMark(level);
        } else {
            stage = Stage.DONE;
        }
    }

    @Override
    public void tick() {
        totalTicks++;
        if (!(holder.level() instanceof ServerLevel level) || target == null) return;

        motion.sample(target);
        holder.getNavigation().stop();

        switch (stage) {
            case MARK -> tickMark(level);
            case STRIKE -> tickStrike(level);
            case GAP -> tickGap(level);
            default -> {
            }
        }
    }

    /* ------------------------------------------------------------------ MARK */

    protected void beginMark(ServerLevel level) {
        stage = Stage.MARK;
        stageTick = 0;
        revealed = 0;
        nextStrike = 0;
        hitThisRow.clear();
        holdTicks = computeHoldTicks();
        buildRow(level);
        if (nodes.isEmpty()) stage = Stage.DONE; // nothing valid in front of the boss (wall / pit)
    }

    protected int computeHoldTicks() {
        int base = holdProvider.sample(random);
        float modifier = holder instanceof Experiment009BossEntity boss ? boss.getPhase().getCastModifier(target) : 1f;
        return Math.max(10, Math.round(base * modifier));
    }

    protected void buildRow(ServerLevel level) {
        nodes.clear();
        Vec3 from = holder.position();
        Vec3 aim = target.position().add(motion.lead(PREDICT_TICKS, 0.6D, 8.0D));
        Vec3 flat = new Vec3(aim.x - from.x, 0, aim.z - from.z);
        double dist = flat.length();
        if (dist < 0.5D) {
            Vec3 look = holder.getLookAngle();
            flat = new Vec3(look.x, 0, look.z);
            dist = flat.length();
            if (dist < 1.0E-4D) {
                flat = new Vec3(1, 0, 0);
                dist = 1;
            }
        }
        rowDir = flat.scale(1.0D / dist);

        double length = Mth.clamp(dist + OVERSHOOT, MIN_LENGTH, MAX_LENGTH);
        int count = Math.min(MAX_NODES, (int) Math.ceil((length - START_OFFSET) / SPACING));
        double lastY = from.y;
        for (int i = 0; i < count; i++) {
            double d = START_OFFSET + i * SPACING;
            double x = from.x + rowDir.x * d;
            double z = from.z + rowDir.z * d;
            double y = ThunderAttackUtil.findFloorY(level, x, lastY, z);
            if (Double.isNaN(y)) break; // the row stops at walls and pits
            nodes.add(new Vec3(x, y, z));
            lastY = y;
        }
    }

    protected void tickMark(ServerLevel level) {
        holder.setDeltaMovement(0, holder.getDeltaMovement().y, 0);
        holder.getLookControl().setLookAt(target, 180f, 180f);
        if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(true);

        if (revealed < nodes.size() && stageTick % REVEAL_INTERVAL == 0) {
            Vec3 p = nodes.get(revealed);
            float pitch = 0.8f + 0.8f * revealed / Math.max(1, nodes.size() - 1);
            level.playSound(null, p.x, p.y, p.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.8f, pitch);
            revealed++;
        }

        if (holder.tickCount % 2 == 0) {
            for (int i = 0; i < revealed; i++) {
                Vec3 p = nodes.get(i);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.1, p.z, 6, 0.8, 0.05, 0.8, 0.05);
                if (holder.tickCount % 4 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 0.6, p.z, 1, 0.1, 0.4, 0.1, 0.01);
                }
            }
        }

        stageTick++;
        if (revealed >= nodes.size() && stageTick >= nodes.size() * REVEAL_INTERVAL + holdTicks) {
            stage = Stage.STRIKE;
            stageTick = 0;
            nextStrike = 0;
            if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(false);
        }
    }

    /* ---------------------------------------------------------------- STRIKE */

    protected int strikeInterval() {
        if (variant == Variant.BLITZ) return 2;
        if (holder instanceof Experiment009BossEntity boss) {
            return switch (boss.getPhase()) {
                case PHASE1 -> 4;
                case PHASE2 -> 3;
                case PHASE3 -> 2;
            };
        }
        return 3;
    }

    protected void tickStrike(ServerLevel level) {
        if (variant == Variant.DOMINO) {
            holder.setDeltaMovement(0, holder.getDeltaMovement().y, 0);
            holder.getLookControl().setLookAt(target, 180f, 180f);
        }

        if (stageTick % strikeInterval() == 0 && nextStrike < nodes.size()) {
            strikeNode(level, nextStrike);
            nextStrike++;
            if (nextStrike >= nodes.size()) {
                finale(level, nodes.get(nodes.size() - 1));
                rowsLeft--;
                stage = Stage.GAP;
                stageTick = 0;
                return;
            }
        }
        stageTick++;
    }

    protected void strikeNode(ServerLevel level, int index) {
        Vec3 p = nodes.get(index);
        if (variant == Variant.BLITZ) blitzTo(level, index, p);

        ThunderAttackUtil.spawnVisualBolt(level, p, 1.5f);
        level.playSound(null, p.x, p.y, p.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.7f, 1.0f + index * 0.03f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.5, p.z, 25, 0.6, 0.6, 0.6, 0.4);
        hurtAround(level, p, NODE_RADIUS, NODE_DAMAGE_MUL, 1.0D, true);
    }

    /** BLITZ: the boss dashes to the mark that is detonating. The last hop stops just before the finale point. */
    protected void blitzTo(ServerLevel level, int index, Vec3 node) {
        Vec3 from = holder.position();
        Vec3 dest = node;
        if (index == nodes.size() - 1) {
            double y = index > 0 ? nodes.get(index - 1).y : node.y;
            dest = new Vec3(node.x - rowDir.x * 1.5D, y, node.z - rowDir.z * 1.5D);
        }
        for (int s = 0; s <= 6; s++) {
            double t = s / 6.0D;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    Mth.lerp(t, from.x, dest.x), Mth.lerp(t, from.y, dest.y) + 1.0D, Mth.lerp(t, from.z, dest.z),
                    4, 0.2, 0.4, 0.2, 0.05);
        }
        holder.teleportTo(dest.x, dest.y, dest.z);
        holder.setDeltaMovement(Vec3.ZERO);
        float yaw = (float) (Mth.atan2(-rowDir.x, rowDir.z) * (180.0D / Math.PI));
        holder.setYRot(yaw);
        holder.setYHeadRot(yaw);
        holder.setYBodyRot(yaw);
        holder.swing(InteractionHand.MAIN_HAND);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8f, 1.6f);
    }

    protected void finale(ServerLevel level, Vec3 p) {
        ThunderAttackUtil.spawnVisualBolt(level, p.add(0.75, 0, 0.75), 1f);
        ThunderAttackUtil.spawnVisualBolt(level, p.add(0.75, 0, -0.75), 1f);
        ThunderAttackUtil.spawnVisualBolt(level, p.add(-0.75, 0, -0.75), 1f);
        ThunderAttackUtil.spawnVisualBolt(level, p.add(-0.75, 0, 0.75), 1f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.5, p.z, 80, 2.0, 0.5, 2.0, 0.6);
        hurtAround(level, p, FINALE_RADIUS, FINALE_DAMAGE_MUL, 2.5D, false);
    }

    protected void hurtAround(ServerLevel level, Vec3 center, double radius, float damageMul, double knockback, boolean oncePerRow) {
        AABB box = new AABB(center.x - radius, center.y - 1, center.z - radius, center.x + radius, center.y + 4, center.z + radius);
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != holder && e.isAlive() && !e.isSpectator() && (!oncePerRow || !hitThisRow.contains(e)));
        DamageSource source = ThunderAttackUtil.damageSource(holder, level);
        for (LivingEntity e : list) {
            double dx = e.getX() - center.x, dz = e.getZ() - center.z;
            if (dx * dx + dz * dz > radius * radius) continue;
            if (oncePerRow) hitThisRow.add(e);

            boolean blocked = e.isDamageSourceBlocked(source);
            e.hurt(source, damageProvider.sample(random) * damageMul); // hurt anyway so shields take the damage
            ThunderAttackUtil.push(e, center, blocked ? knockback * 0.25D : knockback, 0.25D);
        }
    }

    /* ------------------------------------------------------------------- GAP */

    protected void tickGap(ServerLevel level) {
        holder.setDeltaMovement(0, holder.getDeltaMovement().y, 0);
        holder.getLookControl().setLookAt(target, 180f, 180f);
        stageTick++;
        if (stageTick < GAP_TICKS) return;
        if (rowsLeft > 0) beginMark(level);
        else stage = Stage.DONE;
    }

    @Override
    public void stop() {
        target = null;
        cooldown = cooldownProvider.sample(random);
        rowsLeft = 0;
        stage = Stage.IDLE;
        nodes.clear();
        hitThisRow.clear();
        canceled = false;
        hurtTimes = 0;
        motion.reset();
        if (holder instanceof Experiment009BossEntity boss) boss.setCastingAttack(false);
    }

    /* -------------------------------------------------------------- Reactive */

    /** Hitting the boss while it is still drawing the row (MARK) can cancel it. Later phases are easier to cancel. */
    @Override
    public void onHurt(LivingEntity livingEntity, @NotNull DamageSource pDamageSource, float pDamageAmount) {
        if (stage != Stage.MARK) return;
        hurtTimes++;
        int needed = 4;
        if (holder instanceof Experiment009BossEntity boss) needed = Math.max(2, 4 - boss.getPhase().ordinal());
        if (hurtTimes >= needed) canceled = true;
    }

    @Override
    public void onDamage(LivingEntity livingEntity, @NotNull DamageSource pDamageSource, float amount, boolean willCauseDamage) {
    }

    @Override
    public void onHeal(LivingEntity livingEntity, float amount) {
    }

    @Override
    public boolean isCanceled() {
        return canceled;
    }

    @Override
    public void setCanceledTo(boolean canceled) {
        this.canceled = canceled;
    }
}