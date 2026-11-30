package com.batuwarna.enchant;

import com.batuwarna.BatuWarnaMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Pesan dari client ke server: "pasang enchantment ini di level ini". */
public record PilihEnchant(Identifier enchantment, int level) implements CustomPacketPayload {
    public static final Type<PilihEnchant> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(BatuWarnaMod.MOD_ID, "pilih_enchant"));

    public static final StreamCodec<ByteBuf, PilihEnchant> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, PilihEnchant::enchantment,
            ByteBufCodecs.VAR_INT, PilihEnchant::level,
            PilihEnchant::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
