package net.foxyas.changedaddon.entity.defaults.tamable;

import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.entity.api.*;
import net.foxyas.changedaddon.init.ChangedAddonMobEffects;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.foxyas.changedaddon.init.ChangedAddonTransfurVariants;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.AbstractSnowLeopard;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.IExtensibleEnum;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractExp2SnepChangedEntity extends AbstractCanTameSnepChangedEntity implements ICoatLikeEntity, ICustomPatReaction, ISafeChangedEntity, IDynamicRideOffsetEntity, ChangedEntityExtension {
    protected static final EntityDataAccessor<Boolean> UNFUSED_FROM_HOST = SynchedEntityData.defineId(AbstractExp2SnepChangedEntity.class, EntityDataSerializers.BOOLEAN);

    public AbstractExp2SnepChangedEntity(EntityType<? extends AbstractSnowLeopard> type, Level level) {
        super(type, level);
    }

    public static LootTable.@NotNull Builder getLoot() {
        return LootTable.lootTable();
    }

    @Override
    public boolean shouldScareVillagers(ChangedEntity entity, AbstractVillager villager) {
        return ISafeChangedEntity.super.shouldScareVillagers(entity, villager);
    }

    @Override
    public boolean isUnfusedFromHost() {
        return this.entityData.get(UNFUSED_FROM_HOST);
    }

    @Override
    public void setUnfusedFromHost(boolean value) {
        this.entityData.set(UNFUSED_FROM_HOST, value);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(UNFUSED_FROM_HOST, false);

    }

    @Override
    public int getDripParticleMultiplier() {
        int dripParticleMultiplier = ChangedEntityExtension.super.getDripParticleMultiplier();
        if (this.isUnfusedFromHost()) {
            return dripParticleMultiplier * 4;
        }
        return dripParticleMultiplier;
    }

    @Override
    public float getDripRate(float damage) {
        float dripRate = super.getDripRate(damage);
        if (this.isUnfusedFromHost()) {
            return dripRate * 4;
        }
        return dripRate;
    }

    @Override
    public void stopSleeping() {
        super.stopSleeping();
    }

    @Override
    public void startSleeping(@NotNull BlockPos blockPos) {
        super.startSleeping(blockPos);
    }

    @Override
    public void variantTick(Level level) {
        super.variantTick(level);
        GrabEntityAbilityInstance grab = getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());

        if (grab != null) {
            if (grab instanceof GrabEntityAbilityExtensor extensor) extensor.setAllowGrabTransfurred(true);

            if (grab.grabbedEntity != null) {
                boolean isExp2 = getSelfVariant() != null &&
                        (getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant()) ||
                                getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant()));

                if (isExp2) {
                    LivingEntity grabbed = grab.grabbedEntity;
                    LivingEntity overlaying = EntityUtil.maybeGetOverlaying(grabbed);

                    if (!(overlaying instanceof AbstractExp2SnepChangedEntity)) {

                        if (grabbed.tickCount % 20 == 0) {
                            grabbed.addEffect(new MobEffectInstance(
                                    ChangedAddonMobEffects.TRANSFUR_SICKNESS.get(),
                                    100,
                                    0,
                                    true,
                                    true
                            ));
                        }
                    }
                }
            }
        }
    }

    public boolean isBiped() {
        return true;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("UnfusedFromHost"))
            this.setUnfusedFromHost(tag.getBoolean("UnfusedFromHost"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("UnfusedFromHost", this.isUnfusedFromHost());
    }

    @Override
    protected boolean targetSelectorTest(LivingEntity livingEntity) {
        return super.targetSelectorTest(livingEntity) && livingEntity != this.getOwner();
    }

    public boolean isPreventingPlayerRest(Player player) {
        if (isTame() && player.getUUID().equals(getOwnerUUID()))
            return false;
        return super.isPreventingPlayerRest(player);
    }

    protected void spawnTamingParticles(boolean success) {
        ParticleOptions particleoptions = ParticleTypes.HEART;
        if (!success) {
            particleoptions = ParticleTypes.SMOKE;
        }

        for (int i = 0; i < 7; ++i) {
            double d0 = this.random.nextGaussian() * 0.02D;
            double d1 = this.random.nextGaussian() * 0.02D;
            double d2 = this.random.nextGaussian() * 0.02D;
            this.level.addParticle(particleoptions, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), d0, d1, d2);
        }

    }

    public void handleEntityEvent(byte event) {
        if (event == 7) {
            this.spawnTamingParticles(true);
        } else if (event == 6) {
            this.spawnTamingParticles(false);
        } else {
            super.handleEntityEvent(event);
        }

    }

    public boolean hasFavorSystem() {
        return false;
    }

    @Override
    public boolean onPattedByIn(LivingEntity patterLiving, InteractionHand hand, EntityHitResult pattedLocation) {
        if (!(patterLiving instanceof Player patter)) {
            return false;
        }

        boolean isPlayerTransfur = (ProcessTransfur.getPlayerTransfurVariant(patter) != null);
        boolean isPlayerTransfurInExp2 = (ProcessTransfur.getPlayerTransfurVariant(patter) != null
                && ((ProcessTransfur.getPlayerTransfurVariant(patter)).is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant())
                || ProcessTransfur.getPlayerTransfurVariant(patter).is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant())));

        boolean isTargetTransfurInExp2 = (getSelfVariant() != null
                && (getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant())
                || getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant())));

        if (isPlayerTransfur) {
            if (!isPlayerTransfurInExp2 && isTargetTransfurInExp2) {
                patter.addEffect(new MobEffectInstance(ChangedAddonMobEffects.TRANSFUR_SICKNESS.get(), 2400, 100, false, false));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onPatEntity(LivingEntity self, InteractionHand hand, LivingEntity patTarget) {
        if (self instanceof Player patter) {
            boolean isPlayerTransfur = ProcessTransfur.isPlayerTransfurred(patter);
            boolean isPlayerTransfurInExp2 = (ProcessTransfur.getPlayerTransfurVariant(patter) != null
                    && ((ProcessTransfur.getPlayerTransfurVariant(patter)).is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant())
                    || ProcessTransfur.getPlayerTransfurVariant(patter).is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant())));
            if (patTarget instanceof Player patPlayerTarget) {
                boolean isTargetTransfur = ProcessTransfur.isPlayerLatex(patPlayerTarget);

                boolean isTargetTransfurInExp2 = (ProcessTransfur.getPlayerTransfurVariant(patPlayerTarget) != null
                        && (ProcessTransfur.getPlayerTransfurVariant(patPlayerTarget).is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant())
                        || ProcessTransfur.getPlayerTransfurVariant(patPlayerTarget).is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant())));

                if (isPlayerTransfur && isTargetTransfur) { //Add The Effect if is Transfur is Exp2
                    if (isPlayerTransfurInExp2 && !isTargetTransfurInExp2) {
                        patTarget.addEffect(new MobEffectInstance(ChangedAddonMobEffects.TRANSFUR_SICKNESS.get(), 2400, 100, false, false));
                        return true;
                    }
                }
            } else if (patTarget instanceof ChangedEntity patChangedEntityTarget) {
                boolean isTargetLatexTransfur = ProcessTransfur.isGoo(patChangedEntityTarget);

                boolean isTargetTransfurInExp2 = (patChangedEntityTarget.getSelfVariant() != null
                        && (patChangedEntityTarget.getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getMaleVariant())
                        || patChangedEntityTarget.getSelfVariant().is(ChangedAddonTransfurVariants.Gendered.EXP2.getFemaleVariant())));
                if (isPlayerTransfur && isTargetLatexTransfur) { //Add The Effect if is Transfur is Exp2
                    if (isPlayerTransfurInExp2 && !isTargetTransfurInExp2) {
                        patTarget.addEffect(new MobEffectInstance(ChangedAddonMobEffects.TRANSFUR_SICKNESS.get(), 2400, 100, false, false));
                        return true;
                    }
                }
            }
        }


        return false;
    }

    //TameType Use Type
    public boolean isTameItem(ItemStack stack, AbstractCanTameSnepChangedEntity.TameType tameType) {
        return isTameItem(stack) || stack.is(ItemTags.create(ResourceLocation.parse(tameType.Tag)));
    }

    //Default Use Type
    public boolean isTameItem(ItemStack stack) {
        return stack.is(ChangedAddonTags.Items.TAME_ITEM);
    }

    //Public enum TameType that just hold a string for the Items tag Logic
    public enum TameType implements IExtensibleEnum {
        CAT("changed_addon:cat_tame_items"),
        DOG("changed_addon:dog_tame_items");

        public final String Tag;

        TameType(String tag) {
            this.Tag = tag;
        }

        public static TameType create(String name, String tag) {
            throw new NotImplementedException("Not extended");
        }
    }
}
