
package com.fallon.dlc.gui;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiManager {

    private static KeyBinding openGuiKey;

    private ClickGuiManager() {
    }

    public static void init() {

        openGuiKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.fallondlc.open_gui",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        "category.fallondlc"
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                MinecraftClient.getInstance().setScreen(
                        new ClickGuiScreen()
                );
            }
        });
    }
}
