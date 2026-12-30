package com.reinoguri.livida.entity;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Carrega o ultimo calor da mata nas galhadas. Quem fica por perto recupera cor; quem o fere
 * enfrenta o rebanho inteiro.
 */
public class CervoLanterneiro extends PathfinderMob {
    public CervoLanterneiro(EntityType<? extends CervoLanterneiro> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.5D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 20 != 0 || getTarget() != null) {
            return;
        }
        for (Player p : level().players()) {
            if (p instanceof ServerPlayer jogador && distanceToSqr(p) < 36.0D) {
                float antes = FebreCores.de(jogador).cor;
                FebreCores.alterarCor(jogador, 1.0F);
                if (FebreCores.de(jogador).cor > antes) {
                    ((ServerLevel) level()).sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1.0D,
                            p.getZ(), 4, 0.3D, 0.5D, 0.3D, 0.0D);
                }
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 9216.0D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CERVO.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.GOAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GOAT_DEATH;
    }
}
