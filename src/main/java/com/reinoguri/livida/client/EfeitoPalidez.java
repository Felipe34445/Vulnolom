package com.reinoguri.livida.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.reinoguri.livida.Livida;
import com.reinoguri.livida.LividaConfig;
import com.reinoguri.livida.cor.EstadoCliente;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.slf4j.Logger;

/**
 * O mundo perde a cor junto com o jogador. Usa uma cadeia de pos-processamento propria, para nao
 * brigar com os efeitos de camera do jogo, e aplica depois do mundo e da mao, antes da interface.
 */
@EventBusSubscriber(modid = Livida.MODID, value = Dist.CLIENT)
public final class EfeitoPalidez {
    private static final Logger LOG = LogUtils.getLogger();

    private static PostChain cadeia;
    private static int largura;
    private static int altura;
    private static boolean quebrado;
    private static float saturacao = 1.0F;

    private static float alvo() {
        if (!EstadoCliente.infectado) {
            return 1.0F;
        }
        return 0.05F + 0.75F * Mth.clamp(EstadoCliente.cor / 100.0F, 0.0F, 1.0F);
    }

    private static void aplicar(float ticks) {
        Minecraft mc = Minecraft.getInstance();
        saturacao = Mth.lerp(Mth.clamp(ticks * 0.08F, 0.0F, 1.0F), saturacao, alvo());
        if (quebrado || mc.level == null || saturacao > 0.99F || !LividaConfig.EFEITO_TELA.get()) {
            return;
        }
        try {
            if (cadeia == null) {
                cadeia = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(),
                        Livida.id("shaders/post/palidez.json"));
                largura = -1;
            }
            int w = mc.getWindow().getWidth();
            int h = mc.getWindow().getHeight();
            if (w != largura || h != altura) {
                cadeia.resize(w, h);
                largura = w;
                altura = h;
            }
            cadeia.setUniform("Saturation", saturacao);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            cadeia.process(ticks);
            mc.getMainRenderTarget().bindWrite(true);
            RenderSystem.enableDepthTest();
        } catch (Exception e) {
            quebrado = true;
            LOG.error("Livida: nao foi possivel aplicar o efeito de tela; ele fica desligado.", e);
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    /** Com a interface escondida (F1) o evento da interface nao dispara. */
    @SubscribeEvent
    static void depoisDoMundo(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL && mc.options.hideGui && mc.screen == null) {
            aplicar(event.getPartialTick().getGameTimeDeltaTicks());
        }
    }

    @SubscribeEvent
    static void antesDaInterface(RenderGuiEvent.Pre event) {
        event.getGuiGraphics().flush();
        aplicar(event.getPartialTick().getGameTimeDeltaTicks());
    }

    /** Ao sair do mundo, a cor volta: o proximo servidor conta o estado de novo. */
    @SubscribeEvent
    static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
        EstadoCliente.infectado = false;
        EstadoCliente.cor = 100.0F;
        saturacao = 1.0F;
    }

    /** Uma bruma leve na Mata Livida: da para ver longe, mas nunca com nitidez. */
    @SubscribeEvent
    static void bruma(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Livida.MATA || event.getType() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        float longe = event.getFarPlaneDistance();
        event.setNearPlaneDistance(longe * 0.1F);
        event.setFarPlaneDistance(longe * 0.9F);
        event.setCanceled(true);
    }

    private EfeitoPalidez() {
    }
}
