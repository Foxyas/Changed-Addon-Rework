package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.foxyas.changedaddon.entity.api.IScalableLightingBolt;
import net.foxyas.changedaddon.entity.bosses.Experiment009BossEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Small helpers shared by the Experiment 009 thunder attacks. */
public final class ThunderAttackUtil {

    private ThunderAttackUtil() {
    }

    /** A bolt that only looks and sounds like lightning: no damage, no fire, and no redirect to lightning rods. */
    public static void spawnVisualBolt(ServerLevel level, Vec3 pos, float scale) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(pos);
        bolt.setVisualOnly(true);
        if (bolt instanceof IScalableLightingBolt scalable) {
            scalable.setScale(scale);
        }
        level.addFreshEntity(bolt);
    }

    public static DamageSource damageSource(Mob holder, ServerLevel level) {
        if (holder instanceof Experiment009BossEntity boss) {
            return boss.getThunderDmg();
        }
        return level.damageSources().lightningBolt();
    }

    /** Horizontal push away from {@code center}, synced to the player's client. */
    public static void push(LivingEntity entity, Vec3 center, double strength, double up) {
        Vec3 dir = new Vec3(entity.getX() - center.x, 0, entity.getZ() - center.z);
        dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
        entity.push(dir.x * strength, up, dir.z * strength);
        entity.hasImpulse = true;
        if (entity instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer.getId(), serverPlayer.getDeltaMovement()));
        }
    }

    /**
     * Finds the floor under (x, z), searching from {@code refY + 2} (so small steps up are allowed) down about 8 blocks.
     * Returns NaN when the spot is blocked (a wall at step height) or there is no floor (a pit).
     */
    public static double findFloorY(ServerLevel level, double x, double refY, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Math.floor(x), Math.floor(refY) + 2, Math.floor(z));
        for (int i = 0; i < 10; i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty()) {
                if (i == 0) return Double.NaN; // solid at step height: a wall
                return pos.getY() + state.getCollisionShape(level, pos).max(Direction.Axis.Y);
            }
            pos.move(0, -1, 0);
        }
        return Double.NaN;
    }
}