package com.reinoguri.vulnolom.febre;

import com.reinoguri.vulnolom.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Os habitos dos navegadores: reduzem a exposicao, mas nunca tornam ninguem imune. */
public final class Protecao {
    public enum Via {
        AR,
        CONTATO
    }

    public static boolean conjuntoNavegante(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CHAPEU_NAVEGANTE.get())
                && e.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CASACO_NAVEGANTE.get())
                && e.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.CALCAS_NAVEGANTE.get())
                && e.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOTAS_NAVEGANTE.get());
    }

    public static float reducao(LivingEntity e, Via via) {
        ItemStack cabeca = e.getItemBySlot(EquipmentSlot.HEAD);
        if (via == Via.AR) {
            if (conjuntoNavegante(e)) {
                return 0.85F;
            }
            if (cabeca.is(ModItems.MASCARA_LINHO.get())) {
                return 0.75F;
            }
            return cabeca.is(ModItems.CHAPEU_NAVEGANTE.get()) ? 0.7F : 0.0F;
        }
        if (conjuntoNavegante(e)) {
            return 0.9F;
        }
        boolean luvas = e.getOffhandItem().is(ModItems.LUVAS_MARINHEIRO.get())
                || e.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CASACO_NAVEGANTE.get());
        return luvas ? 0.8F : 0.0F;
    }

    /** Quanto um doente coberto espalha a menos. */
    public static float contencao(LivingEntity fonte) {
        ItemStack cabeca = fonte.getItemBySlot(EquipmentSlot.HEAD);
        return cabeca.is(ModItems.MASCARA_LINHO.get()) || cabeca.is(ModItems.CHAPEU_NAVEGANTE.get()) ? 0.6F : 0.0F;
    }

    private Protecao() {
    }
}
