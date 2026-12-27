package com.reinoguri.vulnolom.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BushBlock;

/** Planta medicinal que Belamavia estudou tarde demais. */
public class ErvaAlvaBlock extends BushBlock {
    public static final MapCodec<ErvaAlvaBlock> CODEC = simpleCodec(ErvaAlvaBlock::new);

    public ErvaAlvaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }
}
