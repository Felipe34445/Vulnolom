package com.reinoguri.vulnolom.travel;

import com.reinoguri.vulnolom.Vulnolom;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class Dimensoes {
    public static final ResourceKey<Level> VULNOLOM =
            ResourceKey.create(Registries.DIMENSION, Vulnolom.id("vulnolom"));
    public static final ResourceKey<Biome> MAR_QUEBRADO =
            ResourceKey.create(Registries.BIOME, Vulnolom.id("mar_quebrado"));

    private Dimensoes() {
    }
}
