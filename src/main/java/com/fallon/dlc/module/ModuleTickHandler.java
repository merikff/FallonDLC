package com.fallon.dlc.module;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ModuleTickHandler {

    private ModuleTickHandler() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModuleRegistry.MANAGER.onTick();
        });
    }
}
