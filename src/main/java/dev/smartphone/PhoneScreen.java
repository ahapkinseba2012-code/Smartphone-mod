package dev.smartphone;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class PhoneScreen extends BaseScreen {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"));
    private record App(String name, int color, String[] art) {}

    private static final App[] APPS = {
            new App("YouTube", 0xFFFF3B30, new String[]{"............", "............", "....#.......", "....###.....", "....#####...", "....#######.", "....#####...", "....###.....", "....#.......", "............", "............", "............"}),
            new App("Счёт", 0xFF1F2937, new String[]{"..########..", "..#......#..", "..########..", "............", "..##.##.##..", "..##.##.##..", "............", "..##.##.##..", "..##.##.##..", "............", "..#####.##..", "..#####.##.."}),
            new App("Заметки", 0xFFF59E0B, new String[]{"..########..", "..########..", "............", ".##########.", "............", ".##########.", "............", ".########...", "............", ".##########.", "............", ".######....."}),
            new App("Браузер", 0xFF0A84FF, new String[]{"....####....", "..##.##.##..", ".#..#..#..#.", ".#..#..#..#.", "############", "#...#..#...#", "############", ".#..#..#..#.", ".#..#..#..#.", "..##.##.##..", "....####....", "............"}),
            new App("Музыка", 0xFFEC4899, new String[]{"....########", "....########", "....#......#", "....#......#", "....#......#", "....#......#", "....#......#", "..###....###", ".####...####", ".####...####", "..##.....##.", "............"}),
            new App("Настройки", 0xFF6B7280, new String[]{".....##.....", "..#.####.#..", ".##########.", "..###..###..", ".###....###.", "###......###", "###......###", ".###....###.", "..###..###..", ".##########.", "..#.####.#..", ".....##....."}),
            new App("Чат", 0xFF22C55E, new String[]{"............", ".##########.", "############", "##.##..##.##", "############", "############", ".##########.", "...####.....", "..###.......", "..#.........", "............", "............"}),
            new App("Камера", 0xFF52525B, new String[]{"............", "...####.....", ".##########.", "############", "####....####", "###..##..###", "###.####.###", "###..##..###", "####....####", ".##########.", "............", "............"}),
            new App("Галерея", 0xFF0D9488, new String[]{"............", "############", "#..........#", "#.##.......#", "#.##.......#", "#.......#..#", "#......###.#", "#..#..#####.", "#.###.######", "############", "############", "............"}),
            new App("Часы", 0xFF18181B, new String[]{"....####....", "..##....##..", ".#...#....#.", ".#...#....#.", "#....#.....#", "#....#.....#", "#....####..#", "#..........#", ".#........#.", ".#........#.", "..##....##..", "....####...."})};

    private static final long ANIMATION_NANOS = 300_000_000L;
    private final boolean animate;
    private long openedAt;

    public PhoneScreen() {
        this(false);
    }

    PhoneScreen(boolean animate) {
        super("Телефон");
        this.animate = animate;
    }

    /** Сдвиг телефона вниз: от края экрана до нуля с замедлением. */
    private float slide() {
        if (!animate) return 0;
        if (openedAt == 0) openedAt = System.nanoTime();
        float t = Math.min(1f, (System.nanoTime() - openedAt) / (float) ANIMATION_NANOS);
        float rest = 1 - t;
        return (height - top + 10) * rest * rest * rest;
    }

    @Override
    protected boolean homeScreen() {
        return true;
    }

    /** Номер в сетке; значки 3-5 стоят в доке. */
    private int cell(int i) {
        return i < 3 ? i : i - 3;
    }

    private boolean docked(int i) {
        return i >= 3 && i <= 5;
    }

    private int rowStep() {
        return Math.min(50, (H - 126) / 3);
    }

    private int iconX(int i) {
        return left + 16 + (docked(i) ? i % 3 : cell(i) % 3) * 48;
    }

    private int iconY(int i) {
        return top + (docked(i) ? H - 52 : 62 + cell(i) / 3 * rowStep());
    }

    private boolean over(int i, double x, double y) {
        return x >= iconX(i) && x < iconX(i) + 32 && y >= iconY(i) && y < iconY(i) + 32;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(0, slide());
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, LocalTime.now().format(TIME), 34, 0xFFFFFFFF);
        centered(g, LocalDate.now().format(DATE), 48, 0xD0FFFFFF);
        rounded(g, left + 8, top + H - 59, W - 16, 46, 14, 0x50FFFFFF); // док
        for (int i = 0; i < APPS.length; i++) {
            App app = APPS[i];
            int x = iconX(i);
            int y = iconY(i);
            if (over(i, mouseX, mouseY)) rounded(g, x - 2, y - 2, 36, 36, 10, 0xC0FFFFFF);
            rounded(g, x, y, 32, 32, 8, app.color());
            g.fill(x + 7, y + 1, x + 25, y + 2, 0x60FFFFFF); // блик
            for (int row = 0; row < 12; row++) {
                for (int col = 0; col < 12; col++) {
                    if (app.art()[row].charAt(col) == '#') {
                        g.fill(x + 4 + col * 2, y + 4 + row * 2, x + 6 + col * 2, y + 6 + row * 2, 0xFFFFFFFF);
                    }
                }
            }
            if (!docked(i) && rowStep() >= 46) g.centeredText(font, app.name(), x + 16, y + 36, 0xFFFFFFFF);
        }
        rounded(g, left + 52, top + H - 8, 56, 3, 1, 0xFFFFFFFF);
        g.pose().popMatrix();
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
            case 0 -> web("YouTube", "https://www.youtube.com");
            case 3 -> web("Браузер", "https://www.google.com");
            case 1 -> new CalculatorScreen();
            case 2 -> new NotesScreen();
            case 4 -> new MusicScreen();
            case 5 -> new SettingsScreen();
            case 6 -> new ChatScreen();
            case 7 -> new CameraScreen();
            case 8 -> new GalleryScreen();
            case 9 -> new ClockScreen();
            default -> new InfoScreen(APPS[i].name(), "Пока не готово");
        });
    }

    private Screen web(String name, String url) {
        // без MCEF класс браузера не создаётся, и мод не падает
        if (!FabricLoader.getInstance().isModLoaded("mcef-modern")) {
            return new InfoScreen(name, "Установите MCEF Modern");
        }
        return new BrowserScreen(name, url);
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
