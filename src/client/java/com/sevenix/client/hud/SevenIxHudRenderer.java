package com.sevenix.client.hud;

import com.sevenix.client.combat.CombatTracker;
import com.sevenix.client.config.ProfileManager;
import com.sevenix.client.module.ModuleManager;
import com.sevenix.client.module.SevenIxModule;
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

    private SevenIxHudRenderer() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        // Each module renders independently with its own scale, color, and background toggle
        int[] infoPos = ProfileManager.getHudPos("info_stack", 8, 8);
        int y = infoPos[1];
        int ix = infoPos[0];

        y = renderSingleLineMod(context, tr, "fps_counter", "FPS: " + mc.getCurrentFps(), ix, y);
        if (ModuleManager.isEnabled("ping_display")) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            y = renderSingleLineMod(context, tr, "ping_display", "Ping: " + ping + "ms", ix, y);
        }
        y = renderSingleLineMod(context, tr, "coordinates_hud", String.format("XYZ: %d, %d, %d",
                (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ()), ix, y);
        y = renderSingleLineMod(context, tr, "clock_hud",
                "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), ix, y);
        if (ModuleManager.isEnabled("memory_display")) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
            long max = rt.maxMemory() / (1024 * 1024);
            y = renderSingleLineMod(context, tr, "memory_display", String.format("RAM: %d / %d MB", used, max), ix, y);
        }

        y = renderSingleLineMod(context, tr, "cps_counter",
                String.format("CPS: %d | %d", CombatTracker.getLeftCps(), CombatTracker.getRightCps()), ix, y + 3);
        y = renderSingleLineMod(context, tr, "hit_counter", "Hits: " + CombatTracker.sessionHits, ix, y);
        y = renderSingleLineMod(context, tr, "combo_counter", "Combo: " + CombatTracker.combo, ix, y);
        if (CombatTracker.lastReach > 0) {
            y = renderSingleLineMod(context, tr, "reach_display", String.format("Reach: %.2f b", CombatTracker.lastReach), ix, y);
        }
        y = renderSingleLineMod(context, tr, "kill_counter", "Kills: " + CombatTracker.sessionKills, ix, y);
        y = renderSingleLineMod(context, tr, "totem_pop_counter", "Totem Pops: " + CombatTracker.totemPops, ix, y);
        if (CombatTracker.getCombatSecondsRemaining() > 0) {
            renderSingleLineMod(context, tr, "combat_timer", "Combat: " + CombatTracker.getCombatSecondsRemaining() + "s", ix, y);
        }

        // Direction Compass (independent scale/color/bg)
        SevenIxModule compassMod = ModuleManager.get("direction_hud");
        if (compassMod != null && compassMod.isEnabled()) {
            int[] cp = ProfileManager.getHudPos("compass", sw / 2 - 14, 6);
            float sc = compassMod.getScale();
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(cp[0], cp[1]);
            context.getMatrices().scale(sc, sc);
            String dir = getCompassDirection(mc.player.getYaw());
            int w = tr.getWidth(dir) + 12;
            if (compassMod.isShowBackground()) context.fill(0, 0, w, 14, BG);
            context.drawCenteredTextWithShadow(tr, dir, w / 2, 3, compassMod.getColorInt());
            context.getMatrices().popMatrix();
        }

        // Keystrokes (independent scale/color/bg)
        SevenIxModule keyMod = ModuleManager.get("keystrokes_hud");
        if (keyMod != null && keyMod.isEnabled()) {
            int[] kp = ProfileManager.getHudPos("keystrokes", sw - 74, 8);
            float sc = keyMod.getScale();
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(kp[0], kp[1]);
            context.getMatrices().scale(sc, sc);
            renderKeystrokes(context, tr, mc, 0, 0, keyMod.getColorInt(), keyMod.isShowBackground());
            context.getMatrices().popMatrix();
        }

        // Minimap (independent scale/color/bg)
        SevenIxModule mapMod = ModuleManager.get("minimap");
        if (mapMod != null && mapMod.isEnabled()) {
            int[] mp = ProfileManager.getHudPos("minimap", sw - 74, 92);
            float sc = mapMod.getScale();
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(mp[0], mp[1]);
            context.getMatrices().scale(sc, sc);
            renderMinimap(context, mc, 0, 0, mapMod.getColorInt(), mapMod.isShowBackground());
            context.getMatrices().popMatrix();
        }

        // Target HUD (independent scale/color/bg)
        SevenIxModule targetMod = ModuleManager.get("target_hud");
        if (targetMod != null && targetMod.isEnabled() && CombatTracker.currentTarget != null) {
            int[] tp = ProfileManager.getHudPos("target_hud", sw / 2 + 20, sh / 2 + 20);
            float sc = targetMod.getScale();
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(tp[0], tp[1]);
            context.getMatrices().scale(sc, sc);
            renderTargetHud(context, tr, 0, 0, targetMod.getColorInt(), targetMod.isShowBackground());
            context.getMatrices().popMatrix();
        }

        // Speed & Sprint Indicator
        int[] movPos = ProfileManager.getHudPos("movement_hud", 8, sh - 34);
        int my = movPos[1];
        if (ModuleManager.isEnabled("speed_display")) {
            double dx = mc.player.getX() - mc.player.lastX;
            double dz = mc.player.getZ() - mc.player.lastZ;
            double bps = Math.hypot(dx, dz) * 20.0;
            my = renderSingleLineMod(context, tr, "speed_display", String.format("Speed: %.2f m/s", bps), movPos[0], my);
        }
        String sprintText = ModuleManager.sprintToggled ? "[Sprint: Toggled]" : "[Sprint: Vanilla]";
        if (ModuleManager.isEnabled("toggle_sneak") && ModuleManager.sneakToggled) sprintText += " [Sneak]";
        renderSingleLineMod(context, tr, "sprint_indicator", sprintText, movPos[0], my);

        // Armor & Totems
        int[] armPos = ProfileManager.getHudPos("armor_hud", sw / 2 + 98, sh - 22);
        SevenIxModule armorMod = ModuleManager.get("armor_hud");
        if (armorMod != null && armorMod.isEnabled()) {
            float sc = armorMod.getScale();
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(armPos[0], armPos[1]);
            context.getMatrices().scale(sc, sc);
            renderArmorHud(context, tr, mc, 0, 0, armorMod.getColorInt());
            context.getMatrices().popMatrix();
        }
        renderSingleLineMod(context, tr, "totem_counter",
                "Totems: " + countItem(mc.player, Items.TOTEM_OF_UNDYING), armPos[0], armPos[1] - 14);

        // Potion Effects
        SevenIxModule potMod = ModuleManager.get("potion_effects_hud");
        if (potMod != null && potMod.isEnabled()) {
            float sc = potMod.getScale();
            int py = sh / 2 - 20;
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(8, py);
            context.getMatrices().scale(sc, sc);
            int ly = 0;
            for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                String txt = eff.getEffectType().value().getName().getString() + " (" + (eff.getDuration() / 20) + "s)";
                int w = tr.getWidth(txt) + 8;
                if (potMod.isShowBackground()) context.fill(0, ly, w, ly + 11, BG);
                context.drawText(tr, txt, 4, ly + 2, potMod.getColorInt(), true);
                ly += 13;
            }
            context.getMatrices().popMatrix();
        }
    }

    private static int renderSingleLineMod(DrawContext ctx, TextRenderer tr, String modId, String text, int x, int y) {
        SevenIxModule mod = ModuleManager.get(modId);
        if (mod == null || !mod.isEnabled()) return y;
        float sc = mod.getScale();
        int w = tr.getWidth(text) + 8;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(sc, sc);
        if (mod.isShowBackground()) {
            ctx.fill(0, 0, w, 11, BG);
        }
        ctx.drawText(tr, text, 4, 2, mod.getColorInt(), true);
        ctx.getMatrices().popMatrix();
        return y + Math.max(10, Math.round(12 * sc));
    }

    private static void renderKeystrokes(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int x, int y, int accent, boolean showBg) {
        int s = 20, g = 2;
        drawKey(ctx, tr, "W", x + s + g, y, s, s, mc.options.forwardKey.isPressed(), accent, showBg);
        drawKey(ctx, tr, "A", x, y + s + g, s, s, mc.options.leftKey.isPressed(), accent, showBg);
        drawKey(ctx, tr, "S", x + s + g, y + s + g, s, s, mc.options.backKey.isPressed(), accent, showBg);
        drawKey(ctx, tr, "D", x + (s + g) * 2, y + s + g, s, s, mc.options.rightKey.isPressed(), accent, showBg);
        int fw = s * 3 + g * 2;
        int mw = (fw - g) / 2;
        int my = y + (s + g) * 2;
        drawKey(ctx, tr, "LMB", x, my, mw, 15, mc.options.attackKey.isPressed(), accent, showBg);
        drawKey(ctx, tr, "RMB", x + mw + g, my, mw, 15, mc.options.useKey.isPressed(), accent, showBg);
        drawKey(ctx, tr, "SPACE", x, my + 17, fw, 12, mc.options.jumpKey.isPressed(), accent, showBg);
    }

    private static void drawKey(DrawContext ctx, TextRenderer tr, String label, int x, int y, int w, int h, boolean pressed, int accent, boolean showBg) {
        if (pressed) {
            ctx.fill(x, y, x + w, y + h, (accent & 0x00FFFFFF) | 0xB0000000);
        } else if (showBg) {
            ctx.fill(x, y, x + w, y + h, BG);
        }
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 7) / 2, 0xFFFFFFFF, true);
    }

    private static void renderMinimap(DrawContext ctx, MinecraftClient mc, int x, int y, int accent, boolean showBg) {
        int size = 64;
        if (showBg) ctx.fill(x, y, x + size, y + size, BG);
        ctx.fill(x, y, x + size, y + 1, accent);
        ctx.fill(x, y + size - 1, x + size, y + size, accent);
        int cx = x + size / 2;
        int cy = y + size / 2;
        ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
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

    private static void renderTargetHud(DrawContext ctx, TextRenderer tr, int x, int y, int accent, boolean showBg) {
        var target = CombatTracker.currentTarget;
        int w = 135, h = 38;
        if (showBg) ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + w, y + 2, accent);
        ctx.drawText(tr, target.getName().getString(), x + 6, y + 6, 0xFFFFFFFF, true);
        float hp = target.getHealth();
        float max = Math.max(1f, target.getMaxHealth());
        int barW = (int) ((w - 12) * Math.min(1f, hp / max));
        ctx.fill(x + 6, y + 18, x + w - 6, y + 24, 0x80333333);
        ctx.fill(x + 6, y + 18, x + 6 + barW, y + 24, accent);
        ctx.drawText(tr, String.format("HP: %.1f / %.1f", hp, max), x + 6, y + 27, 0xFFCBD5E1, true);
    }

    private static void renderArmorHud(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int x, int y, int textColor) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int ox = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x + ox, y - 4);
                if (stack.isDamageable()) {
                    int rem = stack.getMaxDamage() - stack.getDamage();
                    ctx.drawText(tr, String.valueOf(rem), x + ox, y + 12, textColor, true);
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
