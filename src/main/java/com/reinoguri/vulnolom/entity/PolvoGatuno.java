package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rouba o que voce tem na mao ou na cabeca e corre para a agua. Bata nele para recuperar.
 * Alguns ainda usam o chapeu de um antigo morador de Bravovento.
 */
public class PolvoGatuno extends Monster {
    private static final EntityDataAccessor<Boolean> CHAPEU =
            SynchedEntityData.defineId(PolvoGatuno.class, EntityDataSerializers.BOOLEAN);

    private int recargaRoubo;

    public PolvoGatuno(EntityType<? extends PolvoGatuno> type, Level level) {
        super(type, level);
        xpReward = 10;
        setPathfindingMalus(PathType.WATER, 0.0F);
        moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.2F, 0.45F, false);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new Fugir());
        goalSelector.addGoal(2, new Roubar());
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D, 40));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHAPEU, false);
    }

    public boolean temChapeu() {
        return entityData.get(CHAPEU);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(getSpeed(), input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9D));
        } else {
            super.travel(input);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (recargaRoubo > 0) {
            recargaRoubo--;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean feriu = super.hurt(source, amount);
        if (feriu && amount >= 3.0F && isAlive() && level() instanceof ServerLevel server
                && !getMainHandItem().isEmpty()) {
            spawnAtLocation(getMainHandItem().copy());
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            recargaRoubo = 400;
            server.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.5D, getZ(), 30, 0.4, 0.3, 0.4, 0.05);
        }
        return feriu;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return getMainHandItem().isEmpty();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (temChapeu() && random.nextFloat() < 0.2F) {
            spawnAtLocation(new ItemStack(ModItems.CHAPEU_NAVEGANTE.get()));
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        entityData.set(CHAPEU, level.getRandom().nextBoolean());
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Chapeu", temChapeu());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CHAPEU, tag.getBoolean("Chapeu"));
    }

    public static boolean podeNascer(EntityType<PolvoGatuno> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        boolean agua = level.getFluidState(pos).is(FluidTags.WATER) && pos.getY() > level.getSeaLevel() - 8;
        boolean areia = level.getBlockState(pos.below()).is(BlockTags.SAND) && level.getBlockState(pos).isAir();
        return agua || areia;
    }

    /** O padrao recusa nascimento dentro de liquidos. */
    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    /** Sem isto, um Monster so nasce no escuro. */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    private static boolean temAlgo(Player p) {
        return !p.getMainHandItem().isEmpty() || !p.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
    }

    private void furtar(Player vitima) {
        EquipmentSlot lugar = EquipmentSlot.MAINHAND;
        if (vitima.getMainHandItem().isEmpty()
                || (!vitima.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && random.nextBoolean())) {
            lugar = EquipmentSlot.HEAD;
        }
        ItemStack alvo = vitima.getItemBySlot(lugar);
        if (alvo.isEmpty() || EnchantmentHelper.has(alvo, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            recargaRoubo = 100;
            return;
        }
        setItemSlot(EquipmentSlot.MAINHAND, alvo.copy());
        setGuaranteedDrop(EquipmentSlot.MAINHAND);
        vitima.setItemSlot(lugar, ItemStack.EMPTY);
        setPersistenceRequired();
        playSound(ModSounds.POLVO_ROUBO.get(), 1.0F, 1.4F);
        vitima.displayClientMessage(Component.translatable("vulnolom.polvo.roubou"), true);
    }

    private class Roubar extends Goal {
        private Player vitima;

        Roubar() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (recargaRoubo > 0 || !getMainHandItem().isEmpty()) {
                return false;
            }
            vitima = level().getNearestPlayer(getX(), getY(), getZ(), 12.0D,
                    e -> e instanceof Player p && !p.isCreative() && !p.isSpectator() && temAlgo(p));
            return vitima != null;
        }

        @Override
        public boolean canContinueToUse() {
            return vitima != null && vitima.isAlive() && !vitima.isCreative() && recargaRoubo == 0
                    && getMainHandItem().isEmpty() && temAlgo(vitima) && distanceToSqr(vitima) < 256.0D;
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(vitima);
            getNavigation().moveTo(vitima, 1.15D);
            if (distanceToSqr(vitima) < 3.5D) {
                furtar(vitima);
            }
        }
    }

    private class Fugir extends Goal {
        Fugir() {
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !getMainHandItem().isEmpty();
        }

        @Override
        public void tick() {
            if (!getNavigation().isDone()) {
                return;
            }
            if (!isInWater()) {
                for (int i = 0; i < 24; i++) {
                    BlockPos p = blockPosition().offset(random.nextInt(25) - 12, random.nextInt(7) - 4,
                            random.nextInt(25) - 12);
                    if (level().getFluidState(p).is(FluidTags.WATER)) {
                        getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.35D);
                        return;
                    }
                }
            }
            Player perto = level().getNearestPlayer(PolvoGatuno.this, 24.0D);
            Vec3 destino = perto == null ? DefaultRandomPos.getPos(PolvoGatuno.this, 12, 5)
                    : DefaultRandomPos.getPosAway(PolvoGatuno.this, 16, 7, perto.position());
            if (destino != null) {
                getNavigation().moveTo(destino.x, destino.y, destino.z, 1.35D);
            }
        }
    }

    /** Continua existindo enquanto houver jogador a menos de 80 blocos. */
    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D;
    }
}
