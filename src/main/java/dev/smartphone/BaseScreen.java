package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Общий корпус телефона. Размер подобран под минимальный экран 320x240. */
abstract class BaseScreen extends Screen {
    protected static final int W = 160;
    protected static final int H = 224;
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

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(left - 5, top - 5, left + W + 5, top + H + 5, 0xFF080A0F);
        g.fill(left, top, left + W, top + H, 0xFF111827);
        centered(g, title.getString(), 8, 0xFFFFFFFF);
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
