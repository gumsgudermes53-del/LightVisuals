package com.lightvisuals;

public final class Config {

    private Config() {}

    // Переключатели функций (FEATURES)
    public static boolean customSky = true;
    public static boolean customFog = true;
    public static boolean viewModel = true;
    public static boolean hitParticles = true;
    public static boolean targetESP = true;
    public static boolean removeRain = true;
    public static boolean removeSnow = true;
    public static boolean farFog = false;

    // Настройки положения и размера руки (VALUES)
    public static float handX = 0.0f;
    public static float handY = 0.0f;
    public static float handZ = 0.0f;
    public static float handScale = 1.0f;

    // Настройки цвета неба (VALUES)
    public static float skyRed = 0.35f;
    public static float skyGreen = 0.65f;
    public static float skyBlue = 1.0f;

    // Настройки цвета тумана
    public static float fogRed = 0.35f;
    public static float fogGreen = 0.65f;
    public static float fogBlue = 1.0f;
}
