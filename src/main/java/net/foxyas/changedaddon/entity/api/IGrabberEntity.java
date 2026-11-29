package net.foxyas.changedaddon.entity.api;

import net.foxyas.changedaddon.ability.api.GrabEntityAbilityExtensor;
import net.foxyas.changedaddon.entity.ai.goals.abilities.MayCauseGrabDamageGoal;
import net.foxyas.changedaddon.entity.ai.goals.abilities.MayDropGrabbedEntityGoal;
import net.foxyas.changedaddon.entity.ai.goals.abilities.MayGrabTargetGoal;
import net.foxyas.changedaddon.init.ChangedAddonDamageSources;
import net.foxyas.changedaddon.init.ChangedAddonTags;
import net.foxyas.changedaddon.process.ProcessGrabbyEntities;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// Todo: remove/tweak this class since 0.16.0 will let any changed entity able to have a grabAbilityInstance
public interface IGrabberEntity {

    interface IHasGrabAbility {
        @Nullable
        GrabEntityAbilityInstance createGrabAbilityInstance(boolean isSafeByDefault);

        @Nullable
        default GrabEntityAbilityInstance mayGetGrabAbilityInstance() {
            return this instanceof IGrabberEntity iGrabber ? iGrabber.getGrabAbilityInstance() : null;
        }
    }

    interface ICanChokePlayers {
        default boolean doChokeDamage(LivingEntity target, DamageSource source, float amount) {
            return target.hurt(source, amount);
        }

        default DamageSource getChokeDamageSource(Level level) {
            return ChangedAddonDamageSources.CHOKE.source(level);
        }
    }

    interface IOverrideGrabberStats {
        default int getMaxGrabCooldown(int defaultValue) {
            return defaultValue;
        }
    }

    interface IGrabberCondition {
        boolean isAffectedByGrab();
    }

    interface IConditionalGrabber {
        boolean canCauseGrabDamage();

        default void onGrabAbilityCreated(GrabEntityAbilityInstance instance) {
        }
    }

    interface IHasGrabberGoals {
        default void makeGrabberGoals() {
            if (!(this instanceof Mob mob)) return;
            if (!(this instanceof IGrabberEntity grabber)) return;
            mob.goalSelector.addGoal(10, new MayDropGrabbedEntityGoal(grabber));
            mob.goalSelector.addGoal(10, new MayCauseGrabDamageGoal(grabber));

            // Todo: May Remove This in 0.16.0
            mob.goalSelector.addGoal(10, new MayGrabTargetGoal(grabber));
        }
    }

    EntityDataAccessor<Boolean> CAN_USE_GRAB = SynchedEntityData.defineId(ChangedEntity.class, EntityDataSerializers.BOOLEAN);
    EntityDataAccessor<Integer> GRAB_COOLDOWN = SynchedEntityData.defineId(ChangedEntity.class, EntityDataSerializers.INT);

    PathfinderMob asMob();

    default LivingEntity getGrabbedEntity() {
        return this.getGrabAbilityInstance() != null ? this.getGrabAbilityInstance().grabbedEntity : null;
    }

    GrabEntityAbilityInstance getGrabAbilityInstance();

    void setGrabAbilityInstance(GrabEntityAbilityInstance instance);

    default boolean isGrabbing() {
        return this.getGrabbedEntity() != null;
    }

    default GrabEntityAbilityInstance createGrabAbility() {
        return createGrabAbility(false);
    }

    @Deprecated // Changed Mod Will have they own method for that.
    default GrabEntityAbilityInstance createGrabAbility(boolean isSafeByDefault) {
        GrabEntityAbilityInstance instance = null;
        if (this instanceof AbstractDarkLatexEntity abstractDarkLatexEntity) {
            instance = abstractDarkLatexEntity.createGrabAbility();
        } else if (this instanceof IHasGrabAbility iHasGrabAbility) {
            instance = iHasGrabAbility.createGrabAbilityInstance(isSafeByDefault);
        } else if (this instanceof ChangedEntity changedEntity) {
            instance = new GrabEntityAbilityInstance(ChangedAbilities.GRAB_ENTITY_ABILITY.get(), IAbstractChangedEntity.forEntity(changedEntity));
        }

        if (instance instanceof GrabEntityAbilityExtensor grabEntityAbilityExtensor) {
            grabEntityAbilityExtensor.setSafeMode(isSafeByDefault);
        }

        if (instance != null && this instanceof IConditionalGrabber conditionalGrabber) {
            conditionalGrabber.onGrabAbilityCreated(instance);
        }

        return instance;
    }

    @Deprecated // Changed Mod Will have they own method for that.
    default GrabEntityAbilityInstance createSimpleGrabAbility() {
        return createGrabAbility(false);
    }

    @Deprecated // Changed Mod Will have they own method for that.
    default GrabEntityAbilityInstance createSafeGrabAbility() {
        return createGrabAbility(true);
    }

    // Todo: Remove this function since ChangedEntity will get such feature.
    default GrabEntityAbilityInstance makeGrabAbility() {
        return createGrabAbility(false);
    }

    default boolean canUseGrab() {
        return isAbleToGrab();
    }

    default void setCanUseGrab(boolean value) {
    }

    @Deprecated
    default void mayTickGrabAbility() {
        GrabEntityAbilityInstance grabAbilityInstance = this.getGrabAbilityInstance();
        if (grabAbilityInstance != null) {
            grabAbilityInstance.tickIdle();

            if (grabAbilityInstance.getController().getHoldTicks() > 0 && (grabAbilityInstance.canUse() && grabAbilityInstance.canKeepUsing())) {
                grabAbilityInstance.tick();
            }

        }
    }

    default void saveGrabAbilityInTag(CompoundTag tag) {
        CompoundTag grabInstanceTag = new CompoundTag();
        tag.putBoolean("canUseGrab", canUseGrab());

        GrabEntityAbilityInstance grabAbilityInstance = this.getGrabAbilityInstance();
        if (grabAbilityInstance != null) {
            grabAbilityInstance.saveData(grabInstanceTag);
            tag.putInt("grabCooldown", this.getGrabCooldown());
            tag.put("grabAbility", grabInstanceTag);
        }
    }

    default void readGrabAbilityInTag(CompoundTag tag) {
        if (tag.contains("canUseGrab")) this.setCanUseGrab(tag.getBoolean("canUseGrab"));

        CompoundTag grabAbilityTag = tag.getCompound("grabAbility");
        GrabEntityAbilityInstance grabAbilityInstance = this.getGrabAbilityInstance();
        if (grabAbilityInstance != null) {
            grabAbilityInstance.readData(grabAbilityTag);
            if (tag.contains("grabCooldown")) this.setGrabCooldown(tag.getInt("grabCooldown"));
        }
    }

    default void mayDropGrabbedEntity(DamageSource pDamageSource, float pDamageAmount) {
        if (!this.asMob().level().isClientSide()) {
            GrabEntityAbilityInstance grabAbilityInstance = getGrabAbilityInstance();
            if (grabAbilityInstance != null) {
                LivingEntity grabbedEntity = grabAbilityInstance.grabbedEntity;
                if (grabbedEntity != null) {
                    grabAbilityInstance.releaseEntity(false);
                    // manda packet de GRAB (tipo ARMS)
                    Changed.PACKET_HANDLER.send(
                            PacketDistributor.TRACKING_ENTITY.with(this::asMob),
                            new GrabEntityPacket(this.asMob(), grabbedEntity, GrabEntityPacket.GrabType.RELEASE)
                    );

                    setGrabCooldown(120);
                }
            }
        }
    }

    int getGrabCooldown();

    void setGrabCooldown(int i);

    default void applyGrabCooldown(int extraTime) {
        this.setGrabCooldown(getGrabMaxCooldown() + extraTime);
    }

    default int getGrabMaxCooldown() {
        int defaultValue = this instanceof ChangedEntity changedEntity ? ProcessGrabbyEntities.getMaxGrabCooldownOf(changedEntity) : 120;
        return this instanceof IOverrideGrabberStats o ? o.getMaxGrabCooldown(defaultValue) : defaultValue;
    }

    default boolean shouldRespectGrab(PathfinderMob entitiesTryingToTarget) {
        return entitiesTryingToTarget.getType().is(ChangedAddonTags.EntityTypes.IGNORE_GRABBED_TARGETS);
    }

    default int getGrabDamageCooldown() {
        if (this instanceof LivingEntity living) {
            Level level = living.level();
            Difficulty difficulty = level.getDifficulty();
            return switch (difficulty) {
                case HARD -> 5;
                case NORMAL -> 10;
                case EASY -> 20;
                case PEACEFUL -> 20 * 2;
            };
        }
        return 20 * 2;
    }

    default void setCausingGrabDamage(boolean value) {
        GrabEntityAbilityInstance grabAbilityInstance = this.getGrabAbilityInstance();
        if (grabAbilityInstance != null) {
            grabAbilityInstance.attackDown = value;
            if (grabAbilityInstance.suited) {
                grabAbilityInstance.useDown = value;
            }
        }
    }

    default boolean canCauseGrabDamage() {
        if (!(this instanceof LivingEntity living)) return false;
        GrabEntityAbilityInstance grabAbilityInstance = getGrabAbilityInstance();
        if (grabAbilityInstance == null) return false;

        if (living instanceof IConditionalGrabber iConditionalGrabber) return iConditionalGrabber.canCauseGrabDamage();
        if (living instanceof IAlphaAbleEntity iAlphaAbleEntity && iAlphaAbleEntity.isAlpha()) return true;

        if (living.getType().is(ChangedAddonTags.EntityTypes.ALWAYS_CAUSE_GRAB_DAMAGE)) {
            return true;
        }

        return living.level.getNearbyEntities(
                LivingEntity.class,
                TargetingConditions.forNonCombat()
                        .range(16)
                        .ignoreLineOfSight()
                        .ignoreInvisibilityTesting(),
                living,
                living.getBoundingBox().inflate(16)
        ).stream().noneMatch((e) -> {
            // 1. If X is the grabber, it does not block the damage
            if (e == living) return false;

            // 2. If X is the grabbed entity, it does not block the damage
            if (e == grabAbilityInstance.grabbedEntity) return false;

            // 3. Armor stands are considered inanimate/empty and do not block damage
            if (e instanceof ArmorStand) return false;

            // 4. Skip entities that are tagged to NOT target grabbed entities.
            // Since they won't interfere, they don't block they ability to cause damage.
            return !e.getType().is(ChangedAddonTags.EntityTypes.IGNORE_GRABBED_TARGETS);
        });
    }

    boolean isAbleToGrab();

    default boolean canEntityGrab(EntityType<?> selfType, Level level) {
        if (selfType.is(ChangedAddonTags.EntityTypes.CANT_USE_GRAB)) {
            return false;
        }
        if (this instanceof ChangedEntity changedEntity) {
            if (changedEntity.getUnderlyingPlayer() != null) {
                return false;
            }
            if (changedEntity instanceof IAlphaAbleEntity alphaAbleEntity) return alphaAbleEntity.isAlpha();
        }
        return selfType.is(ChangedAddonTags.EntityTypes.CAN_GRAB) || isAbleToGrab();
    }

    /// Optional Function to handle the grab type decision
    default GrabStrategy getGrabStrategy(LivingEntity target) {
        GrabEntityAbilityInstance grabAbilityInstance = getGrabAbilityInstance();
        if (this instanceof LivingEntity living && grabAbilityInstance != null) {
            if (living.getType().is(ChangedAddonTags.EntityTypes.CAN_GRAB_SUIT)) {
                // Check for available nearby targets within an 8-block radius (excluding self)
                List<LivingEntity> nearbyTargets = living.level.getNearbyEntities(
                        LivingEntity.class,
                        TargetingConditions.forNonCombat()
                                .range(16)
                                .ignoreLineOfSight()
                                .ignoreInvisibilityTesting(),
                        living,
                        living.getBoundingBox().inflate(16)
                ).stream().filter((e) -> {
                    // 1. If X is the grabber, it does not count.
                    if (e == living) return false;
                    if (e == target) return false;

                    // 2. If X is the grabbed entity, it does not count.
                    if (e == grabAbilityInstance.grabbedEntity) return false;

                    // 3. Armor stands are considered inanimate/empty and do not count.
                    if (e instanceof ArmorStand) return false;

                    // 4. Skip entities that are tagged to NOT target grabbed entities.
                    // Since they won't interfere, they don't block they ability to cause damage.
                    return !e.getType().is(ChangedAddonTags.EntityTypes.IGNORE_GRABBED_TARGETS);
                }).toList();

                // Prefer SUIT when no other targets are available.
                if (nearbyTargets.isEmpty()) {
                    return GrabStrategy.SUIT;
                }

                // Fallback to 25% chance when surrounded by multiple targets
                return living.getRandom().nextFloat() <= 0.25f ? GrabStrategy.SUIT : GrabStrategy.GRAB;
            }
        }
        return GrabStrategy.GRAB;
    }

    enum GrabStrategy {
        GRAB,
        SUIT;

        public boolean shouldSuit() {
            return this == SUIT;
        }
    }
}
