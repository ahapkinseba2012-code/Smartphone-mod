package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class CameraScreen extends BaseScreen {
    CameraScreen() {
        super("Камера");
    }

    @Override
    protected void init() {
        super.init();
        button("Снимок", 20, H / 2 - 24, 120, 20, () -> Camera.shoot(0));
        button("Таймер 3 сек", 20, H / 2, 120, 20, () -> Camera.shoot(3));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, "Снимки сохраняются", H - 46, 0xFF94A3B8);
        centered(g, "в папку screenshots", H - 34, 0xFF94A3B8);
    }
}
