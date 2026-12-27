package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons proprios; o sounds.json aponta para audios do jogo e pode ser trocado por resource pack. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Vulnolom.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> TOSSE = registrar("febre.tosse");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALIVIO = registrar("febre.alivio");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO = registrar("nau.sino");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANCORA_ARREMESSO = registrar("ancora.arremesso");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANCORA_IMPACTO = registrar("ancora.impacto");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAU_RUGIDO = registrar("nau.rugido");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAU_CANHAO = registrar("nau.canhao");
    public static final DeferredHolder<SoundEvent, SoundEvent> NAU_MORTE = registrar("nau.morte");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARANGUEJO_CLIQUE = registrar("caranguejo.clique");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUPIM_ROER = registrar("cupim.roer");
    public static final DeferredHolder<SoundEvent, SoundEvent> POLVO_ROUBO = registrar("polvo.roubo");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANDEIA_PULSO = registrar("candeia.pulso");
    public static final DeferredHolder<SoundEvent, SoundEvent> VIAGEM = registrar("viagem.nevoa");

    private static DeferredHolder<SoundEvent, SoundEvent> registrar(String nome) {
        return SOUNDS.register(nome, () -> SoundEvent.createVariableRangeEvent(Vulnolom.id(nome)));
    }

    private ModSounds() {
    }
}
