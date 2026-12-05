package net.foxyas.changedaddon.entity.simple;

import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.init.ChangedAddonEntities;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.PlayMessages;

public class PhoenixFoxHybridEntity extends ChangedEntity {
    public PhoenixFoxHybridEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    public PhoenixFoxHybridEntity(PlayMessages.SpawnEntity ignoredSpawnEntity, Level level) {
        this(ChangedAddonEntities.PHOENIX_FOX_HYBRID.get(), level);
    }

    public static AttributeSupplier.Builder createLatexAttributes() {
        return ChangedEntity.createLatexAttributes().add(Attributes.FLYING_SPEED).add(ForgeMod.ENTITY_REACH.get()).add(ForgeMod.BLOCK_REACH.get());
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.NONE;
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        super.setAttributes(attributes);
    }

    @Override
    public void baseTick() {
        super.baseTick();
    }

    @Override
    public void variantTick(Level level) {
        super.variantTick(level);
        GrabEntityAbilityInstance grabEntityAbilityInstance = this.getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());
        if (grabEntityAbilityInstance instanceof GrabEntityAbilityExtensor extensor) {
            extensor.setTransfurDamageMode(false);
        }
    }
}
