package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.ai.goals.IAbilityGoal;
import net.foxyas.changedaddon.entity.ai.goals.IReactiveGoal;
import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.foxyas.changedaddon.util.EntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class ThunderDashAttackGoal extends Goal implements IReactiveGoal, IAbilityGoal {

    private static final int MAX_CHARGE_TICKS = 60; // 3 seconds
    private static final int MAX_DASH_TICKS = 20;
    private static final int DEFAULT_END_LAG_TICKS = 15; // default end lag (0.75s) used by the 2-arg constructor
    private static final int FAIL_SAFE_TICKS = MAX_CHARGE_TICKS + MAX_DASH_TICKS + 40; // end lag is added on top at runtime
    private static final float MAX_BREAK_HARDNESS = 10.0f; // stone 1.5, iron block 5, obsidian 50 (not broken)
    private static final int MAX_BLOCKS_PER_TICK = 40;
    private static final boolean DROP_BROKEN_BLOCKS = false; // false = no item lag
    private static final double DETECTION_DISTANCE = 3.5D;
    private static final double KNOCKBACK_MULTIPLIER = 1.5;

    // --- Vertical dash tuning ---
    /** Slopes flatter than this (degrees, towards the target) are ignored, so a far target that is only a bit up/down gets a flat dash. */
    private static final float VERTICAL_DEADZONE_DEG = 18f;
    /** The dash never gets steeper than this (degrees). */
    private static final float MAX_PITCH_DEG = 60f;
    /** The target must be at least this many blocks higher/lower before the dash tilts at all (about one step). */
    private static final double MIN_VERTICAL_OFFSET = 1.5D;
    /** Only dashes steeper than this (|dashDirection.y|) are allowed to break blocks above/below the boss. */
    private static final double STEEP_DASH_Y = 0.35D;
    /** Ticks into the dash before ground/ceiling contact flattens a vertical dash (lets him leave the ground he started on). */
    private static final int VERTICAL_GRACE_TICKS = 3;

    protected final Experiment009BossEntity dasher;
    protected final IntProvider cooldownProvider;
    protected final IntProvider endLagProvider; // how long the boss stays stunned after the dash
    protected LivingEntity target;

    protected int dashingTickCounter = 0;
    protected int chargingTickCounter = 0;
    protected int recoveryTickCounter = 0;
    protected int currentEndLagTicks = 0; // sampled from endLagProvider when the dash ends
    protected boolean thunderFired = false;
    protected int ticks = 0;

    protected Phase phase = Phase.IDLE;
    protected Vec3 dashDirection = Vec3.ZERO;
    protected float dashSpeed = 1.0f;
    protected float strength = 1.0f;
    protected boolean finishDashing = false; // hardcoded
    protected int cooldownTicks = 0;

    protected List<LivingEntity> hitEntities = new ArrayList<>();

    public ThunderDashAttackGoal(Experiment009BossEntity dasher, IntProvider cooldownProvider) {
        this(dasher, cooldownProvider, ConstantInt.of(DEFAULT_END_LAG_TICKS));
    }

    public ThunderDashAttackGoal(Experiment009BossEntity dasher, IntProvider cooldownProvider, IntProvider endLagProvider) {
        this.dasher = dasher;
        this.cooldownProvider = cooldownProvider;//ConstantInt.of(20);
        this.endLagProvider = endLagProvider;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public int getDashingTickCounter() {
        return dashingTickCounter;
    }

    public void setDashingTickCounter(int dashingTickCounter) {
        this.dashingTickCounter = dashingTickCounter;
    }

    public int getChargingTickCounter() {
        return chargingTickCounter;
    }

    public void setChargingTickCounter(int chargingTickCounter) {
        this.chargingTickCounter = chargingTickCounter;
    }

    @Override
    public boolean isInterruptable() {
        if (this.isDashing()) {
            return dashingTickCounter >= MAX_DASH_TICKS * 0.75f;
        }
        return ticks >= FAIL_SAFE_TICKS + currentEndLagTicks;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        if (this.onCooldown()) {
            cooldownTicks--;
            return false;
        }

        this.target = dasher.getTarget();
        if (target == null || target.isRemoved() && target.isDeadOrDying()) return false;
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        return target != null && target.isAlive() && target.distanceTo(dasher) >= 3.5f;
    }

    protected boolean onCooldown() {
        return this.cooldownTicks > 0;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.phase == Phase.IDLE) {
            return false;
        }

        if (finishDashing) {
            return false;
        }

        return this.isDashing() || this.isChargingDash() || this.isRecovering();
    }

    public Vec3 getDashDirection() {
        return dashDirection;
    }

    public void setDashDirection(Vec3 dashDirection) {
        this.dashDirection = dashDirection;
    }

    public float getDashSpeed() {
        return this.dashSpeed;
    }

    public void setDashSpeed(float dashSpeed) {
        this.dashSpeed = dashSpeed;
    }

    @Override
    public void start() {
        ticks = 0;
        chargingTickCounter = 0;
        dashingTickCounter = 0;
        recoveryTickCounter = 0;
        currentEndLagTicks = 0;
        thunderFired = false;
        this.target = dasher.getTarget();
        this.phase = Phase.CHARGING;
        hitEntities.clear();
    }

    public boolean isChargingDash() {
        return this.phase == Phase.CHARGING;
    }

    public boolean isRecovering() {
        return this.phase == Phase.RECOVERY;
    }

    public boolean isDashing() {
        return this.phase == Phase.DASHING;
    }

    @Override
    public void tick() {
        ticks++;
        switch (phase) {
            case IDLE -> {
                return;
            }
            // Preparando o dash
            case CHARGING -> handleCharging();
            case DASHING -> handleDashing();
            // End lag: boss is stopped and vulnerable
            case RECOVERY -> handleRecovery();
        }
    }

    protected void handleDashing() {
        dashingTickCounter++;
        if (dashingTickCounter < MAX_DASH_TICKS) {
            dasher.setDashing(true);
            dasher.getNavigation().stop();

            // Destroys walls in the path BEFORE moving, so he plows through instead of colliding
            breakBlocksInFront();
            flattenIfObstructed();
            dasher.resetFallDistance(); // diving must not hurt

            // Aplica o movimento
            dasher.setDeltaMovement(dashDirection);
            Vec3 lookAt = dasher.getEyePosition(0).add(dashDirection.scale(1.5f));
            EntityUtil.makeEntityForceFaceAt(dasher, lookAt);
//            dasher.getLookControl().setLookAt(lookAt.x, lookAt.y, lookAt.z, 360, 360);
//            dasher.setYBodyRot(dasher.getYHeadRot());

            if (dasher.horizontalCollision || dasher.minorHorizontalCollision) {
                dashingTickCounter += 5;
            }

            // Detecta entidades na frente
            Vec3 forward = dashDirection.lengthSqr() > 1.0E-4D ? dashDirection.normalize() : dasher.getLookAngle();
            Vec3 origin = dasher.position();
            AABB detectionBox = dasher.getBoundingBox().expandTowards(forward.scale(DETECTION_DISTANCE)).inflate(1.0);

            List<LivingEntity> entities = dasher.level.getEntitiesOfClass(LivingEntity.class, detectionBox, e -> e != dasher && e.isAlive());

            for (LivingEntity entity : entities) {
                // Aplica dano e knockback baseado na distância
                Vec3 difference = entity.position().subtract(dasher.position());
                double distance = difference.length();
                if (distance > 0.1) {
                    Vec3 knockback = difference.normalize().scale(distance * KNOCKBACK_MULTIPLIER);
                    dasher.swing(InteractionHand.MAIN_HAND);
                    DamageSource pSource = dasher.level().damageSources().mobAttack(dasher);
                    if (entity.isDamageSourceBlocked(pSource)) {
                        dasher.level().playSound(null, entity, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1, 1);
                    } else {
                        if (isTargetDoingCorrectSwingParry(entity, pSource)) {
                            onParriedAttemptToHitTarget(entity);
                        } else {
                            if (entity.hurt(pSource, 6.0F)) {
                                if (entity instanceof Player player) player.displayClientMessage(Component.translatable("text.changed_addon.boss_attacks.isParryable"), true);
                                dasher.level().playSound(null, entity, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1, 1);
                                hitEntities.add(entity);
                            }
                        }
                    }
                    entity.setDeltaMovement(entity.getDeltaMovement().add(knockback.multiply(1f, 0.0025f, 1f)));
                    if (entity instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(
                                serverPlayer.getId(),
                                serverPlayer.getDeltaMovement())
                        );
                    }
                }
            }
        } else {
            if (hitEntities.isEmpty()) {
                startRecovery();
            }
        }
    }

    /**
     * Where the dash should go: straight at the target horizontally, tilted up/down only when the target is clearly
     * above/below. The slope is reduced by a deadzone, so a far target that is just a bit higher or lower keeps a flat
     * dash (no digging), and it grows smoothly from there up to {@link #MAX_PITCH_DEG}.
     */
    protected Vec3 computeDashDirection() {
        Vec3 delta = target.getBoundingBox().getCenter().subtract(dasher.getBoundingBox().getCenter());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);

        double hx;
        double hz;
        if (horizontal > 1.0E-4D) {
            hx = delta.x / horizontal;
            hz = delta.z / horizontal;
        } else { // target straight above/below: keep facing the same way
            Vec3 view = dasher.getViewVector(0);
            double viewLength = Math.sqrt(view.x * view.x + view.z * view.z);
            hx = viewLength > 1.0E-4D ? view.x / viewLength : 0;
            hz = viewLength > 1.0E-4D ? view.z / viewLength : 1;
        }

        double effectivePitchDeg = 0;
        if (Math.abs(delta.y) >= MIN_VERTICAL_OFFSET) {
            double pitchDeg = Math.toDegrees(Math.atan2(delta.y, horizontal));
            effectivePitchDeg = Math.signum(pitchDeg) * Mth.clamp(Math.abs(pitchDeg) - VERTICAL_DEADZONE_DEG, 0.0D, MAX_PITCH_DEG);
        }

        double pitch = Math.toRadians(effectivePitchDeg);
        return new Vec3(hx * Math.cos(pitch), Math.sin(pitch), hz * Math.cos(pitch)).scale(strength);
    }

    /**
     * If a vertical dash runs into the ground (diving) or an unbreakable ceiling (climbing), it continues
     * horizontally instead of grinding against it or ending early.
     */
    protected void flattenIfObstructed() {
        if (Math.abs(dashDirection.y) < 1.0E-4D || dashingTickCounter <= VERTICAL_GRACE_TICKS) return;

        boolean landed = dashDirection.y < 0 && dasher.onGround();
        boolean bumped = dashDirection.y > 0 && dasher.verticalCollision;
        if (!landed && !bumped) return;

        double horizontal = Math.sqrt(dashDirection.x * dashDirection.x + dashDirection.z * dashDirection.z);
        if (horizontal < 0.1D) { // straight up/down dash, nothing left to do
            dashingTickCounter += 5;
            return;
        }
        dashDirection = new Vec3(dashDirection.x, 0, dashDirection.z).scale(strength / horizontal);
    }

    /**
     * Breaks every breakable block inside the dasher's hitbox expanded towards the dash direction.
     * The floor is skipped (minY + 0.1) for flat dashes so he doesn't dig a trench, and it respects the mobGriefing gamerule.
     * Only steep dashes also break blocks above/below him, and never beyond the target's own height (no holes under the
     * target's feet, nothing above its head).
     */
    protected void breakBlocksInFront() {
        Level level = dasher.level();
        if (level.isClientSide()) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        boolean steep = Math.abs(dashDirection.y) >= STEEP_DASH_Y;
        double verticalReach = steep ? dashDirection.y : 0;

        AABB bb = dasher.getBoundingBox();
        double minY = bb.minY + (verticalReach < 0 ? 0.0D : 0.1D);
        AABB area = new AABB(bb.minX, minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ)
                .expandTowards(dashDirection.x, verticalReach, dashDirection.z)
                .inflate(0.1D, 0, 0.1D);

        int bodyMinY = Mth.floor(bb.minY + 0.1D);
        int bodyMaxY = Mth.floor(bb.maxY);

        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(area.minX), Mth.floor(area.minY), Mth.floor(area.minZ),
                Mth.floor(area.maxX), Mth.floor(area.maxY), Mth.floor(area.maxZ))) {
            if (broken >= MAX_BLOCKS_PER_TICK) break;

            // Blocks outside the body's height only exist because of the vertical expansion
            if (target != null && (pos.getY() < bodyMinY || pos.getY() > bodyMaxY)) {
                AABB targetBox = target.getBoundingBox();
                if (pos.getY() + 1 <= targetBox.minY + 0.05D) continue; // under the target's feet
                if (pos.getY() > targetBox.maxY) continue;              // above the target's head
            }

            BlockState state = level.getBlockState(pos);
            // Air, water, grass, etc. have no collision, nothing to break
            if (state.isAir() || state.getCollisionShape(level, pos).isEmpty()) continue;

            float hardness = state.getDestroySpeed(level, pos);
            if (hardness < 0 || hardness > MAX_BREAK_HARDNESS || state.is(BlockTags.WITHER_IMMUNE)) continue;

            if (level.destroyBlock(pos.immutable(), DROP_BROKEN_BLOCKS, dasher)) {
                broken++;
            }
        }
    }

    /** Dash is over: kill the momentum instantly and enter the end lag. */
    protected void startRecovery() {
        this.phase = Phase.RECOVERY;
        this.recoveryTickCounter = 0;
        this.currentEndLagTicks = Math.max(0, endLagProvider.sample(dasher.getRandom()));
        dasher.setDashing(false);
        haltHorizontalMovement();

        // Thunder happens at the moment the dash ends, not after the end lag
        if (!thunderFired) {
            thunderFired = true;
            onStopDashing();
        }
    }

    protected void handleRecovery() {
        recoveryTickCounter++;
        dasher.getNavigation().stop();
        haltHorizontalMovement();

        if (recoveryTickCounter >= currentEndLagTicks) {
            this.finishDashing = true;
            this.phase = Phase.IDLE;
        }
    }

    protected void haltHorizontalMovement() {
        Vec3 motion = dasher.getDeltaMovement();
        dasher.setDeltaMovement(0, Math.min(motion.y, 0), 0); // keeps falling speed so gravity still works, but never launches him upwards
    }

    protected void onParriedAttemptToHitTarget(LivingEntity target) {
        Level level = dasher.level();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY(), target.getZ(), 5, 0.2, 0.2, 0.2, 0.0);
            ExperienceOrb experienceOrb = new ExperienceOrb(serverLevel, dasher.getX(), dasher.getY(), dasher.getZ(), 3);

            // 1. Calculate direction vector from dasher to target
            Vec3 targetPos = target.getBoundingBox().getCenter(); // Targets the center of the entity's hitbox
            Vec3 dasherPos = dasher.getEyePosition();

            Vec3 direction = targetPos.subtract(dasherPos);

            double speed = 0.8D;
            Vec3 velocity = direction.normalize().scale(speed);
            experienceOrb.setDeltaMovement(velocity);
            serverLevel.addFreshEntity(experienceOrb);

            float amount = dasher.getMaxHealthForCurrentPhase() * 0.25f;
            dasher.hurt(dasher.damageSources().mobAttack(target), amount);
        }
        level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 1.0F);
        level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.0F, 1.0F);

        Vec3 targetPos = target.position();
        Vec3 mobPos = dasher.position();
        Vec3 relativeVec = targetPos.subtract(mobPos);
        Vec3 direction = relativeVec.normalize();

        // Aplica o movimento
        Vec3 movement = direction.scale(1.25f)
                .multiply(1f, 0f, 1f)
                .add(0f, 0.05f, 0f)
                .scale(2.75f);
        target.setDeltaMovement(movement.x, movement.y, movement.z);
    }


    public int getCurrentSwingDurationFor(LivingEntity self) {
        if (MobEffectUtil.hasDigSpeed(self)) {
            return 6 - (1 + MobEffectUtil.getDigSpeedAmplification(self));
        } else {
            return self.hasEffect(MobEffects.DIG_SLOWDOWN) ? 6 + (1 + self.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) * 2 : 6;
        }
    }

    protected boolean isTargetDoingCorrectSwingParry(LivingEntity target, DamageSource damageSource) {
        return isTargetDoingCorrectSwingParry(target, damageSource, 0.5f, 0.5f);
    }

    protected boolean isTargetDoingCorrectSwingParry(LivingEntity target, DamageSource damageSource, float viewPrecision, float swingPrecision) {
        // 1. Checa se o alvo está executando um swing/ataque no momento
        // swingPrecision entre 0.0f e 1.0f (ex: 0.5f = primeiros 50% do swing)
        int maxDuration = getCurrentSwingDurationFor(target);
        float allowedParryTicks = maxDuration * swingPrecision;

        // Se o swingTime passou da janela permitida, falha o parry
        if (!target.swinging || target.swingTime > allowedParryTicks) {
            return false;
        }

        Vec3 sourcePosition = damageSource.getSourcePosition();
        if (sourcePosition != null) {
            // 2. Vetor para onde o jogador está olhando (visão)
            Vec3 viewVector = target.getViewVector(1.0F);

            // 3. Vetor que vai do JOGADOR para a FONTE do dano
            Vec3 targetToSource = sourcePosition.subtract(target.getEyePosition());

            // Se quiser ignorar a diferença de altura (parry 2D/horizontal):
            // viewVector = new Vec3(viewVector.x, 0.0D, viewVector.z).normalize();
            // targetToSource = new Vec3(targetToSource.x, 0.0D, targetToSource.z).normalize();

            viewVector = viewVector.normalize();
            targetToSource = targetToSource.normalize();

            // 4. Produto escalar (dot product):
            //  1.0 = olhando EXATAMENTE para a fonte
            //  0.0 = olhando 90 graus para o lado
            // -1.0 = olhando de costas para a fonte
            double dotProduct = targetToSource.dot(viewVector);

            return dotProduct >= viewPrecision;
        }

        return false;
    }

    protected void handleCharging() {
        if (chargingTickCounter == 0) {
            dasher.level().playSound(null, dasher, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2, 1);
        }
        chargingTickCounter++;
        if (chargingTickCounter <= MAX_CHARGE_TICKS) {
            if (chargingTickCounter == MAX_CHARGE_TICKS) {
                onStartDashing();
                return;
            }
            dasher.getNavigation().stop();
            if (target == null || target.isRemoved() || target.isDeadOrDying()) return;
            if (target.distanceTo(dasher) > 0) {
                dasher.getLookControl().setLookAt(target, 90f, 90f);
            }
            dashDirection = computeDashDirection();
            dasher.level().playSound(null, dasher, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2, (float) chargingTickCounter / MAX_CHARGE_TICKS);
            if (dasher.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT, dasher.getX(), dasher.getEyeY(), dasher.getZ(), 4, 0.25, 0.5, 0.25, 0.5);
                serverLevel.sendParticles(ParticleTypes.END_ROD, dasher.getX(), dasher.getEyeY(), dasher.getZ(), 4, 0.25, 0.5, 0.25, 0.05f);
            }
        } else {
            onStartDashing();
        }
    }

    protected void onStartDashing() {
        this.phase = Phase.DASHING;
        dasher.level().playSound(null, dasher, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2, 1);
        if (dashDirection.y > -STEEP_DASH_Y) { // small hop so a flat dash clears the floor; skipped when diving
            dasher.setPos(dasher.position().add(0, 0.25f, 0));
        }
    }

    @Override
    public void stop() {
        super.stop();
        haltHorizontalMovement();
        if (!thunderFired) {
            onStopDashing(); // dash was interrupted before it ended normally
        }
        this.thunderFired = false;
        this.ticks = 0;
        this.dashingTickCounter = 0;
        this.chargingTickCounter = 0;
        this.recoveryTickCounter = 0;
        this.currentEndLagTicks = 0;
        this.phase = Phase.IDLE;
        this.finishDashing = false;
        this.cooldownTicks = cooldownProvider.sample(dasher.getRandom());
        dasher.setDashing(false);
        this.hitEntities.clear();
    }

    protected void onStopDashing() {
        if (dasher.spawnThunderBoltsSparkNearbyEntities(20, 8, true, 2, 10f, 0.25f)) {
            dasher.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1, 1);
        }
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }

    public LivingEntity getTarget() {
        return target;
    }

    public Mob getDasher() {
        return dasher;
    }

    @Override
    public void onHurt(LivingEntity livingEntity, @NotNull DamageSource pDamageSource, float pDamageAmount) {
        if (this.isChargingDash()) {
            this.chargingTickCounter += (int) (MAX_CHARGE_TICKS * 0.25);
        }

        if (dashingTickCounter >= MAX_DASH_TICKS) {
            this.setCanceled();
        }
    }

    @Override
    public void onDamage(LivingEntity livingEntity, @NotNull DamageSource pDamageSource, float amount, boolean willCauseDamage) {

    }

    @Override
    public void onHeal(LivingEntity livingEntity, float amount) {

    }

    @Override
    public boolean isCanceled() {
        return false;
    }

    @Override
    public void setCanceledTo(boolean canceled) {

    }

    protected enum Phase {
        IDLE,
        CHARGING,
        DASHING,
        RECOVERY
    }
}