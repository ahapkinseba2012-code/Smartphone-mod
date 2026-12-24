package dev.smartphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Секундомер, таймер и будильник работают и при убранном телефоне. */
final class Clock {
    private static final long NIGHT = 12542; // с этого времени можно спать
    private static long stopwatchStart;
    private static long stopwatchTotal;
    private static boolean stopwatchRunning;
    private static long timerEnd;
    private static long previousTime = -1;
    private static int rings;
    private static int ticks;
    static boolean nightAlarm;

    static void toggleStopwatch() {
        if (stopwatchRunning) stopwatchTotal = stopwatch();
        else stopwatchStart = System.currentTimeMillis();
        stopwatchRunning = !stopwatchRunning;
    }

    static void resetStopwatch() {
        stopwatchTotal = 0;
        stopwatchRunning = false;
    }

    static boolean running() {
        return stopwatchRunning;
    }

    static long stopwatch() {
        return stopwatchTotal + (stopwatchRunning ? System.currentTimeMillis() - stopwatchStart : 0);
    }

    static void addMinutes(int minutes) {
        timerEnd = Math.max(timerEnd, System.currentTimeMillis()) + minutes * 60_000L;
    }

    static void cancelTimer() {
        timerEnd = 0;
    }

    static long timerLeft() {
        return timerEnd == 0 ? 0 : Math.max(0, timerEnd - System.currentTimeMillis());
    }

    static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            previousTime = -1;
            return;
        }
        ticks++;
        if (timerEnd != 0 && timerLeft() == 0) {
            timerEnd = 0;
            alert(client, "Таймер закончился!");
        }
        long now = Math.floorMod(client.level.getOverworldClockTime(), 24000L);
        // только естественный ход времени, не /time set
        if (nightAlarm && previousTime >= 0 && previousTime < NIGHT && now >= NIGHT && now - previousTime < 200) {
            alert(client, "Наступает ночь, пора спать!");
        }
        previousTime = now;
        if (rings > 0 && ticks % 10 == 0) {
            rings--;
            client.getSoundManager().play(new SimpleSoundInstance(
                    Identifier.withDefaultNamespace("block.note_block.bell"), SoundSource.RECORDS, 1.0f, 1.0f,
                    RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
    }

    private static void alert(Minecraft client, String text) {
        client.gui.hud.setOverlayMessage(Component.literal(text), false);
        rings = 6;
    }
}
