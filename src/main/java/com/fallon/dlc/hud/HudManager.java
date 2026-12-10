
package com.fallon.dlc.hud;

import com.fallon.dlc.module.Module;
import com.fallon.dlc.module.ModuleRegistry;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class HudManager {

    private static final int ACCENT = 0xFFAA55FF;

    private static final Map<String, Float> modulePositions =
            new HashMap<>();

    private static LivingEntity currentTarget;

    private static float displayedHealth = 0.0F;
    private static float targetAlpha = 0.0F;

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

    // Плавное появление и перемещение списка модулей
    private static void renderEnabledModules(
            DrawContext context,
            MinecraftClient client
    ) {
        int screenWidth = client.getWindow().getScaledWidth();

        int targetY = 8;

        Set<String> activeModules = new HashSet<>();

        for (Module module : ModuleRegistry.MANAGER.getModules()) {
            if (!module.isEnabled()) {
                continue;
            }

            String name = module.getName();
            activeModules.add(name);

            int textWidth = client.textRenderer.getWidth(name);

            float currentY = modulePositions.getOrDefault(
                    name,
                    (float) targetY
            );

            currentY = smooth(currentY, targetY, 0.22F);
            modulePositions.put(name, currentY);

            int x = screenWidth - textWidth - 10;
            int y = Math.round(currentY);

            // Subtle background
            context.fill(
                    x - 5,
                    y - 3,
                    screenWidth - 4,
                    y + 11,
                    0x8020202C
            );

            // Purple accent
            context.fill(
                    screenWidth - 4,
                    y - 3,
                    screenWidth - 2,
                    y + 11,
                    ACCENT
            );

            context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(name),
                    x,
                    y,
                    0xFFFFFFFF
            );

            targetY += 16;
        }

        modulePositions.keySet().removeIf(
                name -> !activeModules.contains(name)
        );
    }

    // Плавный Target HUD
    private static void renderTargetHud(
            DrawContext context,
            MinecraftClient client
    ) {
        if (client.targetedEntity instanceof LivingEntity target
                && target.isAlive()) {
            currentTarget = target;
            targetAlpha = smooth(targetAlpha, 1.0F, 0.18F);
        } else {
            targetAlpha = smooth(targetAlpha, 0.0F, 0.14F);
        }

        if (currentTarget == null || targetAlpha < 0.01F) {
            if (targetAlpha < 0.01F) {
                currentTarget = null;
            }
            return;
        }

        float health = Math.max(0.0F, currentTarget.getHealth());
        float maxHealth = Math.max(1.0F, currentTarget.getMaxHealth());

        displayedHealth = smooth(
                displayedHealth,
                health,
                0.16F
        );

        float healthPercent = MathHelper.clamp(
                displayedHealth / maxHealth,
                0.0F,
                1.0F
        );

        double distance = client.player.distanceTo(currentTarget);

        int x = 8;
        int y = client.getWindow().getScaledHeight() / 2 + 10;

        int width = 165;
        int height = 59;

        // Background
        fillWithAlpha(
                context,
                x, y,
                x + width, y + height,
                0xE6101018,
                targetAlpha
        );

        // Top accent
        fillWithAlpha(
                context,
                x, y,
                x + width, y + 2,
                ACCENT,
                targetAlpha
        );

        // Left accent
        fillWithAlpha(
                context,
                x, y,
                x + 2, y + height,
                ACCENT,
                targetAlpha
        );

        // Target name
        drawText(
                context,
                client,
                currentTarget.getName(),
                x + 9,
                y + 8,
                0xFFFFFFFF,
                targetAlpha
        );

        // Health text
        String healthText = String.format(
                "%.1f / %.1f HP",
                displayedHealth,
                maxHealth
        );

        drawText(
                context,
                client,
                Text.literal(healthText),
                x + 9,
                y + 23,
                0xFFCCCCCC,
                targetAlpha
        );

        // Distance
        String distanceText = String.format(
                "%.1f blocks",
                distance
        );

        int distanceWidth = client.textRenderer.getWidth(distanceText);

        drawText(
                context,
                client,
                Text.literal(distanceText),
                x + width - distanceWidth - 9,
                y + 8,
                0xFFAAAAAA,
                targetAlpha
        );

        // Health bar background
        int barX = x + 9;
        int barY = y + 43;
        int barWidth = width - 18;

        fillWithAlpha(
                context,
                barX, barY,
                barX + barWidth, barY + 7,
                0xFF35313D,
                targetAlpha
        );

        // Smooth health bar
        int filledWidth = (int) (barWidth * healthPercent);

        if (filledWidth > 0) {
            fillWithAlpha(
                    context,
                    barX, barY,
                    barX + filledWidth, barY + 7,
                    ACCENT,
                    targetAlpha
            );
        }
    }

    private static float smooth(
            float current,
            float target,
            float speed
    ) {
        return current + (target - current) * speed;
    }

    private static int withAlpha(int color, float alpha) {
        int originalAlpha = (color >>> 24) & 0xFF;
        int newAlpha = MathHelper.clamp(
                (int) (originalAlpha * alpha),
                0,
                255
        );

        return (color & 0x00FFFFFF) | (newAlpha << 24);
    }

    private static void fillWithAlpha(
            DrawContext context,
            int x1,
            int y1,
            int x2,
            int y2,
            int color,
            float alpha
    ) {
        context.fill(
                x1, y1, x2, y2,
                withAlpha(color, alpha)
        );
    }

    private static void drawText(
            DrawContext context,
            MinecraftClient client,
            Text text,
            int x,
            int y,
            int color,
            float alpha
    ) {
        context.drawTextWithShadow(
                client.textRenderer,
                text,
                x,
                y,
                withAlpha(color, alpha)
        );
    }
}
