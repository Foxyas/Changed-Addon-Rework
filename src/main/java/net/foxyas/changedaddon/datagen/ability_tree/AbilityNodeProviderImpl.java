package net.foxyas.changedaddon.datagen.ability_tree;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.ltxprogrammer.changed.ability.tree.condition.TrueCondition;
import net.ltxprogrammer.changed.ability.tree.effects.EnableFeatureNodeEffect;
import net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider;
import net.ltxprogrammer.changed.init.ChangedVariantFeatures;
import net.minecraft.data.PackOutput;

public class AbilityNodeProviderImpl extends AbilityNodeDataProvider {

    public AbilityNodeProviderImpl(PackOutput output) {
        super(output, ChangedAddonMod.MODID);
    }

    @Override
    protected void addNodes() {
        addNode(ChangedAddonMod.resourceLoc("exp1_double_jump"))
                .acquiredEffect(new EnableFeatureNodeEffect(TrueCondition.INSTANCE, ChangedVariantFeatures.MIDAIR_JUMPS.get(), 1))
                .parent(AbilityTreeProviderImpl.EXP1_PASSIVES)
        ;
    }
}
