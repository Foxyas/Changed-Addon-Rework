package net.foxyas.changedaddon.ability.active;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.active.SimpleToggleAbilityInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicInteger;

import static net.foxyas.changedaddon.ability.active.ToggleFireAspectAbility.Instance;

public class ToggleFireAspectAbility extends AbstractAbility<Instance> {

    public ToggleFireAspectAbility() {
        super((abstractAbility, entity) -> new Instance(abstractAbility, entity, true));
    }

    @Override
    public UseType getUseType(IAbstractChangedEntity entity) {
        return UseType.MENU;
    }

    public static class Instance extends SimpleToggleAbilityInstance {

        protected int fireTicksAmount;

        public Instance(AbstractAbility<? extends SimpleToggleAbilityInstance> ability, IAbstractChangedEntity entity, boolean startActive) {
            super((AbstractAbility<SimpleToggleAbilityInstance>) ability, entity, startActive);
            fireTicksAmount = this.getAbilityLevel();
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
            tag.putInt("fireTicksAmount", this.getFireTicksAmount());
        }

        @Override
        public void readData(CompoundTag tag) {
            super.readData(tag);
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
