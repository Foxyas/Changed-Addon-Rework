package net.foxyas.changedaddon.ability.active;

import net.foxyas.changedaddon.ability.active.handle.dodgeTypes.DodgeType;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DodgeAbility extends AbstractAbility<DodgeAbilityInstance> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.parse("changed_addon:textures/screens/dodge_ability.png");

    public DodgeAbility() {
        super(DodgeAbilityInstance::new);
    }

    public DodgeAbility(float maxDodgeStamina) {
        super((ab, ia) -> new DodgeAbilityInstance(ab, ia, maxDodgeStamina));
    }

    public DodgeAbility(DodgeType dodgeType) {
        super((ab, ia) -> new DodgeAbilityInstance(ab, ia).withDodgeType(dodgeType));
    }

    public DodgeAbility(float maxDodgeStamina, DodgeType dodgeType) {
        super((ab, ia) -> new DodgeAbilityInstance(ab, ia, maxDodgeStamina).withDodgeType(dodgeType));
    }

    @Override
    public Component getAbilityName(IAbstractChangedEntity entity) {
        return Component.translatable("ability.changed_addon.dodge");
    }

    public ResourceLocation getTexture(IAbstractChangedEntity entity) {
        return TEXTURE;
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        DodgeAbilityInstance instance = entity.getAbilityInstance(this);
        if (instance != null && instance.isCounterDodgeType()) {
            return 90;
        }
        return super.getCoolDown(entity);
    }

    @Override
    public boolean shouldApplyCoolDown(IAbstractChangedEntity entity) {
        return isCounterDodgeType(entity);
    }

    public boolean isCounterDodgeType(IAbstractChangedEntity entity) {
        DodgeAbilityInstance instance = entity.getAbilityInstance(this);
        return instance != null && instance.isCounterDodgeType();
    }
}