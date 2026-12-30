package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.cor.Palidez;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Livida.MODID);

    /** Nao e copiada na morte: quem renasce, renasce com cor. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Palidez>> PALIDEZ =
            ATTACHMENTS.register("palidez",
                    () -> AttachmentType.builder(() -> new Palidez()).serialize(Palidez.CODEC).build());

    private ModAttachments() {
    }
}
