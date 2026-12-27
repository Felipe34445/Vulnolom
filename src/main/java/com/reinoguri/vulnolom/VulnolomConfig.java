package com.reinoguri.vulnolom;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuração por mundo: {@code <mundo>/serverconfig/vulnolom-server.toml}. */
public final class VulnolomConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue INCUBACAO;
    public static final ModConfigSpec.IntValue ENFRAQUECIMENTO;
    public static final ModConfigSpec.IntValue DECLINIO;
    public static final ModConfigSpec.DoubleValue CHANCE_AEREA;
    public static final ModConfigSpec.DoubleValue RAIO_CONTAGIO;
    public static final ModConfigSpec.DoubleValue CHANCE_COMIDA;
    public static final ModConfigSpec.DoubleValue CHANCE_RECIPIENTE;
    public static final ModConfigSpec.BooleanValue MORTE;
    public static final ModConfigSpec.BooleanValue CURA;
    public static final ModConfigSpec.BooleanValue ANIMAIS;
    public static final ModConfigSpec.BooleanValue CADAVERES;
    public static final ModConfigSpec.IntValue DIAS_DECOMPOSICAO;
    public static final ModConfigSpec.IntValue VIDA_CHEFE;
    public static final ModConfigSpec.BooleanValue CUPIM_ROI;
    public static final ModConfigSpec.DoubleValue FREQUENCIA_CRIATURAS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Febre Palida").push("febre");
        INCUBACAO = b.comment("Duracao da incubacao (silenciosa) em ticks. 24000 = 1 dia do jogo.")
                .defineInRange("incubacaoTicks", 24000, 100, 2000000);
        ENFRAQUECIMENTO = b.comment("Duracao do enfraquecimento em ticks.")
                .defineInRange("enfraquecimentoTicks", 24000, 100, 2000000);
        DECLINIO = b.comment("Duracao do declinio em ticks.")
                .defineInRange("declinioTicks", 24000, 100, 2000000);
        CHANCE_AEREA = b.comment("Chance por segundo de transmitir pelo ar a quem estiver perto.")
                .defineInRange("chanceAereaPorSegundo", 0.004D, 0.0D, 1.0D);
        RAIO_CONTAGIO = b.comment("Raio de contagio em blocos.")
                .defineInRange("raioContagio", 6.0D, 1.0D, 32.0D);
        CHANCE_COMIDA = b.comment("Chance de contrair ao comer alimento de procedencia desconhecida.")
                .defineInRange("chanceComidaContaminada", 0.25D, 0.0D, 1.0D);
        CHANCE_RECIPIENTE = b.comment("Chance de contrair ao abrir um recipiente abandonado em Vulnolom.")
                .defineInRange("chanceRecipienteAbandonado", 0.10D, 0.0D, 1.0D);
        MORTE = b.comment("Se falso, a febre para no declinio e nunca mata (bom para RP).")
                .define("febrePodeMatar", true);
        CURA = b.comment("Se falso, o Elixir das Quatro Filhas nao cura.")
                .define("curaHabilitada", true);
        ANIMAIS = b.comment("Se verdadeiro, animais de sangue quente tambem pegam a febre. Cuidado com fazendas.")
                .define("animaisAdoecem", false);
        CADAVERES = b.comment("Jogadores mortos pela febre deixam um cadaver que se decompoe.")
                .define("cadaveres", true);
        DIAS_DECOMPOSICAO = b.comment("Dias do jogo ate o cadaver desaparecer.")
                .defineInRange("diasParaDecompor", 3, 1, 30);
        b.pop();
        b.comment("Criaturas").push("criaturas");
        CUPIM_ROI = b.comment("Cupins-arquivistas podem roer blocos de madeira (tambem respeita mobGriefing).")
                .define("cupimRoiBlocos", true);
        FREQUENCIA_CRIATURAS = b.comment("Quanto as criaturas aparecem. 0 desliga, 0.5 e metade, 2 e o dobro.")
                .defineInRange("frequenciaDasCriaturas", 1.0D, 0.0D, 3.0D);
        b.pop();
        b.comment("Chefe").push("chefe");
        VIDA_CHEFE = b.comment("Vida maxima da Nau Errante.").defineInRange("vidaNauErrante", 900, 100, 1024);
        b.pop();
        SPEC = b.build();
    }

    private VulnolomConfig() {
    }
}
