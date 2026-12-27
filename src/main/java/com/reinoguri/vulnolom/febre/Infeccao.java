package com.reinoguri.vulnolom.febre;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Estado da Febre Palida em um ser vivo. */
public class Infeccao {
    public static final int SAUDAVEL = 0;
    public static final int INCUBACAO = 1;
    public static final int ENFRAQUECIMENTO = 2;
    public static final int DECLINIO = 3;

    public static final Codec<Infeccao> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("fase").forGetter(i -> i.fase),
            Codec.INT.fieldOf("tempo").forGetter(i -> i.tempo),
            Codec.INT.fieldOf("imunidade").forGetter(i -> i.imunidade),
            Codec.INT.fieldOf("alivio").forGetter(i -> i.alivio)
    ).apply(instance, Infeccao::new));

    public int fase;
    public int tempo;
    public int imunidade;
    public int alivio;

    public Infeccao() {
    }

    public Infeccao(int fase, int tempo, int imunidade, int alivio) {
        this.fase = fase;
        this.tempo = tempo;
        this.imunidade = imunidade;
        this.alivio = alivio;
    }
}
