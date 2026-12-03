
package com.fallon.dlc.setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(
            String name,
            String defaultValue,
            String... modes
    ) {
        super(name, defaultValue);

        this.modes = Arrays.asList(modes);

        if (this.modes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Modes cannot be empty"
            );
        }

        if (!this.modes.contains(defaultValue)) {
            throw new IllegalArgumentException(
                    "Default mode must exist in modes"
            );
        }
    }

    public List<String> getModes() {
        return modes;
    }

    public void setMode(String mode) {
        if (modes.contains(mode)) {
            setValue(mode);
        }
    }

    public void cycle() {
        int index = modes.indexOf(getValue());
        int next = (index + 1) % modes.size();

        setValue(modes.get(next));
    }
}
