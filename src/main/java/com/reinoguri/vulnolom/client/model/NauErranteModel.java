package com.reinoguri.vulnolom.client.model;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.NauErrante;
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
public class NauErranteModel extends HierarchicalModel<NauErrante> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("nau_errante"), "main");
    private final ModelPart root;

    public NauErranteModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p_corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                        .texOffs(72, 50).addBox(-14.0F, -6.0F, -10.0F, 28.0F, 12.0F, 16.0F)
                        .texOffs(36, 125).addBox(-10.0F, -10.0F, -8.0F, 20.0F, 4.0F, 12.0F),
                PartPose.offset(0.0F, 12.0F, -10.0F));
        p_corpo.addOrReplaceChild("olho_d", CubeListBuilder.create()
                        .texOffs(94, 143).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                        .texOffs(142, 143).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-6.0F, -10.0F, -7.0F, 0.25F, 0.0F, -0.2F));
        p_corpo.addOrReplaceChild("olho_e", CubeListBuilder.create()
                        .texOffs(102, 143).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                        .texOffs(158, 143).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(6.0F, -10.0F, -7.0F, 0.25F, 0.0F, 0.2F));
        PartDefinition p_garra_d = raiz.addOrReplaceChild("garra_d", CubeListBuilder.create()
                        .texOffs(164, 79).addBox(-8.0F, -4.0F, -10.0F, 8.0F, 8.0F, 12.0F)
                        .texOffs(0, 79).addBox(-13.0F, -7.0F, -24.0F, 14.0F, 12.0F, 14.0F)
                        .texOffs(100, 125).addBox(-12.0F, -7.0F, -34.0F, 12.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-14.0F, 13.0F, -14.0F, 0.1F, 0.3F, 0.0F));
        p_garra_d.addOrReplaceChild("pinca_d", CubeListBuilder.create()
                        .texOffs(202, 125).addBox(-6.0F, 0.0F, -9.0F, 11.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(-6.0F, 2.0F, -24.0F, 0.15F, 0.0F, 0.0F));
        PartDefinition p_garra_e = raiz.addOrReplaceChild("garra_e", CubeListBuilder.create()
                        .texOffs(0, 125).addBox(0.0F, -3.0F, -9.0F, 7.0F, 7.0F, 11.0F)
                        .texOffs(204, 79).addBox(-1.0F, -5.0F, -19.0F, 11.0F, 9.0F, 11.0F)
                        .texOffs(0, 143).addBox(0.0F, -5.0F, -27.0F, 9.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(14.0F, 13.0F, -14.0F, 0.1F, -0.3F, 0.0F));
        p_garra_e.addOrReplaceChild("pinca_e", CubeListBuilder.create()
                        .texOffs(110, 143).addBox(-4.0F, 0.0F, -7.0F, 8.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(4.0F, 2.0F, -19.0F, 0.15F, 0.0F, 0.0F));
        PartDefinition p_navio = raiz.addOrReplaceChild("navio", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-15.0F, -14.0F, -4.0F, 30.0F, 14.0F, 36.0F)
                        .texOffs(148, 0).addBox(-11.0F, 0.0F, 0.0F, 22.0F, 6.0F, 28.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, 0.08F, 0.0F, 0.0F));
        p_navio.addOrReplaceChild("popa", CubeListBuilder.create()
                        .texOffs(160, 50).addBox(-13.0F, -11.0F, -6.0F, 26.0F, 11.0F, 16.0F)
                        .texOffs(0, 105).addBox(-14.0F, -13.0F, -7.0F, 28.0F, 2.0F, 18.0F),
                PartPose.offset(0.0F, -14.0F, 22.0F));
        p_navio.addOrReplaceChild("proa", CubeListBuilder.create()
                        .texOffs(34, 143).addBox(-12.0F, -4.0F, -4.0F, 24.0F, 6.0F, 6.0F)
                        .texOffs(144, 125).addBox(-1.0F, -3.0F, -16.0F, 2.0F, 2.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, -4.0F, -0.12F, 0.0F, 0.0F));
        PartDefinition p_mastro_a = p_navio.addOrReplaceChild("mastro_a", CubeListBuilder.create()
                        .texOffs(140, 0).addBox(-1.0F, -36.0F, -1.0F, 2.0F, 36.0F, 2.0F)
                        .texOffs(172, 155).addBox(-14.0F, -32.0F, -2.0F, 28.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 3.0F, -0.06F, 0.0F, 0.03F));
        p_mastro_a.addOrReplaceChild("vela_a", CubeListBuilder.create()
                        .texOffs(114, 79).addBox(-12.0F, 0.0F, -1.0F, 24.0F, 20.0F, 1.0F),
                PartPose.offset(0.0F, -30.0F, -2.0F));
        PartDefinition p_mastro_b = p_navio.addOrReplaceChild("mastro_b", CubeListBuilder.create()
                        .texOffs(132, 0).addBox(-1.0F, -44.0F, -1.0F, 2.0F, 44.0F, 2.0F)
                        .texOffs(0, 163).addBox(-16.0F, -40.0F, -2.0F, 32.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 14.0F, -0.14F, 0.0F, -0.04F));
        p_mastro_b.addOrReplaceChild("vela_b", CubeListBuilder.create()
                        .texOffs(56, 79).addBox(-14.0F, 0.0F, -1.0F, 28.0F, 22.0F, 1.0F),
                PartPose.offset(0.0F, -38.0F, -2.0F));
        p_mastro_b.addOrReplaceChild("bandeira", CubeListBuilder.create()
                        .texOffs(92, 105).addBox(0.0F, -6.0F, 0.0F, 1.0F, 7.0F, 12.0F),
                PartPose.offset(0.0F, -44.0F, 0.0F));
        raiz.addOrReplaceChild("abdomen", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-10.0F, -7.0F, 0.0F, 20.0F, 13.0F, 16.0F)
                        .texOffs(118, 105).addBox(-7.0F, -4.0F, 16.0F, 14.0F, 10.0F, 9.0F)
                        .texOffs(172, 125).addBox(-4.0F, 0.0F, 25.0F, 8.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, -2.0F, -0.15F, 0.0F, 0.0F));
        p_navio.addOrReplaceChild("canhao_d0", CubeListBuilder.create()
                        .texOffs(174, 143).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(-15.0F, -6.0F, -4.0F));
        p_navio.addOrReplaceChild("canhao_d1", CubeListBuilder.create()
                        .texOffs(190, 143).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(-15.0F, -6.0F, 12.0F));
        raiz.addOrReplaceChild("perna_d0", CubeListBuilder.create()
                        .texOffs(206, 143).addBox(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(164, 105).addBox(-12.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(-12.0F, 12.0F, -12.0F, 0.0F, 0.5F, -0.12F));
        raiz.addOrReplaceChild("perna_d1", CubeListBuilder.create()
                        .texOffs(0, 155).addBox(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(176, 105).addBox(-12.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(-12.0F, 12.0F, -2.0F, 0.0F, 0.0F, -0.12F));
        raiz.addOrReplaceChild("perna_d2", CubeListBuilder.create()
                        .texOffs(28, 155).addBox(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(188, 105).addBox(-12.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(-12.0F, 12.0F, 8.0F, 0.0F, -0.5F, -0.12F));
        p_navio.addOrReplaceChild("canhao_e0", CubeListBuilder.create()
                        .texOffs(56, 155).addBox(0.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(15.0F, -6.0F, -4.0F));
        p_navio.addOrReplaceChild("canhao_e1", CubeListBuilder.create()
                        .texOffs(72, 155).addBox(0.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(15.0F, -6.0F, 12.0F));
        raiz.addOrReplaceChild("perna_e0", CubeListBuilder.create()
                        .texOffs(88, 155).addBox(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(200, 105).addBox(9.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(12.0F, 12.0F, -12.0F, 0.0F, -0.5F, 0.12F));
        raiz.addOrReplaceChild("perna_e1", CubeListBuilder.create()
                        .texOffs(116, 155).addBox(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(212, 105).addBox(9.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(12.0F, 12.0F, -2.0F, 0.0F, 0.0F, 0.12F));
        raiz.addOrReplaceChild("perna_e2", CubeListBuilder.create()
                        .texOffs(144, 155).addBox(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F)
                        .texOffs(224, 105).addBox(9.0F, -2.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(12.0F, 12.0F, 8.0F, 0.0F, 0.5F, 0.12F));
        return LayerDefinition.create(malha, 256, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(NauErrante entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        int estado = entity.estado();
        float t = ageInTicks - entity.inicioEstado;
        boolean semAbrigo = entity.fase() >= 3 && estado != NauErrante.ABANDONANDO;
        root.getChild("navio").visible = !semAbrigo;
        root.getChild("abdomen").visible = entity.fase() >= 3;

        ModelPart corpo = root.getChild("corpo");
        ModelPart garraD = root.getChild("garra_d");
        ModelPart garraE = root.getChild("garra_e");
        ModelPart navio = root.getChild("navio");
        float respira = Mth.sin(ageInTicks * 0.06F);
        corpo.y += respira * 0.4F;
        garraD.y += respira * 0.6F;
        garraE.y += Mth.sin(ageInTicks * 0.06F + 1.5F) * 0.6F;
        corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.05F) * 0.14F;
        corpo.getChild("olho_e").zRot -= Mth.cos(ageInTicks * 0.045F) * 0.14F;
        float abre = Math.max(0.0F, Mth.sin(ageInTicks * 0.09F)) * 0.3F;
        garraD.getChild("pinca_d").xRot += abre;
        garraE.getChild("pinca_e").xRot += abre;

        for (int i = 0; i < 3; i++) {
            float fase = limbSwing * 0.9F + i * 2.1F;
            float passo = Mth.cos(fase) * 0.4F * limbSwingAmount;
            float sobe = Math.max(0.0F, Mth.sin(fase)) * 0.3F * limbSwingAmount;
            ModelPart d = root.getChild("perna_d" + i);
            ModelPart e = root.getChild("perna_e" + i);
            d.yRot += passo;
            e.yRot += passo;
            d.zRot += sobe;
            e.zRot -= sobe;
        }
        navio.zRot += Mth.sin(limbSwing * 0.45F) * 0.07F * limbSwingAmount;
        navio.getChild("mastro_a").getChild("vela_a").xRot += 0.06F + Mth.sin(ageInTicks * 0.08F) * 0.07F;
        navio.getChild("mastro_b").getChild("vela_b").xRot += 0.06F + Mth.sin(ageInTicks * 0.07F + 1.0F) * 0.07F;
        navio.getChild("mastro_b").getChild("bandeira").yRot += Mth.sin(ageInTicks * 0.2F) * 0.3F;

        float bote = Mth.sin(attackTime * (float) Math.PI);
        garraD.xRot -= bote * 1.0F;
        garraD.yRot -= bote * 0.5F;

        switch (estado) {
            case NauErrante.CANHAO -> {
                float coice = Math.max(0.0F, Mth.sin(t * 1.1F)) * 1.5F;
                for (int i = 0; i < 2; i++) {
                    navio.getChild("canhao_d" + i).x += coice;
                    navio.getChild("canhao_e" + i).x -= coice;
                }
                garraD.xRot -= 0.35F;
                garraE.xRot -= 0.35F;
            }
            case NauErrante.ANCORA -> {
                float estica = Mth.clamp(t / 30.0F, 0.0F, 1.0F);
                garraE.xRot -= 0.9F * estica;
                garraE.z -= 6.0F * estica;
                garraE.getChild("pinca_e").xRot += 0.7F * estica;
            }
            case NauErrante.MARE -> {
                float ergue = t < 20.0F ? t / 20.0F : Math.max(0.0F, 1.0F - (t - 20.0F) / 4.0F);
                garraD.xRot -= 1.3F * ergue;
                garraE.xRot -= 1.3F * ergue;
            }
            case NauErrante.INVESTIDA -> {
                float baixa = Mth.clamp(t / 20.0F, 0.0F, 1.0F);
                corpo.xRot += 0.25F * baixa;
                garraD.yRot -= 0.45F * baixa;
                garraE.yRot += 0.45F * baixa;
                if (t < 24.0F) {
                    navio.x += Mth.sin(ageInTicks * 2.3F) * 0.6F;
                }
            }
            case NauErrante.ATORDOADA -> {
                garraD.xRot += 0.45F;
                garraE.xRot += 0.45F;
                corpo.zRot += Mth.sin(ageInTicks * 0.3F) * 0.1F;
                corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.5F) * 0.5F;
                corpo.getChild("olho_e").zRot += Mth.cos(ageInTicks * 0.5F) * 0.5F;
            }
            case NauErrante.ABANDONANDO, NauErrante.EMERGINDO -> {
                navio.x += Mth.sin(ageInTicks * 1.9F) * 0.9F;
                garraD.xRot -= 0.7F;
                garraE.xRot -= 0.7F;
            }
            default -> {
            }
        }
    }
}
