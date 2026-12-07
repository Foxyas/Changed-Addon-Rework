package net.foxyas.changedaddon.init;

import com.mojang.serialization.Codec;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.ability.tree.DamageResistanceNodeEffect;
import net.foxyas.changedaddon.ability.tree.FireAspectNodeEffect;
import net.ltxprogrammer.changed.ability.tree.NodeEffect;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ChangedAddonNodeEffects {
    public static final DeferredRegister<Codec<? extends NodeEffect>> REGISTRY =
            ChangedRegistry.ABILITY_NODE_EFFECTS.createDeferred(ChangedAddonMod.MODID);

    public static final RegistryObject<Codec<DamageResistanceNodeEffect>> DAMAGE_RESISTANCE_EFFECT =
            REGISTRY.register("damage_resistance", () -> DamageResistanceNodeEffect.CODEC);
    public static final RegistryObject<Codec<FireAspectNodeEffect>> FIRE_ASPECT_EFFECT =
            REGISTRY.register("fire_aspect", () -> FireAspectNodeEffect.CODEC);

    /** Call from your mod constructor: ChangedAddonNodeEffects.register(modEventBus); */
    public static void register(IEventBus bus) {
        REGISTRY.register(bus);
    }
}