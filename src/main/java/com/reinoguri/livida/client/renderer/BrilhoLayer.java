package com.reinoguri.livida.client.renderer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** O que acende no escuro: olhos, lanternas e o coracao. */
public class BrilhoLayer<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
    private final RenderType tipo;

    public BrilhoLayer(RenderLayerParent<T, M> pai, ResourceLocation textura) {
        super(pai);
        this.tipo = RenderType.eyes(textura);
    }

    @Override
    public RenderType renderType() {
        return tipo;
    }
}
