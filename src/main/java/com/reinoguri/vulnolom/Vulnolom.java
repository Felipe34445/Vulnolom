package com.reinoguri.vulnolom;

import com.reinoguri.vulnolom.registry.ModArmor;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.registry.ModBlocks;
import com.reinoguri.vulnolom.registry.ModComponents;
import com.reinoguri.vulnolom.registry.ModEffects;
import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModGameRules;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Vulnolom.MODID)
public class Vulnolom {
    public static final String MODID = "vulnolom";

    public Vulnolom(IEventBus modBus, ModContainer container) {
        ModSounds.SOUNDS.register(modBus);
        ModComponents.COMPONENTS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModArmor.MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModGameRules.init();

        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(ModEntities::registerSpawnPlacements);

        container.registerConfig(ModConfig.Type.SERVER, VulnolomConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
