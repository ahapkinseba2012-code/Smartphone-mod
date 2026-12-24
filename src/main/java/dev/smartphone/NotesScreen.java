package dev.smartphone;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class NotesScreen extends BaseScreen {
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("smartphone-note.txt");
    private EditBox note;
    private String text;

    NotesScreen() {
        super("Заметки");
        try {
            text = Files.exists(file) ? Files.readString(file) : "";
        } catch (IOException e) {
            text = null; // не перезаписываем файл, который не удалось прочитать
        }
    }

    @Override
    protected void init() {
        super.init();
        note = new EditBox(font, left + 10, top + 60, W - 20, 20, Component.literal("Заметка"));
        note.setMaxLength(1000);
        note.setValue(text == null ? "" : text);
        note.setResponder(value -> { if (text != null) text = value; });
        addRenderableWidget(note);
        setInitialFocus(note);
        backButton();
    }

    @Override
    public void removed() {
        if (text == null) return;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException e) {
            System.err.println("[Smartphone] Не удалось сохранить заметку: " + e);
        }
    }
}
