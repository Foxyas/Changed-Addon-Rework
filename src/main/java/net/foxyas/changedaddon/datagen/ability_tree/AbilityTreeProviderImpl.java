package net.foxyas.changedaddon.datagen.ability_tree;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonTransfurVariants;
import net.ltxprogrammer.changed.ability.tree.PartialNode;
import net.ltxprogrammer.changed.ability.tree.PartialNode.TreeReference;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider;
import net.ltxprogrammer.changed.datagen.ability.AbilityTreeProvider;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.data.PackOutput;

import java.util.List;

public class AbilityTreeProviderImpl extends AbilityTreeDataProvider {

    public static TreeReference EXP1_PASSIVES = new TreeReference(ChangedAddonMod.resourceLoc("exp1_passives"));

    public AbilityTreeProviderImpl(PackOutput output) {
        super(output, ChangedAddonMod.MODID);
    }

    @Override
    protected void addTrees() {
        List<RegistryElementPredicate<TransfurVariant<?>>> variants = List.of(
                RegistryElementPredicate.forID(ChangedRegistry.TRANSFUR_VARIANT.get(), ChangedAddonTransfurVariants.EXP1_MALE.getId()),
                RegistryElementPredicate.forID(ChangedRegistry.TRANSFUR_VARIANT.get(), ChangedAddonTransfurVariants.EXP1_FEMALE.getId())
        );
        addTree(ChangedAddonMod.resourceLoc("exp1_passives"), variants);
//        addTree(Changed.modResource("feline"), List.of(RegistryElementPredicate.forTag(ChangedRegistry.TRANSFUR_VARIANT.get(),
//                Changed.modResource("feline_light"))))
//                .withNode(Changed.modResource("root"), new AbilityTree.Node(
//                        AbilityTree.ROOT_NAME,             // parent
//                        List.of(),                         // occludes
//                        "ability.changed.root",            // titleId
//                        "ability.changed.root.desc",       // descriptionId
//                        0,                                 // price
//                        0,                                 // group discount
//                        List.of(),                         // acquiredEffects
//                        List.of()                          // missingEffects
//                ))
//                .withNode(Changed.modResource("claws"), new AbilityTree.Node(
//                        AbilityTree.ROOT_NAME,
//                        List.of(),
//                        "ability.changed.claws",
//                        "ability.changed.claws.desc",
//                        5,
//                        0,
//                        List.of(new AttributeModifierNodeEffect(
//                                        new StandingOnCondition(List.of(RegistryElementPredicate.forID(ForgeRegistries.BLOCKS, ForgeRegistries.BLOCKS.getKey(Blocks.GRASS_BLOCK)))),
//                                        ForgeMod.SWIM_SPEED.get(), 1
//                                ),
//                                new AttributeModifierNodeEffect(TrueCondition.INSTANCE, Attributes.ATTACK_DAMAGE, 0.5)
//                        )
//                        ,
//                        List.of()
//                ));
    }
}
