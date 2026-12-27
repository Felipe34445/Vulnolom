package com.reinoguri.vulnolom.client;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.client.model.CadaverModel;
import com.reinoguri.vulnolom.client.model.CandeiaModel;
import com.reinoguri.vulnolom.client.model.CaranguejoModel;
import com.reinoguri.vulnolom.client.model.ChapeuModel;
import com.reinoguri.vulnolom.client.model.CupimModel;
import com.reinoguri.vulnolom.client.model.NauErranteModel;
import com.reinoguri.vulnolom.client.model.PolvoModel;
import com.reinoguri.vulnolom.client.renderer.CadaverRenderer;
import com.reinoguri.vulnolom.client.renderer.CandeiaRenderer;
import com.reinoguri.vulnolom.client.renderer.CriaturaRenderer;
import com.reinoguri.vulnolom.client.renderer.NauErranteRenderer;
import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Vulnolom.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClienteSetup {
    @SubscribeEvent
    static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CaranguejoModel.CAMADA, CaranguejoModel::criarCamada);
        event.registerLayerDefinition(PolvoModel.CAMADA, PolvoModel::criarCamada);
        event.registerLayerDefinition(CupimModel.CAMADA, CupimModel::criarCamada);
        event.registerLayerDefinition(CandeiaModel.CAMADA, CandeiaModel::criarCamada);
        event.registerLayerDefinition(NauErranteModel.CAMADA, NauErranteModel::criarCamada);
        event.registerLayerDefinition(ChapeuModel.CAMADA, ChapeuModel::criarCamada);
        event.registerLayerDefinition(CadaverModel.CAMADA, CadaverModel::criarCamada);
    }

    @SubscribeEvent
    static void renderizadores(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CARANGUEJO.get(), c -> new CriaturaRenderer<>(c,
                new CaranguejoModel(c.bakeLayer(CaranguejoModel.CAMADA)), "caranguejo_inquilino", 0.6F, 1.0F));
        event.registerEntityRenderer(ModEntities.POLVO.get(), c -> new CriaturaRenderer<>(c,
                new PolvoModel(c.bakeLayer(PolvoModel.CAMADA)), "polvo_gatuno", 0.5F, 1.0F));
        event.registerEntityRenderer(ModEntities.CUPIM.get(), c -> new CriaturaRenderer<>(c,
                new CupimModel(c.bakeLayer(CupimModel.CAMADA)), "cupim_arquivista", 0.5F, 1.0F));
        event.registerEntityRenderer(ModEntities.CANDEIA.get(), CandeiaRenderer::new);
        event.registerEntityRenderer(ModEntities.NAU.get(), NauErranteRenderer::new);
        event.registerEntityRenderer(ModEntities.CADAVER.get(), CadaverRenderer::new);
        event.registerEntityRenderer(ModEntities.BALA.get(), c -> new ThrownItemRenderer<>(c, 2.0F, false));
        event.registerEntityRenderer(ModEntities.ANCORA_LANCADA.get(), c -> new ThrownItemRenderer<>(c, 2.0F, false));
    }

    @SubscribeEvent
    static void extensoes(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private HumanoidModel<LivingEntity> chapeu;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entidade, ItemStack stack, EquipmentSlot slot,
                    HumanoidModel<?> original) {
                if (chapeu == null) {
                    chapeu = new HumanoidModel<>(
                            Minecraft.getInstance().getEntityModels().bakeLayer(ChapeuModel.CAMADA));
                }
                return chapeu;
            }
        }, ModItems.CHAPEU_NAVEGANTE.get());
    }

    @SubscribeEvent
    static void camadasDeTela(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, Vulnolom.id("febre_palida"), SobreposicaoFebre::desenhar);
    }

    private ClienteSetup() {
    }
}
