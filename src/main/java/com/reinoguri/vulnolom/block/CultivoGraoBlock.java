package com.reinoguri.vulnolom.block;

import com.reinoguri.vulnolom.registry.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** O grao do Dia da Colheita. */
public class CultivoGraoBlock extends CropBlock {
    public CultivoGraoBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.SEMENTE_GRAO.get();
    }
}
