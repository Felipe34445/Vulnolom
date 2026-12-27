package com.reinoguri.vulnolom.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reinoguri.vulnolom.client.model.NauErranteModel;
import com.reinoguri.vulnolom.entity.NauErrante;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** O chefe e maior que o modelo base e, ao morrer, naufraga em vez de tombar. */
public class NauErranteRenderer extends CriaturaRenderer<NauErrante> {
    public NauErranteRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new NauErranteModel(contexto.bakeLayer(NauErranteModel.CAMADA)), "nau_errante", 2.6F, 1.6F);
    }

    @Override
    protected void scale(NauErrante entity, PoseStack pose, float partialTick) {
        if (entity.deathTime > 0) {
            pose.translate(0.0F, (entity.deathTime + partialTick) / 20.0F * 2.0F, 0.0F);
        }
        super.scale(entity, pose, partialTick);
    }

    @Override
    protected float getFlipDegrees(NauErrante entity) {
        return 0.0F;
    }
}
