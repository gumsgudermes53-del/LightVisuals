package com.lightvisuals.mixin;

import com.lightvisuals.Config;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void lightvisuals$customFog(
        Camera camera,
        BackgroundRenderer.FogType fogType,
        Vector4f color,
        float viewDistance,
        boolean thickenFog,
        float tickDelta,
        CallbackInfoReturnable<Fog> cir
    ) {
        Fog original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        float start = Config.farFog ? original.start() : Math.max(original.start(), viewDistance * 1.5f);
        float end = Config.farFog ? original.end() : Math.max(original.end(), viewDistance * 2.0f);

        float r = Config.customFog ? Config.fogRed : original.red();
        float g = Config.customFog ? Config.fogGreen : original.green();
        float b = Config.customFog ? Config.fogBlue : original.blue();

        cir.setReturnValue(new Fog(start, end, FogShape.SPHERE, r, g, b, original.alpha()));
    }
}
