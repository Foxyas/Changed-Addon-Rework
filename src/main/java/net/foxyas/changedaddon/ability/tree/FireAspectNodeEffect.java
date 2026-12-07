package net.foxyas.changedaddon.ability.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonNodeEffects;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.tree.NodeEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class FireAspectNodeEffect extends NodeEffect {
        public static final Codec<FireAspectNodeEffect> CODEC = RecordCodecBuilder.create(b -> b.group(
                Codec.INT.fieldOf("seconds").forGetter(e -> e.seconds)
        ).apply(b, FireAspectNodeEffect::new));

        public final int seconds;

        public FireAspectNodeEffect(int seconds) { this.seconds = seconds; }

        @Override
        public void gatherActiveEffects(IAbstractChangedEntity entity, Consumer<NodeEffect> sink) { sink.accept(this); }

        @Override
        public Codec<? extends NodeEffect> getCodec() { return ChangedAddonNodeEffects.FIRE_ASPECT_EFFECT.get(); }

        @Override
        public void buildDescription(Consumer<Component> out, boolean negate) {
                out.accept(Component.translatable("text." + ChangedAddonMod.MODID + ".node_effect.fire_aspect", seconds)
                        .withStyle(negate ? ChatFormatting.RED : ChatFormatting.GREEN));
        }
}