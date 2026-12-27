package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Sem moradores, os caranguejos mudaram para dentro da mobilia: barris, baus e vasos.
 * Parado, parece um objeto esquecido. Recolhido, so um machado (ou picareta, no vaso) resolve.
 */
public class CaranguejoInquilino extends Monster {
    public static final int BARRIL = 0;
    public static final int BAU = 1;
    public static final int VASO = 2;

    private static final EntityDataAccessor<Integer> CASCA =
            SynchedEntityData.defineId(CaranguejoInquilino.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RECOLHIDO =
            SynchedEntityData.defineId(CaranguejoInquilino.class, EntityDataSerializers.BOOLEAN);

    private int tempoParado;
    private int tempoRetraido;
    private int recargaRetrair;

    public CaranguejoInquilino(EntityType<? extends CaranguejoInquilino> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !recolhido() && super.canUse();
            }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                alvo -> distanceToSqr(alvo) < 10.0D));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CASCA, BARRIL);
        builder.define(RECOLHIDO, false);
    }

    public int casca() {
        return entityData.get(CASCA);
    }

    public boolean recolhido() {
        return entityData.get(RECOLHIDO);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (recargaRetrair > 0) {
            recargaRetrair--;
        }
        if (tempoRetraido > 0) {
            tempoRetraido--;
            getNavigation().stop();
            entityData.set(RECOLHIDO, true);
            if (tickCount % 20 == 0) {
                heal(1.0F);
            }
            return;
        }
        LivingEntity alvo = getTarget();
        if (alvo != null && alvo.isAlive()) {
            tempoParado = 0;
            entityData.set(RECOLHIDO, false);
        } else if (recolhido()) {
            if (random.nextInt(1200) == 0) {
                entityData.set(RECOLHIDO, false);
                tempoParado = 0;
            }
        } else if (getNavigation().isDone() && ++tempoParado > 80) {
            float alinhado = Math.round(getYRot() / 90.0F) * 90.0F;
            setYRot(alinhado);
            setYBodyRot(alinhado);
            setYHeadRot(alinhado);
            entityData.set(RECOLHIDO, true);
        }
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        return tempoRetraido == 0 && super.doHurtTarget(alvo);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.getEntity() instanceof LivingEntity atacante) {
            if (recolhido()) {
                if (source.getDirectEntity() == atacante && quebraCasca(atacante.getMainHandItem())) {
                    tempoRetraido = 0;
                    recargaRetrair = 200;
                    entityData.set(RECOLHIDO, false);
                    playSound(SoundEvents.WOOD_BREAK, 1.0F, 0.8F);
                } else {
                    playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.9F);
                    amount *= 0.2F;
                }
            } else if (acertouCasco(atacante)) {
                amount *= 0.5F;
            }
        }
        boolean feriu = super.hurt(source, amount);
        if (feriu && !level().isClientSide && getHealth() < getMaxHealth() * 0.4F
                && recargaRetrair == 0 && tempoRetraido == 0) {
            tempoRetraido = 70;
            recargaRetrair = 300;
        }
        return feriu;
    }

    private boolean quebraCasca(ItemStack arma) {
        return casca() == VASO ? arma.is(ItemTags.PICKAXES) : arma.is(ItemTags.AXES);
    }

    /** O casco fica nas costas. */
    private boolean acertouCasco(LivingEntity atacante) {
        Vec3 frente = Vec3.directionFromRotation(0.0F, yBodyRot);
        Vec3 ate = atacante.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
        return frente.dot(ate) < -0.4D;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        entityData.set(CASCA, level.getRandom().nextInt(3));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Casca", casca());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CASCA, tag.getInt("Casca"));
    }

    public static boolean podeNascer(EntityType<CaranguejoInquilino> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    /** Sem isto, um Monster so nasce no escuro. */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return recolhido() ? null : ModSounds.CARANGUEJO_CLIQUE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }

    /** Continua existindo enquanto houver jogador a menos de 80 blocos. */
    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D;
    }
}
