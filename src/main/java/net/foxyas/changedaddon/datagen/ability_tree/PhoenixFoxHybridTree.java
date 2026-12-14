package net.foxyas.changedaddon.datagen.ability_tree;

import com.mojang.datafixers.util.Either;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.ability.tree.DamageResistanceNodeEffect;
import net.foxyas.changedaddon.ability.tree.FireAspectNodeEffect;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.foxyas.changedaddon.init.ChangedAddonEntities;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.ltxprogrammer.changed.ability.tree.NodeDisplayInfo;
import net.ltxprogrammer.changed.ability.tree.PartialNode;
import net.ltxprogrammer.changed.ability.tree.effects.UnlockActiveAbilityNodeEffect;
import net.ltxprogrammer.changed.ability.tree.events.TimeAsVariant;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.foxyas.changedaddon.datagen.ability_tree.AbilityNodeProviderImpl.resourceLocTree;
import static net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider.AbilityNodeBuilder;
import static net.ltxprogrammer.changed.datagen.ability.AbilityTreeDataProvider.AbilityTreeBuilder;

public class PhoenixFoxHybridTree {
    public static final PartialNode.TreeReference PHOENIX_FOX_HYBRID_PASSIVES = new PartialNode.TreeReference(
            ChangedAddonMod.resourceLoc(ChangedAddonEntities.PHOENIX_FOX_HYBRID.getId().getPath() + "_passives")
    );

    public PhoenixFoxHybridTree() {
        super(); // Why would you init this class?
    }


    private static RegistryElementPredicate<TransfurVariant<?>> getPredicatesFromVariantTag(TagKey<TransfurVariant<?>> variantTag) {
        return RegistryElementPredicate.forTag(ChangedRegistry.TRANSFUR_VARIANT.get(), variantTag);
    }

    public static Map<ResourceLocation, AbilityTreeBuilder> getTrees() {
        HashMap<ResourceLocation, AbilityTreeBuilder> trees = new HashMap<>();
        trees.put(PHOENIX_FOX_HYBRID_PASSIVES.treeName(),
                AbilityTreeBuilder.builder()
                        .withVariants(List.of(getPredicatesFromVariantTag(ChangedAddonTags.TransfurVariants.PHOENIX_FOX_HYBRID)))
                        .title("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives")
                        .flavor("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor")
                        .flavorCompleted("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor.completed")
                        .pointEvent(new TimeAsVariant(1, 1200)) //each minute
                        .pointsPerLevel(1)
        );

        return trees;

//        // Cria a árvore utilizando o AbilityTreeBuilder fornecido pelo data provider
//        addTree(
//                PHOENIX_FOX_HYBRID_PASSIVES.treeName(),
//                AbilityTreeBuilder.builder()
//                        .withVariants(List.of(getPredicatesFromVariantTag(ChangedAddonTags.TransfurVariants.PHOENIX_FOX_HYBRID)))
//                        .title("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives")
//                        .flavor("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor")
//                        .flavorCompleted("ability.tree." + ChangedAddonMod.MODID + ".phoenix_fox_hybrid_passives.flavor.completed")
//                        .pointEvent(new TimeAsVariant(1, 1200)) //each minute
//                        .pointsPerLevel(1)
//        );
    }

    public static Map<ResourceLocation, AbilityNodeBuilder> getNodes() {
        HashMap<ResourceLocation, AbilityNodeBuilder> nodes = new HashMap<>();
        var phoenixFoxHybridPassives = PHOENIX_FOX_HYBRID_PASSIVES;

        // Helper to easily create a Fire Resistance Potion ItemStack
        ItemStack fireResPotion = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.FIRE_RESISTANCE);

        // Fire Resistance 1 (Icon: Fire Resistance Potion, Numeral: ONE)
        ResourceLocation fireResistance1 = resourceLocTree(phoenixFoxHybridPassives, "fire_resistance_1");
        nodes.put(fireResistance1, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ONE, 16, 16))
                .parent(phoenixFoxHybridPassives).level(1)
                .acquiredEffect(new DamageResistanceNodeEffect(0.25f, List.of(DamageResistanceNodeEffect.DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Aspect (Icon: Flint and Steel / Fire Aspect representation, Numeral: ZERO)
        ResourceLocation fireAspect = resourceLocTree(phoenixFoxHybridPassives, "fire_aspect");
        nodes.put(fireAspect, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.FLINT_AND_STEEL.getDefaultInstance()), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ZERO, 16, 16))
                .parent(fireResistance1).level(2)
                .acquiredEffect(new UnlockActiveAbilityNodeEffect(ChangedAddonAbilities.TOGGLE_FIRE_ASPECT.get(),2)));

        // Fire Resistance 2 (Icon: Fire Resistance Potion, Numeral: TWO)
        ResourceLocation fireResistance2 = resourceLocTree(phoenixFoxHybridPassives, "fire_resistance_2");
        nodes.put(fireResistance2, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.TWO, 16, 16))
                .parent(fireResistance1).level(2)
                .acquiredEffect(new DamageResistanceNodeEffect(0.20f, List.of(DamageResistanceNodeEffect.DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 3 (Icon: Fire Resistance Potion, Numeral: THREE)
        ResourceLocation fireResistance3 = resourceLocTree(phoenixFoxHybridPassives, "fire_resistance_3");
        nodes.put(fireResistance3, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.THREE, 16, 16))
                .parent(fireResistance2).level(3)
                .acquiredEffect(new DamageResistanceNodeEffect(0.15f, List.of(DamageResistanceNodeEffect.DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 4 (Icon: Fire Resistance Potion, Numeral: FOUR)
        ResourceLocation fireResistance4 = resourceLocTree(phoenixFoxHybridPassives, "fire_resistance_4");
        nodes.put(fireResistance4, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.FOUR, 16, 16))
                .parent(fireResistance3).level(4)
                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageResistanceNodeEffect.DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 5 (Icon: Blaze Powder, Numeral: FIVE)
        ResourceLocation fireResistance5 = resourceLocTree(phoenixFoxHybridPassives, "fire_resistance_5");
        nodes.put(fireResistance5, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.BLAZE_POWDER.getDefaultInstance()), NodeDisplayInfo.FrameType.ULTIMATE, NodeDisplayInfo.Numeral.FIVE, 16, 16))
                .parent(fireResistance4).level(5)
                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageResistanceNodeEffect.DamageEntry.ofTag(DamageTypeTags.IS_FIRE))))
                .acquiredEffect(new DamageResistanceNodeEffect(1f, List.of(DamageResistanceNodeEffect.DamageEntry.ofType(DamageTypes.IN_FIRE))))
        );

        // Pyro Ability / Active Ability (Icon: Fire Charge / Fireball, Numeral: ZERO)
        ResourceLocation pyroAbility = resourceLocTree(phoenixFoxHybridPassives, "pyro_ability");
        nodes.put(pyroAbility, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.FIRE_CHARGE.getDefaultInstance()), NodeDisplayInfo.FrameType.STRONG, NodeDisplayInfo.Numeral.ZERO, 16, 16))
                .parent(fireResistance2).level(3)
                .acquiredEffect(new UnlockActiveAbilityNodeEffect(ChangedAddonAbilities.PYRO_ABILITY.get(), 1)));

        return nodes;


//        var phoenixFoxHybridPassives = AbilityTreeProviderImpl.PHOENIX_FOX_HYBRID_PASSIVES;
//
//        // Helper to easily create a Fire Resistance Potion ItemStack
//        ItemStack fireResPotion = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.FIRE_RESISTANCE);
//
//        // Fire Resistance 1 (Icon: Fire Resistance Potion, Numeral: ONE)
//        ResourceLocation fireResistance1 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_1");
//        addNode(fireResistance1, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ONE, 16, 16))
//                .parent(phoenixFoxHybridPassives).level(1)
//                .acquiredEffect(new DamageResistanceNodeEffect(0.25f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));
//
//        // Fire Aspect (Icon: Flint and Steel / Fire Aspect representation, Numeral: ZERO)
//        ResourceLocation fireAspect = resourceLocTree(phoenixFoxHybridPassives,"fire_aspect");
//        addNode(fireAspect, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(Items.FLINT_AND_STEEL.getDefaultInstance()), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ZERO, 16, 16))
//                .parent(fireResistance1).level(2)
//                .acquiredEffect(new FireAspectNodeEffect(2)));
//
//        // Fire Resistance 2 (Icon: Fire Resistance Potion, Numeral: TWO)
//        ResourceLocation fireResistance2 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_2");
//        addNode(fireResistance2, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.TWO, 16, 16))
//                .parent(fireResistance1).level(2)
//                .acquiredEffect(new DamageResistanceNodeEffect(0.20f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));
//
//        // Fire Resistance 3 (Icon: Fire Resistance Potion, Numeral: THREE)
//        ResourceLocation fireResistance3 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_3");
//        addNode(fireResistance3, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.THREE, 16, 16))
//                .parent(fireResistance2).level(3)
//                .acquiredEffect(new DamageResistanceNodeEffect(0.15f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));
//
//        // Fire Resistance 4 (Icon: Fire Resistance Potion, Numeral: FOUR)
//        ResourceLocation fireResistance4 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_4");
//        addNode(fireResistance4, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.FOUR, 16, 16))
//                .parent(fireResistance3).level(4)
//                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));
//
//        // Fire Resistance 5 (Icon: Blaze Powder, Numeral: FIVE)
//        ResourceLocation fireResistance5 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_5");
//        addNode(fireResistance5, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(Items.BLAZE_POWDER.getDefaultInstance()), NodeDisplayInfo.FrameType.ULTIMATE, NodeDisplayInfo.Numeral.FIVE, 16, 16))
//                .parent(fireResistance4).level(5)
//                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE))))
//                .acquiredEffect(new DamageResistanceNodeEffect(1f, List.of(DamageEntry.ofType(DamageTypes.IN_FIRE))))
//        );
//
//        // Pyro Ability / Active Ability (Icon: Fire Charge / Fireball, Numeral: ZERO)
//        ResourceLocation pyroAbility = resourceLocTree(phoenixFoxHybridPassives,"pyro_ability");
//        addNode(pyroAbility, AbilityNodeBuilder.builder()
//                .display(new NodeDisplayInfo(Either.right(Items.FIRE_CHARGE.getDefaultInstance()), NodeDisplayInfo.FrameType.STRONG, NodeDisplayInfo.Numeral.ZERO, 16, 16))
//                .parent(fireResistance2).level(3)
//                .acquiredEffect(new UnlockActiveAbilityNodeEffect(ChangedAddonAbilities.PYRO_ABILITY.get(), 1)));

    }

}
