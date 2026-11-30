package com.batuwarna;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Item batu: klik kanan menjalankan satu kekuatan. Batu tidak habis dipakai. */
public class BatuItem extends Item {
    @FunctionalInterface
    public interface Aksi {
        /** @return true jika kekuatan berhasil dipakai */
        boolean jalankan(ServerLevel level, ServerPlayer player);
    }

    private final Aksi aksi;
    private final int jeda;
    private final String tooltip;

    public BatuItem(Properties properti, Aksi aksi, int jeda, String tooltip) {
        super(properti);
        this.aksi = aksi;
        this.jeda = jeda;
        this.tooltip = tooltip;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (!aksi.jalankan(serverLevel, serverPlayer)) {
                return InteractionResult.FAIL;
            }
            if (jeda > 0) {
                player.getCooldowns().addCooldown(stack, jeda);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> baris, TooltipFlag flag) {
        baris.accept(Component.translatable(tooltip).withStyle(ChatFormatting.GRAY));
    }
}
