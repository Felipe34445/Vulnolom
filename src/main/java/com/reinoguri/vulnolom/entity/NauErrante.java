package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.registry.ModEntities;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/**
 * A Nau Errante: um caranguejo-eremita colossal que fez de um dos grandes navios desaparecidos de
 * Bravovento a sua concha.
 *
 * <p>Fases: 1) nau armada; 2) casco rachado (ancora, mare, investida); 3) sem abrigo.
 * Contrajogo: pule a mare, quebre a linha de visao contra a ancora e faca a investida bater em uma
 * parede de 3 blocos para atordoar o chefe.
 */
public class NauErrante extends Monster {
    public static final int LIVRE = 0;
    public static final int EMERGINDO = 1;
    public static final int CANHAO = 2;
    public static final int ANCORA = 3;
    public static final int MARE = 4;
    public static final int INVESTIDA = 5;
    public static final int ATORDOADA = 6;
    public static final int ABANDONANDO = 7;

    private static final EntityDataAccessor<Integer> ESTADO =
            SynchedEntityData.defineId(NauErrante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FASE =
            SynchedEntityData.defineId(NauErrante.class, EntityDataSerializers.INT);
    private static final ResourceLocation SEM_ABRIGO = Vulnolom.id("nau_sem_abrigo");

    private final ServerBossEvent barra = new ServerBossEvent(
            Component.translatable("entity.vulnolom.nau_errante"),
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_12);
    private final Set<UUID> atingidos = new HashSet<>();
    private int relogio;
    private int recarga = 60;
    private int semAlvos;
    private Vec3 rumoInvestida = Vec3.ZERO;
    private LivingEntity presaDaAncora;

    /** Somente no cliente: tick em que o estado atual comecou, para as animacoes. */
    public int inicioEstado;

    public NauErrante(EntityType<? extends NauErrante> type, Level level) {
        super(type, level);
        xpReward = 6000;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.STEP_HEIGHT, 2.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true) {
            @Override
            public boolean canUse() {
                return estado() == LIVRE && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return estado() == LIVRE && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, LIVRE);
        builder.define(FASE, 1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ESTADO.equals(key)) {
            inicioEstado = tickCount;
        }
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public int fase() {
        return entityData.get(FASE);
    }

    private void mudar(int estado) {
        entityData.set(ESTADO, estado);
        relogio = 0;
    }

    public void emergir() {
        aplicarVida();
        mudar(EMERGINDO);
    }

    private void aplicarVida() {
        AttributeInstance vida = getAttribute(Attributes.MAX_HEALTH);
        if (vida != null) {
            vida.setBaseValue(VulnolomConfig.VIDA_CHEFE.get());
            setHealth(getMaxHealth());
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        aplicarVida();
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    // ------------------------------------------------------------------ cerebro

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        relogio++;
        barra.setProgress(getHealth() / getMaxHealth());

        List<Player> jogadores = jogadoresPerto(48.0D);
        if (jogadores.isEmpty()) {
            if (++semAlvos == 600) {
                recompor();
            }
        } else {
            semAlvos = 0;
        }

        atualizarFase(level);
        if (fase() == 3 && tickCount % 20 == 0) {
            enfurecer();
        }
        if (tickCount % 5 == 0) {
            romperObstaculos(level);
        }

        switch (estado()) {
            case EMERGINDO -> emergindo(level);
            case CANHAO -> canhao(level);
            case ANCORA -> ancora(level);
            case MARE -> mare(level);
            case INVESTIDA -> investida(level);
            case ATORDOADA -> atordoada(level);
            case ABANDONANDO -> abandonando(level);
            default -> escolherAtaque();
        }
    }

    private List<Player> jogadoresPerto(double raio) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(raio),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private void atualizarFase(ServerLevel level) {
        float fracao = getHealth() / getMaxHealth();
        if (fase() == 1 && fracao <= 0.66F) {
            entityData.set(FASE, 2);
            playSound(ModSounds.NAU_RUGIDO.get(), 4.0F, 0.8F);
            chamarTripulacao(level, 3);
            anunciar("vulnolom.nau.fase2");
        } else if (fase() == 2 && fracao <= 0.33F) {
            entityData.set(FASE, 3);
            mudar(ABANDONANDO);
            anunciar("vulnolom.nau.fase3");
        }
    }

    private void anunciar(String chave) {
        for (Player p : jogadoresPerto(48.0D)) {
            p.displayClientMessage(Component.translatable(chave), false);
        }
    }

    private void escolherAtaque() {
        LivingEntity alvo = getTarget();
        if (alvo == null || !alvo.isAlive() || --recarga > 0) {
            return;
        }
        double distancia = distanceTo(alvo);
        int sorte = random.nextInt(100);
        boolean longeOuAlto = distancia > 12.0D || alvo.getY() > getY() + 5.0D;
        if (longeOuAlto && sorte < 45) {
            mudar(ANCORA);
        } else if (distancia > 6.0D && sorte < 70) {
            mudar(fase() == 3 && random.nextBoolean() ? INVESTIDA : CANHAO);
        } else if (fase() >= 2 && sorte < 85) {
            mudar(random.nextBoolean() ? MARE : INVESTIDA);
        } else if (distancia > 4.0D) {
            mudar(INVESTIDA);
        } else {
            mudar(fase() >= 2 ? MARE : CANHAO);
        }
        recarga = fase() == 3 ? 30 : fase() == 2 ? 50 : 70;
    }

    private void emergindo(ServerLevel level) {
        getNavigation().stop();
        level.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.5D, getZ(), 40, 2.5, 0.5, 2.5, 0.2);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 6, 2.0, 1.0, 2.0, 0.02);
        if (relogio == 2) {
            playSound(ModSounds.NAU_RUGIDO.get(), 4.0F, 0.6F);
        }
        if (relogio > 80) {
            mudar(LIVRE);
        }
    }

    private void canhao(ServerLevel level) {
        getNavigation().stop();
        LivingEntity alvo = getTarget();
        if (alvo == null) {
            mudar(LIVRE);
            return;
        }
        encarar(alvo);
        if (relogio == 1) {
            playSound(ModSounds.SINO.get(), 3.0F, 0.8F);
        }
        if (fase() < 3) {
            int intervalo = fase() == 2 ? 5 : 8;
            if (relogio >= 20 && relogio % intervalo == 0) {
                disparar(level, alvo);
            }
        } else if (relogio % 6 == 0) {
            for (Player p : jogadoresPerto(40.0D)) {
                destroco(level, p);
            }
        }
        if (relogio > 50) {
            mudar(LIVRE);
        }
    }

    private void disparar(ServerLevel level, LivingEntity alvo) {
        Vec3 frente = Vec3.directionFromRotation(0.0F, yBodyRot);
        Vec3 lado = new Vec3(-frente.z, 0.0D, frente.x).scale(random.nextBoolean() ? 2.2D : -2.2D);
        Vec3 saida = position().add(lado).add(0.0D, 3.2D, 0.0D);
        Vec3 dir = alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D).subtract(saida);
        double horizontal = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        BalaDeCanhao bala = new BalaDeCanhao(level, this);
        bala.setPos(saida.x, saida.y, saida.z);
        bala.shoot(dir.x, dir.y + horizontal * 0.09D, dir.z, 1.6F, 2.0F);
        level.addFreshEntity(bala);
        playSound(ModSounds.NAU_CANHAO.get(), 3.0F, 0.8F);
    }

    /** Fase 3: o que sobrou da nau cai do ceu. A fumaca no chao avisa onde. */
    private void destroco(ServerLevel level, Player alvo) {
        double x = alvo.getX() + (random.nextDouble() - 0.5D) * 7.0D;
        double z = alvo.getZ() + (random.nextDouble() - 0.5D) * 7.0D;
        BalaDeCanhao bala = new BalaDeCanhao(level, this);
        bala.setPos(x, alvo.getY() + 14.0D, z);
        bala.setDeltaMovement(0.0D, -0.35D, 0.0D);
        level.addFreshEntity(bala);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, alvo.getY() + 0.1D, z, 14, 0.5, 0.05, 0.5, 0.01);
    }

    private void ancora(ServerLevel level) {
        getNavigation().stop();
        if (relogio == 1) {
            presaDaAncora = null;
            double maior = -1.0D;
            for (Player p : jogadoresPerto(40.0D)) {
                if (distanceToSqr(p) > maior) {
                    maior = distanceToSqr(p);
                    presaDaAncora = p;
                }
            }
            playSound(ModSounds.ANCORA_ARREMESSO.get(), 3.0F, 0.5F);
        }
        LivingEntity presa = presaDaAncora;
        if (presa == null || !presa.isAlive() || distanceToSqr(presa) > 48.0D * 48.0D) {
            mudar(LIVRE);
            return;
        }
        encarar(presa);
        if (relogio < 30 && relogio % 3 == 0) {
            Vec3 inicio = position().add(0.0D, 3.0D, 0.0D);
            Vec3 passo = presa.position().add(0.0D, 1.0D, 0.0D).subtract(inicio).scale(1.0D / 20.0D);
            for (int i = 1; i <= 20; i++) {
                Vec3 p = inicio.add(passo.scale(i));
                level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        // Esconder-se atras de algo solido faz a ancora errar.
        if (relogio == 30 && hasLineOfSight(presa)) {
            Vec3 puxao = position().add(0.0D, 1.0D, 0.0D).subtract(presa.position());
            if (presa instanceof Player p) {
                p.stopFallFlying();
            }
            presa.hurt(damageSources().mobAttack(this), 8.0F);
            presa.setDeltaMovement(puxao.normalize().scale(Math.min(2.8D, 0.6D + puxao.length() * 0.11D))
                    .add(0.0D, 0.35D, 0.0D));
            presa.hurtMarked = true;
            playSound(ModSounds.ANCORA_IMPACTO.get(), 3.0F, 0.7F);
        }
        if (relogio > 40) {
            mudar(LIVRE);
        }
    }

    private void mare(ServerLevel level) {
        getNavigation().stop();
        if (relogio == 1) {
            atingidos.clear();
            setDeltaMovement(0.0D, 0.9D, 0.0D);
            hasImpulse = true;
            playSound(ModSounds.NAU_RUGIDO.get(), 3.0F, 1.1F);
        }
        if (relogio == 24) {
            playSound(ModSounds.ANCORA_IMPACTO.get(), 4.0F, 0.4F);
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 12, 2.5, 0.2, 2.5, 0.0);
        }
        if (relogio < 24) {
            return;
        }
        double raio = 2.0D + (relogio - 24) * 0.6D;
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2.0D / 48.0D;
            level.sendParticles(ParticleTypes.SPLASH, getX() + Math.cos(a) * raio, getY() + 0.3D,
                    getZ() + Math.sin(a) * raio, 3, 0.1, 0.2, 0.1, 0.1);
        }
        for (LivingEntity alvo : level.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(raio + 1.0D, 3.0D, raio + 1.0D), this::inimigo)) {
            double dx = alvo.getX() - getX();
            double dz = alvo.getZ() - getZ();
            double d = Math.sqrt(dx * dx + dz * dz);
            if (Math.abs(d - raio) < 1.0D && (alvo.onGround() || alvo.isInWater())
                    && atingidos.add(alvo.getUUID())) {
                alvo.hurt(damageSources().mobAttack(this), 14.0F);
                alvo.push(0.0D, 0.8D, 0.0D);
                alvo.hurtMarked = true;
            }
        }
        if (raio > 16.0D) {
            mudar(LIVRE);
        }
    }

    private boolean inimigo(LivingEntity e) {
        return e != this && !(e instanceof CaranguejoInquilino);
    }

    private void investida(ServerLevel level) {
        getNavigation().stop();
        LivingEntity alvo = getTarget();
        if (relogio < 24) {
            if (relogio == 1) {
                atingidos.clear();
                rumoInvestida = Vec3.directionFromRotation(0.0F, yBodyRot);
                playSound(ModSounds.NAU_RUGIDO.get(), 3.0F, 1.4F);
            }
            if (alvo != null && relogio < 18) {
                encarar(alvo);
                rumoInvestida = alvo.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            }
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3D, getZ(), 6, 2.0, 0.1, 2.0, 0.02);
            return;
        }
        double velocidade = fase() == 3 ? 0.95D : 0.75D;
        setDeltaMovement(rumoInvestida.x * velocidade, getDeltaMovement().y, rumoInvestida.z * velocidade);
        hasImpulse = true;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5D),
                this::inimigo)) {
            if (atingidos.add(e.getUUID()) && e.hurt(damageSources().mobAttack(this), 22.0F)) {
                e.push(rumoInvestida.x * 1.5D, 0.6D, rumoInvestida.z * 1.5D);
                e.hurtMarked = true;
            }
        }
        if (horizontalCollision && relogio > 26) {
            playSound(SoundEvents.ANVIL_LAND, 3.0F, 0.5F);
            setDeltaMovement(Vec3.ZERO);
            mudar(ATORDOADA);
        } else if (relogio > 52) {
            mudar(LIVRE);
        }
    }

    private void atordoada(ServerLevel level) {
        getNavigation().stop();
        if (relogio % 5 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 4.2D, getZ(), 5, 1.0, 0.2, 1.0, 0.02);
        }
        if (relogio > 70) {
            mudar(LIVRE);
        }
    }

    private void abandonando(ServerLevel level) {
        getNavigation().stop();
        if (relogio % 6 == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 3.0D, getZ(), 3, 1.8, 1.2, 1.8, 0.0);
            playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 3.0F, 0.6F);
        }
        if (relogio == 40) {
            playSound(ModSounds.NAU_RUGIDO.get(), 5.0F, 0.5F);
            chamarTripulacao(level, 3);
        }
        if (relogio > 60) {
            enfurecer();
            mudar(LIVRE);
        }
    }

    private void enfurecer() {
        AttributeInstance passo = getAttribute(Attributes.MOVEMENT_SPEED);
        if (passo != null) {
            passo.addOrUpdateTransientModifier(new AttributeModifier(SEM_ABRIGO, 0.5D,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private void recompor() {
        setHealth(getMaxHealth());
        entityData.set(FASE, 1);
        AttributeInstance passo = getAttribute(Attributes.MOVEMENT_SPEED);
        if (passo != null) {
            passo.removeModifier(SEM_ABRIGO);
        }
        setTarget(null);
        mudar(LIVRE);
    }

    private void encarar(LivingEntity alvo) {
        float yaw = (float) (Mth.atan2(alvo.getZ() - getZ(), alvo.getX() - getX()) * (180.0D / Math.PI)) - 90.0F;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    private void chamarTripulacao(ServerLevel level, int quantos) {
        for (int i = 0; i < quantos; i++) {
            CaranguejoInquilino marujo = ModEntities.CARANGUEJO.get().create(level);
            if (marujo == null) {
                continue;
            }
            double a = random.nextDouble() * Math.PI * 2.0D;
            marujo.moveTo(getX() + Math.cos(a) * 4.0D, getY() + 0.5D, getZ() + Math.sin(a) * 4.0D,
                    random.nextFloat() * 360.0F, 0.0F);
            EventHooks.finalizeMobSpawn(marujo, level, level.getCurrentDifficultyAt(marujo.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null);
            marujo.setTarget(getTarget());
            level.addFreshEntity(marujo);
        }
    }

    private void romperObstaculos(ServerLevel level) {
        if (!EventHooks.canEntityGrief(level, this)) {
            return;
        }
        AABB caixa = getBoundingBox().inflate(0.5D, 0.0D, 0.5D);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(caixa.minX), Mth.floor(caixa.minY + 0.6D),
                Mth.floor(caixa.minZ), Mth.floor(caixa.maxX), Mth.floor(caixa.maxY), Mth.floor(caixa.maxZ))) {
            BlockState s = level.getBlockState(pos);
            if (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || s.is(BlockTags.PLANKS) || s.is(BlockTags.WOOL)
                    || s.is(BlockTags.WOODEN_FENCES) || s.is(Blocks.COBWEB)) {
                level.destroyBlock(pos, true, this);
            }
        }
    }

    // ------------------------------------------------------------------ combate

    @Override
    public boolean doHurtTarget(Entity alvo) {
        if (estado() != LIVRE) {
            return false;
        }
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && level() instanceof ServerLevel level) {
            for (LivingEntity perto : level.getEntitiesOfClass(LivingEntity.class, alvo.getBoundingBox().inflate(2.0D),
                    e -> inimigo(e) && e != alvo)) {
                perto.hurt(damageSources().mobAttack(this), 10.0F);
            }
        }
        return acertou;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (estado() == EMERGINDO || estado() == ABANDONANDO) {
            return false;
        }
        Entity origem = source.getEntity();
        if (origem == this || origem instanceof CaranguejoInquilino
                || (origem != null && distanceToSqr(origem) > 40.0D * 40.0D)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CACTUS)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            amount *= 0.3F;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE) && fase() == 1) {
            amount *= 0.5F;
        }
        if (estado() == ATORDOADA) {
            amount *= 1.6F;
        } else if (fase() == 3) {
            amount *= 1.25F;
        }
        amount = Math.min(amount, 30.0F); // nada derruba a nau em poucos golpes
        if (!level().isClientSide) {
            amount /= 1.0F + 0.3F * Math.max(0, jogadoresPerto(48.0D).size() - 1);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance efeito) {
        return efeito.getEffect().value() == MobEffects.GLOWING.value() && super.canBeAffected(efeito);
    }

    @Override
    protected boolean canRide(Entity veiculo) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /** Mastros e garras passam da caixa de colisao; sem isto sumiriam na borda da tela. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3.0D, 4.0D, 3.0D);
    }

    @Override
    public boolean canUsePortal(boolean force) {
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

    // ------------------------------------------------------------------ barra, salvamento, recompensa

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        barra.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        barra.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component nome) {
        super.setCustomName(nome);
        barra.setName(getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FaseNau", fase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FaseNau")) {
            entityData.set(FASE, tag.getInt("FaseNau"));
        }
        if (hasCustomName()) {
            barra.setName(getDisplayName());
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        recompensa(new ItemStack(ModItems.ANCORA.get()));
        recompensa(new ItemStack(ModItems.GARRAFA_NAVIO.get()));
        recompensa(new ItemStack(ModItems.PEROLA.get(), 12 + random.nextInt(9)));
        recompensa(new ItemStack(ModItems.CARAPACA.get(), 8 + random.nextInt(5)));
        recompensa(new ItemStack(Items.GOLD_INGOT, 16 + random.nextInt(17)));
    }

    private void recompensa(ItemStack stack) {
        ItemEntity item = spawnAtLocation(stack, 1.5F);
        if (item != null) {
            item.setExtendedLifetime();
            item.setGlowingTag(true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.NAU_RUGIDO.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NAU_MORTE.get();
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }
}
