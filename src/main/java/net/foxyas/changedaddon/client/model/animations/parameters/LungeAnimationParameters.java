package net.foxyas.changedaddon.client.model.animations.parameters;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.client.animations.AnimationInstance;
import net.ltxprogrammer.changed.entity.animation.AnimationAssociation;
import net.minecraft.world.entity.LivingEntity;

public record LungeAnimationParameters(float speed, float maxTimeSpam,
                                       float startTime) implements IDynamicAnimationParameters {
    public static LungeAnimationParameters DEFAULT = new LungeAnimationParameters(1, 1.5f);
    public static LungeAnimationParameters FAST = new LungeAnimationParameters(2, 1.0f);
    public static LungeAnimationParameters SLOW = new LungeAnimationParameters(0.5f, 3);

    public static final Codec<LungeAnimationParameters> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("speed").forGetter(LungeAnimationParameters::speed),
                    Codec.FLOAT.fieldOf("maxTimeSpam").forGetter(LungeAnimationParameters::maxTimeSpam),
                    Codec.FLOAT.fieldOf("startTime").forGetter(LungeAnimationParameters::startTime)
            ).apply(instance, LungeAnimationParameters::new)
    );

    public LungeAnimationParameters(float speed, float maxTimeSpam) {
        this(speed, maxTimeSpam, 0);
    }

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

    @Override
    public float getPlayBackStartTime(AnimationInstance instance, LivingEntity hostEntity) {
        return Math.max(instance.computeTime(0), startTime);
    }

    @Override
    public float getPlayBackStartTime0(AnimationInstance instance, LivingEntity hostEntity) {
        return Math.max(instance.computeTime(0), startTime);
    }

    @Override
    public void onAnimationInstanceTickTime(LivingEntity livingEntity, AnimationInstance instance) {
        IAbstractChangedEntity.forEitherSafe(livingEntity).ifPresent(entity -> {
            entity.getAbilityInstanceSafe(ChangedAddonAbilities.LUNGE.get()).ifPresent(lungeAbilityInstance -> {
                if (lungeAbilityInstance.justHitAEntity) {
                    instance.setTime(Math.max(instance.computeTime(0), 0.55f));
                }
            });
        });
    }
}