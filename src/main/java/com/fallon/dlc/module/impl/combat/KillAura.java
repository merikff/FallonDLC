
package com.fallon.dlc.module.impl.combat;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.ModeSetting;
import com.fallon.dlc.setting.NumberSetting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class KillAura extends Module {

    public final NumberSetting range =
            new NumberSetting("Range", 3.5, 1.0, 6.0, 0.1);

    public final BooleanSetting mobs =
            new BooleanSetting("Mobs", true);

    public final BooleanSetting throughWalls =
            new BooleanSetting("Through Walls", false);

    public final BooleanSetting onlyCrits =
            new BooleanSetting("Only Crits", false);

    public final BooleanSetting sprintReset =
            new BooleanSetting("Sprint Reset", true);

    public final ModeSetting rotation =
            new ModeSetting("Rotation", "Test1", "Test1");

    public final NumberSetting rotationSpeed =
            new NumberSetting("Rotation Speed", 180.0, 30.0, 360.0, 5.0);

    private LivingEntity target;

    private float virtualYaw;
    private float virtualPitch;
    private boolean hasVirtualRotation;

    public KillAura() {
        super("KillAura", Category.COMBAT);

        addSetting(range);
        addSetting(mobs);
        addSetting(throughWalls);
        addSetting(onlyCrits);
        addSetting(sprintReset);
        addSetting(rotation);
        addSetting(rotationSpeed);
    }

    @Override
    public void onEnable() {
        target = null;
        hasVirtualRotation = false;
    }

    @Override
    public void onDisable() {
        resetRotation();
        target = null;
        hasVirtualRotation = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null
                || client.world == null
                || client.interactionManager == null
                || !client.isInSingleplayer()) {
            target = null;
            hasVirtualRotation = false;
            return;
        }

        if (!mobs.isEnabled()) {
            resetRotation();
            target = null;
            hasVirtualRotation = false;
            return;
        }

        target = findTarget();

        if (target == null) {
            resetRotation();
            hasVirtualRotation = false;
            return;
        }

        if (rotation.getValue().equals("Test1")) {
            rotateToTarget(client, target);
        }

        if (client.player.distanceTo(target) > range.getValue()) {
            return;
        }

        if (client.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return;
        }

        // Сбрасываем спринт ДО проверки крита.
        boolean wasSprinting = client.player.isSprinting();

        if (sprintReset.isEnabled() && wasSprinting) {
            client.player.setSprinting(false);
        }

        // Проверяем крит уже после сброса спринта.
        if (onlyCrits.isEnabled() && !canCriticalHit(client)) {
            if (sprintReset.isEnabled() && wasSprinting) {
                client.player.setSprinting(true);
            }
            return;
        }

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);

        // Возвращаем спринт после атаки.
        if (sprintReset.isEnabled() && wasSprinting) {
            client.player.setSprinting(true);
        }
    }

    private LivingEntity findTarget() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return null;
        }

        Box searchBox =
                client.player.getBoundingBox().expand(range.getValue());

        LivingEntity closestTarget = null;
        double closestDistance = Double.MAX_VALUE;

        for (MobEntity entity : client.world.getEntitiesByClass(
                MobEntity.class,
                searchBox,
                this::isValidTarget
        )) {
            double distance = client.player.distanceTo(entity);

            if (distance < closestDistance) {
                closestDistance = distance;
                closestTarget = entity;
            }
        }

        return closestTarget;
    }

    private boolean isValidTarget(MobEntity entity) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || !entity.isAlive()) {
            return false;
        }

        if (client.player.distanceTo(entity) > range.getValue()) {
            return false;
        }

        if (!throughWalls.isEnabled()
                && !client.player.canSee(entity)) {
            return false;
        }

        return true;
    }

    private boolean canCriticalHit(MinecraftClient client) {
        if (client.player == null) {
            return false;
        }

        return client.player.fallDistance > 0.0F
                && !client.player.isOnGround()
                && !client.player.isClimbing()
                && !client.player.isTouchingWater()
                && !client.player.hasVehicle()
                && !client.player.isSprinting()
                && !client.player.hasStatusEffect(
                        net.minecraft.entity.effect.StatusEffects.BLINDNESS
                );
    }

    private void rotateToTarget(
            MinecraftClient client,
            LivingEntity target
    ) {
        Vec3d eyes = client.player.getEyePos();
        Vec3d targetEyes = target.getEyePos();

        Vec3d difference = targetEyes.subtract(eyes);

        double horizontalDistance = Math.sqrt(
                difference.x * difference.x
                        + difference.z * difference.z
        );

        float targetYaw = (float) (
                MathHelper.atan2(difference.z, difference.x)
                        * 180.0 / Math.PI
        ) - 90.0F;

        float targetPitch = (float) (
                -MathHelper.atan2(difference.y, horizontalDistance)
                        * 180.0 / Math.PI
        );

        if (!hasVirtualRotation) {
            virtualYaw = client.player.getYaw();
            virtualPitch = client.player.getPitch();
            hasVirtualRotation = true;
        }

        float maxTurn =
                (float) (rotationSpeed.getValue() / 20.0);

        virtualYaw = limitAngle(
                virtualYaw,
                targetYaw,
                maxTurn
        );

        virtualPitch = limitAngle(
                virtualPitch,
                targetPitch,
                maxTurn
        );

        virtualPitch = MathHelper.clamp(
                virtualPitch,
                -90.0F,
                90.0F
        );

        // Поворачиваем модель игрока, но не обычную камеру.
        float bodyYaw = virtualYaw;

        client.player.setBodyYaw(bodyYaw);
        client.player.setHeadYaw(virtualYaw);
    }

    private void resetRotation() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) {
            return;
        }

        float playerYaw = client.player.getYaw();

        client.player.setBodyYaw(playerYaw);
        client.player.setHeadYaw(playerYaw);
    }

    private float limitAngle(
            float current,
            float target,
            float maxChange
    ) {
        float difference =
                MathHelper.wrapDegrees(target - current);

        return current + MathHelper.clamp(
                difference,
                -maxChange,
                maxChange
        );
    }

    public LivingEntity getTarget() {
        return target;
    }

    public float getVirtualYaw() {
        return virtualYaw;
    }

    public float getVirtualPitch() {
        return virtualPitch;
    }

    public boolean hasVirtualRotation() {
        return hasVirtualRotation;
    }
}
