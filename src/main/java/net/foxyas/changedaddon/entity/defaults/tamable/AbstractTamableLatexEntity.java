package net.foxyas.changedaddon.entity.defaults.tamable;

import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.ai.TamedEntityFavor;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.common.IExtensibleEnum;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractTamableLatexEntity extends ChangedEntity {

    public AbstractTamableLatexEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    public static LootTable.@NotNull Builder getLoot() {
        return LootTable.lootTable();
    }

    protected void registerGoals() {
        super.registerGoals();
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        super.setAttributes(attributes);
        attributes.getInstance(ChangedAttributes.AIR_CAPACITY.get()).setBaseValue(7.5);
        attributes.getInstance(ChangedAttributes.JUMP_STRENGTH.get()).setBaseValue(1.25);
        attributes.getInstance(ChangedAttributes.FALL_RESISTANCE.get()).setBaseValue(2.5);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    protected boolean isTamableBy(Player player) {
        return false;
    }

    public boolean isBiped() {
        return true;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    public boolean hasFavorSystem() {
        return false;
    }

    @Override
    protected InteractionResult tamedInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (hasFavorSystem()) {
                openFavorWheel(this, serverPlayer);
            }
        }

        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public boolean canDoFavor(TamedEntityFavor entityFavor) {
        if (!hasFavorSystem()) {
            return false;
        }
        return super.canDoFavor(entityFavor);
    }

    //TameType Use Type
    public boolean isTameItem(ItemStack stack, AbstractCanTameSnepChangedEntity.TameType tameType) {
        return isTameItem(stack) || stack.is(ItemTags.create(ResourceLocation.parse(tameType.Tag)));
    }

    //Default Use Type
    @Override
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

        public static AbstractCanTameSnepChangedEntity.TameType create(String name, String tag) {
            throw new NotImplementedException("Not extended");
        }
    }
}
