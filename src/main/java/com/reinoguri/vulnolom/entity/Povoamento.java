package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.registry.ModEntities;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Faz as criaturas aparecerem perto dos jogadores, em pouca quantidade.
 * O sorteio comum do jogo nao serve: ou os monstros das cavernas lotam o limite
 * e elas nunca nascem, ou nascem sem parar na praia de dia.
 */
@EventBusSubscriber(modid = Vulnolom.MODID)
public final class Povoamento {
    /** De quantos em quantos ticks o sorteio acontece (30 segundos). */
    private static final int INTERVALO = 600;

    private enum Lugar {
        CHAO, MAR_OU_AREIA, SOBRE_O_MAR
    }

    /** raio: so existe uma criatura desse tipo dentro dessa distancia. */
    private record Regra(Supplier<? extends EntityType<? extends Mob>> tipo, Predicate<Holder<Biome>> bioma,
            Lugar lugar, float chance, double raio, boolean soDeNoite) {
    }

    private static final List<Regra> REGRAS = List.of(
            new Regra(ModEntities.CARANGUEJO,
                    b -> b.is(BiomeTags.IS_BEACH) || b.is(Biomes.STONY_SHORE),
                    Lugar.CHAO, 0.5F, 80.0D, false),
            new Regra(ModEntities.POLVO,
                    b -> b.is(Biomes.WARM_OCEAN) || b.is(Biomes.LUKEWARM_OCEAN) || b.is(Biomes.DEEP_LUKEWARM_OCEAN),
                    Lugar.MAR_OU_AREIA, 0.35F, 96.0D, false),
            new Regra(ModEntities.CUPIM,
                    b -> b.is(BiomeTags.IS_JUNGLE),
                    Lugar.CHAO, 0.5F, 64.0D, false),
            new Regra(ModEntities.CANDEIA,
                    b -> b.is(BiomeTags.IS_OCEAN),
                    Lugar.SOBRE_O_MAR, 0.35F, 64.0D, true));

    @SubscribeEvent
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || level.getGameTime() % INTERVALO != 0 || level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        double frequencia = VulnolomConfig.FREQUENCIA_CRIATURAS.get();
        for (ServerPlayer jogador : level.players()) {
            if (jogador.isSpectator()) {
                continue;
            }
            for (Regra regra : REGRAS) {
                if ((!regra.soDeNoite() || level.isNight())
                        && level.random.nextFloat() < regra.chance() * frequencia) {
                    tentar(level, jogador, regra);
                }
            }
        }
    }

    /** Procura um ponto entre 24 e 56 blocos do jogador e coloca uma criatura ali. */
    private static void tentar(ServerLevel level, ServerPlayer jogador, Regra regra) {
        EntityType<? extends Mob> tipo = regra.tipo().get();
        for (int i = 0; i < 24; i++) {
            double angulo = level.random.nextDouble() * Math.PI * 2.0D;
            double distancia = 24.0D + level.random.nextDouble() * 32.0D;
            BlockPos coluna = BlockPos.containing(jogador.getX() + Math.cos(angulo) * distancia, jogador.getY(),
                    jogador.getZ() + Math.sin(angulo) * distancia);
            if (!level.isPositionEntityTicking(coluna)) {
                continue;
            }
            BlockPos pos = ponto(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, coluna),
                    regra.lugar());
            if (pos == null || !regra.bioma().test(level.getBiome(pos))
                    || !level.noCollision(tipo.getSpawnAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) {
                continue;
            }
            if (level.getEntities(tipo, new AABB(pos).inflate(regra.raio(), 48.0D, regra.raio()), Entity::isAlive)
                    .isEmpty()) {
                tipo.spawn(level, pos, MobSpawnType.EVENT);
                return;
            }
        }
    }

    /** topo: primeiro espaco livre acima do chao ou da agua. Devolve null se o lugar nao serve. */
    private static BlockPos ponto(ServerLevel level, BlockPos topo, Lugar lugar) {
        BlockPos abaixo = topo.below();
        boolean mar = level.getFluidState(abaixo).is(FluidTags.WATER);
        boolean livre = level.getFluidState(topo).isEmpty();
        boolean firme = livre && !mar && level.getBlockState(abaixo).isFaceSturdy(level, abaixo, Direction.UP);
        return switch (lugar) {
            case CHAO -> firme ? topo : null;
            case MAR_OU_AREIA -> mar ? topo.below(2) : firme ? topo : null;
            case SOBRE_O_MAR -> mar && livre ? topo.above(2) : null;
        };
    }

    private Povoamento() {
    }
}
