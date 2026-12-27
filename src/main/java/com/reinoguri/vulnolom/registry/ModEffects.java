package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.febre.FebreEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Vulnolom.MODID);

    public static final DeferredHolder<MobEffect, FebreEffect> FEBRE =
            EFFECTS.register("febre_palida", FebreEffect::new);

    private ModEffects() {
    }
}
