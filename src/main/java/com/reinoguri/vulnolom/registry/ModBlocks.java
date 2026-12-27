package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.block.ArbustoLumeBlock;
import com.reinoguri.vulnolom.block.CultivoGraoBlock;
import com.reinoguri.vulnolom.block.CupinzeiroBlock;
import com.reinoguri.vulnolom.block.ErvaAlvaBlock;
import com.reinoguri.vulnolom.block.OstraBlock;
import com.reinoguri.vulnolom.block.SinoNauBlock;
import com.reinoguri.vulnolom.block.TrelicaBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Vulnolom.MODID);

    public static final DeferredBlock<Block> ESTUQUE_VERMELHO = estuque("estuque_vermelho", MapColor.COLOR_RED);
    public static final DeferredBlock<Block> ESTUQUE_LARANJA = estuque("estuque_laranja", MapColor.COLOR_ORANGE);
    public static final DeferredBlock<Block> ESTUQUE_VERDE = estuque("estuque_verde", MapColor.COLOR_GREEN);

    public static final DeferredBlock<TrelicaBlock> TRELICA = BLOCKS.register("trelica_belamavia",
            () -> new TrelicaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F)
                    .sound(SoundType.BAMBOO_WOOD).noOcclusion()));

    public static final DeferredBlock<Block> ARGILA_PEROLADA = BLOCKS.registerSimpleBlock("argila_perolada",
            BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).strength(1.4F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> PEDRA_CAIADA = BLOCKS.registerSimpleBlock("pedra_caiada",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<OstraBlock> OSTRA = BLOCKS.register("ostra",
            () -> new OstraBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.8F)
                    .sound(SoundType.BONE_BLOCK).noOcclusion()));

    public static final DeferredBlock<ErvaAlvaBlock> ERVA_ALVA = BLOCKS.register("erva_alva",
            () -> new ErvaAlvaBlock(planta().offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final DeferredBlock<ArbustoLumeBlock> ARBUSTO_LUME = BLOCKS.register("arbusto_lume",
            () -> new ArbustoLumeBlock(planta().randomTicks()
                    .lightLevel(estado -> estado.getValue(ArbustoLumeBlock.IDADE) == 2 ? 10 : 0)));

    public static final DeferredBlock<CultivoGraoBlock> CULTIVO_GRAO = BLOCKS.register("cultivo_grao",
            () -> new CultivoGraoBlock(planta().randomTicks().sound(SoundType.CROP)));

    public static final DeferredBlock<CupinzeiroBlock> CUPINZEIRO = BLOCKS.register("cupinzeiro",
            () -> new CupinzeiroBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(1.2F).sound(SoundType.PACKED_MUD).randomTicks()));

    public static final DeferredBlock<SinoNauBlock> SINO_NAU = BLOCKS.register("sino_nau",
            () -> new SinoNauBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(30.0F, 1200.0F)
                    .sound(SoundType.ANVIL).noOcclusion().requiresCorrectToolForDrops()));

    public static final DeferredBlock<LanternBlock> LANTERNA_CANDEIA = BLOCKS.register("lanterna_candeia",
            () -> new LanternBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F)
                    .sound(SoundType.LANTERN).lightLevel(estado -> 15).noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));

    private static DeferredBlock<Block> estuque(String nome, MapColor cor) {
        return BLOCKS.registerSimpleBlock(nome, BlockBehaviour.Properties.of().mapColor(cor).strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops());
    }

    private static BlockBehaviour.Properties planta() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak()
                .sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
    }

    private ModBlocks() {
    }
}
