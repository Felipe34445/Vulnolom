package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.PolvoGatuno;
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
public class PolvoModel extends HierarchicalModel<PolvoGatuno> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("polvo_gatuno"), "main");
    private final ModelPart root;

    public PolvoModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p_cabeca = raiz.addOrReplaceChild("cabeca", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, 18.0F, 1.0F));
        p_cabeca.addOrReplaceChild("chapeu", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-7.0F, -1.0F, -7.0F, 14.0F, 1.0F, 14.0F)
                        .texOffs(96, 0).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.12F, 0.0F, 0.1F));
        raiz.addOrReplaceChild("tentaculo0", CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(0, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(1.15F, 20.0F, 3.77F, -0.12F, 0.3927F, 0.0F));
        raiz.addOrReplaceChild("tentaculo1", CubeListBuilder.create()
                        .texOffs(16, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(14, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(2.77F, 20.0F, 2.15F, -0.12F, 1.1781F, 0.0F));
        raiz.addOrReplaceChild("tentaculo2", CubeListBuilder.create()
                        .texOffs(32, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(28, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(2.77F, 20.0F, -0.15F, -0.12F, 1.9635F, 0.0F));
        raiz.addOrReplaceChild("tentaculo3", CubeListBuilder.create()
                        .texOffs(48, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(42, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(1.15F, 20.0F, -1.77F, -0.12F, 2.7489F, 0.0F));
        raiz.addOrReplaceChild("tentaculo4", CubeListBuilder.create()
                        .texOffs(64, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(56, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-1.15F, 20.0F, -1.77F, -0.12F, 3.5343F, 0.0F));
        raiz.addOrReplaceChild("tentaculo5", CubeListBuilder.create()
                        .texOffs(80, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(70, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-2.77F, 20.0F, -0.15F, -0.12F, 4.3197F, 0.0F));
        raiz.addOrReplaceChild("tentaculo6", CubeListBuilder.create()
                        .texOffs(96, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(84, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-2.77F, 20.0F, 2.15F, -0.12F, 5.1051F, 0.0F));
        raiz.addOrReplaceChild("tentaculo7", CubeListBuilder.create()
                        .texOffs(112, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(98, 29).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-1.15F, 20.0F, 3.77F, -0.12F, 5.8905F, 0.0F));
        return LayerDefinition.create(malha, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(PolvoGatuno entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.getChild("chapeu").visible = entity.temChapeu();
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.5F;
        cabeca.y += Mth.sin(ageInTicks * 0.12F) * 0.5F;
        for (int i = 0; i < 8; i++) {
            ModelPart t = root.getChild("tentaculo" + i);
            t.xRot += Mth.sin(ageInTicks * 0.15F + i * 1.6F) * 0.12F
                    + Mth.cos(limbSwing * 1.2F + i * (float) Math.PI) * 0.35F * limbSwingAmount;
        }
    }
}
