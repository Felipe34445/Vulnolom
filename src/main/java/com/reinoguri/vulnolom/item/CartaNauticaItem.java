package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.travel.Dimensoes;
import com.reinoguri.vulnolom.travel.Viagem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Use de dentro de um barco, em um oceano, para navegar ate Vulnolom (ou voltar). */
public class CartaNauticaItem extends DicaItem {
    public CartaNauticaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer jogador) {
            boolean emVulnolom = level.dimension() == Dimensoes.VULNOLOM;
            if (!(jogador.getVehicle() instanceof Boat)) {
                jogador.displayClientMessage(Component.translatable("vulnolom.viagem.sem_barco"), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!emVulnolom && (level.dimension() != Level.OVERWORLD
                    || !level.getBiome(jogador.blockPosition()).is(BiomeTags.IS_OCEAN))) {
                jogador.displayClientMessage(Component.translatable("vulnolom.viagem.sem_oceano"), true);
                return InteractionResultHolder.fail(stack);
            }
            jogador.getCooldowns().addCooldown(this, 200);
            Viagem.viajar(jogador, !emVulnolom);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
