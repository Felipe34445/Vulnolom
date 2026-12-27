package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Os cupins que devoraram os arquivos de Belamavia cresceram. Roem madeira, estragam ferramentas de
 * madeira e perseguem quem carrega papel. No casco levam paginas que nao terminaram de comer.
 */
public class CupimArquivista extends Monster {
    private int roidos;
    private int digestao;

    public CupimArquivista(EntityType<? extends CupimArquivista> type, Level level) {
        super(type, level);
        xpReward = 7;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        goalSelector.addGoal(3, new Roer());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                alvo -> carregaPapelOuMadeira(alvo)));
    }

    private static boolean deMadeira(ItemStack stack) {
        return stack.is(Items.SHIELD)
                || (stack.getItem() instanceof TieredItem ferramenta && ferramenta.getTier() == Tiers.WOOD);
    }

    private static boolean carregaPapelOuMadeira(LivingEntity alvo) {
        for (InteractionHand mao : InteractionHand.values()) {
            ItemStack s = alvo.getItemInHand(mao);
            if (s.is(Items.PAPER) || s.is(Items.BOOK) || s.is(Items.WRITABLE_BOOK) || s.is(Items.WRITTEN_BOOK)
                    || s.is(Items.MAP) || s.is(ModItems.REGISTRO.get()) || deMadeira(s)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && alvo instanceof Player p) {
            for (InteractionHand mao : InteractionHand.values()) {
                ItemStack item = p.getItemInHand(mao);
                if (deMadeira(item)) {
                    item.hurtAndBreak(12, p, LivingEntity.getSlotForHand(mao));
                }
            }
        }
        return acertou;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (digestao > 0) {
            digestao--;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (roidos > 0 && random.nextInt(8) < roidos) {
            spawnAtLocation(new ItemStack(ModItems.REGISTRO.get()));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Roidos", roidos);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        roidos = tag.getInt("Roidos");
    }

    public static boolean podeNascer(EntityType<CupimArquivista> type, ServerLevelAccessor level,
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
        return ModSounds.CUPIM_ROER.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    private class Roer extends MoveToBlockGoal {
        private int mastigando;

        Roer() {
            super(CupimArquivista.this, 1.0D, 6, 3);
        }

        @Override
        public boolean canUse() {
            return digestao == 0 && roidos < 8 && VulnolomConfig.CUPIM_ROI.get()
                    && EventHooks.canEntityGrief(level(), CupimArquivista.this) && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return digestao == 0 && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            mastigando = 0;
        }

        @Override
        public double acceptedDistance() {
            return 2.0D;
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState s = level.getBlockState(pos);
            return s.is(Blocks.BOOKSHELF) || s.is(BlockTags.PLANKS) || s.is(BlockTags.LOGS)
                    || s.is(BlockTags.WOODEN_STAIRS) || s.is(BlockTags.WOODEN_SLABS)
                    || s.is(BlockTags.WOODEN_DOORS) || s.is(BlockTags.WOODEN_FENCES);
        }

        @Override
        public void tick() {
            super.tick();
            if (!isReachedTarget() || !isValidTarget(level(), blockPos)) {
                return;
            }
            if (mastigando % 10 == 0) {
                playSound(ModSounds.CUPIM_ROER.get(), 1.0F, 1.2F);
            }
            if (++mastigando >= 40) {
                level().destroyBlock(blockPos, false, CupimArquivista.this);
                roidos++;
                heal(3.0F);
                digestao = 400;
            }
        }
    }

    /** Continua existindo enquanto houver jogador a menos de 80 blocos. */
    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 6400.0D;
    }
}
