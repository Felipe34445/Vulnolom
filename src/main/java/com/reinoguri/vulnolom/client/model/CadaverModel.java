package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.Cadaver;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class CadaverModel extends HierarchicalModel<Cadaver> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("cadaver"), "main");
    private final ModelPart root;

    public CadaverModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-4.0F, -6.0F, -15.0F, 8.0F, 6.0F, 7.0F)
                        .texOffs(68, 0).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 5.0F, 11.0F)
                        .texOffs(0, 0).addBox(-4.5F, -4.0F, 3.0F, 4.0F, 4.0F, 13.0F)
                        .texOffs(34, 0).addBox(0.5F, -4.0F, 3.0F, 4.0F, 4.0F, 13.0F)
                        .texOffs(30, 17).addBox(-6.5F, -5.5F, -4.0F, 13.0F, 6.0F, 1.0F)
                        .texOffs(58, 17).addBox(-5.0F, -4.5F, 9.0F, 10.0F, 5.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(malha, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Cadaver entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
    }
}
