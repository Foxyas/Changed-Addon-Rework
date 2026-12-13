package net.foxyas.changedaddon.command;

import com.mojang.brigadier.CommandDispatcher;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;
import java.util.List;

@Mod.EventBusSubscriber(modid = ChangedAddonMod.MODID)
public class TestIsFlyingCommand {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
            Commands.literal("testisflying")
                .requires(source -> source.hasPermission(2))
                .executes(context -> runCheck(context.getSource()))
        );
    }

    private static int runCheck(CommandSourceStack source) {
        Entity executor = source.getEntity();
        if (executor == null) {
            source.sendFailure(Component.literal("Run this command as an in-game entity/player."));
            return 0;
        }

        AABB area = executor.getBoundingBox().inflate(8.0D);
        List<ChangedEntity> entities = source.getLevel().getEntitiesOfClass(ChangedEntity.class, area);

        if (entities.isEmpty()) {
            source.sendSuccess(() -> Component.literal("No ChangedEntity found within 8 blocks."), false);
            return 0;
        }

        for (ChangedEntity changedEntity : entities) {
            String className = changedEntity.getClass().getName();
            String superName = changedEntity.getClass().getSuperclass() != null
                ? changedEntity.getClass().getSuperclass().getName()
                : "none";

            // 1. Check if a method literally named "isFlying" exists on the runtime class hierarchy
            String declaredStatus;
            try {
                Method m = changedEntity.getClass().getMethod("isFlying");
                declaredStatus = "found (" + m.getDeclaringClass().getName() + ")";
            } catch (NoSuchMethodException e) {
                declaredStatus = "MISSING on runtime class";
            }

            // 2. Direct call so you see the exact same behavior as normal code
            String callResult;
            try {
                boolean flying = changedEntity.isFlying();
                callResult = "returned " + flying;
            } catch (Throwable t) {
                callResult = "ERROR " + t.getClass().getSimpleName() + ": " + t.getMessage();
                t.printStackTrace();
            }

            final String line = String.format(
                "[%s] super=%s | getMethod=%s | call=%s",
                className, superName, declaredStatus, callResult
            );

            try {
                changedEntity.isFlying();
            } catch (NoSuchMethodError e) {
                e.printStackTrace();
            }

            source.sendSuccess(() -> Component.literal(line), false);
        }

        return entities.size();
    }
}