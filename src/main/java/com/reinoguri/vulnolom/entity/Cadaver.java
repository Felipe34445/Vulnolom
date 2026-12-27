package com.reinoguri.vulnolom.entity;

import com.reinoguri.vulnolom.VulnolomConfig;
import com.reinoguri.vulnolom.febre.Febre;
import com.reinoguri.vulnolom.febre.Protecao;
import com.reinoguri.vulnolom.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * O corpo de quem a febre levou. Guarda os pertences, contagia no primeiro dia e, em poucos dias,
 * se desfaz sem restos: ficam so os objetos.
 */
public class Cadaver extends Entity {
    private static final int DIA = 24000;
    private final List<ItemStack> itens = new ArrayList<>();
    private int idade;

    public Cadaver(EntityType<? extends Cadaver> type, Level level) {
        super(type, level);
    }

    public static void criar(ServerLevel level, Player jogador, List<ItemStack> pertences) {
        Cadaver corpo = ModEntities.CADAVER.get().create(level);
        if (corpo == null) {
            pertences.forEach(s -> Containers.dropItemStack(level, jogador.getX(), jogador.getY(), jogador.getZ(), s));
            return;
        }
        corpo.moveTo(jogador.getX(), jogador.getY(), jogador.getZ(), jogador.getYRot(), 0.0F);
        corpo.itens.addAll(pertences);
        corpo.setCustomName(Component.translatable("entity.vulnolom.cadaver.de", jogador.getDisplayName()));
        level.addFreshEntity(corpo);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!onGround()) {
            setDeltaMovement(getDeltaMovement().add(0.0D, -0.04D, 0.0D));
        }
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(0.6D, 0.9D, 0.6D));
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        idade++;
        if (idade % 40 == 0 && idade < DIA && Febre.contagioAtivo(server)) {
            for (Player p : server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(2.5D))) {
                Febre.tentarInfectar(p, 0.02F, Protecao.Via.AR);
            }
        }
        if (idade >= VulnolomConfig.DIAS_DECOMPOSICAO.get() * DIA) {
            soltarItens(server);
            server.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 0.3D, getZ(), 60, 0.8, 0.2, 0.8, 0.01);
            discard();
        }
    }

    private void soltarItens(ServerLevel level) {
        for (ItemStack stack : itens) {
            if (!stack.isEmpty()) {
                ItemEntity item = new ItemEntity(level, getX(), getY() + 0.2D, getZ(), stack);
                item.setUnlimitedLifetime();
                level.addFreshEntity(item);
            }
        }
        itens.clear();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level() instanceof ServerLevel server) {
            if (itens.isEmpty()) {
                player.displayClientMessage(Component.translatable("vulnolom.cadaver.vazio"), true);
            } else {
                Febre.tentarInfectar(player, 0.35F, Protecao.Via.CONTATO);
                soltarItens(server);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Idade", idade);
        ListTag lista = new ListTag();
        for (ItemStack stack : itens) {
            if (!stack.isEmpty()) {
                lista.add(stack.save(level().registryAccess()));
            }
        }
        tag.put("Itens", lista);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        idade = tag.getInt("Idade");
        itens.clear();
        ListTag lista = tag.getList("Itens", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            ItemStack.parse(level().registryAccess(), lista.getCompound(i)).ifPresent(itens::add);
        }
    }
}
