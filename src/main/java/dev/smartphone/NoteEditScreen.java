package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class NoteEditScreen extends BaseScreen {
    private final Path file;
    private String text = "";
    private boolean readOnly;
    private boolean deleted;
    private boolean confirm;
    private Button delete;

    NoteEditScreen(Path file) {
        super("Заметка");
        this.file = file;
        try {
            if (Files.exists(file)) text = Files.readString(file);
        } catch (IOException e) {
            readOnly = true; // не перезаписываем то, что не смогли прочитать
        }
    }

    @Override
    protected void init() {
        super.init();
        MultiLineEditBox box = MultiLineEditBox.builder()
                .setX(left + 8).setY(top + 38)
                .build(font, W - 16, 128, Component.literal("Заметка"));
        box.setCharacterLimit(4000);
        box.setValue(text);
        box.setValueListener(value -> text = value);
        addRenderableWidget(box);
        setInitialFocus(box);
        delete = button("Удалить", 40, 172, 80, 20, this::delete);
        backButton();
    }

    private void delete() {
        if (!confirm) {
            confirm = true;
            delete.setMessage(Component.literal("Точно?"));
            return;
        }
        try {
            Files.deleteIfExists(file);
            deleted = true;
            onClose();
        } catch (IOException e) {
            delete.setMessage(Component.literal("Ошибка"));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        if (readOnly) centered(g, "Ошибка чтения", 200 - 6, 0xFFF87171);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new NotesScreen());
    }

    @Override
    public void removed() {
        if (deleted || readOnly) return;
        try {
            if (text.isBlank()) {
                Files.deleteIfExists(file);
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, text);
            }
        } catch (IOException e) {
            System.err.println("[Smartphone] Не удалось сохранить заметку: " + e);
        }
    }
}
