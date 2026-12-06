package net.foxyas.changedaddon.datagen;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.VariantFeature;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.init.ChangedVariantFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static net.foxyas.changedaddon.init.ChangedAddonTransfurVariants.*;

public class TFTagsProvider extends TagsProvider<TransfurVariant<?>> {

    public TFTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> pLookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, ChangedRegistry.TRANSFUR_VARIANT.get().getRegistryKey(), pLookupProvider, ChangedAddonMod.MODID, existingFileHelper);
    }

    private static <T extends ChangedEntity> ResourceKey<TransfurVariant<?>> cast(RegistryObject<TransfurVariant<T>> key) {
        //noinspection unchecked
        return (ResourceKey<TransfurVariant<?>>) (Object) key.getKey();
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider pProvider) {
        // Everything declared with .tag(...) on an addon variant registration (see ChangedAddonTransfurVariants).
        VARIANTS.forEachTag((tag, keys) -> {
            TagAppender<TransfurVariant<?>> appender = tag(tag);
            for (ResourceKey<TransfurVariant<?>> key : keys) {
                appender.add(key);
            }
        });

        // Name-pattern matches over every registered variant, plus vanilla Changed variants that belong in the tag.
        addAllMatching(tag(ChangedAddonTags.TransfurVariants.SHARK_LIKE), var -> var.getFormId().getPath().contains("shark")).add(
                cast(ChangedTransfurVariants.LATEX_ORCA),
                cast(ChangedTransfurVariants.LATEX_MANTA_RAY_FEMALE),
                cast(ChangedTransfurVariants.LATEX_MANTA_RAY_MALE));

        addAllMatching(tag(ChangedAddonTags.TransfurVariants.CAT_LIKE), var -> var.getFormId().getPath().contains("cat")).add(
                cast(ChangedTransfurVariants.LATEX_STIGER),
                cast(ChangedTransfurVariants.LATEX_WHITE_TIGER));

        addAllMatching(tag(ChangedAddonTags.TransfurVariants.DRAGON_LIKE), var -> var.getFormId().getPath().contains("dragon"));

        addAllMatching(tag(ChangedAddonTags.TransfurVariants.FOX_LIKE), var -> var.getFormId().getPath().contains("fox"));

        addAllMatching(tag(ChangedAddonTags.TransfurVariants.LEOPARD_LIKE), var -> var.getFormId().getPath().contains("leopard")).add(
                cast(ChangedTransfurVariants.LATEX_RED_PANDA),
                cast(ChangedTransfurVariants.LATEX_RACCOON));

        addAllMatching(tag(ChangedAddonTags.TransfurVariants.WOLF_LIKE), var -> {
            String path = var.getFormId().getPath();
            return path.contains("dog") || path.contains("wolf");
        }).add(cast(ChangedTransfurVariants.LATEX_PURPLE_FOX));

        tag(ChangedAddonTags.TransfurVariants.SPIDER_LIKE)
                .add(cast(ChangedTransfurVariants.LATEX_STIGER));

        // Tags made of other tags
        tag(ChangedAddonTags.TransfurVariants.HAS_AQUATIC_DIET)
                .addTag(ChangedAddonTags.TransfurVariants.AQUATIC_LIKE);

        tag(ChangedAddonTags.TransfurVariants.HAS_SHARK_DIET)
                .addTag(ChangedAddonTags.TransfurVariants.SHARK_LIKE);

        //noinspection unchecked
        tag(ChangedAddonTags.TransfurVariants.HAS_FELINE_DIET)
                .addTags(ChangedAddonTags.TransfurVariants.CAT_LIKE, ChangedAddonTags.TransfurVariants.LEOPARD_LIKE);

        tag(ChangedAddonTags.TransfurVariants.HAS_DRACONIC_DIET)
                .addTag(ChangedAddonTags.TransfurVariants.DRAGON_LIKE);

        tag(ChangedAddonTags.TransfurVariants.HAS_FOX_DIET)
                .addTag(ChangedAddonTags.TransfurVariants.FOX_LIKE);

        tag(ChangedAddonTags.TransfurVariants.HAS_CANINE_DIET)
                .addTag(ChangedAddonTags.TransfurVariants.WOLF_LIKE);

        tag(ChangedTags.TransfurVariants.WINGED_ARM).add(cast(AVALI), cast(AVALI_ZERGODMASTER));

        // Computed from variant features, so it can't be declared on a registration.
        addAllMatchingAddon(tag(ChangedTags.TransfurVariants.WINGED_BACK), variant -> {
            if (variant.is(ChangedTags.TransfurVariants.WINGED_ARM)) return false;
            //noinspection deprecation
            Map<Supplier<VariantFeature>, Double> defaultVariantFeatures = variant.getDefaultVariantFeatures();
            return defaultVariantFeatures.containsKey(ChangedVariantFeatures.FLIGHT) || defaultVariantFeatures.containsKey(ChangedVariantFeatures.FLIGHT_PASSIVE_GLIDE);
        });
    }

    @SuppressWarnings("UnusedReturnValue")
    protected TagAppender<TransfurVariant<?>> addAllMatching(TagAppender<TransfurVariant<?>> tag, Predicate<TransfurVariant<?>> predicate) {
        for (Map.Entry<ResourceKey<TransfurVariant<?>>, TransfurVariant<?>> entry : ChangedRegistry.TRANSFUR_VARIANT.get().getEntries()) {
            if (predicate.test(entry.getValue())) tag.add(entry.getKey());
        }

        return tag;
    }

    @SuppressWarnings("UnusedReturnValue")
    protected TagAppender<TransfurVariant<?>> addAllMatchingAddon(TagAppender<TransfurVariant<?>> tag, Predicate<TransfurVariant<?>> predicate) {
        for (RegistryObject<TransfurVariant<?>> entry : REGISTRY.getEntries()) {
            if (entry.getKey() == null) continue;

            if (predicate.test(entry.get())) tag.add(entry.getKey());
        }

        return tag;
    }

    @Override
    public @NotNull String getName() {
        return "Transfur Type Tags";
    }
}