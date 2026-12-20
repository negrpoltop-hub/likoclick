package ru.ytka.autoclicker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ClickerScreen extends Screen {
    private static final int W = 150, H = 22, GAP = 4, MARGIN = 8, PAD = 6;
    private int px, py;
    private StringWidget speedLabel;
    private StringWidget statusLabel;

    public ClickerScreen() {
        super(Component.literal("Автокликер"));
    }

    private int rowY(int i) {
        return py + i * (H + GAP);
    }

    @Override
    protected void init() {
        px = width - W - MARGIN - PAD;
        py = MARGIN + PAD;

        speedLabel = new StringWidget(px, rowY(0) + (H - 9) / 2, W, 9, Component.empty(), font);
        addRenderableWidget(speedLabel);
        refreshLabel();

        CpsSlider slider = new CpsSlider(px, rowY(1), W, H);
        slider.setAlpha(0f);
        addRenderableWidget(slider);

        Component title = Component.literal("Автокликер");
        int tw = font.width(title);
        addRenderableWidget(new StringWidget(px + (W - tw) / 2, rowY(2) + (H - 9) / 2, tw, 9, title, font));

        Button toggle = Button.builder(Component.empty(),
                b -> AutoClickerClient.enabled = !AutoClickerClient.enabled)
                .bounds(px, rowY(3), W, H).build();
        toggle.setAlpha(0f);
        addRenderableWidget(toggle);

        statusLabel = new StringWidget(px + 10, rowY(3) + (H - 9) / 2, 60, 9, Component.empty(), font);
        addRenderableWidget(statusLabel);
    }

    private void refreshLabel() {
        float v = (AutoClickerClient.cps - 1) / 99f;
        int color = Mth.hsvToRgb((1f - v) * 0.33f, 1f, 1f);
        Component c = Component.literal("Скорость: " + AutoClickerClient.cps + " кл/сек").withColor(color);
        int tw = font.width(c);
        speedLabel.setMessage(c);
        speedLabel.setWidth(tw);
        speedLabel.setX(px + (W - tw) / 2);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        Component status = AutoClickerClient.enabled
                ? Component.literal("Включён").withColor(0x55FF55)
                : Component.literal("Выключен").withColor(0xFF5555);
        statusLabel.setMessage(status);
        statusLabel.setWidth(font.width(status));

        int totalH = 4 * H + 3 * GAP;
        rbox(g, px - PAD, py - PAD, W + 2 * PAD, totalH + 2 * PAD, 9, 0xCC101010, 0xFF555555);

        rbox(g, px, rowY(0), W, H, 6, 0xFF000000, 0xFFFFFFFF);
        rbox(g, px, rowY(1), W, H, 6, 0xFF666666, 0xFF9A9A9A);
        rbox(g, px, rowY(2), W, H, 6, 0xFF666666, 0xFF9A9A9A);
        rbox(g, px, rowY(3), W, H, 6, 0xFF666666, 0xFF9A9A9A);

        super.extractRenderState(g, mx, my, pt);

        int sy = rowY(1);
        int tx0 = px + 10, tx1 = px + W - 10, cy = sy + H / 2;
        float v = (AutoClickerClient.cps - 1) / 99f;
        int kx = tx0 + Math.round((tx1 - tx0) * v);
        rbox(g, tx0, cy - 2, tx1 - tx0, 4, 2, 0xFF2A2A2A, 0xFF2A2A2A);
        if (kx > tx0 + 3) {
            rbox(g, tx0, cy - 2, kx - tx0, 4, 2, 0xFFFFFFFF, 0xFFFFFFFF);
        }
        circle(g, kx, cy, 6, 0xFFFFFFFF);

        int ty = rowY(3);
        boolean on = AutoClickerClient.enabled;
        int pw = 34, ph = 16;
        int pillX = px + W - pw - 10, pillY = ty + (H - ph) / 2;
        int pillColor = on ? 0xFFFFFFFF : 0xFF3A3A3A;
        rbox(g, pillX, pillY, pw, ph, ph / 2, pillColor, pillColor);
        int knobX = on ? pillX + pw - ph / 2 : pillX + ph / 2;
        circle(g, knobX, pillY + ph / 2, 6, on ? 0xFF2A2A2A : 0xFFFFFFFF);
    }

    private static void rbox(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int fill, int border) {
        rrect(g, x, y, w, h, r, border);
        rrect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    private static void rrect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            int inset = 0;
            if (dy < r) {
                double t = r - dy - 0.5;
                inset = r - (int) Math.round(Math.sqrt(r * r - t * t));
            } else if (dy >= h - r) {
                double t = dy - (h - r) + 0.5;
                inset = r - (int) Math.round(Math.sqrt(r * r - t * t));
            }
            g.fill(x + inset, y + dy, x + w - inset, y + dy + 1, color);
        }
    }

    private static void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private class CpsSlider extends AbstractSliderButton {
        CpsSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (AutoClickerClient.cps - 1) / 99.0);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.empty());
        }

        @Override
        protected void applyValue() {
            AutoClickerClient.cps = 1 + (int) Math.round(this.value * 99);
            refreshLabel();
        }
    }
}
