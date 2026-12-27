package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Chapeu de Navegante: aba larga na altura da testa e copa por cima. No modelo, y negativo aponta para cima. */
public final class ChapeuModel {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("chapeu_navegante"), "main");

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition raiz = malha.getRoot();
        PartDefinition cabeca = raiz.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        cabeca.addOrReplaceChild("aba", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-7.0F, -7.0F, -7.0F, 14.0F, 1.0F, 14.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("copa", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.5F, -11.0F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.15F)), PartPose.ZERO);
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(malha, 64, 64);
    }

    private ChapeuModel() {
    }
}
