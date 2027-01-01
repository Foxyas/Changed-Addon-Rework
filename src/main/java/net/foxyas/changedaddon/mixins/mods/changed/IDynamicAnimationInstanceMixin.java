package net.foxyas.changedaddon.mixins.mods.changed;

import com.llamalad7.mixinextras.sugar.Local;
import net.foxyas.changedaddon.client.model.animations.parameters.IDynamicAnimationParameters;
import net.ltxprogrammer.changed.client.animations.AnimationDefinition;
import net.ltxprogrammer.changed.client.animations.AnimationInstance;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(value = AnimationInstance.class, remap = false)
public class IDynamicAnimationInstanceMixin {

    @Shadow
    @Final
    private @NotNull AnimationParameters parameters;

    @Shadow
    @Final
    private @NotNull LivingEntity hostEntity;

    @Shadow
    private float time;

    @Shadow
    private float timeO;

    @Inject(method = "<init>*", at = @At("TAIL"), remap = true)
    private void setStartTimeHook(CallbackInfo ci,
                                  @Local(argsOnly = true) AnimationDefinition animation,
                                  @Local(argsOnly = true, ordinal = 0) LivingEntity hostEntity,
                                  @Local(argsOnly = true) @Nullable AnimationParameters parameters) {
        if (parameters instanceof IDynamicAnimationParameters iDynamicAnimationParameters) {
            AnimationInstance instance = (AnimationInstance) (Object) this;
            this.timeO = iDynamicAnimationParameters.getPlayBackStartTime0(instance, hostEntity);
            this.time = iDynamicAnimationParameters.getPlayBackStartTime(instance, hostEntity);
        }
    }

    @Inject(method = "tickTime", at = @At("TAIL"))
    private void tickTimeHook(CallbackInfo ci) {
        if (this.parameters instanceof IDynamicAnimationParameters iDynamicAnimationParameters) {
            iDynamicAnimationParameters.onAnimationInstanceTickTime(this.hostEntity, (AnimationInstance) (Object) this);
        }
    }
}
