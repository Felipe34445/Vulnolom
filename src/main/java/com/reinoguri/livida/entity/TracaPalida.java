package com.reinoguri.livida.entity;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModSounds;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Nao fere: gruda nas costas e bebe a cor. Solta-se quando a presa entra na agua, pega fogo,
 * acende um calor por perto ou acerta um golpe. O Lampiao de Ambar na mao a espanta.
 */
public class TracaPalida extends Monster {
    private static final EntityDataAccessor<Boolean> GRUDADA =
            SynchedEntityData.defineId(TracaPalida.class, EntityDataSerializers.BOOLEAN);

    private UUID presa;
    private int tempoGrudada;
    private int recarga = 40;

    public TracaPalida(EntityType<? extends TracaPalida> tipo, Level level) {
        super(tipo, level);
        moveControl = new FlyingMoveControl(this, 20, true);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FLYING_SPEED, 0.55D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation caminho = new FlyingPathNavigation(this, level);
        caminho.setCanOpenDoors(false);
        caminho.setCanFloat(true);
        return caminho;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new Perseguir());
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GRUDADA, false);
    }

    public boolean grudada() {
        return entityData.get(GRUDADA);
    }

    private class Perseguir extends Goal {
        Perseguir() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !grudada() && recarga <= 0 && getTarget() instanceof Player p && p.isAlive()
                    && !FebreCores.seguraLampiao(p);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (getTarget() instanceof Player p) {
                getLookControl().setLookAt(p, 30.0F, 30.0F);
                getMoveControl().setWantedPosition(p.getX(), p.getEyeY(), p.getZ(), 1.0D);
                if (distanceToSqr(p.getX(), p.getEyeY() - 0.4D, p.getZ()) < 1.8D
                        && p instanceof ServerPlayer jogador && !p.isCreative()) {
                    grudar(jogador);
                }
            }
        }
    }

    private void grudar(ServerPlayer jogador) {
        presa = jogador.getUUID();
        tempoGrudada = 0;
        entityData.set(GRUDADA, true);
        noPhysics = true;
        FebreCores.infectar(jogador);
    }

    private void soltar() {
        entityData.set(GRUDADA, false);
        noPhysics = false;
        presa = null;
        recarga = 100;
        setDeltaMovement(random.nextDouble() - 0.5D, 0.5D, random.nextDouble() - 0.5D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (recarga > 0) {
            recarga--;
        }
        if (!grudada()) {
            if (getTarget() instanceof Player p && FebreCores.seguraLampiao(p) && distanceToSqr(p) < 36.0D) {
                Vec3 fuga = position().subtract(p.position()).normalize().scale(5.0D);
                getMoveControl().setWantedPosition(getX() + fuga.x, getY() + 2.0D, getZ() + fuga.z, 1.4D);
            }
            return;
        }
        if (presa == null || !(level().getPlayerByUUID(presa) instanceof ServerPlayer p) || !p.isAlive()
                || p.isCreative() || p.isSpectator() || p.isInWater() || p.isOnFire() || ++tempoGrudada > 300
                || FebreCores.seguraLampiao(p)) {
            soltar();
            return;
        }
        Vec3 costas = Vec3.directionFromRotation(0.0F, p.yBodyRot).scale(-0.35D);
        setPos(p.getX() + costas.x, p.getY() + p.getBbHeight() * 0.55D, p.getZ() + costas.z);
        setDeltaMovement(Vec3.ZERO);
        setYRot(p.yBodyRot);
        yBodyRot = p.yBodyRot;
        if (tempoGrudada % 20 == 0) {
            FebreCores.alterarCor(p, -3.0F);
            ((ServerLevel) level()).sendParticles(ParticleTypes.WHITE_ASH, getX(), getY(), getZ(), 20,
                    0.3D, 0.3D, 0.3D, 0.01D);
            playSound(ModSounds.TRACA.get(), 0.8F, 1.4F);
        }
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        boolean feriu = super.hurt(fonte, quanto);
        if (feriu && !level().isClientSide && grudada()) {
            soltar();
        }
        return feriu;
    }

    @Override
    public boolean isPushable() {
        return !grudada();
    }

    @Override
    public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean noChao, BlockState estado, BlockPos pos) {
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.TRACA.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }
}
