#!/usr/bin/env python3
"""Plantas e criaturas do mod no mundo normal (features + biome modifiers do NeoForge)."""
import json
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
DADOS = RAIZ / "src/main/resources/data/vulnolom"
NS = "vulnolom"


def salvar(rel, obj):
    caminho = DADOS / rel
    caminho.parent.mkdir(parents=True, exist_ok=True)
    caminho.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def bloco(nome, **props):
    estado = {"Name": nome if ":" in nome else f"minecraft:{nome}"}
    if props:
        estado["Properties"] = {k: str(v) for k, v in props.items()}
    return estado


def estado(nome, **props):
    return {"type": "minecraft:simple_state_provider", "state": bloco(nome, **props)}


def uniforme(a, b):
    return {"type": "minecraft:uniform", "min_inclusive": a, "max_inclusive": b}


def filtro(*preds):
    pred = preds[0] if len(preds) == 1 else {"type": "minecraft:all_of", "predicates": list(preds)}
    return {"type": "minecraft:block_predicate_filter", "predicate": pred}


VAZIO = {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}
AGUA = {"type": "minecraft:matching_fluids", "fluids": "minecraft:water"}
NO_QUADRADO = {"type": "minecraft:in_square"}
NO_BIOMA = {"type": "minecraft:biome"}


def altura_em(mapa):
    return {"type": "minecraft:heightmap", "heightmap": mapa}


def raro(n):
    return {"type": "minecraft:rarity_filter", "chance": n}


def moita(provedor, tentativas, xz, y, preds):
    return {"type": "minecraft:random_patch", "config": {"tries": tentativas, "xz_spread": xz, "y_spread": y,
            "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": provedor}},
                        "placement": [filtro(*preds)]}}}


def vegetacao():
    palmeira = {"type": "minecraft:tree", "config": {
        "decorators": [], "ignore_vines": True, "force_dirt": False,
        "dirt_provider": estado("dirt"), "trunk_provider": estado("jungle_log", axis="y"),
        "foliage_provider": estado("jungle_leaves", distance=7, persistent="false", waterlogged="false"),
        "trunk_placer": {"type": "minecraft:bending_trunk_placer", "base_height": 5, "height_rand_a": 2,
                         "height_rand_b": 1, "min_height_for_leaves": 4, "bend_length": uniforme(1, 2)},
        "foliage_placer": {"type": "minecraft:random_spread_foliage_placer", "radius": 3, "offset": 0,
                           "foliage_height": 2, "leaf_placement_attempts": 55},
        "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0,
                         "upper_size": 1}}}
    lume = {"type": "minecraft:weighted_state_provider", "entries": [
        {"data": bloco(f"{NS}:arbusto_lume", age=1), "weight": 2},
        {"data": bloco(f"{NS}:arbusto_lume", age=2), "weight": 1}]}
    cupinzeiro = {"type": "minecraft:block_column", "config": {
        "direction": "up", "allowed_placement": VAZIO, "prioritize_tip": False,
        "layers": [{"height": uniforme(1, 3), "provider": estado(f"{NS}:cupinzeiro")}]}}
    configuradas = {
        "palmeira": palmeira,
        "erva_alva": moita(estado(f"{NS}:erva_alva"), 14, 5, 2, [VAZIO]),
        "arbusto_lume": moita(lume, 10, 4, 2, [VAZIO]),
        "cupinzeiro": cupinzeiro,
        "ostras": moita(estado(f"{NS}:ostra", waterlogged="true"), 10, 5, 2,
                        [AGUA, {"type": "minecraft:has_sturdy_face", "direction": "up", "offset": [0, -1, 0]}]),
    }
    solo_praia = {"type": "minecraft:matching_blocks", "offset": [0, -1, 0],
                  "blocks": ["minecraft:sand", "minecraft:grass_block", "minecraft:dirt"]}
    solo_terra = {"type": "minecraft:matching_blocks", "offset": [0, -1, 0],
                  "blocks": ["minecraft:grass_block", "minecraft:dirt"]}
    sem_agua = {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0}
    colocadas = {
        "palmeiras_praia": ("palmeira", [raro(8), NO_QUADRADO, sem_agua, altura_em("OCEAN_FLOOR"),
                                         filtro(solo_praia, VAZIO), NO_BIOMA]),
        "erva_alva": ("erva_alva", [raro(24), NO_QUADRADO, altura_em("MOTION_BLOCKING"), NO_BIOMA]),
        "arbusto_lume": ("arbusto_lume", [raro(32), NO_QUADRADO, altura_em("MOTION_BLOCKING"), NO_BIOMA]),
        "cupinzeiros": ("cupinzeiro", [raro(40), NO_QUADRADO, altura_em("MOTION_BLOCKING_NO_LEAVES"),
                                       filtro(solo_terra, VAZIO), NO_BIOMA]),
        "ostras": ("ostras", [raro(8), NO_QUADRADO, altura_em("OCEAN_FLOOR_WG"), NO_BIOMA]),
    }
    for nome, obj in configuradas.items():
        salvar(f"worldgen/configured_feature/{nome}.json", obj)
    for nome, (base_, lugar) in colocadas.items():
        salvar(f"worldgen/placed_feature/{nome}.json", {"feature": f"{NS}:{base_}", "placement": lugar})


# ================================================================== mundo normal
# nome: (biomas, features)
PLANTAS = {
    "palmeiras": ("#minecraft:is_beach", ["palmeiras_praia"]),
    "ervas": ("#minecraft:is_jungle", ["erva_alva", "arbusto_lume"]),
    "cupinzeiros_savana": ("#minecraft:is_savanna", ["cupinzeiros"]),
    "cupinzeiros_selva": ("#minecraft:is_jungle", ["cupinzeiros"]),
    "ostras": (["minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"], ["ostras"]),
}

# criatura: (biomas, peso, minimo, maximo). Alem do peso, cada uma limita quantas nascem por regiao (Raridade).
CRIATURAS = {
    "caranguejo_inquilino": (["minecraft:beach", "minecraft:snowy_beach", "minecraft:stony_shore"], 4, 1, 1),
    "polvo_gatuno": (["minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"], 2, 1, 1),
    "cupim_arquivista": ("#minecraft:is_jungle", 8, 1, 2),
    "agua_viva_candeia": ("#minecraft:is_ocean", 4, 1, 1),
}


def gerar():
    vegetacao()
    for nome, (biomas, features) in PLANTAS.items():
        salvar(f"neoforge/biome_modifier/plantas_{nome}.json", {
            "type": "neoforge:add_features", "biomes": biomas,
            "features": [f"{NS}:{f}" for f in features], "step": "vegetal_decoration"})
    for nome, (biomas, peso, a, b) in CRIATURAS.items():
        salvar(f"neoforge/biome_modifier/spawn_{nome}.json", {
            "type": "neoforge:add_spawns", "biomes": biomas,
            "spawners": {"type": f"{NS}:{nome}", "weight": peso, "minCount": a, "maxCount": b}})
    print("mundo gerado")


if __name__ == "__main__":
    gerar()
