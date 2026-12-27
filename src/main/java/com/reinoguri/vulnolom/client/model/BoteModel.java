package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.BoteVoador;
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
public class BoteModel extends HierarchicalModel<BoteVoador> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("bote_voador"), "main");
    private final ModelPart root;

    public BoteModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("casco", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-8.0F, -4.0F, -11.0F, 16.0F, 4.0F, 22.0F)
                        .texOffs(8, 0).addBox(-9.0F, -9.0F, -12.0F, 2.0F, 5.0F, 24.0F)
                        .texOffs(60, 0).addBox(7.0F, -9.0F, -12.0F, 2.0F, 5.0F, 24.0F)
                        .texOffs(90, 58).addBox(-7.0F, -9.0F, 10.0F, 14.0F, 5.0F, 2.0F)
                        .texOffs(0, 70).addBox(-7.0F, -9.0F, -12.0F, 14.0F, 5.0F, 2.0F)
                        .texOffs(60, 58).addBox(-5.0F, -8.0F, -17.0F, 10.0F, 4.0F, 5.0F)
                        .texOffs(40, 58).addBox(-1.0F, -10.0F, -24.0F, 2.0F, 2.0F, 8.0F)
                        .texOffs(32, 70).addBox(-7.0F, -5.0F, 3.0F, 14.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_mastro = raiz.addOrReplaceChild("mastro", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F)
                        .texOffs(68, 70).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 20.0F, -5.0F));
        p_mastro.addOrReplaceChild("vela", CubeListBuilder.create()
                        .texOffs(76, 32).addBox(-9.0F, 0.0F, -1.0F, 18.0F, 15.0F, 1.0F),
                PartPose.offset(0.0F, -26.0F, -2.0F));
        p_mastro.addOrReplaceChild("flamula", CubeListBuilder.create()
                        .texOffs(0, 58).addBox(0.0F, -3.0F, 0.0F, 1.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, -30.0F, 0.0F));
        raiz.addOrReplaceChild("canhao", CubeListBuilder.create()
                        .texOffs(18, 58).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 14.0F, -11.0F));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(BoteVoador entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        root.getChild("mastro").getChild("vela").xRot += 0.08F + Mth.sin(ageInTicks * 0.1F) * 0.06F;
        root.getChild("mastro").getChild("flamula").yRot += Mth.sin(ageInTicks * 0.3F) * 0.35F;
        root.getChild("casco").zRot += Mth.sin(ageInTicks * 0.05F) * 0.02F;
    }
}
