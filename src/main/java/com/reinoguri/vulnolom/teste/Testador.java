package com.reinoguri.vulnolom.teste;

import com.mojang.datafixers.util.Pair;
import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.registry.ModItems;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** So existe no ramo de teste: joga um roteiro num mundo novo e tira fotos. */
@EventBusSubscriber(modid = Vulnolom.MODID, value = Dist.CLIENT)
public final class Testador {
    private record Passo(int espera, Runnable acao) {
    }

    private static final ArrayDeque<Passo> PASSOS = new ArrayDeque<>();
    private static boolean criado;
    private static boolean montado;
    private static int relogio;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (System.getenv("VULNOLOM_TESTE") == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!criado) {
            if (mc.screen instanceof TitleScreen && mc.getOverlay() == null && ++relogio > 40) {
                criado = true;
                relogio = 0;
                log("criando mundo");
                LevelSettings cfg = new LevelSettings("teste", GameType.CREATIVE, false, Difficulty.NORMAL, true,
                        new GameRules(), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel("teste", cfg, new WorldOptions(12345L, true, false),
                        ra -> ra.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL)
                                .value().createWorldDimensions(),
                        mc.screen);
            }
            return;
        }
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            return;
        }
        if (!montado) {
            montado = true;
            relogio = 0;
            roteiro(mc);
            return;
        }
        Passo p = PASSOS.peek();
        if (p != null && ++relogio >= p.espera()) {
            PASSOS.poll();
            relogio = 0;
            p.acao().run();
        }
    }

    private static void log(String s) {
        System.out.println("TESTE " + s);
    }

    private static void passo(int espera, Runnable acao) {
        PASSOS.add(new Passo(espera, acao));
    }

    private static void foto(int espera, String nome) {
        passo(espera, () -> {
            Minecraft mc = Minecraft.getInstance();
            Screenshot.grab(mc.gameDirectory, nome + ".png", mc.getMainRenderTarget(), c -> log("foto " + nome));
        });
    }

    private static void servidor(int espera, java.util.function.BiConsumer<MinecraftServer, ServerPlayer> acao) {
        passo(espera, () -> {
            MinecraftServer s = Minecraft.getInstance().getSingleplayerServer();
            s.execute(() -> {
                try {
                    acao.accept(s, s.getPlayerList().getPlayers().get(0));
                } catch (Throwable t) {
                    log("FALHA " + t);
                    t.printStackTrace();
                }
            });
        });
    }

    private static void cmd(MinecraftServer s, String comando) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), comando);
    }

    private static int chao(ServerLevel level, int x, int z) {
        return level.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level,
                level.getChunkSource().randomState());
    }

    private static void roteiro(Minecraft mc) {
        mc.options.hideGui = true;
        servidor(100, (s, p) -> {
            cmd(s, "gamerule doDaylightCycle false");
            cmd(s, "gamerule doWeatherCycle false");
            cmd(s, "gamerule vulnolomContagio false");
            cmd(s, "time set 6000");
            cmd(s, "weather clear");
        });

        // 1. chapeu e criaturas, sobre uma plataforma limpa
        servidor(40, (s, p) -> {
            cmd(s, "fill -12 199 -4 12 199 16 minecraft:smooth_stone");
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(s.overworld(), 0.5, 200.0, 0.5, 0.0F, 8.0F);
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.CHAPEU_NAVEGANTE.get()));
        });
        servidor(100, (s, p) -> {
            String chapeu = "ArmorItems:[{},{},{},{id:\"vulnolom:chapeu_navegante\",count:1}]";
            cmd(s, "summon minecraft:armor_stand -1 200 3 {Rotation:[180f,0f]," + chapeu + "}");
            cmd(s, "summon minecraft:armor_stand 1 200 3 {Rotation:[135f,0f]," + chapeu + "}");
        });
        foto(100, "1_chapeu");
        passo(10, () -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        foto(60, "1_chapeu_jogador");
        passo(10, () -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        servidor(10, (s, p) -> {
            cmd(s, "kill @e[type=minecraft:armor_stand]");
            cmd(s, "summon vulnolom:caranguejo_inquilino 4 200 6 {NoAI:1b,Rotation:[180f,0f]}");
            cmd(s, "summon vulnolom:polvo_gatuno 1.5 200 6 {NoAI:1b,Rotation:[180f,0f]}");
            cmd(s, "summon vulnolom:cupim_arquivista -1.5 200 6 {NoAI:1b,Rotation:[180f,0f]}");
            cmd(s, "summon vulnolom:agua_viva_candeia -4 201 6 {NoAI:1b,Rotation:[180f,0f]}");
            p.teleportTo(s.overworld(), 0.5, 201.0, 0.5, 0.0F, 15.0F);
        });
        foto(100, "2_criaturas");
        servidor(10, (s, p) -> cmd(s, "kill @e[type=!minecraft:player]"));

        // 2. estruturas: tempo de busca e foto
        String[] nomes = {"aldeia_belamaviana", "porto_de_bravovento", "biblioteca_de_registros", "porto_da_nau"};
        for (String nome : nomes) {
            servidor(20, (s, p) -> {
                ServerLevel level = s.overworld();
                Holder<Structure> h = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                        .getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, Vulnolom.id(nome)));
                long t0 = System.nanoTime();
                Pair<BlockPos, Holder<Structure>> r = level.getChunkSource().getGenerator()
                        .findNearestMapStructure(level, HolderSet.direct(h), level.getSharedSpawnPos(), 100, false);
                long ms = (System.nanoTime() - t0) / 1_000_000L;
                if (r == null) {
                    log("locate " + nome + " NAO ENCONTRADA em " + ms + " ms");
                    return;
                }
                BlockPos a = r.getFirst();
                log("locate " + nome + " " + ms + " ms, a " + (int) Math.sqrt(a.distSqr(
                        level.getSharedSpawnPos().atY(a.getY()))) + " blocos " + a.toShortString());
                int y = Math.max(63, chao(level, a.getX(), a.getZ())) + 24;
                p.setGameMode(GameType.SPECTATOR);
                p.teleportTo(level, a.getX(), y, a.getZ() - 30, 0.0F, 35.0F);
            });
            foto(500, "3_" + nome);
        }

        // 3. quantos nascem sozinhos
        povoar("praia", Biomes.BEACH);
        povoar("oceano_morno", Biomes.LUKEWARM_OCEAN);
        povoar("selva", Biomes.JUNGLE);
        passo(40, () -> {
            log("fim");
            Minecraft.getInstance().stop();
        });
    }

    private static void povoar(String nome, ResourceKey<Biome> bioma) {
        servidor(20, (s, p) -> {
            ServerLevel level = s.overworld();
            Pair<BlockPos, Holder<Biome>> r = level.findClosestBiome3d(h -> h.is(bioma), level.getSharedSpawnPos(),
                    6400, 32, 64);
            if (r == null) {
                log("bioma " + nome + " nao achado");
                return;
            }
            BlockPos a = r.getFirst();
            int y = Math.max(63, chao(level, a.getX(), a.getZ()));
            cmd(s, "kill @e[type=!minecraft:player]");
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(level, a.getX(), y + 40, a.getZ(), 0.0F, 45.0F);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        });
        servidor(2400, (s, p) -> {
            Map<String, Integer> conta = new TreeMap<>();
            for (Entity e : s.overworld().getAllEntities()) {
                String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
                if (id.startsWith("vulnolom:") && e.distanceTo(p) < 144.0F) {
                    conta.merge(id, 1, Integer::sum);
                }
            }
            log("spawn " + nome + " apos 2 min de dia: " + conta);
            cmd(s, "time set 18000");
        });
        servidor(1200, (s, p) -> {
            Map<String, Integer> conta = new TreeMap<>();
            for (Entity e : s.overworld().getAllEntities()) {
                String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
                if (id.startsWith("vulnolom:") && e.distanceTo(p) < 144.0F) {
                    conta.merge(id, 1, Integer::sum);
                }
            }
            log("spawn " + nome + " mais 1 min de noite: " + conta);
            cmd(s, "time set 6000");
        });
    }

    private Testador() {
    }
}
