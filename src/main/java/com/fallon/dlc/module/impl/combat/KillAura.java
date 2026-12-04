
package com.fallon.dlc.module.impl.combat;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.NumberSetting;
import com.fallon.dlc.setting.ModeSetting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class KillAura extends Module {

    // Настройки
    public final NumberSetting range =
            new NumberSetting("Range", 3.5, 1.0, 6.0, 0.1);

    public final BooleanSetting players =
            new BooleanSetting("Players", true);

    public final BooleanSetting mobs =
            new BooleanSetting("Mobs", false);

    public final BooleanSetting throughWalls =
            new BooleanSetting("Through Walls", false);

    public final ModeSetting rotation =
            new ModeSetting("Rotation", "Test1", "Test1");

    public final NumberSetting rotationSpeed =
            new NumberSetting("Rotation Speed", 180.0, 30.0, 360.0, 5.0);

    // Текущая выбранная цель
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

        if (client.player == null || client.world == null) {
            target = null;
            return;
        }

        target = findTarget();
    }

    // Проверка сущности
    private boolean isValidTarget(LivingEntity entity) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return false;
        }

        if (entity == client.player || !entity.isAlive()) {
            return false;
        }

        if (entity instanceof PlayerEntity) {
            if (!players.isEnabled()) {
                return false;
            }
        } else if (entity instanceof MobEntity) {
            if (!mobs.isEnabled()) {
                return false;
            }
        } else {
            return false;
        }

        if (client.player.distanceTo(entity) > range.getValue()) {
            return false;
        }

        if (!throughWalls.isEnabled() && !entity.canSee(client.player)) {
            return false;
        }

        return true;
    }

    // Поиск ближайшей цели
    private LivingEntity findTarget() {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return null;
        }

        double searchRange = range.getValue();

        Box searchBox = client.player.getBoundingBox().expand(searchRange);

        LivingEntity closestTarget = null;
        double closestDistance = Double.MAX_VALUE;

        for (LivingEntity entity :
                client.world.getEntitiesByClass(
                        LivingEntity.class,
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

    public LivingEntity getTarget() {
        return target;
    }
}
