package com.reinoguri.livida.block;

import com.mojang.serialization.MapCodec;
import com.reinoguri.livida.cor.FebreCores;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bonita e perigosa: quem passa por cima respira os esporos que roubam a cor. */
public class FlorFantasmaBlock extends BushBlock {
    private static final VoxelShape FORMA = box(5.0D, 0.0D, 5.0D, 11.0D, 12.0D, 11.0D);

    public FlorFantasmaBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return simpleCodec(FlorFantasmaBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
        Vec3 desvio = estado.getOffset(level, pos);
        return FORMA.move(desvio.x, desvio.y, desvio.z);
    }

    @Override
    protected void entityInside(BlockState estado, Level level, BlockPos pos, Entity entidade) {
        if (level instanceof ServerLevel server && entidade instanceof ServerPlayer jogador
                && server.random.nextInt(60) == 0) {
            server.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                    40, 0.5D, 0.5D, 0.5D, 0.02D);
            FebreCores.tentarInfectar(jogador, 0.35F);
        }
    }

    @Override
    public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(),
                    pos.getY() + 0.7D, pos.getZ() + random.nextDouble(), 0.0D, 0.02D, 0.0D);
        }
    }
}
