package com.reinoguri.livida.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Lembra onde ficam as arvores-porta de cada dimensao. */
public class PortaisSalvos extends SavedData {
    final List<BlockPos> portais = new ArrayList<>();

    static PortaisSalvos de(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(PortaisSalvos::new, PortaisSalvos::carregar), "livida_portais");
    }

    private static PortaisSalvos carregar(CompoundTag tag, HolderLookup.Provider registros) {
        PortaisSalvos dados = new PortaisSalvos();
        for (long p : tag.getLongArray("Portais")) {
            dados.portais.add(BlockPos.of(p));
        }
        return dados;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registros) {
        tag.putLongArray("Portais", portais.stream().mapToLong(BlockPos::asLong).toArray());
        return tag;
    }

    void lembrar(BlockPos pos) {
        portais.add(pos.immutable());
        setDirty();
    }
}
