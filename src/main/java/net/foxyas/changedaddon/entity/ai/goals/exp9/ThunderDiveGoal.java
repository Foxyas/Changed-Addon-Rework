package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.ai.goals.generic.attacks.AbstractDiveGoal;
import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.foxyas.changedaddon.util.DelayedTask;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity.spawnThunderCircle;

/**
 * The thunder version of {@link AbstractDiveGoal}: electric wind-up, a ring of thunder waves on landing, and anything
 * that tries to stay airborne (elytra / creative flight) near the diving boss is slammed down.
 */
public class ThunderDiveGoal extends AbstractDiveGoal {

    private final float ringRadius; // base radius of the thunder rings

    public ThunderDiveGoal(PathfinderMob mob,
                           IntProvider cooldownProvider,
                           double ascendBoost,
                           double ascendHoldY,
                           double diveSpeedXZ,
                           double diveSpeedY,
                           float ringRadius) {
        super(mob, cooldownProvider, ascendBoost, ascendHoldY, diveSpeedXZ, diveSpeedY);
        this.ringRadius = ringRadius;
    }

    // ==========================================
    // START CONDITIONS
    // ==========================================

    /** Targets that are flying or in the air make the cooldown run out faster. */
    @Override
    protected int extraCooldownDrain(@Nullable LivingEntity target) {
        if (target != null && (target.isFallFlying() || !target.onGround())) {
            return 2;
        }
        if (target instanceof Player player && player.getAbilities().flying) {
            return 2;
        }
        return 0;
    }

    @Override
    protected boolean canStartWhileFloating(@Nullable LivingEntity target) {
        if (target != null && target.isAlive() && (target.isFallFlying() || !target.onGround())) {
            return true;
        }
        return target instanceof Player player && player.getAbilities().flying && player.isAlive();
    }

    // ==========================================
    // WIND UP / ASCEND / DIVE
    // ==========================================

    @Override
    protected void onWindUpStart() {
        mob.playSound(SoundEvents.TRIDENT_THUNDER, 0.6F, 1.6F);
    }

    /** Sparks spiral in around the boss while the pitch of a charge sound climbs. */
    @Override
    protected void onWindUpTick(int tick) {
        if (!(mob.level() instanceof ServerLevel level)) return;

        float progress = windUpTicks <= 0 ? 1f : Mth.clamp(tick / (float) windUpTicks, 0f, 1f);
        if (tick % 4 == 0) {
            mob.level().playSound(null, mob, SoundEvents.BEACON_POWER_SELECT, mob.getSoundSource(), 0.5F, 0.8F + progress);
        }

        double radius = Mth.lerp(progress, 2.2f, 0.4f);
        for (int i = 0; i < 6; i++) {
            double angle = i * (Math.PI / 3.0D) + progress * Math.PI * 2.0D;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX() + Math.cos(angle) * radius, mob.getY() + 0.2D + progress, mob.getZ() + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
        }
    }

    @Override
    protected void onAscendStart() {
        ChangedSounds.broadcastSound(mob, ChangedSounds.CARDBOARD_BOX_OPEN, 1, 1);
    }

    @Override
    protected void onDiveStart() {
        super.onDiveStart();
        mob.playSound(SoundEvents.TRIDENT_RIPTIDE_3, 1.0F, 2.0F);
    }

    @Override
    protected void onDiveTick(int diveTicks, Vec3 velocity) {
        if (mob instanceof Experiment009BossEntity boss) boss.setDashing(true);

        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getY() + mob.getBbHeight() * 0.5D, mob.getZ(), 3, 0.3D, 0.5D, 0.3D, 0.1D);
        }
        affectNearbyEntities(velocity);
    }

    /** Anything gliding or flying close to the dive gets knocked out of the air and dragged down. */
    private void affectNearbyEntities(Vec3 velocity) {
        for (LivingEntity livingEntity : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(4), EntitySelector.NO_SPECTATORS.and(Entity::isPickable))) {
            if (livingEntity.isFallFlying()) {
                if (livingEntity instanceof Player player) player.stopFallFlying();
                livingEntity.setDeltaMovement(velocity);
                ChangedSounds.broadcastSound(livingEntity, SoundEvents.PLAYER_ATTACK_CRIT.getLocation(), 1, 1);
            } else if (livingEntity instanceof Player player && player.getAbilities().flying) {
                player.getAbilities().flying = false;
                if (!(player instanceof ServerPlayer)) {
                    player.onUpdateAbilities();
                }
                player.setDeltaMovement(velocity);
                syncMotion(player);
                ChangedSounds.broadcastSound(player, SoundEvents.PLAYER_ATTACK_CRIT.getLocation(), 1, 1);
            }
        }
    }

    // ==========================================
    // LANDING
    // ==========================================

    @Override
    protected void onLand(boolean slowDive) {
        slam();
    }

    /** The slam also happens if the dive ran out of time in the air, like before. */
    @Override
    protected void onFailSafeDive() {
        slam();
    }

    @Override
    protected void onDiveStopped() {
        if (mob instanceof Experiment009BossEntity boss) boss.setDashing(false);
    }

    /** Knockback, 4 waves of thunder rings and a dust effect on the ground. */
    private void slam() {
        if (!(mob.level() instanceof ServerLevel serverLevel)) return;

        BlockPos center = mob.blockPosition();

        applyKnockBack(center);
        spawnThunderCircle(mob, serverLevel, center, ringRadius, 6);
        DelayedTask.schedule(5, () -> spawnThunderCircle(mob, serverLevel, center, ringRadius * 1.4f, 4));
        DelayedTask.schedule(10, () -> spawnThunderCircle(mob, serverLevel, center, ringRadius * 1.8f, 8));
        DelayedTask.schedule(15, () -> spawnThunderCircle(mob, serverLevel, center, ringRadius * 2.2f, 14));

        // simple visual effect on the ground
        serverLevel.levelEvent(2001, center, Block.getId(Blocks.LIGHTNING_ROD.defaultBlockState()));
    }

    /* ---------- Utils ---------- */

    public void applyKnockBack(BlockPos pos) {
        var list = mob.level()
                .getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(pos).inflate(16), (target) -> !target.is(mob));

        for (LivingEntity livingEntity : list) {
            Vec3 direction = livingEntity.position().subtract(mob.position());

            direction = direction.normalize();

            double strength = 10.0 / livingEntity.distanceTo(mob);

            livingEntity.push(
                    direction.x * strength,
                    direction.y * strength * 0.5f,
                    direction.z * strength
            );
        }
    }
}