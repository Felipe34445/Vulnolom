package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ancora na ponta da corrente: puxa o que e leve, ou puxa voce ate o que e pesado. */
public class AncoraLancada extends ThrowableItemProjectile {
    public AncoraLancada(EntityType<? extends AncoraLancada> type, Level level) {
        super(type, level);
    }

    public AncoraLancada(Level level, LivingEntity dono) {
        super(ModEntities.ANCORA_LANCADA.get(), dono, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ANCORA.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Entity dono = getOwner();
        if (dono == null || tickCount > 24) {
            discard();
            return;
        }
        Vec3 inicio = dono.position().add(0.0D, 1.0D, 0.0D);
        Vec3 fio = position().subtract(inicio);
        int elos = (int) Math.min(30.0D, fio.length() * 1.5D);
        for (int i = 1; i < elos; i++) {
            Vec3 p = inicio.add(fio.scale(i / (double) elos));
            server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected boolean canHitEntity(Entity alvo) {
        return alvo != getOwner() && super.canHitEntity(alvo);
    }

    @Override
    protected void onHitEntity(EntityHitResult resultado) {
        super.onHitEntity(resultado);
        if (level().isClientSide || !(getOwner() instanceof Player dono)
                || !(resultado.getEntity() instanceof LivingEntity alvo)) {
            return;
        }
        if (alvo instanceof Player outro && !dono.canHarmPlayer(outro)) {
            return;
        }
        alvo.hurt(damageSources().thrown(this, dono), 16.0F);
        if (alvo instanceof NauErrante || alvo.getBbWidth() > 2.0F) {
            puxar(dono, alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D));
        } else {
            puxar(alvo, dono.position());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult resultado) {
        super.onHitBlock(resultado);
        if (!level().isClientSide && getOwner() instanceof LivingEntity dono) {
            puxar(dono, resultado.getLocation());
        }
    }

    @Override
    protected void onHit(HitResult resultado) {
        super.onHit(resultado);
        if (!level().isClientSide) {
            playSound(ModSounds.ANCORA_IMPACTO.get(), 1.0F, 1.0F);
            discard();
        }
    }

    private static void puxar(LivingEntity quem, Vec3 destino) {
        Vec3 d = destino.subtract(quem.position());
        quem.setDeltaMovement(d.normalize().scale(Math.min(2.4D, 0.5D + d.length() * 0.16D)).add(0.0D, 0.35D, 0.0D));
        quem.hurtMarked = true;
    }
}
