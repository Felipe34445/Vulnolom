package com.reinoguri.livida.entity;

import com.reinoguri.livida.LividaConfig;
import com.reinoguri.livida.block.BraseiroBlock;
import com.reinoguri.livida.cor.FebreCores;
import com.reinoguri.livida.item.CetroItem;
import com.reinoguri.livida.registry.ModBlocks;
import com.reinoguri.livida.registry.ModEntities;
import com.reinoguri.livida.registry.ModItems;
import com.reinoguri.livida.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A Mae-Raiz, origem da Febre Palida.
 *
 * <p>Fase 1: enraizada, protegida por quatro Nos de Raiz; chicote e espinhos.
 * Fase 2: os nos renascem; chuva de sementes, sopro palido e a primeira Florada.
 * Fase 3: arranca as raizes, persegue e floresce sem parar. Na Florada, so o calor de um braseiro
 * aceso protege, e ela apaga todos depois de cada uma.
 */
public class MaeRaiz extends Monster {
    public static final int DESPERTANDO = 0;
    public static final int LIVRE = 1;
    public static final int CHICOTE = 2;
    public static final int ESPINHOS = 3;
    public static final int SEMENTES = 4;
    public static final int SOPRO = 5;
    public static final int FLORADA = 6;

    public static final int DURACAO_MORTE = 70;

    private static final EntityDataAccessor<Integer> ESTADO =
            SynchedEntityData.defineId(MaeRaiz.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FASE =
            SynchedEntityData.defineId(MaeRaiz.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PROTEGIDA =
            SynchedEntityData.defineId(MaeRaiz.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.livida.mae_raiz"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<BlockPos> nos = new ArrayList<>();
    private final List<BlockPos> braseiros = new ArrayList<>();
    private BlockPos altar;
    private int relogio;
    private int recarga = 40;
    private int recargaFlorada = 200;
    private int semAlvos;
    private int foraDeAlcance;

    /** Somente no cliente: tick em que o estado atual comecou, para as animacoes. */
    public int inicioEstado;

    public MaeRaiz(EntityType<? extends MaeRaiz> tipo, Level level) {
        super(tipo, level);
        xpReward = 12000;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1024.0D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.STEP_HEIGHT, 2.0D);
    }

    /** Chamado pelo altar do santuario. */
    public static void despertar(ServerLevel level, BlockPos pos) {
        MaeRaiz mae = ModEntities.MAE_RAIZ.get().create(level);
        if (mae == null) {
            return;
        }
        mae.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        mae.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        level.addFreshEntity(mae);
        mae.mudar(DESPERTANDO);
        mae.playSound(ModSounds.MAE_DESPERTAR.get(), 6.0F, 0.6F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificuldade,
            MobSpawnType motivo, @Nullable SpawnGroupData dados) {
        AttributeInstance vida = getAttribute(Attributes.MAX_HEALTH);
        if (vida != null) {
            vida.setBaseValue(LividaConfig.VIDA_CHEFE.get());
            setHealth(getMaxHealth());
        }
        altar = blockPosition();
        acharBraseiros(level.getLevel());
        entityData.set(ESTADO, DESPERTANDO);
        return super.finalizeSpawn(level, dificuldade, motivo, dados);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            public boolean canUse() {
                return fase() == 3 && estado() == LIVRE && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return fase() == 3 && estado() == LIVRE && super.canContinueToUse();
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
        builder.define(PROTEGIDA, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
        super.onSyncedDataUpdated(chave);
        if (ESTADO.equals(chave)) {
            inicioEstado = tickCount;
        }
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public int fase() {
        return entityData.get(FASE);
    }

    public boolean protegida() {
        return entityData.get(PROTEGIDA);
    }

    private void mudar(int estado) {
        entityData.set(ESTADO, estado);
        relogio = 0;
    }

    // ------------------------------------------------------------------ cerebro

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        if (altar == null) {
            altar = blockPosition();
        }
        relogio++;
        barra.setProgress(getHealth() / getMaxHealth());

        List<ServerPlayer> jogadores = jogadoresPerto(40.0D);
        if (jogadores.isEmpty()) {
            if (++semAlvos >= 600) {
                recolher(level);
                return;
            }
        } else {
            semAlvos = 0;
        }

        cuidarDosNos(level);
        atualizarFase(level);
        conterFugas(level);
        if (recargaFlorada > 0) {
            recargaFlorada--;
        }
        if (fase() == 3 && tickCount % 5 == 0) {
            romperObstaculos(level);
        }

        switch (estado()) {
            case DESPERTANDO -> despertando(level);
            case CHICOTE -> chicote(level);
            case ESPINHOS -> espinhos(level);
            case SEMENTES -> sementes(level);
            case SOPRO -> sopro(level);
            case FLORADA -> florada(level);
            default -> escolherAtaque(level);
        }
    }

    private List<ServerPlayer> jogadoresPerto(double raio) {
        AABB area = getBoundingBox().inflate(raio);
        return ((ServerLevel) level()).players().stream()
                .filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && area.contains(p.position()))
                .toList();
    }

    private void anunciar(String chave) {
        for (ServerPlayer p : ((ServerLevel) level()).players()) {
            if (distanceToSqr(p) < 2304.0D) {
                p.displayClientMessage(Component.translatable(chave), false);
            }
        }
    }

    private void despertando(ServerLevel level) {
        getNavigation().stop();
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 3.0D, getZ(), 40, 2.0D, 3.0D, 2.0D, 0.05D);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, getX(), getY() + 0.5D, getZ(), 20, 3.0D, 0.3D, 3.0D, 0.0D);
        if (relogio >= 100) {
            criarNos(level);
            anunciar("livida.mae.nos");
            playSound(ModSounds.MAE_GEMIDO.get(), 6.0F, 0.7F);
            mudar(LIVRE);
        }
    }

    private void criarNos(ServerLevel level) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos centro = altar.relative(d, 7);
            for (int dy = 4; dy >= -5; dy--) {
                BlockPos p = centro.above(dy);
                if (level.getBlockState(p).canBeReplaced() && level.getBlockState(p.below()).isSolid()) {
                    level.setBlock(p, ModBlocks.NO_RAIZ.get().defaultBlockState(), Block.UPDATE_ALL);
                    nos.add(p.immutable());
                    break;
                }
            }
        }
    }

    private void cuidarDosNos(ServerLevel level) {
        boolean tinha = !nos.isEmpty();
        nos.removeIf(p -> !level.getBlockState(p).is(ModBlocks.NO_RAIZ.get()));
        if (tinha && nos.isEmpty()) {
            anunciar("livida.mae.exposta");
            playSound(ModSounds.MAE_GEMIDO.get(), 6.0F, 1.2F);
        }
        entityData.set(PROTEGIDA, !nos.isEmpty());
        if (tickCount % 8 == 0) {
            DustParticleOptions seiva = new DustParticleOptions(new Vector3f(0.75F, 0.05F, 0.1F), 1.4F);
            Vec3 peito = position().add(0.0D, 3.5D, 0.0D);
            for (BlockPos no : nos) {
                Vec3 origem = Vec3.atCenterOf(no);
                for (int i = 1; i < 12; i++) {
                    Vec3 p = origem.lerp(peito, i / 12.0D);
                    level.sendParticles(seiva, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                }
            }
        }
    }

    private void atualizarFase(ServerLevel level) {
        float fracao = getHealth() / getMaxHealth();
        if (fase() == 1 && fracao <= 0.66F) {
            entityData.set(FASE, 2);
            criarNos(level);
            recargaFlorada = 60;
            playSound(ModSounds.MAE_DESPERTAR.get(), 6.0F, 0.9F);
            anunciar("livida.mae.fase2");
        } else if (fase() == 2 && fracao <= 0.33F) {
            entityData.set(FASE, 3);
            recargaFlorada = 100;
            playSound(ModSounds.MAE_DESPERTAR.get(), 6.0F, 1.2F);
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5D, getZ(), 12, 2.0D, 0.3D, 2.0D, 0.0D);
            anunciar("livida.mae.fase3");
        }
    }

    /** Nao adianta subir em pilares nem puxar a chefe para longe. */
    private void conterFugas(ServerLevel level) {
        if (distanceToSqr(Vec3.atBottomCenterOf(altar)) > 26.0D * 26.0D) {
            teleportTo(altar.getX() + 0.5D, altar.getY(), altar.getZ() + 0.5D);
        }
        LivingEntity alvo = getTarget();
        if (alvo == null || !alvo.isAlive() || estado() == DESPERTANDO) {
            foraDeAlcance = 0;
            return;
        }
        if (alvo.getY() > getY() + 6.5D || distanceTo(alvo) > 22.0F) {
            if (++foraDeAlcance > 100) {
                foraDeAlcance = 0;
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, alvo.getX(), alvo.getY() + 1.0D, alvo.getZ(), 60,
                        0.4D, 0.8D, 0.4D, 0.0D);
                Vec3 perto = position().add(Vec3.directionFromRotation(0.0F, random.nextFloat() * 360.0F).scale(5.0D));
                Vec3 chao = CetroItem.chao(level, perto, altar.getY());
                alvo.teleportTo(chao.x, chao.y + 0.1D, chao.z);
                alvo.hurt(damageSources().mobAttack(this), 8.0F);
                playSound(ModSounds.RAIZ.get(), 3.0F, 0.6F);
            }
        } else {
            foraDeAlcance = 0;
        }
    }

    private void romperObstaculos(ServerLevel level) {
        if (!net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, this)) {
            return;
        }
        AABB caixa = getBoundingBox().inflate(0.4D, 0.0D, 0.4D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(caixa.minX, getY() + 2.0D, caixa.minZ),
                BlockPos.containing(caixa.maxX, caixa.maxY, caixa.maxZ))) {
            BlockState b = level.getBlockState(p);
            float dureza = b.getDestroySpeed(level, p);
            if (!b.isAir() && dureza >= 0.0F && dureza < 5.0F && !b.is(ModBlocks.BRASEIRO.get())) {
                level.destroyBlock(p, false, this);
            }
        }
    }

    private void escolherAtaque(ServerLevel level) {
        LivingEntity alvo = getTarget();
        if (tickCount % 30 == 0) {
            pancada();
        }
        if (alvo == null || !alvo.isAlive() || --recarga > 0) {
            return;
        }
        recarga = fase() == 3 ? 30 : fase() == 2 ? 45 : 60;
        if (fase() >= 2 && recargaFlorada <= 0) {
            mudar(FLORADA);
            return;
        }
        int sorte = random.nextInt(fase() >= 2 ? 4 : 2);
        switch (sorte) {
            case 0 -> mudar(CHICOTE);
            case 1 -> mudar(ESPINHOS);
            case 2 -> mudar(SEMENTES);
            default -> mudar(distanceTo(alvo) < 14.0F ? SOPRO : ESPINHOS);
        }
    }

    /** Quem encosta leva um golpe de galho e voa. */
    private void pancada() {
        AABB perto = getBoundingBox().inflate(2.0D, 0.0D, 2.0D);
        for (ServerPlayer p : jogadoresPerto(8.0D)) {
            if (perto.intersects(p.getBoundingBox())) {
                doHurtTarget(p);
                playSound(ModSounds.MAE_GOLPE.get(), 3.0F, 0.9F);
            }
        }
    }

    private void encarar(LivingEntity alvo) {
        double dx = alvo.getX() - getX();
        double dz = alvo.getZ() - getZ();
        float giro = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        setYRot(giro);
        yBodyRot = giro;
        yHeadRot = giro;
    }

    /** Um galho varre o chao em linha reta: saia da linha. */
    private void chicote(ServerLevel level) {
        getNavigation().stop();
        LivingEntity alvo = getTarget();
        if (alvo != null && relogio < 14) {
            encarar(alvo);
        }
        if (relogio == 1) {
            playSound(ModSounds.MAE_GOLPE.get(), 5.0F, 0.6F);
        }
        if (relogio == 14) {
            Vec3 frente = Vec3.directionFromRotation(0.0F, yBodyRot);
            Vec3 lado = new Vec3(-frente.z, 0.0D, frente.x);
            int faixas = fase() == 3 ? 3 : 1;
            for (int f = 0; f < faixas; f++) {
                Vec3 rumo = faixas == 1 ? frente : Vec3.directionFromRotation(0.0F, yBodyRot + (f - 1) * 35.0F);
                for (int i = 2; i <= 22; i += 2) {
                    for (int s = -1; s <= 1; s += 2) {
                        Vec3 p = position().add(rumo.scale(i)).add(lado.scale(s * 0.7D));
                        RaizBrotante.brotar(level, CetroItem.chao(level, p, altar.getY()), this, 10 + i / 2, 16.0F,
                                true);
                    }
                }
            }
        }
        if (relogio > 45) {
            mudar(LIVRE);
        }
    }

    /** Raizes sob os pes de cada um: continue andando. */
    private void espinhos(ServerLevel level) {
        getNavigation().stop();
        int ultimo = fase() == 3 ? 46 : 31;
        if (relogio % 15 == 1 && relogio <= ultimo) {
            for (ServerPlayer p : jogadoresPerto(32.0D)) {
                Vec3 futuro = p.position().add(Vec3.directionFromRotation(0.0F, p.getYRot()).scale(3.5D));
                RaizBrotante.brotar(level, CetroItem.chao(level, p.position(), p.getBlockY()), this, 16, 14.0F, true);
                if (fase() >= 2) {
                    RaizBrotante.brotar(level, CetroItem.chao(level, futuro, p.getBlockY()), this, 20, 14.0F, true);
                }
            }
        }
        if (relogio > ultimo + 25) {
            mudar(LIVRE);
        }
    }

    private void sementes(ServerLevel level) {
        getNavigation().stop();
        if (relogio == 1) {
            playSound(ModSounds.MAE_GEMIDO.get(), 5.0F, 1.4F);
        }
        if (relogio >= 10 && relogio <= 50 && relogio % (fase() == 3 ? 4 : 7) == 0) {
            for (ServerPlayer p : jogadoresPerto(32.0D)) {
                double x = p.getX() + (random.nextDouble() - 0.5D) * 8.0D;
                double z = p.getZ() + (random.nextDouble() - 0.5D) * 8.0D;
                level.addFreshEntity(EsporoCadente.em(level, x, p.getY() + 13.0D, z));
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, x, p.getY() + 0.2D, z, 14, 0.5D, 0.05D, 0.5D, 0.0D);
            }
        }
        if (relogio > 65) {
            mudar(LIVRE);
        }
    }

    /** Sopro em cone. Depois de puxar o ar ela nao vira mais: de a volta. */
    private void sopro(ServerLevel level) {
        getNavigation().stop();
        LivingEntity alvo = getTarget();
        if (alvo != null && relogio < 18) {
            encarar(alvo);
        }
        if (relogio == 1) {
            playSound(ModSounds.MAE_DESPERTAR.get(), 4.0F, 1.6F);
        }
        Vec3 frente = Vec3.directionFromRotation(0.0F, yBodyRot);
        if (relogio >= 20) {
            Vec3 boca = position().add(frente.scale(2.2D)).add(0.0D, 3.6D, 0.0D);
            for (int i = 0; i < 14; i++) {
                Vec3 v = frente.add((random.nextDouble() - 0.5D) * 0.8D, -0.25D - random.nextDouble() * 0.25D,
                        (random.nextDouble() - 0.5D) * 0.8D).normalize();
                level.sendParticles(ParticleTypes.CLOUD, boca.x, boca.y, boca.z, 0, v.x, v.y, v.z, 0.7D);
            }
            if (relogio % 8 == 0) {
                for (ServerPlayer p : jogadoresPerto(18.0D)) {
                    Vec3 rumo = p.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                    if (rumo.length() < 15.0D && rumo.normalize().dot(frente) > 0.8D) {
                        p.hurt(damageSources().mobAttack(this), 7.0F);
                        FebreCores.tentarInfectar(p, 1.0F);
                        FebreCores.alterarCor(p, -8.0F);
                    }
                }
            }
        }
        if (relogio > 65) {
            mudar(LIVRE);
        }
    }

    private void florada(ServerLevel level) {
        getNavigation().stop();
        if (relogio == 1) {
            anunciar("livida.mae.florada");
            playSound(ModSounds.MAE_FLORADA.get(), 6.0F, 0.6F);
        }
        double raio = Math.min(12.0D, relogio / 9.0D);
        for (int i = 0; i < 24; i++) {
            double a = i / 24.0D * Math.PI * 2.0D + relogio * 0.05D;
            level.sendParticles(ParticleTypes.END_ROD, getX() + Math.cos(a) * raio, getY() + 4.0D,
                    getZ() + Math.sin(a) * raio, 1, 0.0D, 0.1D, 0.0D, 0.0D);
        }
        if (relogio % 20 == 0) {
            playSound(ModSounds.MAE_GOLPE.get(), 4.0F, 0.6F + relogio / 160.0F);
        }
        if (relogio == 130) {
            for (ServerPlayer p : jogadoresPerto(40.0D)) {
                if (abrigado(level, p)) {
                    p.displayClientMessage(Component.translatable("livida.mae.abrigado"), true);
                } else {
                    p.hurt(damageSources().magic(), braseiros.isEmpty() ? 16.0F : 32.0F);
                    FebreCores.tentarInfectar(p, 1.0F);
                    FebreCores.alterarCor(p, -30.0F);
                }
            }
            level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 3.0D, getZ(), 3, 1.0D, 1.0D, 1.0D, 0.0D);
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 2.0D, getZ(), 900, 14.0D, 3.0D, 14.0D, 0.1D);
            acender(level, false);
        }
        if (relogio > 150) {
            recargaFlorada = fase() == 3 ? 500 : 800;
            mudar(LIVRE);
        }
    }

    private boolean abrigado(ServerLevel level, ServerPlayer p) {
        for (BlockPos pos : braseiros) {
            BlockState b = level.getBlockState(pos);
            if (b.is(ModBlocks.BRASEIRO.get()) && b.getValue(BraseiroBlock.ACESO)
                    && p.distanceToSqr(Vec3.atCenterOf(pos)) < 20.25D) {
                return true;
            }
        }
        return false;
    }

    private void acharBraseiros(ServerLevel level) {
        braseiros.clear();
        for (BlockPos p : BlockPos.betweenClosed(altar.offset(-22, -3, -22), altar.offset(22, 8, 22))) {
            if (level.getBlockState(p).is(ModBlocks.BRASEIRO.get())) {
                braseiros.add(p.immutable());
            }
        }
    }

    private void acender(ServerLevel level, boolean aceso) {
        for (BlockPos p : braseiros) {
            BlockState b = level.getBlockState(p);
            if (b.is(ModBlocks.BRASEIRO.get())) {
                level.setBlock(p, b.setValue(BraseiroBlock.ACESO, aceso), Block.UPDATE_ALL);
            }
        }
    }

    private void limparArena(ServerLevel level) {
        for (BlockPos p : nos) {
            if (level.getBlockState(p).is(ModBlocks.NO_RAIZ.get())) {
                level.removeBlock(p, false);
            }
        }
        nos.clear();
        acender(level, true);
    }

    /** Ninguem sobrou para lutar: ela volta a dormir e devolve a brasa. */
    private void recolher(ServerLevel level) {
        limparArena(level);
        if (level.getBlockState(altar).canBeReplaced()) {
            level.setBlock(altar, ModBlocks.CORACAO.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        level.addFreshEntity(new ItemEntity(level, altar.getX() + 0.5D, altar.getY() + 1.2D, altar.getZ() + 0.5D,
                new ItemStack(ModItems.BRASA.get()), 0.0D, 0.0D, 0.0D));
        discard();
    }

    // ------------------------------------------------------------------ defesa

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        if (fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(fonte, quanto);
        }
        Entity origem = fonte.getEntity();
        if (origem == this || (origem != null && distanceToSqr(origem) > 32.0D * 32.0D)) {
            return false;
        }
        if (fonte.is(DamageTypeTags.IS_FALL) || fonte.is(DamageTypeTags.IS_DROWNING)
                || fonte.is(DamageTypes.IN_WALL) || fonte.is(DamageTypes.CACTUS)) {
            return false;
        }
        if (estado() == DESPERTANDO) {
            return false;
        }
        if (fonte.is(DamageTypeTags.IS_EXPLOSION)) {
            quanto *= 0.3F;
        }
        if (fonte.is(DamageTypeTags.IS_PROJECTILE)) {
            quanto *= 0.5F;
        }
        quanto = Math.min(quanto, 20.0F); // nenhum golpe unico a derruba
        if (protegida()) {
            quanto *= 0.1F;
        }
        if (!level().isClientSide) {
            quanto /= 1.0F + 0.35F * Math.max(0, jogadoresPerto(40.0D).size() - 1);
        }
        return super.hurt(fonte, quanto);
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

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(4.0D, 3.0D, 4.0D);
    }

    @Override
    public boolean canUsePortal(boolean force) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    // ------------------------------------------------------------------ barra, salvamento, premio

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void setCustomName(@Nullable Component nome) {
        super.setCustomName(nome);
        barra.setName(getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FaseMae", fase());
        if (altar != null) {
            tag.putLong("Altar", altar.asLong());
        }
        tag.putLongArray("Nos", nos.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putLongArray("Braseiros", braseiros.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FaseMae")) {
            entityData.set(FASE, tag.getInt("FaseMae"));
        }
        if (tag.contains("Altar")) {
            altar = BlockPos.of(tag.getLong("Altar"));
        }
        nos.clear();
        for (long p : tag.getLongArray("Nos")) {
            nos.add(BlockPos.of(p));
        }
        braseiros.clear();
        for (long p : tag.getLongArray("Braseiros")) {
            braseiros.add(BlockPos.of(p));
        }
        if (hasCustomName()) {
            barra.setName(getDisplayName());
        }
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        if (level() instanceof ServerLevel server) {
            limparArena(server);
            playSound(ModSounds.MAE_MORTE.get(), 8.0F, 0.6F);
            server.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 3.0D, getZ(), 1500, 4.0D, 3.0D, 4.0D, 0.2D);
            anunciar("livida.mae.morte");
            for (ServerPlayer p : server.players()) {
                if (distanceToSqr(p) < 2304.0D) {
                    FebreCores.curar(p, 1200);
                }
            }
        }
    }

    /** A queda e lenta: a arvore afunda de volta para a terra. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        if (level() instanceof ServerLevel server) {
            if (deathTime % 5 == 0) {
                server.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.0D, getZ(), 120, 2.0D, 1.0D, 2.0D, 0.1D);
                playSound(ModSounds.RAIZ.get(), 2.0F, 0.5F);
            }
            if (deathTime >= DURACAO_MORTE && !isRemoved()) {
                server.broadcastEntityEvent(this, (byte) 60);
                remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource fonte, boolean recente) {
        super.dropCustomDeathLoot(level, fonte, recente);
        premio(new ItemStack(ModItems.CETRO.get()));
        premio(new ItemStack(ModItems.CORACAO_MAE.get()));
        premio(new ItemStack(ModItems.AMBAR.get(), 24 + random.nextInt(17)));
        premio(new ItemStack(ModItems.LASCA.get(), 3 + random.nextInt(4)));
    }

    private void premio(ItemStack item) {
        ItemEntity no = spawnAtLocation(item, 2.0F);
        if (no != null) {
            no.setExtendedLifetime();
            no.setGlowingTag(true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MAE_GEMIDO.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ModSounds.MAE_GOLPE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAE_MORTE.get();
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }
}
