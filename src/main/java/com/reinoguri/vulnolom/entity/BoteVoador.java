package com.reinoguri.vulnolom.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * O navio da garrafa: voa para onde o piloto olha (W avanca, S recua, A/D deslizam). Leva um
 * passageiro. Vazio, volta para a garrafa; quem desce no ar cai devagar.
 */
public class BoteVoador extends Mob {
    private int vazio;

    public BoteVoador(EntityType<? extends BoteVoador> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.6D);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected void tickRidden(Player piloto, Vec3 input) {
        super.tickRidden(piloto, input);
        setRot(piloto.getYRot(), piloto.getXRot() * 0.4F);
        yRotO = getYRot();
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player piloto, Vec3 input) {
        return new Vec3(piloto.xxa, 0.0D, piloto.zza);
    }

    @Override
    protected float getRiddenSpeed(Player piloto) {
        return 0.6F;
    }

    @Override
    public void travel(Vec3 input) {
        Vec3 v;
        if (getControllingPassenger() instanceof Player piloto) {
            Vec3 mira = piloto.getLookAngle();
            double frente = input.z > 0.0D ? 1.0D : input.z < 0.0D ? -0.35D : 0.0D;
            Vec3 esquerda = new Vec3(mira.z, 0.0D, -mira.x).normalize().scale(input.x * 0.5D);
            Vec3 desejo = mira.scale(frente).add(esquerda).scale(0.9D);
            v = getDeltaMovement().scale(0.85D).add(desejo.scale(0.15D));
        } else {
            v = getDeltaMovement().scale(0.85D).add(0.0D, -0.004D, 0.0D);
        }
        setDeltaMovement(v);
        move(MoverType.SELF, v);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        if (!getPassengers().isEmpty()) {
            vazio = 0;
        } else if (++vazio > 40) {
            server.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.5D, getZ(), 30, 0.8, 0.4, 0.8, 0.02);
            discard();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown() && canAddPassenger(player)) {
            if (!level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(Entity passageiro) {
        return getPassengers().size() < 2;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passageiro, EntityDimensions dimensoes, float escala) {
        double atras = getPassengers().indexOf(passageiro) <= 0 ? 0.2D : -0.8D;
        return new Vec3(0.0D, 0.55D, atras).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void removePassenger(Entity passageiro) {
        super.removePassenger(passageiro);
        if (!level().isClientSide && passageiro instanceof LivingEntity vivo && vivo.isAlive()) {
            vivo.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
