package com.batuwarna;

import com.batuwarna.enchant.AnvilEnchant;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
        daftar("batu_oranye", Kekuatan::roket, 40);
        daftar("batu_pink", Kekuatan::pelindung, 600);
        daftar("batu_toska", Kekuatan::penyelam, 200);
        daftar("batu_cokelat", Kekuatan::penambang, 200);
        daftar("batu_abu", Kekuatan::bayangan, 600);
        daftar("batu_lime", Kekuatan::racun, 200);
        daftar("batu_langit", Kekuatan::angin, 60);
        daftar("batu_krem", Kekuatan::kenyang, 600);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(tab -> SEMUA_BATU.forEach(tab::accept));

        // tab khusus di inventory Creative
        CreativeModeTab tabBatu = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup." + MOD_ID))
                .icon(() -> new ItemStack(SEMUA_BATU.get(0)))
                .displayItems((parameter, isi) -> SEMUA_BATU.forEach(isi::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(MOD_ID, "batu"), tabBatu);

        AnvilEnchant.daftar();
        Pembekuan.daftar();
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
