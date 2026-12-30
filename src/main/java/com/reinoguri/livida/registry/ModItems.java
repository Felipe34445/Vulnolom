package com.reinoguri.livida.registry;

import com.reinoguri.livida.Livida;
import com.reinoguri.livida.item.CetroItem;
import com.reinoguri.livida.item.LaminaAmbarItem;
import com.reinoguri.livida.item.RemedioItem;
import com.reinoguri.livida.item.SementeLividaItem;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Livida.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Livida.MODID);

    // materiais
    public static final DeferredItem<Item> AMBAR = ITEMS.registerSimpleItem("ambar_vivo");
    public static final DeferredItem<Item> PO_TRACA = ITEMS.registerSimpleItem("po_de_traca");
    public static final DeferredItem<Item> CERNE = ITEMS.registerSimpleItem("cerne_oco");
    public static final DeferredItem<Item> GALHO = ITEMS.registerSimpleItem("galho_lanterneiro");
    public static final DeferredItem<Item> LASCA = ITEMS.registerSimpleItem("lasca_de_lembranca");
    public static final DeferredItem<Item> CORACAO_MAE = ITEMS.register("coracao_da_mae_raiz",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<Item> BRASA = ITEMS.register("brasa_do_despertar",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    // comidas
    public static final DeferredItem<Item> FRUTO_RUBRO = comida("fruto_rubro", food(4, 0.4F));
    public static final DeferredItem<Item> FRUTO_PALIDO = comida("fruto_palido", food(3, 0.2F));
    public static final DeferredItem<Item> CERVO_CRU = comida("carne_de_cervo_crua", food(3, 0.3F));
    public static final DeferredItem<Item> CERVO_ASSADO = comida("carne_de_cervo_assada", food(8, 0.8F));
    public static final DeferredItem<Item> PAO_AMBAR = comida("pao_de_ambar", food(7, 0.7F));
    public static final DeferredItem<Item> CALDO = ITEMS.register("caldo_de_brasa",
            () -> new Item(new Item.Properties().stacksTo(16).food(food(10, 0.9F)
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200), 1.0F)
                    .usingConvertsTo(Items.BOWL).build())));

    // remedios
    public static final DeferredItem<Item> TONICO = ITEMS.register("tonico_de_cor",
            () -> new RemedioItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<Item> ELIXIR = ITEMS.register("elixir_da_aurora",
            () -> new RemedioItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), true));

    // porta, luz e ferramentas
    public static final DeferredItem<Item> SEMENTE = ITEMS.register("semente_livida",
            () -> new SementeLividaItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final Tier TIER_AMBAR = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 780, 8.0F, 2.5F, 20,
            () -> Ingredient.of(ModItems.AMBAR.get()));

    public static final DeferredItem<Item> LAMINA = ITEMS.register("lamina_de_ambar",
            () -> new LaminaAmbarItem(TIER_AMBAR, new Item.Properties()
                    .attributes(SwordItem.createAttributes(TIER_AMBAR, 3, -2.4F))));
    public static final DeferredItem<Item> PICARETA = ITEMS.register("picareta_de_ambar",
            () -> new PickaxeItem(TIER_AMBAR, new Item.Properties()
                    .attributes(PickaxeItem.createAttributes(TIER_AMBAR, 1.0F, -2.8F))));
    public static final DeferredItem<Item> MACHADO = ITEMS.register("machado_de_ambar",
            () -> new AxeItem(TIER_AMBAR, new Item.Properties()
                    .attributes(AxeItem.createAttributes(TIER_AMBAR, 5.0F, -3.0F))));
    public static final DeferredItem<Item> CETRO = ITEMS.register("cetro_da_mae_raiz",
            () -> new CetroItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
                    .attributes(SwordItem.createAttributes(net.minecraft.world.item.Tiers.NETHERITE, 12, -2.6F))));

    // armaduras
    public static final DeferredItem<Item> ELMO_CERNE = armadura("elmo_de_cerne", ModArmor.CERNE, ArmorItem.Type.HELMET, 16);
    public static final DeferredItem<Item> PEITORAL_CERNE = armadura("peitoral_de_cerne", ModArmor.CERNE, ArmorItem.Type.CHESTPLATE, 16);
    public static final DeferredItem<Item> PERNEIRAS_CERNE = armadura("perneiras_de_cerne", ModArmor.CERNE, ArmorItem.Type.LEGGINGS, 16);
    public static final DeferredItem<Item> BOTAS_CERNE = armadura("botas_de_cerne", ModArmor.CERNE, ArmorItem.Type.BOOTS, 16);
    public static final DeferredItem<Item> ELMO_AMBAR = armadura("elmo_de_ambar", ModArmor.AMBAR, ArmorItem.Type.HELMET, 28);
    public static final DeferredItem<Item> PEITORAL_AMBAR = armadura("peitoral_de_ambar", ModArmor.AMBAR, ArmorItem.Type.CHESTPLATE, 28);
    public static final DeferredItem<Item> PERNEIRAS_AMBAR = armadura("perneiras_de_ambar", ModArmor.AMBAR, ArmorItem.Type.LEGGINGS, 28);
    public static final DeferredItem<Item> BOTAS_AMBAR = armadura("botas_de_ambar", ModArmor.AMBAR, ArmorItem.Type.BOOTS, 28);
    public static final DeferredItem<Item> COROA = ITEMS.register("coroa_da_aurora",
            () -> new ArmorItem(ModArmor.AURORA, ArmorItem.Type.HELMET, new Item.Properties()
                    .rarity(Rarity.EPIC).fireResistant().component(DataComponents.UNBREAKABLE, new Unbreakable(true))));

    // ovos geradores
    public static final DeferredItem<Item> OVO_TRACA = ovo("ovo_traca_palida", ModEntities.TRACA, 0xD9D7D0, 0x55535E);
    public static final DeferredItem<Item> OVO_OCO = ovo("ovo_oco", ModEntities.OCO, 0xB7B2A8, 0x1B1718);
    public static final DeferredItem<Item> OVO_CERVO = ovo("ovo_cervo_lanterneiro", ModEntities.CERVO, 0xCFCBC2, 0xF2A33A);
    public static final DeferredItem<Item> OVO_REFLEXO = ovo("ovo_reflexo_palido", ModEntities.REFLEXO, 0xE7E7EC, 0x8D8B99);
    public static final DeferredItem<Item> OVO_MAE = ovo("ovo_mae_raiz", ModEntities.MAE_RAIZ, 0xE9E4DA, 0xA31622);

    static {
        ITEMS.registerSimpleBlockItem(ModBlocks.RELVA);
        ITEMS.registerSimpleBlockItem(ModBlocks.TERRA);
        ITEMS.registerSimpleBlockItem(ModBlocks.TRONCO);
        ITEMS.registerSimpleBlockItem(ModBlocks.TABUAS);
        ITEMS.registerSimpleBlockItem(ModBlocks.FOLHAS);
        ITEMS.registerSimpleBlockItem(ModBlocks.MUDA);
        ITEMS.registerSimpleBlockItem(ModBlocks.CAPIM);
        ITEMS.registerSimpleBlockItem(ModBlocks.FLOR);
        ITEMS.registerSimpleBlockItem(ModBlocks.ARBUSTO);
        ITEMS.registerSimpleBlockItem(ModBlocks.CORTINA);
        ITEMS.registerSimpleBlockItem(ModBlocks.MINERIO_AMBAR);
        ITEMS.registerSimpleBlockItem(ModBlocks.BRASEIRO);
        ITEMS.registerSimpleBlockItem(ModBlocks.LAMPIAO);
        ITEMS.registerSimpleBlockItem(ModBlocks.NO_RAIZ);
        ITEMS.registerSimpleBlockItem(ModBlocks.CORACAO);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ABA = TABS.register("livida",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.livida"))
                    .icon(() -> new ItemStack(CETRO.get()))
                    .displayItems((parametros, saida) -> ITEMS.getEntries()
                            .forEach(entrada -> saida.accept(entrada.get())))
                    .build());

    private static FoodProperties.Builder food(int nutricao, float saturacao) {
        return new FoodProperties.Builder().nutrition(nutricao).saturationModifier(saturacao);
    }

    private static DeferredItem<Item> comida(String nome, FoodProperties.Builder comida) {
        return ITEMS.register(nome, () -> new Item(new Item.Properties().food(comida.build())));
    }

    private static DeferredItem<Item> armadura(String nome, Holder<ArmorMaterial> material, ArmorItem.Type tipo,
            int durabilidade) {
        return ITEMS.register(nome, () -> new ArmorItem(material, tipo,
                new Item.Properties().durability(tipo.getDurability(durabilidade))));
    }

    private static DeferredItem<Item> ovo(String nome,
            java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> tipo,
            int fundo, int pintas) {
        return ITEMS.register(nome, () -> new DeferredSpawnEggItem(tipo, fundo, pintas, new Item.Properties()));
    }

    private ModItems() {
    }
}
