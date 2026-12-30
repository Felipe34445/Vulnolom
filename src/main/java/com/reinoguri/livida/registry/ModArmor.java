package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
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
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Livida.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CERNE = material("cerne",
            2, 4, 5, 2, 14, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ModItems.CERNE.get()), 0.0F, 0.05F);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AMBAR = material("ambar",
            3, 6, 7, 3, 20, SoundEvents.ARMOR_EQUIP_GOLD, () -> Ingredient.of(ModItems.AMBAR.get()), 1.5F, 0.0F);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AURORA = material("aurora",
            3, 6, 8, 4, 25, SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(ModItems.CORACAO_MAE.get()), 3.0F, 0.15F);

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
                    List.of(new ArmorMaterial.Layer(Livida.id(nome))), resistencia, empurrao);
        });
    }

    private ModArmor() {
    }
}
