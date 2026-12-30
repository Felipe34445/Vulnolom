package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons proprios; o sounds.json reaproveita audios do jogo e pode ser trocado por resource pack. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, Livida.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> FEBRE_PEGAR = registrar("febre.pegar");
    public static final DeferredHolder<SoundEvent, SoundEvent> FEBRE_ALIVIO = registrar("febre.alivio");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_CRESCER = registrar("portal.crescer");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRACA = registrar("traca.asas");
    public static final DeferredHolder<SoundEvent, SoundEvent> OCO_ENGOLIR = registrar("oco.engolir");
    public static final DeferredHolder<SoundEvent, SoundEvent> OCO_CUSPIR = registrar("oco.cuspir");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERVO = registrar("cervo.chamado");
    public static final DeferredHolder<SoundEvent, SoundEvent> REFLEXO = registrar("reflexo.sussurro");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAE_DESPERTAR = registrar("mae.despertar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAE_GOLPE = registrar("mae.golpe");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAE_GEMIDO = registrar("mae.gemido");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAE_FLORADA = registrar("mae.florada");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAE_MORTE = registrar("mae.morte");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAIZ = registrar("raiz.brotar");

    private static DeferredHolder<SoundEvent, SoundEvent> registrar(String nome) {
        return SOUNDS.register(nome, () -> SoundEvent.createVariableRangeEvent(Livida.id(nome)));
    }

    private ModSounds() {
    }
}
