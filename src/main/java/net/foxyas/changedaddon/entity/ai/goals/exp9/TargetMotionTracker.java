package net.foxyas.changedaddon.entity.ai.goals.exp9;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Estimates a target's velocity from its REAL position history.
 * Players move client-side, so the server's getDeltaMovement() is not reliable for them.
 * Call {@link #sample} once per tick while the goal runs.
 */
public class TargetMotionTracker {

    private static final int HISTORY_SIZE = 8;
    /** Below this speed (blocks/tick) the target counts as standing still. */
    private static final double MIN_SPEED = 0.03D;

    private final Deque<Vec3> history = new ArrayDeque<>();
    private LivingEntity owner;

    public void reset() {
        history.clear();
        owner = null;
    }

    public void sample(LivingEntity entity) {
        if (entity != owner) {
            history.clear();
            owner = entity;
        }
        history.addLast(entity.position());
        while (history.size() > HISTORY_SIZE) history.removeFirst();
    }

    /** Horizontal velocity in blocks/tick. */
    public Vec3 velocity() {
        if (history.size() < 4) return Vec3.ZERO;
        Vec3 delta = history.getLast().subtract(history.getFirst()).scale(1.0D / (history.size() - 1));
        return new Vec3(delta.x, 0, delta.z);
    }

    /** Horizontal offset the target will have travelled after {@code ticksAhead}, scaled by {@code factor}, capped at {@code maxLead}. */
    public Vec3 lead(double ticksAhead, double factor, double maxLead) {
        Vec3 v = velocity();
        if (v.length() < MIN_SPEED) return Vec3.ZERO;
        Vec3 lead = v.scale(ticksAhead * factor);
        double len = lead.length();
        return len > maxLead ? lead.scale(maxLead / len) : lead;
    }
}