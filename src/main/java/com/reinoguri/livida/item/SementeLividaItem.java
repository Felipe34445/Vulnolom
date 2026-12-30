package com.reinoguri.livida.item;

import com.reinoguri.livida.world.PortalArvore;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Plante no chao e nasce a porta para a Mata Livida. */
public class SementeLividaItem extends Item {
    public SementeLividaItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResult useOn(UseOnContext contexto) {
        Level level = contexto.getLevel();
        BlockPos chao = contexto.getClickedPos();
        Player jogador = contexto.getPlayer();
        if (contexto.getClickedFace() != Direction.UP || !level.getBlockState(chao).is(BlockTags.DIRT)) {
            return InteractionResult.PASS;
        }
        if (level.dimension() != Level.OVERWORLD && level.dimension() != com.reinoguri.livida.Livida.MATA) {
            aviso(jogador, "livida.semente.dimensao");
            return InteractionResult.FAIL;
        }
        BlockPos base = chao.above();
        if (!PortalArvore.cabe(level, base)) {
            aviso(jogador, "livida.semente.sem_espaco");
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            Direction frente = jogador == null ? Direction.SOUTH : jogador.getDirection().getOpposite();
            PortalArvore.crescer(server, base, frente);
            contexto.getItemInHand().consume(1, jogador);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void aviso(Player jogador, String chave) {
        if (jogador != null && !jogador.level().isClientSide) {
            jogador.displayClientMessage(Component.translatable(chave), true);
        }
    }

    @Override
    public void appendHoverText(ItemStack item, TooltipContext contexto, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable("item.livida.semente_livida.dica").withStyle(ChatFormatting.GRAY));
    }
}
