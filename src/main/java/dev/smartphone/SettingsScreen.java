package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

final class SettingsScreen extends BaseScreen {
    SettingsScreen() {
        super("Обои");
    }

    @Override
    protected void init() {
        super.init();
        backButton();
    }

    private int tileX(int i) {
        return left + 14 + (i % 3) * 47;
    }

    private int tileY(int i) {
        return top + 40 + (i / 3) * 74;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (Wallpaper w : Wallpaper.values()) {
            int x = tileX(w.ordinal());
            int y = tileY(w.ordinal());
            if (w == Wallpaper.current()) rounded(g, x - 2, y - 2, 42, 60, 8, 0xFFFFFFFF);
            w.draw(g, x, y, 38, 56, 6, 0);
            g.centeredText(font, w.label, x + 19, y + 61, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Wallpaper w : Wallpaper.values()) {
            int x = tileX(w.ordinal());
            int y = tileY(w.ordinal());
            if (event.x() >= x && event.x() < x + 38 && event.y() >= y && event.y() < y + 56) {
                Wallpaper.select(w);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
