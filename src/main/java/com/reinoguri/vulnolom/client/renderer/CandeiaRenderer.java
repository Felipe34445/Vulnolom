package com.reinoguri.vulnolom.client.renderer;

import com.reinoguri.vulnolom.client.model.CandeiaModel;
import com.reinoguri.vulnolom.entity.AguaVivaCandeia;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;

/** A agua-viva brilha no escuro. */
public class CandeiaRenderer extends CriaturaRenderer<AguaVivaCandeia> {
    public CandeiaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new CandeiaModel(contexto.bakeLayer(CandeiaModel.CAMADA)), "agua_viva_candeia", 0.3F, 1.0F);
    }

    @Override
    protected int getBlockLightLevel(AguaVivaCandeia entity, BlockPos pos) {
        return 15;
    }
}
