package dev.smartphone;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class PhoneScreen extends BaseScreen {
    private record App(String name, String glyph, int color) {}

    private static final App[] APPS = {
            new App("YouTube", "▶", 0xFFDC2626), new App("Браузер", "WWW", 0xFF2563EB),
            new App("Счёт", "+ −", 0xFF059669), new App("Заметки", "≡", 0xFFD97706),
            new App("Музыка", "♪", 0xFF7C3AED), new App("Настройки", "⚙", 0xFF475569)};

    public PhoneScreen() {
        super("SMARTPHONE");
    }

    private int iconX(int i) {
        return left + 24 + (i % 2) * 72;
    }

    private int iconY(int i) {
        return top + 42 + (i / 2) * 58;
    }

    private boolean over(int i, double x, double y) {
        return x >= iconX(i) && x < iconX(i) + 40 && y >= iconY(i) && y < iconY(i) + 50;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (int i = 0; i < APPS.length; i++) {
            int x = iconX(i);
            int y = iconY(i);
            if (over(i, mouseX, mouseY)) rounded(g, x - 2, y - 2, 44, 44, 0xFFF8FAFC);
            rounded(g, x, y, 40, 40, APPS[i].color());
            g.centeredText(font, APPS[i].glyph(), x + 20, y + 16, 0xFFFFFFFF);
            g.centeredText(font, APPS[i].name(), x + 20, y + 44, 0xFFE2E8F0);
        }
        rounded(g, left + 55, top + H - 9, 50, 4, 0xFFE2E8F0);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = 0; i < APPS.length; i++) {
                if (over(i, event.x(), event.y())) {
                    open(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void open(int i) {
        minecraft.gui.setScreen(switch (i) {
            case 2 -> new CalculatorScreen();
            case 3 -> new NotesScreen();
            default -> new InfoScreen(APPS[i].name(), "Пока не готово");
        });
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SmartphoneClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(null);
    }
}
