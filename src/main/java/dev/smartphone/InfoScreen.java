package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class InfoScreen extends BaseScreen {
    private final String message;

    InfoScreen(String name, String message) {
        super(name);
        this.message = message;
    }

    @Override
    protected void init() {
        super.init();
        backButton();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, message, 90, 0xFFCBD5E1);
    }
}
