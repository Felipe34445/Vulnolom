package com.reinoguri.livida.client;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** O ceu da Mata Livida: uma neblina parada, sem sol, sem lua e sem nuvens. */
public class EfeitosDaMata extends DimensionSpecialEffects {
    public EfeitosDaMata() {
        super(Float.NaN, true, DimensionSpecialEffects.SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 cor, float luz) {
        return cor.scale(luz * 0.7F + 0.3F);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float hora, float partialTick) {
        return null;
    }
}
