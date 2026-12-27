package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.client.TelaRegistro;
import com.reinoguri.vulnolom.registry.ModComponents;
import com.reinoguri.vulnolom.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Pedaco do que sobrou dos arquivos, depois da umidade e dos cupins. */
public class RegistroItem extends Item {
    public static final int PAGINAS = 11;

    public RegistroItem(Properties properties) {
        super(properties);
    }

    public static ItemStack comPagina(int pagina) {
        ItemStack stack = new ItemStack(ModItems.REGISTRO.get());
        stack.set(ModComponents.PAGINA.get(), pagina);
        return stack;
    }

    private static int pagina(ItemStack stack) {
        Integer p = stack.get(ModComponents.PAGINA.get());
        return p == null ? 0 : p;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && pagina(stack) == 0) {
            stack.set(ModComponents.PAGINA.get(), 1 + level.random.nextInt(PAGINAS));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide && pagina(stack) > 0) {
            TelaRegistro.abrir(pagina(stack));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int p = pagina(stack);
        if (p > 0) {
            tooltip.add(Component.translatable("registro.vulnolom." + p + ".titulo")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}
