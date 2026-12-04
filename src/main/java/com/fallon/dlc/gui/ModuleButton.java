
package com.fallon.dlc.gui;

import com.fallon.dlc.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class ModuleButton {

    private final Module module;

    private int x;
    private int y;

    private final int width = 110;
    private final int height = 20;

    public ModuleButton(Module module, int x, int y) {
        this.module = module;
        this.x = x;
        this.y = y;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered =
                mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;

        int background = module.isEnabled()
                ? 0xFF38264F
                : hovered ? 0xFF292936 : 0xFF20202B;

        context.fill(
                x, y,
                x + width, y + height,
                background
        );

        context.drawText(
                MinecraftClient.getInstance().textRenderer,
                module.getName(),
                x + 6,
                y + 6,
                module.isEnabled() ? 0xFFB77AFF : 0xFFFFFFFF,
                false
        );

        context.fill(
                x + width - 10,
                y + 7,
                x + width - 5,
                y + 12,
                module.isEnabled() ? 0xFFB77AFF : 0xFF555555
        );
    }


public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (mouseX < x || mouseX > x + width
            || mouseY < y || mouseY > y + height) {
        return false;
    }

    // Левая кнопка мыши — включить или выключить модуль
    if (button == 0) {
        module.toggle();
        return true;
    }

    // Правая кнопка мыши — открыть настройки модуля
    if (button == 1) {
        return true;
    }

    return false;
}


        if (mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height) {

            module.toggle();
            return true;
        }

        return false;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Module getModule() {
        return module;
    }
}
