package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BalaDeCanhao extends ThrowableItemProjectile {
    public BalaDeCanhao(EntityType<? extends BalaDeCanhao> type, Level level) {
        super(type, level);
    }

    public BalaDeCanhao(Level level, LivingEntity dono) {
        super(ModEntities.BALA.get(), dono, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BALA_CANHAO.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        } else if (tickCount > 200) {
            discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity alvo) {
        if (getOwner() instanceof NauErrante
                && (alvo instanceof NauErrante || alvo instanceof CaranguejoInquilino)) {
            return false;
        }
        return super.canHitEntity(alvo);
    }

    @Override
    protected void onHitEntity(EntityHitResult resultado) {
        super.onHitEntity(resultado);
        if (!level().isClientSide) {
            resultado.getEntity().hurt(damageSources().thrown(this, getOwner()),
                    getOwner() instanceof NauErrante ? 14.0F : 20.0F);
        }
    }

    @Override
    protected void onHit(HitResult resultado) {
        super.onHit(resultado);
        if (!level().isClientSide) {
            level().explode(getOwner(), getX(), getY(), getZ(), 2.0F, Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
