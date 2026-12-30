package com.reinoguri.livida.entity;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.LividaConfig;
import com.reinoguri.livida.registry.ModEntities;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Coloca as criaturas da mata perto dos jogadores, poucas de cada vez. */
@EventBusSubscriber(modid = Livida.MODID)
public final class Povoamento {
    private static final int INTERVALO = 400;

    /** Ate `limite` criaturas do tipo dentro de `raio` blocos do ponto sorteado. */
    private record Regra(Supplier<? extends EntityType<? extends Mob>> tipo, float chance, double raio, int limite) {
    }

    private static final List<Regra> REGRAS = List.of(
            new Regra(ModEntities.TRACA, 0.45F, 48.0D, 2),
            new Regra(ModEntities.OCO, 0.35F, 56.0D, 2),
            new Regra(ModEntities.CERVO, 0.35F, 72.0D, 2));

    @SubscribeEvent
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Livida.MATA
                || level.getGameTime() % INTERVALO != 0
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        double frequencia = LividaConfig.FREQUENCIA.get();
        boolean pacifico = level.getDifficulty() == Difficulty.PEACEFUL;
        for (ServerPlayer jogador : level.players()) {
            if (jogador.isSpectator()) {
                continue;
            }
            for (Regra regra : REGRAS) {
                boolean manso = regra.tipo().get() == ModEntities.CERVO.get();
                if ((manso || !pacifico) && level.random.nextFloat() < regra.chance() * frequencia) {
                    tentar(level, jogador, regra);
                }
            }
        }
    }

    private static void tentar(ServerLevel level, ServerPlayer jogador, Regra regra) {
        EntityType<? extends Mob> tipo = regra.tipo().get();
        for (int i = 0; i < 16; i++) {
            double angulo = level.random.nextDouble() * Math.PI * 2.0D;
            double distancia = 20.0D + level.random.nextDouble() * 24.0D;
            BlockPos coluna = BlockPos.containing(jogador.getX() + Math.cos(angulo) * distancia, jogador.getY(),
                    jogador.getZ() + Math.sin(angulo) * distancia);
            if (!level.isPositionEntityTicking(coluna)) {
                continue;
            }
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, coluna);
            BlockPos chao = pos.below();
            if (!level.getFluidState(chao).isEmpty()
                    || !level.getBlockState(chao).isFaceSturdy(level, chao, Direction.UP)
                    || !level.noCollision(tipo.getSpawnAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) {
                continue;
            }
            if (level.getEntities(tipo, new AABB(pos).inflate(regra.raio(), 40.0D, regra.raio()), Entity::isAlive)
                    .size() < regra.limite()) {
                tipo.spawn(level, pos, MobSpawnType.EVENT);
            }
            return;
        }
    }

    private Povoamento() {
    }
}
