package com.lightvisuals.render;

import com.lightvisuals.Config;
import net.minecraft.client.gui.DrawContext;

import java.util.Random;

public final class HitParticles {

    private HitParticles() {}

    private static final int MAX_PARTICLES = 15;
    private static final Random RANDOM = new Random();

    private static final float[] X = new float[MAX_PARTICLES];
    private static final float[] Y = new float[MAX_PARTICLES];
    private static final float[] VX = new float[MAX_PARTICLES];
    private static final float[] VY = new float[MAX_PARTICLES];
    private static final int[] LIFE = new int[MAX_PARTICLES];
    private static final int[] COLOR = new int[MAX_PARTICLES];

    private static final int[] PALETTE = {
        0xFF55CCFF,
        0xFF55FF88,
        0xFFFFAA44,
        0xFFFF55AA,
        0xFFFFFFFF
    };

    public static void spawn(int centerX, int centerY) {
        if (!Config.hitParticles) {
            return;
        }

        int spawned = 0;
        for (int i = 0; i < MAX_PARTICLES && spawned < 6; i++) {
            if (LIFE[i] <= 0) {
                double angle = RANDOM.nextDouble() * Math.PI * 2.0;
                float speed = 1.5f + RANDOM.nextFloat() * 2.5f;

                X[i] = centerX;
                Y[i] = centerY;
                VX[i] = (float) Math.cos(angle) * speed;
                VY[i] = (float) Math.sin(angle) * speed;
                LIFE[i] = 18 + RANDOM.nextInt(8);
                COLOR[i] = PALETTE[RANDOM.nextInt(PALETTE.length)];
                spawned++;
            }
        }
    }

    public static void tick() {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (LIFE[i] > 0) {
                X[i] += VX[i];
                Y[i] += VY[i];
                VX[i] *= 0.92f;
                VY[i] = VY[i] * 0.92f + 0.12f;
                LIFE[i]--;
            }
        }
    }

    public static void render(DrawContext context) {
        if (!Config.hitParticles) {
            return;
        }

        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (LIFE[i] > 0) {
                int alpha = Math.min(255, LIFE[i] * 12);
                int rgb = COLOR[i] & 0x00FFFFFF;
                int argb = (alpha << 24) | rgb;

                int px = Math.round(X[i]);
                int py = Math.round(Y[i]);

                context.fill(px - 2, py - 2, px + 2, py + 2, argb);
            }
        }
    }
}
