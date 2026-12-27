package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.AguaVivaCandeia;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class CandeiaModel extends HierarchicalModel<AguaVivaCandeia> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("agua_viva_candeia"), "main");
    private final ModelPart root;

    public CandeiaModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("sino", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 7.0F, 12.0F)
                        .texOffs(0, 19).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 3.0F, 8.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        raiz.addOrReplaceChild("nucleo", CubeListBuilder.create()
                        .texOffs(40, 19).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        raiz.addOrReplaceChild("fio0", CubeListBuilder.create()
                        .texOffs(8, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(-4.0F, 15.0F, -4.0F));
        raiz.addOrReplaceChild("fio1", CubeListBuilder.create()
                        .texOffs(60, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, -4.0F));
        raiz.addOrReplaceChild("fio2", CubeListBuilder.create()
                        .texOffs(32, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F),
                PartPose.offset(4.0F, 15.0F, -4.0F));
        raiz.addOrReplaceChild("fio3", CubeListBuilder.create()
                        .texOffs(12, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(-4.0F, 15.0F, 0.0F));
        raiz.addOrReplaceChild("fio4", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offset(4.0F, 15.0F, 0.0F));
        raiz.addOrReplaceChild("fio5", CubeListBuilder.create()
                        .texOffs(36, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F),
                PartPose.offset(-4.0F, 15.0F, 4.0F));
        raiz.addOrReplaceChild("fio6", CubeListBuilder.create()
                        .texOffs(16, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 4.0F));
        raiz.addOrReplaceChild("fio7", CubeListBuilder.create()
                        .texOffs(4, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offset(4.0F, 15.0F, 4.0F));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(AguaVivaCandeia entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart sino = root.getChild("sino");
        float pulso = Mth.sin(ageInTicks * 0.15F);
        sino.xScale = 1.0F + pulso * 0.08F;
        sino.zScale = 1.0F + pulso * 0.08F;
        sino.yScale = 1.0F - pulso * 0.08F;
        root.getChild("nucleo").yRot = ageInTicks * 0.05F;
        for (int i = 0; i < 8; i++) {
            ModelPart fio = root.getChild("fio" + i);
            fio.xRot += Mth.sin(ageInTicks * 0.1F + i) * 0.22F;
            fio.zRot += Mth.cos(ageInTicks * 0.09F + i * 1.3F) * 0.22F;
        }
    }
}
