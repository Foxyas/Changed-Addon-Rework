package net.foxyas.changedaddon.entity.ai.goals.generic.attacks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Teleports to a flying target and slams it into the ground.
 * <p>
 * It no longer fires when the target merely jumps or falls: the target has to <b>stay</b> in the air for a while
 * ({@link #setMinFlightTicks} for real flight, {@link #setMinHoverTicks} / {@link #setMinHoverHeight} for anything
 * else that hovers clearly above the ground), and the attacker charges for {@code delay} goal ticks first. If the
 * target lands, or stops flying, before the charge ends the attack is cancelled with only a short cooldown.
 */
public class SimpleAntiFlyingAttack extends Goal {

    /** Creative flight, elytra and flying vehicles: how long (game ticks) the target must have been flying. */
    public static final int DEFAULT_MIN_FLIGHT_TICKS = 10;
    /** Anything else that is just in the air: how long (game ticks) it must have been there. A jump lasts ~12. */
    public static final int DEFAULT_MIN_HOVER_TICKS = 25;
    /** ...and how many blocks above the ground it must be. A jump only reaches ~1.25. */
    public static final double DEFAULT_MIN_HOVER_HEIGHT = 3.0D;

    /** Blocks per tick; a target falling faster than this is plummeting, not flying. */
    private static final double PLUMMET_SPEED = -0.6D;
    /** Cooldown cap (ticks) when the charge was cancelled before the slam. */
    private static final int CANCELLED_COOLDOWN = 20;
    private static final int GROUND_SEARCH_LIMIT = 64;

    private final Mob attacker;
    private final int delay;
    private final IntProvider cooldownProvider;
    private final float minRange;
    private final float maxRange;
    private final float damage;
    public int cooldown;

    private int minFlightTicks = DEFAULT_MIN_FLIGHT_TICKS;
    private int minHoverTicks = DEFAULT_MIN_HOVER_TICKS;
    private double minHoverHeight = DEFAULT_MIN_HOVER_HEIGHT;

    @Nullable
    private LivingEntity target;
    /** Charge progress, in goal ticks. */
    private int ticks = 0;
    private boolean done;
    private boolean slammed;

    // --- flight tracking (updated every time the goal is evaluated) ---
    @Nullable
    private LivingEntity trackedTarget;
    private long airborneSince = -1;
    private long lastSampleTime = -1;
    private double lastY;
    private double verticalSpeed;

    private enum Flight {NONE, FLYING, HOVERING}

    public SimpleAntiFlyingAttack(Mob attacker, IntProvider cooldownProvider, float minRange, float maxRange, float damage, int delay) {
        this.attacker = attacker;
        this.cooldownProvider = cooldownProvider;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.damage = damage;
        this.delay = Math.max(1, delay);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Game ticks a flying target (creative flight, elytra, flying vehicle) has to be airborne before it is attacked. */
    public void setMinFlightTicks(int minFlightTicks) {
        this.minFlightTicks = minFlightTicks;
    }

    /** Game ticks a target that is merely in the air has to hover before it is attacked. */
    public void setMinHoverTicks(int minHoverTicks) {
        this.minHoverTicks = minHoverTicks;
    }

    /** Blocks above the ground a target that is merely in the air has to be. */
    public void setMinHoverHeight(double minHoverHeight) {
        this.minHoverHeight = minHoverHeight;
    }

    public Mob getAttacker() {
        return attacker;
    }

    @Nullable
    public LivingEntity getTarget() {
        return target;
    }

    // ==========================================
    // GOAL
    // ==========================================

    @Override
    public boolean canUse() {
        this.target = attacker.getTarget();

        if (target == null || !target.isAlive() || isIgnoredPlayer(target)) {
            resetTracking();
            return false;
        }

        updateTracking(target);
        Flight flight = classify(target);
        if (flight == Flight.NONE) {
            airborneSince = -1; // landed, or it was only a jump
            return false;
        }

        long now = attacker.level().getGameTime();
        if (airborneSince < 0) {
            airborneSince = now;
        }

        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }

        double distance = this.attacker.distanceTo(this.target);
        if (distance < this.minRange || distance > this.maxRange) {
            return false;
        }

        long requiredTicks = flight == Flight.FLYING ? minFlightTicks : minHoverTicks;
        return now - airborneSince >= requiredTicks;
    }

    @Override
    public boolean canContinueToUse() {
        return !done && target != null && target.isAlive() && !isIgnoredPlayer(target) && !target.onGround();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.done = false;
        this.slammed = false;
    }

    @Override
    public void tick() {
        if (target == null) return;

        ticks++;
        updateTracking(target);
        attacker.getNavigation().stop();
        attacker.getLookControl().setLookAt(target, 180f, 180f);

        if (ticks < delay) {
            spawnChargeDust();
            return;
        }

        // Charge finished: it must still be worth it, otherwise the attack is cancelled
        if (attacker.onGround() && classify(target) != Flight.NONE && attacker.distanceTo(target) <= maxRange + 2) {
            slam();
            slammed = true;
        }
        done = true;
    }

    @Override
    public void stop() {
        int sampled = cooldownProvider.sample(this.attacker.getRandom());
        this.cooldown = slammed ? sampled : Math.min(sampled, CANCELLED_COOLDOWN);
        this.ticks = 0;
        this.done = false;
        this.slammed = false;
        this.airborneSince = -1;
    }

    // ==========================================
    // FLIGHT DETECTION
    // ==========================================

    private static boolean isIgnoredPlayer(LivingEntity entity) {
        return entity instanceof Player player && (player.isCreative() || player.isSpectator());
    }

    private void resetTracking() {
        trackedTarget = null;
        airborneSince = -1;
        lastSampleTime = -1;
        verticalSpeed = 0;
    }

    /** Measures the target's own vertical speed (server-side player motion is not reliable). */
    private void updateTracking(LivingEntity current) {
        if (current != trackedTarget) {
            resetTracking();
            trackedTarget = current;
        }

        long now = attacker.level().getGameTime();
        if (lastSampleTime >= 0 && now > lastSampleTime) {
            verticalSpeed = (current.getY() - lastY) / (now - lastSampleTime);
        }
        lastY = current.getY();
        lastSampleTime = now;
    }

    /**
     * FLYING: creative flight, elytra, or riding something that flies.
     * HOVERING: not flying, but clearly floating above the ground (not just jumping, not plummeting).
     */
    private Flight classify(LivingEntity entity) {
        Entity vehicle = entity.getVehicle();
        if (vehicle != null) {
            if (vehicle instanceof FlyingAnimal flyingAnimal && flyingAnimal.isFlying()) {
                return Flight.FLYING;
            }
            if (vehicle instanceof FlyingMob flyingMob && !flyingMob.onGround()) {
                return Flight.FLYING;
            }
            if (vehicle instanceof LivingEntity livingVehicle && livingVehicle.isFallFlying()) {
                return Flight.FLYING;
            }
        }

        if (entity instanceof Player player && player.getAbilities().flying) {
            return Flight.FLYING;
        }

        if (entity.isFallFlying()) {
            return Flight.FLYING;
        }

        if (entity.onGround() || entity.isInWater() || entity.onClimbable()) {
            return Flight.NONE;
        }
        if (verticalSpeed < PLUMMET_SPEED) {
            return Flight.NONE; // just falling
        }
        return isGroundWithin(entity, minHoverHeight) ? Flight.NONE : Flight.HOVERING;
    }

    /** True if there is something solid (or fluid) within {@code height} blocks under the entity. */
    private static boolean isGroundWithin(LivingEntity entity, double height) {
        Level level = entity.level();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(entity.getBlockX(), Mth.floor(entity.getY()), entity.getBlockZ());
        int bottom = Mth.floor(entity.getY() - height);

        for (int y = pos.getY(); y >= bottom; y--) {
            pos.setY(y);
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty() || !state.getFluidState().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // ==========================================
    // ATTACK
    // ==========================================

    private void slam() {
        if (target == null) return;
        attacker.teleportTo(target.getX(), target.getY(), target.getZ());
        attacker.resetFallDistance(); // it just appeared in the air, it must not take fall damage

        if (target instanceof Player player && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }

        target.setDeltaMovement(0, -8, 0);
        target.hasImpulse = true;
        broadcastMotion(target);

        attacker.swing(InteractionHand.MAIN_HAND);
        removeIframesFromTarget();
        if (!target.isBlocking()) {
            target.hurt(this.attacker.level().damageSources().mobAttack(attacker), damage);
        } else {
            target.level().playSound(null, target, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1, 1);
        }
        spawnImpactSoundEffect();
        spawnImpactParticleEffect(target.position());
        removeSlowFalling();
    }

    private void removeIframesFromTarget() {
        target.invulnerableTime = 0;
        target.hurtDuration = 1;
        target.hurtTime = 1;
    }

    private void removeSlowFalling() {
        target.removeEffect(MobEffects.SLOW_FALLING);
        attacker.removeEffect(MobEffects.SLOW_FALLING);
    }

    private static void broadcastMotion(Entity entity) {
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().broadcastAndSend(entity, new ClientboundSetEntityMotionPacket(entity));
        }
    }

    // ==========================================
    // EFFECTS
    // ==========================================

    /** Dust kicked up from the block under the attacker while it charges. */
    private void spawnChargeDust() {
        if (!(attacker.level() instanceof ServerLevel serverLevel)) return;

        BlockState ground = serverLevel.getBlockState(attacker.blockPosition().below());
        if (ground.isAir()) return;
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);

        for (int i = 0; i < 6; i++) {
            double x = attacker.getX() + (attacker.getRandom().nextDouble() - 0.5) * 0.6;
            double z = attacker.getZ() + (attacker.getRandom().nextDouble() - 0.5) * 0.6;

            double motionX = (attacker.getRandom().nextDouble() - 0.5) * 0.1;
            double motionY = attacker.getRandom().nextDouble() * 0.1 + 0.05; // the dust rises a little
            double motionZ = (attacker.getRandom().nextDouble() - 0.5) * 0.1;

            serverLevel.sendParticles(dust, x, attacker.getY(), z, 1, motionX, motionY, motionZ, 0.0);
        }
    }

    private void spawnImpactSoundEffect() {
        if (attacker.level() instanceof ServerLevel) {
            attacker.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 2, 1);
        }
    }

    private void spawnImpactParticleEffect(Vec3 pos) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 3, 0, 0, 0, 0);
            doClawsAttackEffect(attacker);
        }
    }

    /** Visual claw swipe in front of the entity. */
    public void doClawsAttackEffect(LivingEntity livingEntity) {
        if (!(livingEntity.level() instanceof ServerLevel serverLevel)) return;

        double dx = -Mth.sin(livingEntity.getYRot() * Mth.DEG_TO_RAD);
        double dz = Mth.cos(livingEntity.getYRot() * Mth.DEG_TO_RAD);
        for (double heightFactor : new double[]{0.5, 0.6, 0.7}) {
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, livingEntity.getX() + dx, livingEntity.getY(heightFactor), livingEntity.getZ() + dz, 0, dx, 0.0, dz, 0.0);
        }
        serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1f, 0.75f);
    }
}