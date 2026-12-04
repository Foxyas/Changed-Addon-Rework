package net.foxyas.changedaddon.entity.defaults.tamable;

import net.ltxprogrammer.changed.entity.beast.AbstractSnowLeopard;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Deprecated
public abstract class AbstractExp2SnepChangedEntityFavors extends AbstractExp2SnepChangedEntity {

    public AbstractExp2SnepChangedEntityFavors(EntityType<? extends AbstractSnowLeopard> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean hasFavorSystem() {
        return true;
    }

    @Override
    protected float getTameChance(Player player, ItemStack itemStack) {
        boolean isTransfurred = ProcessTransfur.isPlayerTransfurred(player);

        if (!isTransfurred) {
            return 0.5f;
        } else {
            return 0.083f;
        }
    }
}
