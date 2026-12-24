package dev.smartphone;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Горизонтальный просмотр снимков из папки screenshots. */
final class GalleryScreen extends Screen {
    private final List<Path> files = new ArrayList<>();
    private int index;
    private DynamicTexture texture;
    private int imageWidth;
    private int imageHeight;
    private String status = "Снимков пока нет";
    private boolean loaded;
    private boolean confirm;
    private Button delete;

    GalleryScreen() {
        super(Component.literal("Галерея"));
    }

    @Override
    protected void init() {
        if (!loaded) {
            loaded = true;
            Path folder = minecraft.gameDirectory.toPath().resolve("screenshots");
            if (Files.isDirectory(folder)) {
                try (Stream<Path> stream = Files.list(folder)) {
                    stream.filter(p -> p.getFileName().toString().endsWith(".png"))
                            .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                            .forEach(files::add);
                } catch (IOException e) {
                    status = "Не удалось открыть папку";
                }
            }
            load();
        }
        int y = height - 30;
        add("‹", width / 2 - 90, y, 24, () -> turn(-1));
        delete = add("Удалить", width / 2 - 60, y, 60, this::delete);
        add("Закрыть", width / 2 + 4, y, 56, this::onClose);
        add("›", width / 2 + 66, y, 24, () -> turn(1));
        confirm = false;
    }

    private Button add(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    /** В памяти держится только один снимок. */
    private void load() {
        release();
        if (files.isEmpty()) return;
        try (InputStream in = Files.newInputStream(files.get(index))) {
            NativeImage image = NativeImage.read(in);
            imageWidth = image.getWidth();
            imageHeight = image.getHeight();
            texture = new DynamicTexture(() -> "smartphone_gallery", image);
        } catch (IOException e) {
            status = "Не удалось прочитать снимок";
        }
    }

    private void release() {
        if (texture != null) texture.close();
        texture = null;
    }

    private void turn(int step) {
        if (files.isEmpty()) return;
        index = Math.floorMod(index + step, files.size());
        confirm = false;
        delete.setMessage(Component.literal("Удалить"));
        load();
    }

    private void delete() {
        if (files.isEmpty()) return;
        if (!confirm) {
            confirm = true;
            delete.setMessage(Component.literal("Точно?"));
            return;
        }
        try {
            release();
            Files.deleteIfExists(files.get(index));
            files.remove(index);
            status = "Снимков пока нет";
            index = Math.min(index, Math.max(0, files.size() - 1));
            turn(0);
        } catch (IOException e) {
            delete.setMessage(Component.literal("Ошибка"));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        BaseScreen.rounded(g, 8, 6, width - 16, height - 12, 18, 0xFF94A3B8);
        BaseScreen.rounded(g, 10, 8, width - 20, height - 16, 16, 0xFF05070B);
        if (texture != null) {
            float scale = Math.min((width - 40f) / imageWidth, (height - 60f) / imageHeight);
            int w = (int) (imageWidth * scale);
            int h = (int) (imageHeight * scale);
            int x = (width - w) / 2;
            int y = 24 + (height - 60 - h) / 2;
            g.blit(texture.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR),
                    x, y, x + w, y + h, 0f, 1f, 0f, 1f);
            g.centeredText(font, (index + 1) + " / " + files.size(), width / 2, 12, 0xFFFFFFFF);
        } else {
            g.centeredText(font, status, width / 2, height / 2, 0xFFFFFFFF);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new PhoneScreen());
    }

    @Override
    public void removed() {
        release();
        loaded = false;
        files.clear();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
