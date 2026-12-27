package com.reinoguri.vulnolom.travel;

import com.mojang.datafixers.util.Pair;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** Nao ha portal: chega-se a Vulnolom navegando. O barco (e quem esta nele) vai junto. */
public final class Viagem {

    public static boolean viajar(ServerPlayer capitao, boolean ida) {
        ServerLevel atual = capitao.serverLevel();
        ServerLevel destino = atual.getServer().getLevel(ida ? Dimensoes.VULNOLOM : Level.OVERWORLD);
        if (destino == null || destino == atual) {
            capitao.displayClientMessage(Component.translatable("vulnolom.viagem.impossivel"), true);
            return false;
        }

        BlockPos alvo;
        if (ida) {
            capitao.setData(ModAttachments.ORIGEM, capitao.blockPosition());
            alvo = procurarMar(destino, capitao.blockPosition());
        } else {
            BlockPos origem = capitao.getData(ModAttachments.ORIGEM);
            alvo = origem.equals(BlockPos.ZERO) ? destino.getSharedSpawnPos() : origem;
        }
        destino.getChunk(alvo); // gera o terreno antes de chegar

        double x = alvo.getX() + 0.5D;
        double y = alvo.getY() + 0.2D;
        double z = alvo.getZ() + 0.5D;

        if (capitao.getVehicle() instanceof Boat barco) {
            List<Entity> passageiros = new ArrayList<>(barco.getPassengers());
            barco.ejectPassengers();
            Entity novoBarco = barco.changeDimension(new DimensionTransition(destino, new Vec3(x, y, z), Vec3.ZERO,
                    barco.getYRot(), barco.getXRot(), DimensionTransition.DO_NOTHING));
            for (Entity passageiro : passageiros) {
                Entity chegada = mover(passageiro, destino, x, y + 0.3D, z);
                if (chegada != null && novoBarco != null) {
                    chegada.startRiding(novoBarco, true);
                }
            }
        } else {
            mover(capitao, destino, x, y + 0.5D, z);
        }
        destino.playSound(null, alvo, ModSounds.VIAGEM.get(), SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    private static Entity mover(Entity entidade, ServerLevel destino, double x, double y, double z) {
        if (entidade instanceof ServerPlayer jogador) {
            jogador.teleportTo(destino, x, y, z, jogador.getYRot(), jogador.getXRot());
            jogador.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
            jogador.displayClientMessage(Component.translatable(
                    destino.dimension() == Dimensoes.VULNOLOM ? "vulnolom.viagem.chegada" : "vulnolom.viagem.volta"), false);
            return jogador;
        }
        return entidade.changeDimension(new DimensionTransition(destino, new Vec3(x, y, z), Vec3.ZERO,
                entidade.getYRot(), entidade.getXRot(), DimensionTransition.DO_NOTHING));
    }

    private static BlockPos procurarMar(ServerLevel level, BlockPos perto) {
        Pair<BlockPos, Holder<Biome>> achado = level.findClosestBiome3d(
                bioma -> bioma.is(Dimensoes.MAR_QUEBRADO), new BlockPos(perto.getX(), 63, perto.getZ()),
                6400, 32, 64);
        BlockPos p = achado != null ? achado.getFirst() : perto;
        return new BlockPos(p.getX(), level.getSeaLevel(), p.getZ());
    }

    private Viagem() {
    }
}
