package com.sevenix.client.combat;

import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CombatTracker {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();

    public static int sessionHits = 0;
    public static int combo = 0;
    public static int sessionKills = 0;
    public static int totemPops = 0;
    public static double lastReach = 0.0;
    public static float lastDamageDealt = 0f;
    public static long lastCombatTimeMs = 0L;
    public static LivingEntity currentTarget = null;
    public static float lastTargetHealth = 0f;

    private CombatTracker() {}

    public static synchronized void recordLeftClick() {
        LEFT_CLICKS.addLast(System.currentTimeMillis());
    }

    public static synchronized void recordRightClick() {
        RIGHT_CLICKS.addLast(System.currentTimeMillis());
    }

    public static synchronized int getLeftCps() {
        prune(LEFT_CLICKS);
        return LEFT_CLICKS.size();
    }

    public static synchronized int getRightCps() {
        prune(RIGHT_CLICKS);
        return RIGHT_CLICKS.size();
    }

    private static void prune(Deque<Long> q) {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!q.isEmpty() && q.peekFirst() < cutoff) q.removeFirst();
    }

    public static void onPlayerAttack(LivingEntity target, double reach, boolean critical) {
        sessionHits++;
        combo++;
        lastReach = reach;
        lastCombatTimeMs = System.currentTimeMillis();
        if (currentTarget != target) {
            currentTarget = target;
            lastTargetHealth = target.getHealth();
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (ModuleManager.isEnabled("hit_sound_customizer") && mc.player != null) {
            mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, critical ? 1.5f : 1.1f);
        }
    }

    public static void onPlayerDamaged() {
        combo = 0;
        lastCombatTimeMs = System.currentTimeMillis();
    }

    public static void onTotemPop() {
        totemPops++;
    }

    public static void tick(MinecraftClient client) {
        if (currentTarget != null) {
            if (!currentTarget.isAlive()) {
                sessionKills++;
                currentTarget = null;
            } else {
                float hp = currentTarget.getHealth();
                if (hp < lastTargetHealth) {
                    lastDamageDealt = lastTargetHealth - hp;
                }
                lastTargetHealth = hp;
                if (System.currentTimeMillis() - lastCombatTimeMs > 8000L) {
                    currentTarget = null;
                }
            }
        }
    }

    public static int getCombatSecondsRemaining() {
        long elapsed = System.currentTimeMillis() - lastCombatTimeMs;
        if (lastCombatTimeMs == 0L || elapsed > 15000L) return 0;
        return (int) Math.ceil((15000L - elapsed) / 1000.0);
    }
}
