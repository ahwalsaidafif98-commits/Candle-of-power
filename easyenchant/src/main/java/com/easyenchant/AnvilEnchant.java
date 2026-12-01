package com.easyenchant;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;

/** Aturan enchant lewat anvil. Semua pemeriksaan dilakukan di server. */
public final class AnvilEnchant {
    /** Biaya XP: jumlah ini dikali level enchantment. Isi 0 kalau mau gratis. */
    public static final int XP_PER_LEVEL = 0;

    /** Urutan tetap di daftar: kekuatan utama dulu, pelengkap, lalu Unbreaking dan Mending. */
    private static final List<String> URUTAN = List.of(
            "protection", "fire_protection", "blast_protection", "projectile_protection",
            "sharpness", "smite", "bane_of_arthropods", "density", "breach", "impaling", "power",
            "efficiency", "fortune", "silk_touch",
            "looting", "fire_aspect", "knockback", "sweeping_edge", "wind_burst", "lunge",
            "punch", "flame", "infinity", "multishot", "piercing", "quick_charge",
            "loyalty", "channeling", "riptide", "luck_of_the_sea", "lure",
            "respiration", "aqua_affinity", "thorns", "feather_falling", "depth_strider",
            "frost_walker", "soul_speed", "swift_sneak",
            "unbreaking", "mending");

    private AnvilEnchant() {
    }

    /** Posisi enchantment dalam urutan. Enchantment dari mod lain ditaruh paling akhir. */
    public static int urutan(Identifier id) {
        int posisi = id.getNamespace().equals("minecraft") ? URUTAN.indexOf(id.getPath()) : -1;
        return posisi < 0 ? URUTAN.size() : posisi;
    }

    /** Cocok untuk jenis item ini? Kutukan (curse) sengaja tidak disediakan. */
    public static boolean cocok(ItemStack item, Holder<Enchantment> enchant) {
        return !item.isEmpty() && item.getCount() == 1
                && !enchant.is(Enchantments.BINDING_CURSE)
                && !enchant.is(Enchantments.VANISHING_CURSE)
                && enchant.value().canEnchant(item);
    }

    public static void daftar() {
        PayloadTypeRegistry.playC2S().register(PilihEnchant.TYPE, PilihEnchant.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PilihEnchant.TYPE,
                (pesan, context) -> pasang(context.player(), pesan));
    }

    public static int biaya(int level) {
        return level * XP_PER_LEVEL;
    }

    /** Apakah enchantment ini boleh dipasang pada item di level tersebut? */
    public static boolean boleh(ItemStack item, Holder<Enchantment> enchant, int level) {
        if (!cocok(item, enchant) || level < 1 || level > enchant.value().getMaxLevel()) {
            return false;
        }
        var sudahAda = EnchantmentHelper.getEnchantmentsForCrafting(item);
        if (sudahAda.getLevel(enchant) >= level) {
            return false;
        }
        for (Holder<Enchantment> lain : sudahAda.keySet()) {
            // contoh: Sharpness dan Smite tidak bisa digabung
            if (!lain.equals(enchant) && !Enchantment.areCompatible(enchant, lain)) {
                return false;
            }
        }
        return true;
    }

    private static void pasang(ServerPlayer player, PilihEnchant pesan) {
        if (!(player.containerMenu instanceof AnvilMenu menu) || !menu.stillValid(player)) {
            return;
        }
        var registry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var enchant = registry.get(pesan.enchantment()).orElse(null);
        Slot slot = menu.getSlot(0);
        if (enchant == null || !boleh(slot.getItem(), enchant, pesan.level())) {
            return;
        }

        if (!player.getAbilities().instabuild) {
            int biaya = biaya(pesan.level());
            if (player.experienceLevel < biaya) {
                player.displayClientMessage(
                        Component.translatable("gui.easyenchant.xp_kurang", biaya), true);
                return;
            }
            player.giveExperienceLevels(-biaya);
        }

        ItemStack hasil = slot.getItem().copy();
        hasil.enchant(enchant, pesan.level());
        slot.set(hasil);
        menu.broadcastChanges();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
