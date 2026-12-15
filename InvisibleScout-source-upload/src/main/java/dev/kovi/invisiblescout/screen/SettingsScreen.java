package dev.kovi.invisiblescout.screen;

import dev.kovi.invisiblescout.config.ModConfig;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class SettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 380;
    private int draggingSlider = -1;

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
        renderBackground(context, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        ModConfig config = ModConfig.INSTANCE;

        // Thin light rim and inset surface give the settings panel soft rounded corners.
        fillRounded(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0x557F91A5, 12);
        fillRounded(context, x + 1, y + 1, PANEL_WIDTH - 2, PANEL_HEIGHT - 2, 0xEE101722, 11);
        fillRounded(context, x + 9, y + 1, PANEL_WIDTH - 18, 3, 0xFF55DD77, 2);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("INVISIBLE SCOUT"), width / 2, y + 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Настройки клиента"), width / 2, y + 25, 0xFF9FB2C8);

        drawButton(context, y + 46, "Мод: " + onOff(config.enabled), config.enabled);
        drawButton(context, y + 72, "Показывать модель: " + onOff(config.showModel), config.showModel);
        drawButton(context, y + 98, "Цветная подсветка: " + onOff(config.highlightEnabled), config.highlightEnabled);
        drawButton(context, y + 124, "HUD: " + onOff(config.showHud), config.showHud);

        drawSlider(context, y + 160, "Прозрачность других игроков", config.opacity,
                String.format("%.0f%%", config.opacity * 100.0F));
        drawSlider(context, y + 199, "Моя прозрачность", config.selfOpacity,
                String.format("%.0f%%", config.selfOpacity * 100.0F));
        drawSlider(context, y + 238, "Красный", config.red() / 255.0F, Integer.toString(config.red()));
        drawSlider(context, y + 264, "Зелёный", config.green() / 255.0F, Integer.toString(config.green()));
        drawSlider(context, y + 290, "Синий", config.blue() / 255.0F, Integer.toString(config.blue()));

        fillRounded(context, x + 24, y + 317, PANEL_WIDTH - 48, 13,
                0xFF000000 | config.highlightColor, 6);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(String.format("Цвет подсветки: #%06X", config.highlightColor & 0xFFFFFF)),
                width / 2, y + 335, 0xFFE7EDF5);
        drawButton(context, y + 354, "Готово", true);

        super.render(context, mouseX, mouseY, delta);
    }

    /**
     * Draws a rounded rectangle using horizontal scan lines.
     * This keeps the GUI compatible with DrawContext and needs no texture assets.
     */
    private void fillRounded(DrawContext context, int x, int y, int width, int height, int color, int radius) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        for (int row = 0; row < height; row++) {
            double distanceFromCorner;
            if (row < r) {
                distanceFromCorner = r - row - 0.5;
            } else if (row >= height - r) {
                distanceFromCorner = row - (height - r) + 0.5;
            } else {
                distanceFromCorner = -1.0;
            }

            int inset = 0;
            if (distanceFromCorner >= 0.0) {
                double inside = Math.sqrt(Math.max(0.0, (double) r * r - distanceFromCorner * distanceFromCorner));
                inset = (int) Math.ceil(r - inside);
            }

            if (x + inset < x + width - inset) {
                context.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            }
        }
    }

    private String onOff(boolean enabled) {
        return enabled ? "ВКЛ" : "ВЫКЛ";
    }

    private void drawButton(DrawContext context, int y, String label, boolean enabled) {
        int x = width / 2 - 106;
        int baseColor = enabled ? 0xFF244634 : 0xFF343B46;
        fillRounded(context, x, y, 212, 19, 0x557F91A5, 8);
        fillRounded(context, x + 1, y + 1, 210, 17, baseColor, 7);
        fillRounded(context, x + 7, y + 1, 198, 1, enabled ? 0x8063D889 : 0x70657080, 1);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), width / 2, y + 5, 0xFFFFFFFF);
    }

    private void drawSlider(DrawContext context, int y, String label, float value, String displayValue) {
        int x = width / 2 - 100;
        context.drawTextWithShadow(textRenderer, Text.literal(label), x, y, 0xFFE7EDF5);
        context.drawTextWithShadow(textRenderer, Text.literal(displayValue), x + 178, y, 0xFF9FB2C8);
        int trackY = y + 15;
        fillRounded(context, x, trackY, 200, 5, 0xFF414B58, 3);

        int thumbX = x + Math.round(200 * clamp01(value));
        if (thumbX > x) {
            fillRounded(context, x, trackY, thumbX - x, 5, 0xFF55DD77, 3);
        }
        fillRounded(context, thumbX - 4, trackY - 4, 8, 13, 0xFFFFFFFF, 4);
    }

    private float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    private void updateSlider(double mouseX) {
        int trackX = width / 2 - 100;
        float value = clamp01((float) ((mouseX - trackX) / 200.0));
        ModConfig config = ModConfig.INSTANCE;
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

        int x = width / 2 - 106;
        int y = top();
        ModConfig config = ModConfig.INSTANCE;
        if (isInside(mouseX, mouseY, x, y + 46, 212, 19)) {
            config.enabled = !config.enabled;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x, y + 72, 212, 19)) {
            config.showModel = !config.showModel;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x, y + 98, 212, 19)) {
            config.highlightEnabled = !config.highlightEnabled;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x, y + 124, 212, 19)) {
            config.showHud = !config.showHud;
            ModConfig.save();
            return true;
        }
        if (isInside(mouseX, mouseY, x, y + 354, 212, 19)) {
            ModConfig.save();
            this.client.setScreen(null);
            return true;
        }

        int trackX = width / 2 - 100;
        if (isInside(mouseX, mouseY, trackX - 4, y + 171, 208, 12)) {
            draggingSlider = 1;
        } else if (isInside(mouseX, mouseY, trackX - 4, y + 210, 208, 12)) {
            draggingSlider = 2;
        } else if (isInside(mouseX, mouseY, trackX - 4, y + 249, 208, 12)) {
            draggingSlider = 3;
        } else if (isInside(mouseX, mouseY, trackX - 4, y + 275, 208, 12)) {
            draggingSlider = 4;
        } else if (isInside(mouseX, mouseY, trackX - 4, y + 301, 208, 12)) {
            draggingSlider = 5;
        }

        if (draggingSlider != -1) {
            updateSlider(mouseX);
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
