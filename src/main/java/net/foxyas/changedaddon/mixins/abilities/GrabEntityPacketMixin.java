package net.foxyas.changedaddon.mixins.abilities;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.init.ChangedAddonSoundEvents;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GrabEntityPacket.class, remap = false)
public class GrabEntityPacketMixin {

    @Shadow
    @Final
    public GrabEntityPacket.GrabType type;

    @Shadow
    @Final
    public int sourceEntity;

    @ModifyExpressionValue(
            method = "lambda$handle$4",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;isPlayerNotLatex(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean changedAddon$overrideIsPlayerNotLatex(boolean original) {
        return false;
    }

    @WrapOperation(
            method = "lambda$handle$2",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/init/ChangedSounds;broadcastSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraftforge/registries/RegistryObject;FF)V", shift = At.Shift.BY
            )
    )
    private void changedAddon$playSound(Entity entity,
                                        RegistryObject<SoundEvent> event,
                                        float volume,
                                        float pitch,
                                        Operation<Void> original,
                                        @Local(argsOnly = true) TransfurVariantInstance<?> variant) {
        if (this.type != GrabEntityPacket.GrabType.RELEASE) {
            GrabEntityAbilityInstance ability = variant.getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());
            if (ability instanceof GrabEntityAbilityExtensor abilityExtensor && abilityExtensor.isSafeMode()) {
                original.call(entity, ChangedAddonSoundEvents.PLUSHY_SOUND, 1f, 1f);
            }
        }
    }

    @ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;is(Lnet/minecraft/tags/TagKey;)Z", remap = true),
            method = "lambda$handle$4")
    private boolean ignoreTagCheck(boolean original, @Local(name = "livingTarget") LivingEntity livingTarget, @Local(name = "sender") ServerPlayer sender) {
        if (sender.getId() != sourceEntity) return original;

        if (!ProcessTransfur.isPlayerTransfurred(sender)) return original;

        IAbstractChangedEntity iAbstractChangedEntity = IAbstractChangedEntity.forPlayer(sender);
        GrabEntityAbilityInstance abilityInstance = iAbstractChangedEntity.getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());
        if (abilityInstance == null) return original;

        return ((GrabEntityAbilityExtensor) abilityInstance).canGrabEntity(livingTarget) || original;
    }

    @WrapOperation(
            method = "lambda$handle$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/ability/GrabEntityAbilityInstance;suitEntity(Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private boolean changedAddon$safeModeSuit$Client(
            GrabEntityAbilityInstance instance,
            LivingEntity entity,
            Operation<Boolean> original
    ) {
        if (this.type == GrabEntityPacket.GrabType.SUIT && instance instanceof GrabEntityAbilityExtensor extensor) {
            if (extensor.isSafeMode() && !extensor.isSnugglingTight()) {
                extensor.runTightHug(entity);
                return false;
            }
        }
        return original.call(instance, entity);
    }

    @WrapOperation(
            method = "lambda$handle$2",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/ltxprogrammer/changed/ability/GrabEntityAbilityInstance;suitEntity(Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private boolean changedAddon$safeModeSuit$Server(
            GrabEntityAbilityInstance instance,
            LivingEntity entity,
            Operation<Boolean> original
    ) {
        if (this.type == GrabEntityPacket.GrabType.SUIT && instance instanceof GrabEntityAbilityExtensor extensor) {
            if (extensor.isSafeMode() && !extensor.isSnugglingTight()) {
                extensor.runTightHug(entity);
                return false;
            }
        }
        return original.call(instance, entity);
    }
}
