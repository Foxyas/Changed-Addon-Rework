package net.foxyas.changedaddon.ability.tree;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonNodeEffects;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.tree.NodeEffect;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class DamageResistanceNodeEffect extends NodeEffect {

    /**
     * Modular entry representing either a DamageType Tag (e.g. "#minecraft:is_fire")
     * or a specific DamageType Key (e.g. "minecraft:in_fire").
     */
    public record DamageEntry(Either<TagKey<DamageType>, ResourceKey<DamageType>> target) {
        public static final Codec<DamageEntry> CODEC = Codec.either(
                TagKey.hashedCodec(Registries.DAMAGE_TYPE),
                ResourceKey.codec(Registries.DAMAGE_TYPE)
        ).xmap(DamageEntry::new, DamageEntry::target);

        public static DamageEntry ofTag(TagKey<DamageType> tag) {
            return new DamageEntry(Either.left(tag));
        }

        public static DamageEntry ofType(ResourceKey<DamageType> type) {
            return new DamageEntry(Either.right(type));
        }

        public boolean matches(DamageSource source) {
            return target.map(source::is, source::is);
        }

        public ResourceLocation getId() {
            return target.map(TagKey::location, ResourceKey::location);
        }

        public boolean isTag() {
            return target.left().isPresent();
        }
    }

    public static final Codec<DamageResistanceNodeEffect> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.FLOAT.fieldOf("factor").forGetter(e -> e.factor),
            DamageEntry.CODEC.listOf().fieldOf("damageTypes").forGetter(e -> e.damageTypes)
    ).apply(b, DamageResistanceNodeEffect::new));

    public final float factor;
    public final List<DamageEntry> damageTypes;

    public DamageResistanceNodeEffect(float factor, List<DamageEntry> damageTypes) {
        this.factor = factor;
        this.damageTypes = damageTypes;
    }

    @Override
    public void gatherActiveEffects(IAbstractChangedEntity entity, Consumer<NodeEffect> sink) {
        sink.accept(this);
    }

    @Override
    public Codec<? extends NodeEffect> getCodec() {
        return ChangedAddonNodeEffects.DAMAGE_RESISTANCE_EFFECT.get();
    }

    @Override
    public void buildDescription(Consumer<Component> out, boolean negate) {
        super.buildDescription(out, negate);
        ResourceLocation key = ChangedRegistry.ABILITY_NODE_EFFECTS.getKey(this.getCodec());

        // Formats a comma-separated list of entries for the tooltip description
        String combinedIds = damageTypes.stream()
                .map(d -> (d.isTag() ? "#" : "") + d.getId())
                .collect(Collectors.joining(", "));

        out.accept(Component.translatable("ability.node." + (key != null ? key.getNamespace() : ChangedAddonMod.MODID) + "." + (key != null ? key.getPath() : "damage_resistance") + ".desc",
                        combinedIds, (int) (factor * 100))
                .withStyle(negate ? ChatFormatting.RED : ChatFormatting.GREEN));
    }

    @Mod.EventBusSubscriber(modid = ChangedAddonMod.MODID)
    public static class Handler {
        private Handler() {
        }

        @SubscribeEvent
        public static void onHurt(LivingHurtEvent event) {
            LivingEntity victim = event.getEntity();

            if (victim instanceof Player player) {
                AtomicReference<Float> totalReduction = new AtomicReference<>(0f);
                ProcessTransfur.getPlayerTransfurVariantSafe(player).ifPresent(variant ->
                        variant.visitActiveNodeEffects(ChangedAddonNodeEffects.DAMAGE_RESISTANCE_EFFECT.get(),
                                dr -> {
                                    // Loop through all entries in the list; if any matches, apply reduction
                                    for (DamageEntry entry : dr.damageTypes) {
                                        if (entry.matches(event.getSource())) {
                                            totalReduction.updateAndGet(v -> v + dr.factor);
                                            break; // Stop checking once one entry in this node matches
                                        }
                                    }
                                }));
                if (totalReduction.get() > 0f) {
                    if (totalReduction.get() >= 1f) {
                        event.setCanceled(true);
                        return;
                    }
                    event.setAmount(event.getAmount() * (1f - Math.min(totalReduction.get(), 1f)));
                }
            }
        }
    }
}