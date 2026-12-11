package net.foxyas.changedaddon.util;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.tree.PartialNode;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAbilityTrees;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static net.ltxprogrammer.changed.ability.tree.PartialNode.*;

/**
 * Registers transfur variants and remembers what the rest of the mod needs to know about them:
 * which tags they belong to (consumed by the tags datagen provider) and which variant is the boss
 * version of which.
 *
 * <pre>{@code
 * RegistryObject<TransfurVariant<WolfyEntity>> WOLFY =
 *         registrar.variant("form_wolfy", ChangedAddonEntities.WOLFY)
 *                 .configure(b -> b.breatheMode(TransfurVariant.BreatheMode.NORMAL).scares(List.of()))
 *                 .nightVision()
 *                 .tag(HAS_NO_DIET)
 *                 .register();
 * }</pre>
 *
 * Everything passed to {@link Entry#configure} runs lazily, in call order, when the registry is populated.
 * That means {@code .get()} calls (sounds, abilities) are safe, and ability order is exactly the order of the chain.
 */
public final class TransfurVariantRegistrar {

    private final DeferredRegister<TransfurVariant<?>> registry;
    // Tags are held as suppliers: the tag keys can't be created while the mod is still constructing (registries don't exist yet).
    private final List<Tagging> tagged = new ArrayList<>();
    private final Map<RegistryObject<? extends TransfurVariant<?>>, RegistryObject<? extends TransfurVariant<?>>> bossVersions = new LinkedHashMap<>();

    public TransfurVariantRegistrar(DeferredRegister<TransfurVariant<?>> registry) {
        this.registry = registry;
    }

    /** Starts a variant for an already-registered entity type. */
    public <T extends ChangedEntity> Entry<T> variant(String name, RegistryObject<EntityType<T>> entity) {
        return new Entry<>(this, name, entity);
    }

    // ------------------------------------------------------------------ queries ------------------------------------------------------------------ //

    /** Data-gen side: every tag that has at least one variant declared with {@link Entry#tag}, with the keys of those variants. */
    public void forEachTag(BiConsumer<TagKey<TransfurVariant<?>>, List<ResourceKey<TransfurVariant<?>>>> consumer) {
        Map<TagKey<TransfurVariant<?>>, List<ResourceKey<TransfurVariant<?>>>> grouped = new LinkedHashMap<>();
        for (Tagging tagging : tagged) {
            grouped.computeIfAbsent(tagging.tag().get(), key -> new ArrayList<>()).add(keyOf(tagging.variant()));
        }
        grouped.forEach(consumer);
    }

    /** Runtime side: the variants declared with the given tag, resolved. Only call once registries are populated. */
    public @NotNull List<TransfurVariant<?>> members(TagKey<TransfurVariant<?>> tag) {
        List<TransfurVariant<?>> result = new ArrayList<>();
        for (Tagging tagging : tagged) {
            if (tagging.tag().get().equals(tag)) {
                result.add(tagging.variant().get());
            }
        }
        return result;
    }

    /** Base variant -> boss version, resolved. Only call once registries are populated. */
    public @NotNull Map<TransfurVariant<?>, TransfurVariant<?>> bossVersions() {
        Map<TransfurVariant<?>, TransfurVariant<?>> result = new LinkedHashMap<>();
        bossVersions.forEach((base, boss) -> result.put(base.get(), boss.get()));
        return Collections.unmodifiableMap(result);
    }

    private record Tagging(Supplier<TagKey<TransfurVariant<?>>> tag, RegistryObject<? extends TransfurVariant<?>> variant) {
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<TransfurVariant<?>> keyOf(RegistryObject<? extends TransfurVariant<?>> object) {
        return (ResourceKey<TransfurVariant<?>>) (Object) Objects.requireNonNull(object.getKey());
    }

    // ------------------------------------------------------------------ builder ------------------------------------------------------------------ //

    public static final class Entry<T extends ChangedEntity> {
        private final TransfurVariantRegistrar owner;
        private final String name;
        private final RegistryObject<EntityType<T>> entity;
        private final List<UnaryOperator<TransfurVariant.Builder<T>>> steps = new ArrayList<>();
        private final List<Supplier<TagKey<TransfurVariant<?>>>> tags = new ArrayList<>();
        private RegistryObject<? extends TransfurVariant<?>> bossBase;

        private Entry(TransfurVariantRegistrar owner, String name, RegistryObject<EntityType<T>> entity) {
            this.owner = owner;
            this.name = name;
            this.entity = entity;
        }

        /** Applies builder calls. Steps run in the order they were added, so chain order = ability order. */
        public Entry<T> configure(UnaryOperator<TransfurVariant.Builder<T>> step) {
            steps.add(step);
            return this;
        }

        /** add an ability using a util like method direct into the builder.*/
        public Entry<T> addAbility(Supplier<? extends AbstractAbility<?>> abilitySupplier) {
            this.configure(b -> b.addAbility(abilitySupplier));
            return this;
        }

        /** add an ability using a util like method direct into the builder.*/
        public Entry<T> addAbility(Function<EntityType<?>, ? extends AbstractAbility<?>> ability) {
            this.configure(b -> b.addAbility(ability));
            return this;
        }

        /** {@code nightVision()} plus the toggle ability, at this position in the chain. */
        public Entry<T> nightVision() {
            return configure(b -> b.nightVision().addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION));
        }

        /**
         * Adds the variant to these tags. They are suppliers on purpose (e.g. {@code () -> ChangedAddonTags.TransfurVariants.HAS_CLAWS}),
         * because creating the keys during mod construction crashes. The datagen provider reads them through {@link #forEachTag}.
         */
        @SafeVarargs
        public final Entry<T> tag(Supplier<TagKey<TransfurVariant<?>>>... tags) {
            Collections.addAll(this.tags, tags);
            return this;
        }

        // ------------------------------------------------------------ ability trees ------------------------------------------------------------ //

        /** Puts the variant in the tag that the given ability tree uses to pick its variants. */
        public Entry<T> abilityTree(TreeReference tree) {
            this.tags.add(AbilityTreeTagMap.get(tree));
            return this;
        }

        public Entry<T> apidae() {
            return abilityTree(ChangedAbilityTrees.APIDAE);
        }

        public Entry<T> aquatic() {
            return abilityTree(ChangedAbilityTrees.AQUATIC);
        }

        public Entry<T> arachnidae() {
            return abilityTree(ChangedAbilityTrees.ARACHNIDAE);
        }

        public Entry<T> armWing() {
            return abilityTree(ChangedAbilityTrees.ARM_WING);
        }

        public Entry<T> backWing() {
            return abilityTree(ChangedAbilityTrees.BACK_WING);
        }

        public Entry<T> chlorophyll() {
            return abilityTree(ChangedAbilityTrees.CHLOROPHYLL);
        }

        public Entry<T> coleoidae() {
            return abilityTree(ChangedAbilityTrees.COLEOIDAE);
        }

        public Entry<T> darkLatex() {
            return abilityTree(ChangedAbilityTrees.DARK_LATEX);
        }

        public Entry<T> darkLatexPup() {
            return abilityTree(ChangedAbilityTrees.DARK_LATEX_PUP);
        }

        public Entry<T> digitigradeMobility() {
            return abilityTree(ChangedAbilityTrees.DIGITIGRADE_MOBILITY);
        }

        public Entry<T> hypnosis() {
            return abilityTree(ChangedAbilityTrees.HYPNOSIS);
        }

        public Entry<T> lamnidae() {
            return abilityTree(ChangedAbilityTrees.LAMNIDAE);
        }

        public Entry<T> latex() {
            return abilityTree(ChangedAbilityTrees.LATEX);
        }

        public Entry<T> malleable() {
            return abilityTree(ChangedAbilityTrees.MALLEABLE);
        }

        public Entry<T> merMobility() {
            return abilityTree(ChangedAbilityTrees.MER_MOBILITY);
        }

        public Entry<T> multiArm() {
            return abilityTree(ChangedAbilityTrees.MULTI_ARM);
        }

        public Entry<T> nagaMobility() {
            return abilityTree(ChangedAbilityTrees.NAGA_MOBILITY);
        }

        public Entry<T> nightEyes() {
            return abilityTree(ChangedAbilityTrees.NIGHT_EYES);
        }

        public Entry<T> nonlatex() {
            return abilityTree(ChangedAbilityTrees.NONLATEX);
        }

        public Entry<T> quadrupedalMobility() {
            return abilityTree(ChangedAbilityTrees.QUADRUPEDAL_MOBILITY);
        }

        public Entry<T> siren() {
            return abilityTree(ChangedAbilityTrees.SIREN);
        }

        public Entry<T> taurMobility() {
            return abilityTree(ChangedAbilityTrees.TAUR_MOBILITY);
        }

        /** Marks this variant as the boss version of {@code base}. */
        public Entry<T> bossOf(RegistryObject<? extends TransfurVariant<?>> base) {
            this.bossBase = base;
            return this;
        }

        public RegistryObject<TransfurVariant<T>> register() {
            RegistryObject<TransfurVariant<T>> object = owner.registry.register(name, () -> {
                TransfurVariant.Builder<T> builder = TransfurVariant.Builder.of(entity);
                for (UnaryOperator<TransfurVariant.Builder<T>> step : steps) {
                    builder = step.apply(builder);
                }
                return builder.build();
            });

            for (Supplier<TagKey<TransfurVariant<?>>> tag : tags) {
                owner.tagged.add(new Tagging(tag, object));
            }
            if (bossBase != null) {
                owner.bossVersions.put(bossBase, object);
            }
            return object;
        }
    }
}