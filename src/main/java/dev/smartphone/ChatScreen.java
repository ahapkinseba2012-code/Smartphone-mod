package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class ChatScreen extends BaseScreen {
    private static long lastSent;
    private List<String> messages = new ArrayList<>();
    private boolean failed;
    private int page;

    ChatScreen() {
        super("Чат");
    }

    @Override
    protected void init() {
        super.init();
        try {
            messages = MessageStore.load();
            failed = false;
        } catch (IOException e) {
            messages = new ArrayList<>();
            failed = true;
        }
        page = Math.min(page, pages() - 1);
    }

    private int perPage() {
        return Math.max(1, (H - 72) / 23);
    }

    private int pages() {
        return Math.max(1, (messages.size() + perPage() - 1) / perPage());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (int row = 0; row < perPage() && page * perPage() + row < messages.size(); row++) {
            String text = messages.get(page * perPage() + row);
            String shown = font.plainSubstrByWidth(text, W - 50);
            if (shown.length() < text.length()) shown += "...";
            int y = top + 36 + row * 23;
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 30 && mouseY >= y && mouseY < y + 20;
            rounded(g, left + 8, y, W - 38, 20, 8, hover ? 0xFF16A34A : 0xFF272B35);
            g.text(font, shown, left + 14, y + 6, 0xFFFFFFFF, false);
            rounded(g, left + W - 27, y, 19, 20, 6, 0xFF334155);
            g.text(font, "✎", left + W - 21, y + 6, 0xFFFFFFFF, false);
        }
        if (messages.isEmpty()) {
            centered(g, failed ? "Ошибка чтения" : "Нет заготовок", H / 2 - 4, 0xFF94A3B8);
        }
        if (pages() > 1) {
            g.text(font, "‹   " + (page + 1) + "/" + pages() + "   ›", left + 14, top + H - 26, 0xFF38BDF8, false);
        }
        if (!failed) {
            rounded(g, left + W - 34, top + H - 34, 24, 24, 12, 0xFF22C55E);
            g.fill(left + W - 28, top + H - 23, left + W - 16, top + H - 21, 0xFFFFFFFF);
            g.fill(left + W - 23, top + H - 28, left + W - 21, top + H - 16, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int row = 0; row < perPage() && page * perPage() + row < messages.size(); row++) {
            int i = page * perPage() + row;
            if (inside(event, 8, 36 + row * 23, W - 38, 20)) {
                send(messages.get(i));
                return true;
            }
            if (inside(event, W - 27, 36 + row * 23, 19, 20)) {
                minecraft.gui.setScreen(new MessageEditScreen(messages, i));
                return true;
            }
        }
        if (!failed && inside(event, W - 34, H - 34, 24, 24)) {
            minecraft.gui.setScreen(new MessageEditScreen(messages, -1));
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

    /** Отправляет от имени игрока; пауза в секунду защищает от кика за спам. */
    private void send(String text) {
        if (minecraft.player == null || System.currentTimeMillis() - lastSent < 1000) return;
        lastSent = System.currentTimeMillis();
        minecraft.gui.setScreen(null);
        if (text.startsWith("/")) minecraft.player.connection.sendCommand(text.substring(1));
        else minecraft.player.connection.sendChat(text);
    }
}
