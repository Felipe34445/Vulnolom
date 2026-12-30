package com.reinoguri.livida.client.model;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.Oco;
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
public class OcoModel extends HierarchicalModel<Oco> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("oco"), "main");
    private final ModelPart root;

    public OcoModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("casco", CubeListBuilder.create()
                        .texOffs(0, 57).addBox(-10.0F, -17.0F, -10.0F, 20.0F, 17.0F, 3.0F)
                        .texOffs(46, 57).addBox(-10.0F, -17.0F, 7.0F, 20.0F, 17.0F, 3.0F)
                        .texOffs(0, 0).addBox(-10.0F, -17.0F, -7.0F, 3.0F, 17.0F, 14.0F)
                        .texOffs(34, 0).addBox(7.0F, -17.0F, -7.0F, 3.0F, 17.0F, 14.0F)
                        .texOffs(0, 77).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 2.0F, 14.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_tampa = raiz.addOrReplaceChild("tampa", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-10.5F, -5.0F, -20.5F, 21.0F, 5.0F, 21.0F),
                PartPose.offset(0.0F, 7.0F, 10.0F));
        p_tampa.addOrReplaceChild("galho", CubeListBuilder.create()
                        .texOffs(76, 93).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                        .texOffs(52, 93).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(4.0F, -5.0F, -6.0F, 0.0F, 0.0F, 0.35F));
        p_tampa.addOrReplaceChild("olho_d", CubeListBuilder.create()
                        .texOffs(24, 106).addBox(-1.5F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(-5.0F, -2.5F, -20.6F));
        p_tampa.addOrReplaceChild("olho_e", CubeListBuilder.create()
                        .texOffs(32, 106).addBox(-1.5F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(5.0F, -2.5F, -20.6F));
        raiz.addOrReplaceChild("dentes_baixo", CubeListBuilder.create()
                        .texOffs(80, 93).addBox(-8.0F, -20.0F, -9.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(86, 93).addBox(-4.0F, -20.0F, -9.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(92, 93).addBox(0.0F, -20.0F, -9.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(98, 93).addBox(4.0F, -20.0F, -9.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(104, 93).addBox(-6.0F, -20.0F, 8.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(110, 93).addBox(-2.0F, -20.0F, 8.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(116, 93).addBox(2.0F, -20.0F, 8.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(122, 93).addBox(6.0F, -20.0F, 8.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        p_tampa.addOrReplaceChild("dentes_cima", CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-6.0F, 0.0F, -19.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(6, 106).addBox(-2.0F, 0.0F, -19.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(12, 106).addBox(2.0F, 0.0F, -19.5F, 2.0F, 3.0F, 1.0F)
                        .texOffs(18, 106).addBox(6.0F, 0.0F, -19.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        raiz.addOrReplaceChild("raiz_fd", CubeListBuilder.create()
                        .texOffs(56, 77).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(-8.0F, 21.0F, -8.0F, 0.0F, 0.8F, 0.0F));
        raiz.addOrReplaceChild("raiz_fe", CubeListBuilder.create()
                        .texOffs(82, 77).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(8.0F, 21.0F, -8.0F, 0.0F, -0.8F, 0.0F));
        raiz.addOrReplaceChild("raiz_td", CubeListBuilder.create()
                        .texOffs(0, 93).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(-8.0F, 21.0F, 8.0F, 0.0F, 2.35F, 0.0F));
        raiz.addOrReplaceChild("raiz_te", CubeListBuilder.create()
                        .texOffs(26, 93).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(8.0F, 21.0F, 8.0F, 0.0F, -2.35F, 0.0F));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Oco entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart tampa = root.getChild("tampa");
        boolean acordado = entity.acordado();
        tampa.getChild("olho_d").visible = acordado;
        tampa.getChild("olho_e").visible = acordado;
        if (entity.isVehicle()) {
            tampa.xRot = -0.12F - Math.abs(Mth.sin(ageInTicks * 0.45F)) * 0.18F;
            root.getChild("casco").zRot = Mth.sin(ageInTicks * 0.9F) * 0.03F;
        } else if (acordado) {
            tampa.xRot = -0.5F - Mth.sin(ageInTicks * 0.2F) * 0.1F - Mth.sin(attackTime * (float) Math.PI) * 0.6F;
        }
        String[] raizes = {"raiz_fd", "raiz_fe", "raiz_td", "raiz_te"};
        for (int i = 0; i < raizes.length; i++) {
            root.getChild(raizes[i]).yRot += Mth.cos(limbSwing * 1.2F + i * 1.7F) * 0.5F * limbSwingAmount;
        }
    }
}
