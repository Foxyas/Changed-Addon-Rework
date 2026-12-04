package net.foxyas.changedaddon.mixins.entity.changedEntity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.foxyas.changedaddon.entity.api.IDynamicOwnerGrabControl;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.ai.favors.SuitOwnerFavor;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SuitOwnerFavor.class, remap = false)
public class SuitOwnerFavorMixin {

    @WrapOperation(
            method = "tickSelectedFavor", // method that contains the ifs
            at = @At(
                    value = "FIELD",
                    target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;grabbedHasControl:Z",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void changedaddon$control(GrabEntityAbilityInstance instance, boolean value,
                                      Operation<Void> original,
                                      @Local(argsOnly = true) ChangedEntity entity) {
        if (entity instanceof IDynamicOwnerGrabControl ownerGrabControl && ownerGrabControl.forceOwnerGrabControl()) {
            original.call(instance, value);
        }
    }

    @WrapOperation(
            method = "tickSelectedFavor",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/ltxprogrammer/changed/ability/active/GrabEntityAbilityInstance;suited:Z",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void changedaddon$suit(GrabEntityAbilityInstance instance, boolean value,
                              Operation<Void> original,
                              @Local(argsOnly = true) ChangedEntity entity) {
        if (entity instanceof IDynamicOwnerGrabControl ownerGrabControl && ownerGrabControl.forceOwnerGrabSuit()) {
            original.call(instance, value);
        }
    }
}
