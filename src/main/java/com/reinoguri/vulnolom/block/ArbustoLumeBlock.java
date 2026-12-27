package com.reinoguri.vulnolom.block;

import com.mojang.serialization.MapCodec;
import com.reinoguri.vulnolom.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Arbusto de Belamavia cuja fruta brilha quando madura. */
public class ArbustoLumeBlock extends BushBlock {
    public static final MapCodec<ArbustoLumeBlock> CODEC = simpleCodec(ArbustoLumeBlock::new);
    public static final IntegerProperty IDADE = BlockStateProperties.AGE_2;

    public ArbustoLumeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(IDADE, 0));
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(IDADE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(IDADE) < 2;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(IDADE) < 2 && random.nextInt(6) == 0) {
            level.setBlock(pos, state.setValue(IDADE, state.getValue(IDADE) + 1), 2);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (state.getValue(IDADE) < 2) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            popResource(level, pos, new ItemStack(ModItems.FRUTA_LUME.get(), 1 + level.random.nextInt(2)));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, state.setValue(IDADE, 0), 2);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
