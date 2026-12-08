package com.sevenix.client.hud;

import com.sevenix.client.combat.CombatTracker;
import com.sevenix.client.config.ProfileManager;
import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class SevenIxHudRenderer {
    private static final int BG = 0x800C0E14;
    private static final int WHITE = 0xFFFFFFFF;

    private SevenIxHudRenderer() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        int accent = ProfileManager.getHudColor();
        float scale = ProfileManager.hudScale;

        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);

        int scaledW = (int) (sw / scale);
        int scaledH = (int) (sh / scale);

        // 1. Info & Combat Stack
        int[] infoPos = ProfileManager.getHudPos("info_stack", 8, 8);
        int y = infoPos[1];
        int ix = infoPos[0];
        if (ModuleManager.isEnabled("fps_counter")) {
            y = drawInfoLine(context, tr, "FPS: " + mc.getCurrentFps(), ix, y, accent);
        }
        if (ModuleManager.isEnabled("ping_display")) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            y = drawInfoLine(context, tr, "Ping: " + ping + "ms", ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("coordinates_hud")) {
            y = drawInfoLine(context, tr, String.format("XYZ: %d, %d, %d",
                    (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ()), ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("clock_hud")) {
            y = drawInfoLine(context, tr, "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), ix, y, 0xFFCBD5E1);
        }
        if (ModuleManager.isEnabled("memory_display")) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
            long max = rt.maxMemory() / (1024 * 1024);
            y = drawInfoLine(context, tr, String.format("RAM: %d / %d MB", used, max), ix, y, 0xFFCBD5E1);
        }
        if (ModuleManager.isEnabled("cps_counter")) {
            y = drawInfoLine(context, tr, String.format("CPS: %d | %d", CombatTracker.getLeftCps(), CombatTracker.getRightCps()), ix, y + 3, accent);
        }
        if (ModuleManager.isEnabled("hit_counter")) {
            y = drawInfoLine(context, tr, "Hits: " + CombatTracker.sessionHits, ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("combo_counter")) {
            y = drawInfoLine(context, tr, "Combo: " + CombatTracker.combo, ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("reach_display") && CombatTracker.lastReach > 0) {
            y = drawInfoLine(context, tr, String.format("Reach: %.2f b", CombatTracker.lastReach), ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("kill_counter")) {
            y = drawInfoLine(context, tr, "Kills: " + CombatTracker.sessionKills, ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("totem_pop_counter")) {
            y = drawInfoLine(context, tr, "Totem Pops: " + CombatTracker.totemPops, ix, y, WHITE);
        }
        if (ModuleManager.isEnabled("combat_timer") && CombatTracker.getCombatSecondsRemaining() > 0) {
            drawInfoLine(context, tr, "Combat: " + CombatTracker.getCombatSecondsRemaining() + "s", ix, y, 0xFFEF4444);
        }

        // 2. Direction Compass
        if (ModuleManager.isEnabled("direction_hud")) {
            int[] cp = ProfileManager.getHudPos("compass", scaledW / 2 - 14, 6);
            String dir = getCompassDirection(mc.player.getYaw());
            int w = tr.getWidth(dir) + 12;
            if (ProfileManager.hudBackground) {
                context.fill(cp[0], cp[1], cp[0] + w, cp[1] + 14, BG);
            }
            context.drawCenteredTextWithShadow(tr, dir, cp[0] + w / 2, cp[1] + 3, accent);
        }

        // 3. Keystrokes
        if (ModuleManager.isEnabled("keystrokes_hud")) {
            int[] kp = ProfileManager.getHudPos("keystrokes", scaledW - 74, 8);
            renderKeystrokes(context, tr, mc, kp[0], kp[1], accent);
        }

        // 4. Minimap / Entity Radar
        if (ModuleManager.isEnabled("minimap")) {
            int[] mp = ProfileManager.getHudPos("minimap", scaledW - 74, 92);
            renderMinimap(context, mc, mp[0], mp[1], accent);
        }

        // 5. Target HUD
        if (ModuleManager.isEnabled("target_hud") && CombatTracker.currentTarget != null) {
            int[] tp = ProfileManager.getHudPos("target_hud", scaledW / 2 + 20, scaledH / 2 + 20);
            renderTargetHud(context, tr, tp[0], tp[1], accent);
        }

        // 6. Movement & Speed
        int[] movPos = ProfileManager.getHudPos("movement_hud", 8, scaledH - 34);
        int my = movPos[1];
        if (ModuleManager.isEnabled("speed_display")) {
            double dx = mc.player.getX() - mc.player.lastX;
            double dz = mc.player.getZ() - mc.player.lastZ;
            double bps = Math.hypot(dx, dz) * 20.0;
            my = drawInfoLine(context, tr, String.format("Speed: %.2f m/s", bps), movPos[0], my, WHITE);
        }
        if (ModuleManager.isEnabled("sprint_indicator")) {
            String s = ModuleManager.sprintToggled ? "[Sprint: Toggled]" : "[Sprint: Vanilla]";
            if (ModuleManager.isEnabled("toggle_sneak") && ModuleManager.sneakToggled) s += " [Sneak]";
            drawInfoLine(context, tr, s, movPos[0], my, accent);
        }

        // 7. Armor & Totems
        int[] armPos = ProfileManager.getHudPos("armor_hud", scaledW / 2 + 98, scaledH - 22);
        if (ModuleManager.isEnabled("armor_hud")) {
            renderArmorHud(context, tr, mc, armPos[0], armPos[1]);
        }
        if (ModuleManager.isEnabled("totem_counter")) {
            int totems = countItem(mc.player, Items.TOTEM_OF_UNDYING);
            drawInfoLine(context, tr, "Totems: " + totems, armPos[0], armPos[1] - 14, 0xFFFACC15);
        }

        // Potion Effects
        if (ModuleManager.isEnabled("potion_effects_hud")) {
            int py = scaledH / 2 - 20;
            for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                String txt = eff.getEffectType().value().getName().getString() + " (" + (eff.getDuration() / 20) + "s)";
                drawInfoLine(context, tr, txt, 8, py, 0xFFE2E8F0);
                py += 13;
            }
        }

        context.getMatrices().popMatrix();
    }

    private static int drawInfoLine(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        int w = tr.getWidth(text) + 8;
        if (ProfileManager.hudBackground) {
            ctx.fill(x, y, x + w, y + 11, BG);
        }
        ctx.drawText(tr, text, x + 4, y + 2, color, true);
        return y + 12;
    }

    private static void renderKeystrokes(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int x, int y, int accent) {
        int s = 20, g = 2;
        drawKey(ctx, tr, "W", x + s + g, y, s, s, mc.options.forwardKey.isPressed(), accent);
        drawKey(ctx, tr, "A", x, y + s + g, s, s, mc.options.leftKey.isPressed(), accent);
        drawKey(ctx, tr, "S", x + s + g, y + s + g, s, s, mc.options.backKey.isPressed(), accent);
        drawKey(ctx, tr, "D", x + (s + g) * 2, y + s + g, s, s, mc.options.rightKey.isPressed(), accent);
        int fw = s * 3 + g * 2;
        int mw = (fw - g) / 2;
        int my = y + (s + g) * 2;
        drawKey(ctx, tr, "LMB", x, my, mw, 15, mc.options.attackKey.isPressed(), accent);
        drawKey(ctx, tr, "RMB", x + mw + g, my, mw, 15, mc.options.useKey.isPressed(), accent);
        drawKey(ctx, tr, "SPACE", x, my + 17, fw, 12, mc.options.jumpKey.isPressed(), accent);
    }

    private static void drawKey(DrawContext ctx, TextRenderer tr, String label, int x, int y, int w, int h, boolean pressed, int accent) {
        if (pressed) {
            ctx.fill(x, y, x + w, y + h, (accent & 0x00FFFFFF) | 0xB0000000);
        } else if (ProfileManager.hudBackground) {
            ctx.fill(x, y, x + w, y + h, BG);
        }
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 7) / 2, WHITE, true);
    }

    private static void renderMinimap(DrawContext ctx, MinecraftClient mc, int x, int y, int accent) {
        int size = 64;
        if (ProfileManager.hudBackground) {
            ctx.fill(x, y, x + size, y + size, BG);
        }
        ctx.fill(x, y, x + size, y + 1, accent);
        ctx.fill(x, y + size - 1, x + size, y + size, accent);
        int cx = x + size / 2;
        int cy = y + size / 2;
        ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, WHITE);
        if (ModuleManager.isEnabled("entity_radar") && mc.world != null && mc.player != null) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                int dx = (int) ((p.getX() - mc.player.getX()) * 0.6);
                int dz = (int) ((p.getZ() - mc.player.getZ()) * 0.6);
                if (Math.abs(dx) < size / 2 - 3 && Math.abs(dz) < size / 2 - 3) {
                    int color = ProfileManager.FRIENDS.contains(p.getName().getString()) ? 0xFF22C55E : 0xFFEF4444;
                    ctx.fill(cx + dx - 1, cy + dz - 1, cx + dx + 2, cy + dz + 2, color);
                }
            }
        }
    }

    private static void renderTargetHud(DrawContext ctx, TextRenderer tr, int x, int y, int accent) {
        var target = CombatTracker.currentTarget;
        int w = 135, h = 38;
        if (ProfileManager.hudBackground) {
            ctx.fill(x, y, x + w, y + h, BG);
        }
        ctx.fill(x, y, x + w, y + 2, accent);
        ctx.drawText(tr, target.getName().getString(), x + 6, y + 6, WHITE, true);
        float hp = target.getHealth();
        float max = Math.max(1f, target.getMaxHealth());
        int barW = (int) ((w - 12) * Math.min(1f, hp / max));
        ctx.fill(x + 6, y + 18, x + w - 6, y + 24, 0x80333333);
        ctx.fill(x + 6, y + 18, x + 6 + barW, y + 24, accent);
        ctx.drawText(tr, String.format("HP: %.1f / %.1f", hp, max), x + 6, y + 27, 0xFFCBD5E1, true);
    }

    private static void renderArmorHud(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int x, int y) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int ox = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x + ox, y - 4);
                if (stack.isDamageable()) {
                    int rem = stack.getMaxDamage() - stack.getDamage();
                    ctx.drawText(tr, String.valueOf(rem), x + ox, y + 12, WHITE, true);
                }
                ox += 22;
            }
        }
    }

    private static int countItem(PlayerEntity player, net.minecraft.item.Item item) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (s.isOf(item)) count += s.getCount();
        }
        return count;
    }

    private static String getCompassDirection(float yaw) {
        float norm = ((yaw % 360f) + 360f) % 360f;
        String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        return dirs[Math.round(norm / 45f) % 8];
    }
}
