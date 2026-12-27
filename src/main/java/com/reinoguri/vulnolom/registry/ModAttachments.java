package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.febre.Infeccao;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Vulnolom.MODID);

    /** Nao e copiada na morte: quem renasce, renasce sem febre. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Infeccao>> INFECCAO =
            ATTACHMENTS.register("infeccao",
                    () -> AttachmentType.builder(() -> new Infeccao()).serialize(Infeccao.CODEC).build());

    /** De onde o navegador partiu, para a viagem de volta. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>> ORIGEM =
            ATTACHMENTS.register("origem",
                    () -> AttachmentType.builder(() -> BlockPos.ZERO).serialize(BlockPos.CODEC).copyOnDeath().build());

    private ModAttachments() {
    }
}
