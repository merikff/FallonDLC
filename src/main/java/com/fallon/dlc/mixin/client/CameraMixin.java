
package com.fallon.dlc.mixin.client;

import com.fallon.dlc.module.ModuleRegistry;
import com.fallon.dlc.module.impl.combat.KillAura;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(
            method = "update",
            at = @At("TAIL")
    )
    private void fallondlc$rotateCamera(
            BlockView area,
            Entity focusedEntity,
            boolean thirdPerson,
            boolean inverseView,
            float tickDelta,
            CallbackInfo ci
    ) {
        if (!thirdPerson) {
            return;
        }

        KillAura aura = (KillAura)
                ModuleRegistry.MANAGER.getModule("KillAura");

        if (aura == null
                || !aura.isEnabled()
                || aura.getTarget() == null
                || !aura.hasVirtualRotation()) {
            return;
        }

        setRotation(
                aura.getVirtualYaw(),
                aura.getVirtualPitch()
        );
    }
}
