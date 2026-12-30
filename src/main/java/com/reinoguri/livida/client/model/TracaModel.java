package com.reinoguri.livida.client.model;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.TracaPalida;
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
public class TracaModel extends HierarchicalModel<TracaPalida> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("traca_palida"), "main");
    private final ModelPart root;

    public TracaModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 18.5F, 0.0F));
        PartDefinition p_cabeca = raiz.addOrReplaceChild("cabeca", CubeListBuilder.create()
                        .texOffs(40, 22).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 18.0F, -3.0F));
        p_cabeca.addOrReplaceChild("antena_d", CubeListBuilder.create()
                        .texOffs(0, 39).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, -2.0F, -2.0F, 0.5F, 0.0F, -0.5F));
        p_cabeca.addOrReplaceChild("antena_e", CubeListBuilder.create()
                        .texOffs(4, 39).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, -2.0F, -2.0F, 0.5F, 0.0F, 0.5F));
        raiz.addOrReplaceChild("asa_d", CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-12.0F, 0.0F, -5.0F, 12.0F, 1.0F, 8.0F),
                PartPose.offset(-2.0F, 17.0F, -1.0F));
        raiz.addOrReplaceChild("asa_e", CubeListBuilder.create()
                        .texOffs(0, 22).addBox(0.0F, 0.0F, -5.0F, 12.0F, 1.0F, 8.0F),
                PartPose.offset(2.0F, 17.0F, -1.0F));
        raiz.addOrReplaceChild("asa_td", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-9.0F, 0.0F, -1.0F, 9.0F, 1.0F, 7.0F),
                PartPose.offsetAndRotation(-2.0F, 17.6F, 2.0F, 0.0F, 0.25F, 0.0F));
        raiz.addOrReplaceChild("asa_te", CubeListBuilder.create()
                        .texOffs(32, 31).addBox(0.0F, 0.0F, -1.0F, 9.0F, 1.0F, 7.0F),
                PartPose.offsetAndRotation(2.0F, 17.6F, 2.0F, 0.0F, -0.25F, 0.0F));
        raiz.addOrReplaceChild("pata_d0", CubeListBuilder.create()
                        .texOffs(8, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 20.0F, -2.0F, 0.0F, 0.0F, 0.45F));
        raiz.addOrReplaceChild("pata_e0", CubeListBuilder.create()
                        .texOffs(12, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 20.0F, -2.0F, 0.0F, 0.0F, -0.45F));
        raiz.addOrReplaceChild("pata_d1", CubeListBuilder.create()
                        .texOffs(16, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 20.0F, 0.0F, 0.0F, 0.0F, 0.45F));
        raiz.addOrReplaceChild("pata_e1", CubeListBuilder.create()
                        .texOffs(20, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 20.0F, 0.0F, 0.0F, 0.0F, -0.45F));
        raiz.addOrReplaceChild("pata_d2", CubeListBuilder.create()
                        .texOffs(24, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 20.0F, 2.0F, 0.0F, 0.0F, 0.45F));
        raiz.addOrReplaceChild("pata_e2", CubeListBuilder.create()
                        .texOffs(28, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 20.0F, 2.0F, 0.0F, 0.0F, -0.45F));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(TracaPalida entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean grudada = entity.grudada();
        float bater = Mth.sin(ageInTicks * (grudada ? 0.45F : 1.5F)) * (grudada ? 0.35F : 0.85F);
        root.getChild("asa_d").zRot = bater;
        root.getChild("asa_e").zRot = -bater;
        root.getChild("asa_td").zRot = bater * 0.7F;
        root.getChild("asa_te").zRot = -bater * 0.7F;
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.getChild("antena_d").xRot += Mth.sin(ageInTicks * 0.2F) * 0.2F;
        cabeca.getChild("antena_e").xRot += Mth.cos(ageInTicks * 0.23F) * 0.2F;
    }
}
