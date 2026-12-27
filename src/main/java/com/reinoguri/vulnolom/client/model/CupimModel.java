package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.CupimArquivista;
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
public class CupimModel extends HierarchicalModel<CupimArquivista> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("cupim_arquivista"), "main");
    private final ModelPart root;

    public CupimModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("torax", CubeListBuilder.create()
                        .texOffs(28, 19).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 19.0F, -1.0F));
        raiz.addOrReplaceChild("abdomen", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.0F, 0.0F, 10.0F, 8.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, 2.0F, -0.08F, 0.0F, 0.0F));
        PartDefinition p_cabeca = raiz.addOrReplaceChild("cabeca", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 19.0F, -4.0F));
        p_cabeca.addOrReplaceChild("mandibula_d", CubeListBuilder.create()
                        .texOffs(36, 31).addBox(-1.5F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 1.0F, -6.0F, 0.0F, -0.3F, 0.0F));
        p_cabeca.addOrReplaceChild("mandibula_e", CubeListBuilder.create()
                        .texOffs(48, 31).addBox(-0.5F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(2.0F, 1.0F, -6.0F, 0.0F, 0.3F, 0.0F));
        p_cabeca.addOrReplaceChild("antena_d", CubeListBuilder.create()
                        .texOffs(14, 31).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -3.0F, -5.0F, 0.6F, 0.0F, -0.45F));
        p_cabeca.addOrReplaceChild("antena_e", CubeListBuilder.create()
                        .texOffs(18, 31).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -3.0F, -5.0F, 0.6F, 0.0F, 0.45F));
        raiz.addOrReplaceChild("folha0", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-3.0F, -6.0F, 0.0F, 6.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 14.0F, 5.0F, -0.5F, 0.2F, -0.25F));
        raiz.addOrReplaceChild("folha1", CubeListBuilder.create()
                        .texOffs(22, 31).addBox(-3.0F, -5.0F, 0.0F, 6.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 14.0F, 9.0F, -0.8F, -0.3F, 0.3F));
        raiz.addOrReplaceChild("perna_d0", CubeListBuilder.create()
                        .texOffs(20, 39).addBox(-6.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(60, 31).addBox(-6.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 21.0F, -3.0F, 0.0F, 0.6F, -0.1F));
        raiz.addOrReplaceChild("perna_e0", CubeListBuilder.create()
                        .texOffs(34, 39).addBox(0.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(0, 39).addBox(5.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 21.0F, -3.0F, 0.0F, -0.6F, 0.1F));
        raiz.addOrReplaceChild("perna_d1", CubeListBuilder.create()
                        .texOffs(48, 39).addBox(-6.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(4, 39).addBox(-6.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 21.0F, 0.0F, 0.0F, 0.0F, -0.1F));
        raiz.addOrReplaceChild("perna_e1", CubeListBuilder.create()
                        .texOffs(0, 44).addBox(0.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(8, 39).addBox(5.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 21.0F, 0.0F, 0.0F, 0.0F, 0.1F));
        raiz.addOrReplaceChild("perna_d2", CubeListBuilder.create()
                        .texOffs(14, 44).addBox(-6.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(12, 39).addBox(-6.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 21.0F, 2.0F, 0.0F, -0.6F, -0.1F));
        raiz.addOrReplaceChild("perna_e2", CubeListBuilder.create()
                        .texOffs(28, 44).addBox(0.0F, -1.0F, -0.5F, 6.0F, 1.0F, 1.0F)
                        .texOffs(16, 39).addBox(5.0F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 21.0F, 2.0F, 0.0F, 0.6F, 0.1F));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CupimArquivista entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.6F;
        cabeca.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.4F;
        float morder = Math.abs(Mth.sin(ageInTicks * 0.25F)) * 0.25F + Mth.sin(attackTime * (float) Math.PI) * 0.5F;
        cabeca.getChild("mandibula_d").yRot -= morder;
        cabeca.getChild("mandibula_e").yRot += morder;
        cabeca.getChild("antena_d").xRot += Mth.sin(ageInTicks * 0.2F) * 0.15F;
        cabeca.getChild("antena_e").xRot += Mth.cos(ageInTicks * 0.2F) * 0.15F;
        root.getChild("folha0").xRot += Mth.sin(ageInTicks * 0.13F) * 0.1F;
        root.getChild("folha1").xRot += Mth.cos(ageInTicks * 0.11F) * 0.1F;
        for (int i = 0; i < 3; i++) {
            float passo = Mth.cos(limbSwing * 1.4F + i * 2.1F) * 0.6F * limbSwingAmount;
            root.getChild("perna_d" + i).yRot += passo;
            root.getChild("perna_e" + i).yRot += passo;
        }
    }
}
