package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.febre.Febre;
import com.reinoguri.vulnolom.febre.Infeccao;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Mede a si mesmo (no ar) ou outra pessoa (clicando nela). A incubacao quase nao aparece. */
public class TermometroItem extends DicaItem {
    public TermometroItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            medir(player, player);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity alvo, InteractionHand hand) {
        if (!player.level().isClientSide) {
            medir(player, alvo);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    private static void medir(Player quem, LivingEntity alvo) {
        int fase = Febre.fase(alvo);
        float ruido = alvo.getRandom().nextFloat();
        float temperatura = switch (fase) {
            case Infeccao.SAUDAVEL -> 36.3F + ruido * 0.6F;
            case Infeccao.INCUBACAO -> 36.6F + ruido * 0.6F;
            case Infeccao.ENFRAQUECIMENTO -> 38.5F + ruido * 0.8F;
            default -> 39.8F + ruido * 0.9F;
        };
        String chave = "vulnolom.termometro.normal";
        if (fase == Infeccao.INCUBACAO && alvo.getRandom().nextInt(3) == 0) {
            chave = "vulnolom.termometro.leve";
        } else if (fase >= Infeccao.ENFRAQUECIMENTO) {
            chave = "vulnolom.termometro.fase" + fase;
        }
        quem.displayClientMessage(Component.translatable("vulnolom.termometro", alvo.getDisplayName(),
                String.format(Locale.ROOT, "%.1f", temperatura), Component.translatable(chave)), false);
    }
}
