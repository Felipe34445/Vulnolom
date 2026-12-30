package com.reinoguri.livida.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reinoguri.livida.entity.ReflexoPalido;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

/** O seu proprio corpo, sem cor: a pele do dono, esbranquicada e meio transparente. */
public class ReflexoRenderer extends HumanoidMobRenderer<ReflexoPalido, HumanoidModel<ReflexoPalido>> {
    public ReflexoRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new PlayerModel<>(contexto.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ReflexoPalido reflexo) {
        UUID dono = reflexo.dono();
        if (dono == null) {
            return DefaultPlayerSkin.get(reflexo.getUUID()).texture();
        }
        ClientPacketListener rede = Minecraft.getInstance().getConnection();
        PlayerInfo info = rede == null ? null : rede.getPlayerInfo(dono);
        return info == null ? DefaultPlayerSkin.get(dono).texture() : info.getSkin().texture();
    }

    @Override
    protected RenderType getRenderType(ReflexoPalido reflexo, boolean visivel, boolean translucido, boolean brilhando) {
        return RenderType.entityTranslucent(getTextureLocation(reflexo));
    }

    @Override
    public void render(ReflexoPalido reflexo, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
            int luz) {
        PlayerModel<ReflexoPalido> modelo = (PlayerModel<ReflexoPalido>) getModel();
        modelo.hat.visible = true;
        modelo.jacket.visible = true;
        modelo.leftSleeve.visible = true;
        modelo.rightSleeve.visible = true;
        modelo.leftPants.visible = true;
        modelo.rightPants.visible = true;
        super.render(reflexo, yaw, partialTick, pose, tipo -> new Palido(buffer.getBuffer(tipo)), luz);
    }

    /** Repassa os vertices, lavando a cor de cada um. */
    private record Palido(VertexConsumer alvo) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            alvo.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            alvo.setColor(r * 200 / 255, g * 205 / 255, b * 225 / 255, a * 190 / 255);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            alvo.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            alvo.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            alvo.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            alvo.setNormal(x, y, z);
            return this;
        }
    }
}
