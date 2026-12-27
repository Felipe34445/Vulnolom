package com.reinoguri.vulnolom.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.client.model.CadaverModel;
import com.reinoguri.vulnolom.entity.Cadaver;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Um volume enrolado em linho: o que sobra enquanto a febre termina o servico. */
public class CadaverRenderer extends EntityRenderer<Cadaver> {
    private static final ResourceLocation TEXTURA = Vulnolom.id("textures/entity/cadaver.png");
    private final CadaverModel modelo;

    public CadaverRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.modelo = new CadaverModel(contexto.bakeLayer(CadaverModel.CAMADA));
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(Cadaver entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
            int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        VertexConsumer vertices = buffer.getBuffer(modelo.renderType(TEXTURA));
        modelo.renderToBuffer(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Cadaver entity) {
        return TEXTURA;
    }
}
