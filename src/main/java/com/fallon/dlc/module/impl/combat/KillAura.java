package com.fallon.dlc.module.impl.combat;

import net.minecraft.util.math.Box;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.NumberSetting;
import com.fallon.dlc.setting.ModeSetting;

private LivingEntity target;

public class KillAura extends Module {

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

    public KillAura() {
        super("KillAura", Category.COMBAT);
    }

    private boolean isValidTarget(LivingEntity entity) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return false;
        }

        if (entity == client.player) {
            return false;
        }

        if (!entity.isAlive()) {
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

        return true;
    }
}
