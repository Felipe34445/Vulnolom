package com.reinoguri.livida.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Calor que segura a febre; na luta contra a Mae-Raiz, e o unico abrigo da Florada. */
public class BraseiroBlock extends Block {
    public static final BooleanProperty ACESO = BlockStateProperties.LIT;
    private static final VoxelShape FORMA = box(1.0D, 0.0D, 1.0D, 15.0D, 12.0D, 15.0D);

    public BraseiroBlock(Properties propriedades) {
        super(propriedades);
        registerDefaultState(stateDefinition.any().setValue(ACESO, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACESO);
    }

    @Override
    protected VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState estado, Level level, BlockPos pos, Player jogador,
            BlockHitResult hit) {
        if (estado.getValue(ACESO)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, estado.setValue(ACESO, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource random) {
        if (!estado.getValue(ACESO)) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.3D + random.nextDouble() * 0.4D,
                    pos.getY() + 0.8D, pos.getZ() + 0.3D + random.nextDouble() * 0.4D, 0.0D, 0.015D, 0.0D);
        }
        if (random.nextInt(20) == 0) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7F, 1.0F, false);
        }
    }
}
