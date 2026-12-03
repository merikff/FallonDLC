
package com.fallon.dlc.gui;

import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.ModeSetting;
import com.fallon.dlc.setting.NumberSetting;
import com.fallon.dlc.setting.Setting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class SettingComponent {

    private final Setting<?> setting;

    private int x;
    private int y;

    private final int width = 110;
    private final int height = 20;

    public SettingComponent(Setting<?> setting, int x, int y) {
        this.setting = setting;
        this.x = x;
        this.y = y;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {

        boolean hovered =
                mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;

        context.fill(
                x, y,
                x + width, y + height,
                hovered ? 0xFF30303D : 0xFF20202B
        );

        String value = getValueText();

        context.drawText(
                MinecraftClient.getInstance().textRenderer,
                setting.getName() + ": " + value,
                x + 5,
                y + 6,
                0xFFFFFFFF,
                false
        );
    }

    private String getValueText() {

        if (setting instanceof BooleanSetting booleanSetting) {
            return booleanSetting.isEnabled() ? "ON" : "OFF";
        }

        if (setting instanceof NumberSetting numberSetting) {
            return String.valueOf(numberSetting.getValue());
        }

        if (setting instanceof ModeSetting modeSetting) {
            return modeSetting.getValue();
        }

        return String.valueOf(setting.getValue());
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        if (button != 0) {
            return false;
        }

        if (mouseX < x || mouseX > x + width
                || mouseY < y || mouseY > y + height) {
            return false;
        }

        if (setting instanceof BooleanSetting booleanSetting) {
            booleanSetting.toggle();
            return true;
        }

        if (setting instanceof ModeSetting modeSetting) {
            modeSetting.cycle();
            return true;
        }

        if (setting instanceof NumberSetting numberSetting) {
            double middle = x + width / 2.0;

            double value = mouseX < middle
                    ? numberSetting.getValue() - numberSetting.getStep()
                    : numberSetting.getValue() + numberSetting.getStep();

            numberSetting.setValue(value);
            return true;
        }

        return false;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Setting<?> getSetting() {
        return setting;
    }
}
