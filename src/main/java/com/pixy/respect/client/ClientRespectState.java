package com.pixy.respect.client;

import com.pixy.respect.RespectPose;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Client-side mirror of the server state, with a blend weight (0..1) per player for smooth transitions. */
public final class ClientRespectState {
    private static final float STEP_IN = 1f / 10f;  // 0.5 s fade in
    private static final float STEP_OUT = 1f / 5f;  // 0.25 s fade out

    /** Set by the renderer mixin right before the model is posed. */
    public static float renderTickDelta = 0f;

    private static final class Entry {
        RespectPose pose = RespectPose.NONE;   // pose currently being drawn
        RespectPose target = RespectPose.NONE; // pose the server wants
        float weight, prev;
    }

    private static final Map<UUID, Entry> ENTRIES = new HashMap<>();

    private ClientRespectState() {}

    public static void receive(UUID id, RespectPose target) {
        Entry e = ENTRIES.get(id);
        if (e == null) {
            if (target == RespectPose.NONE) return;
            e = new Entry();
            ENTRIES.put(id, e);
        }
        e.target = target;
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static void tick() {
        Iterator<Entry> it = ENTRIES.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            e.prev = e.weight;
            if (e.target != e.pose) {
                e.weight -= STEP_OUT;               // fade the old pose out first
                if (e.weight <= 0f) {
                    e.weight = 0f;
                    e.pose = e.target;
                }
            } else if (e.pose != RespectPose.NONE) {
                e.weight = Math.min(1f, e.weight + STEP_IN);
            }
            if (e.pose == RespectPose.NONE && e.target == RespectPose.NONE && e.weight == 0f) {
                it.remove();
            }
        }
    }

    public static RespectPose poseOf(UUID id) {
        Entry e = ENTRIES.get(id);
        return e == null ? RespectPose.NONE : e.pose;
    }

    /** Eased, frame-interpolated blend weight. */
    public static float weightOf(UUID id, float tickDelta) {
        Entry e = ENTRIES.get(id);
        if (e == null) return 0f;
        float t = e.prev + (e.weight - e.prev) * tickDelta;
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    /** Poses are only drawn for a normally standing/walking player (not swimming, sleeping, sneaking, riding...). */
    public static boolean canAnimate(PlayerEntity p) {
        return p.getPose() == EntityPose.STANDING && !p.hasVehicle();
    }
}
