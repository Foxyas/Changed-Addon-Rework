package net.foxyas.changedaddon.datagen.ability_tree;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonEntities;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.ltxprogrammer.changed.ability.tree.PartialNode.TreeReference;
import net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider;
import net.minecraft.data.PackOutput;

import java.util.List;

public class AbilityTreeProviderImpl extends AbilityTreeDataProvider {

    public static final TreeReference PHOENIX_FOX_HYBRID_PASSIVES = new TreeReference(
            ChangedAddonMod.resourceLoc(ChangedAddonEntities.PHOENIX_FOX_HYBRID.getId().getPath() + "_passives")
    );

    public AbilityTreeProviderImpl(PackOutput output) {
        super(output, ChangedAddonMod.MODID);
    }

    @Override
    protected void addTrees() {
        // Cria a árvore utilizando o AbilityTreeBuilder fornecido pelo data provider
        addTree(
                PHOENIX_FOX_HYBRID_PASSIVES.treeName(),
                AbilityTreeBuilder.builder()
                        .withVariants(List.of(getPredicatesFromVariantTag(ChangedAddonTags.TransfurVariants.PHOENIX_FOX_HYBRID)))
                        .title("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives")
                        .flavor("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor")
                        .flavorCompleted("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor.completed")
                        .pointsPerLevel(1)
        );
    }
}