package com.reinoguri.vulnolom.registry;

import com.reinoguri.vulnolom.Vulnolom;
import com.reinoguri.vulnolom.item.AncoraItem;
import com.reinoguri.vulnolom.item.DicaItem;
import com.reinoguri.vulnolom.item.RegistroItem;
import com.reinoguri.vulnolom.item.RemedioItem;
import com.reinoguri.vulnolom.item.TermometroItem;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Vulnolom.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Vulnolom.MODID);

    // Materiais
    public static final DeferredItem<Item> LINHO = ITEMS.registerSimpleItem("linho");
    public static final DeferredItem<Item> CARAPACA = ITEMS.registerSimpleItem("carapaca_inquilino");
    public static final DeferredItem<Item> MANDIBULA = ITEMS.registerSimpleItem("mandibula_cupim");
    public static final DeferredItem<Item> PEROLA = ITEMS.registerSimpleItem("perola_bravovento");
    public static final DeferredItem<Item> GEL_CANDEIA = ITEMS.registerSimpleItem("gel_candeia");
    public static final DeferredItem<Item> BALA_CANHAO = ITEMS.registerSimpleItem("bala_canhao");

    // Cozinha de Belamavia e Bravovento
    public static final DeferredItem<Item> CARNE_CARANGUEJO_CRUA = comida("carne_caranguejo_crua", food(2, 0.2F));
    public static final DeferredItem<Item> CARNE_CARANGUEJO_COZIDA = comida("carne_caranguejo_cozida", food(7, 0.8F));
    public static final DeferredItem<Item> TENTACULO_CRU = comida("tentaculo_cru", food(2, 0.1F));
    public static final DeferredItem<Item> TENTACULO_GRELHADO = comida("tentaculo_grelhado", food(6, 0.7F));
    public static final DeferredItem<Item> GRAO = ITEMS.registerSimpleItem("grao_belamavia");
    public static final DeferredItem<Item> SEMENTE_GRAO = ITEMS.register("semente_grao",
            () -> new ItemNameBlockItem(ModBlocks.CULTIVO_GRAO.get(), new Item.Properties()));
    public static final DeferredItem<Item> FRUTA_LUME = comida("fruta_lume",
            food(3, 0.4F).effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 300), 1.0F));
    public static final DeferredItem<Item> PAO_COLHEITA = comida("pao_colheita", food(6, 0.7F));
    public static final DeferredItem<Item> TIGELA_COLHEITA = tigela("tigela_colheita",
            food(11, 0.9F).effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 160), 1.0F));
    public static final DeferredItem<Item> CALDEIRADA = tigela("caldeirada_porto",
            food(13, 0.8F)
                    .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 2400), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200), 1.0F));
    public static final DeferredItem<Item> CONSERVA = comida("conserva_esquecida", food(6, 0.4F));
    public static final DeferredItem<Item> CHA = ITEMS.register("cha_erva_alva",
            () -> new RemedioItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<Item> ELIXIR = ITEMS.register("elixir_quatro_filhas",
            () -> new RemedioItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), true));

    // Protecao e vestimentas
    public static final DeferredItem<Item> MASCARA_LINHO =
            armadura("mascara_linho", ModArmor.LINHO, ArmorItem.Type.HELMET, 8);
    public static final DeferredItem<Item> LUVAS_MARINHEIRO = ITEMS.register("luvas_marinheiro",
            () -> new DicaItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CHAPEU_NAVEGANTE = ITEMS.register("chapeu_navegante",
            () -> new ArmorItem(ModArmor.NAVEGANTE, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(18))) {
                /** O chapeu tem modelo proprio, com aba, e por isso textura propria. */
                @Override
                public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                        ArmorMaterial.Layer layer, boolean innerModel) {
                    return Vulnolom.id("textures/models/armor/chapeu_navegante.png");
                }
            });
    public static final DeferredItem<Item> CASACO_NAVEGANTE =
            armadura("casaco_navegante", ModArmor.NAVEGANTE, ArmorItem.Type.CHESTPLATE, 18);
    public static final DeferredItem<Item> CALCAS_NAVEGANTE =
            armadura("calcas_navegante", ModArmor.NAVEGANTE, ArmorItem.Type.LEGGINGS, 18);
    public static final DeferredItem<Item> BOTAS_NAVEGANTE =
            armadura("botas_navegante", ModArmor.NAVEGANTE, ArmorItem.Type.BOOTS, 18);
    public static final DeferredItem<Item> ELMO_CARAPACA =
            armadura("elmo_carapaca", ModArmor.CARAPACA, ArmorItem.Type.HELMET, 34);
    public static final DeferredItem<Item> PEITORAL_CARAPACA =
            armadura("peitoral_carapaca", ModArmor.CARAPACA, ArmorItem.Type.CHESTPLATE, 34);
    public static final DeferredItem<Item> PERNEIRAS_CARAPACA =
            armadura("perneiras_carapaca", ModArmor.CARAPACA, ArmorItem.Type.LEGGINGS, 34);
    public static final DeferredItem<Item> BOTAS_CARAPACA =
            armadura("botas_carapaca", ModArmor.CARAPACA, ArmorItem.Type.BOOTS, 34);

    // Utilidades
    public static final DeferredItem<Item> TERMOMETRO = ITEMS.register("termometro",
            () -> new TermometroItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> REGISTRO = ITEMS.register("fragmento_registro",
            () -> new RegistroItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> APITO = ITEMS.register("apito_contramestre",
            () -> new DicaItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // Armas
    public static final DeferredItem<Item> FACAO = ITEMS.register("facao_mandibula",
            () -> new SwordItem(Tiers.IRON, new Item.Properties()
                    .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.0F))));
    public static final DeferredItem<Item> ANCORA = ITEMS.register("ancora_nau_errante",
            () -> new AncoraItem(Tiers.NETHERITE, new Item.Properties()
                    .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 13, -3.0F))
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
                    .fireResistant().rarity(Rarity.EPIC)));

    // Ovos geradores
    public static final DeferredItem<Item> OVO_CARANGUEJO = ITEMS.register("ovo_caranguejo_inquilino",
            () -> new DeferredSpawnEggItem(ModEntities.CARANGUEJO, 0x8A5A2B, 0xD8542E, new Item.Properties()));
    public static final DeferredItem<Item> OVO_POLVO = ITEMS.register("ovo_polvo_gatuno",
            () -> new DeferredSpawnEggItem(ModEntities.POLVO, 0x7A2E6B, 0xE9C46A, new Item.Properties()));
    public static final DeferredItem<Item> OVO_CUPIM = ITEMS.register("ovo_cupim_arquivista",
            () -> new DeferredSpawnEggItem(ModEntities.CUPIM, 0xCDB58A, 0x5A3A1E, new Item.Properties()));
    public static final DeferredItem<Item> OVO_CANDEIA = ITEMS.register("ovo_agua_viva_candeia",
            () -> new DeferredSpawnEggItem(ModEntities.CANDEIA, 0x2A6F8F, 0xF4F1BB, new Item.Properties()));
    public static final DeferredItem<Item> OVO_NAU = ITEMS.register("ovo_nau_errante",
            () -> new DeferredSpawnEggItem(ModEntities.NAU, 0x1F3A5F, 0xD4AF37,
                    new Item.Properties().rarity(Rarity.EPIC)));

    static {
        ITEMS.registerSimpleBlockItem(ModBlocks.ESTUQUE_VERMELHO);
        ITEMS.registerSimpleBlockItem(ModBlocks.ESTUQUE_LARANJA);
        ITEMS.registerSimpleBlockItem(ModBlocks.ESTUQUE_VERDE);
        ITEMS.registerSimpleBlockItem(ModBlocks.TRELICA);
        ITEMS.registerSimpleBlockItem(ModBlocks.ARGILA_PEROLADA);
        ITEMS.registerSimpleBlockItem(ModBlocks.PEDRA_CAIADA);
        ITEMS.registerSimpleBlockItem(ModBlocks.OSTRA);
        ITEMS.registerSimpleBlockItem(ModBlocks.ERVA_ALVA);
        ITEMS.registerSimpleBlockItem(ModBlocks.ARBUSTO_LUME);
        ITEMS.registerSimpleBlockItem(ModBlocks.CUPINZEIRO);
        ITEMS.registerSimpleBlockItem(ModBlocks.SINO_NAU);
        ITEMS.registerSimpleBlockItem(ModBlocks.LANTERNA_CANDEIA);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ABA = TABS.register("vulnolom",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vulnolom"))
                    .icon(() -> new ItemStack(ANCORA.get()))
                    .displayItems((parametros, saida) -> ITEMS.getEntries().forEach(entrada -> {
                        Item item = entrada.get();
                        if (item == REGISTRO.get()) {
                            for (int pagina = 1; pagina <= RegistroItem.PAGINAS; pagina++) {
                                saida.accept(RegistroItem.comPagina(pagina));
                            }
                        } else if (item != BALA_CANHAO.get()) {
                            saida.accept(item);
                        }
                    }))
                    .build());

    private static FoodProperties.Builder food(int nutricao, float saturacao) {
        return new FoodProperties.Builder().nutrition(nutricao).saturationModifier(saturacao);
    }

    private static DeferredItem<Item> comida(String nome, FoodProperties.Builder comida) {
        return ITEMS.register(nome, () -> new Item(new Item.Properties().food(comida.build())));
    }

    private static DeferredItem<Item> tigela(String nome, FoodProperties.Builder comida) {
        return ITEMS.register(nome, () -> new Item(new Item.Properties().stacksTo(16)
                .food(comida.usingConvertsTo(Items.BOWL).build())));
    }

    private static DeferredItem<Item> armadura(String nome, Holder<ArmorMaterial> material, ArmorItem.Type tipo,
            int durabilidade) {
        return ITEMS.register(nome, () -> new ArmorItem(material, tipo,
                new Item.Properties().durability(tipo.getDurability(durabilidade))));
    }

    private ModItems() {
    }
}
