package net.foxyas.changedaddon.ability.active.handle;

import net.foxyas.changedaddon.ability.active.DodgeAbilityInstance;
import net.foxyas.changedaddon.client.model.animations.parameters.DodgeAnimationParameters;
import net.foxyas.changedaddon.client.particle.EntityModelFadeParticleOptions;
import net.foxyas.changedaddon.init.ChangedAddonAnimationEvents;
import net.foxyas.changedaddon.init.ChangedAddonParticleTypes;
import net.foxyas.changedaddon.util.ParticlesUtil;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;
import java.util.List;
import java.util.function.Supplier;

public final class DodgeAbilityAnimationsHandle {

    public static final Color FADE_COLOR = new Color(96, 96, 96);
    private static final Vec3 FADE_MOTION = new Vec3(0, 1, 0);
    private static final float FADE_ALPHA = 0.25f;

    private static final List<Supplier<? extends AnimationEvent<DodgeAnimationParameters>>> DODGE_EVENTS = List.of(
            ChangedAddonAnimationEvents.DODGE_LEFT,
            ChangedAddonAnimationEvents.DODGE_RIGHT,
            ChangedAddonAnimationEvents.DODGE_WEAVE_LEFT,
            ChangedAddonAnimationEvents.DODGE_WEAVE_RIGHT,
            ChangedAddonAnimationEvents.DODGE_DOWN_LEFT,
            ChangedAddonAnimationEvents.DODGE_DOWN_RIGHT
    );

    public static void applyDodgeAnimations(DodgeAbilityInstance instance) {
        LivingEntity dodger = instance.entity.getEntity();
        if (!instance.getDodgeType().willPlayDodgeAnimation(dodger)) {
            return;
        }
        broadcastDodgeAnimation(dodger, pickRandomEvent(dodger), DodgeAnimationParameters.DEFAULT);
        spawnFadeParticle(dodger);
    }

    public static void executeRandomDodgeAnimation(LivingEntity dodger) {
        executeRandomDodgeAnimation(dodger, DodgeAnimationParameters.DEFAULT);
    }

    public static void executeRandomDodgeAnimation(LivingEntity dodger, DodgeAnimationParameters params) {
        broadcastDodgeAnimation(dodger, pickRandomEvent(dodger), params);
    }

    public static void executeRandomDodgeAnimationWithFade(LivingEntity dodger) {
        executeRandomDodgeAnimationWithFade(dodger, DodgeAnimationParameters.DEFAULT);
    }

    public static void executeRandomDodgeAnimationWithFade(LivingEntity dodger, DodgeAnimationParameters params) {
        broadcastDodgeAnimation(dodger, pickRandomEvent(dodger), params);
        spawnFadeParticle(dodger);
    }

    public static void spawnFadeParticle(LivingEntity dodger) {
        if (!(dodger.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 particlePos = dodger.position().add(0, 1.425f, 0);
        EntityModelFadeParticleOptions option = ChangedAddonParticleTypes.entityModelFade(
                dodger, FADE_COLOR.getRGB(), FADE_ALPHA
        );
        ParticlesUtil.sendParticles(serverLevel, option, particlePos, FADE_MOTION, 0, 0.1f);
    }

    private static <T extends AnimationParameters> void broadcastDodgeAnimation(
            LivingEntity dodger,
            AnimationEvent<T> event,
            T params
    ) {
        ChangedAnimationEvents.broadcastEntityAnimation(dodger, event, params);
    }

    private static void playDodgeSound(LivingEntity dodger) {
        ChangedSounds.broadcastSound(dodger, ChangedSounds.CARDBOARD_BOX_OPEN, 2.5f, 1);
    }

    private static AnimationEvent<DodgeAnimationParameters> pickRandomEvent(LivingEntity dodger) {
        return DODGE_EVENTS.get(dodger.getRandom().nextInt(DODGE_EVENTS.size())).get();
    }
}