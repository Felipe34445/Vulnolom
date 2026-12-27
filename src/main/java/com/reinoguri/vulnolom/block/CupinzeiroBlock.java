package com.reinoguri.vulnolom.block;

import com.reinoguri.vulnolom.entity.CupimArquivista;
import com.reinoguri.vulnolom.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Ninho dos cupins que comeram a Biblioteca de Registros. */
public class CupinzeiroBlock extends Block {
    public CupinzeiroBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getEntitiesOfClass(CupimArquivista.class,
                new AABB(pos).inflate(12)).size() < 3) {
            soltar(level, pos.above());
        }
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp) {
        super.spawnAfterBreak(state, level, pos, tool, dropXp);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
                && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            soltar(level, pos);
        }
    }

    private static void soltar(ServerLevel level, BlockPos pos) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return;
        }
        CupimArquivista cupim = ModEntities.CUPIM.get().create(level);
        if (cupim != null) {
            cupim.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(cupim);
        }
    }
}
