package com.fallon.dlc.hud;

import com.fallon.dlc.module.Module;
import com.fallon.dlc.module.ModuleRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class HudManager {

    private HudManager() {
    }

    public static void init() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.options.hudHidden) {
                return;
            }

            int screenWidth = client.getWindow().getScaledWidth();
            int y = 8;

            for (Module module : ModuleRegistry.MANAGER.getModules()) {
                if (!module.isEnabled()) {
                    continue;
                }

                String name = module.getName();
                int textWidth = client.textRenderer.getWidth(name);

                drawContext.drawTextWithShadow(
                        client.textRenderer,
                        Text.literal(name),
                        screenWidth - textWidth - 8,
                        y,
                        0xFFAA55FF
                );

                y += 12;
            }
        });
    }
}
