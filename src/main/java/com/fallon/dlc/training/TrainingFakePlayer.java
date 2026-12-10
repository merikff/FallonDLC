
package com.fallon.dlc.training;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;

import java.util.UUID;

public final class TrainingFakePlayer {

    private static OtherClientPlayerEntity fakePlayer;

    private TrainingFakePlayer() {
    }

    public static void spawn() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        if (!client.isInSingleplayer()) {
            return;
        }

        remove();

        ClientWorld world = client.world;

        GameProfile profile = new GameProfile(
                UUID.randomUUID(),
                "FallonTrainer"
        );

        fakePlayer = new OtherClientPlayerEntity(world, profile);

        float yaw = client.player.getYaw();
        double radians = Math.toRadians(yaw);

        double x = client.player.getX() - Math.sin(radians) * 2.0;
        double y = client.player.getY();
        double z = client.player.getZ() + Math.cos(radians) * 2.0;

        fakePlayer.setPosition(x, y, z);
        fakePlayer.setYaw(yaw);
        fakePlayer.setHeadYaw(yaw);
        fakePlayer.setBodyYaw(yaw);

        // Отдельный клиентский ID.
        fakePlayer.setId(-1337);

        world.addEntity(fakePlayer);
    }

    public static void remove() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (fakePlayer == null) {
            return;
        }

        if (client.world != null
                && fakePlayer.getWorld() == client.world) {
            client.world.removeEntity(
                    fakePlayer.getId(),
                    Entity.RemovalReason.DISCARDED
            );
        }

        fakePlayer = null;
    }

    public static OtherClientPlayerEntity get() {
        return fakePlayer;
    }

    public static boolean isSpawned() {
        return fakePlayer != null && !fakePlayer.isRemoved();
    }
}
