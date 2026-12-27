package com.reinoguri.vulnolom.client;

import com.reinoguri.vulnolom.registry.ModEffects;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;

/** A visao empalidece nas bordas e pulsa: a febre aparece na tela. */
public final class SobreposicaoFebre {
    private static final int PALIDO = 0x00E8E2D0;

    public static void desenhar(GuiGraphics graficos, DeltaTracker tempo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        MobEffectInstance febre = mc.player.getEffect(ModEffects.FEBRE);
        if (febre == null) {
            return;
        }
        float ciclo = (mc.player.tickCount + tempo.getGameTimeDeltaPartialTick(false)) * 0.08F;
        float pulso = 0.5F + 0.5F * Mth.sin(ciclo);
        int alfa = Mth.clamp((int) (45 + febre.getAmplifier() * 55 + pulso * 35), 0, 200);
        int borda = (alfa << 24) | PALIDO;
        int largura = graficos.guiWidth();
        int altura = graficos.guiHeight();
        int faixa = altura / 4;
        graficos.fillGradient(0, 0, largura, faixa, borda, PALIDO);
        graficos.fillGradient(0, altura - faixa, largura, altura, PALIDO, borda);
    }

    private SobreposicaoFebre() {
    }
}
