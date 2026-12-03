
package com.fallon.dlc.setting;

public class NumberSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(
            String name,
            double defaultValue,
            double min,
            double max,
            double step
    ) {
        super(name, clamp(defaultValue, min, max));

        if (min > max) {
            throw new IllegalArgumentException(
                    "Minimum cannot be greater than maximum"
            );
        }

        if (step <= 0) {
            throw new IllegalArgumentException(
                    "Step must be greater than zero"
            );
        }

        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public void setValue(double value) {
        double clamped = clamp(value, min, max);
        double stepped = min +
                Math.round((clamped - min) / step) * step;

        super.setValue(clamp(stepped, min, max));
    }

    private static double clamp(
            double value,
            double min,
            double max
    ) {
        return Math.max(min, Math.min(max, value));
    }
}
