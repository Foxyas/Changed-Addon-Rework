package net.foxyas.changedaddon.mixins.abilities.active;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.ability.api.IWheelKeyPressHandler;
import net.foxyas.changedaddon.configuration.ChangedAddonClientConfiguration;
import net.foxyas.changedaddon.entity.api.ChangedEntityExtension;
import net.foxyas.changedaddon.entity.api.IAlphaAbleEntity;
import net.foxyas.changedaddon.entity.api.IGrabberEntity;
import net.foxyas.changedaddon.init.ChangedAddonDamageSources;
import net.foxyas.changedaddon.network.packet.AbilityWheelKeyPressPacket;
import net.foxyas.changedaddon.network.packet.ExtraGrabDataSyncPacket;
import net.foxyas.changedaddon.util.EntityUtil;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.KeyReference;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@SuppressWarnings("AddedMixinMembersNamePattern")
@Mixin(value = GrabEntityAbilityInstance.class, remap = false)
public abstract class GrabEntityAbilityInstanceMixin extends AbstractAbilityInstance implements GrabEntityAbilityExtensor, IWheelKeyPressHandler {

    @Shadow
    public boolean suited;
    @Shadow
    @Nullable
    public LivingEntity grabbedEntity;
    @Shadow
    public float suitTransition;
    @Shadow
    public float grabStrength;
    @Shadow
    int instructionTicks;

    @Shadow
    public boolean useDown;

    @Shadow
    public KeyReference currentEscapeKey;

    @Shadow
    public boolean attackDown;

    @Shadow
    public abstract void releaseEntity(boolean applyDebuffs);

    @Shadow
    public abstract boolean suitEntity(LivingEntity entity);

    @Unique
    private boolean needToSyncGrabber;

    @Unique
    private UUID entityUUIDToTryAttachTo = null;

    @Unique
    private boolean safeMode = false;
    @Unique
    private int snuggleCooldown = 0;
    @Unique
    private boolean isSnugglingTight = false;

    @Unique
    private boolean transfurDamageMode = true;

    @Unique
    private boolean allowGrabTransfurred = false; // Default is false. it can be true using external code

    @Unique
    private boolean ableToEscape = true;

    public GrabEntityAbilityInstanceMixin(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    @Unique
    public void setAllowGrabTransfurred(boolean canGrabTransfurred) {
        this.allowGrabTransfurred = canGrabTransfurred;
    }

    @Override
    @Unique
    public boolean allowGrabTransfurred() {
        return allowGrabTransfurred;
    }

    @Override
    public void markNeedToSyncGrabber() {
        this.needToSyncGrabber = true;
    }

    @Override
    public void markGrabbedToTryReattach() {
        if (grabbedEntity == null) return;

        this.entityUUIDToTryAttachTo = grabbedEntity.getUUID();
    }

    @Override
    public UUID getEntityUUIDToTryAttachTo() {
        return entityUUIDToTryAttachTo;
    }

    @Override
    public boolean isAbleToEscape() {
        return ableToEscape;
    }

    @Override
    public void setAbleToEscape(boolean ableToEscape) {
        this.ableToEscape = ableToEscape;
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("isAbleToEscape", isAbleToEscape());
        if (!this.entity.getLevel().isClientSide()) this.sendPayload(tag);
    }

    @Inject(method = "saveData", at = @At("TAIL"))
    private void injectCustomData(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("safeMode", safeMode);
        tag.putBoolean("alreadySnuggledTight", isSnugglingTight);
        tag.putBoolean("allowGrabTransfurred", allowGrabTransfurred);
        if (!transfurDamageMode) { // don't put tag if the value is a default.
            tag.putBoolean("transfurDamageMode", transfurDamageMode);
        }
        tag.putBoolean("isAbleToEscape", isAbleToEscape());
    }

    @Inject(method = "readData", at = @At("TAIL"))
    private void readCustomData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("safeMode")) safeMode = tag.getBoolean("safeMode");
        if (tag.contains("alreadySnuggledTight")) isSnugglingTight = tag.getBoolean("alreadySnuggledTight");
        if (tag.contains("allowGrabTransfurred")) allowGrabTransfurred = tag.getBoolean("allowGrabTransfurred");
        if (tag.contains("transfurDamageMode")) transfurDamageMode = tag.getBoolean("transfurDamageMode");
        if (tag.contains("isAbleToEscape")) setAbleToEscape(tag.getBoolean("isAbleToEscape"));
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/entity/LivingEntityDataExtension;setGrabbedBy(Lnet/minecraft/world/entity/LivingEntity;)V"), method = "tickIdle")
    private void tickIdleAfterSetGrabbedBy(CallbackInfo ci) {
        if (needToSyncGrabber && !entity.getLevel().isClientSide) {
            if (!(grabbedEntity instanceof Player player)) {
                return;
            }

            GrabEntityPacket.GrabType grabType = GrabEntityPacket.GrabType.ARMS;
            if (this.suited) {
                grabType = GrabEntityPacket.GrabType.SUIT;
            }

            this.ability.setDirty(entity);
            Changed.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY.with(entity::getEntity), new GrabEntityPacket(entity.getEntity(), player, grabType));

            needToSyncGrabber = false;
        }
    }

    @Override
    public boolean isGrabbedUnableToBreath() {
        if (this.grabbedEntity != null && !this.transfurDamageMode) {
            return useDown && !suited;
        }


        return this.isSafeMode() && isSnugglingTight();
    }

    @Unique
    private GrabEntityAbilityInstance ChangedAddon$getSelf() {
        return (GrabEntityAbilityInstance) (Object) this;
    }

    @Override
    public LivingEntity grabber() {
        return ChangedAddon$getSelf().entity.getEntity();
    }

    @Override
    public boolean isSafeMode() {
        return safeMode;
    }

    @Override
    public void setSafeMode(boolean safeMode) {
        this.safeMode = safeMode;
    }

    @Override
    public void setSafeModeAuthoritative(boolean safeMode) {
        if (this.safeMode == safeMode)
            return;

        this.safeMode = safeMode;
        if (!entity.getLevel().isClientSide) {
            CompoundTag data = new CompoundTag();
            data.putBoolean("safeMode", safeMode);
            ChangedAddonMod.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY.with(entity::getEntity), new ExtraGrabDataSyncPacket(entity.getEntity().getId(), data));
        }
    }

    @Override
    public void setTransfurDamageMode(boolean transfurDamageMode) {
        this.transfurDamageMode = transfurDamageMode;
    }

    @Override
    public boolean isTransfurDamageMode() {
        return transfurDamageMode;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;releaseEntity(Z)V", ordinal = 1))
    private void stopDebuffsIfFriendlyModeFromHoldingKeyRelease(GrabEntityAbilityInstance instance, boolean applyDebuffs, Operation<Void> original) {
        if (this.isSafeMode()) {
            original.call(instance, false);
            return;
        }
        original.call(instance, applyDebuffs);
    }

    @WrapOperation(method = "tickIdle", at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;releaseEntity(Z)V", ordinal = 1))
    private void stopDebuffsIfFriendlyModeFromNaturalRelease(GrabEntityAbilityInstance instance, boolean applyDebuffs, Operation<Void> original) {
        if (this.isSafeMode()) {
            original.call(instance, false);
            return;
        }
        original.call(instance, applyDebuffs);
    }

    @Inject(method = "tickIdle", at = @At(value = "HEAD"), cancellable = true)
    private void tickIdleHook(CallbackInfo ci) {
        if (!isSafeMode()) return;
        if (this.isSnugglingTight()) {
            // TODO: maybe make hugs heal targets?
        }
    }

    @Inject(method = "tickIdle", at = @At(value = "HEAD"), cancellable = true)
    private void tickSendKeyBindInfo(CallbackInfo ci) {
        Level level = entity.getLevel();
        if (level.isClientSide()) {
            if (ChangedAddonClientConfiguration.GRAB_ABILITY_KEY_INFO.get() && this.currentEscapeKey != null) {
                this.entity.displayClientMessage(this.currentEscapeKey.getName(level), true);
            }
        }
    }

    @Inject(method = "tickIdle", at = @At(value = "HEAD"), cancellable = true)
    private void tickSnuggleCooldown(CallbackInfo ci) {
        if (!isSafeMode()) return;
        if (snuggleCooldown > 0) snuggleCooldown--;
    }

    @Inject(method = "tickIdle", at = @At(value = "TAIL"), cancellable = true)
    private void setGrabStrengthAtMaxIfGrabberCanAlwaysHold(CallbackInfo ci) {
        if (ChangedAddon$getSelf().entity.getChangedEntity() instanceof ChangedEntityExtension changedEntityExtension
                && changedEntityExtension.shouldAlwaysHoldInGrab(grabbedEntity, ChangedAddon$getSelf())) {
            this.grabStrength = 1;
        }
    }

    @ModifyExpressionValue(method = "tickIdle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;canSuit()Z",
                    ordinal = 2,
                    shift = At.Shift.BY
            ))
    private boolean manuallyProgressSuit(boolean original) {
        return original || isSafeMode();
    }


    @Inject(method = "tickIdle", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", remap = true, shift = At.Shift.BY), cancellable = true)
    private void cancelSuit(CallbackInfo ci) {
        if (!isSafeMode()) return;
        ci.cancel();

        //This is in client side somehow
        if (ChangedAddon$getSelf().getController().getHoldTicks() >= 2) {
            this.suitTransition -= 0.25f;
            this.setSnugglingTight(false);
        }

        if (this.suitTransition >= 3) {
            this.suitTransition = 3.0F;
            this.suited = false;

            if (!(grabbedEntity instanceof Player player)) {
                this.grabStrength = 1;
            }

            if (grabbedEntity != null) {
                if (!isSnugglingTight()) {
                    this.runTightHug(this.grabbedEntity);
                    setSnugglingTight(true); // client state change
                    if (entity.getEntity() instanceof Player player) {
                        if (player.level().isClientSide()) {
                            Changed.PACKET_HANDLER.sendToServer(GrabEntityPacket.suitGrab(player, this.grabbedEntity));
                        }
                    }

//                    CompoundTag tag = new CompoundTag();
//                    tag.putBoolean("runTightHug", true); // Dummy data, it doesn't care which value we use here.
//                    sendPayload(tag);
//                    this.ability.setDirty(entity);
//
//                    // call tightHug in client then notify the server to do the same.
//                    // mark this ability as dirty so it request a sync.
                }
            }

        } else {
            this.isSnugglingTight = false;
        }
    }

    @Inject(method = "tickIdle", at = @At(value = "TAIL"), cancellable = true)
    private void checkSnugglingTight(CallbackInfo ci) {
        if (ChangedAddon$getSelf().getController().getHoldTicks() >= 2) {
            this.setSnugglingTight(false);
        }
    }

    @WrapOperation(method = "suitEntity", at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;setPlayerTransfurVariant(Lnet/minecraft/world/entity/player/Player;Lnet/ltxprogrammer/changed/entity/variant/TransfurVariant;Lnet/ltxprogrammer/changed/entity/TransfurContext;FZLjava/util/function/Consumer;)Lnet/ltxprogrammer/changed/entity/variant/TransfurVariantInstance;"))
    private TransfurVariantInstance<?> syncAlphaGene(Player player, TransfurVariant<?> ogVariant, TransfurContext context, float progress, boolean temporaryFromSuit, Consumer<TransfurVariantInstance<?>> preProcess, Operation<TransfurVariantInstance<?>> original) {
        if (this.entity.getChangedEntity() instanceof IAlphaAbleEntity alphaSource) {
            return ProcessTransfur.setPlayerTransfurVariant(player, ogVariant, context, progress, temporaryFromSuit, preProcess.andThen((transfurVariantInstance) -> {
                if (transfurVariantInstance.getChangedEntity() instanceof IAlphaAbleEntity alphaTarget) {
                    alphaTarget.setAlpha(alphaSource.isAlpha());
                    alphaTarget.setAlphaScale(alphaSource.alphaAdditionalScale());
                }
            }));
        }
        return original.call(player, ogVariant, context, progress, temporaryFromSuit, preProcess);
    }


    @Inject(method = "suitEntity", at = @At(value = "HEAD"), cancellable = true)
    private void cancelSuitEntity(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.safeMode) {
            cir.cancel();
            grabStrength = 1.0F;
            if (!isSnugglingTight() && this.grabbedEntity != null && this.grabbedEntity.is(entity)) {
                this.runTightHug(this.grabbedEntity);
            }
        }
    }

    @Inject(method = "releaseEntity", at = @At(value = "HEAD"), cancellable = true)
    private void clearIsSnugglingState(boolean applyDebuffs, CallbackInfo ci) {
        if (this.safeMode) {
            setSnugglingTight(false);
        }
    }

    @ModifyExpressionValue(method = "isGrabbedInvalid", at = @At(value = "INVOKE",
            target = "Lnet/ltxprogrammer/changed/entity/variant/TransfurVariantInstance;isTemporaryFromSuit()Z"))
    private boolean allowGrabTransfurredPlayers(boolean original, @Local(name = "player") Player player) {
        if (canGrabEntity(player)) {
            return true;
        }
        return original;
    }

    @ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;isPlayerTransfurred(Lnet/minecraft/world/entity/player/Player;)Z"),
            method = "getHoveredEntity")
    private boolean allowTfedGrab(boolean original, @Local(name = "targetPlayer") Player targetPlayer) {

        return !this.canGrabEntity(targetPlayer) && original;
    }

    @ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;is(Lnet/minecraft/tags/TagKey;)Z", remap = true),
            method = "getHoveredEntity")
    private boolean ignoreTagCheck(boolean original, @Local(name = "livingEntity") LivingEntity livingEntity) {

        return this.canGrabEntity(livingEntity) || original;
    }

    @Override
    public boolean isAlreadySnuggled() {
        return snuggleCooldown > 0;
    }

    @Override
    public void setSnuggled(boolean value) {
        this.snuggleCooldown = value ? SNUGGLED_COOLDOWN : 0;
    }

    @Override
    public boolean isSnugglingTight() {
        return isSnugglingTight;
    }

    @Override
    public void setSnugglingTight(boolean value) {
        this.isSnugglingTight = value;
    }

    @Inject(method = "handleInstructions", at = @At("HEAD"), cancellable = true)
    private void handleSafeModeInstructions(Level level, CallbackInfo ci) {
        if (level.isClientSide() && this.isSafeMode()) {
            ci.cancel();
            if (this.instructionTicks == 180) {
                ChangedAddon$getSelf().entity.displayClientMessage(Component.translatable("ability.changed_addon.grab_entity.extender.how_to_release", KeyReference.ABILITY.getName(level)), true);
            } else if (this.instructionTicks == 120) {
                ChangedAddon$getSelf().entity.displayClientMessage(Component.translatable("ability.changed_addon.grab_entity.extender.how_to_hug", KeyReference.ATTACK.getName(level)), true);
            } else if (this.instructionTicks == 60) {
                ChangedAddon$getSelf().entity.displayClientMessage(Component.translatable("ability.changed_addon.grab_entity.extender.how_to_hug.tightly", KeyReference.USE.getName(level)), true);
            }

            if (this.instructionTicks > 0) {
                --this.instructionTicks;
            }

            if (this.instructionTicks < 0) {
                ++this.instructionTicks;
            }
        }
    }

    @WrapOperation(
            method = "tickIdle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;progressTransfur(Lnet/minecraft/world/entity/LivingEntity;Lnet/ltxprogrammer/changed/entity/ai/LatexAssimilationDecision;)Z"
            )
    )
    private boolean changedAddon$disableProgressTransfur(LivingEntity entity, LatexAssimilationDecision<?> decision, Operation<Boolean> original) {
        if (safeMode && grabbedEntity != null) {
            // Safe mode -> nunca aplica transfur
            if (!isAlreadySnuggled()) {
                this.runHug(grabbedEntity);
            }
            return false;
        }
        // comportamento normal
        return original.call(entity, decision);
    }


    /**
     * Modify the computed keyStrength value during escape handling.
     * You can adjust or completely override it here.
     *
     * @param keyStrength The computed keyStrength value
     * @return The modified keyStrength
     */
    @ModifyVariable(
            method = "lambda$handleEscape$10",
            at = @At(
                    value = "STORE" /*,
                    ordinal = 0 // ordinal 0 = first float stored in that method*/
            ),
            name = "keyStrength"
    )
    private float changedaddon$modifyKeyStrength(float keyStrength,
                                                 @Local(argsOnly = true) float entityGrabStrengthDecay,
                                                 @Local(name = "trustStrength") float trustStrength
    ) {
        if (this.grabbedEntity != null) {
            float analogicPercent = 0;

            List<EquipmentSlot> armorSlots = Arrays.stream(EquipmentSlot.values()).filter((equipmentSlot -> equipmentSlot.getType() == EquipmentSlot.Type.ARMOR)).toList();

            for (EquipmentSlot slot : armorSlots) {
                ItemStack itemBySlot = this.grabbedEntity.getItemBySlot(slot);
                int enchantmentLevel = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.THORNS, itemBySlot);
                if (enchantmentLevel <= 0) continue;

                analogicPercent += (float) enchantmentLevel / Enchantments.THORNS.getMaxLevel();
            }

            if (analogicPercent > 0) {
                return (entityGrabStrengthDecay * (1 + analogicPercent)) * trustStrength;
            } else {
                return keyStrength;
            }
        }


        return keyStrength;
    }


    @ModifyReturnValue(
            method = "makeAssimilationDecision",
            at = @At("RETURN")
    )
    private LatexAssimilationDecision<?> makeLatexAssimilationNullIfChokeModeOn(LatexAssimilationDecision<?> original) {
        if (!this.isTransfurDamageMode() && !isSafeMode()) {
            return null;
        } else return original;
    }

    @ModifyExpressionValue(
            method = "tickIdle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;makeAssimilationDecision()Lnet/ltxprogrammer/changed/entity/ai/LatexAssimilationDecision;",
                    shift = At.Shift.BY
            )
    )
    private LatexAssimilationDecision<?> handleChokeDamage(
            LatexAssimilationDecision<?> original
    ) {
        if (original == null) {
            if (grabbedEntity == null) return original;
            LivingEntity grabber = entity.getEntity();
            float grabberStrength = (float) grabber.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float damageAmount = grabberStrength * (this.suited ? 1.25f : 0.85f);
            if (this.attackDown && this.useDown && this.suited) {
                tryCausingChokeDamage(grabber, damageAmount);
                return null;
            }

            if (this.attackDown && !this.suited) {
                tryCausingChokeDamage(grabber, damageAmount);
                return null;
            }
        }
        return original;
    }

    @Override
    public void acceptPayload(CompoundTag tag) {
        super.acceptPayload(tag);
        if (tag.contains("isAbleToEscape")) setAbleToEscape(tag.getBoolean("isAbleToEscape"));

//        if (tag.contains("runTightHug") && this.grabbedEntity != null) {
//            this.runTightHug(this.grabbedEntity);
//        }
    }

    @WrapOperation(
            method = "tickIdle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;handleEscape()V"
            )
    )
    private void stopEscaping(
            GrabEntityAbilityInstance instance, Operation<Void> original
    ) {
        if (isAbleToEscape()) {
            original.call(instance);
        }
    }

    @Override
    public void tryCausingChokeDamage(LivingEntity grabber, float damageAmount) {
        Consumer<LivingEntity> afterDamage = (livingEntity) -> {
            grabber.level().playSound(null, grabbedEntity.getX(), grabbedEntity.getY(), grabbedEntity.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1, 0.55f);
            if (grabbedEntity.isDeadOrDying()) {
                if (this.suited) {
                    grabbedEntity.setInvisible(true);
                }
                this.releaseEntity(false);
            }
        };

        if (grabbedEntity == null) return;
        DamageSource source = ChangedAddonDamageSources.CHOKE.source(grabber, EntityUtil.getMouthPosition(grabbedEntity));

        if (this.suited) {
            source = ChangedAddonDamageSources.CONSTRICTION.source(grabber);
        }

        if (grabber instanceof IGrabberEntity.ICanChokePlayers canChokePlayers) {
            source = canChokePlayers.getChokeDamageSource(grabber.level());

            if (canChokePlayers.doChokeDamage(grabbedEntity, source, damageAmount)) {
                afterDamage.accept(grabbedEntity);
            }
        } else {
            if (grabbedEntity.hurt(source, damageAmount)) {
                afterDamage.accept(grabbedEntity);
            }
        }
    }

    @Override
    public boolean isWheelKeyPressedValid(Player player, boolean isMouse, int keyPressed, int action, int modifiers) {
        if (isMouse) {
            boolean isKeyValid = keyPressed == GLFW.GLFW_MOUSE_BUTTON_RIGHT || keyPressed == GLFW.GLFW_MOUSE_BUTTON_MIDDLE;
            return isKeyValid && action == GLFW.GLFW_PRESS;
        }
        return false;
    }

    @Override
    public void onServerProcessWheelKeyPressed(Player player, boolean isMouse, int keyPressed, int action, int modifiers) {
        if (isWheelKeyPressedValid(player, isMouse, keyPressed, action, modifiers)) {
            // Bitwise check ensures holding Caps/Num Lock won't break Shift detection
            boolean isShiftDown = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;

            if (isShiftDown) {
                this.setTransfurDamageMode(!this.isTransfurDamageMode());
                if (!player.level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("key.changed_addon.turn_off_transfur.grab_transfur_damage_mode", transfurDamageMode), true);
                }
            } else {
                this.setSafeMode(!this.isSafeMode());
                if (!player.level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("key.changed_addon.turn_off_transfur.grab_safe_mode", safeMode), true);
                }
            }
        }
    }

    @Override
    public boolean onClientWheelKeyPressed(Player player, boolean isMouse, int keyPressed, int action, int modifiers) {
        if (isWheelKeyPressedValid(player, isMouse, keyPressed, action, modifiers)) {
            // Bitwise check ensures holding Caps/Num Lock won't break Shift detection
            boolean isShiftDown = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;

            if (isShiftDown) {
                this.setTransfurDamageMode(!this.isTransfurDamageMode());
            } else {
                this.setSafeMode(!this.isSafeMode());
            }
            ChangedAddonMod.PACKET_HANDLER.sendToServer(new AbilityWheelKeyPressPacket(keyPressed, action, modifiers, isMouse, ability));
            return true;
        }
        return false;
    }


    /* OLD CODE. MAYBE WILL BE USEFULLY LATER IN THE FUTURE.
    @Inject(method = "readData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;", shift = At.Shift.AFTER))
    private void grabbedHardSetHook(CompoundTag tag, CallbackInfo ci) {
        if (this.grabbedEntity == null) {
            UUID entityUUID = tag.getUUID("GrabbedEntity");
            Entity entityByUUID = PlayerUtil.GlobalEntityUtil.getEntityByUUID(entity.getLevel(), entityUUID);
            if (entityByUUID instanceof LivingEntity grabbed) {
                LivingEntity grabber = this.entity.getEntity();
                if (grabber.distanceToSqr(grabbed) >= 16) {
                    grabbed.setPos(grabber.position());
                } else {
                    grabber.setPos(grabbed.position());
                }
                this.grabbedEntity = grabbed;
                needToSyncGrabber = grabbedEntity instanceof Player;
            } else {
                entityUUIDToTryAttachTo = entityUUID;
            }
        }
    }

    @Inject(at = @At(value = "HEAD"), method = "tickIdle")
    private void tickIdleTryCatchGrabberFromKnowUUID(CallbackInfo ci) {
        if (!entity.getLevel().isClientSide) {
            if (entityUUIDToTryAttachTo != null && this.grabbedEntity == null) {
                Entity entityByUUID = PlayerUtil.GlobalEntityUtil.getEntityByUUID(entity.getLevel(), entityUUIDToTryAttachTo);
                if (entityByUUID instanceof LivingEntity grabbed) {
                    LivingEntity grabber = this.entity.getEntity();
                    if (grabber.distanceToSqr(grabbed) >= 16 * 16) {
                        return;
                    }
                    grabber.setPos(grabbed.position());
                    this.grabbedEntity = grabbed;
                    entityUUIDToTryAttachTo = null;
                    needToSyncGrabber = grabbedEntity instanceof Player;
                    this.entity.getEntity().resetFallDistance();
                }
            }
        }
    }
*/
}
