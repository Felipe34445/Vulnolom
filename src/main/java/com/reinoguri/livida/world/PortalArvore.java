package com.reinoguri.livida.world;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.registry.ModBlocks;
import com.reinoguri.livida.registry.ModSounds;
import java.util.Comparator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** A arvore oca que serve de porta: como nasce e para onde leva. */
public final class PortalArvore {

    /** base: onde fica o bloco de baixo do portal. frente: lado em que o oco se abre. */
    public static boolean cabe(Level level, BlockPos base) {
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-1, 0, -1), base.offset(1, 4, 1))) {
            if (!level.getBlockState(p).canBeReplaced()) {
                return false;
            }
        }
        return level.isInWorldBounds(base.above(9));
    }

    public static void crescer(ServerLevel level, BlockPos base, Direction frente) {
        BlockState tronco = ModBlocks.TRONCO.get().defaultBlockState();
        BlockState folhas = ModBlocks.FOLHAS.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);

        // copa primeiro, para o tronco ficar por cima
        BlockPos topo = base.above(6);
        for (BlockPos p : BlockPos.betweenClosed(topo.offset(-3, -2, -3), topo.offset(3, 3, 3))) {
            double dx = p.getX() - topo.getX();
            double dy = (p.getY() - topo.getY()) * 1.4D;
            double dz = p.getZ() - topo.getZ();
            if (dx * dx + dy * dy + dz * dz <= 11.0D && level.getBlockState(p).canBeReplaced()) {
                level.setBlock(p, folhas, Block.UPDATE_ALL);
            }
        }
        for (int y = 0; y <= 4; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos p = base.offset(x, y, z);
                    boolean centro = x == 0 && z == 0;
                    boolean boca = x == frente.getStepX() && z == frente.getStepZ();
                    if (y <= 1 && boca) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    } else if (y <= 1 && centro) {
                        level.setBlock(p, ModBlocks.PORTAL.get().defaultBlockState(), Block.UPDATE_ALL);
                    } else {
                        level.setBlock(p, tronco, Block.UPDATE_ALL);
                    }
                }
            }
        }
        level.setBlock(base.above(5), tronco, Block.UPDATE_ALL);
        level.setBlock(base.above(6), tronco, Block.UPDATE_ALL);
        // raizes e lampioes ao lado da boca
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            BlockPos raiz = base.relative(lado, 2);
            if (lado != frente && level.getBlockState(raiz).canBeReplaced()) {
                level.setBlock(raiz, tronco, Block.UPDATE_ALL);
            }
        }
        for (Direction lado : new Direction[] {frente.getClockWise(), frente.getCounterClockWise()}) {
            BlockPos p = base.relative(frente, 2).relative(lado);
            if (level.getBlockState(p).canBeReplaced() && level.getBlockState(p.below()).isSolid()) {
                level.setBlock(p, ModBlocks.LAMPIAO.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        level.playSound(null, base, ModSounds.PORTAL_CRESCER.get(), SoundSource.BLOCKS, 2.0F, 0.7F);
        level.sendParticles(ParticleTypes.WHITE_ASH, base.getX() + 0.5D, base.getY() + 3.0D, base.getZ() + 0.5D,
                300, 2.5D, 3.0D, 2.5D, 0.05D);
        PortaisSalvos.de(level).lembrar(base);
    }

    @Nullable
    public static DimensionTransition destino(ServerLevel origem, Entity entidade, BlockPos entrada) {
        ServerLevel destino = origem.getServer()
                .getLevel(origem.dimension() == Livida.MATA ? Level.OVERWORLD : Livida.MATA);
        if (destino == null) {
            return null;
        }
        PortaisSalvos salvos = PortaisSalvos.de(destino);
        BlockPos alvo = new BlockPos(entrada.getX(), destino.getSeaLevel(), entrada.getZ());
        BlockPos base = salvos.portais.stream()
                .filter(p -> horizontal(p, alvo) <= 64.0D * 64.0D)
                .filter(p -> {
                    destino.getChunk(p);
                    return destino.getBlockState(p).is(ModBlocks.PORTAL.get());
                })
                .min(Comparator.comparingDouble(p -> horizontal(p, alvo)))
                .orElse(null);
        if (base == null) {
            base = plantarChegada(destino, alvo);
        }
        Direction frente = Direction.SOUTH;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (destino.getBlockState(base.relative(d)).isAir()) {
                frente = d;
            }
        }
        BlockPos saida = base.relative(frente, 2);
        if (!destino.getBlockState(saida).getCollisionShape(destino, saida).isEmpty()
                || !destino.getBlockState(saida.above()).getCollisionShape(destino, saida.above()).isEmpty()) {
            saida = base.relative(frente);
        }
        Vec3 pos = new Vec3(saida.getX() + 0.5D, saida.getY(), saida.getZ() + 0.5D);
        return new DimensionTransition(destino, pos, Vec3.ZERO, frente.toYRot(), 0.0F,
                DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
    }

    private static double horizontal(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    /** Escolhe o chao e faz nascer a arvore de volta. Sobre a agua, cria um estrado. */
    private static BlockPos plantarChegada(ServerLevel level, BlockPos alvo) {
        level.getChunk(alvo);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, alvo.getX(), alvo.getZ());
        y = Math.max(level.getMinBuildHeight() + 5, Math.min(y, level.getMaxBuildHeight() - 16));
        BlockPos base = new BlockPos(alvo.getX(), y, alvo.getZ());
        BlockState chao = level.getBlockState(base.below());
        boolean instavel = !chao.getFluidState().isEmpty() || !chao.isSolid();
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-3, -1, -3), base.offset(3, -1, 3))) {
            if (instavel || level.getBlockState(p).canBeReplaced()) {
                level.setBlock(p, ModBlocks.TABUAS.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 4, 3))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        crescer(level, base, Direction.SOUTH);
        return base;
    }

    private PortalArvore() {
    }
}
