package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Общий корпус телефона. Размер подобран под минимальный экран 320x240. */
abstract class BaseScreen extends Screen {
    protected static final int W = 160;
    protected static final int H = 224;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    protected int left;
    protected int top;

    protected BaseScreen(String title) {
        super(Component.literal(title));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    protected Button button(String label, int x, int y, int w, int h, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(left + x, top + y, w, h).build());
    }

    protected void backButton() {
        button("Назад", 40, H - 26, 80, 20, this::onClose);
    }

    protected void centered(GuiGraphicsExtractor g, String text, int y, int color) {
        g.centeredText(font, text, left + W / 2, top + y, color);
    }

    /** Прямоугольник со скруглёнными углами. */
    protected static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + h, color);
        g.fill(x + 1, y + 1, x + 3, y + h - 1, color);
        g.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, color);
        g.fill(x, y + 3, x + 1, y + h - 3, color);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        rounded(g, left - 6, top - 6, W + 12, H + 12, 0xFF475569);
        rounded(g, left - 4, top - 4, W + 8, H + 8, 0xFF05070B);
        rounded(g, left, top, W, H, 0xFF111827);
        g.text(font, LocalTime.now().format(CLOCK), left + 7, top + 5, 0xFFCBD5E1, false);
        g.text(font, "100%", left + W - 30, top + 5, 0xFFCBD5E1, false);
        centered(g, title.getString(), 20, 0xFFFFFFFF);
        g.fill(left + 12, top + 32, left + W - 12, top + 33, 0xFF334155);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new PhoneScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
