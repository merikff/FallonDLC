
package com.fallon.dlc.hud;

import com.fallon.dlc.module.Module;
import com.fallon.dlc.module.ModuleRegistry;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public final class HudManager {

    private HudManager() {
    }

    public static void init() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.options.hudHidden) {
                return;
            }

            renderEnabledModules(drawContext, client);
            renderTargetHud(drawContext, client);
        });
    }

    // Список включённых модулей справа сверху
    private static void renderEnabledModules(
            DrawContext context,
            MinecraftClient client
    ) {
        int screenWidth = client.getWindow().getScaledWidth();
        int y = 8;

        for (Module module : ModuleRegistry.MANAGER.getModules()) {
            if (!module.isEnabled()) {
                continue;
            }

            String name = module.getName();
            int textWidth = client.textRenderer.getWidth(name);

            context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(name),
                    screenWidth - textWidth - 8,
                    y,
                    0xFFAA55FF
            );

            y += 12;
        }
    }

    // Target HUD слева по центру
    private static void renderTargetHud(
            DrawContext context,
            MinecraftClient client
    ) {
        if (!(client.targetedEntity instanceof LivingEntity target)) {
            return;
        }

        if (!target.isAlive()) {
            return;
        }

        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();

        if (maxHealth <= 0) {
            return;
        }

        float healthPercent = MathHelper.clamp(
                health / maxHealth,
                0.0F,
                1.0F
        );

        double distance = client.player.distanceTo(target);

        int x = 8;
        int y = client.getWindow().getScaledHeight() / 2 + 10;

        int width = 155;
        int height = 55;

        // Фон
        context.fill(
                x, y,
                x + width, y + height,
                0xE6101018
        );

        // Верхняя фиолетовая линия
        context.fill(
                x, y,
                x + width, y + 2,
                0xFFAA55FF
        );

        // Имя цели
        context.drawTextWithShadow(
                client.textRenderer,
                target.getName(),
                x + 7,
                y + 7,
                0xFFFFFFFF
        );

        // Здоровье
        String healthText = String.format(
                "%.1f / %.1f HP",
                health,
                maxHealth
        );

        context.drawTextWithShadow(
                client.textRenderer,
                Text.literal(healthText),
                x + 7,
                y + 20,
                0xFFCCCCCC
        );

        // Расстояние
        String distanceText = String.format(
                "%.1f blocks",
                distance
        );

        int distanceWidth = client.textRenderer.getWidth(distanceText);

        context.drawTextWithShadow(
                client.textRenderer,
                Text.literal(distanceText),
                x + width - distanceWidth - 7,
                y + 7,
                0xFFAAAAAA
        );

        // Фон полоски здоровья
        int barX = x + 7;
        int barY = y + 40;
        int barWidth = width - 14;

        context.fill(
                barX, barY,
                barX + barWidth, barY + 6,
                0xFF35313D
        );

        // Заполнение полоски здоровья
        int filledWidth = (int) (barWidth * healthPercent);

        if (filledWidth > 0) {
            context.fill(
                    barX, barY,
                    barX + filledWidth, barY + 6,
                    0xFFAA55FF
            );
        }
    }
}
