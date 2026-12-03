
package com.fallon.dlc.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {

    public ClickGuiScreen() {
        super(Text.literal("FallonDLC"));
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        renderBackground(context, mouseX, mouseY, delta);

        int width = 360;
        int height = 240;

        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Main background
        context.fill(
                x, y,
                x + width, y + height,
                0xF0101018
        );

        // Header
        context.fill(
                x, y,
                x + width, y + 30,
                0xFF191923
        );

        // Accent line
        context.fill(
                x, y + 29,
                x + width, y + 30,
                0xFF9B59FF
        );

        // Title
        context.drawText(
                this.textRenderer,
                "FallonDLC",
                x + 12,
                y + 10,
                0xFFFFFFFF,
                false
        );

        // Version
        context.drawText(
                this.textRenderer,
                "1.0.0",
                x + width - 40,
                y + 10,
                0xFFAAAAAA,
                false
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
