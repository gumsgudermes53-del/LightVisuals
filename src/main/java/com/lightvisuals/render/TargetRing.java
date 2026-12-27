package com.lightvisuals.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class TargetRing {

    private TargetRing() {}

    private static final int SEGMENTS = 48;

    private static Entity target;
    private static int life;
    private static float rotation;

    public static void setTarget(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return;
        }
        target = entity;
        life = 35;
    }

    public static void tick(MinecraftClient client) {
        if (life > 0) {
            life--;
        }

        if (life <= 0 || target == null || target.isRemoved() || target.getWorld() != client.world) {
            target = null;
            life = 0;
            return;
        }

        rotation += 2.5f;
        if (rotation >= 360.0f) {
            rotation -= 360.0f;
        }
    }

    public static void render(WorldRenderContext context) {
        if (target == null || life <= 0) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();

        if (matrices == null || consumers == null) {
            return;
        }

        Vec3d camera = context.camera().getPos();
        float radius = Math.max(0.65f, target.getWidth() * 0.75f);

        float centerX = (float) (target.getX() - camera.x);
        float centerY = (float) (target.getY() - camera.y) + 0.035f;
        float centerZ = (float) (target.getZ() - camera.z);

        float alpha = life / 35.0f;

        matrices.push();
        matrices.translate(centerX, centerY, centerZ);

        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();

        float start = (float) Math.toRadians(rotation);

        for (int i = 0; i < SEGMENTS; i++) {
            float angle1 = start + (float) (Math.PI * 2.0 * i / SEGMENTS);
            float angle2 = start + (float) (Math.PI * 2.0 * (i + 1) / SEGMENTS);

            float x1 = (float) Math.cos(angle1) * radius;
            float z1 = (float) Math.sin(angle1) * radius;

            float x2 = (float) Math.cos(angle2) * radius;
            float z2 = (float) Math.sin(angle2) * radius;

            buffer.vertex(matrix, x1, 0, z1)
                .color(60, 190, 255, (int) (220 * alpha))
                .normal(entry, 0, 1, 0);

            buffer.vertex(matrix, x2, 0, z2)
                .color(60, 190, 255, (int) (220 * alpha))
                .normal(entry, 0, 1, 0);
        }

        matrices.pop();
    }
}
