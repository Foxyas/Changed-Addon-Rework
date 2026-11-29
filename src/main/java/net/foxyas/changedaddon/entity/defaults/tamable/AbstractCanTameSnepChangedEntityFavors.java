package net.foxyas.changedaddon.entity.defaults.tamable;

import net.ltxprogrammer.changed.entity.beast.AbstractSnowLeopard;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AbstractCanTameSnepChangedEntityFavors extends AbstractCanTameSnepChangedEntity {

    public AbstractCanTameSnepChangedEntityFavors(EntityType<? extends AbstractSnowLeopard> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean hasFavorSystem() {
        return true;
    }
}
