package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.block.ArbustoRubroBlock;
import com.reinoguri.livida.block.BraseiroBlock;
import com.reinoguri.livida.block.CoracaoAdormecidoBlock;
import com.reinoguri.livida.block.CortinaMusgoBlock;
import com.reinoguri.livida.block.FlorFantasmaBlock;
import com.reinoguri.livida.block.LembrancaBlock;
import com.reinoguri.livida.block.PlantaPalidaBlock;
import com.reinoguri.livida.block.PortalOcoBlock;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Livida.MODID);

    private static final TreeGrower PALIDO = new TreeGrower("livida_palido", Optional.empty(),
            Optional.of(ResourceKey.<ConfiguredFeature<?, ?>>create(Registries.CONFIGURED_FEATURE,
                    Livida.id("arvore_alta"))),
            Optional.empty());

    // chao e madeira
    public static final DeferredBlock<Block> RELVA = BLOCKS.registerSimpleBlock("relva_palida",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.6F).sound(SoundType.GRASS));
    public static final DeferredBlock<Block> TERRA = BLOCKS.registerSimpleBlock("terra_cinzenta",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.GRAVEL));
    public static final DeferredBlock<RotatedPillarBlock> TRONCO = BLOCKS.register("tronco_livido",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0F)
                    .sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> TABUAS = BLOCKS.registerSimpleBlock("tabuas_lividas",
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<LeavesBlock> FOLHAS = BLOCKS.register("folhas_lividas",
            () -> new LeavesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.2F)
                    .randomTicks().sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<SaplingBlock> MUDA = BLOCKS.register("muda_livida",
            () -> new SaplingBlock(PALIDO, planta().randomTicks()));

    // plantas
    public static final DeferredBlock<PlantaPalidaBlock> CAPIM = BLOCKS.register("capim_palido",
            () -> new PlantaPalidaBlock(planta().replaceable().offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<FlorFantasmaBlock> FLOR = BLOCKS.register("flor_fantasma",
            () -> new FlorFantasmaBlock(planta().offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> 4)));
    public static final DeferredBlock<ArbustoRubroBlock> ARBUSTO = BLOCKS.register("arbusto_rubro",
            () -> new ArbustoRubroBlock(planta().randomTicks()));
    public static final DeferredBlock<CortinaMusgoBlock> CORTINA = BLOCKS.register("cortina_de_musgo",
            () -> new CortinaMusgoBlock(planta().replaceable()));

    // ambar: a unica cor da mata
    public static final DeferredBlock<Block> MINERIO_AMBAR = BLOCKS.registerSimpleBlock("minerio_de_ambar",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops().lightLevel(s -> 7));
    public static final DeferredBlock<BraseiroBlock> BRASEIRO = BLOCKS.register("braseiro_de_ambar",
            () -> new BraseiroBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.5F, 1200.0F).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(s -> s.getValue(BraseiroBlock.ACESO) ? 15 : 0)));
    public static final DeferredBlock<LanternBlock> LAMPIAO = BLOCKS.register("lampiao_de_ambar",
            () -> new LanternBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F)
                    .sound(SoundType.LANTERN).lightLevel(s -> 15).noOcclusion().pushReaction(PushReaction.DESTROY)));

    // especiais
    public static final DeferredBlock<PortalOcoBlock> PORTAL = BLOCKS.register("portal_oco",
            () -> new PortalOcoBlock(BlockBehaviour.Properties.of().noCollission().strength(-1.0F, 3600000.0F)
                    .noLootTable().lightLevel(s -> 11).pushReaction(PushReaction.BLOCK).sound(SoundType.GLASS)));
    public static final DeferredBlock<CoracaoAdormecidoBlock> CORACAO = BLOCKS.register("coracao_adormecido",
            () -> new CoracaoAdormecidoBlock(BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(s -> 8)
                    .sound(SoundType.WART_BLOCK)));
    public static final DeferredBlock<Block> NO_RAIZ = BLOCKS.registerSimpleBlock("no_de_raiz",
            BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(2.5F, 1200.0F)
                    .sound(SoundType.ROOTS).noLootTable().lightLevel(s -> 10));
    public static final DeferredBlock<LembrancaBlock> TRONCO_LEMBRANCA = BLOCKS.register("tronco_lembranca",
            () -> new LembrancaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0F, 1200.0F)
                    .sound(SoundType.WOOD).noLootTable().lightLevel(s -> 9).pushReaction(PushReaction.BLOCK)));

    private static BlockBehaviour.Properties planta() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollission().instabreak()
                .sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
    }

    private ModBlocks() {
    }
}
