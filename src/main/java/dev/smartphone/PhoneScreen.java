package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class PhoneScreen extends BaseScreen {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    public PhoneScreen() {
        super("SMARTPHONE");
    }

    @Override
    protected void init() {
        super.init();
        app("YouTube", 10, 50, () -> info("YouTube", "Видео пока нет"));
        app("Браузер", 85, 50, () -> info("Браузер", "Браузера пока нет"));
        app("Калькулятор", 10, 95, () -> minecraft.gui.setScreen(new CalculatorScreen()));
        app("Заметки", 85, 95, () -> minecraft.gui.setScreen(new NotesScreen()));
        app("Музыка", 10, 140, () -> info("Музыка", "Плеера пока нет"));
        app("Настройки", 85, 140, () -> info("Настройки", "Пока пусто"));
    }

    private void app(String name, int x, int y, Runnable action) {
        button(name, x, y, 65, 35, action);
    }

    private void info(String name, String message) {
        minecraft.gui.setScreen(new InfoScreen(name, message));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, LocalTime.now().format(CLOCK), 28, 0xFF9BAAC5);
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
