package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Lanterna viva que flutua sobre as aguas a noite. Queima quem encosta; ferida, solta um clarao
 * que revela tudo por perto. Um frasco vazio colhe seu gel sem mata-la.
 */
public class AguaVivaCandeia extends FlyingMob {
    private Vec3 destino;
    private int recargaGel;

    public AguaVivaCandeia(EntityType<? extends AguaVivaCandeia> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 4;
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (recargaGel > 0) {
            recargaGel--;
        }
        if (destino == null || tickCount % 100 == 0 || position().distanceToSqr(destino) < 1.0D) {
            double x = getX() + random.nextInt(13) - 6;
            double z = getZ() + random.nextInt(13) - 6;
            int chao = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            double y = Mth.clamp(getY() + random.nextInt(5) - 2, chao + 1.0D, chao + 6.0D);
            destino = new Vec3(x, y, z);
        }
        Vec3 rumo = destino.subtract(position()).normalize().scale(0.012D);
        setDeltaMovement(getDeltaMovement().scale(0.92D).add(rumo).add(0.0D, Math.sin(tickCount * 0.12D) * 0.004D, 0.0D));
    }

    @Override
    public void playerTouch(Player player) {
        if (!level().isClientSide && isAlive() && !player.isCreative() && !player.isSpectator()
                && player.invulnerableTime <= 0 && player.hurt(damageSources().mobAttack(this), 2.0F)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean feriu = super.hurt(source, amount);
        if (feriu && level() instanceof ServerLevel server) {
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12.0D),
                    x -> x != this)) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
            }
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.4D, getZ(), 30, 0.2, 0.2, 0.2, 0.15);
            playSound(ModSounds.CANDEIA_PULSO.get(), 1.5F, 1.4F);
        }
        return feriu;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.GLASS_BOTTLE) || recargaGel > 0) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide) {
            recargaGel = 6000;
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack gel = new ItemStack(ModItems.GEL_CANDEIA.get());
            if (!player.getInventory().add(gel)) {
                player.drop(gel, false);
            }
            playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public static boolean podeNascer(EntityType<AguaVivaCandeia> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getLevel().isNight() && level.getBlockState(pos).isAir()
                && level.getFluidState(pos.below()).is(FluidTags.WATER);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PUFFER_FISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PUFFER_FISH_DEATH;
    }

    /** Continua existindo enquanto houver jogador a menos de 80 blocos. */
    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D;
    }
}
