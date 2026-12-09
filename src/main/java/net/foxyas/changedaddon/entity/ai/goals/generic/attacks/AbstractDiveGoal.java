package net.foxyas.changedaddon.entity.ai.goals.generic.attacks;

import net.foxyas.changedaddon.entity.ai.goals.IAbilityGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Reusable "jump up, then dive onto the target" attack for any {@link PathfinderMob}.
 *
 * <pre>
 * WIND_UP  -> the mob stands still and charges (short telegraph)
 * ASCEND   -> boosted into the air, breaking any block above/around it
 * DIVE     -> aimed at the target, breaking blocks on the way and carrying ("grabbing") the target down with it
 * </pre>
 * <p>
 * Subclasses only have to implement {@link #onLand(boolean)}; every other step has a hook ({@code onWindUp*},
 * {@code onAscend*}, {@code onDive*}, {@link #onLongDiveLand()}, {@link #onFailSafeDive()}, ...) that can be overridden.
 * <p>
 * Secret: if a dive takes too long ({@link #setLongDiveTicks}) but the mob STILL ends up touching the ground, the ground
 * breaks in a crater ({@link #onLongDiveLand()}).
 */
public abstract class AbstractDiveGoal extends Goal implements IAbilityGoal {

    public static final int DEFAULT_WIND_UP_TICKS = 12;
    public static final int DEFAULT_LONG_DIVE_TICKS = 60;
    public static final int DEFAULT_FAIL_SAFE_DIVE_TICKS = 120;

    private static final int ASCEND_TIMEOUT_TICKS = 60;
    /** Ticks after the ascent starts during which touching the ground does not end the goal. */
    private static final int ASCEND_GRACE_TICKS = 3;
    /** After the fail-safe the mob stops being steered; it gets this many more ticks to land by itself. */
    private static final int FAIL_SAFE_GRACE_TICKS = 100;
    private static final int MAX_BLOCKS_PER_TICK = 40;
    private static final int MAX_CRATER_BLOCKS = 300;
    /** The dive only digs down to a target that is at least this many blocks below the mob's start, and close enough. */
    private static final double MIN_DIG_DEPTH = 4.0D;
    private static final double MAX_DIG_DISTANCE = 12.0D;

    protected final PathfinderMob mob;
    protected final IntProvider cooldownProvider;
    protected final double ascendBoost;   // initial upwards impulse
    protected final double ascendHoldY;   // height above the start ground at which the dive begins
    protected final double diveSpeedXZ;   // sideways speed while diving
    protected final double diveSpeedY;    // downwards speed while diving

    public int cooldown = 0;

    // --- settings (see the setters) ---
    protected int windUpTicks = DEFAULT_WIND_UP_TICKS;
    protected int longDiveTicks = DEFAULT_LONG_DIVE_TICKS;
    protected int failSafeDiveTicks = DEFAULT_FAIL_SAFE_DIVE_TICKS;
    protected boolean breakBlocks = true;
    protected float maxBreakHardness = 10.0f; // stone 1.5, iron block 5, obsidian 50 (not broken)
    protected int craterRadius = 3;
    protected int craterDepth = 2;
    protected double grabRadius = 1.5D;
    protected double gripStrength = 0.15D;

    // --- runtime state ---
    @Nullable
    protected DivePhase phase;
    protected int phaseTicks;
    protected int diveTicks;
    protected boolean failSafeTriggered;
    protected BlockPos startGroundPos = BlockPos.ZERO;
    protected Vec3 diveVelocity = Vec3.ZERO;
    /** Blocks whose top is at or below this height are never broken while diving (so the landing floor survives). */
    protected double diveFloorY;

    public enum DivePhase {WIND_UP, ASCEND, DIVE}

    protected AbstractDiveGoal(PathfinderMob mob, IntProvider cooldownProvider, double ascendBoost, double ascendHoldY, double diveSpeedXZ, double diveSpeedY) {
        this.mob = mob;
        this.cooldownProvider = cooldownProvider;
        this.ascendBoost = ascendBoost;
        this.ascendHoldY = ascendHoldY;
        this.diveSpeedXZ = diveSpeedXZ;
        this.diveSpeedY = diveSpeedY;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    // ==========================================
    // SETTINGS
    // ==========================================

    /** Ticks the mob charges before taking off (0 = no wind-up). */
    public void setWindUpTicks(int windUpTicks) {
        this.windUpTicks = Math.max(0, windUpTicks);
    }

    /** A dive lasting at least this long that still lands on the ground triggers {@link #onLongDiveLand()}. */
    public void setLongDiveTicks(int longDiveTicks) {
        this.longDiveTicks = longDiveTicks;
    }

    /** After this many dive ticks the mob stops being steered and {@link #onFailSafeDive()} is used if it never lands. */
    public void setFailSafeDiveTicks(int failSafeDiveTicks) {
        this.failSafeDiveTicks = failSafeDiveTicks;
    }

    /** Whether the mob breaks blocks while ascending / diving (always off when the mobGriefing gamerule is off). */
    public void setBreakBlocks(boolean breakBlocks) {
        this.breakBlocks = breakBlocks;
    }

    public void setMaxBreakHardness(float maxBreakHardness) {
        this.maxBreakHardness = maxBreakHardness;
    }

    public void setCrater(int radius, int depth) {
        this.craterRadius = radius;
        this.craterDepth = depth;
    }

    /** How far around the mob (blocks) an entity can be to get grabbed during the dive, and how hard it is pulled to the mob. */
    public void setGrab(double radius, double gripStrength) {
        this.grabRadius = radius;
        this.gripStrength = gripStrength;
    }

    public boolean isWindingUp() {
        return phase == DivePhase.WIND_UP;
    }

    public boolean isAscending() {
        return phase == DivePhase.ASCEND;
    }

    public boolean isDiving() {
        return phase == DivePhase.DIVE;
    }

    @Nullable
    public DivePhase getDivePhase() {
        return phase;
    }

    // ==========================================
    // HOOKS
    // ==========================================

    /** Called when the wind-up starts (default: a whoosh). */
    protected void onWindUpStart() {
        mob.playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.0F, 0.8F);
    }

    /** Called every wind-up tick (default: a ring of dust closing in on the mob's feet). */
    protected void onWindUpTick(int tick) {
        if (!(mob.level() instanceof ServerLevel level) || tick % 2 != 0) return;

        float progress = windUpTicks <= 0 ? 1f : Mth.clamp(tick / (float) windUpTicks, 0f, 1f);
        double radius = Mth.lerp(progress, 2.0f, 0.5f);
        for (int i = 0; i < 6; i++) {
            double angle = i * (Math.PI / 3.0D) + progress * Math.PI;
            level.sendParticles(ParticleTypes.CLOUD, mob.getX() + Math.cos(angle) * radius, mob.getY() + 0.1D, mob.getZ() + Math.sin(angle) * radius, 1, 0, 0.05D, 0, 0.02D);
        }
    }

    /** Called when the mob takes off. */
    protected void onAscendStart() {
    }

    protected void onAscendTick() {
    }

    /** Called when the dive begins ({@link #diveVelocity} is already set). */
    protected void onDiveStart() {
        mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 2.0F);
    }

    /**
     * Called every dive tick.
     *
     * @param velocity the velocity the mob is diving with (straight down when there is no target anymore).
     */
    protected void onDiveTick(int diveTicks, Vec3 velocity) {
    }

    /**
     * The mob touched the ground after diving. Always called before {@link #onLongDiveLand()}.
     *
     * @param slowDive true when the dive lasted at least {@link #longDiveTicks}.
     */
    protected abstract void onLand(boolean slowDive);

    /** Secret: the dive took too long but the mob still hit the ground. Default: the ground breaks in a crater. */
    protected void onLongDiveLand() {
        breakGroundCrater(mob.blockPosition(), craterRadius, craterDepth);
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 0.7F);
    }

    /** The dive hit its time limit and the mob never landed (not even in the grace period). */
    protected void onFailSafeDive() {
    }

    /** The goal ended mid-dive for another reason (the mob died, was removed, ...). */
    protected void onDiveInterrupted() {
    }

    /** Always called last when the goal ends, whatever the reason. Good place to reset animation flags. */
    protected void onDiveStopped() {
    }

    /** Which entities are grabbed and carried down during the dive. Default: only the current target. */
    protected boolean canGrab(LivingEntity entity) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        return entity == mob.getTarget();
    }

    protected void onGrab(LivingEntity entity) {
    }

    /** Extra cooldown ticks drained each time {@link #canUse()} is checked while on cooldown. */
    protected int extraCooldownDrain(@Nullable LivingEntity target) {
        return 0;
    }

    /** Lets the goal start even though the mob is not on the ground, while its gravity is disabled. */
    protected boolean canStartWhileFloating(@Nullable LivingEntity target) {
        return false;
    }

    // ==========================================
    // GOAL
    // ==========================================

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean canUse() {
        if (mob.isInWater()) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        if (cooldown > 0) {
            cooldown--;
            cooldown -= extraCooldownDrain(target);
            return false;
        }

        if (mob.isNoGravity() && canStartWhileFloating(target)) {
            return true;
        }

        return target != null && target.isAlive() && isValidToStart();
    }

    protected boolean isValidToStart() {
        if (mob.isEyeInFluid(FluidTags.LAVA) || mob.getFluidHeight(FluidTags.LAVA) > mob.getFluidJumpThreshold() * 0.8f) {
            return true;
        }

        return mob.onGround();
    }

    @Override
    public boolean canContinueToUse() {
        if (phase == null || !mob.isAlive()) {
            return false;
        }

        return switch (phase) {
            case WIND_UP -> true;
            case ASCEND -> phaseTicks <= ASCEND_GRACE_TICKS || !mob.onGround();
            case DIVE -> diveTicks < failSafeDiveTicks + FAIL_SAFE_GRACE_TICKS && !(diveTicks > 0 && mob.onGround());
        };
    }

    @Override
    public void start() {
        this.phase = DivePhase.WIND_UP;
        this.phaseTicks = 0;
        this.diveTicks = 0;
        this.failSafeTriggered = false;
        this.diveVelocity = Vec3.ZERO;
        this.startGroundPos = mob.blockPosition();

        mob.getNavigation().stop();
        onWindUpStart();
    }

    @Override
    public void tick() {
        if (phase == null) return;

        LivingEntity target = mob.getTarget();
        if (target != null) {
            mob.getLookControl().setLookAt(target, 180f, 180f);
            mob.setYBodyRot(mob.yHeadRot);
        }

        switch (phase) {
            case WIND_UP -> tickWindUp();
            case ASCEND -> tickAscend(target);
            case DIVE -> tickDive(target);
        }
    }

    // ---------- WIND UP ----------

    private void tickWindUp() {
        phaseTicks++;
        mob.getNavigation().stop();
        Vec3 motion = mob.getDeltaMovement();
        mob.setDeltaMovement(0, Math.min(motion.y, 0), 0); // stand still, gravity still works
        onWindUpTick(phaseTicks);

        if (phaseTicks >= windUpTicks) {
            beginAscend();
        }
    }

    // ---------- ASCEND ----------

    private void beginAscend() {
        this.phase = DivePhase.ASCEND;
        this.phaseTicks = 0;

        // upwards impulse with a slight drift towards the target
        LivingEntity target = mob.getTarget();
        Vec3 dir = (target != null ? mob.position().vectorTo(target.position()).normalize() : Vec3.ZERO);
        mob.setDeltaMovement(mob.getDeltaMovement().add(dir.x * 0.2, ascendBoost, dir.z * 0.2));

        // hover a little while rising
        mob.setNoGravity(true);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
        mob.getNavigation().stop();
        onAscendStart();
    }

    private void tickAscend(@Nullable LivingEntity target) {
        phaseTicks++;
        breakBlocksWhileAscending();
        onAscendTick();

        boolean highEnough = mob.getY() >= (startGroundPos.getY() + ascendHoldY);
        boolean timeout = phaseTicks > ASCEND_TIMEOUT_TICKS; // fail-safe
        if (highEnough || timeout) {
            beginDive(target);
        } else {
            // soft hover (do not rise forever)
            Vec3 motion = mob.getDeltaMovement();
            if (motion.y > 0.6) mob.setDeltaMovement(motion.x, 0.6, motion.z);
        }
    }

    // ---------- DIVE ----------

    private void beginDive(@Nullable LivingEntity target) {
        this.phase = DivePhase.DIVE;
        this.phaseTicks = 0;
        this.diveTicks = 0;

        // gravity back on so collisions and onGround behave
        mob.setNoGravity(false);

        // towards the target, but pulled strongly downwards
        Vec3 lateral = Vec3.ZERO;
        if (target != null) {
            Vec3 toTarget = mob.position().vectorTo(target.position());
            lateral = new Vec3(toTarget.x, 0, toTarget.z).normalize().scale(diveSpeedXZ);
        }
        this.diveVelocity = new Vec3(lateral.x, -Math.abs(diveSpeedY), lateral.z);
        this.diveFloorY = computeDiveFloorY(target);

        mob.setDeltaMovement(diveVelocity);
        onDiveStart();
    }

    /**
     * The landing floor that must survive the dive. It is the ground the mob took off from, so a far target that is only
     * a bit lower never makes the dive dig a hole. Only a target clearly below and close by lets the dive dig down to it.
     */
    private double computeDiveFloorY(@Nullable LivingEntity target) {
        double startY = startGroundPos.getY();
        if (target == null) return startY;

        double targetFeetY = target.getBoundingBox().minY;
        double horizontal = Math.sqrt((target.getX() - mob.getX()) * (target.getX() - mob.getX()) + (target.getZ() - mob.getZ()) * (target.getZ() - mob.getZ()));
        boolean digDown = targetFeetY < startY - MIN_DIG_DEPTH && horizontal <= MAX_DIG_DISTANCE;
        return digDown ? targetFeetY : startY;
    }

    private void tickDive(@Nullable LivingEntity target) {
        diveTicks++;
        if (diveTicks >= failSafeDiveTicks) {
            failSafeTriggered = true;
        }

        // no target anymore: just fall straight down
        Vec3 velocity = target != null ? diveVelocity : new Vec3(0, diveVelocity.y, 0);

        // after the fail-safe the mob is no longer steered, gravity brings it down
        if (!failSafeTriggered) {
            mob.setDeltaMovement(velocity);
            breakBlocksWhileDiving(velocity);
            grabEntities(velocity);

            Vec3 lookAt = mob.position().add(velocity);
            mob.getLookControl().setLookAt(lookAt.x, lookAt.y, lookAt.z, 90f, 90f);
            mob.setYBodyRot(mob.getYRot());
        }

        onDiveTick(diveTicks, velocity);
    }

    @Override
    public void stop() {
        boolean dived = phase == DivePhase.DIVE;
        boolean landed = dived && mob.onGround();
        boolean slowDive = diveTicks >= longDiveTicks;
        boolean failSafe = failSafeTriggered;

        mob.setNoGravity(false);
        mob.removeEffect(MobEffects.SLOW_FALLING);
        phase = null;
        cooldown = cooldownProvider.sample(mob.getRandom());

        if (dived && mob.level() instanceof ServerLevel) {
            if (landed) {
                onLand(slowDive);
                if (slowDive) {
                    onLongDiveLand();
                }
            } else if (failSafe) {
                onFailSafeDive();
            } else {
                onDiveInterrupted();
            }
        }
        onDiveStopped();

        phaseTicks = 0;
        diveTicks = 0;
        failSafeTriggered = false;
    }

    // ==========================================
    // BLOCK BREAKING
    // ==========================================

    /** Ascending: breaks everything inside the body and above the head (the floor is skipped). */
    protected void breakBlocksWhileAscending() {
        if (!breakBlocks) return;

        AABB bb = mob.getBoundingBox();
        double reach = Math.max(0.5D, mob.getDeltaMovement().y);
        AABB area = new AABB(bb.minX, bb.minY + 0.1D, bb.minZ, bb.maxX, bb.maxY, bb.maxZ)
                .expandTowards(0, reach, 0)
                .inflate(0.1D, 0, 0.1D);
        breakBlocksIn(area, Double.NEGATIVE_INFINITY);
    }

    /** Diving: breaks everything on the way, except the landing floor ({@link #diveFloorY}). */
    protected void breakBlocksWhileDiving(Vec3 velocity) {
        if (!breakBlocks) return;

        AABB area = mob.getBoundingBox()
                .expandTowards(velocity.x, velocity.y, velocity.z)
                .inflate(0.1D, 0, 0.1D);
        breakBlocksIn(area, diveFloorY);
    }

    /**
     * Breaks every breakable block in the area. Respects the mobGriefing gamerule, {@link #maxBreakHardness} and a
     * per-tick cap.
     *
     * @param preserveTopAtOrBelow blocks whose top face is at or below this height are skipped.
     * @return how many blocks were broken.
     */
    protected int breakBlocksIn(AABB area, double preserveTopAtOrBelow) {
        Level level = mob.level();
        if (level.isClientSide() || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return 0;

        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(area.minX), Mth.floor(area.minY), Mth.floor(area.minZ),
                Mth.floor(area.maxX), Mth.floor(area.maxY), Mth.floor(area.maxZ))) {
            if (broken >= MAX_BLOCKS_PER_TICK) break;
            if (pos.getY() + 1 <= preserveTopAtOrBelow + 0.05D) continue;
            if (!canBreakBlock(level, pos)) continue;

            if (level.destroyBlock(pos.immutable(), false, mob)) {
                broken++;
            }
        }
        return broken;
    }

    protected boolean canBreakBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        // Air, water, grass, etc. have no collision, nothing to break
        if (state.isAir() || state.getCollisionShape(level, pos).isEmpty()) return false;

        float hardness = state.getDestroySpeed(level, pos);
        return !(hardness < 0 || hardness > maxBreakHardness || state.is(BlockTags.WITHER_IMMUNE));
    }

    /**
     * Breaks a bowl-shaped crater in the ground under {@code center} (deepest in the middle).
     *
     * @return how many blocks were broken.
     */
    protected int breakGroundCrater(BlockPos center, int radius, int depth) {
        Level level = mob.level();
        if (level.isClientSide() || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return 0;

        mob.resetFallDistance(); // it is about to drop into its own crater
        int broken = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius) continue;

                int columnDepth = Math.max(1, Math.round(depth * (1f - (float) (distance / (radius + 1)))));
                for (int dy = 1; dy <= columnDepth; dy++) {
                    if (broken >= MAX_CRATER_BLOCKS) return broken;

                    BlockPos pos = center.offset(dx, -dy, dz);
                    if (!canBreakBlock(level, pos)) continue;
                    if (level.destroyBlock(pos, false, mob)) {
                        broken++;
                    }
                }
            }
        }
        return broken;
    }

    // ==========================================
    // GRAB
    // ==========================================

    /** Every grabbed entity is dragged along with the dive velocity and held close to the mob. */
    protected void grabEntities(Vec3 velocity) {
        AABB area = mob.getBoundingBox().inflate(grabRadius);
        for (LivingEntity entity : mob.level().getEntitiesOfClass(LivingEntity.class, area, EntitySelector.NO_SPECTATORS.and(Entity::isPickable))) {
            if (entity == mob || !canGrab(entity)) continue;

            Vec3 pull = mob.position().subtract(entity.position()).multiply(1, 0, 1).scale(gripStrength);
            entity.setDeltaMovement(velocity.add(pull));
            entity.hasImpulse = true;
            syncMotion(entity);
            onGrab(entity);
        }
    }

    /** Players move client-side, so their new motion has to be sent to them. */
    protected static void syncMotion(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer.getId(), serverPlayer.getDeltaMovement()));
        }
    }
}