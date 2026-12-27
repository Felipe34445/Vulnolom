package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.entity.BalaDeCanhao;
import com.reinoguri.vulnolom.entity.BoteVoador;
import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Destampe para embarcar em um bote voador; use de novo a bordo para disparar o canhao. */
public class GarrafaNavioItem extends DicaItem {
    public GarrafaNavioItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.getVehicle() instanceof BoteVoador bote) {
                Vec3 mira = player.getLookAngle();
                BalaDeCanhao bala = new BalaDeCanhao(level, player);
                bala.setPos(bote.getX() + mira.x * 2.0D, bote.getY() + 0.8D, bote.getZ() + mira.z * 2.0D);
                bala.shoot(mira.x, mira.y, mira.z, 2.4F, 0.5F);
                level.addFreshEntity(bala);
                level.playSound(null, bote.blockPosition(), ModSounds.NAU_CANHAO.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
                player.getCooldowns().addCooldown(this, 10);
            } else if (!player.isPassenger()) {
                BoteVoador bote = ModEntities.BOTE.get().create(level);
                if (bote != null) {
                    bote.moveTo(player.getX(), player.getY() + 0.3D, player.getZ(), player.getYRot(), 0.0F);
                    level.addFreshEntity(bote);
                    player.startRiding(bote);
                    level.playSound(null, bote.blockPosition(), ModSounds.VIAGEM.get(), SoundSource.PLAYERS, 0.8F, 1.3F);
                    player.getCooldowns().addCooldown(this, 30);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
