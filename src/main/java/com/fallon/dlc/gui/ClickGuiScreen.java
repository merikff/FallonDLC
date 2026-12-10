
package com.fallon.dlc.gui;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.module.ModuleRegistry;
import com.fallon.dlc.setting.Setting;
import com.fallon.dlc.training.TrainingManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {

    private final Map<Category, CategoryPanel> panels =
            new EnumMap<>(Category.class);

    private final Map<Category, List<ModuleButton>> buttons =
            new EnumMap<>(Category.class);

    private final List<SettingComponent> settingComponents =
            new ArrayList<>();

    private Module selectedModule;

    private final int windowWidth = 540;
    private final int windowHeight = 430;

    private float animationProgress = 0.0F;
    private boolean closing = false;

    private static final int BUTTON_WIDTH = 146;
    private static final int BUTTON_HEIGHT = 19;

    public ClickGuiScreen() {
        super(Text.literal("FallonDLC"));

        for (Category category : Category.values()) {
            panels.put(category, new CategoryPanel(category, 0, 0));
            buttons.put(category, new ArrayList<>());

            List<Module> modules =
                    ModuleRegistry.MANAGER.getModulesByCategory(category);

            for (Module module : modules) {
                buttons.get(category).add(
                        new ModuleButton(module, 0, 0)
                );
            }
        }
    }

    private void updatePositions() {
        int x = (this.width - windowWidth) / 2;
        int y = (this.height - windowHeight) / 2;

        int index = 0;

        for (Category category : Category.values()) {
            int column = index % 3;
            int row = index / 3;

            int panelX = x + 10 + column * 118;
            int panelY = y + 42 + row * 165;

            panels.get(category).setPosition(panelX, panelY);

            List<ModuleButton> moduleButtons = buttons.get(category);

            for (int i = 0; i < moduleButtons.size(); i++) {
                moduleButtons.get(i).setPosition(
                        panelX,
                        panelY + 27 + i * 23
                );
            }

            index++;
        }

        updateSettingPositions(x, y);
    }

    private void updateSettingPositions(int x, int y) {
        int settingX = x + 378;
        int settingY = y + 70;

        for (int i = 0; i < settingComponents.size(); i++) {
            settingComponents.get(i).setPosition(
                    settingX,
                    settingY + i * 24
            );
        }
    }

    private void selectModule(Module module) {
        selectedModule = module;
        settingComponents.clear();

        for (Setting<?> setting : module.getSettings()) {
            settingComponents.add(
                    new SettingComponent(setting, 0, 0)
            );
        }
    }

    private void drawTrainingButton(
            DrawContext context,
            int x,
            int y,
            String text,
            boolean hovered,
            boolean enabled
    ) {
        int background;

        if (!enabled) {
            background = 0xFF252530;
        } else if (hovered) {
            background = 0xFF49305F;
        } else {
            background = 0xFF30253D;
        }

        context.fill(
                x, y,
                x + BUTTON_WIDTH, y + BUTTON_HEIGHT,
                background
        );

        context.fill(
                x, y,
                x + 2, y + BUTTON_HEIGHT,
                enabled ? 0xFFAA55FF : 0xFF555555
        );

        context.drawText(
                this.textRenderer,
                text,
                x + 8,
                y + 6,
                enabled ? 0xFFFFFFFF : 0xFF999999,
                false
        );
    }

    private boolean isHovered(
            double mouseX,
            double mouseY,
            int x,
            int y
    ) {
        return mouseX >= x
                && mouseX <= x + BUTTON_WIDTH
                && mouseY >= y
                && mouseY <= y + BUTTON_HEIGHT;
    }

    private void renderTrainingPanel(
            DrawContext context,
            int mouseX,
            int mouseY,
            int settingsX,
            int settingsY
    ) {
        int sectionY = settingsY + 185;

        boolean recording = TrainingManager.isRecording();
        boolean replaying = TrainingManager.isReplayActive();

        context.drawText(
                this.textRenderer,
                "Training",
                settingsX + 7,
                sectionY,
                0xFFAA55FF,
                false
        );

        context.drawText(
                this.textRenderer,
                recording ? "Status: Recording" : "Status: Stopped",
                settingsX + 7,
                sectionY + 17,
                recording ? 0xFF55FF88 : 0xFFAAAAAA,
                false
        );

        context.drawText(
                this.textRenderer,
                "Samples: " + TrainingManager.getSampleCount(),
                settingsX + 7,
                sectionY + 33,
                0xFFCCCCCC,
                false
        );

        context.drawText(
                this.textRenderer,
                replaying ? "Replay: ON" : "Replay: OFF",
                settingsX + 7,
                sectionY + 49,
                replaying ? 0xFF55FF88 : 0xFFAAAAAA,
                false
        );

        context.drawText(
                this.textRenderer,
                "Step: " + TrainingManager.getReplayIndex()
                        + " / " + TrainingManager.getReplaySampleCount(),
                settingsX + 7,
                sectionY + 65,
                0xFFCCCCCC,
                false
        );

        int buttonX = settingsX + 8;
        int buttonY = sectionY + 83;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Start Training",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                !recording && !replaying
        );

        buttonY += 22;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Stop Training",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                recording
        );

        buttonY += 22;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Save Model",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                !recording
        );

        buttonY += 22;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Reset Training",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                !recording && !replaying
        );

        buttonY += 22;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Replay",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                !recording && !replaying
        );

        buttonY += 22;

        drawTrainingButton(
                context, buttonX, buttonY,
                "Stop Replay",
                isHovered(mouseX, mouseY, buttonX, buttonY),
                replaying
        );
    }

    private int applyAlpha(int color, float alpha) {
        int originalAlpha = (color >>> 24) & 0xFF;
        int newAlpha = (int) (originalAlpha * alpha);

        return (color & 0x00FFFFFF) | (newAlpha << 24);
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        if (!closing) {
            animationProgress = Math.min(
                    1.0F,
                    animationProgress + 0.12F
            );
        } else {
            animationProgress = Math.max(
                    0.0F,
                    animationProgress - 0.16F
            );

            if (animationProgress <= 0.0F) {
                MinecraftClient.getInstance().setScreen(null);
                return;
            }
        }

        renderBackground(context, mouseX, mouseY, delta);
        updatePositions();

        int x = (this.width - windowWidth) / 2;
        int y = (this.height - windowHeight) / 2;

        context.fill(
                x, y,
                x + windowWidth, y + windowHeight,
                0xF0101018
        );

        context.fill(
                x, y,
                x + windowWidth, y + 30,
                0xFF191923
        );

        context.fill(
                x, y + 29,
                x + windowWidth, y + 30,
                0xFFAA55FF
        );

        context.drawText(
                this.textRenderer,
                "FallonDLC",
                x + 12,
                y + 10,
                0xFFFFFFFF,
                false
        );

        context.drawText(
                this.textRenderer,
                "1.0.0",
                x + windowWidth - 40,
                y + 10,
                0xFFAAAAAA,
                false
        );

        for (Category category : Category.values()) {
            panels.get(category).render(context);

            for (ModuleButton button : buttons.get(category)) {
                button.render(context, mouseX, mouseY);
            }
        }

        int settingsX = x + 368;
        int settingsY = y + 42;

        context.fill(
                settingsX,
                settingsY,
                settingsX + 162,
                settingsY + 378,
                0xF0191923
        );

        context.fill(
                settingsX,
                settingsY,
                settingsX + 162,
                settingsY + 23,
                0xFF252532
        );

        context.drawText(
                this.textRenderer,
                selectedModule == null
                        ? "Settings"
                        : selectedModule.getName(),
                settingsX + 7,
                settingsY + 8,
                0xFFFFFFFF,
                false
        );

        if (selectedModule != null) {
            if (settingComponents.isEmpty()) {
                context.drawText(
                        this.textRenderer,
                        "No settings",
                        settingsX + 7,
                        settingsY + 35,
                        0xFFAAAAAA,
                        false
                );
            }

            for (SettingComponent component : settingComponents) {
                component.render(context, mouseX, mouseY);
            }
        } else {
            context.drawText(
                    this.textRenderer,
                    "Right-click a module",
                    settingsX + 7,
                    settingsY + 35,
                    0xFFAAAAAA,
                    false
            );
        }

        renderTrainingPanel(
                context,
                mouseX,
                mouseY,
                settingsX,
                settingsY
        );

        float overlayAlpha = 1.0F - animationProgress;

        if (overlayAlpha > 0.0F) {
            int alpha = (int) (overlayAlpha * 190.0F);

            context.fill(
                    x,
                    y,
                    x + windowWidth,
                    y + windowHeight,
                    (alpha << 24)
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (closing || animationProgress < 0.8F) {
            return true;
        }

        if (button == 0) {
            int x = (this.width - windowWidth) / 2;
            int y = (this.height - windowHeight) / 2;

            int settingsX = x + 368;
            int settingsY = y + 42;

            int buttonX = settingsX + 8;
            int buttonY = settingsY + 185 + 83;

            // Start Training
            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                if (!TrainingManager.isRecording()
                        && !TrainingManager.isReplayActive()) {
                    TrainingManager.startTraining();
                }
                return true;
            }

            // Stop Training
            buttonY += 22;

            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                if (TrainingManager.isRecording()) {
                    TrainingManager.stopTraining();
                }
                return true;
            }

            // Save Model
            buttonY += 22;

            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                if (!TrainingManager.isRecording()) {
                    TrainingManager.saveModel();
                }
                return true;
            }

            // Reset Training
            buttonY += 22;

            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                if (!TrainingManager.isRecording()
                        && !TrainingManager.isReplayActive()) {
                    TrainingManager.resetTraining();
                }
                return true;
            }

            // Replay
            buttonY += 22;

            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                if (!TrainingManager.isRecording()
                        && !TrainingManager.isReplayActive()) {
                    TrainingManager.startReplay();
                }
                return true;
            }

            // Stop Replay
            buttonY += 22;

            if (isHovered(mouseX, mouseY, buttonX, buttonY)) {
                TrainingManager.stopReplay();
                return true;
            }
        }

        for (Category category : Category.values()) {
            for (ModuleButton moduleButton : buttons.get(category)) {
                if (moduleButton.mouseClicked(mouseX, mouseY, button)) {
                    if (button == 1) {
                        selectModule(moduleButton.getModule());
                    }
                    return true;
                }
            }
        }

        if (selectedModule != null) {
            for (SettingComponent component : settingComponents) {
                if (component.mouseClicked(mouseX, mouseY, button)) {
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        if (!closing) {
            closing = true;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
