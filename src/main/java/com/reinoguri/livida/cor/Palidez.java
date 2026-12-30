package com.reinoguri.livida.cor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Estado da febre de um jogador. cor vai de 100 (saudavel) a 0 (empalideceu). */
public class Palidez {
    public static final Codec<Palidez> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("infectado").forGetter(p -> p.infectado),
            Codec.FLOAT.fieldOf("cor").forGetter(p -> p.cor),
            Codec.INT.fieldOf("imunidade").forGetter(p -> p.imunidade)
    ).apply(i, Palidez::new));

    public boolean infectado;
    public float cor = 100.0F;
    /** Segundos em que nao pega a febre de novo. */
    public int imunidade;

    public Palidez() {
    }

    private Palidez(boolean infectado, float cor, int imunidade) {
        this.infectado = infectado;
        this.cor = cor;
        this.imunidade = imunidade;
    }

    /** 0 saudavel, 1 desbotando, 2 palido, 3 livido. */
    public static int estagio(boolean infectado, float cor) {
        if (!infectado) {
            return 0;
        }
        return cor > 66.0F ? 1 : cor > 33.0F ? 2 : 3;
    }

    public int estagio() {
        return estagio(infectado, cor);
    }
}
