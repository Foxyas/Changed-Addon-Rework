package net.foxyas.changedaddon.datagen.ability_tree;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider;
import net.minecraft.data.PackOutput;

import static net.ltxprogrammer.changed.ability.tree.PartialNode.TreeReference;

public class AbilityTreeProviderImpl extends AbilityTreeDataProvider {

    public static final TreeReference PHOENIX_FOX_HYBRID_PASSIVES = PhoenixFoxHybridTree.PHOENIX_FOX_HYBRID_PASSIVES;

    public AbilityTreeProviderImpl(PackOutput output) {
        super(output, ChangedAddonMod.MODID);
    }

    @Override
    protected void addTrees() {
        PhoenixFoxHybridTree.getTrees().forEach(this::addTree);
    }
}