package net.foxyas.changedaddon.util;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.tree.PartialNode;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAbilityTrees;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class AbilityTreeTagMap {

    private AbilityTreeTagMap() {}

    private static final Map<
            PartialNode.TreeReference,
            Supplier<TagKey<TransfurVariant<?>>>
    > TREE_TAGS = new LinkedHashMap<>();

    // ------------------------------------------------------------
    // Static registrations
    // ------------------------------------------------------------

    public static void registerMainModTreeTags() {
        register(ChangedAbilityTrees.APIDAE, "apian");
        register(ChangedAbilityTrees.AQUATIC, "aquatic");
        register(ChangedAbilityTrees.ARACHNIDAE, "arachnid");
        register(ChangedAbilityTrees.ARM_WING, "winged_arm");
        register(ChangedAbilityTrees.BACK_WING, "winged_back");
        register(ChangedAbilityTrees.CHLOROPHYLL, "plant_like");
        register(ChangedAbilityTrees.COLEOIDAE, "coleoid");
        register(ChangedAbilityTrees.DARK_LATEX, "dark_latex");
        register(ChangedAbilityTrees.HYPNOSIS, "hypnotic");
        register(ChangedAbilityTrees.LAMNIDAE, "lamnid");
        register(ChangedAbilityTrees.LATEX, "latex");
        register(ChangedAbilityTrees.MULTI_ARM, "multi_armed");
        register(ChangedAbilityTrees.NONLATEX, "nonlatex");

        register(ChangedAbilityTrees.DIGITIGRADE_MOBILITY, "digitigrade");
        register(ChangedAbilityTrees.MER_MOBILITY, "mer");
        register(ChangedAbilityTrees.NAGA_MOBILITY, "naga");
        register(ChangedAbilityTrees.QUADRUPEDAL_MOBILITY, "quadrupedal");
        register(ChangedAbilityTrees.TAUR_MOBILITY, "taur");

        // Hidden / unstable trees

        register(ChangedAbilityTrees.DARK_LATEX_PUP, "dark_latex_pup");
        register(ChangedAbilityTrees.MALLEABLE, "malleable");
        register(ChangedAbilityTrees.NIGHT_EYES, "night_eyes");
        register(ChangedAbilityTrees.SIREN, "siren");
    }

    // ------------------------------------------------------------
    // Registration
    // ------------------------------------------------------------

    /**
     * Registers a TreeReference and its corresponding TransfurVariant tag.
     */
    public static void register(
            PartialNode.TreeReference tree,
            String tagName
    ) {
        register(tree, Changed.modResource(tagName));
    }

    /**
     * Registers a TreeReference and its corresponding TransfurVariant tag.
     */
    public static void register(
            PartialNode.TreeReference tree,
            ResourceLocation tagId
    ) {
        Objects.requireNonNull(tree, "TreeReference cannot be null");
        Objects.requireNonNull(tagId, "Tag ID cannot be null");

        if (TREE_TAGS.containsKey(tree)) {
            throw new IllegalArgumentException(
                    "TreeReference already has a registered tag: " + tree
            );
        }

        TREE_TAGS.put(tree, () -> TagKey.create(
                ChangedRegistry.TRANSFUR_VARIANT.get().getRegistryKey(),
                tagId
        ));
    }

    // ------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------

    /**
     * Gets the tag associated with a TreeReference.
     * <p>
     * The TagKey is resolved lazily.
     */
    public static Supplier<TagKey<TransfurVariant<?>>> get(
            PartialNode.TreeReference tree
    ) {
        Supplier<TagKey<TransfurVariant<?>>> tag = TREE_TAGS.get(tree);

        if (tag == null) {
            throw new IllegalArgumentException(
                    "No TransfurVariant tag registered for TreeReference: " + tree
            );
        }

        return tag;
    }

    public static boolean contains(PartialNode.TreeReference tree) {
        return TREE_TAGS.containsKey(tree);
    }

    public static int size() {
        return TREE_TAGS.size();
    }
}