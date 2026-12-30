package com.reinoguri.livida.cor;

import com.reinoguri.livida.Livida;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Servidor conta ao jogador quanta cor ele ainda tem. */
public record CorPayload(boolean infectado, float cor) implements CustomPacketPayload {
    public static final Type<CorPayload> TIPO = new Type<>(Livida.id("cor"));
    public static final StreamCodec<ByteBuf, CorPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, CorPayload::infectado,
            ByteBufCodecs.FLOAT, CorPayload::cor,
            CorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TIPO;
    }
}
