package ru.ytka.autoclicker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

public class LikoSplashScreen extends Screen {
    private static final Identifier BG =
            Identifier.fromNamespaceAndPath("autoclicker", "textures/gui/loading.png");
    private static final Identifier SCRIPT_FONT =
            Identifier.fromNamespaceAndPath("autoclicker", "script");
    private static final int TEX_W = 1920, TEX_H = 1080; // реальный размер loading.png
    private static final int SHOW_TICKS = 70;

    private static final int DOTS = 14;
    private static final float RADIUS = 11f;
    private static final int SPINNER_Y_OFFSET = 64;
    private static final float TWO_PI = (float) (Math.PI * 2);

    private final Screen next;
    private StringWidget label;
    private int ticks = 0;

    public LikoSplashScreen(Screen next) {
        super(Component.literal("Liko Clicker"));
        this.next = next;
    }

    @Override
    protected void init() {
        float scale = Math.max(width / 16f, height / 9f);
        int iw = Math.round(16 * scale);
        int ih = Math.round(9 * scale);
        ImageWidget img = ImageWidget.texture(iw, ih, BG, TEX_W, TEX_H);
        img.setPosition((width - iw) / 2, (height - ih) / 2);
        addRenderableWidget(img);

        Component text = Component.literal("Liko Clicker").withStyle(s -> s
                .withFont(new FontDescription.Resource(SCRIPT_FONT))
                .withColor(0xFFFFFF));
        label = new StringWidget(text, font);
        label.setPosition(Math.round(width * 0.08f), height / 2 - label.getHeight() / 2);
        addRenderableWidget(label);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        float t = ticks + partialTick;
        float head = (t / 24f) * TWO_PI;
        float cx = label.getX() + label.getWidth() / 2f;
        float cy = label.getY() + SPINNER_Y_OFFSET;

        for (int i = 0; i < DOTS; i++) {
            float ang = i * TWO_PI / DOTS - (float) (Math.PI / 2);
            float d = (((head - ang) % TWO_PI) + TWO_PI) % TWO_PI / TWO_PI;
            float k = (float) Math.pow(1.0 - d, 2.0);
            int alpha = 35 + Math.round(220 * k);
            int color = (alpha << 24) | 0xFFFFFF;

            int x = Math.round(cx + (float) Math.cos(ang) * RADIUS);
            int y = Math.round(cy + (float) Math.sin(ang) * RADIUS);
            g.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    @Override
    public void tick() {
        if (++ticks >= SHOW_TICKS) {
            minecraft.gui.setScreen(next);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
