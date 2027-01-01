package net.foxyas.changedaddon.client.model.animations.parameters;

import net.ltxprogrammer.changed.client.animations.AnimationInstance;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.minecraft.world.entity.LivingEntity;

public interface IDynamicAnimationParameters extends AnimationParameters {

    default float getPlayBackStartTime(AnimationInstance instance, LivingEntity hostEntity) {
        return 0f;
    }

    default float getPlayBackStartTime0(AnimationInstance instance, LivingEntity hostEntity) {
        return 0f;
    }

    default void onAnimationInstanceTickTime(LivingEntity livingEntity, AnimationInstance instance) {

    }
}
