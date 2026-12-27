package com.reinoguri.vulnolom.febre;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.travel.Viagem;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Comandos do mestre do RP (nivel de permissao 2). */
@EventBusSubscriber(modid = Vulnolom.MODID)
public final class FebreComandos {

    @SubscribeEvent
    static void registrar(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("febrepalida")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("status")
                        .then(Commands.argument("alvo", EntityArgument.player())
                                .executes(c -> status(c.getSource(), EntityArgument.getPlayer(c, "alvo")))))
                .then(Commands.literal("infectar")
                        .then(Commands.argument("alvos", EntityArgument.players())
                                .executes(c -> infectar(c.getSource(), EntityArgument.getPlayers(c, "alvos"), 1))
                                .then(Commands.argument("fase", IntegerArgumentType.integer(1, 3))
                                        .executes(c -> infectar(c.getSource(), EntityArgument.getPlayers(c, "alvos"),
                                                IntegerArgumentType.getInteger(c, "fase"))))))
                .then(Commands.literal("curar")
                        .then(Commands.argument("alvos", EntityArgument.players())
                                .executes(c -> curar(c.getSource(), EntityArgument.getPlayers(c, "alvos"), 0))))
                .then(Commands.literal("imunizar")
                        .then(Commands.argument("alvos", EntityArgument.players())
                                .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 1000000))
                                        .executes(c -> curar(c.getSource(), EntityArgument.getPlayers(c, "alvos"),
                                                IntegerArgumentType.getInteger(c, "segundos") * 20))))));

        event.getDispatcher().register(Commands.literal("vulnolom")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("ir").executes(c -> viajar(c.getSource(), true)))
                .then(Commands.literal("voltar").executes(c -> viajar(c.getSource(), false))));
    }

    private static int status(CommandSourceStack origem, ServerPlayer alvo) {
        Infeccao d = alvo.getData(ModAttachments.INFECCAO);
        origem.sendSuccess(() -> Component.translatable("vulnolom.comando.status", alvo.getDisplayName(),
                Component.translatable("vulnolom.fase." + d.fase), d.tempo / 20, d.imunidade / 20), false);
        return d.fase;
    }

    private static int infectar(CommandSourceStack origem, Collection<ServerPlayer> alvos, int fase) {
        for (ServerPlayer alvo : alvos) {
            Febre.infectar(alvo, fase);
        }
        origem.sendSuccess(() -> Component.translatable("vulnolom.comando.infectados", alvos.size(), fase), true);
        return alvos.size();
    }

    private static int curar(CommandSourceStack origem, Collection<ServerPlayer> alvos, int imunidade) {
        for (ServerPlayer alvo : alvos) {
            Febre.curar(alvo, imunidade);
        }
        origem.sendSuccess(() -> Component.translatable("vulnolom.comando.curados", alvos.size()), true);
        return alvos.size();
    }

    private static int viajar(CommandSourceStack origem, boolean ida) throws CommandSyntaxException {
        ServerPlayer jogador = origem.getPlayerOrException();
        return Viagem.viajar(jogador, ida) ? 1 : 0;
    }

    private FebreComandos() {
    }
}
