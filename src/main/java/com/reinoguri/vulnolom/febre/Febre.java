package com.reinoguri.vulnolom.febre;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.registry.ModAttachments;
import com.reinoguri.vulnolom.registry.ModEffects;
import com.reinoguri.vulnolom.registry.ModGameRules;
import com.reinoguri.vulnolom.registry.ModSounds;
import com.reinoguri.vulnolom.travel.Dimensoes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Regras da doenca: contagio, evolucao, sintomas, cura. Sempre roda no servidor. */
public final class Febre {
    public static final ResourceKey<DamageType> DANO =
            ResourceKey.create(Registries.DAMAGE_TYPE, Vulnolom.id("febre_palida"));
    public static final TagKey<EntityType<?>> SANGUE_QUENTE =
            TagKey.create(Registries.ENTITY_TYPE, Vulnolom.id("sangue_quente"));
    private static final ResourceLocation FRAQUEZA = Vulnolom.id("febre_declinio");

    public static boolean contagioAtivo(Level level) {
        return level.getGameRules().getBoolean(ModGameRules.CONTAGIO);
    }

    public static boolean suscetivel(LivingEntity e) {
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator();
        }
        if (!e.getType().is(SANGUE_QUENTE)) {
            return false;
        }
        return e.level().dimension() == Dimensoes.VULNOLOM || VulnolomConfig.ANIMAIS_FORA.get();
    }

    public static int fase(LivingEntity e) {
        return e.hasData(ModAttachments.INFECCAO) ? e.getData(ModAttachments.INFECCAO).fase : Infeccao.SAUDAVEL;
    }

    /** Exposicao a uma fonte; respeita protecao, imunidade e a gamerule. */
    public static boolean tentarInfectar(LivingEntity alvo, float chanceBase, Protecao.Via via) {
        if (alvo.level().isClientSide || !alvo.isAlive() || !contagioAtivo(alvo.level()) || !suscetivel(alvo)) {
            return false;
        }
        Infeccao d = alvo.getData(ModAttachments.INFECCAO);
        if (d.fase != Infeccao.SAUDAVEL || d.imunidade > 0) {
            return false;
        }
        float chance = chanceBase * (1.0F - Protecao.reducao(alvo, via));
        if (alvo.getRandom().nextFloat() >= chance) {
            return false;
        }
        infectar(alvo, Infeccao.INCUBACAO);
        return true;
    }

    public static void infectar(LivingEntity e, int fase) {
        Infeccao d = e.getData(ModAttachments.INFECCAO);
        d.fase = Mth.clamp(fase, Infeccao.INCUBACAO, Infeccao.DECLINIO);
        d.tempo = 0;
        d.alivio = 0;
        atualizarEfeitos(e, d);
    }

    public static void curar(LivingEntity e, int imunidadeTicks) {
        Infeccao d = e.getData(ModAttachments.INFECCAO);
        d.fase = Infeccao.SAUDAVEL;
        d.tempo = 0;
        d.alivio = 0;
        d.imunidade = Math.max(d.imunidade, imunidadeTicks);
        e.removeEffect(ModEffects.FEBRE);
        removerFraqueza(e);
    }

    /** Chamado uma vez por segundo para quem tem dados de infeccao. */
    public static void tickPorSegundo(LivingEntity e, Infeccao d) {
        if (d.imunidade > 0) {
            d.imunidade = Math.max(0, d.imunidade - 20);
        }
        if (d.fase == Infeccao.SAUDAVEL || !suscetivel(e)) {
            return;
        }
        if (d.alivio > 0) {
            d.alivio -= 20;
        } else {
            d.tempo += 20;
            avancar(e, d);
        }
        if (!e.isAlive()) {
            return;
        }
        atualizarEfeitos(e, d);
        sintomas(e, d);
        if (contagioAtivo(e.level())) {
            transmitir(e, d, 1.0F);
        }
    }

    private static void avancar(LivingEntity e, Infeccao d) {
        int limite = switch (d.fase) {
            case Infeccao.INCUBACAO -> VulnolomConfig.INCUBACAO.get();
            case Infeccao.ENFRAQUECIMENTO -> VulnolomConfig.ENFRAQUECIMENTO.get();
            default -> VulnolomConfig.DECLINIO.get();
        };
        if (d.tempo < limite) {
            return;
        }
        if (d.fase < Infeccao.DECLINIO) {
            d.fase++;
            d.tempo = 0;
            if (e instanceof Player p) {
                p.displayClientMessage(Component.translatable("vulnolom.febre.fase" + d.fase), false);
            }
        } else if (VulnolomConfig.MORTE.get()) {
            DamageSource fonte = new DamageSource(e.level().registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DANO));
            e.hurt(fonte, Float.MAX_VALUE);
            if (e.isAlive()) {
                d.tempo = 0; // um totem adia o fim, nao cura
            }
        } else {
            d.tempo = limite;
        }
    }

    private static void sintomas(LivingEntity e, Infeccao d) {
        RandomSource r = e.getRandom();
        int raridade = switch (d.fase) {
            case Infeccao.INCUBACAO -> 240;
            case Infeccao.ENFRAQUECIMENTO -> 18;
            default -> 8;
        };
        if (r.nextInt(raridade) == 0) {
            tossir(e, d);
        }
        if (e instanceof Player p && d.fase >= Infeccao.ENFRAQUECIMENTO) {
            p.causeFoodExhaustion(d.fase == Infeccao.ENFRAQUECIMENTO ? 0.15F : 0.3F);
        }
    }

    private static void tossir(LivingEntity e, Infeccao d) {
        float volume = d.fase == Infeccao.INCUBACAO ? 0.25F : 0.8F;
        e.level().playSound(null, e.getX(), e.getEyeY(), e.getZ(), ModSounds.TOSSE.get(), e.getSoundSource(),
                volume, 0.55F + e.getRandom().nextFloat() * 0.2F);
        if (d.fase >= Infeccao.ENFRAQUECIMENTO && e.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SNEEZE, e.getX(), e.getEyeY(), e.getZ(), 6, 0.15, 0.1, 0.15, 0.02);
            if (contagioAtivo(server)) {
                transmitir(e, d, 3.0F);
            }
        }
    }

    private static void transmitir(LivingEntity fonte, Infeccao d, float multiplicador) {
        double raio = VulnolomConfig.RAIO_CONTAGIO.get();
        float peso = d.fase == Infeccao.INCUBACAO ? 0.6F : d.fase == Infeccao.ENFRAQUECIMENTO ? 1.0F : 1.4F;
        float chance = (float) (VulnolomConfig.CHANCE_AEREA.get() * peso * multiplicador)
                * (1.0F - Protecao.contencao(fonte));
        for (LivingEntity alvo : fonte.level().getEntitiesOfClass(LivingEntity.class,
                fonte.getBoundingBox().inflate(raio), a -> a != fonte)) {
            if (fonte.hasLineOfSight(alvo)) {
                tentarInfectar(alvo, chance, Protecao.Via.AR);
            }
        }
    }

    private static void atualizarEfeitos(LivingEntity e, Infeccao d) {
        if (d.fase >= Infeccao.ENFRAQUECIMENTO) {
            e.addEffect(new MobEffectInstance(ModEffects.FEBRE, 600, d.fase - Infeccao.ENFRAQUECIMENTO,
                    false, false, true));
        }
        AttributeInstance vida = e.getAttribute(Attributes.MAX_HEALTH);
        if (vida == null) {
            return;
        }
        if (d.fase == Infeccao.DECLINIO) {
            double progresso = Math.min(1.0D, d.tempo / (double) VulnolomConfig.DECLINIO.get());
            vida.addOrUpdateTransientModifier(new AttributeModifier(FRAQUEZA, -(0.1D + 0.6D * progresso),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if (e.getHealth() > e.getMaxHealth()) {
                e.setHealth(e.getMaxHealth());
            }
        } else {
            removerFraqueza(e);
        }
    }

    private static void removerFraqueza(LivingEntity e) {
        AttributeInstance vida = e.getAttribute(Attributes.MAX_HEALTH);
        if (vida != null) {
            vida.removeModifier(FRAQUEZA);
        }
    }

    private Febre() {
    }
}
