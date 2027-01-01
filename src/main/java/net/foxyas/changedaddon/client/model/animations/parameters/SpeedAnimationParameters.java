package net.foxyas.changedaddon.client.model.animations.parameters;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.ltxprogrammer.changed.entity.animation.AnimationAssociation;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.minecraft.world.entity.LivingEntity;

public record SpeedAnimationParameters(float speed, float maxTimeSpam) implements AnimationParameters {
    public static SpeedAnimationParameters DEFAULT = new SpeedAnimationParameters(1, 1.5f);
    public static SpeedAnimationParameters FAST = new SpeedAnimationParameters(2, 1.0f);
    public static SpeedAnimationParameters SLOW = new SpeedAnimationParameters(0.5f, 3);

    public static final Codec<SpeedAnimationParameters> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("speed").forGetter(SpeedAnimationParameters::speed),
                    Codec.FLOAT.fieldOf("maxTimeSpam").forGetter(SpeedAnimationParameters::maxTimeSpam)
            ).apply(instance, SpeedAnimationParameters::new)
    );

    @Override
    public AnimationAssociation.Match matchesAssociation(AnimationAssociation association) {
        return AnimationAssociation.Match.DEFAULT;
    }

    @Override
    public boolean shouldEndAnimation(LivingEntity livingEntity, float totalTime) {
        return totalTime > maxTimeSpam;
    }

    @Override
    public boolean shouldLoop(LivingEntity livingEntity, float totalTime) {
        return false;
    }

    @Override
    public float getPlaybackSpeed(LivingEntity livingEntity, float totalTime) {
        return speed;
    }
}