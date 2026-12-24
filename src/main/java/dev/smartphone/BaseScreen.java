package dev.smartphone;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Общий корпус телефона. Размер подобран под минимальный экран 320x240. */
abstract class BaseScreen extends Screen {
    protected static final int W = 160;
    protected int H = 224; // растягивается под высоту экрана
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    protected int left;
    protected int top;

    protected BaseScreen(String title) {
        super(Component.literal(title));
    }

    @Override
    protected void init() {
        H = Math.max(224, Math.min(330, height - 24));
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    protected Button button(String label, int x, int y, int w, int h, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(left + x, top + y, w, h).build());
    }

    /** Попадает ли клик левой кнопкой в область (координаты внутри телефона). */
    protected boolean inside(MouseButtonEvent event, int x, int y, int w, int h) {
        double px = event.x() - left;
        double py = event.y() - top;
        return event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && px >= x && px < x + w && py >= y && py < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // стрелка "назад" или полоска жестов внизу
        if (!homeScreen() && (inside(event, 4, 17, 24, 15) || inside(event, 50, H - 11, 60, 11))) {
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    protected void centered(GuiGraphicsExtractor g, String text, int y, int color) {
        g.centeredText(font, text, left + W / 2, top + y, color);
    }

    /** Прямоугольник со скруглёнными углами радиуса r. */
    protected static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    protected static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        rounded(g, x, y, w, h, Math.min(4, h / 2), color);
    }

    protected boolean homeScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // боковые кнопки и корпус
        g.fill(left - 8, top + 45, left - 6, top + 60, 0xFF64748B);
        g.fill(left - 8, top + 66, left - 6, top + 88, 0xFF64748B);
        g.fill(left + W + 6, top + 60, left + W + 8, top + 95, 0xFF64748B);
        rounded(g, left - 6, top - 6, W + 12, H + 12, 22, 0xFF94A3B8);
        rounded(g, left - 4, top - 4, W + 8, H + 8, 20, 0xFF05070B);
        Wallpaper.current().draw(g, left, top, W, H, 16, homeScreen() ? 0 : 0xB0000000);
        // строка состояния
        g.text(font, LocalTime.now().format(CLOCK), left + 12, top + 6, 0xFFFFFFFF, false);
        rounded(g, left + 58, top + 4, 44, 12, 6, 0xFF000000);
        g.fill(left + W - 30, top + 7, left + W - 15, top + 14, 0xFFFFFFFF);
        g.fill(left + W - 15, top + 9, left + W - 13, top + 12, 0xFFFFFFFF);
        if (!homeScreen()) {
            centered(g, title.getString(), 21, 0xFFFFFFFF);
            g.text(font, "‹", left + 11, top + 20, 0xFF38BDF8, false);
            rounded(g, left + 52, top + H - 7, 56, 3, 1, 0xFFFFFFFF);
        }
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
