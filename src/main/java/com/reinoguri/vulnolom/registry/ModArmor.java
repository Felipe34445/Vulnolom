package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModArmor {
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Vulnolom.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LINHO = material("linho",
            1, 2, 2, 1, 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ModItems.LINHO.get()), 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NAVEGANTE = material("navegante",
            2, 4, 5, 2, 18, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ModItems.LINHO.get()), 0.5F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CARAPACA = material("carapaca",
            3, 6, 8, 3, 12, SoundEvents.ARMOR_EQUIP_TURTLE, () -> Ingredient.of(ModItems.CARAPACA.get()), 2.5F, 0.1F);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String nome, int botas, int calcas,
            int peito, int elmo, int encantamento, Holder<SoundEvent> som, Supplier<Ingredient> reparo,
            float resistencia, float empurrao) {
        return MATERIALS.register(nome, () -> {
            EnumMap<ArmorItem.Type, Integer> defesa = new EnumMap<>(ArmorItem.Type.class);
            defesa.put(ArmorItem.Type.BOOTS, botas);
            defesa.put(ArmorItem.Type.LEGGINGS, calcas);
            defesa.put(ArmorItem.Type.CHESTPLATE, peito);
            defesa.put(ArmorItem.Type.HELMET, elmo);
            defesa.put(ArmorItem.Type.BODY, peito);
            return new ArmorMaterial(defesa, encantamento, som, reparo,
                    List.of(new ArmorMaterial.Layer(Vulnolom.id(nome))), resistencia, empurrao);
        });
    }

    private ModArmor() {
    }
}
