package com.reinoguri.vulnolom.febre;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.entity.Cadaver;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.registry.ModComponents;
import com.reinoguri.vulnolom.travel.Dimensoes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = Vulnolom.MODID)
public final class FebreEventos {

    @SubscribeEvent
    static void aoTickar(EntityTickEvent.Post event) {
        Entity entidade = event.getEntity();
        if (entidade.level().isClientSide || entidade.tickCount % 20 != 0) {
            return;
        }
        if (entidade instanceof LivingEntity vivo) {
            if (vivo.hasData(ModAttachments.INFECCAO)) {
                Febre.tickPorSegundo(vivo, vivo.getData(ModAttachments.INFECCAO));
            } else if (!(vivo instanceof Player) && vivo.level().dimension() == Dimensoes.VULNOLOM
                    && vivo.getType().is(Febre.SANGUE_QUENTE) && vivo.getRandom().nextInt(600) == 0) {
                // Animais levados as ilhas acabam adoecendo, como os antigos.
                Febre.tentarInfectar(vivo, 1.0F, Protecao.Via.AR);
            }
        } else if (entidade instanceof ItemEntity item && item.isInWater()
                && suspeito(item.getItem())) {
            ItemStack limpo = item.getItem().copy();
            limpo.remove(ModComponents.PROCEDENCIA_DESCONHECIDA.get());
            item.setItem(limpo);
            if (item.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.BUBBLE_POP, item.getX(), item.getY() + 0.2, item.getZ(),
                        12, 0.2, 0.1, 0.2, 0.01);
            }
        }
    }

    public static boolean suspeito(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModComponents.PROCEDENCIA_DESCONHECIDA.get()));
    }

    @SubscribeEvent
    static void aoConsumir(LivingEntityUseItemEvent.Finish event) {
        if (!event.getEntity().level().isClientSide && suspeito(event.getItem())) {
            Febre.tentarInfectar(event.getEntity(), (float) (double) VulnolomConfig.CHANCE_COMIDA.get(),
                    Protecao.Via.CONTATO);
        }
    }

    @SubscribeEvent
    static void aoUsarBloco(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState estado = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();

        // Lavar cuidadosamente o que sera guardado: caldeirao com agua.
        if (estado.is(Blocks.WATER_CAULDRON) && suspeito(stack)) {
            if (!level.isClientSide) {
                stack.remove(ModComponents.PROCEDENCIA_DESCONHECIDA.get());
                LayeredCauldronBlock.lowerFillLevel(estado, level, pos);
                level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.3F);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            return;
        }

        if (!level.isClientSide && level.dimension() == Dimensoes.VULNOLOM) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof RandomizableContainer recipiente && recipiente.getLootTable() != null) {
                Febre.tentarInfectar(event.getEntity(), (float) (double) VulnolomConfig.CHANCE_RECIPIENTE.get(),
                        Protecao.Via.CONTATO);
            }
        }
    }

    @SubscribeEvent
    static void aoCurar(LivingHealEvent event) {
        if (Febre.fase(event.getEntity()) == Infeccao.DECLINIO) {
            event.setAmount(event.getAmount() * 0.25F);
        }
    }

    @SubscribeEvent
    static void aoDerrubar(LivingDropsEvent event) {
        LivingEntity morto = event.getEntity();
        if (!event.getSource().is(Febre.DANO) || !(morto.level() instanceof ServerLevel server)) {
            return;
        }
        if (!(morto instanceof Player jogador)) {
            // Decomposicao acelerada: animais nao deixam restos identificaveis.
            event.setCanceled(true);
            return;
        }
        if (VulnolomConfig.CADAVERES.get()) {
            List<ItemStack> itens = new ArrayList<>();
            for (ItemEntity drop : event.getDrops()) {
                itens.add(drop.getItem().copy());
            }
            Cadaver.criar(server, jogador, itens);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void aoRenascer(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.isEndConquered() && !event.getEntity().level().isClientSide) {
            event.getEntity().getData(ModAttachments.INFECCAO).imunidade = 6000;
        }
    }

    @SubscribeEvent
    static void aoDescrever(ItemTooltipEvent event) {
        if (suspeito(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("vulnolom.procedencia_desconhecida")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    private FebreEventos() {
    }
}
