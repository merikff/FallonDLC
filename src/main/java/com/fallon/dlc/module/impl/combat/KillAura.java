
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

    public final BooleanSetting players =
            new BooleanSetting("Players", false);

    public final BooleanSetting mobs =
            new BooleanSetting("Mobs", true);

    public final BooleanSetting throughWalls =
            new BooleanSetting("Through Walls", false);

    public final ModeSetting rotation =
            new ModeSetting("Rotation", "Test1", "Test1");

    public final NumberSetting rotationSpeed =
            new NumberSetting("Rotation Speed", 180.0, 30.0, 360.0, 5.0);

    private LivingEntity target;

    public KillAura() {
        super("KillAura", Category.COMBAT);

        addSetting(range);
        addSetting(players);
        addSetting(mobs);
        addSetting(throughWalls);
        addSetting(rotation);
        addSetting(rotationSpeed);
    }

    @Override
    public void onEnable() {
        target = null;
    }

    @Override
    public void onDisable() {
        target = null;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null
                || client.world == null
                || client.interactionManager == null
                || !client.isInSingleplayer()) {
            target = null;
            return;
        }

        if (!mobs.isEnabled()) {
            target = null;
            return;
        }

        target = findTarget();

        if (target == null) {
            return;
        }

        if (rotation.getValue().equals("Test1")) {
            rotateToTarget(client, target);
        }

        if (client.player.distanceTo(target) <= range.getValue()) {
            if (client.player.getAttackCooldownProgress(0.5F) >= 1.0F) {
                client.interactionManager.attackEntity(
                        client.player,
                        target
                );

                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private LivingEntity findTarget() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return null;
        }

        double searchRange = range.getValue();

        Box searchBox = client.player
                .getBoundingBox()
                .expand(searchRange);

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

        if (client.player == null) {
            return false;
        }

        if (!entity.isAlive() || entity == client.player) {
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
                -MathHelper.atan2(
                        difference.y,
                        horizontalDistance
                ) * 180.0 / Math.PI
        );

        float maxTurn = (float) (
                rotationSpeed.getValue() / 20.0
        );

        float newYaw = limitAngle(
                client.player.getYaw(),
                targetYaw,
                maxTurn
        );

        float newPitch = limitAngle(
                client.player.getPitch(),
                targetPitch,
                maxTurn
        );

        client.player.setYaw(newYaw);
        client.player.setPitch(
                MathHelper.clamp(newPitch, -90.0F, 90.0F)
        );
    }

    private float limitAngle(
            float current,
            float target,
            float maxChange
    ) {
        float difference = MathHelper.wrapDegrees(target - current);

        return current + MathHelper.clamp(
                difference,
                -maxChange,
                maxChange
        );
    }

    public LivingEntity getTarget() {
        return target;
    }
}
