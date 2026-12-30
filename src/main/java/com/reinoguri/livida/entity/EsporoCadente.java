package com.reinoguri.livida.entity;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModEntities;
import com.reinoguri.livida.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Semente da Florada: estoura no chao, fere e contagia quem estiver perto. */
public class EsporoCadente extends ThrowableItemProjectile {
    public EsporoCadente(EntityType<? extends EsporoCadente> tipo, Level level) {
        super(tipo, level);
    }

    public static EsporoCadente em(Level level, double x, double y, double z) {
        EsporoCadente esporo = ModEntities.ESPORO.get().create(level);
        esporo.setPos(x, y, z);
        return esporo;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FRUTO_PALIDO.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02D;
    }

    @Override
    protected void onHit(HitResult alvo) {
        super.onHit(alvo);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        server.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 0.3D, getZ(), 120, 1.4D, 0.6D, 1.4D, 0.05D);
        server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.5F, 0.5F);
        for (ServerPlayer p : server.players()) {
            if (distanceToSqr(p) < 9.0D && !p.isCreative() && !p.isSpectator()) {
                p.hurt(damageSources().magic(), 7.0F);
                FebreCores.tentarInfectar(p, 1.0F);
                FebreCores.alterarCor(p, -10.0F);
            }
        }
        discard();
    }
}
