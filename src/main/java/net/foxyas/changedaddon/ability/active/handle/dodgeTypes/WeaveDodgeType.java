package net.foxyas.changedaddon.ability.active.handle.dodgeTypes;

import net.foxyas.changedaddon.ability.active.DodgeAbilityInstance;
import net.foxyas.changedaddon.ability.active.handle.DamageContext;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class WeaveDodgeType extends DodgeType {

    public static final WeaveDodgeType INSTANCE = new WeaveDodgeType();

    public WeaveDodgeType() {
        super();
    }

    @Override
    public boolean willPlayDodgeAnimation(LivingEntity dodger) {
        if (EntityUtil.maybeGetOverlaying(dodger) instanceof ChangedEntity changedEntity) {
            return changedEntity.getEntityShape() != EntityShape.FERAL;
        } else if (dodger instanceof ChangedEntity changedEntity) {
            return changedEntity.getEntityShape() != EntityShape.FERAL;
        }
        return true;
    }

    @Override
    public void applyDodgeEffects(DodgeAbilityInstance instance, @Nullable LivingEntity dodger, DamageContext damageContext, boolean causeExhaustion) {
        super.applyDodgeEffects(instance, dodger, damageContext, causeExhaustion);
        instance.applyDodgeParticles(damageContext);
        instance.playDodgeAnimation(damageContext);
        instance.playDodgeSound(damageContext);
    }

    @Override
    public boolean willApplyIFrames(DodgeAbilityInstance dodgeAbilityInstance, @Nullable LivingEntity dodger, DamageContext damageContext, boolean causeExhaustion) {
        return true;
    }

    @Override
    public float getDodgeUsageWithoutContext(DodgeAbilityInstance dodgeAbilityInstance) {
        return 0.1f;
    }
}
