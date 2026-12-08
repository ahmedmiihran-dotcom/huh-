package com.sevenix.client;

import com.sevenix.client.combat.CombatTracker;
import com.sevenix.client.config.ProfileManager;
import com.sevenix.client.gui.ClickGuiScreen;
import com.sevenix.client.gui.WorldMapScreen;
import com.sevenix.client.hud.SevenIxHudRenderer;
import com.sevenix.client.module.ModuleManager;
import com.sevenix.client.util.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SevenIxClient implements ClientModInitializer {
    public static final String MOD_ID = "sevenix";
    public static final String CLIENT_NAME = "7ix Client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final KeyBinding.Category SEVENIX_CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    public static KeyBinding clickGuiKey;
    public static KeyBinding toggleSprintKey;
    public static KeyBinding toggleSneakKey;
    public static KeyBinding zoomKey;
    public static KeyBinding freelookKey;
    public static KeyBinding worldMapKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ProfileManager.loadProfile("default");
        WaypointManager.load();

        clickGuiKey = registerKey("key.sevenix.clickgui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        toggleSprintKey = registerKey("key.sevenix.toggle_sprint", GLFW.GLFW_KEY_I);
        toggleSneakKey = registerKey("key.sevenix.toggle_sneak", GLFW.GLFW_KEY_K);
        zoomKey = registerKey("key.sevenix.zoom", GLFW.GLFW_KEY_C);
        freelookKey = registerKey("key.sevenix.freelook", GLFW.GLFW_KEY_V);
        worldMapKey = registerKey("key.sevenix.world_map", GLFW.GLFW_KEY_M);

        HudElementRegistry.addLast(
                Identifier.of(MOD_ID, "hud"),
                SevenIxHudRenderer::render
        );

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && entity instanceof LivingEntity target) {
                double reach = player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
                CombatTracker.onPlayerAttack(target, reach, player.fallDistance > 0.0f && !player.isOnGround());
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen(client.currentScreen));
            }
            while (worldMapKey.wasPressed()) {
                client.setScreen(new WorldMapScreen(client.currentScreen));
            }
            ModuleManager.tickAll(client);
            CombatTracker.tick(client);
        });

        LOGGER.info("7ix Client 1.21.11 initialized with {} modules.", ModuleManager.getAll().size());
    }

    private static KeyBinding registerKey(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                SEVENIX_CATEGORY
        ));
    }
}
