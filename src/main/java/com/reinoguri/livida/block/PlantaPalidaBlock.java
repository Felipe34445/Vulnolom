package com.reinoguri.livida.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Capim sem cor que cobre o chao da mata. */
public class PlantaPalidaBlock extends BushBlock {
    private static final VoxelShape FORMA = box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public PlantaPalidaBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return simpleCodec(PlantaPalidaBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
        Vec3 desvio = estado.getOffset(level, pos);
        return FORMA.move(desvio.x, desvio.y, desvio.z);
    }
}
