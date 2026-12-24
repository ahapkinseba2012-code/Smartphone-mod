package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

final class MessageEditScreen extends BaseScreen {
    private final List<String> messages;
    private final int index;
    private String text;
    private boolean failed;

    MessageEditScreen(List<String> messages, int index) {
        super(index < 0 ? "Новая" : "Изменить");
        this.messages = messages;
        this.index = index;
        this.text = index < 0 ? "" : messages.get(index);
    }

    @Override
    protected void init() {
        super.init();
        EditBox box = new EditBox(font, left + 10, top + 60, W - 20, 20, Component.literal("Сообщение"));
        box.setMaxLength(256);
        box.setValue(text);
        box.setResponder(value -> text = value);
        addRenderableWidget(box);
        setInitialFocus(box);
        button("Сохранить", 30, 95, 100, 20, this::save);
        if (index >= 0) button("Удалить", 30, 120, 100, 20, this::delete);
    }

    private void save() {
        String clean = text.strip();
        if (clean.isEmpty()) return;
        if (index < 0) messages.add(clean);
        else messages.set(index, clean);
        write();
    }

    private void delete() {
        messages.remove(index);
        write();
    }

    private void write() {
        try {
            MessageStore.save(messages);
            onClose();
        } catch (IOException e) {
            failed = true;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        if (failed) centered(g, "Не удалось сохранить", 150, 0xFFF87171);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new ChatScreen());
    }
}
