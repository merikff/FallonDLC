
package com.fallon.dlc.mixin.client;

import com.fallon.dlc.training.TrainingManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class ManualAttackMixin {

    @Shadow
    public HitResult crosshairTarget;

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void fallondlc$recordManualAttack(
            CallbackInfoReturnable<Boolean> cir
    ) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (!TrainingManager.isRecording()) {
            return;
        }

        if (client.player == null || crosshairTarget == null) {
            return;
        }

        if (!(crosshairTarget instanceof EntityHitResult hitResult)) {
            return;
        }

        Entity target = hitResult.getEntity();

        String targetType;

        if (target instanceof PlayerEntity) {
            targetType = "Player";
        } else if (target instanceof MobEntity) {
            targetType = "Mob";
        } else {
            return;
        }

        TrainingManager.recordSample(
                targetType,
                client.player.getYaw(),
                client.player.getPitch(),
                (float) client.player.distanceTo(target),
                client.player.input.movementForward,
                client.player.input.movementSideways,
                client.player.isSprinting(),
                client.player.isOnGround(),
                true
        );
    }
}
