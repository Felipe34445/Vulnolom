package com.reinoguri.livida.block;

import com.reinoguri.livida.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Guarda os pertences de quem a febre levou, sem limite de quantidade. */
public class LembrancaBlockEntity extends BlockEntity {
    private final List<ItemStack> itens = new ArrayList<>();

    public LembrancaBlockEntity(BlockPos pos, BlockState estado) {
        super(ModBlockEntities.LEMBRANCA.get(), pos, estado);
    }

    public void guardar(List<ItemStack> novos) {
        novos.stream().filter(s -> !s.isEmpty()).forEach(itens::add);
        setChanged();
    }

    /** Entrega tudo e esvazia a arvore. */
    public List<ItemStack> retirar() {
        List<ItemStack> saida = new ArrayList<>(itens);
        itens.clear();
        setChanged();
        return saida;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.saveAdditional(tag, registros);
        ListTag lista = new ListTag();
        for (ItemStack item : itens) {
            lista.add(item.save(registros));
        }
        tag.put("Itens", lista);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.loadAdditional(tag, registros);
        itens.clear();
        ListTag lista = tag.getList("Itens", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            ItemStack.parse(registros, lista.getCompound(i)).ifPresent(itens::add);
        }
    }
}
