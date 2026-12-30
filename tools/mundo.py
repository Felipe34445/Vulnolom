#!/usr/bin/env python3
"""A dimensao Mata Livida: tipo, relevo, biomas, arvores e minerios.

Uso, na raiz do projeto:  python3 tools/mundo.py
"""
import json
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
NS = "livida"
DATA = RAIZ / f"src/main/resources/data/{NS}"
BASE = Path(__file__).resolve().parent / "base_overworld.json"


def salvar(rel, obj):
    p = DATA / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def estado(nome, **props):
    obj = {"Name": nome if ":" in nome else f"{NS}:{nome}"}
    if props:
        obj["Properties"] = {k: str(v).lower() for k, v in props.items()}
    return obj


def simples(nome, **props):
    return {"type": "minecraft:simple_state_provider", "state": estado(nome, **props)}


# ------------------------------------------------------------------ dimensao
def dimensao():
    salvar("dimension_type/mata_livida.json", {
        "ultrawarm": False, "natural": True, "coordinate_scale": 1.0, "has_skylight": True, "has_ceiling": False,
        "ambient_light": 0.12, "fixed_time": 12200, "monster_spawn_light_level": 0,
        "monster_spawn_block_light_limit": 0, "piglin_safe": False, "bed_works": True,
        "respawn_anchor_works": False, "has_raids": False, "logical_height": 384, "min_y": -64, "height": 384,
        "infiniburn": "#minecraft:infiniburn_overworld", "effects": f"{NS}:mata_livida"})

    def ponto(bioma, umidade):
        return {"biome": f"{NS}:{bioma}", "parameters": {
            "temperature": [-1.0, 1.0], "humidity": umidade, "continentalness": [-1.0, 1.0],
            "erosion": [-1.0, 1.0], "weirdness": [-1.0, 1.0], "depth": 0.0, "offset": 0.0}}

    salvar("dimension/mata_livida.json", {
        "type": f"{NS}:mata_livida",
        "generator": {"type": "minecraft:noise", "settings": f"{NS}:mata",
                      "biome_source": {"type": "minecraft:multi_noise", "biomes": [
                          ponto("bosque_livido", [-0.2, 0.2]), ponto("brejo_das_cinzas", [0.35, 1.0]),
                          ponto("campo_branco", [-1.0, -0.35])]}}})


# ------------------------------------------------------------------ relevo
def bloco(nome):
    return {"type": "minecraft:block", "result_state": estado(nome if ":" in nome else f"{NS}:{nome}")}


def se(condicao, entao):
    return {"type": "minecraft:condition", "if_true": condicao, "then_run": entao}


def seq(*itens):
    return {"type": "minecraft:sequence", "sequence": list(itens)}


def gradiente(nome, verdadeiro, falso):
    return {"type": "minecraft:vertical_gradient", "random_name": nome, "true_at_and_below": verdadeiro,
            "false_at_and_above": falso}


def fundura(somar):
    return {"type": "minecraft:stone_depth", "offset": 0, "add_surface_depth": somar, "secondary_depth_range": 0,
            "surface_type": "floor"}


def relevo():
    """O relevo do mundo normal, com o mar mais baixo (menos oceano) e o chao da mata."""
    base = json.loads(BASE.read_text())
    base["sea_level"] = 48
    base["ore_veins_enabled"] = False
    base["spawn_target"] = []
    seco = {"type": "minecraft:water", "offset": -1, "surface_depth_multiplier": 0, "add_stone_depth": False}
    base["surface_rule"] = seq(
        se(gradiente("minecraft:bedrock_floor", {"above_bottom": 0}, {"above_bottom": 5}), bloco("minecraft:bedrock")),
        se({"type": "minecraft:above_preliminary_surface"}, seq(
            se(fundura(False), seq(se(seco, bloco("relva_palida")), bloco("terra_cinzenta"))),
            se(fundura(True), bloco("terra_cinzenta")))),
        se(gradiente("minecraft:deepslate", {"absolute": 0}, {"absolute": 8}), bloco("minecraft:deepslate")))
    salvar("worldgen/noise_settings/mata.json", base)


# ------------------------------------------------------------------ arvores e plantas
def arvore(tronco, copa, decorar=0.16):
    enfeites = []
    if decorar:
        enfeites.append({"type": "minecraft:attached_to_leaves", "probability": decorar, "exclusion_radius_xz": 0,
                         "exclusion_radius_y": 1, "required_empty_blocks": 2,
                         "block_provider": simples("cortina_de_musgo"), "directions": ["down"]})
    return {"trunk_provider": simples("tronco_livido", axis="y"), "trunk_placer": tronco,
            "foliage_provider": simples("folhas_lividas", distance=7, persistent=False, waterlogged=False),
            "foliage_placer": copa, "dirt_provider": simples("terra_cinzenta"), "ignore_vines": True,
            "force_dirt": False, "decorators": enfeites}


def arvores():
    alta = arvore({"type": "minecraft:dark_oak_trunk_placer", "base_height": 7, "height_rand_a": 3,
                   "height_rand_b": 1},
                  {"type": "minecraft:dark_oak_foliage_placer", "radius": 0, "offset": 0})
    alta["minimum_size"] = {"type": "minecraft:three_layers_feature_size", "limit": 1, "upper_limit": 1,
                            "lower_size": 0, "middle_size": 1, "upper_size": 2}
    fina = arvore({"type": "minecraft:straight_trunk_placer", "base_height": 6, "height_rand_a": 3,
                   "height_rand_b": 0},
                  {"type": "minecraft:blob_foliage_placer", "radius": 2, "offset": 0, "height": 3}, 0.22)
    fina["minimum_size"] = {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1}
    torta = arvore({"type": "minecraft:forking_trunk_placer", "base_height": 5, "height_rand_a": 2,
                    "height_rand_b": 2},
                   {"type": "minecraft:acacia_foliage_placer", "radius": 2, "offset": 0}, 0.3)
    torta["minimum_size"] = {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 2}
    for nome, cfg in (("arvore_alta", alta), ("arvore_fina", fina), ("arvore_torta", torta)):
        salvar(f"worldgen/configured_feature/{nome}.json", {"type": "minecraft:tree", "config": cfg})


SOBREVIVE = {"type": "minecraft:block_predicate_filter", "predicate": {
    "type": "minecraft:would_survive", "state": estado("muda_livida", stage=0)}}


def dentro(nome):
    return {"feature": f"{NS}:{nome}", "placement": [SOBREVIVE]}


def configurada(nome, obj):
    salvar(f"worldgen/configured_feature/{nome}.json", obj)


def colocada(nome, feature, *lugar):
    salvar(f"worldgen/placed_feature/{nome}.json",
           {"feature": feature if ":" in feature else f"{NS}:{feature}", "placement": list(lugar)})


def conta(n):
    return {"type": "minecraft:count", "count": n}


def raro(n):
    return {"type": "minecraft:rarity_filter", "chance": n}


ESPALHA = {"type": "minecraft:in_square"}
BIOMA = {"type": "minecraft:biome"}


def altura(mapa):
    return {"type": "minecraft:heightmap", "heightmap": mapa}


def mancha(nome, bloco_nome, tentativas, **props):
    configurada(nome, {"type": "minecraft:random_patch", "config": {
        "tries": tentativas, "xz_spread": 6, "y_spread": 2,
        "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": simples(bloco_nome, **props)}},
                    "placement": [{"type": "minecraft:block_predicate_filter",
                                   "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}}]}}})


def vegetacao():
    arvores()
    seco = {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0}
    configurada("mistura_do_bosque", {"type": "minecraft:random_selector", "config": {
        "features": [{"chance": 0.3, "feature": dentro("arvore_fina")},
                     {"chance": 0.18, "feature": dentro("arvore_torta")}],
        "default": dentro("arvore_alta")}})
    configurada("mistura_do_brejo", {"type": "minecraft:random_selector", "config": {
        "features": [{"chance": 0.35, "feature": dentro("arvore_fina")}], "default": dentro("arvore_torta")}})
    configurada("mistura_do_campo", {"type": "minecraft:random_selector", "config": {
        "features": [{"chance": 0.5, "feature": dentro("arvore_torta")}], "default": dentro("arvore_fina")}})
    colocada("arvores_do_bosque", "mistura_do_bosque", conta(11), ESPALHA, seco, altura("OCEAN_FLOOR"), BIOMA)
    colocada("arvores_do_brejo", "mistura_do_brejo", conta(4), ESPALHA,
             {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 1}, altura("OCEAN_FLOOR"), BIOMA)
    colocada("arvores_do_campo", "mistura_do_campo", raro(5), ESPALHA, seco, altura("OCEAN_FLOOR"), BIOMA)

    mancha("capim_palido", "capim_palido", 40)
    mancha("flor_fantasma", "flor_fantasma", 20)
    mancha("arbusto_rubro", "arbusto_rubro", 8, age=1)
    colocada("capim_palido", "capim_palido", conta(3), ESPALHA, altura("WORLD_SURFACE_WG"), BIOMA)
    colocada("flor_fantasma", "flor_fantasma", raro(3), ESPALHA, altura("WORLD_SURFACE_WG"), BIOMA)
    colocada("arbusto_rubro", "arbusto_rubro", raro(7), ESPALHA, altura("WORLD_SURFACE_WG"), BIOMA)


def minerios():
    def alvo(tag, nome):
        return {"target": {"predicate_type": "minecraft:tag_match", "tag": tag}, "state": estado(nome)}

    configurada("minerio_de_ambar", {"type": "minecraft:ore", "config": {
        "size": 6, "discard_chance_on_air_exposure": 0.0, "targets": [
            alvo("minecraft:stone_ore_replaceables", "minerio_de_ambar"),
            alvo("minecraft:deepslate_ore_replaceables", "minerio_de_ambar")]}})
    colocada("minerio_de_ambar", "minerio_de_ambar", conta(14), ESPALHA,
             {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid",
                                                           "min_inclusive": {"absolute": -32},
                                                           "max_inclusive": {"absolute": 96}}}, BIOMA)
    configurada("pedra_de_ambar", {"type": "minecraft:forest_rock", "config": {"state": estado("minerio_de_ambar")}})
    colocada("pedra_de_ambar", "pedra_de_ambar", raro(9), ESPALHA, altura("MOTION_BLOCKING"), BIOMA)


# ------------------------------------------------------------------ biomas
# Uma unica ordem para todos os biomas: o jogo recusa ordens conflitantes.
VEGETACAO = [f"{NS}:arvores_do_bosque", f"{NS}:arvores_do_brejo", f"{NS}:arvores_do_campo", f"{NS}:capim_palido",
             f"{NS}:flor_fantasma", f"{NS}:arbusto_rubro", "minecraft:glow_lichen", "minecraft:brown_mushroom_normal"]


def bioma(nome, neblina, agua, plantas, cinza=0.012):
    etapas = [[] for _ in range(11)]
    etapas[2] = ["minecraft:amethyst_geode", f"{NS}:pedra_de_ambar"]
    etapas[3] = ["minecraft:monster_room", "minecraft:monster_room_deep"]
    etapas[6] = ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_tuff", "minecraft:ore_coal_upper",
                 "minecraft:ore_coal_lower", "minecraft:ore_iron_upper", "minecraft:ore_iron_middle",
                 "minecraft:ore_iron_small", "minecraft:ore_gold", "minecraft:ore_redstone", "minecraft:ore_diamond",
                 "minecraft:ore_diamond_buried", "minecraft:ore_lapis", "minecraft:ore_copper",
                 f"{NS}:minerio_de_ambar"]
    etapas[8] = ["minecraft:spring_water"]
    etapas[9] = [f for f in VEGETACAO if f in plantas or f.startswith("minecraft:")]
    salvar(f"worldgen/biome/{nome}.json", {
        "has_precipitation": False, "temperature": 0.5, "downfall": 0.4,
        "effects": {
            "fog_color": neblina, "sky_color": neblina, "water_color": agua, "water_fog_color": 0x23232B,
            "grass_color": 0xC4C4BC, "foliage_color": 0xC4C4BC,
            "particle": {"options": {"type": "minecraft:white_ash"}, "probability": cinza},
            "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 4000, "block_search_extent": 8,
                           "offset": 2.0},
            "music": {"sound": "minecraft:music.overworld.deep_dark", "min_delay": 6000, "max_delay": 18000,
                      "replace_current_music": False}},
        "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]},
        "features": etapas, "spawners": {}, "spawn_costs": {}})


def biomas():
    def meus(*n):
        return [f"{NS}:{x}" for x in n]

    bioma("bosque_livido", 0x9C9AA2, 0x8A8E9C, meus("arvores_do_bosque", "capim_palido", "flor_fantasma",
                                                    "arbusto_rubro"))
    bioma("brejo_das_cinzas", 0x84828A, 0x6E6E78, meus("arvores_do_brejo", "capim_palido", "arbusto_rubro"), 0.03)
    bioma("campo_branco", 0xB4B2B8, 0x9A9EAC, meus("arvores_do_campo", "capim_palido", "flor_fantasma"), 0.006)


if __name__ == "__main__":
    dimensao()
    relevo()
    vegetacao()
    minerios()
    biomas()
    print("mundo gerado")
