package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.entity.CervoLanterneiro;
import com.reinoguri.livida.entity.EsporoCadente;
import com.reinoguri.livida.entity.MaeRaiz;
import com.reinoguri.livida.entity.Oco;
import com.reinoguri.livida.entity.RaizBrotante;
import com.reinoguri.livida.entity.ReflexoPalido;
import com.reinoguri.livida.entity.TracaPalida;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Livida.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TracaPalida>> TRACA =
            ENTITIES.register("traca_palida", () -> EntityType.Builder.of(TracaPalida::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F).clientTrackingRange(8).build("traca_palida"));
    public static final DeferredHolder<EntityType<?>, EntityType<Oco>> OCO =
            ENTITIES.register("oco", () -> EntityType.Builder.of(Oco::new, MobCategory.MONSTER)
                    .sized(1.4F, 1.5F).passengerAttachments(0.25F).clientTrackingRange(8).build("oco"));
    public static final DeferredHolder<EntityType<?>, EntityType<CervoLanterneiro>> CERVO =
            ENTITIES.register("cervo_lanterneiro", () -> EntityType.Builder
                    .of(CervoLanterneiro::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.8F).clientTrackingRange(10).build("cervo_lanterneiro"));
    public static final DeferredHolder<EntityType<?>, EntityType<ReflexoPalido>> REFLEXO =
            ENTITIES.register("reflexo_palido", () -> EntityType.Builder.of(ReflexoPalido::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(8).build("reflexo_palido"));
    public static final DeferredHolder<EntityType<?>, EntityType<MaeRaiz>> MAE_RAIZ =
            ENTITIES.register("mae_raiz", () -> EntityType.Builder.of(MaeRaiz::new, MobCategory.MONSTER)
                    .sized(3.0F, 6.0F).eyeHeight(4.4F).clientTrackingRange(12).build("mae_raiz"));
    public static final DeferredHolder<EntityType<?>, EntityType<RaizBrotante>> RAIZ =
            ENTITIES.register("raiz_brotante", () -> EntityType.Builder.<RaizBrotante>of(RaizBrotante::new, MobCategory.MISC)
                    .sized(0.9F, 0.2F).clientTrackingRange(8).updateInterval(2).build("raiz_brotante"));
    public static final DeferredHolder<EntityType<?>, EntityType<EsporoCadente>> ESPORO =
            ENTITIES.register("esporo_cadente", () -> EntityType.Builder.<EsporoCadente>of(EsporoCadente::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(8).updateInterval(2).build("esporo_cadente"));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TRACA.get(), TracaPalida.atributos().build());
        event.put(OCO.get(), Oco.atributos().build());
        event.put(CERVO.get(), CervoLanterneiro.atributos().build());
        event.put(REFLEXO.get(), ReflexoPalido.atributos().build());
        event.put(MAE_RAIZ.get(), MaeRaiz.atributos().build());
    }

    private ModEntities() {
    }
}
