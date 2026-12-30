package com.reinoguri.livida.client;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.client.model.CervoModel;
import com.reinoguri.livida.client.model.MaeRaizModel;
import com.reinoguri.livida.client.model.OcoModel;
import com.reinoguri.livida.client.model.RaizModel;
import com.reinoguri.livida.client.model.TracaModel;
import com.reinoguri.livida.client.renderer.CriaturaRenderer;
import com.reinoguri.livida.client.renderer.MaeRaizRenderer;
import com.reinoguri.livida.client.renderer.RaizRenderer;
import com.reinoguri.livida.client.renderer.ReflexoRenderer;
import com.reinoguri.livida.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Livida.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClienteSetup {
    @SubscribeEvent
    static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TracaModel.CAMADA, TracaModel::criarCamada);
        event.registerLayerDefinition(OcoModel.CAMADA, OcoModel::criarCamada);
        event.registerLayerDefinition(CervoModel.CAMADA, CervoModel::criarCamada);
        event.registerLayerDefinition(MaeRaizModel.CAMADA, MaeRaizModel::criarCamada);
        event.registerLayerDefinition(RaizModel.CAMADA, RaizModel::criarCamada);
    }

    @SubscribeEvent
    static void renderizadores(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TRACA.get(), c -> new CriaturaRenderer<>(c,
                new TracaModel(c.bakeLayer(TracaModel.CAMADA)), "traca_palida", 0.4F, false));
        event.registerEntityRenderer(ModEntities.OCO.get(), c -> new CriaturaRenderer<>(c,
                new OcoModel(c.bakeLayer(OcoModel.CAMADA)), "oco", 0.8F, true));
        event.registerEntityRenderer(ModEntities.CERVO.get(), c -> new CriaturaRenderer<>(c,
                new CervoModel(c.bakeLayer(CervoModel.CAMADA)), "cervo_lanterneiro", 0.7F, true));
        event.registerEntityRenderer(ModEntities.REFLEXO.get(), ReflexoRenderer::new);
        event.registerEntityRenderer(ModEntities.MAE_RAIZ.get(), MaeRaizRenderer::new);
        event.registerEntityRenderer(ModEntities.RAIZ.get(), RaizRenderer::new);
        event.registerEntityRenderer(ModEntities.ESPORO.get(), c -> new ThrownItemRenderer<>(c, 1.8F, false));
    }

    @SubscribeEvent
    static void dimensao(RegisterDimensionSpecialEffectsEvent event) {
        event.register(Livida.id("mata_livida"), new EfeitosDaMata());
    }

    @SubscribeEvent
    static void camadasDeTela(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, Livida.id("medidor_de_cor"), MedidorCor::desenhar);
    }

    private ClienteSetup() {
    }
}
