package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

final class ClockScreen extends BaseScreen {
    private static final DateTimeFormatter REAL = DateTimeFormatter.ofPattern("HH:mm:ss");
    private Button start;
    private Button alarm;

    ClockScreen() {
        super("Часы");
    }

    /** Четыре блока, равномерно по высоте телефона. */
    private int section(int i) {
        return 36 + i * ((H - 50) / 4);
    }

    @Override
    protected void init() {
        super.init();
        start = button("", 14, section(1) + 22, 64, 18, Clock::toggleStopwatch);
        button("Сброс", 82, section(1) + 22, 64, 18, Clock::resetStopwatch);
        button("+1м", 14, section(2) + 22, 32, 18, () -> Clock.addMinutes(1));
        button("+5м", 49, section(2) + 22, 32, 18, () -> Clock.addMinutes(5));
        button("Стоп", 84, section(2) + 22, 62, 18, Clock::cancelTimer);
        alarm = button("", 14, section(3) + 12, 132, 18, () -> Clock.nightAlarm = !Clock.nightAlarm);
    }

    private static String format(long millis) {
        long seconds = millis / 1000;
        return "%02d:%02d".formatted(seconds / 60, seconds % 60);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        start.setMessage(Component.literal(Clock.running() ? "Пауза" : "Старт"));
        alarm.setMessage(Component.literal("Будильник ночи: " + (Clock.nightAlarm ? "вкл" : "выкл")));
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, "Сейчас " + LocalTime.now().format(REAL), section(0), 0xFFFFFFFF);
        if (minecraft.level != null) {
            long time = minecraft.level.getOverworldClockTime();
            long day = Math.floorMod(time, 24000L);
            centered(g, "В игре %02d:%02d, день %d".formatted((day / 1000 + 6) % 24, day % 1000 * 60 / 1000,
                    time / 24000 + 1), section(0) + 12, 0xFF38BDF8);
        }
        centered(g, "Секундомер", section(1), 0xFF94A3B8);
        centered(g, format(Clock.stopwatch()) + "." + Clock.stopwatch() % 1000 / 100, section(1) + 11, 0xFFFFFFFF);
        centered(g, "Таймер", section(2), 0xFF94A3B8);
        centered(g, format(Clock.timerLeft() + 999), section(2) + 11, 0xFFFF9F0A);
    }
}
