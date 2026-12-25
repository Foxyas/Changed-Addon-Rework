package net.foxyas.changedaddon.ability.active.handle;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.ability.active.DodgeAbility;
import net.foxyas.changedaddon.ability.active.DodgeAbilityInstance;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.Util;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = ChangedAddonMod.MODID)
public class DodgeAbilityEventHandle {

    /** Every ability that counts as a dodge ability. Add more in {@link #registerDodgeAbilities}. */
    public static final List<Supplier<? extends DodgeAbility>> DODGE_ABILITIES = Util.make(new ArrayList<>(), DodgeAbilityEventHandle::registerDodgeAbilities);

    public static void registerDodgeAbilities(List<Supplier<? extends DodgeAbility>> list) {
        list.add(ChangedAddonAbilities.DODGE);
    }

    /**
     * Every dodge ability instance the entity has: the variant of a transfurred player, or the ChangedEntity itself.
     * Empty for everything else.
     */
    public static List<DodgeAbilityInstance> getDodgeInstances(LivingEntity entity) {
        // Cheap exit for every other mob, the attack event fires for all of them
        if (!(entity instanceof Player) && !(entity instanceof ChangedEntity)) return List.of();
        // The model entity of a transfurred player is never the one that gets hit, the player is
        if (entity instanceof ChangedEntity changedEntity && changedEntity.getUnderlyingPlayer() != null) return List.of();

        return IAbstractChangedEntity.forEitherSafe(entity).map(abstractEntity -> {
            List<DodgeAbilityInstance> instances = new ArrayList<>(DODGE_ABILITIES.size());
            for (Supplier<? extends DodgeAbility> ability : DODGE_ABILITIES) {
                DodgeAbilityInstance instance = abstractEntity.getAbilityInstance(ability.get());
                if (instance != null) {
                    instances.add(instance);
                }
            }
            return instances;
        }).orElse(List.of());
    }

    /** If the instance is going to dodge this, applies the dodge (cost, i-frames, movement, effects). */
    private static boolean performDodge(DodgeAbilityInstance instance, DamageContext context) {
        if (!instance.willDodge(context)) return false;

        instance.applyDodgeEffects(context);
        instance.applyDodgeMovement(context, true);
        return true;
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hitResult)) return;
        if (!(hitResult.getEntity() instanceof LivingEntity target) || target.level().isClientSide()) return;

        List<DodgeAbilityInstance> instances = getDodgeInstances(target);
        if (instances.isEmpty()) return;

        DamageContext context = new DamageContext(event.getProjectile());
        for (DodgeAbilityInstance instance : instances) {
            // After a Counter dodge the target ignores projectiles for a little while
            if (instance.projectilesImmuneTicks > 0) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            }

            if (performDodge(instance, context)) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onEntityAttacked(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;

        DamageSource damageSource = event.getSource();
        Entity attacker = damageSource.getDirectEntity() != null ? damageSource.getDirectEntity() : damageSource.getEntity();
        if (attacker == null) return;

        if (attacker instanceof Projectile) { // onProjectileImpact handles those
            return;
        }

        List<DodgeAbilityInstance> instances = getDodgeInstances(target);
        if (instances.isEmpty()) return;

        DamageContext context = new DamageContext(new DamageSourceInstance(damageSource, event.getAmount()));
        for (DodgeAbilityInstance instance : instances) {
            if (instance.getDodgeStamina() <= 0) {
                instance.getController().deactivateAbility();
                continue;
            }

            if (performDodge(instance, context)) {
                event.setCanceled(true);
                break;
            }
        }
    }
}