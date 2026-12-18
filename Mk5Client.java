package com.mk5;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Mk5Client implements ClientModInitializer {
    public static final String MOD_ID = "mk5";

    // FPS & Performance
    public static boolean disableParticles = false;
    public static boolean entityCulling = true;
    public static boolean hideFire = false;
    public static boolean fastLeaves = true;

    // HUD
    public static boolean showWatermark = true;
    public static boolean showFps = true;
    public static boolean showPing = true;
    public static boolean showCoords = true;
    public static boolean keystrokes = true;
    public static boolean cpsCounter = true;

    // PVP (Visual / HUD only)
    public static boolean comboCounter = true;
    public static boolean armorHud = true;
    public static boolean totemCounter = true;
    public static boolean swingEffects = true;

    // PLAYERS (Visual display toggles)
    public static boolean playerEsp = false;
    public static boolean nameTags = true;
    public static boolean healthBars = true;
    public static boolean tracers = false;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mk5.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mk5"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new Mk5ClickGuiScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null) return;

        int y = 6;
        if (showWatermark || showFps) {
            String line = (showWatermark ? "§d§lMK5 §7| " : "") + (showFps ? "§fFPS: §a" + client.getCurrentFps() : "");
            context.fill(6, y, 132, y + 15, 0x99121218);
            context.drawTextWithShadow(client.textRenderer, line, 10, y + 4, 0xFFFFFF);
            y += 18;
        }

        if (showCoords) {
            String xyz = String.format("§7XYZ: §f%.0f, %.0f, %.0f", client.player.getX(), client.player.getY(), client.player.getZ());
            context.fill(6, y, 155, y + 14, 0x80121218);
            context.drawTextWithShadow(client.textRenderer, xyz, 10, y + 3, 0xFFFFFF);
        }
    }
}
