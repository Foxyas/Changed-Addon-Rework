package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A sustained thunderstorm instead of one instant burst.
 * <p>
 * While the goal is running the boss queues <b>one strike at a time</b>. Every strike is telegraphed with a
 * shrinking ring of sparks on the ground and only hits after {@link #TELEGRAPH_TICKS}, so players can read and dodge it.
 * The storm builds up: strikes start slow and scattered around the target, then get faster and more focused on
 * where the target is running to.
 */
public class ThunderStormGoal extends Goal {

    /** Ticks between the warning appearing and the bolt landing. */
    protected static final int TELEGRAPH_TICKS = 14;
    /** Hard cap on warnings alive at the same time. */
    protected static final int MAX_PENDING_STRIKES = 12;

    /** Ticks between strikes at the start / at the end of the storm. */
    protected static final float START_INTERVAL = 10f;
    protected static final float END_INTERVAL = 3f;
    /** Chance that a strike is aimed at the target's predicted position at the start / at the end of the storm. */
    protected static final float START_AIMED_CHANCE = 0.3f;
    protected static final float END_AIMED_CHANCE = 0.7f;
    /** Max distance (blocks) the aim is allowed to lead a moving target. */
    protected static final double MAX_LEAD = 6.0D;

    public final Experiment009BossEntity boss;

    protected final IntProvider cooldownProvider;
    protected final IntProvider durationProvider;
    public int cooldown = 0;

    protected final List<PendingStrike> pendingStrikes = new ArrayList<>();
    protected int duration;
    protected int elapsed;
    protected int nextStrikeIn;
    @Nullable
    protected Vec3 lastTargetPos;
    protected Vec3 targetVelocity = Vec3.ZERO;

    public ThunderStormGoal(Experiment009BossEntity boss, IntProvider cooldownProvider) {
        this(boss, cooldownProvider, UniformInt.of(80, 140));
    }

    /**
     * @param cooldownProvider ticks to wait after a storm before the next one can start.
     * @param durationProvider how long (in ticks) the boss keeps calling strikes.
     */
    public ThunderStormGoal(Experiment009BossEntity boss, IntProvider cooldownProvider, IntProvider durationProvider) {
        super();
        this.boss = boss;
        this.cooldownProvider = cooldownProvider;
        this.durationProvider = durationProvider;
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }

        if (!boss.getCombatTracker().takingDamage) {
            return boss.getRandom().nextFloat() <= 0.05f;
        }

        LivingEntity target = this.getTarget();
        if (target != null) {
            double distance = this.boss.distanceTo(target);
            return distance <= 6;
        }
        return boss.getRandom().nextFloat() >= 0.6f;
    }

    @Override
    public boolean canContinueToUse() {
        return boss.isAlive() && (elapsed < duration || !pendingStrikes.isEmpty());
    }

    /** Strikes are timed in single ticks, so the goal must not be skipped by the every-other-tick passive selector. */
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public LivingEntity getTarget() {
        return this.boss.getTarget();
    }

    @Override
    public void start() {
        this.duration = durationProvider.sample(boss.getRandom());
        this.elapsed = 0;
        this.nextStrikeIn = 0; // first strike right away
        this.pendingStrikes.clear();
        this.lastTargetPos = null;
        this.targetVelocity = Vec3.ZERO;
    }

    @Override
    public void tick() {
        if (!(boss.level instanceof ServerLevel serverLevel)) return;

        elapsed++;
        trackTarget();
        tickPendingStrikes(serverLevel);

        if (elapsed < duration && nextStrikeIn-- <= 0) {
            queueStrike(serverLevel);
            nextStrikeIn = currentInterval();
        }
    }

    @Override
    public void stop() {
        super.stop();
        pendingStrikes.clear();
        lastTargetPos = null;
        targetVelocity = Vec3.ZERO;
        cooldown = cooldownProvider.sample(this.boss.getRandom());
    }

    // ==========================================
    // STRIKE LOGIC
    // ==========================================

    protected float progress() {
        return duration <= 0 ? 1f : Mth.clamp(elapsed / (float) duration, 0f, 1f);
    }

    /** Ticks until the next strike: speeds up as the storm builds, and is slower when there is nobody to aim at. */
    protected int currentInterval() {
        float interval = Mth.lerp(progress(), START_INTERVAL, END_INTERVAL);
        if (getTarget() == null) interval *= 2f;
        return Math.max(2, Math.round(interval) + boss.getRandom().nextInt(2));
    }

    protected void queueStrike(ServerLevel level) {
        if (pendingStrikes.size() >= MAX_PENDING_STRIKES) return;

        RandomSource random = boss.getRandom();
        LivingEntity target = getTarget();
        Vec3 aim;
        double referenceY;

        if (target != null && target.isAlive()) {
            referenceY = target.getY();
            if (random.nextFloat() < Mth.lerp(progress(), START_AIMED_CHANCE, END_AIMED_CHANCE)) {
                aim = predictedPosition(target);
            } else {
                aim = target.position().add(randomRing(random, 4.0D, 7.0D));
            }
        } else {
            referenceY = boss.getY();
            aim = boss.position().add(randomRing(random, 4.0D, 18.0D));
        }

        BlockPos ground = findGround(level, aim.x, referenceY, aim.z);
        if (ground == null) return;

        pendingStrikes.add(new PendingStrike(ground, TELEGRAPH_TICKS));
        level.playSound(null, ground, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 0.4f, 1.8f);
    }

    protected void tickPendingStrikes(ServerLevel level) {
        Iterator<PendingStrike> iterator = pendingStrikes.iterator();
        while (iterator.hasNext()) {
            PendingStrike strike = iterator.next();
            strike.ticksLeft--;

            if (strike.ticksLeft <= 0) {
                boss.spawnThunderBolt(Vec3.atCenterOf(strike.pos), 1, 1, false, false);
                iterator.remove();
            } else if (strike.ticksLeft % 2 == 0) {
                drawWarning(level, strike);
            }
        }
    }

    /** A ring of sparks that spins and closes in on the impact point. */
    protected void drawWarning(ServerLevel level, PendingStrike strike) {
        float done = 1f - strike.ticksLeft / (float) TELEGRAPH_TICKS;
        double radius = Mth.lerp(done, 2.5f, 0.6f);
        double spin = done * Math.PI;
        double x = strike.pos.getX() + 0.5D;
        double y = strike.pos.getY() + 0.1D;
        double z = strike.pos.getZ() + 0.5D;

        for (int i = 0; i < 8; i++) {
            double angle = spin + i * (Math.PI / 4.0D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 1, 0.1, 0.1, 0.1, 0.02);
    }

    // ==========================================
    // TARGETING HELPERS
    // ==========================================

    /** The server-side delta movement of players is unreliable, so the target's speed is measured from its positions. */
    protected void trackTarget() {
        LivingEntity target = getTarget();
        if (target == null) {
            lastTargetPos = null;
            targetVelocity = Vec3.ZERO;
            return;
        }

        Vec3 now = target.position();
        if (lastTargetPos != null) {
            targetVelocity = targetVelocity.scale(0.5D).add(now.subtract(lastTargetPos).scale(0.5D));
        }
        lastTargetPos = now;
    }

    /** Where the target will be when the bolt lands, if it keeps moving the way it is now. */
    protected Vec3 predictedPosition(LivingEntity target) {
        Vec3 lead = new Vec3(targetVelocity.x, 0, targetVelocity.z).scale(TELEGRAPH_TICKS);
        double length = lead.length();
        if (length > MAX_LEAD) lead = lead.scale(MAX_LEAD / length);
        return target.position().add(lead);
    }

    protected static Vec3 randomRing(RandomSource random, double minDistance, double maxDistance) {
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);
        return new Vec3(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
    }

    /**
     * Finds the block position just above the ground at (x, z), searching around the reference height so strikes
     * also work in caves and indoors. Returns null if there is no ground within range.
     */
    @Nullable
    protected static BlockPos findGround(ServerLevel level, double x, double referenceY, double z) {
        MutableBlockPos pos = new MutableBlockPos(Mth.floor(x), Mth.floor(referenceY) + 3, Mth.floor(z));

        // Started inside solid blocks: move up until there is room.
        for (int i = 0; i < 4 && !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty(); i++) {
            pos.move(Direction.UP);
        }

        for (int i = 0; i < 16; i++) {
            BlockPos below = pos.below();
            if (level.isOutsideBuildHeight(below)) return null;

            BlockState state = level.getBlockState(below);
            if (!state.getCollisionShape(level, below).isEmpty() || !state.getFluidState().isEmpty()) {
                return pos.immutable();
            }
            pos.move(Direction.DOWN);
        }
        return null;
    }

    protected static final class PendingStrike {
        protected final BlockPos pos;
        protected int ticksLeft;

        protected PendingStrike(BlockPos pos, int ticksLeft) {
            this.pos = pos;
            this.ticksLeft = ticksLeft;
        }
    }
}