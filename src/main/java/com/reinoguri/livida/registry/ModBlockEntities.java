package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.block.LembrancaBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TIPOS =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Livida.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LembrancaBlockEntity>> LEMBRANCA =
            TIPOS.register("tronco_lembranca", () -> BlockEntityType.Builder
                    .of(LembrancaBlockEntity::new, ModBlocks.TRONCO_LEMBRANCA.get()).build(null));

    private ModBlockEntities() {
    }
}
