
package com.fallon.dlc.gui;

public class Animation {

    private float value;
    private float target;
    private final float speed;

    public Animation(float speed) {
        this.speed = speed;
        this.value = 0.0f;
        this.target = 0.0f;
    }

    public void setTarget(float target) {
        this.target = Math.max(0.0f, Math.min(1.0f, target));
    }

    public void update(float delta) {
        float difference = target - value;

        if (Math.abs(difference) < 0.001f) {
            value = target;
            return;
        }

        float factor = Math.min(1.0f, speed * delta);

        value += difference * factor;
    }

    public float getValue() {
        return value;
    }

    public boolean isFinished() {
        return Math.abs(target - value) < 0.001f;
    }

    public void reset() {
        value = 0.0f;
        target = 0.0f;
    }
}
