package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class NotesScreen extends BaseScreen {
    private record Card(Path file, String title, String body) {}

    private final List<Card> cards = new ArrayList<>();
    private int page;
    private boolean failed;

    NotesScreen() {
        super("Заметки");
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();
        failed = false;
        try {
            for (Path file : NoteStore.list()) cards.add(read(file));
        } catch (IOException e) {
            failed = true;
        }
        page = Math.min(page, pages() - 1);
    }

    private Card read(Path file) {
        try {
            String[] parts = Files.readString(file).strip().split("\n", 2);
            String body = parts.length > 1 ? parts[1].strip().replace('\n', ' ') : "Нет текста";
            return new Card(file, cut(parts[0]), cut(body));
        } catch (IOException e) {
            return new Card(file, "Не читается", "");
        }
    }

    private String cut(String line) {
        String shortLine = font.plainSubstrByWidth(line, W - 42);
        return shortLine.length() < line.length() ? shortLine + "..." : line;
    }

    private int perPage() {
        return Math.max(1, (H - 72) / 32);
    }

    private int pages() {
        return Math.max(1, (cards.size() + perPage() - 1) / perPage());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (int row = 0; row < perPage() && page * perPage() + row < cards.size(); row++) {
            Card card = cards.get(page * perPage() + row);
            int y = top + 36 + row * 32;
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 8 && mouseY >= y && mouseY < y + 29;
            rounded(g, left + 8, y, W - 16, 29, 7, hover ? 0xFF3A3F4B : 0xFF272B35);
            rounded(g, left + 12, y + 5, 3, 19, 1, 0xFFF59E0B);
            g.text(font, card.title(), left + 20, y + 5, 0xFFFFFFFF, false);
            g.text(font, card.body(), left + 20, y + 17, 0xFF94A3B8, false);
        }
        if (cards.isEmpty()) {
            centered(g, failed ? "Ошибка чтения" : "Нет заметок", H / 2 - 4, 0xFF94A3B8);
        }
        if (pages() > 1) {
            g.text(font, "‹   " + (page + 1) + "/" + pages() + "   ›", left + 14, top + H - 26, 0xFF38BDF8, false);
        }
        rounded(g, left + W - 34, top + H - 34, 24, 24, 12, 0xFFF59E0B);
        g.fill(left + W - 28, top + H - 23, left + W - 16, top + H - 21, 0xFFFFFFFF);
        g.fill(left + W - 23, top + H - 28, left + W - 21, top + H - 16, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int row = 0; row < perPage() && page * perPage() + row < cards.size(); row++) {
            if (inside(event, 8, 36 + row * 32, W - 16, 29)) {
                minecraft.gui.setScreen(new NoteEditScreen(cards.get(page * perPage() + row).file()));
                return true;
            }
        }
        if (inside(event, W - 34, H - 34, 24, 24)) {
            minecraft.gui.setScreen(new NoteEditScreen(NoteStore.create()));
            return true;
        }
        if (inside(event, 8, H - 30, 26, 16) && page > 0) {
            page--;
            return true;
        }
        if (inside(event, 40, H - 30, 40, 16) && page < pages() - 1) {
            page++;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
