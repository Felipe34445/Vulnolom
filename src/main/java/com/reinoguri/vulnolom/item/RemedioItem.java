package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.febre.Febre;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Cha (adia a febre por 5 minutos) ou Elixir (cura e imuniza por 20 minutos). */
public class RemedioItem extends DicaItem {
    private final boolean cura;

    public RemedioItem(Properties properties, boolean cura) {
        super(properties);
        this.cura = cura;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            if (cura && VulnolomConfig.CURA.get()) {
                Febre.curar(entity, 24000);
                avisar(entity, "vulnolom.febre.curado");
            } else if (cura) {
                avisar(entity, "vulnolom.febre.sem_cura");
            } else {
                entity.getData(ModAttachments.INFECCAO).alivio = 6000;
                avisar(entity, "vulnolom.febre.alivio");
            }
            level.playSound(null, entity.blockPosition(), ModSounds.ALIVIO.get(), SoundSource.PLAYERS, 0.8F, 1.2F);
        }
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemStack frasco = new ItemStack(Items.GLASS_BOTTLE);
            if (stack.isEmpty()) {
                return frasco;
            }
            if (!player.getInventory().add(frasco)) {
                player.drop(frasco, false);
            }
        }
        return stack;
    }

    private static void avisar(LivingEntity entity, String chave) {
        if (entity instanceof Player player) {
            player.displayClientMessage(Component.translatable(chave), true);
        }
    }
}
