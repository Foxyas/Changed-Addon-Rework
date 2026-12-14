package net.foxyas.changedaddon.client.renderer.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.foxyas.changedaddon.configuration.ChangedAddonClientConfiguration;
import net.foxyas.changedaddon.entity.advanced.LuminaraFlowerBeastEntity;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Mod.EventBusSubscriber(modid = "changed_addon", value = Dist.CLIENT)
public class LuminaraVoidStepRenderer {

    private static final ResourceLocation COSMIC =
            ResourceLocation.parse("changed_addon:textures/effect/cosmic.png");

    private static final float POP_IN_SECONDS = 0.25f;
    private static final float POP_OUT_SECONDS = 0.2f;

    /** Blocks currently visible, including the ones still popping out. */
    private static final Map<BlockPos, Tile> TILES = new HashMap<>();
    private static ClientLevel lastLevel;
    private static long lastFrame;

    private static final long SOUND_COOLDOWN_NANOS = 120_000_000L; // 0.12 s
    private static long lastPopInSound;
    private static long lastPopOutSound;

    private static class Tile {
        VoxelShape shape;
        float progress; // 0 = hidden, 1 = fully shown
        boolean leaving; // true while popping out
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!ChangedAddonClientConfiguration.VOID_WALK_VISUAL_EFFECT.get()) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        if (mc.level != lastLevel) { // changed world or dimension
            TILES.clear();
            lastLevel = mc.level;
        }

        long now = System.nanoTime();
        float delta = Math.min((now - lastFrame) / 1.0E9f, 0.05f); // seconds, capped after lag spikes
        lastFrame = now;

        // Keyed by position, so two entities on the same block don't draw it twice
        Map<BlockPos, VoxelShape> shapes = new HashMap<>();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || !canVoidWalk(living) || !living.onGround()) continue;

            AABB box = living.getBoundingBox();
            int y = Mth.floor(box.minY - 0.01);

            for (BlockPos pos : BlockPos.betweenClosed(
                    Mth.floor(box.minX), y, Mth.floor(box.minZ),
                    Mth.floor(box.maxX - 1.0E-7), y, Mth.floor(box.maxZ - 1.0E-7))) {
                // An unloaded chunk (e.g. right after a teleport) also returns VOID_AIR on the client.
                // ClientLevel.hasChunk() is always true, so ask the chunk source instead.
                if (mc.level.getChunkSource().getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, false) == null) {
                    continue;
                }

                BlockState state = mc.level.getBlockState(pos);
                if (!state.is(Blocks.VOID_AIR)) continue;

                // Passing the entity as context makes your mixin run
                VoxelShape shape = state.getCollisionShape(mc.level, pos, CollisionContext.of(living));
                if (!shape.isEmpty()) {
                    shapes.put(pos.immutable(), shape); // betweenClosed reuses one mutable pos
                }
            }
        }

        // New blocks get a tile; the shape is stored so it can still be drawn while popping out
        for (Map.Entry<BlockPos, VoxelShape> entry : shapes.entrySet()) {
            BlockPos pos = entry.getKey();
            Tile tile = TILES.get(pos);
            // Pop in: a new block, or one that was stepped on again while popping out
            if ((tile == null || tile.leaving) && now - lastPopInSound >= SOUND_COOLDOWN_NANOS) {
                playStepSound(mc.level, pos, 0.9f, 0.6f);
                lastPopInSound = now;
            }
            if (tile == null) {
                tile = new Tile();
                TILES.put(pos, tile);
            }
            tile.shape = entry.getValue();
            tile.leaving = false;
        }

        Iterator<Map.Entry<BlockPos, Tile>> iterator = TILES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Tile> entry = iterator.next();
            Tile tile = entry.getValue();
            if (shapes.containsKey(entry.getKey())) {
                tile.progress = Math.min(1f, tile.progress + delta / POP_IN_SECONDS);
            } else {
                // Only on the first frame of the pop out
                if (!tile.leaving && now - lastPopOutSound >= SOUND_COOLDOWN_NANOS) {
                    playStepSound(mc.level, entry.getKey(), 0.5f, 0.4f);
                    lastPopOutSound = now;
                }
                tile.leaving = true;
                tile.progress -= delta / POP_OUT_SECONDS;
                if (tile.progress <= 0f) iterator.remove();
            }
        }

        if (TILES.isEmpty()) return;

        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean fancy = ChangedAddonClientConfiguration.VOID_WALK_FANCY_EFFECT.get();
        RenderType renderType = fancy ? RenderType.endPortal() : RenderType.text(COSMIC);
        VertexConsumer consumer = buffers.getBuffer(renderType);
        float scroll = (System.currentTimeMillis() % 20000L) / 20000f;

        TILES.forEach((pos, tile) -> {
            poseStack.pushPose();
            poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);

            // Scale around the center of the top face, where the feet are
            float scale = easeOutBack(tile.progress);
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5, -1.0, -0.5);

            Matrix4f matrix = poseStack.last().pose();
            tile.shape.forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
                if (fancy) {
                    box(consumer, matrix, (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1);
                } else {
                    fastTop(consumer, matrix, (float) x0, (float) z0, (float) x1, (float) y1, (float) z1, scroll);
                }
            });
            poseStack.popPose();
        });

        buffers.endBatch(renderType);
    }

    private static void playStepSound(ClientLevel level, BlockPos pos, float basePitch, float volume) {
        float pitch = basePitch + level.random.nextFloat() * 0.3f;
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Goes a bit past 1 and settles back, which gives the "pop". */
    private static float easeOutBack(float t) {
        float overshoot = 1.70158f;
        float u = t - 1f;
        return 1f + (overshoot + 1f) * u * u * u + overshoot * u * u;
    }

    /** Same conditions as the mixin. */
    private static boolean canVoidWalk(LivingEntity living) {
        return IAbstractChangedEntity.forEitherSafe(living)
                .map(changed -> changed.getChangedEntity() instanceof LuminaraFlowerBeastEntity beast
                        && beast.isHyperAwakened()
                        && !beast.isShiftKeyDown()
                        && !beast.isFlying()
                        && !beast.isFallFlying())
                .orElse(false);
    }

    /** Cheap mode: only the top face, one scrolling texture. */
    private static void fastTop(VertexConsumer c, Matrix4f m,
                                float x0, float z0, float x1, float y, float z1, float scroll) {
        vertex(c, m, x0, y, z0, x0 + scroll, z0);
        vertex(c, m, x0, y, z1, x0 + scroll, z1);
        vertex(c, m, x1, y, z1, x1 + scroll, z1);
        vertex(c, m, x1, y, z0, x1 + scroll, z0);
    }

    private static void vertex(VertexConsumer c, Matrix4f m, float x, float y, float z, float u, float v) {
        c.vertex(m, x, y, z).color(255, 255, 255, 255)
                .uv(u, v).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    private static void box(VertexConsumer c, Matrix4f m,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        // top
        quad(c, m, x0, y1, z0,  x0, y1, z1,  x1, y1, z1,  x1, y1, z0);
        // bottom
        quad(c, m, x0, y0, z0,  x1, y0, z0,  x1, y0, z1,  x0, y0, z1);
        // north
        quad(c, m, x0, y0, z0,  x0, y1, z0,  x1, y1, z0,  x1, y0, z0);
        // south
        quad(c, m, x0, y0, z1,  x1, y0, z1,  x1, y1, z1,  x0, y1, z1);
        // west
        quad(c, m, x0, y0, z0,  x0, y0, z1,  x0, y1, z1,  x0, y1, z0);
        // east
        quad(c, m, x1, y0, z0,  x1, y1, z0,  x1, y1, z1,  x1, y0, z1);
    }

    private static void quad(VertexConsumer c, Matrix4f m,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4) {
        c.vertex(m, x1, y1, z1).endVertex();
        c.vertex(m, x2, y2, z2).endVertex();
        c.vertex(m, x3, y3, z3).endVertex();
        c.vertex(m, x4, y4, z4).endVertex();
    }
}