package com.reinoguri.livida.entity;

import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.registry.ModEntities;
import com.reinoguri.livida.registry.ModSounds;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * O que a febre tira de voce ganha corpo. Tem o seu rosto, empunha o que voce empunha e so quer a
 * voce. Destrui-lo devolve parte da cor roubada.
 */
public class ReflexoPalido extends Monster {
    private static final EntityDataAccessor<Optional<UUID>> DONO =
            SynchedEntityData.defineId(ReflexoPalido.class, EntityDataSerializers.OPTIONAL_UUID);

    public ReflexoPalido(EntityType<? extends ReflexoPalido> tipo, Level level) {
        super(tipo, level);
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                alvo -> dono() == null || alvo.getUUID().equals(dono())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DONO, Optional.empty());
    }

    @Nullable
    public UUID dono() {
        return entityData.get(DONO).orElse(null);
    }

    public void definirDono(Player p) {
        entityData.set(DONO, Optional.of(p.getUUID()));
        setCustomName(Component.translatable("entity.livida.reflexo_de", p.getName()));
        copiarArma(p);
    }

    private void copiarArma(Player p) {
        ItemStack arma = p.getMainHandItem().copyWithCount(1);
        if (!ItemStack.isSameItem(arma, getMainHandItem())) {
            setItemSlot(EquipmentSlot.MAINHAND, arma);
            setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
    }

    /** Aparece atras do dono, se ainda nao houver um reflexo dele por perto. */
    public static void manifestar(ServerLevel level, ServerPlayer p) {
        boolean jaTem = !level.getEntitiesOfClass(ReflexoPalido.class, p.getBoundingBox().inflate(64.0D),
                r -> p.getUUID().equals(r.dono())).isEmpty();
        if (jaTem || level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            return;
        }
        ReflexoPalido reflexo = ModEntities.REFLEXO.get().create(level);
        if (reflexo == null) {
            return;
        }
        BlockPos onde = atrasDe(level, p, 9.0D);
        reflexo.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, p.getYRot(), 0.0F);
        if (!level.noCollision(reflexo)) {
            return;
        }
        reflexo.finalizeSpawn(level, level.getCurrentDifficultyAt(onde), MobSpawnType.EVENT, null);
        reflexo.definirDono(p);
        level.addFreshEntity(reflexo);
        level.playSound(null, onde, ModSounds.REFLEXO.get(), reflexo.getSoundSource(), 1.5F, 0.6F);
        p.displayClientMessage(Component.translatable("livida.reflexo.surge"), true);
    }

    private static BlockPos atrasDe(ServerLevel level, Player p, double distancia) {
        Vec3 atras = Vec3.directionFromRotation(0.0F, p.getYRot()).scale(-distancia);
        BlockPos alvo = BlockPos.containing(p.getX() + atras.x, p.getY(), p.getZ() + atras.z);
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos c = alvo.above(dy);
            if (level.getBlockState(c.below()).isSolid()
                    && level.getBlockState(c).getCollisionShape(level, c).isEmpty()
                    && level.getBlockState(c.above()).getCollisionShape(level, c.above()).isEmpty()) {
                return c;
            }
        }
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, alvo);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        UUID id = dono();
        if (id == null || tickCount % 40 != 0) {
            return;
        }
        Player p = level().getPlayerByUUID(id);
        ServerLevel level = (ServerLevel) level();
        if (!(p instanceof ServerPlayer jogador) || !p.isAlive() || !FebreCores.de(jogador).infectado) {
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.0D, getZ(), 80, 0.3D, 0.8D, 0.3D, 0.02D);
            discard();
            return;
        }
        copiarArma(p);
        if (distanceToSqr(p) > 144.0D && tickCount % 120 == 0) {
            BlockPos onde = atrasDe(level, p, 5.0D);
            teleportTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D);
            playSound(ModSounds.REFLEXO.get(), 1.2F, 0.8F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && alvo instanceof ServerPlayer p) {
            FebreCores.alterarCor(p, -5.0F);
        }
        return acertou;
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        UUID id = dono();
        if (!level().isClientSide && id != null && level().getPlayerByUUID(id) instanceof ServerPlayer p) {
            FebreCores.alterarCor(p, 40.0F);
            p.displayClientMessage(Component.translatable("livida.reflexo.derrotado"), true);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (dono() != null) {
            tag.putUUID("Dono", dono());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Dono")) {
            entityData.set(DONO, Optional.of(tag.getUUID("Dono")));
        }
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 9216.0D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.REFLEXO.get();
    }
}
