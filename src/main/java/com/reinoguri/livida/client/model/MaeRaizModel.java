package com.reinoguri.livida.client.model;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.MaeRaiz;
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
public class MaeRaizModel extends HierarchicalModel<MaeRaiz> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("mae_raiz"), "main");
    private final ModelPart root;

    public MaeRaizModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition criarCamada() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p_tudo = raiz.addOrReplaceChild("tudo", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_torso = p_tudo.addOrReplaceChild("torso", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9.0F, -34.0F, -7.0F, 18.0F, 34.0F, 14.0F)
                        .texOffs(64, 0).addBox(-11.0F, -30.0F, -8.0F, 3.0F, 30.0F, 5.0F)
                        .texOffs(80, 0).addBox(8.0F, -28.0F, 3.0F, 3.0F, 28.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_peito = p_torso.addOrReplaceChild("peito", CubeListBuilder.create()
                        .texOffs(152, 0).addBox(-12.0F, -9.0F, -8.0F, 24.0F, 9.0F, 16.0F),
                PartPose.offset(0.0F, -34.0F, 0.0F));
        p_torso.addOrReplaceChild("coracao", CubeListBuilder.create()
                        .texOffs(120, 92).addBox(-4.0F, -5.0F, -1.5F, 8.0F, 10.0F, 2.0F),
                PartPose.offset(0.0F, -18.0F, -7.5F));
        p_torso.addOrReplaceChild("grade_d", CubeListBuilder.create()
                        .texOffs(92, 73).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 14.0F, 1.0F)
                        .texOffs(140, 106).addBox(1.0F, -3.0F, 0.0F, 3.0F, 1.5F, 1.0F)
                        .texOffs(148, 106).addBox(1.0F, 2.0F, 0.0F, 3.0F, 1.5F, 1.0F),
                PartPose.offset(-4.0F, -18.0F, -9.5F));
        p_torso.addOrReplaceChild("grade_e", CubeListBuilder.create()
                        .texOffs(98, 73).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 14.0F, 1.0F)
                        .texOffs(156, 106).addBox(-4.0F, -5.5F, 0.0F, 3.0F, 1.5F, 1.0F)
                        .texOffs(164, 106).addBox(-4.0F, 4.5F, 0.0F, 3.0F, 1.5F, 1.0F),
                PartPose.offset(4.0F, -18.0F, -9.5F));
        PartDefinition p_face = p_peito.addOrReplaceChild("face", CubeListBuilder.create()
                        .texOffs(104, 73).addBox(-6.0F, -13.0F, -2.0F, 12.0F, 13.0F, 2.0F),
                PartPose.offset(0.0F, -9.0F, -8.0F));
        p_face.addOrReplaceChild("olho_d", CubeListBuilder.create()
                        .texOffs(172, 106).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 2.0F, 0.5F),
                PartPose.offset(-3.0F, -7.5F, -2.3F));
        p_face.addOrReplaceChild("olho_e", CubeListBuilder.create()
                        .texOffs(177.0, 106).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 2.0F, 0.5F),
                PartPose.offset(3.0F, -7.5F, -2.3F));
        PartDefinition p_copa = p_peito.addOrReplaceChild("copa", CubeListBuilder.create()
                        .texOffs(76, 73).addBox(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F),
                PartPose.offset(0.0F, -9.0F, 1.0F));
        p_copa.addOrReplaceChild("copa_folhas", CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-9.0F, -7.0F, -8.0F, 18.0F, 9.0F, 16.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));
        p_peito.addOrReplaceChild("chifre_d", CubeListBuilder.create()
                        .texOffs(68, 48).addBox(-1.5F, -18.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                        .texOffs(96, 106).addBox(-10.0F, -12.0F, -1.0F, 9.0F, 2.0F, 2.0F)
                        .texOffs(204, 73).addBox(-14.0F, -20.0F, -4.0F, 8.0F, 6.0F, 8.0F),
                PartPose.offsetAndRotation(-6.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        PartDefinition p_braco_d = p_peito.addOrReplaceChild("braco_d", CubeListBuilder.create()
                        .texOffs(32, 92).addBox(-11.0F, -3.0F, -3.5F, 11.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(-11.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        PartDefinition p_antebraco_d = p_braco_d.addOrReplaceChild("antebraco_d", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 20.0F, 7.0F)
                        .texOffs(132, 73).addBox(-4.5F, 17.0F, -4.5F, 9.0F, 6.0F, 9.0F),
                PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        p_antebraco_d.addOrReplaceChild("garras_d", CubeListBuilder.create()
                        .texOffs(48, 106).addBox(-4.0F, 0.0F, -4.0F, 2.0F, 9.0F, 2.0F)
                        .texOffs(68, 92).addBox(-1.0F, 0.0F, -4.5F, 2.0F, 11.0F, 2.0F)
                        .texOffs(80, 106).addBox(2.0F, 0.0F, -4.0F, 2.0F, 8.0F, 2.0F)
                        .texOffs(56, 106).addBox(-1.0F, 0.0F, 2.5F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));
        p_peito.addOrReplaceChild("chifre_e", CubeListBuilder.create()
                        .texOffs(80, 48).addBox(-1.5F, -18.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                        .texOffs(118, 106).addBox(1.0F, -12.0F, -1.0F, 9.0F, 2.0F, 2.0F)
                        .texOffs(0, 92).addBox(6.0F, -20.0F, -4.0F, 8.0F, 6.0F, 8.0F),
                PartPose.offsetAndRotation(6.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        PartDefinition p_braco_e = p_peito.addOrReplaceChild("braco_e", CubeListBuilder.create()
                        .texOffs(76, 92).addBox(0.0F, -3.0F, -3.5F, 11.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(11.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        PartDefinition p_antebraco_e = p_braco_e.addOrReplaceChild("antebraco_e", CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 20.0F, 7.0F)
                        .texOffs(168, 73).addBox(-4.5F, 17.0F, -4.5F, 9.0F, 6.0F, 9.0F),
                PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        p_antebraco_e.addOrReplaceChild("garras_e", CubeListBuilder.create()
                        .texOffs(64, 106).addBox(-4.0F, 0.0F, -4.0F, 2.0F, 9.0F, 2.0F)
                        .texOffs(112, 92).addBox(-1.0F, 0.0F, -4.5F, 2.0F, 11.0F, 2.0F)
                        .texOffs(88, 106).addBox(2.0F, 0.0F, -4.0F, 2.0F, 8.0F, 2.0F)
                        .texOffs(72, 106).addBox(-1.0F, 0.0F, 2.5F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));
        p_tudo.addOrReplaceChild("raiz0", CubeListBuilder.create()
                        .texOffs(92, 48).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(140, 92).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(-2.1F, -5.0F, -4.7F, 0.0F, 0.35F, 0.0F));
        p_tudo.addOrReplaceChild("raiz1", CubeListBuilder.create()
                        .texOffs(130, 48).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(164, 92).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(-5.9F, -5.0F, -0.9F, 0.0F, 1.3972F, 0.0F));
        p_tudo.addOrReplaceChild("raiz2", CubeListBuilder.create()
                        .texOffs(168, 48).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(188, 92).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(-3.9F, -5.0F, 3.8F, 0.0F, 2.4444F, 0.0F));
        p_tudo.addOrReplaceChild("raiz3", CubeListBuilder.create()
                        .texOffs(206, 48).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(212, 92).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(2.1F, -5.0F, 4.7F, 0.0F, 3.49159F, 0.0F));
        p_tudo.addOrReplaceChild("raiz4", CubeListBuilder.create()
                        .texOffs(0, 73).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(0, 106).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(5.9F, -5.0F, 0.9F, 0.0F, 4.53879F, 0.0F));
        p_tudo.addOrReplaceChild("raiz5", CubeListBuilder.create()
                        .texOffs(38, 73).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 13.0F)
                        .texOffs(24, 106).addBox(-2.0F, 1.0F, -20.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(3.9F, -5.0F, -3.8F, 0.0F, 5.58599F, 0.0F));
        return LayerDefinition.create(malha, 256, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(MaeRaiz entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart tudo = root.getChild("tudo");
        ModelPart torso = tudo.getChild("torso");
        ModelPart peito = torso.getChild("peito");
        ModelPart face = peito.getChild("face");
        ModelPart bd = peito.getChild("braco_d");
        ModelPart be = peito.getChild("braco_e");
        int estado = entity.estado();
        float t = ageInTicks - entity.inicioEstado;

        // respiracao, galhos e raizes
        float folego = Mth.sin(ageInTicks * 0.06F);
        peito.y += folego * 0.6F;
        bd.zRot += folego * 0.06F;
        be.zRot -= folego * 0.06F;
        peito.getChild("copa").zRot += Mth.sin(ageInTicks * 0.04F) * 0.05F;
        face.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.3F;
        face.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.2F;
        for (int i = 0; i < 6; i++) {
            ModelPart r = tudo.getChild("raiz" + i);
            float passo = Mth.cos(limbSwing * 0.8F + i * 2.1F) * limbSwingAmount;
            r.yRot += passo * 0.35F;
            r.y -= Math.max(0.0F, passo) * 5.0F;
        }
        torso.zRot += Mth.cos(limbSwing * 0.4F) * 0.08F * limbSwingAmount;

        // o coracao pulsa; sem os nos, a grade se abre
        float pulso = 1.0F + Math.max(0.0F, Mth.sin(ageInTicks * 0.3F)) * 0.12F;
        ModelPart coracao = torso.getChild("coracao");
        coracao.xScale = pulso;
        coracao.yScale = pulso;
        if (!entity.protegida()) {
            torso.getChild("grade_d").x -= 3.5F;
            torso.getChild("grade_e").x += 3.5F;
        }

        switch (estado) {
            case MaeRaiz.DESPERTANDO -> {
                float falta = Math.max(0.0F, 1.0F - ageInTicks / 100.0F);
                tudo.y += falta * 56.0F;
                bd.zRot += falta * 1.1F;
                be.zRot -= falta * 1.1F;
            }
            case MaeRaiz.CHICOTE -> {
                float ergue = t < 14.0F ? t / 14.0F : Math.max(0.0F, 1.0F - (t - 14.0F) / 4.0F);
                float desce = t >= 14.0F ? Math.max(0.0F, 1.0F - (t - 24.0F) / 14.0F) : 0.0F;
                bd.xRot += -2.6F * ergue - 0.9F * Math.min(1.0F, desce);
                be.xRot += -2.6F * ergue - 0.9F * Math.min(1.0F, desce);
                torso.xRot += 0.25F * Math.min(1.0F, desce) - 0.15F * ergue;
            }
            case MaeRaiz.ESPINHOS -> {
                float crava = Math.min(1.0F, t / 8.0F);
                torso.xRot += 0.3F * crava;
                bd.xRot -= 0.7F * crava;
                be.xRot -= 0.7F * crava;
                bd.zRot -= 0.4F * crava;
                be.zRot += 0.4F * crava;
            }
            case MaeRaiz.SEMENTES -> {
                bd.zRot += 1.5F;
                be.zRot -= 1.5F;
                peito.getChild("copa").zRot += Mth.sin(ageInTicks * 1.3F) * 0.14F;
                peito.getChild("chifre_d").zRot += Mth.sin(ageInTicks * 1.5F) * 0.1F;
                peito.getChild("chifre_e").zRot -= Mth.sin(ageInTicks * 1.5F) * 0.1F;
            }
            case MaeRaiz.SOPRO -> {
                float puxa = t < 20.0F ? t / 20.0F : 0.0F;
                torso.xRot += t < 20.0F ? -0.25F * puxa : 0.35F;
                face.y += t >= 20.0F ? 1.5F : 0.0F;
            }
            case MaeRaiz.FLORADA -> {
                float abre = Math.min(1.0F, t / 30.0F);
                bd.zRot += 2.0F * abre;
                be.zRot -= 2.0F * abre;
                torso.xRot -= 0.2F * abre;
                float cresce = 1.0F + abre * 0.7F + Mth.sin(ageInTicks * 0.8F) * 0.1F * abre;
                coracao.xScale = cresce;
                coracao.yScale = cresce;
            }
            default -> {
                bd.xRot -= Mth.sin(attackTime * (float) Math.PI) * 1.6F;
            }
        }
    }
}
