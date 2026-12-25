package net.foxyas.changedaddon.ability.active;

import net.foxyas.changedaddon.ability.active.handle.DamageContext;
import net.foxyas.changedaddon.ability.active.handle.dodgeTypes.CounterDodgeType;
import net.foxyas.changedaddon.ability.active.handle.dodgeTypes.DodgeType;
import net.foxyas.changedaddon.ability.active.handle.dodgeTypes.WeaveDodgeType;
import net.foxyas.changedaddon.ability.active.handle.DodgeAbilityAnimationsHandle;
import net.foxyas.changedaddon.client.particle.EntityModelFadeParticleOptions;
import net.foxyas.changedaddon.init.ChangedAddonParticleTypes;
import net.foxyas.changedaddon.util.ParticlesUtil;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class DodgeAbilityInstance extends AbstractAbilityInstance {

    private static final Vec3 TRAIL_MOTION = new Vec3(0, 1, 0);
    public static final int INF_DODGE_TICKS = -1;
    public static final float DEFAULT_REST_RATE = 0.05f;
    public static final float REST_RAMP_PER_TICK = 0.002f; // +0.2% per resting tick
    public static final float MAX_REST_RAMP_MULTIPLIER = 3.0f;

    protected int restTicks = 0;

    public boolean ultraInstinct = false; //FUNNY VARIABLE :3
    public boolean needFullRecharge = false;
    public DodgeType dodgeType = WeaveDodgeType.INSTANCE;
    public int projectilesImmuneTicks = 0;
    public int canDodgeTicks = 0;
    public int trailTicks = 0;
    public float dodgeStamina = 0;
    public float maxDodgeStamina = 4;
    public float baseRestRate = DEFAULT_REST_RATE;
    protected boolean dodgeActive = false;

    public DodgeAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    public DodgeAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity, float maxDodgeStamina) {
        this(ability, entity);
        this.maxDodgeStamina = maxDodgeStamina;
        this.dodgeStamina = maxDodgeStamina;
    }

    @Override
    public boolean canUse() {
        if (ultraInstinct) return true;
        LivingEntity living = entity.getEntity();
        if (!living.isPickable() || living.isInvulnerable() || living.isSpectator()) return false;
        if (needFullRecharge && dodgeStamina < maxDodgeStamina) return false;
        return dodgeStamina > 0;
    }

    @Override
    public boolean canKeepUsing() {
        return canUse();
    }

    @Override
    public void startUsing() {
        if (entity.getLevel().isClientSide()) return;

        if (this.getController().getHoldTicks() == 0) {
            this.dodgeType.startUsing(this);
            sendStaminaHudIfNeeded();
            markDirty();
        }
    }

    @Override
    public void tick() {
        if (entity.getLevel().isClientSide()) return;

        if (!ultraInstinct && this.dodgeType.shouldDisplayDodgeAmount(this)) {
            sendStaminaHud();
        }
        setDodgeActivate(canUse());
    }

    @Override
    public void stopUsing() {
        if (entity.getLevel().isClientSide()) return;

        setDodgeActivate(false);
        sendStaminaHudIfNeeded();
    }

    @Override
    public void tickIdle() {
        super.tickIdle();
        if (entity.getLevel().isClientSide()) return;

        if (entity.getLevel() instanceof ServerLevel level && trailTicks > 0) {
            addFadeParticle(level);
            trailTicks--;
        }

        if (projectilesImmuneTicks > 0) {
            projectilesImmuneTicks--;
        }

        if (ultraInstinct) {
            if (!dodgeActive) setDodgeActivate(true);
        } else {
            if (needFullRecharge && dodgeStamina < maxDodgeStamina) {
                setDodgeActivate(false);
            }
            LivingEntity living = entity.getEntity();
            boolean nonHurtFrame = living.hurtTime <= 10 && living.invulnerableTime <= 10;
            boolean canRest = !this.getController().isCoolingDown()
                    && this.getController().getHoldTicks() <= 0
                    && nonHurtFrame
                    && !isDodgeActive()
                    && dodgeStamina < maxDodgeStamina;

            if (canRest) {
                restTicks++;
                if (living.tickCount % 5 == 0) {
                    float rate = getCurrentRestRate(living);
                    addDodgeStamina(rate);
                    sendStaminaHud();
                }
            } else {
                resetStaminaRegen();
            }
        }

        this.dodgeType.tickIdle(this);
    }

    @Override
    public AbstractAbility.UseType getUseType() {
        return isCounterDodgeType() ? AbstractAbility.UseType.INSTANT : AbstractAbility.UseType.HOLD;
    }

    public float getCurrentRestRate(LivingEntity living) {
        float rampMultiplier = Math.min(
                MAX_REST_RAMP_MULTIPLIER,
                1f + (restTicks * REST_RAMP_PER_TICK)
        );
        float rate = baseRestRate * rampMultiplier;
        return living.isShiftKeyDown() ? rate * 2f : rate;
    }

    public void resetStaminaRegen() {
        this.restTicks = 0;
    }

    public boolean isCounterDodgeType() {
        return this.dodgeType instanceof CounterDodgeType;
    }

    public DodgeAbilityInstance withDodgeType(DodgeType dodgeType) {
        this.dodgeType = dodgeType;
        return this;
    }

    public boolean isDodgeActive() {
        return this.ultraInstinct || this.getCanDodgeTicks() > 0 || dodgeActive;
    }

    public void setDodgeActivate(boolean active) {
        if (this.dodgeActive == active) return;
        this.dodgeActive = active;
        markDirty();
    }

    public float getDodgeStamina() {
        return dodgeStamina;
    }

    public void setDodgeStamina(float amount) {
        this.dodgeStamina = Mth.clamp(amount, 0f, maxDodgeStamina);
        markDirty();
    }

    public void addDodgeStamina() {
        addDodgeStamina(0.05f);
    }

    public void addDodgeStamina(float amount) {
        float next = Math.min(dodgeStamina + amount, maxDodgeStamina);
        if (next == dodgeStamina && (!needFullRecharge || next < maxDodgeStamina)) return;
        dodgeStamina = next;
        if (dodgeStamina >= maxDodgeStamina) {
            needFullRecharge = false;
        }
        markDirty();
    }

    public void subDodgeStamina(DamageContext damageContext) {
        subDodgeStamina(getDodgeStaminaUsage(damageContext));
    }

    public void subDodgeStamina(float amount) {
        dodgeStamina = Math.max(dodgeStamina - amount, 0f);
        if (dodgeStamina <= 0f) {
            if (canDodgeTicks > 0 && isCounterDodgeType()) {
                canDodgeTicks = 0;
            }
            dodgeActive = false;
            needFullRecharge = true;
            this.getController().resetHoldTicks();
            this.getController().forceCooldown(this.ability.getCoolDown(entity));
        }
        markDirty();
    }

    public DodgeType getDodgeType() {
        return dodgeType;
    }

    public int getCanDodgeTicks() {
        return isCounterDodgeType() ? this.canDodgeTicks : INF_DODGE_TICKS;
    }

    public boolean isUltraInstinct() {
        return ultraInstinct;
    }

    public float getMaxDodgeStamina() {
        return maxDodgeStamina;
    }

    public void setMaxDodgeStamina(float max) {
        this.maxDodgeStamina = Math.max(0f, max);
        this.dodgeStamina = Math.min(this.dodgeStamina, this.maxDodgeStamina);
        markDirty();
    }

    public float getDodgeStaminaUsage(DamageContext damageContext) {
        return this.dodgeType.getDodgeStaminaUsage(this, this.entity.getEntity(), damageContext, false);
    }

    public float getDodgeStaminaRatio() {
        return maxDodgeStamina <= 0f ? 0f : dodgeStamina / maxDodgeStamina;
    }

    public void setUltraInstinct(boolean ultraInstinct) {
        if (this.ultraInstinct == ultraInstinct) return;
        this.ultraInstinct = ultraInstinct;
        if (ultraInstinct && this.entity.getEntity() instanceof Player player) {
            player.displayClientMessage(
                    Component.translatable("ability.changed_addon.dodge.ultra_instinct.activated"), false
            );
        }
        markDirty();
    }

    public boolean needFullRecharge() {
        return needFullRecharge;
    }

    public void setNeedFullRecharge(boolean needFullRecharge) {
        if (this.needFullRecharge == needFullRecharge) return;
        this.needFullRecharge = needFullRecharge;
        markDirty();
    }

    protected void addFadeParticle(ServerLevel level) {
        LivingEntity living = entity.getEntity();
        Vec3 particlePos = living.position().add(0, 1.425f, 0);
        EntityModelFadeParticleOptions option = ChangedAddonParticleTypes.entityModelFade(
                living, DodgeAbilityAnimationsHandle.FADE_COLOR.getRGB(), 0.25f
        );
        ParticlesUtil.sendParticles(level, option, particlePos, TRAIL_MOTION, 0, 0.1f);
    }

    @Override
    public void readData(CompoundTag tag) {
        super.readData(tag);
        if (tag.contains("dodgeStamina")) dodgeStamina = tag.getFloat("dodgeStamina");
        if (tag.contains("maxDodgeStamina")) maxDodgeStamina = tag.getFloat("maxDodgeStamina");
        if (tag.contains("canDodgeTicks")) canDodgeTicks = tag.getInt("canDodgeTicks");
        if (tag.contains("projectilesImmuneTicks")) projectilesImmuneTicks = tag.getInt("projectilesImmuneTicks");
        if (tag.contains("trailTicks")) trailTicks = tag.getInt("trailTicks");
        if (tag.contains("dodgeActivate")) dodgeActive = tag.getBoolean("dodgeActivate");
        if (tag.contains("ultraInstinct")) ultraInstinct = tag.getBoolean("ultraInstinct");
        if (tag.contains("needFullRecharge")) needFullRecharge = tag.getBoolean("needFullRecharge");
    }

    @Override
    public void saveData(CompoundTag tag) {
        super.saveData(tag);
        tag.putFloat("dodgeStamina", dodgeStamina);
        tag.putFloat("maxDodgeStamina", maxDodgeStamina);
        tag.putInt("canDodgeTicks", canDodgeTicks);
        tag.putInt("projectilesImmuneTicks", projectilesImmuneTicks);
        tag.putInt("trailTicks", trailTicks);
        tag.putBoolean("dodgeActivate", dodgeActive);
        tag.putBoolean("ultraInstinct", ultraInstinct);
        tag.putBoolean("needFullRecharge", needFullRecharge);
    }

    public boolean willDodge(DamageContext context) {
        return this.dodgeType.willDodge(this, context);
    }

    @Nullable
    public Entity getEntityFromDamageContext(DamageContext context) {
        return context.resolveSourceEntity();
    }

    private static SoundEvent getDodgeSound() {
        return ChangedSounds.CARDBOARD_BOX_OPEN.get();
    }

    public void playDodgeSound(DamageContext damageContext) {
        LivingEntity dodger = entity.getEntity();
        if (dodger.level().isClientSide()) return;
        dodger.level().playSound(null, dodger, getDodgeSound(), SoundSource.NEUTRAL, 2.5f, 1f);
    }

    public void playDodgeAnimation(DamageContext damageContext) {
        DodgeAbilityAnimationsHandle.applyDodgeAnimations(this);
    }

    public void applyDodgeEffects(DamageContext context) {
        applyDodgeEffects(context, true);
    }

    public void applyDodgeEffects(DamageContext context, boolean causeExhaustion) {
        LivingEntity dodger = entity.getEntity();
        if (ultraInstinct) {
            DodgeAbilityAnimationsHandle.applyDodgeAnimations(this);
            if (dodger instanceof Player player) {
                player.displayClientMessage(Component.translatable("ability.changed_addon.dodge.ultra_instinct"), true);
            }
            return;
        }
        this.dodgeType.applyDodgeEffects(this, dodger, context, causeExhaustion);
    }

    public void applyDodgeParticles(DamageContext context) {
        LivingEntity attacker = context.resolveLivingAttacker();
        if (attacker != null) {
            applyDodgeAwayParticlesTrails(entity.getEntity(), attacker);
        }
    }

    public void applyDodgeMovement(DamageContext context) {
        applyDodgeMovement(context, true);
    }

    public void applyDodgeMovement(DamageContext context, boolean causeExhaustion) {
        LivingEntity dodger = entity.getEntity();
        Entity attacker = context.resolveSourceEntity();
        if (attacker == null) return;

        if (this.ultraInstinct) {
            dodgeAwayFromAttacker(dodger, attacker);
            return;
        }
        this.dodgeType.applyDodgeMovement(this, dodger, context, causeExhaustion);
    }

    private void markDirty() {
        if (!entity.getLevel().isClientSide()) {
            this.ability.setDirty(entity);
        }
    }

    private void sendStaminaHudIfNeeded() {
        if (!ultraInstinct) sendStaminaHud();
    }

    private void sendStaminaHud() {
        entity.displayClientMessage(
                Component.translatable("ability.changed_addon.dodge.dodge_amount", getDodgeStaminaRatio()),
                true
        );
    }

    private static void dodgeAwayFromAttacker(Entity dodger, Entity attacker) {
        Vec3 rawMotion = attacker.position().subtract(dodger.position()).scale(-0.25);
        float motionScale = 1f;
        if (dodger instanceof LivingEntity living) {
            float randomYawDeg = (float) (living.getRandom().nextGaussian() * 90f);
            rawMotion = rawMotion.yRot(randomYawDeg * ((float) Math.PI / 180f));
            motionScale = 1f + (Math.abs(randomYawDeg) / 90f);
        }

        double distance = Math.max(dodger.distanceTo(attacker), 1.0);
        Vec3 motion = rawMotion.scale(motionScale / distance);

        dodger.setDeltaMovement(motion);
        if (dodger instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer.getId(), motion));
        }
    }

    private static void applyDodgeAwayParticlesTrails(LivingEntity dodger, LivingEntity attacker) {
        if (!(dodger.level() instanceof ServerLevel serverLevel)) return;

        Vec3 motion = attacker.getEyePosition().subtract(dodger.getEyePosition()).scale(-0.25);
        Vec3 dodgerPos = dodger.position().add(0, 0.5f, 0);
        RandomSource random = dodger.getRandom();

        int steps = 3;
        int lines = 5;
        float spread = 1f;
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(1, 1, 1), 1);

        for (int l = 0; l < lines; l++) {
            Vec3 lateralOffset = (l == 0)
                    ? Vec3.ZERO
                    : new Vec3(
                    (random.nextFloat() * 2f - 1f) * spread,
                    (random.nextFloat() * 2f - 1f) * spread,
                    (random.nextFloat() * 2f - 1f) * spread
            );
            Vec3 particlePos = dodgerPos.add(lateralOffset);
            for (int s = 0; s <= steps; s++) {
                serverLevel.sendParticles(dust, particlePos.x, particlePos.y, particlePos.z, 0, motion.x, motion.y, motion.z, 1);
            }
        }
    }
}