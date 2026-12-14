package net.foxyas.changedaddon.procedure;

import net.foxyas.changedaddon.init.ChangedAddonTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class PhoenixHybridStatsProcedure {

    @SubscribeEvent
    public static void onEntityAttacked(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (!hasPhoenixHybridForm(entity)) return;

        DamageSource source = event.getSource();
        boolean reduceDamage = source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE);

        if (reduceDamage) {
            event.setAmount(0);
            event.setCanceled(true);
        }
    }

    private static boolean hasPhoenixHybridForm(Entity entity) {
        return entity instanceof Player player && ProcessTransfur.getPlayerTransfurVariant(player) != null && ProcessTransfur.getPlayerTransfurVariant(player).is(ChangedAddonTransfurVariants.PHOENIX_FOX_HYBRID);
    }

}
