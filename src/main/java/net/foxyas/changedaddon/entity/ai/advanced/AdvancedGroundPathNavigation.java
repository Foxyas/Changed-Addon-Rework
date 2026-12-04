package net.foxyas.changedaddon.entity.ai.advanced;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class AdvancedGroundPathNavigation extends GroundPathNavigation {

    public AdvancedGroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected @NotNull PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new AdvancedNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override
    public void tick() {
        if (this.isDone() || path == null) {
            if (mob instanceof ChangedEntity changedEntity) {
                maintainSafePose(changedEntity);
            }
            super.tick();
            return;
        }

        Vec3 currentPos = this.mob.position();
        Vec3 nextNodePos = this.path.getNextEntityPos(this.mob);

        // Interpolate a point ahead (lookahead) for smoother pose transitions
        Vec3 lookAhead = currentPos.lerp(nextNodePos, 1);

        if (mob instanceof ChangedEntity changedEntity) {

            // --- JUMP SPRINT / GAP DETECTION ---
            double distance = currentPos.distanceTo(nextNodePos);

            // If the next node is more than 1.2 blocks away horizontally, it's likely a Gap Node
            Node nextNode = path.getNextNode();

            //nextNode = path.getNode(Mth.clamp(path.getNextNodeIndex() + 1, 0, path.getNodeCount() - 1));

            boolean isJumpNode = nextNode instanceof IAdvancedNode advancedNode && advancedNode.isJumpNode();

            if (isJumpNode && distance <= 2 && !this.mob.onGround()) {
                this.mob.setSprinting(false);
                this.mob.setDeltaMovement(this.mob.getDeltaMovement().scale(0.85));
            }

            if (isJumpNode && distance >= 2 && this.mob.onGround() && !this.mob.horizontalCollision) {
                Vec3 velocity = this.mob.getDeltaMovement();
                Vec3 lookAngle = this.mob.getLookAngle();
                Vec3 directionToNode = nextNodePos.subtract(currentPos).normalize();

                // Verifica o alinhamento entre o olhar da mob e o destino
                double dot = lookAngle.dot(directionToNode);

                this.mob.setSprinting(true);
                this.mob.getJumpControl().jump();
                if (dot >= 0.5f) {
                    // Apply a small velocity boost to ensure the entity crosses the gap
                    this.mob.setDeltaMovement(velocity.add(lookAngle.scale(0.15D)));
                    //advancedNode.setJumpNode(false);
                } else {

                    // Apply a small velocity boost to ensure the entity crosses the gap
                    this.mob.setDeltaMovement(velocity.add(directionToNode.scale(0.15D)));
                    //advancedNode.setJumpNode(false);
                }

            } else {
                this.mob.setSprinting(false);
            }

            // --- POSE MANAGEMENT ---
            Pose bestPose = getBestPoseForLocation(changedEntity, lookAhead);

            // If the target pose is "taller" (less restrictive), check if we can stand up safely
            if (isLowerPose(changedEntity.getPose(), bestPose)) {
                if (canEntityEnterPose(changedEntity, bestPose)) {
                    changedEntity.setPose(bestPose);
                }
            } else {
                // If the target pose is "shorter" (more restrictive), force it immediately to avoid collision
                changedEntity.setPose(bestPose);
            }
        }

        super.tick();
    }

    /**
     * Resets the entity to a safer (taller) pose when it stops moving or finishes path.
     */
    private void maintainSafePose(ChangedEntity entity) {
        if (entity.getPose() != Pose.STANDING) {
            if (canEntityEnterPose(entity, Pose.STANDING)) {
                entity.setPose(Pose.STANDING);
            } else if (entity.getPose() == Pose.SWIMMING && canEntityEnterPose(entity, Pose.CROUCHING)) {
                entity.setPose(Pose.CROUCHING);
            }
        }
    }

    /**
     * Finds the most efficient pose (from Standing to Swimming) for a specific target point.
     */
    private Pose getBestPoseForLocation(ChangedEntity entity, Vec3 target) {
        if (canEntityEnterPoseIn(entity, Pose.STANDING, target)) return Pose.STANDING;
        if (canEntityEnterPoseIn(entity, Pose.CROUCHING, target)) return Pose.CROUCHING;
        return Pose.SWIMMING; // Smallest possible pose (Crawl)
    }

    /**
     * Helper to compare pose heights.
     */
    private boolean isLowerPose(Pose current, Pose target) {
        // Minecraft order: SWIMMING (0.6) < CROUCHING (1.5) < STANDING (1.8)
        return getPosePriority(target) > getPosePriority(current);
    }

    private int getPosePriority(Pose pose) {
        if (pose == Pose.SWIMMING) return 1;
        if (pose == Pose.CROUCHING) return 2;
        return 3; // STANDING
    }

    public static boolean canEntityEnterPose(ChangedEntity entity, Pose pose) {
        var overridePose = entity.getPoseExtension() != null ? entity.getPoseExtension().getUnderlyingPose() : null;
        return (overridePose == null || overridePose == pose) && entity.level.noCollision(entity, entity.getBoundingBoxForPose(pose).deflate(1.0E-7D));
    }

    /**
     * Checks if the entity's hitbox for a specific pose would collide at a target position.
     */
    public static boolean canEntityEnterPoseIn(ChangedEntity entity, Pose pose, Vec3 targetPosition) {
        AABB boxAtTarget = entity.getBoundingBoxForPose(pose).move(targetPosition.subtract(entity.position()));
        AABB checkAt = boxAtTarget.deflate(1.0E-7D);
        var overridePose = entity.getPoseExtension() != null ? entity.getPoseExtension().getUnderlyingPose() : null;

        return (overridePose == null || overridePose == pose) &&
                entity.level.noCollision(entity, checkAt);
    }
}