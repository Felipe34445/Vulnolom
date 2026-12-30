package com.reinoguri.livida.cor;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.reinoguri.livida.Livida;
import com.reinoguri.livida.block.LembrancaBlockEntity;
import com.reinoguri.livida.entity.Oco;
import com.reinoguri.livida.registry.ModBlocks;
import com.reinoguri.livida.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Livida.MODID)
public final class FebreEventos {
    private static final TagKey<Item> COLORIDOS = TagKey.create(Registries.ITEM, Livida.id("alimentos_coloridos"));
    private static final String ESTATUA = "livida_estatua";

    @SubscribeEvent
    static void aoTickar(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 0) {
            FebreCores.segundo(p);
        }
    }

    @SubscribeEvent
    static void aoComer(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) {
            return;
        }
        ItemStack item = event.getItem();
        if (item.is(ModItems.FRUTO_PALIDO.get())) {
            FebreCores.infectar(p);
            FebreCores.alterarCor(p, -10.0F);
        } else if (item.is(ModItems.FRUTO_RUBRO.get())) {
            FebreCores.alterarCor(p, 15.0F);
        } else if (item.is(ModItems.PAO_AMBAR.get())) {
            FebreCores.alterarCor(p, 10.0F);
        } else if (item.is(ModItems.CALDO.get())) {
            FebreCores.alterarCor(p, 40.0F);
        } else if (item.is(COLORIDOS)) {
            FebreCores.alterarCor(p, 3.0F);
        }
    }

    @SubscribeEvent
    static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        sincronizar(event.getEntity());
    }

    @SubscribeEvent
    static void aoRenascer(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.isEndConquered() && event.getEntity() instanceof ServerPlayer p) {
            FebreCores.de(p).imunidade = 300;
        }
        sincronizar(event.getEntity());
    }

    @SubscribeEvent
    static void aoViajar(PlayerEvent.PlayerChangedDimensionEvent event) {
        sincronizar(event.getEntity());
    }

    private static void sincronizar(Entity entidade) {
        if (entidade instanceof ServerPlayer p) {
            Palidez estado = FebreCores.de(p);
            FebreCores.aplicarCorpo(p, estado.estagio());
            Rede.avisar(p, estado);
        }
    }

    /** Quem empalidece vira arvore, e a arvore guarda tudo. */
    @SubscribeEvent
    static void aoDerrubar(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !event.getSource().is(FebreCores.DANO)) {
            return;
        }
        ServerLevel level = p.serverLevel();
        BlockPos pos = lugarDaArvore(level, p.blockPosition());
        if (pos == null) {
            return;
        }
        List<ItemStack> itens = new ArrayList<>();
        for (ItemEntity queda : event.getDrops()) {
            itens.add(queda.getItem().copy());
        }
        level.setBlock(pos, ModBlocks.TRONCO_LEMBRANCA.get().defaultBlockState(), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(pos) instanceof LembrancaBlockEntity guardado)) {
            return;
        }
        guardado.guardar(itens);
        event.setCanceled(true);
        BlockState folhas = ModBlocks.FOLHAS.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (Direction d : Direction.values()) {
            BlockPos galho = pos.above().relative(d);
            if (d != Direction.DOWN && level.getBlockState(galho).canBeReplaced()) {
                level.setBlock(galho, folhas, Block.UPDATE_ALL);
            }
        }
        if (level.getBlockState(pos.above()).canBeReplaced()) {
            level.setBlock(pos.above(), ModBlocks.TRONCO.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        level.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                120, 0.6D, 1.0D, 0.6D, 0.02D);
        p.sendSystemMessage(Component.translatable("livida.lembranca.nasceu", pos.getX(), pos.getY(), pos.getZ()));
    }

    private static BlockPos lugarDaArvore(ServerLevel level, BlockPos morte) {
        int y = Math.max(level.getMinBuildHeight() + 1, Math.min(morte.getY(), level.getMaxBuildHeight() - 3));
        for (int i = 0; i < 32 && y + i < level.getMaxBuildHeight() - 3; i++) {
            BlockPos p = new BlockPos(morte.getX(), y + i, morte.getZ());
            if (level.getBlockState(p).canBeReplaced()) {
                return p;
            }
        }
        return null;
    }

    /** Dentro do Oco nao se desce: so saindo na marra. */
    @SubscribeEvent
    static void aoDesmontar(EntityMountEvent event) {
        if (event.isDismounting() && !event.getLevel().isClientSide()
                && event.getEntityBeingMounted() instanceof Oco oco && oco.prende(event.getEntityMounting())) {
            event.setCanceled(true);
        }
    }

    /** Cetro agachado: transforma a criatura em estatua, ou a devolve ao normal. */
    @SubscribeEvent
    static void aoTocarCriatura(PlayerInteractEvent.EntityInteract event) {
        if (!event.getItemStack().is(ModItems.CETRO.get()) || !event.getEntity().isShiftKeyDown()
                || !(event.getTarget() instanceof Mob alvo)
                || alvo.getType().is(Tags.EntityTypes.BOSSES)) {
            return;
        }
        if (!alvo.level().isClientSide) {
            boolean era = alvo.getTags().contains(ESTATUA);
            alvo.setNoAi(!era);
            alvo.setSilent(!era);
            alvo.setInvulnerable(!era);
            if (era) {
                alvo.removeTag(ESTATUA);
            } else {
                alvo.addTag(ESTATUA);
                alvo.setPersistenceRequired();
                alvo.setTarget(null);
            }
            ((ServerLevel) alvo.level()).sendParticles(ParticleTypes.WHITE_ASH, alvo.getX(), alvo.getY() + 1.0D,
                    alvo.getZ(), 80, 0.5D, 1.0D, 0.5D, 0.02D);
            event.getEntity().getCooldowns().addCooldown(ModItems.CETRO.get(), 20);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(alvo.level().isClientSide));
    }

    @SubscribeEvent
    static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("livida")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("febre").then(Commands.argument("quem", EntityArgument.players())
                        .executes(c -> {
                            EntityArgument.getPlayers(c, "quem").forEach(p -> {
                                FebreCores.de(p).imunidade = 0;
                                FebreCores.infectar(p);
                            });
                            return 1;
                        })))
                .then(Commands.literal("curar").then(Commands.argument("quem", EntityArgument.players())
                        .executes(c -> {
                            EntityArgument.getPlayers(c, "quem").forEach(p -> FebreCores.curar(p, 0));
                            return 1;
                        })))
                .then(Commands.literal("cor").then(Commands.argument("quem", EntityArgument.players())
                        .then(Commands.argument("valor", IntegerArgumentType.integer(1, 100)).executes(c -> {
                            int valor = IntegerArgumentType.getInteger(c, "valor");
                            EntityArgument.getPlayers(c, "quem").forEach(p -> {
                                Palidez estado = FebreCores.de(p);
                                estado.infectado = true;
                                estado.cor = valor;
                                FebreCores.aplicarCorpo(p, estado.estagio());
                                Rede.avisar(p, estado);
                            });
                            return 1;
                        })))));
    }

    private FebreEventos() {
    }
}
