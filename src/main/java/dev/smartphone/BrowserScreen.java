package dev.smartphone;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Телефон, повёрнутый горизонтально, с настоящим браузером на весь экран. */
final class BrowserScreen extends Screen {
    private final String startUrl;
    private final MCEFApi.Initialization loading;
    private MCEFBrowser browser;
    private EditBox address;
    private int webX, webY, webW, webH;
    private boolean webFocused;
    private String error;

    BrowserScreen(String name, String url) {
        super(Component.literal(name));
        this.startUrl = url;
        this.loading = MCEFApi.initialize(); // при первом запуске скачивает Chromium
    }

    @Override
    protected void init() {
        webW = Math.min(width - 28, (height - 56) * 2);
        webH = height - 56;
        webX = (width - webW) / 2;
        webY = 40;
        webFocused = false;

        add("‹", webX, 18, () -> { if (browser != null) browser.getCefBrowser().goBack(); });
        add("›", webX + 20, 18, () -> { if (browser != null) browser.getCefBrowser().goForward(); });
        add("↻", webX + 40, 18, () -> { if (browser != null) browser.getCefBrowser().reload(); });

        String old = address == null ? startUrl : address.getValue();
        address = new EditBox(font, webX + 62, 18, webW - 84, 18, Component.literal("Адрес"));
        address.setMaxLength(2000);
        address.setValue(old);
        addRenderableWidget(address);
        add("×", webX + webW - 18, 18, this::onClose);
        resizeBrowser();
    }

    private void add(String label, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, 18, 18).build());
    }

    private void resizeBrowser() {
        if (browser == null) return;
        double scale = minecraft.getWindow().getGuiScale();
        browser.resize((int) (webW * scale), (int) (webH * scale));
    }

    private void createBrowser() {
        if (browser != null || error != null || !loading.isDone()) return;
        try {
            browser = loading.getFuture().join().createBrowser(startUrl, false);
            resizeBrowser();
        } catch (RuntimeException e) {
            error = "Не удалось запустить браузер";
            System.err.println("[Smartphone] " + e);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        createBrowser();
        BaseScreen.rounded(g, webX - 12, 8, webW + 24, webY + webH, 18, 0xFF94A3B8);
        BaseScreen.rounded(g, webX - 10, 10, webW + 20, webY + webH - 4, 16, 0xFF05070B);
        g.fill(webX, webY, webX + webW, webY + webH, 0xFF111827);

        GpuTextureView view = browser == null ? null : browser.getTextureView();
        if (view != null) {
            g.blit(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR),
                    webX, webY, webX + webW, webY + webH, 0f, 1f, 0f, 1f);
        } else {
            String status = error;
            if (status == null) {
                float percent = loading.getPercentage();
                status = "Загрузка браузера..." + (percent >= 0 && !loading.isDone() ? " " + (int) percent + "%" : "");
            }
            g.centeredText(font, status, width / 2, webY + webH / 2, 0xFFFFFFFF);
        }

        if (browser != null && !address.isFocused()) {
            String url = browser.getCefBrowser().getURL();
            if (url != null && !url.equals(address.getValue())) {
                address.setValue(url);
                address.moveCursorToStart(false);
            }
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private boolean overWeb(double x, double y) {
        return x >= webX && x < webX + webW && y >= webY && y < webY + webH;
    }

    private int pageX(double x) {
        return (int) ((x - webX) * minecraft.getWindow().getGuiScale());
    }

    private int pageY(double y) {
        return (int) ((y - webY) * minecraft.getWindow().getGuiScale());
    }

    private MouseButtonEvent toPage(MouseButtonEvent e) {
        return new MouseButtonEvent(pageX(e.x()), pageY(e.y()), e.buttonInfo());
    }

    /** Клавиатура достаётся либо странице, либо элементам экрана. */
    private void focusWeb(boolean focus) {
        webFocused = focus;
        if (browser != null) browser.setFocus(focus);
        if (focus) {
            setFocused(null);
            minecraft.textInputManager().startTextInput(this);
        } else {
            minecraft.textInputManager().stopTextInput(this);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (browser != null && overWeb(event.x(), event.y())) {
            focusWeb(true);
            browser.onMouseClicked(toPage(event), doubleClick);
            return true;
        }
        if (webFocused) focusWeb(false);
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (browser != null && webFocused) browser.onMouseReleased(toPage(event));
        return super.mouseReleased(event);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null && overWeb(x, y)) browser.onMouseMoved(pageX(x), pageY(y));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (browser == null || !overWeb(x, y)) return super.mouseScrolled(x, y, scrollX, scrollY);
        browser.onMouseScrolled(pageX(x), pageY(y), scrollY);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (webFocused && browser != null) {
            browser.onKeyPressed(event);
            return true;
        }
        if (address.isFocused() && event.key() == InputConstants.KEY_RETURN) {
            open(address.getValue());
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (webFocused && browser != null) {
            browser.onKeyReleased(event);
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (webFocused && browser != null) {
            browser.onCharTyped(event);
            return true;
        }
        return super.charTyped(event);
    }

    /** Адрес открывается как есть, всё остальное ищется в Google. */
    private void open(String input) {
        String text = input.strip();
        if (browser == null || text.isEmpty()) return;
        String url;
        if (text.contains("://")) url = text;
        else if (text.contains(".") && !text.contains(" ")) url = "https://" + text;
        else url = "https://www.google.com/search?q=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
        address.setValue(url);
        browser.getCefBrowser().loadURL(url);
        focusWeb(true);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new PhoneScreen());
    }

    @Override
    public void removed() {
        minecraft.textInputManager().stopTextInput(this);
        if (browser != null) {
            browser.close(); // закрываем, чтобы звук не играл в фоне
            browser = null;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
