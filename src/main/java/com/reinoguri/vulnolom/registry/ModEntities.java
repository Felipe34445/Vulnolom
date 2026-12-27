package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.AguaVivaCandeia;
import com.reinoguri.vulnolom.entity.AncoraLancada;
import com.reinoguri.vulnolom.entity.BalaDeCanhao;
import com.reinoguri.vulnolom.entity.BoteVoador;
import com.reinoguri.vulnolom.entity.Cadaver;
import com.reinoguri.vulnolom.entity.CaranguejoInquilino;
import com.reinoguri.vulnolom.entity.CupimArquivista;
import com.reinoguri.vulnolom.entity.NauErrante;
import com.reinoguri.vulnolom.entity.PolvoGatuno;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Vulnolom.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<CaranguejoInquilino>> CARANGUEJO =
            registrar("caranguejo_inquilino", EntityType.Builder
                    .<CaranguejoInquilino>of(CaranguejoInquilino::new, MobCategory.MONSTER)
                    .sized(0.95F, 0.95F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<PolvoGatuno>> POLVO =
            registrar("polvo_gatuno", EntityType.Builder
                    .<PolvoGatuno>of(PolvoGatuno::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.9F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<CupimArquivista>> CUPIM =
            registrar("cupim_arquivista", EntityType.Builder
                    .<CupimArquivista>of(CupimArquivista::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.6F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<AguaVivaCandeia>> CANDEIA =
            registrar("agua_viva_candeia", EntityType.Builder
                    .<AguaVivaCandeia>of(AguaVivaCandeia::new, MobCategory.AMBIENT)
                    .sized(0.8F, 0.9F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<NauErrante>> NAU =
            registrar("nau_errante", EntityType.Builder
                    .<NauErrante>of(NauErrante::new, MobCategory.MONSTER)
                    .sized(4.5F, 4.0F).fireImmune().clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<BalaDeCanhao>> BALA =
            registrar("bala_canhao", EntityType.Builder
                    .<BalaDeCanhao>of(BalaDeCanhao::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2));

    public static final DeferredHolder<EntityType<?>, EntityType<AncoraLancada>> ANCORA_LANCADA =
            registrar("ancora_lancada", EntityType.Builder
                    .<AncoraLancada>of(AncoraLancada::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(8).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<BoteVoador>> BOTE =
            registrar("bote_voador", EntityType.Builder
                    .<BoteVoador>of(BoteVoador::new, MobCategory.MISC)
                    .sized(1.8F, 0.8F).clientTrackingRange(10).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<Cadaver>> CADAVER =
            registrar("cadaver", EntityType.Builder
                    .<Cadaver>of(Cadaver::new, MobCategory.MISC)
                    .sized(1.4F, 0.4F).clientTrackingRange(8));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registrar(String nome,
            EntityType.Builder<T> construtor) {
        return ENTITIES.register(nome, () -> construtor.build(nome));
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CARANGUEJO.get(), CaranguejoInquilino.atributos().build());
        event.put(POLVO.get(), PolvoGatuno.atributos().build());
        event.put(CUPIM.get(), CupimArquivista.atributos().build());
        event.put(CANDEIA.get(), AguaVivaCandeia.atributos().build());
        event.put(NAU.get(), NauErrante.atributos().build());
        event.put(BOTE.get(), BoteVoador.atributos().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CARANGUEJO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CaranguejoInquilino::podeNascer, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(POLVO.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PolvoGatuno::podeNascer, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CUPIM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CupimArquivista::podeNascer, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CANDEIA.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AguaVivaCandeia::podeNascer, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private ModEntities() {
    }
}
