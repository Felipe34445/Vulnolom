package com.reinoguri.livida.client;

import com.reinoguri.livida.cor.EstadoCliente;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Quanta cor ainda resta: uma barra de arco-iris que esvazia enquanto a febre avanca. */
public final class MedidorCor {
    private static final int LARGURA = 64;

    public static void desenhar(GuiGraphics g, DeltaTracker tempo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !EstadoCliente.infectado || mc.player.isSpectator()) {
            return;
        }
        float cor = Mth.clamp(EstadoCliente.cor, 0.0F, 100.0F);
        int x = 6;
        int y = g.guiHeight() - 16;
        g.fill(x - 2, y - 2, x + LARGURA + 2, y + 8, 0xC0101010);
        int cheio = Mth.ceil(LARGURA * cor / 100.0F);
        for (int i = 0; i < LARGURA; i++) {
            int rgb = Mth.hsvToRgb(i / (float) LARGURA * 0.83F, 0.75F, 0.95F);
            g.fill(x + i, y, x + i + 1, y + 6, i < cheio ? 0xFF000000 | rgb : 0xFF3A3A3A);
        }
        g.drawString(mc.font, Component.translatable("livida.hud.cor", Mth.ceil(cor)), x - 1, y - 12, 0xFFE8E4D6);
    }

    private MedidorCor() {
    }
}
