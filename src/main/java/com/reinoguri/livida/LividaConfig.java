package com.reinoguri.livida;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuracao por mundo: {@code <mundo>/serverconfig/livida-server.toml}. */
public final class LividaConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue FEBRE;
    public static final ModConfigSpec.BooleanValue CONTAGIO;
    public static final ModConfigSpec.BooleanValue MORTE;
    public static final ModConfigSpec.DoubleValue DRENO;
    public static final ModConfigSpec.DoubleValue FREQUENCIA;
    public static final ModConfigSpec.IntValue VIDA_CHEFE;

    /** Opcoes so deste computador: {@code config/livida-client.toml}. */
    public static final ModConfigSpec CLIENTE;
    public static final ModConfigSpec.BooleanValue EFEITO_TELA;

    static {
        ModConfigSpec.Builder c = new ModConfigSpec.Builder();
        EFEITO_TELA = c.comment("Deixa a tela perder a cor junto com voce. Desligue se conflitar com shaders.")
                .define("efeitoDeTela", true);
        CLIENTE = c.build();
    }

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Febre Palida").push("febre");
        FEBRE = b.comment("Liga a febre que rouba as cores.").define("febreAtiva", true);
        CONTAGIO = b.comment("Quem esta no ultimo estagio pode contagiar quem esta perto.").define("contagio", true);
        MORTE = b.comment("Se falso, a febre para no ultimo estagio e nunca mata.").define("febrePodeMatar", true);
        DRENO = b.comment("Cor perdida por segundo por quem esta doente (100 = saudavel).")
                .defineInRange("corPerdidaPorSegundo", 0.08D, 0.0D, 10.0D);
        b.pop();
        b.comment("Criaturas e chefe").push("criaturas");
        FREQUENCIA = b.comment("Quanto as criaturas aparecem. 0 desliga, 0.5 e metade, 2 e o dobro.")
                .defineInRange("frequenciaDasCriaturas", 1.0D, 0.0D, 3.0D);
        VIDA_CHEFE = b.comment("Vida maxima da Mae-Raiz.").defineInRange("vidaMaeRaiz", 1024, 100, 1024);
        b.pop();
        SPEC = b.build();
    }

    private LividaConfig() {
    }
}
