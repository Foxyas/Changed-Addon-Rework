package net.foxyas.changedaddon.datagen.ability_tree;

import net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider;
import net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

import static net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider.*;
import static net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider.*;

public abstract class TransfurVariantTree {

    public TransfurVariantTree() {
    }

    public abstract Map<ResourceLocation, AbilityNodeBuilder> getNodes();
    public abstract Map<ResourceLocation, AbilityTreeBuilder> getTrees();
}
