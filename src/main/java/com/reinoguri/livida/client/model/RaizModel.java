package com.reinoguri.livida.client.model;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.RaizBrotante;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class RaizModel extends HierarchicalModel<RaizBrotante> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("raiz_brotante"), "main");
    private final ModelPart root;

    public RaizModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p_espinho = raiz.addOrReplaceChild("espinho", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_meio = p_espinho.addOrReplaceChild("meio", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                        .texOffs(4, 17).addBox(-5.0F, -5.0F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(12, 17).addBox(2.0F, -8.0F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.3F, 0.08F));
        p_meio.addOrReplaceChild("ponta", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                        .texOffs(0, 17).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.18F));
        return LayerDefinition.create(malha, 64, 32);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(RaizBrotante entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
    }
}
