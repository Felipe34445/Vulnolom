package com.reinoguri.livida.block;

import com.mojang.serialization.MapCodec;
import com.reinoguri.livida.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Tronco da arvore que nasce onde alguem empalideceu. Toque para reaver tudo. */
public class LembrancaBlock extends BaseEntityBlock {
    public LembrancaBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LembrancaBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState estado) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
        return new LembrancaBlockEntity(pos, estado);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState estado, Level level, BlockPos pos, Player jogador,
            BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LembrancaBlockEntity guardado) {
            for (ItemStack item : guardado.retirar()) {
                Block.popResource(level, jogador.blockPosition(), item);
            }
            level.setBlock(pos, ModBlocks.TRONCO.get().defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 0.7F);
            jogador.displayClientMessage(Component.translatable("livida.lembranca.devolvida"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState estado, Level level, BlockPos pos, BlockState novo, boolean porPistao) {
        if (!estado.is(novo.getBlock()) && level.getBlockEntity(pos) instanceof LembrancaBlockEntity guardado) {
            for (ItemStack item : guardado.retirar()) {
                Block.popResource(level, pos, item);
            }
        }
        super.onRemove(estado, level, pos, novo, porPistao);
    }
}
