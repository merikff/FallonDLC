
package com.fallon.dlc.gui;

import com.fallon.dlc.module.Category;
import net.minecraft.client.gui.DrawContext;

public class CategoryPanel {

    private final Category category;

    private int x;
    private int y;

    private final int width = 110;
    private final int height = 150;

    public CategoryPanel(Category category, int x, int y) {
        this.category = category;
        this.x = x;
        this.y = y;
    }

    public void render(DrawContext context) {

        // Panel background
        context.fill(
                x, y,
                x + width, y + height,
                0xF0191923
        );

        // Category header
        context.fill(
                x, y,
                x + width, y + 22,
                0xFF252532
        );

        // Accent line
        context.fill(
                x, y + 21,
                x + width, y + 22,
                0xFF9B59FF
        );

        // Category name
        context.drawText(
                net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                category.name(),
                x + 6,
                y + 7,
                0xFFFFFFFF,
                false
        );
    }

    public Category getCategory() {
        return category;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
