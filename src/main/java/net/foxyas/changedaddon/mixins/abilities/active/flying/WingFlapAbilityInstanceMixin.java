package net.foxyas.changedaddon.mixins.abilities.active.flying;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.foxyas.changedaddon.variant.IVariantExtraStats;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.active.flying.WingFlapAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.VariantFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WingFlapAbilityInstance.class, remap = false)
public abstract class WingFlapAbilityInstanceMixin extends AbstractAbilityInstance {

    public WingFlapAbilityInstanceMixin(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }


    @ModifyReturnValue(method = "canUse", at = @At("RETURN"))
    private boolean canUseHook(boolean original) {
        ChangedEntity changedEntity = this.entity.getChangedEntity();
        if (changedEntity instanceof IVariantExtraStats variantExtraStats) {
            return original && variantExtraStats.getFlyType().canAny();
        }


        return original;
    }

    @WrapOperation(method = "tickIdle", at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/ability/IAbstractChangedEntity;hasFeature(Lnet/ltxprogrammer/changed/entity/variant/VariantFeature;)Z"))
    private boolean tickIdle$hasFeatureHook(IAbstractChangedEntity instance, VariantFeature feature, Operation<Boolean> original) {
        boolean result = original.call(instance, feature);

        if (instance.getChangedEntity() instanceof IVariantExtraStats stats) {
            return result && stats.getFlyType().canAny();
        }

        return result;
    }
}
