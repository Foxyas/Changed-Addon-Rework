package net.foxyas.changedaddon.datagen.ability_tree;

import net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import static net.foxyas.changedaddon.ChangedAddonMod.MODID;
import static net.ltxprogrammer.changed.ability.tree.PartialNode.TreeReference;

public class AbilityNodeProviderImpl extends AbilityNodeDataProvider {

    public AbilityNodeProviderImpl(PackOutput output) {
        super(output, MODID);
    }

    public static ResourceLocation resourceLocTree(TreeReference reference, String path) {
        ResourceLocation treeName = reference.treeName();
        return ResourceLocation.fromNamespaceAndPath(treeName.getNamespace(), treeName.getPath() + "/" + path);
    }

    @Override
    protected void addNodes() {
        PhoenixFoxHybridTree.getNodes().forEach(this::addNode);
    }
}