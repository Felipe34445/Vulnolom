package com.reinoguri.livida.entity;

import com.reinoguri.livida.registry.ModEntities;
import com.reinoguri.livida.registry.ModSounds;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Raiz que rompe o chao: o chao treme antes, e so depois ela fere. */
public class RaizBrotante extends Entity {
    private static final EntityDataAccessor<Integer> ATRASO =
            SynchedEntityData.defineId(RaizBrotante.class, EntityDataSerializers.INT);
    public static final int DURACAO = 18;

    private UUID dono;
    private float dano;
    private boolean arremessa;

    public RaizBrotante(EntityType<? extends RaizBrotante> tipo, Level level) {
        super(tipo, level);
    }

    public static void brotar(ServerLevel level, Vec3 onde, @Nullable LivingEntity dono, int atraso, float dano,
            boolean arremessa) {
        RaizBrotante raiz = ModEntities.RAIZ.get().create(level);
        if (raiz == null) {
            return;
        }
        raiz.setPos(onde.x, onde.y, onde.z);
        raiz.setYRot(level.random.nextFloat() * 360.0F);
        raiz.dono = dono == null ? null : dono.getUUID();
        raiz.dano = dano;
        raiz.arremessa = arremessa;
        raiz.entityData.set(ATRASO, atraso);
        level.addFreshEntity(raiz);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ATRASO, 10);
    }

    public int atraso() {
        return entityData.get(ATRASO);
    }

    @Override
    public void tick() {
        super.tick();
        int atraso = atraso();
        if (level().isClientSide) {
            if (tickCount < atraso && tickCount % 3 == 0) {
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                        getX() + random.nextDouble() - 0.5D, getY() + 0.1D, getZ() + random.nextDouble() - 0.5D,
                        0.0D, 0.1D, 0.0D);
                level().addParticle(ParticleTypes.CRIMSON_SPORE, getX(), getY() + 0.3D, getZ(), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        if (tickCount == atraso + 2) {
            golpear((ServerLevel) level());
        }
        if (tickCount > atraso + DURACAO) {
            discard();
        }
    }

    private void golpear(ServerLevel level) {
        level.playSound(null, blockPosition(), ModSounds.RAIZ.get(), SoundSource.HOSTILE, 0.8F, 0.8F);
        Entity autor = dono == null ? null : level.getEntity(dono);
        DamageSource fonte = autor instanceof Player p ? level.damageSources().indirectMagic(this, p)
                : autor instanceof LivingEntity vivo ? level.damageSources().mobAttack(vivo)
                        : level.damageSources().magic();
        for (LivingEntity alvo : level.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(0.45D, 1.6D, 0.45D).move(0.0D, 1.0D, 0.0D))) {
            boolean proprio = alvo.getUUID().equals(dono)
                    || (alvo instanceof OwnableEntity bicho && dono != null && dono.equals(bicho.getOwnerUUID()));
            if (proprio || !alvo.isAlive() || alvo.isInvulnerable()
                    || (autor instanceof MaeRaiz && !(alvo instanceof Player))) {
                continue;
            }
            if (alvo.hurt(fonte, dano) && arremessa) {
                alvo.setDeltaMovement(alvo.getDeltaMovement().add(0.0D, 0.75D, 0.0D));
                alvo.hurtMarked = true;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
