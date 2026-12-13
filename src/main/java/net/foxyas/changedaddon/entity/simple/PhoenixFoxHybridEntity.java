package net.foxyas.changedaddon.entity.simple;

import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.init.ChangedAddonEntities;
import net.foxyas.changedaddon.util.ColorUtil;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.beast.AbstractFlyingCapableEntity;
import net.ltxprogrammer.changed.entity.beast.IFlyingCapable;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.PlayMessages;

public class PhoenixFoxHybridEntity extends AbstractFlyingCapableEntity {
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
    public Color3 getTransfurColor(TransfurCause cause) {
        return ColorUtil.lerpTFColor(Color3.getColor("#620f0f"), Color3.getColor("#c94318"), this.getUnderlyingPlayer());
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        super.setAttributes(attributes);
        attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(24f);
        attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.025f);
        attributes.getInstance(ForgeMod.SWIM_SPEED.get()).setBaseValue(0.8f);
        attributes.getInstance(Attributes.FLYING_SPEED).setBaseValue(0.125f);// player def 0.05f, 125% of 0.05f is 0.0625f, but for better npc movement we will use 0.125f
    }

    @Override
    public float getFlyingSpeed() {
        if (this.getUnderlyingPlayer() != null) {
            return super.getFlyingSpeed() * 1.25f; //125% of the default player fly speed. this check IS necessary, the variant of the player defines the "natural fly speed".
        }

//        4 = 1.5
//        x = 1.25
//        4*1.25/1.5 = 3.33

        float flySpeedAttribute = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * (this.isSprinting() ? 2 : 1);
        return isFlying() ? flySpeedAttribute * 4f : super.getFlyingSpeed() * 1.25f;
    }

    @Override
    public void baseTick() {
        super.baseTick();
    }

    @Override
    public void variantTick(Level level) {
        super.variantTick(level);
        var grabEntityAbilityInstance = this.getAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get());
        if (grabEntityAbilityInstance instanceof GrabEntityAbilityExtensor extensor) {
            extensor.setTransfurDamageMode(false);
        }
    }
}
