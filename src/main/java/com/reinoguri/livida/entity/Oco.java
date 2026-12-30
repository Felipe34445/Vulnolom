package com.reinoguri.livida.entity;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Parece um toco caido. Quando alguem chega perto, abre a boca e engole. La dentro nao se desce:
 * e preciso bater tres vezes para ele cuspir.
 */
public class Oco extends Monster {
    private static final EntityDataAccessor<Boolean> ACORDADO =
            SynchedEntityData.defineId(Oco.class, EntityDataSerializers.BOOLEAN);

    private int golpes;
    private int engolido;
    private int recarga;
    private boolean soltando;

    public Oco(EntityType<? extends Oco> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            public boolean canUse() {
                return acordado() && !isVehicle() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return acordado() && !isVehicle() && super.canContinueToUse();
            }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACORDADO, false);
    }

    public boolean acordado() {
        return entityData.get(ACORDADO);
    }

    /** Verdadeiro enquanto este passageiro nao pode descer. */
    public boolean prende(Entity quem) {
        return !soltando && isAlive() && quem.isAlive() && quem instanceof Player p && !p.isCreative()
                && !p.isSpectator() && getPassengers().contains(quem);
    }

    /** Deixa o passageiro bater no proprio Oco. */
    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (recarga > 0) {
            recarga--;
        }
        if (getFirstPassenger() instanceof ServerPlayer p) {
            getNavigation().stop();
            if (++engolido % 40 == 0) {
                p.hurt(damageSources().mobAttack(this), 3.0F);
                FebreCores.alterarCor(p, -3.0F);
                playSound(ModSounds.OCO_ENGOLIR.get(), 1.0F, 0.6F);
            }
            if (engolido > 600) {
                cuspir();
            }
            return;
        }
        if (tickCount % 5 != 0) {
            return;
        }
        Player perto = level().getNearestPlayer(getX(), getY(), getZ(), 3.5D, true);
        if (perto != null && !acordado()) {
            entityData.set(ACORDADO, true);
            setTarget(perto);
            playSound(ModSounds.OCO_ENGOLIR.get(), 1.0F, 0.9F);
        } else if (acordado() && getTarget() == null && perto == null) {
            entityData.set(ACORDADO, false);
        }
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        if (alvo instanceof ServerPlayer p && recarga == 0 && !isVehicle() && !p.isPassenger()) {
            engolido = 0;
            golpes = 0;
            if (p.startRiding(this, true)) {
                playSound(ModSounds.OCO_ENGOLIR.get(), 1.5F, 0.7F);
                p.displayClientMessage(Component.translatable("livida.oco.engolido"), true);
                return true;
            }
        }
        return super.doHurtTarget(alvo);
    }

    private void cuspir() {
        Entity dentro = getFirstPassenger();
        soltando = true;
        ejectPassengers();
        soltando = false;
        recarga = 100;
        if (dentro != null) {
            dentro.teleportTo(getX(), getY() + 1.6D, getZ());
            dentro.setDeltaMovement((random.nextDouble() - 0.5D) * 0.8D, 0.6D, (random.nextDouble() - 0.5D) * 0.8D);
            dentro.hurtMarked = true;
        }
        playSound(ModSounds.OCO_CUSPIR.get(), 1.5F, 0.8F);
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        boolean dentro = fonte.getEntity() != null && getPassengers().contains(fonte.getEntity());
        boolean feriu = super.hurt(fonte, quanto);
        if (feriu && !level().isClientSide) {
            entityData.set(ACORDADO, true);
            if (dentro && isAlive()) {
                ((ServerLevel) level()).sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.2D, getZ(), 30,
                        0.5D, 0.3D, 0.5D, 0.05D);
                if (++golpes >= 3) {
                    cuspir();
                }
            }
        }
        return feriu;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D && !isVehicle();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }
}
