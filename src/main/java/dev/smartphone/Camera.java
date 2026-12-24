package dev.smartphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;

/** Снимок делается через несколько тиков, когда телефон уже исчез с экрана. */
final class Camera {
    private static final int HIDE_AT = 5;
    private static int ticks;
    private static boolean hidHud;

    static void shoot(int seconds) {
        ticks = seconds * 20 + HIDE_AT + 1;
        Minecraft.getInstance().gui.setScreen(null);
    }

    static void tick(Minecraft client) {
        if (ticks == 0) return;
        ticks--;
        // открыли меню или вышли из мира: отменяем
        if (client.player == null || client.gui.screen() != null) {
            ticks = 0;
            restoreHud(client);
            return;
        }
        if (ticks > HIDE_AT && ticks % 20 == 0) {
            client.gui.hud.setOverlayMessage(Component.literal("Снимок через " + ticks / 20 + "..."), false);
        }
        if (ticks == HIDE_AT && !client.gui.hud.isHidden()) {
            client.gui.hud.toggle();
            hidHud = true;
        }
        if (ticks == 0) {
            Screenshot.grab(client.gameDirectory, client.gameRenderer.mainRenderTarget(),
                    message -> client.execute(() -> client.gui.hud.getChat().addClientSystemMessage(message)));
            restoreHud(client);
        }
    }

    private static void restoreHud(Minecraft client) {
        if (hidHud) {
            if (client.gui.hud.isHidden()) client.gui.hud.toggle();
            hidHud = false;
        }
    }
}
