package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

final class NotesScreen extends BaseScreen {
    private static final int PER_PAGE = 5;
    private int page;
    private boolean failed;
    private int pages = 1;

    NotesScreen() {
        super("Заметки");
    }

    @Override
    protected void init() {
        super.init();
        List<Path> notes;
        try {
            notes = NoteStore.list();
            failed = false;
        } catch (IOException e) {
            notes = List.of();
            failed = true;
        }
        pages = Math.max(1, (notes.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);
        for (int row = 0; row < PER_PAGE && page * PER_PAGE + row < notes.size(); row++) {
            Path file = notes.get(page * PER_PAGE + row);
            button(preview(file), 10, 38 + row * 23, W - 20, 20,
                    () -> minecraft.gui.setScreen(new NoteEditScreen(file)));
        }
        button("<", 10, 155, 24, 20, () -> turn(-1)).active = page > 0;
        button(">", W - 34, 155, 24, 20, () -> turn(1)).active = page < pages - 1;
        button("+ Новая", 40, 155, 80, 20,
                () -> minecraft.gui.setScreen(new NoteEditScreen(NoteStore.create())));
        backButton();
    }

    private String preview(Path file) {
        try {
            String line = Files.readString(file).strip().split("\n", 2)[0];
            String shortLine = font.plainSubstrByWidth(line, W - 40);
            return shortLine.length() < line.length() ? shortLine + "..." : line;
        } catch (IOException e) {
            return "(не читается)";
        }
    }

    private void turn(int step) {
        page += step;
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        centered(g, failed ? "Ошибка чтения" : (page + 1) + " / " + pages, 182, 0xFF94A3B8);
    }
}
