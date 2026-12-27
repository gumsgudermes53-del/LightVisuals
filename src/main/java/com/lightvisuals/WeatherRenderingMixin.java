package com.lightvisuals.mixin;

import com.lightvisuals.Config;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherRendering.class)
public abstract class WeatherRenderingMixin {

    @Inject(method = "renderPrecipitation(Lnet/minecraft/world/World;Lnet/minecraft/client/render/VertexConsumerProvider;IFLnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
    private void lightvisuals$removeWeather(
        World world,
        VertexConsumerProvider vertexConsumers,
        int ticks,
        float delta,
        Vec3d pos,
        CallbackInfo ci
    ) {
        if (Config.removeRain && Config.removeSnow) {
            ci.cancel();
            return;
        }

        if (world != null && (Config.removeRain || Config.removeSnow)) {
            Biome.Precipitation precipitation = world.getBiome(net.minecraft.util.math.BlockPos.ofFloored(pos)).value().getPrecipitation(net.minecraft.util.math.BlockPos.ofFloored(pos), world.getSeaLevel());
            if (Config.removeRain && precipitation == Biome.Precipitation.RAIN) {
                ci.cancel();
            } else if (Config.removeSnow && precipitation == Biome.Precipitation.SNOW) {
                ci.cancel();
            }
        }
    }
}
