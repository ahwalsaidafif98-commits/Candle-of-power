package com.easyenchant.client;

import com.easyenchant.AnvilEnchant;
import com.easyenchant.PilihEnchant;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Daftar enchantment di sebelah kiri layar anvil. Klik nama, lalu klik level. */
public class PanelEnchant {
    private static final int LEBAR = 120;
    private static final int TINGGI_BARIS = 20;
    private static final int PER_HALAMAN = 6;

    private final Minecraft client;
    private final AnvilScreen screen;
    private final List<AbstractWidget> tombolSaya = new ArrayList<>();

    private ItemStack itemTerakhir = ItemStack.EMPTY;
    private int xpTerakhir = -1;
    private Holder.Reference<Enchantment> dipilih;
    private int halaman;
    private boolean perluGambar;

    public PanelEnchant(Minecraft client, AnvilScreen screen) {
        this.client = client;
        this.screen = screen;
    }

    public void tick() {
        if (client.player == null) {
            return;
        }
        ItemStack sekarang = screen.getMenu().getSlot(0).getItem();
        if (!ItemStack.matches(sekarang, itemTerakhir)) {
            dipilih = null;
            if (sekarang.getItem() != itemTerakhir.getItem()) {
                halaman = 0; // item lain: mulai lagi dari nomor 1
            }
            perluGambar = true;
        }
        if (client.player.experienceLevel != xpTerakhir) {
            perluGambar = true;
        }
        if (perluGambar) {
            gambar();
        }
    }

    public void gambar() {
        if (client.player == null || client.level == null) {
            return;
        }
        perluGambar = false;
        itemTerakhir = screen.getMenu().getSlot(0).getItem().copy();
        xpTerakhir = client.player.experienceLevel;

        Screens.getButtons(screen).removeAll(tombolSaya);
        tombolSaya.clear();

        // layar anvil berukuran 176 x 166, panel diletakkan di sebelah kirinya
        int x = Math.max(2, (screen.width - 176) / 2 - LEBAR - 4);
        int y = (screen.height - 166) / 2;

        if (itemTerakhir.isEmpty()) {
            tombol(Component.translatable("gui.easyenchant.taruh_item"), x, y, LEBAR, false, () -> { });
        } else if (dipilih == null) {
            gambarDaftar(x, y);
        } else {
            gambarLevel(x, y);
        }
    }

    private void gambarDaftar(int x, int y) {
        List<Holder.Reference<Enchantment>> cocok = client.level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .listElements()
                .filter(e -> AnvilEnchant.cocok(itemTerakhir, e))
                .sorted(Comparator
                        .comparingInt((Holder.Reference<Enchantment> e) ->
                                AnvilEnchant.urutan(e.key().identifier()))
                        .thenComparing(e -> e.value().description().getString()))
                .toList();

        if (cocok.isEmpty()) {
            tombol(Component.translatable("gui.easyenchant.tidak_ada"), x, y, LEBAR, false, () -> { });
            return;
        }

        int jumlahHalaman = (cocok.size() + PER_HALAMAN - 1) / PER_HALAMAN;
        halaman = Math.min(halaman, jumlahHalaman - 1);
        int awal = halaman * PER_HALAMAN;
        int akhir = Math.min(awal + PER_HALAMAN, cocok.size());

        for (int i = awal; i < akhir; i++) {
            Holder.Reference<Enchantment> enchant = cocok.get(i);
            // nomor tidak berubah: yang sudah maksimal diberi centang, yang bentrok diberi silang
            int max = enchant.value().getMaxLevel();
            boolean bisa = AnvilEnchant.boleh(itemTerakhir, enchant, max);
            boolean selesai = EnchantmentHelper.getEnchantmentsForCrafting(itemTerakhir).getLevel(enchant) >= max;
            Component teks = Component.literal((i + 1) + ". ")
                    .append(enchant.value().description())
                    .append(selesai ? " \u2714" : bisa ? "" : " \u2716");
            tombol(teks, x, y + (i - awal) * TINGGI_BARIS, LEBAR, bisa, () -> {
                dipilih = enchant;
                perluGambar = true;
            });
        }

        if (jumlahHalaman > 1) {
            int bawah = y + PER_HALAMAN * TINGGI_BARIS + 4;
            tombol(Component.literal("<"), x, bawah, 30, halaman > 0, () -> {
                halaman--;
                perluGambar = true;
            });
            tombol(Component.literal((halaman + 1) + "/" + jumlahHalaman), x + 32, bawah, LEBAR - 64,
                    false, () -> { });
            tombol(Component.literal(">"), x + LEBAR - 30, bawah, 30, halaman < jumlahHalaman - 1, () -> {
                halaman++;
                perluGambar = true;
            });
        }
    }

    private void gambarLevel(int x, int y) {
        Holder.Reference<Enchantment> enchant = dipilih;
        tombol(Component.translatable("gui.easyenchant.kembali"), x, y, LEBAR, true, () -> {
            dipilih = null;
            perluGambar = true;
        });

        boolean kreatif = client.player.getAbilities().instabuild;
        int baris = 1;
        for (int level = 1; level <= enchant.value().getMaxLevel(); level++) {
            if (!AnvilEnchant.boleh(itemTerakhir, enchant, level)) {
                continue;
            }
            int pilihan = level;
            int biaya = AnvilEnchant.biaya(level);
            Component teks = Enchantment.getFullname(enchant, level).copy()
                    .append(kreatif || biaya == 0 ? "" : " (" + biaya + " XP)");
            boolean cukup = kreatif || client.player.experienceLevel >= biaya;
            tombol(teks, x, y + baris * TINGGI_BARIS, LEBAR, cukup, () -> ClientPlayNetworking.send(
                    new PilihEnchant(enchant.key().identifier(), pilihan)));
            baris++;
        }
    }

    private void tombol(Component teks, int x, int y, int lebar, boolean aktif, Runnable aksi) {
        Button tombol = Button.builder(teks, b -> aksi.run()).bounds(x, y, lebar, 18).build();
        tombol.active = aktif;
        tombolSaya.add(tombol);
        Screens.getButtons(screen).add(tombol);
    }
}
