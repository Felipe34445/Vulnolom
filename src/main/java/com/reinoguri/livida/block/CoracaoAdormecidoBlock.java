package com.reinoguri.livida.block;

import com.reinoguri.livida.entity.MaeRaiz;
import com.reinoguri.livida.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** O altar do santuario. Uma Brasa do Despertar acorda a Mae-Raiz. */
public class CoracaoAdormecidoBlock extends Block {
    private static final VoxelShape FORMA = box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    public CoracaoAdormecidoBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState estado, Level level, BlockPos pos,
            Player jogador, InteractionHand mao, BlockHitResult hit) {
        if (!item.is(ModItems.BRASA.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            if (server.getDifficulty() == Difficulty.PEACEFUL) {
                jogador.displayClientMessage(Component.translatable("livida.mae.pacifico"), true);
                return ItemInteractionResult.CONSUME;
            }
            item.consume(1, jogador);
            server.removeBlock(pos, false);
            MaeRaiz.despertar(server, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState estado, Level level, BlockPos pos, Player jogador,
            BlockHitResult hit) {
        if (!level.isClientSide) {
            jogador.displayClientMessage(Component.translatable("livida.mae.precisa_brasa"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
