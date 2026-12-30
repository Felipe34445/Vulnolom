package com.reinoguri.livida.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reinoguri.livida.Livida;
import com.reinoguri.livida.client.model.RaizModel;
import com.reinoguri.livida.entity.RaizBrotante;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A raiz rompe o chao depois do aviso, fica um instante e volta para baixo. */
public class RaizRenderer extends EntityRenderer<RaizBrotante> {
    private static final ResourceLocation TEXTURA = Livida.id("textures/entity/raiz_brotante.png");
    private final RaizModel modelo;

    public RaizRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.modelo = new RaizModel(contexto.bakeLayer(RaizModel.CAMADA));
    }

    @Override
    public void render(RaizBrotante raiz, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
            int luz) {
        float idade = raiz.tickCount + partialTick - raiz.atraso();
        if (idade < 0.0F) {
            return;
        }
        float fora = Math.min(1.0F, idade / 3.0F);
        float resta = RaizBrotante.DURACAO - idade;
        if (resta < 5.0F) {
            fora = Mth.clamp(resta / 5.0F, 0.0F, 1.0F);
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - raiz.getYRot()));
        pose.translate(0.0F, (fora - 1.0F) * 2.2F, 0.0F);
        pose.scale(-1.2F, -1.2F, 1.2F);
        pose.translate(0.0F, -1.501F, 0.0F);
        VertexConsumer vertices = buffer.getBuffer(modelo.renderType(TEXTURA));
        modelo.renderToBuffer(pose, vertices, luz, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(raiz, yaw, partialTick, pose, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(RaizBrotante raiz) {
        return TEXTURA;
    }
}
