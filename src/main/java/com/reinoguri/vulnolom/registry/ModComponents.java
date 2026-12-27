package com.reinoguri.vulnolom.registry;

import com.mojang.serialization.Codec;
import com.reinoguri.vulnolom.Vulnolom;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Vulnolom.MODID);

    /** Alimento ou utensilio que ninguem sabe de onde veio. Lavar remove. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> PROCEDENCIA_DESCONHECIDA =
            COMPONENTS.registerComponentType("procedencia_desconhecida",
                    b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** Pagina de um Fragmento de Registro. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PAGINA =
            COMPONENTS.registerComponentType("pagina",
                    b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModComponents() {
    }
}
