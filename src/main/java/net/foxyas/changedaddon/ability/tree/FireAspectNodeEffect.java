package net.foxyas.changedaddon.ability.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonNodeEffects;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.tree.NodeEffect;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class FireAspectNodeEffect extends NodeEffect {
    public static final Codec<FireAspectNodeEffect> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.INT.fieldOf("seconds").forGetter(e -> e.seconds)
    ).apply(b, FireAspectNodeEffect::new));

    public final int seconds;

    public FireAspectNodeEffect(int seconds) {
        this.seconds = seconds;
    }

    @Override
    public void gatherActiveEffects(IAbstractChangedEntity entity, Consumer<NodeEffect> sink) {
        sink.accept(this);
    }

    @Override
    public Codec<? extends NodeEffect> getCodec() {
        return ChangedAddonNodeEffects.FIRE_ASPECT_EFFECT.get();
    }

    @Override
    public void buildDescription(Consumer<Component> out, boolean negate) {
        super.buildDescription(out, negate);
        ResourceLocation key = ChangedRegistry.ABILITY_NODE_EFFECTS.getKey(this.getCodec());
        out.accept(Component.translatable("ability.node." + (key != null ? key.getNamespace() : ChangedAddonMod.MODID) + "." + (key != null ? key.getPath() : "fire_aspect") + ".desc", seconds)
                .withStyle(negate ? ChatFormatting.RED : ChatFormatting.GREEN));
    }

    @Mod.EventBusSubscriber(modid = ChangedAddonMod.MODID)
    public static class Handler {
        private Handler() {
        }

        @SubscribeEvent
        public static void onHurtVictim(LivingHurtEvent event) {
            LivingEntity victim = event.getEntity();

            if (event.getSource().getEntity() instanceof Player attacker) {
                AtomicInteger seconds = new AtomicInteger(0);
                ProcessTransfur.getPlayerTransfurVariantSafe(attacker).ifPresent(variant ->
                        variant.visitActiveNodeEffects(ChangedAddonNodeEffects.FIRE_ASPECT_EFFECT.get(),
                                fa -> seconds.accumulateAndGet(fa.seconds, Math::max)));
                if (seconds.get() > 0) {
                    int secs = ProtectionEnchantment.getFireAfterDampener(victim, seconds.get());
                    if (secs > 0) victim.setSecondsOnFire(secs);
                }
            }
        }
    }
}