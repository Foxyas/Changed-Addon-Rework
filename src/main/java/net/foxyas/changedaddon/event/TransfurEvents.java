package net.foxyas.changedaddon.event;

import com.mojang.datafixers.util.Either;
import net.foxyas.changedaddon.entity.api.IAlphaAbleEntity;
import net.foxyas.changedaddon.entity.api.TamableLatexEntityWithTameFunction;
import net.foxyas.changedaddon.entity.defaults.tamable.*;
import net.foxyas.changedaddon.init.ChangedAddonGameRules;
import net.foxyas.changedaddon.init.ChangedAddonTransfurVariants;
import net.foxyas.changedaddon.item.armor.HazardBodySuit;
import net.foxyas.changedaddon.network.ChangedAddonVariables;
import net.foxyas.changedaddon.process.UntransfurReason;
import net.foxyas.changedaddon.variant.TransfurVariantInstanceExtensor;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.*;
import net.ltxprogrammer.changed.entity.ai.AssimilationDecisionHandler;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

import static net.ltxprogrammer.changed.process.TransfurEvents.*;

@Mod.EventBusSubscriber
public class TransfurEvents {

    @SubscribeEvent
    public static void whenTransfurred(ProcessTransfur.EntityVariantAssigned changedVariantEvent) {
        TransfurVariant<?> variant = changedVariantEvent.originalVariant;
        if (variant == null) return;

        LivingEntity entity = changedVariantEvent.livingEntity;
        if (entity.level().isClientSide()) return;

        if (!entity.level.getLevelData().getGameRules().getBoolean(ChangedAddonGameRules.NEED_PERMISSION_FOR_BOSS_TRANSFUR))
            return;

        if (!(entity instanceof Player player)) {
            return;
        }
        if (ChangedAddonVariables.ofPlayerSafe(player).isEmpty()) return;

        if (variant.is(ChangedAddonTransfurVariants.EXPERIMENT_009_BOSS) && !getVarsIfPlayerOrDef(entity).hasPermissionToBe(variant)) {
            changedVariantEvent.variant = ChangedAddonTransfurVariants.EXPERIMENT_009.get();
        }
        if (variant.is(ChangedAddonTransfurVariants.EXPERIMENT_10_BOSS) && !getVarsIfPlayerOrDef(entity).hasPermissionToBe(variant)) {
            changedVariantEvent.variant = ChangedAddonTransfurVariants.EXPERIMENT_10.get();
        }
    }


    @SubscribeEvent
    public static void whenTransfurredByAlpha(AssimilationDecisionEvent event) {
        event.appendTransfurListener(newEntity -> {
            if (newEntity == null) return;

            TransfurVariantInstance<?> instance = newEntity.getTransfurVariantInstance();

            if (instance == null || instance.transfurContext == null) return;

            TransfurContext context = instance.transfurContext;
            Either<IAbstractChangedEntity, ILatexAssimilatedEntity> contextSource = context.source();
            if (contextSource == null) return;

            contextSource.ifLeft(source -> {
                if (!source.wantAbsorption() || context.cause() == TransfurCause.GRAB_REPLICATE) return;

                if (source.getChangedEntity() instanceof IAlphaAbleEntity alphaSource && newEntity.getChangedEntity() instanceof IAlphaAbleEntity targetAlpha) {
                    targetAlpha.setAlpha(alphaSource.isAlpha());
                    targetAlpha.setAlphaScale(alphaSource.alphaAdditionalScale());
                }
            });
        });
    }

    @SubscribeEvent
    public static void whenTransfurredByAlphaGeneric(LatexAssimilationDecisionEvent event) {
        event.appendTransfurListener(newEntity -> {
            LatexAssimilationDecision<?> decision = event.getDecision();
            if (newEntity == null || decision.method() == LatexAssimilationDecision.Method.ABSORPTION) return;

            TransfurContext context = decision.context();
            Either<IAbstractChangedEntity, ILatexAssimilatedEntity> contextSource = context.source();
            if (contextSource == null) return;

            contextSource.ifLeft(source -> {
                ChangedEntity sourceChangedEntity = source.getChangedEntity();
                if (!(sourceChangedEntity instanceof IAlphaAbleEntity sourceAlpha && sourceAlpha.isAlpha())) return;
                ChangedEntity newChangedEntity = newEntity.getChangedEntity();
                if (!source.wantAbsorption() || context.cause() == TransfurCause.GRAB_REPLICATE) {
                    if (source.isPlayer() && source.getEntity() instanceof Player player) {
                        if (newChangedEntity instanceof TamableLatexEntity) {
                            mayTameChangedEntity(player, sourceChangedEntity, newChangedEntity);
                        }
                    }
                }
            });
        });
    }

    @SubscribeEvent
    public static void stopLatexEntityAssimilationGoalsIfNotAssimilated(LatexAssimilationDecisionEvent event) {
        LivingEntity source = event.getSourceEntity();

        if (!(ProcessTransfur.getAssimilationDecisionHandler(source) instanceof AssimilationDecisionHandler.InjectWithTransfurGoals<?>)) return;
        if (!(source instanceof PathfinderMob pathfinderMob)) return;
        if (!(pathfinderMob instanceof PathFinderMobDataExtension ext)) return;

        if (!ext.isLatexAssimilated()) {
            event.setCanceled(true);
        }
    }

    public static void mayTameChangedEntity(Player player, ChangedEntity sourceChangedEntity, ChangedEntity newChangedEntity) {
        if (newChangedEntity instanceof AbstractDarkLatexEntity entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractCanTameSnepChangedEntity entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractExp2SnepChangedEntity entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractTamableLatexEntity entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractCanTameSnepChangedEntityFavors entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractCanTameChangedEntityFavors entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof AbstractExp2SnepChangedEntityFavors entity) {
            if (entity.getOwner() == null) {
                entity.tame(player);
            }
        }
        if (newChangedEntity instanceof TamableLatexEntityWithTameFunction entity) {
            entity.tameEntityForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void hazardSuitTryAbsorbTarget(LatexAssimilationDecisionEvent event) {
        LatexAssimilationDecision<?> original = event.getOriginalDecision();
        if (original.method() != LatexAssimilationDecision.Method.ABSORPTION) return;

        LivingEntity target = event.getEntity();
        LivingEntity sourceEntity = event.getSourceEntity();

        IAbstractChangedEntity iAbstractChangedEntity = IAbstractChangedEntity.forEither(sourceEntity);
        if (iAbstractChangedEntity != null) {
            GrabEntityAbilityInstance abilityInstance = iAbstractChangedEntity.getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());
            if (abilityInstance != null) {
                if (abilityInstance.grabbedEntity == target) {
                    Optional<AccessorySlots> forEntity = AccessorySlots.getForEntity(EntityUtil.maybeGetUnderlying(target));
                    if (forEntity.isEmpty()) return;

                    AccessorySlots accessorySlots = forEntity.get();
                    Optional<ItemStack> item = accessorySlots.getItem(ChangedAccessorySlots.FULL_BODY.get());
                    if (item.isEmpty()) return;

                    ItemStack stack = item.get();
                    if (stack.getItem() instanceof HazardBodySuit hazardBodySuit) {
                        if (hazardBodySuit.getClothingState(stack).getValue(HazardBodySuit.HELMET)) {
                            event.setCanceled(true);
                        }
                    }
                    return;
                }
            }
        }

        Optional<AccessorySlots> forEntity = AccessorySlots.getForEntity(EntityUtil.maybeGetUnderlying(sourceEntity));
        if (forEntity.isEmpty()) return;

        AccessorySlots accessorySlots = forEntity.get();
        Optional<ItemStack> item = accessorySlots.getItem(ChangedAccessorySlots.FULL_BODY.get());
        if (item.isEmpty()) return;

        ItemStack stack = item.get();
        if (stack.getItem() instanceof HazardBodySuit) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void cancelNonAlphaFusions(LatexFusionDecisionEvent event) {
        // Obtém as entidades subjacentes (importante para lidar com overlays/variantes)
        LivingEntity sourceEntity = EntityUtil.maybeGetUnderlying(event.getSourceEntity());
        LivingEntity targetEntity = EntityUtil.maybeGetUnderlying(event.getTargetEntity());

        // Se a origem da fusão for um jogador, ignoramos a regra de hierarquia
        if (sourceEntity instanceof Player) {
            return;
        }

        // Verifica se ambos possuem a capacidade de serem Alpha
        if (!(sourceEntity instanceof IAlphaAbleEntity sourceAlpha) || !(targetEntity instanceof IAlphaAbleEntity targetAlpha)) {
            return;
        }

        // Lógica: Se o que inicia a fusão NÃO é alpha, mas o alvo É alpha, o instinto impede
        if (!sourceAlpha.isAlpha() && targetAlpha.isAlpha()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void whenKilledAfterTransfurredByAlpha(ReplaceEntityEvent event) {
        LivingEntity toReplace = event.getEntityToReplace();
        ChangedEntity replacement = event.getReplacementEntity();

        if (!(resolveChangedEntity(toReplace) instanceof IAlphaAbleEntity toReplaceAlpha)) return;

        if (replacement instanceof IAlphaAbleEntity alphaReplacement) {
            alphaReplacement.setAlpha(toReplaceAlpha.isAlpha());
            alphaReplacement.setAlphaScale(toReplaceAlpha.alphaAdditionalScale());
        }
    }

    @SubscribeEvent
    public static void syncFusionFromAlphaState(LatexFusionEvent event) {
        LivingEntity source = EntityUtil.maybeGetOverlaying(event.getSourceEntity());
        if (!(source instanceof IAlphaAbleEntity sourceAlpha)) {
            return;
        }

        LivingEntity targetEntity = EntityUtil.maybeGetOverlaying(event.getTargetEntity());
        if (targetEntity instanceof Player player) {
            TransfurVariantInstance<?> transfurVariant = ProcessTransfur.getPlayerTransfurVariant(player);
            if (transfurVariant != null && transfurVariant.getChangedEntity() instanceof IAlphaAbleEntity iAlphaAbleEntity) {
                iAlphaAbleEntity.setAlpha(sourceAlpha.isAlpha());
                iAlphaAbleEntity.setAlphaScale(sourceAlpha.alphaAdditionalScale());
            }
            return;
        }

        if (targetEntity instanceof IAlphaAbleEntity targetAlpha) {
            targetAlpha.setAlpha(sourceAlpha.isAlpha());
            targetAlpha.setAlphaScale(sourceAlpha.alphaAdditionalScale());
        }
    }

//  Foxyas: Keep this code as an Example code on how to use the new Event. check DazedLatexEntity$makeLatexAssimilationDecision to see how to use on a entity
//    @SubscribeEvent
//    public static void makeDazedLatexBuffAfterGrabAssimilation(LatexAssimilationDecisionEvent event) {
//        LatexAssimilationDecision<?> decision = event.getDecision();
//        LivingEntity target = event.getEntity();
//        Either<IAbstractChangedEntity, ILatexAssimilatedEntity> source = decision.context().source();
//        if (source == null) return;
//        if (target.level().isClientSide()) return;
//        source.ifLeft(sourceEntity -> {
//            if (!(sourceEntity.getChangedEntity() instanceof DazedLatexEntity) || decision.method() != LatexAssimilationDecision.Method.ABSORPTION) return;
//            sourceEntity.getAbilityInstanceSafe(ChangedAbilities.GRAB_ENTITY_ABILITY.get()).ifPresent(abilityInstance -> {
//                if (abilityInstance.grabbedEntity == target)
//                    event.setTransfurVariant(ChangedAddonTransfurVariants.BUFF_DAZED_LATEX.get());
//            });
//        });
//    }

    public static Entity resolveChangedEntity(Entity entity) {
        if (entity instanceof Player player) {
            TransfurVariantInstance<?> transfur = ProcessTransfur.getPlayerTransfurVariant(player);
            if (transfur != null) {
                return transfur.getChangedEntity();
            }
        }

        return entity;
    }

    @SubscribeEvent
    public static void cancelUntransfur(UntransfurEvent untransfurEvent) {
        Player player = untransfurEvent.getPlayer();
        if (ProcessTransfur.getPlayerTransfurVariant(player) instanceof TransfurVariantInstanceExtensor ext) {
            untransfurEvent.setCanceled(ext.getUntransfurImmunity(untransfurEvent.untransfurReason));
        }
    }

    @SubscribeEvent
    public static void cancelUntransfur(UntransfurPlayerEvent untransfurEvent) {
        if (untransfurEvent instanceof UntransfurPlayerByCommandEvent commandEvent)
            return; // let the cancelUntransfurByCommand handle it.

        Player player = untransfurEvent.getPlayer();
        TransfurVariantInstance<?> variantInstance = ProcessTransfur.getPlayerTransfurVariant(player);
        if (variantInstance instanceof TransfurVariantInstanceExtensor ext) {

            untransfurEvent.setCanceled(ext.getUntransfurImmunity(UntransfurReason.SURVIVAL));
        }
    }

    @SubscribeEvent
    public static void cancelUntransfurByCommand(UntransfurPlayerByCommandEvent untransfurEvent) {
        Player player = untransfurEvent.getPlayer();
        if (ProcessTransfur.getPlayerTransfurVariant(player) instanceof TransfurVariantInstanceExtensor ext) {
            untransfurEvent.setCanceled(ext.getUntransfurImmunity(UntransfurReason.COMMAND));
            if (untransfurEvent.isCanceled()) {
                displayUntransfurCommandFailText(player);
            }
        }
    }

    private static void displayUntransfurCommandFailText(Player player) {
        player.displayClientMessage(Component.translatable("changed_addon.untransfur.fail"), true);
    }

    public static ChangedAddonVariables.PlayerVariables getVarsIfPlayerOrDef(LivingEntity entity) {
        return entity.getCapability(ChangedAddonVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ChangedAddonVariables.PlayerVariables());
    }

    public static class AbsorbedEntitySpecificEvent extends Event {
        private final LivingEntity target;
        public final @NotNull IAbstractChangedEntity entity;

        public AbsorbedEntitySpecificEvent(LivingEntity target, @NotNull IAbstractChangedEntity entity) {
            this.target = target;
            this.entity = entity;
        }

        public boolean isCancelable() {
            return true;
        }

        public LivingEntity getTarget() {
            return target;
        }
    }

    public static class AssimilatedEntitySpecificEvent extends Event {
        private final LivingEntity target;
        public final @NotNull IAbstractChangedEntity entity;

        public AssimilatedEntitySpecificEvent(LivingEntity target, @NotNull IAbstractChangedEntity entity) {
            this.target = target;
            this.entity = entity;
        }

        public boolean isCancelable() {
            return true;
        }

        public LivingEntity getTarget() {
            return target;
        }
    }
}
