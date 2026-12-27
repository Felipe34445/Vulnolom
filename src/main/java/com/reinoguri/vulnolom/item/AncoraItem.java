package com.reinoguri.vulnolom.item;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.entity.AncoraLancada;
import com.reinoguri.vulnolom.registry.ModItems;
import com.reinoguri.vulnolom.registry.ModSounds;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/**
 * A recompensa roubada: golpe pesado; clique direito lanca a ancora (puxa inimigos ou puxa voce);
 * agachado + clique direito salta e despenca com uma onda de choque. Sem dano de queda empunhando.
 */
@EventBusSubscriber(modid = Vulnolom.MODID)
public class AncoraItem extends SwordItem {
    private static final String MARE = "vulnolom_mare";

    public AncoraItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                double impulso = player.onGround() ? 1.25D : -2.5D;
                Vec3 v = player.getDeltaMovement();
                player.setDeltaMovement(v.x, impulso, v.z);
                player.hurtMarked = true;
                player.getPersistentData().putLong(MARE, level.getGameTime());
                player.getCooldowns().addCooldown(this, 50);
            } else {
                AncoraLancada ancora = new AncoraLancada(level, player);
                ancora.setItem(new ItemStack(this));
                ancora.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.6F, 0.0F);
                level.addFreshEntity(ancora);
                player.getCooldowns().addCooldown(this, 16);
            }
            level.playSound(null, player.blockPosition(), ModSounds.ANCORA_ARREMESSO.get(), SoundSource.PLAYERS,
                    1.0F, 0.6F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(getDescriptionId() + ".dica2").withStyle(ChatFormatting.GRAY));
    }

    @SubscribeEvent
    static void aoCair(LivingFallEvent event) {
        LivingEntity quem = event.getEntity();
        boolean empunha = quem.getMainHandItem().is(ModItems.ANCORA.get())
                || quem.getOffhandItem().is(ModItems.ANCORA.get());
        if (quem.level() instanceof ServerLevel level && quem.getPersistentData().contains(MARE)) {
            long inicio = quem.getPersistentData().getLong(MARE);
            quem.getPersistentData().remove(MARE);
            if (empunha && level.getGameTime() - inicio < 200) {
                ondaDeChoque(level, quem, event.getDistance());
                event.setCanceled(true);
                return;
            }
        }
        if (empunha) {
            event.setDamageMultiplier(0.0F);
        }
    }

    private static void ondaDeChoque(ServerLevel level, LivingEntity dono, float altura) {
        double raio = 5.0D + Math.min(altura, 30.0F) * 0.15D;
        float dano = 12.0F + Math.min(altura, 40.0F);
        for (LivingEntity alvo : level.getEntitiesOfClass(LivingEntity.class, dono.getBoundingBox().inflate(raio, 2, raio),
                a -> a != dono && !a.isAlliedTo(dono) && !(a instanceof Player))) {
            alvo.hurt(dono instanceof Player p ? level.damageSources().playerAttack(p)
                    : level.damageSources().mobAttack(dono), dano);
            alvo.push(0.0D, 0.9D, 0.0D);
            alvo.hurtMarked = true;
        }
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2 / 48;
            level.sendParticles(ParticleTypes.SPLASH, dono.getX() + Math.cos(a) * raio, dono.getY() + 0.2,
                    dono.getZ() + Math.sin(a) * raio, 6, 0.2, 0.3, 0.2, 0.1);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, dono.getX(), dono.getY(), dono.getZ(), 4, 1.5, 0.2, 1.5, 0);
        level.playSound(null, dono.blockPosition(), ModSounds.ANCORA_IMPACTO.get(), SoundSource.PLAYERS, 1.4F, 0.6F);
    }
}
