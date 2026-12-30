package com.reinoguri.livida.client.model;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.CervoLanterneiro;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class CervoModel extends HierarchicalModel<CervoLanterneiro> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("cervo_lanterneiro"), "main");
    private final ModelPart root;

    public CervoModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.0F, -9.0F, 10.0F, 9.0F, 18.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition p_pescoco = raiz.addOrReplaceChild("pescoco", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2.5F, -10.0F, -3.0F, 5.0F, 11.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, -7.0F, 0.35F, 0.0F, 0.0F));
        PartDefinition p_cabeca = p_pescoco.addOrReplaceChild("cabeca", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 6.0F, 8.0F)
                        .texOffs(70, 27).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, -0.5F, -0.35F, 0.0F, 0.0F));
        p_cabeca.addOrReplaceChild("orelha_d", CubeListBuilder.create()
                        .texOffs(20.0, 39).addBox(-3.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        p_cabeca.addOrReplaceChild("orelha_e", CubeListBuilder.create()
                        .texOffs(28.0, 39).addBox(0.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        raiz.addOrReplaceChild("cauda", CubeListBuilder.create()
                        .texOffs(36, 27).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 9.0F, 0.6F, 0.0F, 0.0F));
        PartDefinition p_galhada_d = p_cabeca.addOrReplaceChild("galhada_d", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-0.7F, -12.0F, -0.7F, 1.4F, 12.0F, 1.4F)
                        .texOffs(40.0, 39).addBox(-6.5F, -6.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(54.0, 39).addBox(-5.5F, -11.0F, -0.5F, 5.0F, 1.0F, 1.0F)
                        .texOffs(84, 27).addBox(-0.5F, -11.5F, -5.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(-2.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.45F));
        p_galhada_d.addOrReplaceChild("lampiao_d", CubeListBuilder.create()
                        .texOffs(36.0, 39).addBox(-0.25F, 0.0F, -0.25F, 0.5F, 2.0F, 0.5F)
                        .texOffs(46, 27).addBox(-1.5F, 2.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, -5.0F, 0.0F, 0.0F, 0.0F, 0.45F));
        PartDefinition p_galhada_e = p_cabeca.addOrReplaceChild("galhada_e", CubeListBuilder.create()
                        .texOffs(109.6, 0).addBox(-0.7F, -12.0F, -0.7F, 1.4F, 12.0F, 1.4F)
                        .texOffs(66.0, 39).addBox(0.5F, -6.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(80.0, 39).addBox(0.5F, -11.0F, -0.5F, 5.0F, 1.0F, 1.0F)
                        .texOffs(96, 27).addBox(-0.5F, -11.5F, -5.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(2.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.45F));
        p_galhada_e.addOrReplaceChild("lampiao_e", CubeListBuilder.create()
                        .texOffs(38.0, 39).addBox(-0.25F, 0.0F, -0.25F, 0.5F, 2.0F, 0.5F)
                        .texOffs(58, 27).addBox(-1.5F, 2.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, -5.0F, 0.0F, 0.0F, 0.0F, -0.45F));
        raiz.addOrReplaceChild("perna_fd", CubeListBuilder.create()
                        .texOffs(115.19999999999999, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                        .texOffs(108, 27).addBox(-1.25F, 9.0F, -1.25F, 2.5F, 2.0F, 2.5F),
                PartPose.offset(-3.0F, 13.0F, -6.0F));
        raiz.addOrReplaceChild("perna_fe", CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                        .texOffs(118.0, 27).addBox(-1.25F, 9.0F, -1.25F, 2.5F, 2.0F, 2.5F),
                PartPose.offset(3.0F, 13.0F, -6.0F));
        raiz.addOrReplaceChild("perna_td", CubeListBuilder.create()
                        .texOffs(12, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                        .texOffs(0, 39).addBox(-1.25F, 9.0F, -1.25F, 2.5F, 2.0F, 2.5F),
                PartPose.offset(-3.0F, 13.0F, 6.0F));
        raiz.addOrReplaceChild("perna_te", CubeListBuilder.create()
                        .texOffs(24, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                        .texOffs(10.0, 39).addBox(-1.25F, 9.0F, -1.25F, 2.5F, 2.0F, 2.5F),
                PartPose.offset(3.0F, 13.0F, 6.0F));
        return LayerDefinition.create(malha, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CervoLanterneiro entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart pescoco = root.getChild("pescoco");
        ModelPart cabeca = pescoco.getChild("cabeca");
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.7F;
        cabeca.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.5F;
        pescoco.xRot += Mth.sin(ageInTicks * 0.05F) * 0.04F + Mth.sin(attackTime * (float) Math.PI) * 0.9F;
        cabeca.getChild("galhada_d").getChild("lampiao_d").xRot += Mth.sin(ageInTicks * 0.09F) * 0.2F;
        cabeca.getChild("galhada_e").getChild("lampiao_e").xRot += Mth.cos(ageInTicks * 0.08F) * 0.2F;
        root.getChild("cauda").zRot = Mth.sin(ageInTicks * 0.15F) * 0.2F;
        float passo = Mth.cos(limbSwing * 0.9F) * 1.1F * limbSwingAmount;
        root.getChild("perna_fd").xRot = passo;
        root.getChild("perna_te").xRot = passo;
        root.getChild("perna_fe").xRot = -passo;
        root.getChild("perna_td").xRot = -passo;
    }
}
