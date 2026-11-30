package com.batuwarna;

import com.batuwarna.enchant.AnvilEnchant;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;

public class BatuWarnaMod implements ModInitializer {
    public static final String MOD_ID = "batuwarna";
    private static final List<Item> SEMUA_BATU = new ArrayList<>();

    @Override
    public void onInitialize() {
        // Angka terakhir = jeda pemakaian dalam tick (20 tick = 1 detik, 0 = tanpa jeda)
        daftar("batu_merah", Kekuatan::bolaApi, 10);
        daftar("batu_putih", Kekuatan::melesat, 0);
        daftar("batu_biru", Kekuatan::bekukan, 160);
        daftar("batu_hijau", Kekuatan::sembuhkan, 300);
        daftar("batu_kuning", Kekuatan::petir, 60);
        daftar("batu_ungu", Kekuatan::teleport, 40);
        daftar("batu_hitam", Kekuatan::tarik, 100);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(tab -> SEMUA_BATU.forEach(tab::accept));

        AnvilEnchant.daftar();
    }

    private static void daftar(String nama, BatuItem.Aksi aksi, int jeda) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, nama));
        Item.Properties properti = new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE);
        Item item = new BatuItem(properti, aksi, jeda, "tooltip." + MOD_ID + "." + nama);
        Registry.register(BuiltInRegistries.ITEM, key, item);
        SEMUA_BATU.add(item);
    }
}
