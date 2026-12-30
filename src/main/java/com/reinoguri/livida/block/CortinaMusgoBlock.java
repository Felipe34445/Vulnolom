package com.reinoguri.livida.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Musgo pendurado nos galhos. Cai quando perde o apoio. */
public class CortinaMusgoBlock extends Block {
    private static final VoxelShape FORMA = box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    public CortinaMusgoBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
        return FORMA;
    }

    @Override
    protected boolean canSurvive(BlockState estado, LevelReader level, BlockPos pos) {
        BlockState acima = level.getBlockState(pos.above());
        return acima.is(this) || acima.is(BlockTags.LEAVES) || acima.is(BlockTags.LOGS);
    }

    @Override
    protected BlockState updateShape(BlockState estado, Direction direcao, BlockState vizinho, LevelAccessor level,
            BlockPos pos, BlockPos posVizinho) {
        return direcao == Direction.UP && !canSurvive(estado, level, pos)
                ? Blocks.AIR.defaultBlockState() : estado;
    }
}
