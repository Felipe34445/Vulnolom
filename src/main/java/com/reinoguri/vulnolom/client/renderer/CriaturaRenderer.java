package com.reinoguri.vulnolom.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reinoguri.vulnolom.Vulnolom;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderizador comum das criaturas: um modelo, uma textura e uma escala. */
public class CriaturaRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {
    private final ResourceLocation textura;
    private final float escala;

    public CriaturaRenderer(EntityRendererProvider.Context contexto, EntityModel<T> modelo, String nome,
            float sombra, float escala) {
        super(contexto, modelo, sombra);
        this.textura = Vulnolom.id("textures/entity/" + nome + ".png");
        this.escala = escala;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textura;
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        pose.scale(escala, escala, escala);
    }
}
