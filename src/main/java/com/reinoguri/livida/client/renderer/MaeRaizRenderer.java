package com.reinoguri.livida.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reinoguri.livida.Livida;
import com.reinoguri.livida.client.model.MaeRaizModel;
import com.reinoguri.livida.entity.MaeRaiz;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** O dobro de um jogador em largura e tres vezes em altura; ao morrer, afunda na terra. */
public class MaeRaizRenderer extends MobRenderer<MaeRaiz, MaeRaizModel> {
    private static final ResourceLocation TEXTURA = Livida.id("textures/entity/mae_raiz.png");

    public MaeRaizRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new MaeRaizModel(contexto.bakeLayer(MaeRaizModel.CAMADA)), 2.0F);
        addLayer(new BrilhoLayer<>(this, Livida.id("textures/entity/mae_raiz_brilho.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(MaeRaiz entity) {
        return TEXTURA;
    }

    @Override
    protected void scale(MaeRaiz entity, PoseStack pose, float partialTick) {
        if (entity.deathTime > 0) {
            float queda = Math.min(1.0F, (entity.deathTime + partialTick) / MaeRaiz.DURACAO_MORTE);
            pose.translate(Math.sin(entity.deathTime * 2.1D) * 0.08D, queda * queda * 6.0F, 0.0D);
        }
        pose.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    protected float getFlipDegrees(MaeRaiz entity) {
        return 0.0F;
    }
}
