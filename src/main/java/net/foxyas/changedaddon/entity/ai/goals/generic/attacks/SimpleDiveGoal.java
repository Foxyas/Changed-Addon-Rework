package net.foxyas.changedaddon.entity.ai.goals.generic.attacks;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The plain dive, ready to use on any {@link PathfinderMob}: wind-up, jump, dive (breaking blocks and carrying the
 * target down) and a shockwave that pushes everything nearby away on landing. If the dive takes too long but still
 * lands, the ground breaks.
 * <p>
 * <pre>{@code
 * this.goalSelector.addGoal(2, new SimpleDiveGoal(this, UniformInt.of(200, 300)));
 * }</pre>
 */
public class SimpleDiveGoal extends AbstractDiveGoal {

    private float landingDamage = 0f;
    private double shockwaveRadius = 6.0D;
    private double shockwaveStrength = 1.2D;

    public SimpleDiveGoal(PathfinderMob mob, IntProvider cooldownProvider) {
        this(mob, cooldownProvider, 0.9D, 6.0D, 0.8D, 1.5D);
    }

    public SimpleDiveGoal(PathfinderMob mob, IntProvider cooldownProvider, double ascendBoost, double ascendHoldY, double diveSpeedXZ, double diveSpeedY) {
        super(mob, cooldownProvider, ascendBoost, ascendHoldY, diveSpeedXZ, diveSpeedY);
    }

    /** Damage dealt to everything in the shockwave (0 = only pushes). */
    public void setLandingDamage(float landingDamage) {
        this.landingDamage = landingDamage;
    }

    public void setShockwave(double radius, double strength) {
        this.shockwaveRadius = radius;
        this.shockwaveStrength = strength;
    }

    @Override
    protected void onLand(boolean slowDive) {
        if (!(mob.level() instanceof ServerLevel level)) return;

        level.playSound(null, mob.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.6F);
        level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY() + 0.2D, mob.getZ(), 40, 1.5D, 0.1D, 1.5D, 0.15D);

        AABB area = mob.getBoundingBox().inflate(shockwaveRadius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != mob)) {
            double distance = Math.max(0.1D, entity.distanceTo(mob));
            if (distance > shockwaveRadius) continue;

            if (landingDamage > 0) {
                entity.hurt(level.damageSources().mobAttack(mob), landingDamage);
            }

            double force = shockwaveStrength * (1.0D - distance / shockwaveRadius);
            Vec3 push = entity.position().subtract(mob.position()).multiply(1, 0, 1).normalize().scale(force).add(0, 0.3D * force, 0);
            entity.push(push.x, push.y, push.z);
            entity.hasImpulse = true;
            syncMotion(entity);
        }
    }
}