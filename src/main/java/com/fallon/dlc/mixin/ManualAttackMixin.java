
package com.fallon.dlc.mixin.client;

import com.fallon.dlc.training.TrainingManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class ManualAttackMixin {

    @Shadow
    public net.minecraft.util.hit.HitResult crosshairTarget;

    @Inject(
            method = "doAttack",
            at = @At("HEAD")
    )
    private void fallondlc$recordManualAttack(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.player == null
                || client.world == null
                || !client.isInSingleplayer()
                || !TrainingManager.isRecording()) {
            return;
        }

        if (!(crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }

        Entity entity = hit.getEntity();

        if (!(entity instanceof PlayerEntity)
                && !(entity instanceof MobEntity)) {
            return;
        }

        TrainingManager.recordSample(
                entity instanceof PlayerEntity ? "Player" : "Mob",
                client.player.getYaw(),
                client.player.getPitch(),
                client.player.distanceTo(entity),
                client.player.input.movementForward,
                client.player.input.movementSideways,
                client.player.isSprinting(),
                client.player.isOnGround(),
                true
        );
    }
}
