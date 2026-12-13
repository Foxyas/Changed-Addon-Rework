package net.foxyas.changedaddon.entity.simple;

import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.entity.api.IAlphaAbleEntity;
import net.foxyas.changedaddon.entity.api.IDynamicInventoryRender;
import net.foxyas.changedaddon.entity.api.IDynamicRideOffsetEntity;
import net.foxyas.changedaddon.entity.api.IGrabberEntity;
import net.foxyas.changedaddon.entity.defaults.AbstractDarkLatexFlyingCapableEntity;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.foxyas.changedaddon.init.ChangedAddonAttributes;
import net.foxyas.changedaddon.variant.IVariantExtraStats;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.active.SimpleAbilityInstance;
import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision.Method;
import net.ltxprogrammer.changed.entity.beast.DarkLatexEntity;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.Objects;

public class DarkLatexYufengQueenEntity extends AbstractDarkLatexFlyingCapableEntity implements IVariantExtraStats,
        GrabEntityAbilityExtensor.IOverrideGrabAbilityTargetConditions, IAlphaAbleEntity, IDynamicInventoryRender, IDynamicRideOffsetEntity {

    protected final SimpleAbilityInstance summonPups;

    public DarkLatexYufengQueenEntity(EntityType<? extends DarkLatexYufengQueenEntity> entityType, Level level) {
        super(entityType, level);

        summonPups = registerAbility(ability -> this.wantToSummon(), new SimpleAbilityInstance(ChangedAddonAbilities.SUMMON_DL_PUP.get(), IAbstractChangedEntity.forEntity(this)));
    }

    public static AttributeSupplier.Builder createLatexAttributes() {
        return ChangedEntity.createLatexAttributes().add(Attributes.FLYING_SPEED).add(ForgeMod.ENTITY_REACH.get()).add(ForgeMod.BLOCK_REACH.get());
    }

    @Override
    protected TransfurVariant<?> getTransfurVariant(Method method) {
        if (method == Method.ABSORPTION) {
            return super.getSelfVariant();
        }

        return ChangedTransfurVariants.DARK_LATEX_YUFENG.get();
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        super.setAttributes(attributes);
        AttributePresets.dragonLike(attributes);
        Objects.requireNonNull(attributes.getInstance(Attributes.MOVEMENT_SPEED)).setBaseValue(1.15f);
        Objects.requireNonNull(attributes.getInstance(ForgeMod.ENTITY_REACH.get())).setBaseValue(3.5F); // oh my LARD!!! it was a pain in the ass to figure out how to modify that attribute
        Objects.requireNonNull(attributes.getInstance(ForgeMod.BLOCK_REACH.get())).setBaseValue(5F);
        Objects.requireNonNull(attributes.getInstance(Attributes.ATTACK_DAMAGE)).setBaseValue(4F);
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.TRANSFUR_DAMAGE.get())).setBaseValue(5f);
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.JUMP_STRENGTH.get())).setBaseValue(1.5F);
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.FALL_RESISTANCE.get())).setBaseValue(2F);
        Objects.requireNonNull(attributes.getInstance(Attributes.ATTACK_KNOCKBACK)).setBaseValue(1.5F);
        Objects.requireNonNull(attributes.getInstance(Attributes.MAX_HEALTH)).setBaseValue(40F);
        Objects.requireNonNull(attributes.getInstance(Attributes.ARMOR)).setBaseValue(8F);
        Objects.requireNonNull(attributes.getInstance(Attributes.ARMOR_TOUGHNESS)).setBaseValue(2F);
        Objects.requireNonNull(attributes.getInstance(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(0.6F);
        Objects.requireNonNull(attributes.getInstance(Attributes.FLYING_SPEED)).setBaseValue(0.15F);// player def 0.05, 150% of 0.05 is 0.075, but for better npc movement we will use 0.15
    }

    @Override
    protected boolean targetSelectorTest(LivingEntity livingEntity) {
        if (LatexType.getEntityLatexType(livingEntity) == ChangedLatexTypes.WHITE_LATEX.get()) {
            return false;
        } else {
            return super.targetSelectorTest(livingEntity);
        }
    }

    public boolean wantToSummon() {
        return getTarget() != null;
    }

    @Override
    public Color3 getTransfurColor(TransfurCause cause) {
        return Color3.fromInt(0x3d3d3d);
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.ABSORPTION;
    }


    @Override
    public void baseTick() {
        super.baseTick();
        if (this instanceof IGrabberEntity grabberEntity) {
            GrabEntityAbilityInstance grabAbilityInstance = grabberEntity.getGrabAbilityInstance();

            if (grabAbilityInstance.grabbedEntity != null) {
                this.setYya(0.25f); // Start to fly up to cause fall damage when the target break free of the grab
            }
        }
    }

    @Override
    public boolean canGrabEntity(LivingEntity livingTarget, GrabEntityAbilityInstance grabEntityAbilityInstance) {
        boolean couldGrabEntity = GrabEntityAbilityExtensor.IOverrideGrabAbilityTargetConditions.super.canGrabEntity(livingTarget, grabEntityAbilityInstance);
        if (!couldGrabEntity && EntityUtil.maybeGetOverlaying(livingTarget) instanceof ChangedEntity changedEntity && changedEntity instanceof DarkLatexEntity) {
            if (livingTarget instanceof Player player) {
                TransfurVariantInstance<?> variantInstance = ProcessTransfur.getPlayerTransfurVariant(player);
                if (variantInstance != null && variantInstance.isTransfurring()) {
                    return false;
                }
            }
            if (changedEntity instanceof WolfyEntity) {
                return false;
            }

            var selfAlpha = this;
            if (changedEntity instanceof IAlphaAbleEntity targetAlpha) {
                if (targetAlpha.isAlpha() && !selfAlpha.isAlpha()) {
                    return false;
                }
                if (targetAlpha.isAlpha() && selfAlpha.isAlpha()) {
                    return selfAlpha.alphaAdditionalScale() >= targetAlpha.alphaAdditionalScale();
                }
            }

            return !(changedEntity instanceof DarkLatexYufengQueenEntity);
        }

        return couldGrabEntity;
    }

    @Override
    public boolean isAlpha() {
        return true;
    }

    @Override
    public float alphaAdditionalScale() {
        return 0; // 0 is "use the normal size"
    }

    @Override
    public void setAlpha(boolean alpha) {
        if (!entityData.hasItem(IS_ALPHA)) {
            return;
        }

        if (this.isAlpha() != alpha) {
            this.getEntityData().set(IS_ALPHA, alpha);
            this.refreshDimensions();
            refreshAttributes(this);
            refreshAttributesForHost(this);
        }
    }

    @Override
    public void setAlphaScale(float scale) {
        AttributeInstance alphaScale = this.getAttribute(ChangedAddonAttributes.ALPHA_GENE_SCALE.get());
        if (alphaScale == null) {
            return;
        }

        if (this.alphaAdditionalScale() != scale) {
            alphaScale.setBaseValue(scale);
            this.refreshDimensions();
            refreshAttributes(this);
            refreshAttributesForHost(this);
            onAlphaStateUpdate();
        }
    }

    @Override
    public Vec3 getInventoryRenderScale() {
        return new Vec3(0.75f, 0.75f, 0.75f);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("isFlying")) {
            setFlying(tag.getBoolean("isFlying"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isFlying", isFlying());
    }

    @Override
    public double getPassengersRidingOffset() {
        if (this.getPose() == Pose.STANDING || this.getPose() == Pose.CROUCHING) {
            return super.getPassengersRidingOffset() + this.getTorsoYOffset(this) + (this.isCrouching() ? 1.2 : 1.15);
        }
        return getTorsoYOffsetForFallFly(this);
    }

    @Override
    public void removeAlphaGoals() {
    }

    @Override
    public void addAlphaGoals() {
    }

    @Override
    public float getFlyingSpeed() {
        if (this.getUnderlyingPlayer() != null) {
            return super.getFlyingSpeed() * 1.5f; //150% of the default player fly speed. this check IS necessary, the variant of the player defines the "natural fly speed".
        }

        float flySpeedAttribute = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * (this.isSprinting() ? 2 : 1);
        return isFlying() ? flySpeedAttribute * 4 : super.getFlyingSpeed() * 1.5f;
    }

    @Override
    public boolean isMaskless() {
        return false;
    }
}
