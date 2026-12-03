package com.fallon.dlc.module;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.util.InputUtil;

import java.util.HashSet;
import java.util.Set;

public final class ModuleKeybindHandler {

    private static final Set<Integer> PRESSED_KEYS = new HashSet<>();

    private ModuleKeybindHandler() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) {
                return;
            }

            Set<Integer> currentKeys = new HashSet<>();

            for (Module module : ModuleRegistry.MANAGER.getModules()) {
                int key = module.getKeybind();

                if (key == -1) {
                    continue;
                }

                boolean pressed = InputUtil.isKeyPressed(
                        client.getWindow().getHandle(),
                        key
                );

                if (pressed) {
                    currentKeys.add(key);

                    if (!PRESSED_KEYS.contains(key)) {
                        module.toggle();
                    }
                }
            }

            PRESSED_KEYS.clear();
            PRESSED_KEYS.addAll(currentKeys);
        });
    }
}
