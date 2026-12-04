package net.foxyas.changedaddon.entity.defaults;

import net.foxyas.changedaddon.entity.api.ICoatLikeEntity;
import net.foxyas.changedaddon.entity.api.ICustomPatReaction;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.common.IExtensibleEnum;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractUnfuseableChangedEntity extends ChangedEntity implements ICoatLikeEntity, ICustomPatReaction {
    protected static final EntityDataAccessor<Boolean> UNFUSED_FROM_HOST = SynchedEntityData.defineId(AbstractUnfuseableChangedEntity.class, EntityDataSerializers.BOOLEAN);

    public AbstractUnfuseableChangedEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    public static LootTable.@NotNull Builder getLoot() {
        return LootTable.lootTable();
    }

    protected void registerGoals() {
        super.registerGoals();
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
    public void stopSleeping() {
        super.stopSleeping();
    }

    @Override
    public void startSleeping(@NotNull BlockPos blockPos) {
        super.startSleeping(blockPos);
    }

    public boolean isBiped() {
        return true;
    }

    //TameType Use Type
    public boolean isTameItem(ItemStack stack, TameType tameType) {
        return super.isTameItem(stack) || stack.is(ItemTags.create(ResourceLocation.parse(tameType.Tag)));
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
