package net.foxyas.changedaddon.entity.defaults.tamable;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;


public abstract class AbstractCanTameChangedEntityFavors extends AbstractTamableLatexEntity {

    public AbstractCanTameChangedEntityFavors(EntityType<? extends ChangedEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean hasFavorSystem() {
        return true;
    }
}
