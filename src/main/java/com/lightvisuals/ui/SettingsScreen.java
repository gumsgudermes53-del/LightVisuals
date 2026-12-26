package com.lightvisuals.ui;

import com.lightvisuals.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public class SettingsScreen extends Screen {

    private static final int PAGE_FEATURES = 0;
    private static final int PAGE_VALUES = 1;

    private static final int ROW_HEIGHT = 22;
    private static final int TOP = 76;

    private static final Text TITLE = Text.literal("LIGHT VISUALS");
    private static final Text FEATURES = Text.literal("FEATURES");
    private static final Text VALUES = Text.literal("VALUES");

    private static final Text[] FEATURE_NAMES = {
        Text.literal("Custom Sky"),
        Text.literal("Custom Fog"),
        Text.literal("ViewModel"),
        Text.literal("HitParticles"),
        Text.literal("TargetESP"),
        Text.literal("Remove Rain"),
        Text.literal("Remove Snow"),
        Text.literal("Far Fog")
    };

    private static final Text[] VALUE_NAMES = {
        Text.literal("Hand X"),
        Text.literal("Hand Y"),
        Text.literal("Hand Z"),
        Text.literal("Hand Scale"),
        Text.literal("Sky Red"),
        Text.literal("Sky Green"),
        Text.literal("Sky Blue")
    };

    private static final Text MINUS = Text.literal("-");
    private static final Text PLUS = Text.literal("+");
    private static final Text ON = Text.literal("ON");
    private static final Text OFF = Text.literal("OFF");

    private int page = PAGE_FEATURES;
    private int selected = 0;

    private int rowStart;
    private int rowHeight;

    public SettingsScreen() {
        super(Text.literal("LightVisuals"));
    }

    @Override
    protected void init() {
        super.init();
        rowHeight = Math.max(18, Math.min(ROW_HEIGHT, (height - TOP - 35) / 8));
        rowStart = TOP;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xE810101A);
        context.fill(0, 0, width, 3, 0xFF55CCFF);

        context.drawCenteredTextWithShadow(textRenderer, TITLE, width / 2, 20, 0xFF55CCFF);

        renderTabs(context);

        if (page == PAGE_FEATURES) {
            renderFeatures(context, mouseX, mouseY);
        } else {
            renderValues(context, mouseX, mouseY);
        }

        context.drawCenteredTextWithShadow(
            textRenderer,
            "LIGHTWEIGHT MOBILE EDITION",
            width / 2,
            height - 15,
            0xFF777777
        );

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderTabs(DrawContext context) {
        int center = width / 2;
        int left = center - 105;
        int right = center + 5;
        int y = 43;

        context.fill(left, y, left + 100, y + 23, page == PAGE_FEATURES ? 0xFF276A99 : 0xFF292936);
        context.fill(right, y, right + 100, y + 23, page == PAGE_VALUES ? 0xFF276A99 : 0xFF292936);

        context.drawCenteredTextWithShadow(textRenderer, FEATURES, left + 50, y + 7, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, VALUES, right + 50, y + 7, 0xFFFFFFFF);
    }

    private void renderFeatures(DrawContext context, int mouseX, int mouseY) {
        int boxWidth = Math.min(240, width - 30);
        int left = (width - boxWidth) / 2;

        for (int i = 0; i < FEATURE_NAMES.length; i++) {
            int y = rowStart + i * rowHeight;
            boolean hovered = mouseX >= left && mouseX <= left + boxWidth && mouseY >= y && mouseY < y + rowHeight - 2;
            boolean active = getFeature(i);

            int bgColor = (hovered || selected == i) ? 0xFF262638 : 0xFF1A1A26;
            context.fill(left, y, left + boxWidth, y + rowHeight - 2, bgColor);

            context.drawTextWithShadow(textRenderer, FEATURE_NAMES[i], left + 8, y + (rowHeight - 10) / 2, 0xFFFFFFFF);

            Text stateText = active ? ON : OFF;
            int stateColor = active ? 0xFF55FF88 : 0xFFFF5555;
            int textWidth = textRenderer.getWidth(stateText);
            context.drawTextWithShadow(textRenderer, stateText, left + boxWidth - textWidth - 8, y + (rowHeight - 10) / 2, stateColor);
        }
    }

    private void renderValues(DrawContext context, int mouseX, int mouseY) {
        int boxWidth = Math.min(250, width - 30);
        int left = (width - boxWidth) / 2;

        for (int i = 0; i < VALUE_NAMES.length; i++) {
            int y = rowStart + i * rowHeight;
            int h = rowHeight - 2;

            context.fill(left, y, left + boxWidth, y + h, selected == i ? 0xFF262638 : 0xFF1A1A26);

            context.drawTextWithShadow(textRenderer, VALUE_NAMES[i], left + 8, y + (h - 8) / 2, 0xFFFFFFFF);

            int plusX = left + boxWidth - 22;
            int minusX = plusX - 66;

            context.fill(minusX, y + 2, minusX + 18, y + h - 2, 0xFF333346);
            context.drawCenteredTextWithShadow(textRenderer, MINUS, minusX + 9, y + (h - 8) / 2, 0xFFFFFFFF);

            String valStr = String.format(Locale.ROOT, "%.2f", getValue(i));
            context.drawCenteredTextWithShadow(textRenderer, valStr, minusX + 42, y + (h - 8) / 2, 0xFF55CCFF);

            context.fill(plusX, y + 2, plusX + 18, y + h - 2, 0xFF333346);
            context.drawCenteredTextWithShadow(textRenderer, PLUS, plusX + 9, y + (h - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int center = width / 2;
        if (mouseY >= 43 && mouseY <= 66) {
            if (mouseX >= center - 105 && mouseX <= center - 5) {
                page = PAGE_FEATURES;
                selected = 0;
                return true;
            }
            if (mouseX >= center + 5 && mouseX <= center + 105) {
                page = PAGE_VALUES;
                selected = 0;
                return true;
            }
        }

        if (page == PAGE_FEATURES) {
            int boxWidth = Math.min(240, width - 30);
            int left = (width - boxWidth) / 2;
            for (int i = 0; i < FEATURE_NAMES.length; i++) {
                int y = rowStart + i * rowHeight;
                if (mouseX >= left && mouseX <= left + boxWidth && mouseY >= y && mouseY < y + rowHeight - 2) {
                    selected = i;
                    toggleFeature(i);
                    return true;
                }
            }
        } else {
            int boxWidth = Math.min(250, width - 30);
            int left = (width - boxWidth) / 2;
            for (int i = 0; i < VALUE_NAMES.length; i++) {
                int y = rowStart + i * rowHeight;
                int h = rowHeight - 2;
                if (mouseY >= y && mouseY < y + h) {
                    int plusX = left + boxWidth - 22;
                    int minusX = plusX - 66;
                    if (mouseX >= minusX && mouseX <= minusX + 18) {
                        selected = i;
                        adjustValue(i, -1);
                        return true;
                    }
                    if (mouseX >= plusX && mouseX <= plusX + 18) {
                        selected = i;
                        adjustValue(i, 1);
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int max = (page == PAGE_FEATURES) ? FEATURE_NAMES.length : VALUE_NAMES.length;
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            selected = (selected + 1) % max;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            selected = (selected - 1 + max) % max;
            return true;
        }
        if (page == PAGE_FEATURES && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_SPACE)) {
            toggleFeature(selected);
            return true;
        }
        if (page == PAGE_VALUES) {
            if (keyCode == GLFW.GLFW_KEY_LEFT) {
                adjustValue(selected, -1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                adjustValue(selected, 1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean getFeature(int index) {
        return switch (index) {
            case 0 -> Config.customSky;
            case 1 -> Config.customFog;
            case 2 -> Config.viewModel;
            case 3 -> Config.hitParticles;
            case 4 -> Config.targetESP;
            case 5 -> Config.removeRain;
            case 6 -> Config.removeSnow;
            case 7 -> Config.farFog;
            default -> false;
        };
    }

    private void toggleFeature(int index) {
        switch (index) {
            case 0 -> Config.customSky = !Config.customSky;
            case 1 -> Config.customFog = !Config.customFog;
            case 2 -> Config.viewModel = !Config.viewModel;
            case 3 -> Config.hitParticles = !Config.hitParticles;
            case 4 -> Config.targetESP = !Config.targetESP;
            case 5 -> Config.removeRain = !Config.removeRain;
            case 6 -> Config.removeSnow = !Config.removeSnow;
            case 7 -> Config.farFog = !Config.farFog;
        }
    }

    private float getValue(int index) {
        return switch (index) {
            case 0 -> Config.handX;
            case 1 -> Config.handY;
            case 2 -> Config.handZ;
            case 3 -> Config.handScale;
            case 4 -> Config.skyRed;
            case 5 -> Config.skyGreen;
            case 6 -> Config.skyBlue;
            default -> 0.0f;
        };
    }

    private void adjustValue(int index, int dir) {
      float step = 0.05f;
        switch (index) {
            case 0 -> Config.handX = clamp(Config.handX + dir * step, -1.5f, 1.5f);
            case 1 -> Config.handY = clamp(Config.handY + dir * step, -1.5f, 1.5f);
            case 2 -> Config.handZ = clamp(Config.handZ + dir * step, -1.5f, 1.5f);
            case 3 -> Config.handScale = clamp(Config.handScale + dir * step, 0.2f, 2.0f);
            case 4 -> {
                Config.skyRed = clamp(Config.skyRed + dir * step, 0.0f, 1.0f);
                Config.fogRed = Config.skyRed;
            }
            case 5 -> {
                Config.skyGreen = clamp(Config.skyGreen + dir * step, 0.0f, 1.0f);
                Config.fogGreen = Config.skyGreen;
            }
            case 6 -> {
                Config.skyBlue = clamp(Config.skyBlue + dir * step, 0.0f, 1.0f);
                Config.fogBlue = Config.skyBlue;
            }
        }
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
