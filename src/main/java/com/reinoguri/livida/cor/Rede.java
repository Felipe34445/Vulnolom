package com.reinoguri.livida.cor;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Rede {
    public static void registrar(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registro = event.registrar("1");
        registro.playToClient(CorPayload.TIPO, CorPayload.CODEC,
                (pacote, contexto) -> EstadoCliente.receber(pacote));
    }

    public static void avisar(ServerPlayer jogador, Palidez estado) {
        PacketDistributor.sendToPlayer(jogador, new CorPayload(estado.infectado, estado.cor));
    }

    private Rede() {
    }
}
