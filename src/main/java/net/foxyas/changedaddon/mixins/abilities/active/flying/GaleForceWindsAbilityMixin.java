package net.foxyas.changedaddon.mixins.abilities.active.flying;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.foxyas.changedaddon.variant.IVariantExtraStats;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.active.SimpleAbility;
import net.ltxprogrammer.changed.ability.active.flying.GaleForceWindsAbility;
import net.ltxprogrammer.changed.ability.active.flying.WingFlapAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GaleForceWindsAbility.class, remap = false)
public abstract class GaleForceWindsAbilityMixin extends SimpleAbility {

    @ModifyReturnValue(method = "canUse", at = @At("RETURN"))
    private boolean canUseHook(boolean original, IAbstractChangedEntity entity) {
        ChangedEntity changedEntity = entity.getChangedEntity();
        if (changedEntity instanceof IVariantExtraStats variantExtraStats) {
            return original && variantExtraStats.getFlyType().canAny();
        }


        return original;
    }
}
