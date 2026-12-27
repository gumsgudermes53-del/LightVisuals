package com.lightvisuals.render;

import com.lightvisuals.Config;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

public final class WorldRenderer {

    private WorldRenderer() {}

    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!world.isClient || player != client.player || !(entity instanceof PlayerEntity)) {
                return ActionResult.PASS;
            }

            if (Config.targetESP) {
                TargetRing.setTarget(entity);
            }

            if (Config.hitParticles) {
                int centerX = client.getWindow().getScaledWidth() / 2;
                int centerY = client.getWindow().getScaledHeight() / 2;
                HitParticles.spawn(centerX, centerY);
            }

            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null) {
                return;
            }
            TargetRing.tick(client);
            HitParticles.tick();
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (Config.targetESP) {
                TargetRing.render(context);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (Config.hitParticles) {
                HitParticles.render(drawContext);
            }
        });
    }
}
