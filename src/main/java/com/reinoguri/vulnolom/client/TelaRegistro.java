package com.reinoguri.vulnolom.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;

/** So e carregada no cliente (chamada apenas quando level.isClientSide). */
public final class TelaRegistro {

    public static void abrir(int pagina) {
        Component titulo = Component.translatable("registro.vulnolom." + pagina + ".titulo");
        Component texto = Component.translatable("registro.vulnolom." + pagina + ".texto");
        Component folha = Component.empty().append(titulo).append("\n\n").append(texto);
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(List.of(folha))));
    }

    private TelaRegistro() {
    }
}
