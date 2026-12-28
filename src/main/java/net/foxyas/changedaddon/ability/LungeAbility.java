package net.foxyas.changedaddon.ability;

import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class LungeAbility extends AbstractAbility<LungeAbilityInstance> {

    public LungeAbility() {
        super(LungeAbilityInstance::new);
    }

    @Override
    public Component getAbilityName(IAbstractChangedEntity entity) {
        return Component.translatable("ability.changed_addon.lunge");
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        List<Component> lines = new ArrayList<>(super.getAbilityDescription(entity));

        lines.add(Component.translatable("ability.changed_addon.lunge.desc.overview"));
        lines.add(Component.translatable("ability.changed_addon.lunge.desc.modes"));
        lines.add(Component.translatable("ability.changed_addon.lunge.desc.controls"));
        lines.add(Component.translatable("ability.changed_addon.lunge.desc.claws"));

        LungeAbilityInstance instance = entity.getAbilityInstance(this);
        if (instance != null) {
            LungeAbilityInstance.LungeMode effective = instance.getEffectiveMode();
            LungeAbilityInstance.LungeMode selected = instance.getSelectedMode();

            Component modeLine = effective != selected
                    ? Component.translatable(
                    "ability.changed_addon.lunge.desc.mode_inverted",
                    effective.getDisplayName().copy().withStyle(ChatFormatting.GOLD),
                    selected.getDisplayName().copy().withStyle(ChatFormatting.GRAY)
            )
                    : Component.translatable(
                    "ability.changed_addon.lunge.desc.mode",
                    effective.getDisplayName().copy().withStyle(ChatFormatting.GOLD)
            );

            lines.add(modeLine);
            lines.add(Component.translatable(
                    "ability.changed_addon.lunge.desc.cooldown",
                    Component.literal(String.valueOf(effective.cooldownTicks)).withStyle(ChatFormatting.AQUA)
            ));
        }

        return lines;
    }

    public ResourceLocation getTexture(IAbstractChangedEntity entity) {
        return ResourceLocation.parse("changed_addon:textures/screens/lunge_ability.png");
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        LungeAbilityInstance instance = entity.getAbilityInstance(this);
        return instance != null ? instance.getEffectiveMode().getCooldownTicks() : super.getCoolDown(entity);
    }

    @Override
    public boolean shouldApplyCoolDown(IAbstractChangedEntity entity) {
        LungeAbilityInstance instance = entity.getAbilityInstance(this);
        return instance == null || instance.shouldApplyCooldown();
    }
}