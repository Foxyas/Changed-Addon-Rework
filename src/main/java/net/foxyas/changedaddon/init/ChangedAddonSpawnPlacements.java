package net.foxyas.changedaddon.init;

import net.foxyas.changedaddon.entity.advanced.BuffDazedLatexEntity;
import net.foxyas.changedaddon.entity.advanced.DazedLatexEntity;
import net.foxyas.changedaddon.entity.simple.*;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

public class ChangedAddonSpawnPlacements {

    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        register(event, BuffDazedLatexEntity::addSpawnConfiguration);
        register(event, DazedLatexEntity::addSpawnConfiguration);
        register(event, LatexCheetahMale::addSpawnConfiguration);
        register(event, LatexCheetahFemale::addSpawnConfiguration);
        register(event, LatexSnowFoxMaleEntity::addSpawnConfiguration);
        register(event, LatexSnowFoxFemaleEntity::addSpawnConfiguration);
        register(event, MirrorWhiteTigerEntity::addSpawnConfiguration);
    }

    private static <T extends ChangedEntity> void register(SpawnPlacementRegisterEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChangedEntity::checkEntitySpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static <T extends ChangedEntity> void register(SpawnPlacementRegisterEvent event, Consumer<SpawnPlacementRegisterEvent> eventConsumer) {
        eventConsumer.accept(event);
    }

    public static void registerBus(IEventBus bus) {
        bus.addListener(ChangedAddonSpawnPlacements::onSpawnPlacements);
    }
}