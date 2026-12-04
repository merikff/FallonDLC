
package com.fallon.dlc.module.impl.movement;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;

import net.minecraft.client.MinecraftClient;

public class AutoSprint extends Module {

    public AutoSprint() {
        super("Sprint", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        boolean movingForward = client.options.forwardKey.isPressed();
        boolean sneaking = client.player.isSneaking();

        if (movingForward && !sneaking) {
            client.player.setSprinting(true);
        } else {
            client.player.setSprinting(false);
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null) {
            client.player.setSprinting(false);
        }
    }
}
