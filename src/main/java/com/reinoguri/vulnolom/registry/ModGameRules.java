package com.reinoguri.vulnolom.registry;

import net.minecraft.world.level.GameRules;

public final class ModGameRules {
    /** /gamerule vulnolomContagio false pausa toda nova transmissao (util entre eventos de RP). */
    public static final GameRules.Key<GameRules.BooleanValue> CONTAGIO =
            GameRules.register("vulnolomContagio", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));

    public static void init() {
        // Carrega a classe durante a construcao do mod para registrar a regra.
    }

    private ModGameRules() {
    }
}
