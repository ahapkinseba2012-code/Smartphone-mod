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
            // узор рисуется отрезками одного цвета
            int start = inset;
            int color = pattern(inset, row);
            for (int px = inset + 1; px <= w - inset; px++) {
                int next = px < w - inset ? pattern(px, row) : 0;
                if (next != color || px == w - inset) {
                    if (color != 0) g.fill(x + start, y + row, x + px, y + row + 1, color);
                    start = px;
                    color = next;
                }
            }
            if (shade != 0) g.fill(x + inset, y + row, x + w - inset, y + row + 1, shade);
        }
    }

    /** Цвет узора в точке или 0, если там только фон. */
    private int pattern(int x, int y) {
        switch (this) {
            case AURORA -> { // наклонные ленты
                int v = Math.floorMod(y + (int) (10 * Math.sin(x / 18.0)), 44);
                return v < 6 ? 0x304ADE80 : v < 10 ? 0x2022D3EE : 0;
            }
            case SUNSET -> { // ромбы
                int d = Math.abs(x % 28 - 14) + Math.abs(y % 28 - 14);
                return d == 12 || d == 13 ? 0x40FFFFFF : d < 3 ? 0x60FDE68A : 0;
            }
            case OCEAN -> { // волны
                int v = Math.floorMod(y - (int) Math.round(4 * Math.sin(x / 7.0)), 24);
                return v < 2 ? 0x50BAE6FD : 0;
            }
            case FOREST -> { // ёлочки
                int cx = (x + (y / 32 % 2) * 14) % 28;
                int cy = y % 32;
                if (cy >= 6 && cy < 22 && Math.abs(cx - 14) <= (cy - 6) % 8 + (cy - 6) / 4) return 0x50BBF7D0;
                return cy >= 22 && cy < 26 && Math.abs(cx - 14) < 2 ? 0x50FDE68A : 0;
            }
            case ROSE -> { // сердечки
                int cx = (x + (y / 26 % 2) * 13) % 26 - 13;
                int cy = y % 26 - 10;
                double a = cx / 6.0;
                double b = -cy / 6.0;
                double c = a * a + b * b - 1;
                return c * c * c - a * a * b * b * b <= 0 ? 0x50FFFFFF : 0;
            }
            default -> { // звёзды
                int hash = Math.floorMod((x / 2) * 7349 + (y / 2) * 9151 + (x / 2) * (y / 2) * 31, 211);
                return hash == 0 ? 0xFFFFFFFF : hash == 1 ? 0x80BFDBFE : 0;
            }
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
