
package com.fallon.dlc.module.impl.combat;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.ModeSetting;
import com.fallon.dlc.setting.NumberSetting;
import com.fallon.dlc.training.TrainingManager;
import com.fallon.dlc.training.TrainingManager.TrainingSample;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;

public class KillAura extends Module {

    public final NumberSetting range =
            new NumberSetting("Range", 3.5, 1.0, 6.0, 0.1);

    public final BooleanSetting mobs =
            new BooleanSetting("Mobs", true);

    public final BooleanSetting players =
            new BooleanSetting("Players", false);

    public final BooleanSetting throughWalls =
            new BooleanSetting("Through Walls", false);

    public final BooleanSetting onlyCrits =
            new BooleanSetting("Only Crits", false);

    public final ModeSetting rotation =
            new ModeSetting("Rotation", "Test1", "Test1");

    public final ModeSetting trainingTarget =
            new ModeSetting(
                    "Training Target",
                    "FakePlayer",
                    "FakePlayer",
                    "Mobs",
                    "Both",
                    "Player"
            );

    private static final float ROTATION_SPEED = 360.0F;

    private LivingEntity target;
    private float bodyYaw;
    private boolean hasBodyRotation;

    public KillAura() {
        super("KillAura", Category.COMBAT);

        addSetting(range);
        addSetting(mobs);
        addSetting(players);
        addSetting(throughWalls);
        addSetting(onlyCrits);
        addSetting(rotation);
        addSetting(trainingTarget);
    }

    @Override
    public void onEnable() {
        target = null;
        hasBodyRotation = false;
    }

    @Override
    public void onDisable() {
        target = null;
        hasBodyRotation = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null
                || client.world == null
                || client.interactionManager == null) {
            target = null;
            hasBodyRotation = false;
            return;
        }

        boolean replay = TrainingManager.isReplayActive();
        TrainingSample sample = null;

        if (replay) {
            sample = TrainingManager.getNextReplaySample();

            if (sample == null) {
                replay = false;
            }
        }

        target = findTarget(client);

        if (target == null) {
            hasBodyRotation = false;
            return;
        }

        // В режиме Replay используем записанный поворот.
        if (replay && sample != null) {
            applyReplayRotation(client, sample);
        } else if (rotation.getValue().equals("Test1")) {
            rotateBody(client, target);
        }

        if (client.player.distanceTo(target) > range.getValue()) {
            return;
        }

        // Воспроизводим только записанные атакующие действия.
        if (replay && sample != null && !sample.attacking) {
            return;
        }

        if (client.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return;
        }

        if (onlyCrits.isEnabled() && !canCriticalHit(client)) {
            return;
        }

        attack(client, target);
    }

    private void applyReplayRotation(
            MinecraftClient client,
            TrainingSample sample
    ) {
        if (client.player == null) {
            return;
        }

        client.player.setYaw(sample.yaw);
        client.player.setPitch(
                MathHelper.clamp(sample.pitch, -90.0F, 90.0F)
        );

        client.player.bodyYaw = sample.yaw;
        client.player.setHeadYaw(sample.yaw);

        bodyYaw = sample.yaw;
        hasBodyRotation = true;
    }

    private void attack(
            MinecraftClient client,
            LivingEntity target
    ) {
        boolean wasSprinting = client.player.isSprinting();

        // Sprint Reset.
        if (wasSprinting) {
            client.player.setSprinting(false);

            if (client.getNetworkHandler() != null) {
                client.getNetworkHandler().sendPacket(
                        new ClientCommandC2SPacket(
                                client.player,
                                ClientCommandC2SPacket.Mode.STOP_SPRINTING
                        )
                );
            }
        }

        client.interactionManager.attackEntity(
                client.player,
                target
        );

        client.player.swingHand(Hand.MAIN_HAND);

        restoreSprint(client, wasSprinting);
    }

    private LivingEntity findTarget(MinecraftClient client) {
        Box box = client.player.getBoundingBox()
                .expand(range.getValue());

        return client.world.getEntitiesByClass(
                LivingEntity.class,
                box,
                this::isValidTarget
        ).stream()
                .min(Comparator.comparingDouble(
                        entity -> client.player.squaredDistanceTo(entity)
                ))
                .orElse(null);
    }

    private boolean isValidTarget(LivingEntity entity) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null
                || entity == client.player
                || !entity.isAlive()
                || entity.isRemoved()
                || entity.isSpectator()) {
            return false;
        }

        boolean isMob = entity instanceof MobEntity;
        boolean isPlayer = entity instanceof PlayerEntity;

        if (!isMob && !isPlayer) {
            return false;
        }

        String mode = trainingTarget.getValue();

        boolean selected;

        switch (mode) {
            case "FakePlayer":
                selected = isPlayer;
                break;

            case "Mobs":
                selected = isMob;
                break;

            case "Both":
                selected = isMob || isPlayer;
                break;

            case "Player":
                selected = isPlayer;
                break;

            default:
                selected = false;
                break;
        }

        if (!selected) {
            return false;
        }

        if (isMob && !mobs.isEnabled()) {
            return false;
        }

        if (isPlayer && !players.isEnabled()) {
            return false;
        }

        return throughWalls.isEnabled()
                || client.player.canSee(entity);
    }

    private void rotateBody(
            MinecraftClient client,
            LivingEntity target
    ) {
        Vec3d difference = target.getPos()
                .subtract(client.player.getPos());

        float desiredYaw = (float) (
                Math.toDegrees(
                        Math.atan2(difference.z, difference.x)
                ) - 90.0
        );

        if (!hasBodyRotation) {
            bodyYaw = client.player.bodyYaw;
            hasBodyRotation = true;
        }

        bodyYaw = limitAngle(
                bodyYaw,
                desiredYaw,
                ROTATION_SPEED
        );

        client.player.bodyYaw = bodyYaw;
        client.player.setHeadYaw(bodyYaw);
    }

    private float limitAngle(
            float current,
            float target,
            float speed
    ) {
        float difference = MathHelper.wrapDegrees(
                target - current
        );

        return current + MathHelper.clamp(
                difference,
                -speed,
                speed
        );
    }

    private void restoreSprint(
            MinecraftClient client,
            boolean wasSprinting
    ) {
        if (!wasSprinting || client.player == null) {
            return;
        }

        client.player.setSprinting(true);

        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendPacket(
                    new ClientCommandC2SPacket(
                            client.player,
                            ClientCommandC2SPacket.Mode.START_SPRINTING
                    )
            );
        }
    }

    private boolean canCriticalHit(MinecraftClient client) {
        if (client.player == null) {
            return false;
        }

        return client.player.fallDistance > 0.0F
                && client.player.getVelocity().y < 0.0
                && !client.player.isOnGround()
                && !client.player.isClimbing()
                && !client.player.isTouchingWater()
                && !client.player.hasVehicle()
                && !client.player.isGliding()
                && !client.player.hasStatusEffect(
                        StatusEffects.BLINDNESS
                );
    }

    public LivingEntity getTarget() {
        return target;
    }
}
