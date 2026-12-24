package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

final class MusicScreen extends BaseScreen {
    private int page = -1;

    MusicScreen() {
        super("Музыка");
    }

    private int perPage() {
        return Math.max(1, (H - 100) / 18);
    }

    private int pages() {
        return (MusicPlayer.TRACKS.length + perPage() - 1) / perPage();
    }

    @Override
    protected void init() {
        super.init();
        if (page < 0) page = Math.max(0, MusicPlayer.index) / perPage();
        page = Math.min(page, pages() - 1);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (int row = 0; row < perPage(); row++) {
            int i = page * perPage() + row;
            if (i >= MusicPlayer.TRACKS.length) break;
            int y = top + 36 + row * 18;
            boolean current = i == MusicPlayer.index;
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 8 && mouseY >= y && mouseY < y + 16;
            rounded(g, left + 8, y, W - 16, 16, 5, current ? 0xFFEC4899 : hover ? 0xFF3A3F4B : 0xFF272B35);
            g.text(font, MusicPlayer.TRACKS[i].name(), left + 16, y + 4, 0xFFFFFFFF, false);
        }
        centered(g, "‹   " + (page + 1) + "/" + pages() + "   ›", H - 58, 0xFF38BDF8);
        control(g, 30, "|◀");
        control(g, 66, MusicPlayer.playing() ? "■" : "▶");
        control(g, 102, "▶|");
    }

    private void control(GuiGraphicsExtractor g, int x, String label) {
        rounded(g, left + x, top + H - 43, 28, 28, 14, 0xFFEC4899);
        g.text(font, label, left + x + (28 - font.width(label)) / 2, top + H - 33, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int row = 0; row < perPage(); row++) {
            int i = page * perPage() + row;
            if (i < MusicPlayer.TRACKS.length && inside(event, 8, 36 + row * 18, W - 16, 16)) {
                MusicPlayer.play(i);
                return true;
            }
        }
        if (inside(event, 40, H - 62, 30, 16)) {
            page = Math.floorMod(page - 1, pages());
            return true;
        }
        if (inside(event, 90, H - 62, 30, 16)) {
            page = Math.floorMod(page + 1, pages());
            return true;
        }
        if (inside(event, 30, H - 43, 28, 28)) {
            skip(-1);
            return true;
        }
        if (inside(event, 66, H - 43, 28, 28)) {
            if (MusicPlayer.playing()) MusicPlayer.stop();
            else MusicPlayer.play(Math.max(0, MusicPlayer.index));
            return true;
        }
        if (inside(event, 102, H - 43, 28, 28)) {
            skip(1);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void skip(int step) {
        MusicPlayer.play(MusicPlayer.index < 0 ? 0 : MusicPlayer.index + step);
        page = MusicPlayer.index / perPage();
    }
}
