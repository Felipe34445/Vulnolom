package com.reinoguri.livida.item;

import com.reinoguri.livida.cor.FebreCores;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** Queima o que toca e devolve um pouco de cor a quem a empunha. */
public class LaminaAmbarItem extends SwordItem {
    public LaminaAmbarItem(Tier nivel, Properties propriedades) {
        super(nivel, propriedades);
    }

    @Override
    public boolean hurtEnemy(ItemStack item, LivingEntity alvo, LivingEntity dono) {
        alvo.igniteForSeconds(3.0F);
        if (dono instanceof ServerPlayer jogador) {
            FebreCores.alterarCor(jogador, 3.0F);
        }
        return super.hurtEnemy(item, alvo, dono);
    }

    @Override
    public void appendHoverText(ItemStack item, TooltipContext contexto, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable("item.livida.lamina_de_ambar.dica").withStyle(ChatFormatting.GOLD));
    }
}
