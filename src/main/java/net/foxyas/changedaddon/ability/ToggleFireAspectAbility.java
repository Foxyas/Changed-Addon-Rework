package net.foxyas.changedaddon.ability;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.ltxprogrammer.changed.ability.*;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicInteger;

import static net.foxyas.changedaddon.ability.ToggleFireAspectAbility.Instance;

public class ToggleFireAspectAbility extends AbstractAbility<Instance> {

    public ToggleFireAspectAbility() {
        super(Instance::new);
    }

    @Override
    public boolean canUse(IAbstractChangedEntity entity) {
        return true;
    }

    @Override
    public UseType getUseType(IAbstractChangedEntity entity) {
        return UseType.MENU;
    }

    public static class Instance extends SimpleAbilityInstance {

        protected int fireTicksAmount;
        protected boolean active;

        public Instance(AbstractAbility<? extends SimpleAbilityInstance> ability, IAbstractChangedEntity entity) {
            super((AbstractAbility<SimpleAbilityInstance>) ability, entity);
            fireTicksAmount = 2;
            active = true;
        }

        public boolean isActive() {
            return active;
        }

        public void forceActive(boolean state) {
            this.active = state;
        }

        @Override
        public void startUsing() {
            this.active = !this.active;
        }

        public int getFireTicksAmount() {
            return fireTicksAmount;
        }

        public void setFireTicksAmount(int fireTicksAmount) {
            this.fireTicksAmount = fireTicksAmount;
        }

        @Override
        public void saveData(CompoundTag tag) {
            super.saveData(tag);
            tag.putBoolean("active", this.active);
            tag.putInt("fireTicksAmount", this.getFireTicksAmount());
        }

        @Override
        public void readData(CompoundTag tag) {
            super.readData(tag);
            this.active = tag.getBoolean("active");
            this.setFireTicksAmount(tag.getInt("fireTicksAmount"));
        }
    }

    @Mod.EventBusSubscriber(modid = ChangedAddonMod.MODID)
    public static class Handler {
        private Handler() {
        }

        @SubscribeEvent
        public static void onHurtVictim(LivingHurtEvent event) {
            LivingEntity victim = event.getEntity();

            if (event.getSource().getEntity() instanceof Player attacker) {
                AtomicInteger seconds = new AtomicInteger(0);
                ProcessTransfur.getPlayerTransfurVariantSafe(attacker).ifPresent(variant ->
                        variant.abilityInstances.forEach((ability, abilityInstance) -> {
                            if (abilityInstance instanceof ToggleFireAspectAbility.Instance instance) {
                                seconds.accumulateAndGet(instance.getFireTicksAmount(), Math::max);
                            }
                        })
                );
                if (seconds.get() > 0) {
                    int secs = ProtectionEnchantment.getFireAfterDampener(victim, seconds.get());
                    if (secs > 0) victim.setSecondsOnFire(secs);
                }
            }
        }
    }
}
