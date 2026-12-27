package com.lightvisuals.mixin;

import com.lightvisuals.Config;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldSkyMixin {

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void lightvisuals$customSky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        if (!Config.customSky) {
            return;
        }

        int red = clamp(Config.skyRed);
        int green = clamp(Config.skyGreen);
        int blue = clamp(Config.skyBlue);

        int rgb = (red << 16) | (green << 8) | blue;
        cir.setReturnValue(rgb);
    }

    private static int clamp(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0f)));
    }
}
