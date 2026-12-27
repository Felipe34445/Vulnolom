package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.CaranguejoInquilino;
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
public class CaranguejoModel extends HierarchicalModel<CaranguejoInquilino> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("caranguejo_inquilino"), "main");
    private final ModelPart root;

    public CaranguejoModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("casco_barril", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -13.0F, -5.0F, 12.0F, 13.0F, 12.0F),
                PartPose.offset(0.0F, 24.0F, 1.0F));
        raiz.addOrReplaceChild("casco_bau", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-7.0F, -11.0F, -5.0F, 14.0F, 11.0F, 12.0F),
                PartPose.offset(0.0F, 24.0F, 1.0F));
        raiz.addOrReplaceChild("casco_vaso", CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-6.0F, -9.0F, -5.0F, 12.0F, 9.0F, 12.0F)
                        .texOffs(88, 25).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 3.0F, 8.0F)
                        .texOffs(48, 25).addBox(-5.0F, -14.0F, -4.0F, 10.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 1.0F));
        PartDefinition p_corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 19.0F, -4.0F));
        p_corpo.addOrReplaceChild("olho_d", CubeListBuilder.create()
                        .texOffs(106, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                        .texOffs(0, 55).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.0F, -2.0F, -3.0F));
        p_corpo.addOrReplaceChild("olho_e", CubeListBuilder.create()
                        .texOffs(110, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                        .texOffs(8, 55).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.0F, -2.0F, -3.0F));
        raiz.addOrReplaceChild("garra_d", CubeListBuilder.create()
                        .texOffs(26, 46).addBox(-4.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F)
                        .texOffs(114, 46).addBox(-4.0F, -3.0F, -8.0F, 4.0F, 2.0F, 3.0F)
                        .texOffs(16, 55).addBox(-4.0F, 1.0F, -8.0F, 4.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 20.0F, -6.0F, 0.0F, 0.35F, 0.0F));
        raiz.addOrReplaceChild("garra_e", CubeListBuilder.create()
                        .texOffs(44, 46).addBox(0.0F, -1.5F, -4.0F, 3.0F, 3.0F, 4.0F)
                        .texOffs(0, 59).addBox(0.0F, -2.5F, -6.0F, 3.0F, 1.0F, 2.0F)
                        .texOffs(10, 59).addBox(0.0F, 1.0F, -6.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 20.0F, -6.0F, 0.0F, -0.35F, 0.0F));
        raiz.addOrReplaceChild("perna_d0", CubeListBuilder.create()
                        .texOffs(30, 55).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(58, 46).addBox(-7.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 20.0F, -3.0F, 0.0F, 0.45F, -0.12F));
        raiz.addOrReplaceChild("perna_e0", CubeListBuilder.create()
                        .texOffs(46, 55).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(66, 46).addBox(5.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 20.0F, -3.0F, 0.0F, -0.45F, 0.12F));
        raiz.addOrReplaceChild("perna_d1", CubeListBuilder.create()
                        .texOffs(62, 55).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(74, 46).addBox(-7.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 20.0F, 0.0F, 0.0F, 0.0F, -0.12F));
        raiz.addOrReplaceChild("perna_e1", CubeListBuilder.create()
                        .texOffs(78, 55).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(82, 46).addBox(5.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 20.0F, 0.0F, 0.0F, 0.0F, 0.12F));
        raiz.addOrReplaceChild("perna_d2", CubeListBuilder.create()
                        .texOffs(94, 55).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(90, 46).addBox(-7.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 20.0F, 3.0F, 0.0F, -0.45F, -0.12F));
        raiz.addOrReplaceChild("perna_e2", CubeListBuilder.create()
                        .texOffs(110, 55).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F)
                        .texOffs(98, 46).addBox(5.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 20.0F, 3.0F, 0.0F, 0.45F, 0.12F));
        return LayerDefinition.create(malha, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CaranguejoInquilino entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean recolhido = entity.recolhido();
        int casca = entity.casca();
        ModelPart barril = root.getChild("casco_barril");
        ModelPart bau = root.getChild("casco_bau");
        ModelPart vaso = root.getChild("casco_vaso");
        barril.visible = casca == 0;
        bau.visible = casca == 1;
        vaso.visible = casca == 2;
        ModelPart corpo = root.getChild("corpo");
        ModelPart garraD = root.getChild("garra_d");
        ModelPart garraE = root.getChild("garra_e");
        corpo.visible = !recolhido;
        garraD.visible = !recolhido;
        garraE.visible = !recolhido;
        for (int i = 0; i < 3; i++) {
            ModelPart d = root.getChild("perna_d" + i);
            ModelPart e = root.getChild("perna_e" + i);
            d.visible = !recolhido;
            e.visible = !recolhido;
            float passo = Mth.cos(limbSwing * 1.3F + i * 2.1F) * 0.5F * limbSwingAmount;
            d.yRot += passo;
            e.yRot += passo;
        }
        if (!recolhido) {
            float balanco = Mth.sin(limbSwing * 1.3F) * 0.08F * limbSwingAmount;
            for (ModelPart casco : new ModelPart[] {barril, bau, vaso}) {
                casco.y -= 3.0F;
                casco.zRot += balanco;
                casco.xRot -= 0.12F;
            }
            float bote = Mth.sin(attackTime * (float) Math.PI);
            garraD.xRot -= bote * 1.2F;
            garraE.xRot -= bote * 0.8F;
            garraD.yRot += Mth.sin(ageInTicks * 0.09F) * 0.08F;
            garraE.yRot -= Mth.sin(ageInTicks * 0.11F) * 0.08F;
            corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.07F) * 0.12F;
            corpo.getChild("olho_e").zRot -= Mth.cos(ageInTicks * 0.06F) * 0.12F;
        }
    }
}
