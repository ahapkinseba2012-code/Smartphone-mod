package dev.smartphone;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public final class SmartphoneClient implements ClientModInitializer {
    static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.smartphone.open", InputConstants.KEY_P, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(Camera::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Clock::tick);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new PhoneScreen(true));
                }
            }
        });
    }
}
