package net.foxyas.changedaddon.ability.active;

import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.active.SimpleAbility;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Acts like a flint and steel without needing the item: lights whatever block the user is looking at.
 */
public class PyroAbility extends SimpleAbility {
    private static final double REACH = 5.0D;

    public PyroAbility() {
        super();
    }

    @Override
    public boolean canUse(IAbstractChangedEntity entity) {
        return true;
    }

    @Override
    public UseType getUseType(IAbstractChangedEntity entity) {
        return UseType.INSTANT;
    }

    @Override
    public void startUsing(IAbstractChangedEntity entity) {
        super.startUsing(entity);

        LivingEntity living = entity.getEntity();
        Level level = living.level();
        if (level.isClientSide) return;
        Player player;
        if (living instanceof Player p) {
            player = p;
        } else {
            player = null;
        }

        if (!(living.pick(player != null ? player.getBlockReach() : REACH, 1.0F, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return;

        // Reuse the vanilla logic: lights fire, campfires, candles, TNT, etc. The stack is a throwaway, so nothing is consumed.
        ItemStack flintAndSteel = new ItemStack(Items.FLINT_AND_STEEL);
        Items.FLINT_AND_STEEL.useOn(new UseOnContext(level, null, InteractionHand.MAIN_HAND, flintAndSteel, hit));
        entity.getEntity().swing(InteractionHand.MAIN_HAND, true);
    }
}
