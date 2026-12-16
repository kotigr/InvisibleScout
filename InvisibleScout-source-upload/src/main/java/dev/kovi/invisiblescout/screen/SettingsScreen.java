package dev.kovi.invisiblescout.screen;

import dev.kovi.invisiblescout.config.ModConfig;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class SettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 440;
    private static final int CARD_WIDTH = 186;
    private static final int CARD_HEIGHT = 38;

    private final float[] cardHover = new float[4];
    private final float[] sliderHover = new float[5];
    private int draggingSlider = -1;
    private long lastFrameNanos = System.nanoTime();

    public SettingsScreen() {
        super(Text.literal("Invisible Scout — настройки"));
    }

    private int left() {
        return this.width / 2 - PANEL_WIDTH / 2;
    }

    private int top() {
        return this.height / 2 - PANEL_HEIGHT / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid Minecraft's blurred screen background: Lunar Client applies an incompatible blur pass here.
        // A simple dim overlay keeps the settings readable without triggering post-processing.
        context.fill(0, 0, this.width, this.height, 0x99000000);
        updateAnimations(mouseX, mouseY);

        int x = left();
        int y = top();
        ModConfig config = ModConfig.INSTANCE;

        // Fluent-style acrylic panel with a cool glass rim and soft inner surface.
        fillRounded(context, x - 1, y - 1, PANEL_WIDTH + 2, PANEL_HEIGHT + 2, 0x667F9BB4, 17);
        fillRounded(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0xEE111A25, 16);
        fillRounded(context, x + 2, y + 2, PANEL_WIDTH - 4, PANEL_HEIGHT - 4, 0x351F3448, 14);
        fillRounded(context, x + 18, y + 1, PANEL_WIDTH - 36, 2, 0x557CE7B0, 1);

        // Header
        fillRounded(context, x + 20, y + 16, 36, 36, 0xFF244C40, 11);
        fillRounded(context, x + 21, y + 17, 34, 34, 0xFF2D7055, 10);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("IS"), x + 38, y + 28, 0xFFE9FFF2);
        context.drawTextWithShadow(textRenderer, Text.literal("INVISIBLE SCOUT"), x + 68, y + 17, 0xFFF2F6FB);
        context.drawText(textRenderer, Text.literal("Настройки клиента"), x + 68, y + 34, 0xFF9EADBD, false);

        String status = config.enabled ? "АКТИВЕН" : "ВЫКЛЮЧЕН";
        int statusWidth = textRenderer.getWidth(status);
        int statusX = x + PANEL_WIDTH - statusWidth - 46;
        fillRounded(context, statusX - 10, y + 22, statusWidth + 22, 20,
                config.enabled ? 0x5538C987 : 0x55D46A6A, 10);
        fillRounded(context, statusX - 3, y + 29, 5, 5,
                config.enabled ? 0xFF75E6A2 : 0xFFFF9999, 3);
        context.drawTextWithShadow(textRenderer, Text.literal(status), statusX + 6, y + 27,
                config.enabled ? 0xFF9AF0B8 : 0xFFFFB2B2);

        drawDivider(context, x + 18, y + 64, PANEL_WIDTH - 36);

        // Main switches
        drawSectionTitle(context, x + 20, y + 76, "ОСНОВНЫЕ ПАРАМЕТРЫ", "01");
        drawToggleCard(context, 0, x + 18, y + 95, "Мод", config.enabled);
        drawToggleCard(context, 1, x + 216, y + 95, "Показывать модель", config.showModel);
        drawToggleCard(context, 2, x + 18, y + 139, "Цветная подсветка", config.highlightEnabled);
        drawToggleCard(context, 3, x + 216, y + 139, "HUD", config.showHud);

        drawDivider(context, x + 18, y + 185, PANEL_WIDTH - 36);

        // Opacity controls
        drawSectionTitle(context, x + 20, y + 197, "ПРОЗРАЧНОСТЬ", "02");
        drawSlider(context, 0, x + 22, y + 218, PANEL_WIDTH - 44,
                "Другие игроки", config.opacity, String.format("%.0f%%", config.opacity * 100.0F), 0xFF74DFA1);
        drawSlider(context, 1, x + 22, y + 258, PANEL_WIDTH - 44,
                "Мой персонаж", config.selfOpacity, String.format("%.0f%%", config.selfOpacity * 100.0F), 0xFF74B9F2);

        drawDivider(context, x + 18, y + 291, PANEL_WIDTH - 36);

        // RGB controls and live preview
        drawSectionTitle(context, x + 20, y + 302, "ЦВЕТ ПОДСВЕТКИ", "03");
        drawRgbSlider(context, 2, x + 22, y + 324, "R", config.red(), 0xFFF07878);
        drawRgbSlider(context, 3, x + 22, y + 346, "G", config.green(), 0xFF75D99A);
        drawRgbSlider(context, 4, x + 22, y + 368, "B", config.blue(), 0xFF78B8F0);

        fillRounded(context, x + 365, y + 318, 34, 60, 0x668DA1B5, 9);
        fillRounded(context, x + 367, y + 320, 30, 56, 0xFF000000 | config.highlightColor, 7);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(String.format("#%06X", config.highlightColor & 0xFFFFFF)),
                x + 382, y + 382, 0xFFB8C6D5);

        drawDivider(context, x + 18, y + 403, PANEL_WIDTH - 36);
        drawFooterButton(context, x + 20, y + 411, PANEL_WIDTH - 40, 22,
                mouseX, mouseY);

        super.render(context, mouseX, mouseY, delta);
    }

    private void updateAnimations(int mouseX, int mouseY) {
        long now = System.nanoTime();
        float seconds = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        float amount = 1.0F - (float) Math.exp(-seconds * 15.0F);

        int x = left();
        int y = top();
        for (int i = 0; i < cardHover.length; i++) {
            int cardX = x + (i % 2 == 0 ? 18 : 216);
            int cardY = y + (i < 2 ? 95 : 139);
            float target = isInside(mouseX, mouseY, cardX, cardY, CARD_WIDTH, CARD_HEIGHT) ? 1.0F : 0.0F;
            cardHover[i] += (target - cardHover[i]) * amount;
        }

        int[] sliderY = {y + 218, y + 258, y + 324, y + 346, y + 368};
        int[] sliderX = {x + 22, x + 22, x + 54, x + 54, x + 54};
        int[] sliderW = {PANEL_WIDTH - 44, PANEL_WIDTH - 44, 265, 265, 265};
        for (int i = 0; i < sliderHover.length; i++) {
            float target = isInside(mouseX, mouseY, sliderX[i], sliderY[i] - 3, sliderW[i], 20) ? 1.0F : 0.0F;
            sliderHover[i] += (target - sliderHover[i]) * amount;
        }
    }

    private void drawSectionTitle(DrawContext context, int x, int y, String title, String number) {
        context.drawTextWithShadow(textRenderer, Text.literal(title), x, y, 0xFFDAE4EE);
        context.drawText(textRenderer, Text.literal(number), x + PANEL_WIDTH - 60, y, 0xFF6F8296, false);
    }

    private void drawDivider(DrawContext context, int x, int y, int width) {
        fillRounded(context, x, y, width, 1, 0x35D6E4F2, 1);
    }

    private void drawToggleCard(DrawContext context, int id, int x, int y, String label, boolean enabled) {
        float hover = cardHover[id];
        int border = lerpColor(0x55788DA3, 0xAA80DDB0, hover);
        int base = enabled ? 0xE5223B35 : 0xE51C2936;
        int fill = lerpColor(base, enabled ? 0xF02D5145 : 0xF02B3A4B, hover);
        fillRounded(context, x, y, CARD_WIDTH, CARD_HEIGHT, border, 10);
        fillRounded(context, x + 1, y + 1, CARD_WIDTH - 2, CARD_HEIGHT - 2, fill, 9);
        context.drawTextWithShadow(textRenderer, Text.literal(label), x + 12, y + 14, 0xFFE8EFF6);

        int switchX = x + CARD_WIDTH - 43;
        int switchY = y + 11;
        fillRounded(context, switchX, switchY, 32, 16,
                enabled ? lerpColor(0xFF337F5A, 0xFF4BB982, hover) : 0xFF3B4857, 8);
        int knobX = enabled ? switchX + 18 : switchX + 3;
        fillRounded(context, knobX, switchY + 3, 10, 10, 0xFFF4F8FC, 5);
    }

    private void drawSlider(DrawContext context, int id, int x, int y, int width,
                            String label, float value, String displayValue, int accent) {
        float hover = sliderHover[id];
        context.drawTextWithShadow(textRenderer, Text.literal(label), x, y, 0xFFE0E8F0);
        int valueWidth = textRenderer.getWidth(displayValue);
        context.drawTextWithShadow(textRenderer, Text.literal(displayValue),
                x + width - valueWidth, y, 0xFFB4C4D4);

        int trackY = y + 16;
        int trackWidth = width;
        fillRounded(context, x, trackY, trackWidth, 5, lerpColor(0xFF394653, 0xFF536477, hover), 3);
        int thumbX = x + Math.round(trackWidth * clamp01(value));
        if (thumbX > x + 2) {
            fillRounded(context, x, trackY, thumbX - x, 5, accent, 3);
        }
        int thumbSize = Math.round(8 + hover * 2);
        fillRounded(context, thumbX - thumbSize / 2, trackY - (thumbSize - 5) / 2,
                thumbSize, thumbSize, 0xFFF0F5FA, thumbSize / 2);
    }

    private void drawRgbSlider(DrawContext context, int id, int x, int y,
                               String channel, int value, int accent) {
        float hover = sliderHover[id];
        context.drawTextWithShadow(textRenderer, Text.literal(channel), x + 1, y + 2, accent);
        int trackX = x + 32;
        int trackWidth = 265;
        fillRounded(context, trackX, y + 7, trackWidth, 5,
                lerpColor(0xFF394653, 0xFF536477, hover), 3);
        int thumbX = trackX + Math.round(trackWidth * value / 255.0F);
        if (thumbX > trackX + 2) {
            fillRounded(context, trackX, y + 7, thumbX - trackX, 5, accent, 3);
        }
        fillRounded(context, thumbX - 4, y + 3, 8, 13, 0xFFEAF1F8, 4);
        String display = Integer.toString(value);
        int valueWidth = textRenderer.getWidth(display);
        context.drawText(textRenderer, Text.literal(display), x + 310 - valueWidth, y + 2, 0xFFB4C4D4, false);
    }

    private void drawFooterButton(DrawContext context, int x, int y, int width, int height,
                                  int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, width, height);
        int border = hovered ? 0xAA8FE6B5 : 0x665D9C7D;
        int fill = hovered ? 0xFF326D50 : 0xFF28553F;
        fillRounded(context, x, y, width, height, border, 10);
        fillRounded(context, x + 1, y + 1, width - 2, height - 2, fill, 9);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Готово"), x + width / 2, y + 7, 0xFFF4FFF8);
    }

    private void fillRounded(DrawContext context, int x, int y, int width, int height, int color, int radius) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        for (int row = 0; row < height; row++) {
            double distance;
            if (row < r) {
                distance = r - row - 0.5;
            } else if (row >= height - r) {
                distance = row - (height - r) + 0.5;
            } else {
                distance = -1.0;
            }

            int inset = 0;
            if (distance >= 0.0) {
                double inside = Math.sqrt(Math.max(0.0, (double) r * r - distance * distance));
                inset = (int) Math.ceil(r - inside);
            }

            if (x + inset < x + width - inset) {
                context.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            }
        }
    }

    private int lerpColor(int from, int to, float amount) {
        float t = clamp01(amount);
        int a = Math.round(((from >>> 24) & 0xFF) * (1.0F - t) + ((to >>> 24) & 0xFF) * t);
        int r = Math.round(((from >>> 16) & 0xFF) * (1.0F - t) + ((to >>> 16) & 0xFF) * t);
        int g = Math.round(((from >>> 8) & 0xFF) * (1.0F - t) + ((to >>> 8) & 0xFF) * t);
        int b = Math.round((from & 0xFF) * (1.0F - t) + (to & 0xFF) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    private boolean isSliderHovered(double mouseX, double mouseY, int x, int y, int width) {
        return isInside(mouseX, mouseY, x, y - 4, width, 22);
    }

    private void updateSlider(double mouseX) {
        ModConfig config = ModConfig.INSTANCE;
        int x;
        int width;
        float value;

        if (draggingSlider <= 2) {
            x = left() + 22;
            width = PANEL_WIDTH - 44;
        } else {
            x = left() + 54;
            width = 265;
        }

        value = clamp01((float) ((mouseX - x) / width));
        switch (draggingSlider) {
            case 1 -> config.opacity = 0.10F + value * 0.90F;
            case 2 -> config.selfOpacity = value;
            case 3 -> config.setRgb(Math.round(value * 255), config.green(), config.blue());
            case 4 -> config.setRgb(config.red(), Math.round(value * 255), config.blue());
            case 5 -> config.setRgb(config.red(), config.green(), Math.round(value * 255));
            default -> {
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (click.button() != 0) {
            return super.mouseClicked(click, doubled);
        }

        int x = left();
        int y = top();
        ModConfig config = ModConfig.INSTANCE;

        if (isInside(mouseX, mouseY, x + 18, y + 95, CARD_WIDTH, CARD_HEIGHT)) {
            config.enabled = !config.enabled;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x + 216, y + 95, CARD_WIDTH, CARD_HEIGHT)) {
            config.showModel = !config.showModel;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x + 18, y + 139, CARD_WIDTH, CARD_HEIGHT)) {
            config.highlightEnabled = !config.highlightEnabled;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x + 216, y + 139, CARD_WIDTH, CARD_HEIGHT)) {
            config.showHud = !config.showHud;
            ModConfig.save();
            return true;
        }

        if (isSliderHovered(mouseX, mouseY, x + 22, y + 218, PANEL_WIDTH - 44)) {
            draggingSlider = 1;
        } else if (isSliderHovered(mouseX, mouseY, x + 22, y + 258, PANEL_WIDTH - 44)) {
            draggingSlider = 2;
        } else if (isSliderHovered(mouseX, mouseY, x + 54, y + 324, 265)) {
            draggingSlider = 3;
        } else if (isSliderHovered(mouseX, mouseY, x + 54, y + 346, 265)) {
            draggingSlider = 4;
        } else if (isSliderHovered(mouseX, mouseY, x + 54, y + 368, 265)) {
            draggingSlider = 5;
        }

        if (draggingSlider != -1) {
            updateSlider(mouseX);
            return true;
        }

        if (isInside(mouseX, mouseY, x + 20, y + 411, PANEL_WIDTH - 40, 22)) {
            ModConfig.save();
            this.client.setScreen(null);
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (click.button() == 0 && draggingSlider != -1) {
            updateSlider(click.x());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && draggingSlider != -1) {
            draggingSlider = -1;
            ModConfig.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        ModConfig.save();
        super.close();
    }
}
