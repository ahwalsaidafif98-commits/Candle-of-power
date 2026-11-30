package com.batuwarna.enchant;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Aturan enchant lewat anvil. Semua pemeriksaan dilakukan di server. */
public final class AnvilEnchant {
    /** Biaya XP: jumlah ini dikali level enchantment. Isi 0 kalau mau gratis. */
    public static final int XP_PER_LEVEL = 2;

    private AnvilEnchant() {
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
        if (item.isEmpty() || item.getCount() != 1) {
            return false;
        }
        if (level < 1 || level > enchant.value().getMaxLevel() || !enchant.value().canEnchant(item)) {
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
                        Component.translatable("gui.batuwarna.xp_kurang", biaya), true);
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
