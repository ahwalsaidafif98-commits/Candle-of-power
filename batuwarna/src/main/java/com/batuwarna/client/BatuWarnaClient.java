package com.batuwarna.client;

import com.batuwarna.enchant.PilihEnchant;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;

public class BatuWarnaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, lebar, tinggi) -> {
            // panel hanya muncul kalau server juga memasang mod ini
            if (screen instanceof AnvilScreen anvil && ClientPlayNetworking.canSend(PilihEnchant.TYPE)) {
                PanelEnchant panel = new PanelEnchant(client, anvil);
                panel.gambar();
                ScreenEvents.afterTick(screen).register(s -> panel.tick());
            }
        });
    }
}
