package com.reinoguri.vulnolom.block;

import com.reinoguri.vulnolom.entity.NauErrante;
import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sino do porto: soprar o Apito do Contramestre junto dele chama a Nau Errante. */
public class SinoNauBlock extends Block {
    private static final VoxelShape FORMA = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D);

    public SinoNauBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.APITO.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            if (server.getDifficulty() == Difficulty.PEACEFUL) {
                player.displayClientMessage(Component.translatable("vulnolom.sino.pacifico"), true);
            } else if (!server.getEntitiesOfClass(NauErrante.class, new AABB(pos).inflate(96)).isEmpty()) {
                player.displayClientMessage(Component.translatable("vulnolom.sino.ja_chamada"), true);
            } else if (chamar(server, pos) && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean chamar(ServerLevel level, BlockPos sino) {
        NauErrante nau = ModEntities.NAU.get().create(level);
        if (nau == null) {
            return false;
        }
        Direction lado = direcaoAberta(level, sino);
        BlockPos ponto = sino.relative(lado, 10);
        int y = Math.max(sino.getY(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, ponto.getX(), ponto.getZ()));
        nau.moveTo(ponto.getX() + 0.5D, y, ponto.getZ() + 0.5D, lado.getOpposite().toYRot(), 0.0F);
        nau.emergir();
        level.addFreshEntity(nau);
        level.playSound(null, sino, ModSounds.SINO.get(), SoundSource.BLOCKS, 4.0F, 0.6F);
        return true;
    }

    /** O lado com mais chao firme a partir do sino: na arena, e sempre o do centro. */
    private static Direction direcaoAberta(ServerLevel level, BlockPos sino) {
        Direction melhor = Direction.SOUTH;
        int maior = -1;
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            int passos = 0;
            while (passos < 32) {
                BlockPos chao = sino.relative(lado, passos + 1).below();
                if (!level.getBlockState(chao).isFaceSturdy(level, chao, Direction.UP)) {
                    break;
                }
                passos++;
            }
            if (passos > maior) {
                maior = passos;
                melhor = lado;
            }
        }
        return melhor;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide) {
            level.playSound(null, pos, ModSounds.SINO.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            player.displayClientMessage(Component.translatable("vulnolom.sino.dica"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
