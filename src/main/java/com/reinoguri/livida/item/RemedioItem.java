package com.reinoguri.livida.item;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModSounds;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Tonico (devolve cor) e Elixir (cura e protege). */
public class RemedioItem extends Item {
    private final boolean cura;

    public RemedioItem(Properties propriedades, boolean cura) {
        super(propriedades);
        this.cura = cura;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        return ItemUtils.startUsingInstantly(level, jogador, mao);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack item) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack item, LivingEntity quem) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level level, LivingEntity quem) {
        if (quem instanceof ServerPlayer jogador) {
            if (cura) {
                FebreCores.curar(jogador, 1200);
            } else {
                FebreCores.alterarCor(jogador, 60.0F);
            }
            level.playSound(null, jogador.blockPosition(), ModSounds.FEBRE_ALIVIO.get(), SoundSource.PLAYERS,
                    1.0F, 1.2F);
        }
        return ItemUtils.createFilledResult(item, (Player) quem, new ItemStack(Items.GLASS_BOTTLE), false);
    }

    @Override
    public void appendHoverText(ItemStack item, TooltipContext contexto, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
