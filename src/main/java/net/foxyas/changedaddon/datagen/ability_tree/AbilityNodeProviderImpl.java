package net.foxyas.changedaddon.datagen.ability_tree;

import com.mojang.datafixers.util.Either;
import net.foxyas.changedaddon.ability.tree.DamageResistanceNodeEffect;
import net.foxyas.changedaddon.ability.tree.DamageResistanceNodeEffect.DamageEntry;
import net.foxyas.changedaddon.ability.tree.FireAspectNodeEffect;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.ltxprogrammer.changed.ability.tree.NodeDisplayInfo;
import net.ltxprogrammer.changed.ability.tree.effects.UnlockActiveAbilityNodeEffect;
import net.ltxprogrammer.changed.datagen.ability.AbilityNodeDataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;

import static net.foxyas.changedaddon.ChangedAddonMod.MODID;
import static net.foxyas.changedaddon.ChangedAddonMod.resourceLoc;
import static net.ltxprogrammer.changed.ability.tree.PartialNode.*;

public class AbilityNodeProviderImpl extends AbilityNodeDataProvider {

    public AbilityNodeProviderImpl(PackOutput output) {
        super(output, MODID);
    }
    
    public ResourceLocation resourceLocTree(TreeReference reference, String path) {
        ResourceLocation treeName = reference.treeName();
        return ResourceLocation.fromNamespaceAndPath(treeName.getNamespace(), treeName.getPath() + "/" + path);
    }

    @Override
    protected void addNodes() {
        var phoenixFoxHybridPassives = AbilityTreeProviderImpl.PHOENIX_FOX_HYBRID_PASSIVES;

        // Helper to easily create a Fire Resistance Potion ItemStack
        ItemStack fireResPotion = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.FIRE_RESISTANCE);

        // Fire Resistance 1 (Icon: Fire Resistance Potion, Numeral: ONE)
        ResourceLocation fireResistance1 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_1");
        addNode(fireResistance1, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ONE, 16, 16))
                .parent(phoenixFoxHybridPassives).level(1)
                .acquiredEffect(new DamageResistanceNodeEffect(0.25f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Aspect (Icon: Flint and Steel / Fire Aspect representation, Numeral: ZERO)
        ResourceLocation fireAspect = resourceLocTree(phoenixFoxHybridPassives,"fire_aspect");
        addNode(fireAspect, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.FLINT_AND_STEEL.getDefaultInstance()), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.ZERO, 16, 16))
                .parent(fireResistance1).level(2)
                .acquiredEffect(new FireAspectNodeEffect(2)));

        // Fire Resistance 2 (Icon: Fire Resistance Potion, Numeral: TWO)
        ResourceLocation fireResistance2 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_2");
        addNode(fireResistance2, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.TWO, 16, 16))
                .parent(fireResistance1).level(2)
                .acquiredEffect(new DamageResistanceNodeEffect(0.20f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 3 (Icon: Fire Resistance Potion, Numeral: THREE)
        ResourceLocation fireResistance3 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_3");
        addNode(fireResistance3, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.THREE, 16, 16))
                .parent(fireResistance2).level(3)
                .acquiredEffect(new DamageResistanceNodeEffect(0.15f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 4 (Icon: Fire Resistance Potion, Numeral: FOUR)
        ResourceLocation fireResistance4 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_4");
        addNode(fireResistance4, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(fireResPotion), NodeDisplayInfo.FrameType.BASIC, NodeDisplayInfo.Numeral.FOUR, 16, 16))
                .parent(fireResistance3).level(4)
                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE)))));

        // Fire Resistance 5 (Icon: Blaze Powder, Numeral: FIVE)
        ResourceLocation fireResistance5 = resourceLocTree(phoenixFoxHybridPassives,"fire_resistance_5");
        addNode(fireResistance5, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.BLAZE_POWDER.getDefaultInstance()), NodeDisplayInfo.FrameType.ULTIMATE, NodeDisplayInfo.Numeral.FIVE, 16, 16))
                .parent(fireResistance4).level(5)
                .acquiredEffect(new DamageResistanceNodeEffect(0.10f, List.of(DamageEntry.ofTag(DamageTypeTags.IS_FIRE))))
                .acquiredEffect(new DamageResistanceNodeEffect(1f, List.of(DamageEntry.ofType(DamageTypes.IN_FIRE))))
        );

        // Pyro Ability / Active Ability (Icon: Fire Charge / Fireball, Numeral: ZERO)
        ResourceLocation pyroAbility = resourceLocTree(phoenixFoxHybridPassives,"pyro_ability");
        addNode(pyroAbility, AbilityNodeBuilder.builder()
                .display(new NodeDisplayInfo(Either.right(Items.FIRE_CHARGE.getDefaultInstance()), NodeDisplayInfo.FrameType.STRONG, NodeDisplayInfo.Numeral.ZERO, 16, 16))
                .parent(fireResistance2).level(3)
                .acquiredEffect(new UnlockActiveAbilityNodeEffect(ChangedAddonAbilities.PYRO_ABILITY.get(), 1)));
    }
}