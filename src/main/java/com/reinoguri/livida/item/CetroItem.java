package com.reinoguri.livida.item;

import com.reinoguri.livida.entity.RaizBrotante;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Premio da Mae-Raiz. Usar: uma onda de raizes avanca e arremessa tudo. Agachado, em uma criatura:
 * vira estatua (e volta ao normal no segundo toque).
 */
public class CetroItem extends Item {
    public CetroItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack item = jogador.getItemInHand(mao);
        if (jogador.isShiftKeyDown()) {
            return InteractionResultHolder.pass(item);
        }
        if (level instanceof ServerLevel server) {
            Vec3 olhar = Vec3.directionFromRotation(0.0F, jogador.getYRot());
            Vec3 lado = new Vec3(-olhar.z, 0.0D, olhar.x);
            for (int passo = 2; passo <= 18; passo += 2) {
                for (int faixa = -1; faixa <= 1; faixa++) {
                    Vec3 p = jogador.position().add(olhar.scale(passo)).add(lado.scale(faixa * 1.3D));
                    RaizBrotante.brotar(server, chao(server, p, jogador.getBlockY()), jogador, passo, 22.0F, true);
                }
            }
        }
        jogador.getCooldowns().addCooldown(this, 50);
        jogador.swing(mao, true);
        return InteractionResultHolder.sidedSuccess(item, level.isClientSide);
    }

    /** Acompanha o relevo: procura o chao perto da altura de referencia. */
    public static Vec3 chao(Level level, Vec3 p, int altura) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = altura + 3; y >= altura - 5; y--) {
            m.set(p.x, y - 1, p.z);
            if (level.getBlockState(m).isFaceSturdy(level, m, net.minecraft.core.Direction.UP)
                    && level.getBlockState(m.above()).getCollisionShape(level, m.above()).isEmpty()) {
                return new Vec3(p.x, y, p.z);
            }
        }
        return new Vec3(p.x, altura, p.z);
    }

    @Override
    public void appendHoverText(ItemStack item, TooltipContext contexto, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable("item.livida.cetro_da_mae_raiz.dica1").withStyle(ChatFormatting.RED));
        linhas.add(Component.translatable("item.livida.cetro_da_mae_raiz.dica2").withStyle(ChatFormatting.GRAY));
    }
}
