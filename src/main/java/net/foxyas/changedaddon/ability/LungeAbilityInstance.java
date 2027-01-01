package net.foxyas.changedaddon.ability;

import net.foxyas.changedaddon.ability.api.IWheelKeyPressHandler;
import net.foxyas.changedaddon.client.model.animations.parameters.LungeAnimationParameters;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.foxyas.changedaddon.init.ChangedAddonAnimationEvents;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Lunge: hold to charge, release to launch forward.
 * <ul>
 *     <li><b>HUNT</b>: a flat, fast pounce that damages (and slows) the first living thing it touches.</li>
 *     <li><b>MOTION</b>: no damage, just a big and fast jump.</li>
 * </ul>
 * A full charge gives the full numbers of the mode, a shorter one scales them down, and releasing too early cancels it
 * (no cooldown). Right click on the ability in the radial wheel switches the selected mode. If the claws are active the
 * selected mode is inverted. Falls are cancelled during the lunge and for a short time after it
 * ("cats land on their feet").
 */
public class LungeAbilityInstance extends AbstractAbilityInstance implements IWheelKeyPressHandler {

    public enum LungeMode {
        //   id        horizontal  baseUp  lookUp  cooldown  exhaustion
        HUNT("hunt", 1.05, 0.35, 0.35, 60, 1.0f),
        MOTION("motion", 1.00, 0.62, 0.25, 30, 0.5f);

        public final String id;
        public final double horizontalSpeed;
        /**
         * Vertical speed of the lunge, and how much extra looking upwards adds.
         */
        public final double baseUp;
        public final double lookUp;
        public final int cooldownTicks;
        public final float exhaustion;

        LungeMode(String id, double horizontalSpeed, double baseUp, double lookUp, int cooldownTicks, float exhaustion) {
            this.id = id;
            this.horizontalSpeed = horizontalSpeed;
            this.baseUp = baseUp;
            this.lookUp = lookUp;
            this.cooldownTicks = cooldownTicks;
            this.exhaustion = exhaustion;
        }

        public int getCooldownTicks() {
            return cooldownTicks;
        }

        public LungeMode inverted() {
            return this == HUNT ? MOTION : HUNT;
        }

        public Component getDisplayName() {
            return Component.translatable("ability.changed_addon.lunge.mode." + id);
        }

        public static LungeMode byId(String id) {
            for (LungeMode mode : values()) {
                if (mode.id.equals(id)) return mode;
            }
            return HUNT;
        }
    }

    // ---------- tuning ----------
    /**
     * If the claws are active, the selected mode is inverted. Set to false to ignore the claws.
     */
    public static final boolean CLAWS_INVERT_MODE = true;
    /**
     * Released before this many ticks: nothing happens and there is no cooldown.
     */
    private static final int MIN_CHARGE_TICKS = 6;
    /**
     * Fully charged ("ready").
     */
    private static final int MAX_CHARGE_TICKS = 25;
    /**
     * Speed and damage of the weakest lunge, relative to a full one.
     */
    private static final float MIN_POWER_SPEED = 0.45f;
    private static final float MIN_POWER_DAMAGE = 0.6f;
    private static final int MAX_LUNGE_TICKS = 24;
    /**
     * Ticks before landing / a wall can end the lunge (the entity is still leaving the ground).
     */
    private static final int MIN_LUNGE_TICKS = 4;
    private static final int SOFT_LANDING_TICKS = 30;
    private static final double HIT_INFLATE = 0.6D;
    private static final float HUNT_DAMAGE_MULTIPLIER = 1.5f;
    private static final float HUNT_MIN_DAMAGE = 4.0f;
    private static final float CLAWS_DAMAGE_BONUS = 1.25f;
    private static final float HUNT_KNOCKBACK = 0.6f;
    private static final int POUNCE_SLOW_TICKS = 30;

    // GLFW values, written out so this common class never touches the client-only library
    private static final int MOUSE_BUTTON_RIGHT = 1;
    private static final int ACTION_PRESS = 1;

    private LungeMode selectedMode = LungeMode.HUNT;
    /**
     * The mode of the lunge in progress (the effective mode when it was launched).
     */
    private LungeMode lungeMode = LungeMode.HUNT;
    private Vec3 lungeDirection = Vec3.ZERO;
    /**
     * 0..1: how charged the lunge in progress was.
     */
    private float lungePower = 1.0f;
    private int lungeTicks = 0;
    private int softLandingTicks = 0;
    private int chargeTicks = 0;
    private boolean readyNotified = false;
    /**
     * True once the charge is enough for a lunge. Kept up to date every tick, so the cooldown is right whenever it is read.
     */
    private boolean lungedThisUse = false;
    /**
     * Used for animation reasons
     */
    public boolean justHitAEntity = false;

    public LungeAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    // ==========================================
    // MODE
    // ==========================================

    public LungeMode getSelectedMode() {
        return selectedMode;
    }

    /**
     * The mode that is really used: the selected one, inverted while the claws are active.
     */
    public LungeMode getEffectiveMode() {
        return CLAWS_INVERT_MODE && areClawsActive() ? selectedMode.inverted() : selectedMode;
    }

    public void cycleSelectedMode() {
        this.selectedMode = selectedMode.inverted();
    }

    protected boolean areClawsActive() {
        return this.entity.getAbilityInstanceSafe(ChangedAddonAbilities.CLAWS.get()).map(ability -> ability.isActive).orElse(false);
    }

    private Component modeMessage() {
        LungeMode effective = getEffectiveMode();
        if (effective != selectedMode) {
            return Component.translatable("ability.changed_addon.lunge.mode_inverted", selectedMode.getDisplayName(), effective.getDisplayName());
        }
        return Component.translatable("ability.changed_addon.lunge.mode_selected", selectedMode.getDisplayName());
    }

    /**
     * False when the use was cancelled (released too early), so only real lunges go on cooldown.
     */
    public boolean shouldApplyCooldown() {
        return lungedThisUse;
    }

    // ==========================================
    // RADIAL WHEEL: right click switches the mode
    // ==========================================

    /**
     * Scroll is left off on purpose: the wheel reports a scroll down as "button 1", which is the right mouse button.
     */
    @Override
    public boolean isWheelKeyPressedValid(Player player, boolean isMouse, int keyPressed, int action, int modifiers) {
        return isMouse && keyPressed == MOUSE_BUTTON_RIGHT && action == ACTION_PRESS;
    }

    @Override
    public void onServerProcessWheelKeyPressed(Player player, boolean isMouse, int keyPressed, int action, int modifiers) {
        if (!isWheelKeyPressedValid(player, isMouse, keyPressed, action, modifiers)) return;
        if (chargeTicks > 0 || lungeTicks > 0) return; // not in the middle of a charge or a lunge

        cycleSelectedMode();
        player.displayClientMessage(modeMessage(), true);
        this.ability.setDirty(entity);
    }

    // ==========================================
    // USING: hold to charge, release to launch
    // ==========================================

    @Override
    public AbstractAbility.UseType getUseType() {
        return AbstractAbility.UseType.HOLD;
    }

    @Override
    public boolean canUse() {
        LivingEntity living = entity.getEntity();
        if (living.isSpectator() || living.isPassenger() || living.isSleeping() || living.isInWater()) return false;

        return living.onGround();
    }

    /**
     * Leaving the ground (knockback, a jump, water) stops the charge, and stopUsing then cancels it.
     */
    @Override
    public boolean canKeepUsing() {
        return canUse();
    }

    @Override
    public void startUsing() {
        this.chargeTicks = 0;
        this.readyNotified = false;
        this.lungedThisUse = false;
    }

    @Override
    public void tick() {
        this.chargeTicks = Math.min(chargeTicks + 1, MAX_CHARGE_TICKS);
        this.lungedThisUse = chargeTicks >= MIN_CHARGE_TICKS;

        if (entity.getLevel().isClientSide()) return;
        chargeFeedback();
        serverTick();
    }

    @Override
    public void stopUsing() {
        int charged = this.chargeTicks;
        float power = getChargeRatio();
        this.chargeTicks = 0;
        this.readyNotified = false;

        // released too early, or the charge was interrupted (left the ground, ...): nothing happens, no cooldown
        this.lungedThisUse = charged >= MIN_CHARGE_TICKS && canUse();

        if (entity.getLevel().isClientSide() || !lungedThisUse) return;

        launch(entity.getEntity(), power);
        this.ability.setDirty(entity);
    }

    @Override
    public void tickIdle() {
        super.tickIdle();
        if (this.entity.getLevel().isClientSide()) {
            if (this.justHitAEntity) {
                this.justHitAEntity = false;
            }
        }
        serverTick();
    }

    @Override
    public void acceptPayload(CompoundTag tag) {
        super.acceptPayload(tag);
        if (tag.contains("justHitAEntity")) {
            this.justHitAEntity = tag.getBoolean("justHitAEntity");
        }
    }

    @Override
    public void sendPayload(CompoundTag tag) {
        tag.putBoolean("justHitAEntity", justHitAEntity);
        super.sendPayload(tag);
    }

    /**
     * 0 at the minimum charge, 1 when fully charged.
     */
    private float getChargeRatio() {
        return Mth.clamp((chargeTicks - MIN_CHARGE_TICKS) / (float) (MAX_CHARGE_TICKS - MIN_CHARGE_TICKS), 0f, 1f);
    }

    private void chargeFeedback() {
        LivingEntity living = entity.getEntity();
        boolean ready = chargeTicks >= MAX_CHARGE_TICKS;

        if (living instanceof Player player && chargeTicks % 2 == 0) {
            player.displayClientMessage(chargeBar(ready), true);
        }

        if (chargeTicks >= MIN_CHARGE_TICKS && !ready && chargeTicks % 4 == 0) {
            living.level().playSound(null, living.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.4f, 0.8f + getChargeRatio());
        }

        if (ready && !readyNotified) {
            readyNotified = true;
            living.level().playSound(null, living.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.6f);
            if (living.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT, living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
            }
        }

        // dust gathering at the feet while it charges
        if (chargeTicks % 3 == 0 && living.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CLOUD, living.getX(), living.getY() + 0.1D, living.getZ(), 1, 0.4D, 0.02D, 0.4D, 0.0D);
        }
    }

    /**
     * "Hunt ||||||||||": red under the minimum, yellow while charging, green when ready.
     */
    private Component chargeBar(boolean ready) {
        int filled = Math.round(10f * chargeTicks / MAX_CHARGE_TICKS);
        ChatFormatting color = ready ? ChatFormatting.GREEN : chargeTicks >= MIN_CHARGE_TICKS ? ChatFormatting.YELLOW : ChatFormatting.RED;

        return Component.empty()
                .append(getEffectiveMode().getDisplayName().copy().withStyle(ChatFormatting.WHITE))
                .append(" ")
                .append(Component.literal("|".repeat(filled)).withStyle(color))
                .append(Component.literal("|".repeat(10 - filled)).withStyle(ChatFormatting.DARK_GRAY));
    }

    // ==========================================
    // THE LUNGE
    // ==========================================

    /**
     * @param power 0..1, how charged it was. Full power is the mode's full speed, the weakest is {@link #MIN_POWER_SPEED}.
     */
    private void launch(LivingEntity living, float power) {
        LungeMode mode = getEffectiveMode();
        this.lungeMode = mode;
        this.lungePower = power;

        Vec3 facing = Vec3.directionFromRotation(0, living.getYRot()); // flat, where the body is facing
        double speed = mode.horizontalSpeed * Mth.lerp(power, MIN_POWER_SPEED, 1.0f);
        double up = (mode.baseUp + Mth.clamp(living.getLookAngle().y, 0, 1) * mode.lookUp) * Mth.lerp(power, 0.7f, 1.0f); // looking up = taller lunge
        push(living, new Vec3(facing.x * speed, up, facing.z * speed));

        this.lungeDirection = facing;
        this.lungeTicks = MAX_LUNGE_TICKS;
        this.softLandingTicks = SOFT_LANDING_TICKS;

        if (living instanceof Player player) {
            player.causeFoodExhaustion(mode.exhaustion);
        }
        living.level().playSound(null, living.blockPosition(), SoundEvents.RABBIT_JUMP, SoundSource.PLAYERS, 1.0f, 0.8f);
        if (living.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CLOUD, living.getX(), living.getY() + 0.1D, living.getZ(), 8, 0.3D, 0.05D, 0.3D, 0.02D);
        }
        this.getController().forceCooldown(this.getAbility().getCoolDown(entity));
    }

    private void serverTick() {
        if (entity.getLevel().isClientSide()) return;
        LivingEntity living = entity.getEntity();

        if (softLandingTicks > 0) {
            softLandingTicks--;
            living.fallDistance = 0;
        }

        if (lungeTicks <= 0) {
            if (living instanceof ServerPlayer serverPlayer) {
                serverPlayer.setForcedPose(null);
            }
            return;
        }
        lungeTicks--;
        int elapsed = MAX_LUNGE_TICKS - lungeTicks;

        if (living.level() instanceof ServerLevel level) {
            level.sendParticles(lungeMode == LungeMode.HUNT ? ParticleTypes.CRIT : ParticleTypes.CLOUD,
                    living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ(), 1, 0.1D, 0.1D, 0.1D, 0.01D);
        }

        if (lungeMode == LungeMode.HUNT && elapsed >= 1 && tryHit(living)) {
            return;
        }

        boolean landed = elapsed > MIN_LUNGE_TICKS && living.onGround();
        boolean hitWall = elapsed > 2 && living.horizontalCollision;
        if (landed || hitWall) {
            lungeTicks = 0;
        }

        if (justHitAEntity) {
            this.justHitAEntity = false;
            this.sendPayload(new CompoundTag());
        }
    }

    // ==========================================
    // HUNT
    // ==========================================

    private boolean tryHit(LivingEntity self) {
        AABB box = self.getBoundingBox().expandTowards(self.getDeltaMovement()).inflate(HIT_INFLATE);

        LivingEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : self.level().getEntitiesOfClass(LivingEntity.class, box, target -> canHit(self, target))) {
            double distance = self.distanceToSqr(candidate);
            if (distance < closestDistance) {
                closest = candidate;
                closestDistance = distance;
            }
        }
        if (closest == null) return false;

        hit(self, closest);
        return true;
    }

    private static boolean canHit(LivingEntity self, LivingEntity target) {
        return target != self && target.isAlive() && !target.isSpectator()
                && !self.isPassengerOfSameVehicle(target)
                && !self.isAlliedTo(target) && !target.isAlliedTo(self);
    }

    private void hit(LivingEntity self, LivingEntity target) {
        DamageSource source = self instanceof Player player
                ? self.level().damageSources().playerAttack(player)
                : self.level().damageSources().mobAttack(self);

        if (target.hurt(source, getHuntDamage(self))) {
            self.swing(InteractionHand.MAIN_HAND, true); // TODO, swap this to a Both hand swing animation.
            target.knockback(HUNT_KNOCKBACK, -lungeDirection.x, -lungeDirection.z);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, POUNCE_SLOW_TICKS, 1));
            self.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 1.0f);
            if (self.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.2D);
            }
            justHitAEntity = true;
            sendPayload(new CompoundTag());
        }

        // a short hop back, so the lunge does not carry on through the target
        Vec3 motion = self.getDeltaMovement();
        push(self, new Vec3(motion.x * 0.15D, 0.3D, motion.z * 0.15D));
        this.lungeTicks = 0;
    }

    /**
     * Scales with the attack damage (a held weapon and the variant's bonuses count) and with how charged the lunge was.
     */
    private float getHuntDamage(LivingEntity self) {
        float base = self.getAttribute(Attributes.ATTACK_DAMAGE) != null ? (float) self.getAttributeValue(Attributes.ATTACK_DAMAGE) : 1.0f;
        float damage = Math.max(HUNT_MIN_DAMAGE, base * HUNT_DAMAGE_MULTIPLIER) * Mth.lerp(lungePower, MIN_POWER_DAMAGE, 1.0f);
        return areClawsActive() ? damage * CLAWS_DAMAGE_BONUS : damage;
    }

    // ==========================================
    // UTIL / DATA
    // ==========================================

    /**
     * Players move client-side, so the new motion has to be sent to them.
     */
    private static void push(LivingEntity living, Vec3 motion) {
        living.setDeltaMovement(motion);
        living.hasImpulse = true;
        if (living instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            serverPlayer.setForcedPose(Pose.FALL_FLYING);
        }
        ChangedAnimationEvents.broadcastEntityAnimation(living, ChangedAddonAnimationEvents.LUNGE.get(), new LungeAnimationParameters(1, 1));
    }

    @Override
    public void readData(CompoundTag tag) {
        super.readData(tag);
        if (tag.contains("lungeMode")) selectedMode = LungeMode.byId(tag.getString("lungeMode"));
    }

    @Override
    public void saveData(CompoundTag tag) {
        super.saveData(tag);
        tag.putString("lungeMode", selectedMode.id);
    }
}