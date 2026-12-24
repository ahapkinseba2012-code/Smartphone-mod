package dev.smartphone;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

enum Wallpaper {
    AURORA("Сияние", 0xFF312E81, 0xFF0D9488),
    SUNSET("Закат", 0xFF7C3AED, 0xFFF97316),
    OCEAN("Океан", 0xFF0EA5E9, 0xFF0F172A),
    FOREST("Лес", 0xFF064E3B, 0xFF65A30D),
    ROSE("Роза", 0xFFBE185D, 0xFFFDA4AF),
    NIGHT("Ночь", 0xFF020617, 0xFF1E293B);

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smartphone-wallpaper.txt");
    private static Wallpaper current;

    final String label;
    private final int from;
    private final int to;

    Wallpaper(String label, int from, int to) {
        this.label = label;
        this.from = from;
        this.to = to;
    }

    static Wallpaper current() {
        if (current == null) {
            try {
                current = valueOf(Files.readString(FILE).strip());
            } catch (IOException | IllegalArgumentException e) {
                current = AURORA;
            }
        }
        return current;
    }

    static void select(Wallpaper wallpaper) {
        current = wallpaper;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, wallpaper.name());
        } catch (IOException e) {
            System.err.println("[Smartphone] Не удалось сохранить обои: " + e);
        }
    }

    /** Градиент по строкам со скруглёнными углами; shade затемняет обои. */
    void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int shade) {
        for (int row = 0; row < h; row++) {
            int edge = Math.min(row, h - 1 - row);
            int inset = 0;
            if (edge < r) {
                double dy = r - edge - 0.5;
                inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            }
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, mix(row / (float) (h - 1)));
            if (shade != 0) g.fill(x + inset, y + row, x + w - inset, y + row + 1, shade);
        }
    }

    private int mix(float t) {
        int color = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >> shift) & 255;
            int b = (to >> shift) & 255;
            color |= (int) (a + (b - a) * t) << shift;
        }
        return color;
    }
}
