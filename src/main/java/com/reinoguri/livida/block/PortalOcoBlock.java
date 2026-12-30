package com.reinoguri.livida.block;

import com.reinoguri.livida.world.PortalArvore;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;

/** O oco da arvore-porta: leva a Mata Livida e traz de volta. */
public class PortalOcoBlock extends Block implements Portal {
    public PortalOcoBlock(Properties propriedades) {
        super(propriedades);
    }

    @Override
    protected void entityInside(BlockState estado, Level level, BlockPos pos, Entity entidade) {
        if (entidade.canUsePortal(false)) {
            entidade.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entidade) {
        return entidade instanceof Player jogador && !jogador.getAbilities().invulnerable ? 30 : 1;
    }

    @Nullable
    @Override
    public DimensionTransition getPortalDestination(ServerLevel level, Entity entidade, BlockPos pos) {
        return PortalArvore.destino(level, entidade, pos);
    }

    @Override
    public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(),
                pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0D, 0.03D, 0.0D);
        if (random.nextInt(12) == 0) {
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0D, 0.01D, 0.0D);
        }
    }
}
