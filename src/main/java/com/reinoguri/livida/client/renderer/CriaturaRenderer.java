package com.reinoguri.livida.client.renderer;

import com.reinoguri.livida.Livida;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderizador comum das criaturas: um modelo, uma textura e, se houver, a camada que brilha. */
public class CriaturaRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {
    private final ResourceLocation textura;

    public CriaturaRenderer(EntityRendererProvider.Context contexto, EntityModel<T> modelo, String nome,
            float sombra, boolean brilha) {
        super(contexto, modelo, sombra);
        this.textura = Livida.id("textures/entity/" + nome + ".png");
        if (brilha) {
            addLayer(new BrilhoLayer<>(this, Livida.id("textures/entity/" + nome + "_brilho.png")));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textura;
    }
}
