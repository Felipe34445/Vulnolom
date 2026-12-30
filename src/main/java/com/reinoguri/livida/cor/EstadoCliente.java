package com.reinoguri.livida.cor;

/** Copia, no computador do jogador, do que o servidor informou. */
public final class EstadoCliente {
    public static volatile boolean infectado;
    public static volatile float cor = 100.0F;

    static void receber(CorPayload pacote) {
        infectado = pacote.infectado();
        cor = pacote.cor();
    }

    private EstadoCliente() {
    }
}
