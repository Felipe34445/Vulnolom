package com.reinoguri.livida;

import com.reinoguri.livida.cor.Rede;
import com.reinoguri.livida.registry.ModArmor;
import com.reinoguri.livida.registry.ModAttachments;
import com.reinoguri.livida.registry.ModBlockEntities;
import com.reinoguri.livida.registry.ModBlocks;
import com.reinoguri.livida.registry.ModEntities;
import com.reinoguri.livida.registry.ModItems;
import com.reinoguri.livida.registry.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Livida.MODID)
public class Livida {
    public static final String MODID = "livida";
    /** A dimensao da floresta palida. */
    public static final ResourceKey<Level> MATA = ResourceKey.create(Registries.DIMENSION, id("mata_livida"));

    public Livida(IEventBus modBus, ModContainer container) {
        ModSounds.SOUNDS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.TIPOS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModArmor.MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);

        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(Rede::registrar);

        container.registerConfig(ModConfig.Type.SERVER, LividaConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, LividaConfig.CLIENTE);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
