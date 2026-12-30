package com.reinoguri.livida.cor;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.LividaConfig;
import com.reinoguri.livida.block.BraseiroBlock;
import com.reinoguri.livida.entity.ReflexoPalido;
import com.reinoguri.livida.registry.ModAttachments;
import com.reinoguri.livida.registry.ModBlocks;
import com.reinoguri.livida.registry.ModItems;
import com.reinoguri.livida.registry.ModSounds;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Febre Palida: nao tira vida de imediato, tira a cor. Quanto menos cor, mais fraco o corpo e
 * mais cinza o mundo. Calor, ambar e comida colorida a seguram.
 */
public final class FebreCores {
    public static final ResourceKey<DamageType> DANO =
            ResourceKey.create(Registries.DAMAGE_TYPE, Livida.id("palidez"));
    private static final ResourceLocation MOD_VIDA = Livida.id("febre_vida");
    private static final ResourceLocation MOD_PASSO = Livida.id("febre_passo");

    public static Palidez de(Player jogador) {
        return jogador.getData(ModAttachments.PALIDEZ);
    }

    private static boolean veste(Player p, EquipmentSlot lugar, Supplier<? extends Item> item) {
        return p.getItemBySlot(lugar).is(item.get());
    }

    /** 0 = sem protecao, 1 = imune a perda de cor. */
    public static float resistencia(Player p) {
        if (veste(p, EquipmentSlot.HEAD, ModItems.COROA)) {
            return 1.0F;
        }
        if (veste(p, EquipmentSlot.HEAD, ModItems.ELMO_AMBAR) && veste(p, EquipmentSlot.CHEST, ModItems.PEITORAL_AMBAR)
                && veste(p, EquipmentSlot.LEGS, ModItems.PERNEIRAS_AMBAR)
                && veste(p, EquipmentSlot.FEET, ModItems.BOTAS_AMBAR)) {
            return 1.0F;
        }
        float passa = 1.0F;
        if (veste(p, EquipmentSlot.HEAD, ModItems.ELMO_CERNE) && veste(p, EquipmentSlot.CHEST, ModItems.PEITORAL_CERNE)
                && veste(p, EquipmentSlot.LEGS, ModItems.PERNEIRAS_CERNE)
                && veste(p, EquipmentSlot.FEET, ModItems.BOTAS_CERNE)) {
            passa *= 0.5F;
        }
        if (seguraLampiao(p)) {
            passa *= 0.5F;
        }
        return 1.0F - passa;
    }

    public static boolean seguraLampiao(Player p) {
        Item lampiao = ModBlocks.LAMPIAO.get().asItem();
        return p.getMainHandItem().is(lampiao) || p.getOffhandItem().is(lampiao);
    }

    public static void tentarInfectar(ServerPlayer p, float chance) {
        if (p.getRandom().nextFloat() < chance * (1.0F - resistencia(p))) {
            infectar(p);
        }
    }

    public static void infectar(ServerPlayer p) {
        Palidez estado = de(p);
        if (!LividaConfig.FEBRE.get() || estado.infectado || estado.imunidade > 0 || p.isCreative()
                || p.isSpectator() || resistencia(p) >= 1.0F) {
            return;
        }
        estado.infectado = true;
        estado.cor = 100.0F;
        p.displayClientMessage(Component.translatable("livida.febre.pegou"), false);
        p.level().playSound(null, p.blockPosition(), ModSounds.FEBRE_PEGAR.get(), SoundSource.PLAYERS, 1.0F, 0.6F);
        Rede.avisar(p, estado);
    }

    public static void alterarCor(ServerPlayer p, float quanto) {
        Palidez estado = de(p);
        if (!estado.infectado) {
            return;
        }
        int antes = estado.estagio();
        estado.cor = Math.max(0.0F, Math.min(100.0F, estado.cor + quanto));
        int depois = estado.estagio();
        if (depois != antes) {
            p.displayClientMessage(Component.translatable("livida.febre.estagio" + depois), false);
            aplicarCorpo(p, depois);
        }
        Rede.avisar(p, estado);
    }

    public static void curar(ServerPlayer p, int imunidadeSegundos) {
        Palidez estado = de(p);
        boolean doente = estado.infectado;
        estado.infectado = false;
        estado.cor = 100.0F;
        estado.imunidade = Math.max(estado.imunidade, imunidadeSegundos);
        aplicarCorpo(p, 0);
        Rede.avisar(p, estado);
        if (doente) {
            p.displayClientMessage(Component.translatable("livida.febre.curou"), false);
        }
    }

    /** O corpo enfraquece junto com a cor: menos coracoes e passos pesados. */
    public static void aplicarCorpo(ServerPlayer p, int estagio) {
        modificar(p.getAttribute(Attributes.MAX_HEALTH), MOD_VIDA,
                estagio == 3 ? -10.0D : estagio == 2 ? -4.0D : 0.0D, AttributeModifier.Operation.ADD_VALUE);
        modificar(p.getAttribute(Attributes.MOVEMENT_SPEED), MOD_PASSO,
                estagio == 3 ? -0.18D : estagio == 2 ? -0.07D : 0.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (p.getHealth() > p.getMaxHealth()) {
            p.setHealth(p.getMaxHealth());
        }
    }

    private static void modificar(AttributeInstance atributo, ResourceLocation id, double valor,
            AttributeModifier.Operation operacao) {
        if (atributo == null) {
            return;
        }
        if (valor == 0.0D) {
            atributo.removeModifier(id);
        } else {
            atributo.addOrUpdateTransientModifier(new AttributeModifier(id, valor, operacao));
        }
    }

    /** Chamado uma vez por segundo para cada jogador. */
    static void segundo(ServerPlayer p) {
        if (!p.isAlive() || p.isCreative() || p.isSpectator()) {
            return;
        }
        Palidez estado = de(p);
        ServerLevel level = p.serverLevel();
        if (estado.imunidade > 0) {
            estado.imunidade--;
        }
        if (!LividaConfig.FEBRE.get()) {
            if (estado.infectado) {
                curar(p, 0);
            }
            return;
        }
        boolean calor = pertoDeCalor(level, p.blockPosition());
        float resistencia = resistencia(p);
        if (!estado.infectado) {
            // o ar da mata adoece aos poucos quem anda desprotegido
            if (level.dimension() == Livida.MATA && !calor) {
                tentarInfectar(p, 0.004F);
            }
            return;
        }
        float perda = (float) (double) LividaConfig.DRENO.get() * (level.dimension() == Livida.MATA ? 1.5F : 1.0F);
        perda *= 1.0F - resistencia;
        float delta = calor ? 0.4F : -perda;
        if (!LividaConfig.MORTE.get()) {
            delta = Math.max(delta, 1.0F - estado.cor);
        }
        alterarCor(p, delta);
        int estagio = estado.estagio();
        aplicarCorpo(p, estagio);
        if (estado.cor <= 0.0F) {
            p.hurt(p.damageSources().source(DANO), Float.MAX_VALUE);
            return;
        }
        if (estagio == 3) {
            level.sendParticles(ParticleTypes.WHITE_ASH, p.getX(), p.getY() + 1.0D, p.getZ(), 6, 0.3D, 0.6D, 0.3D,
                    0.0D);
            if (LividaConfig.CONTAGIO.get()) {
                for (ServerPlayer outro : level.players()) {
                    if (outro != p && outro.distanceToSqr(p) < 16.0D) {
                        tentarInfectar(outro, 0.01F);
                    }
                }
            }
            if (p.tickCount % 1200 < 20 && p.getRandom().nextInt(3) == 0) {
                ReflexoPalido.manifestar(level, p);
            }
        }
    }

    private static boolean pertoDeCalor(ServerLevel level, BlockPos centro) {
        for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-5, -2, -5), centro.offset(5, 3, 5))) {
            BlockState b = level.getBlockState(pos);
            if (b.is(ModBlocks.BRASEIRO.get()) && b.getValue(BraseiroBlock.ACESO)) {
                return true;
            }
            if (b.getBlock() instanceof CampfireBlock && b.getValue(CampfireBlock.LIT)) {
                return true;
            }
        }
        return false;
    }

    private FebreCores() {
    }
}
