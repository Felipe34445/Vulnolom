#!/usr/bin/env python3
"""Gera a dimensao Vulnolom: ruidos, relevo, biomas, vegetacao e (com --previa) um mapa.

Uso, na raiz do projeto:  python3 tools/mundo.py [--previa pasta]

A funcao de altura e descrita uma vez so; o mesmo arvore de "density functions" vira o
JSON do jogo e e avaliada aqui em numpy para desenhar o mapa de conferencia.
"""
import json
import sys
from pathlib import Path

import numpy as np

RAIZ = Path(__file__).resolve().parent.parent
DADOS = RAIZ / "src/main/resources/data/vulnolom"
NS = "vulnolom"
MAR = 63


def salvar(rel, obj):
    p = DADOS / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


# ================================================================== ruidos
RUIDOS = {
    "ilhas": (-9, [1.0, 0.7, 0.45, 0.25, 0.15]),
    "reinos": (-11, [1.0]),
    "recifes": (-8, [1.0, 0.5]),
    "serras": (-7, [1.0, 0.5, 0.25]),
    "espinhos": (-6, [1.0, 0.4]),
    "relevo": (-5, [1.0, 0.5]),
}

# ================================================================== arvore de densidade
def ruido(nome, xz=1.0, y=0.0):
    return {"type": "minecraft:noise", "noise": f"{NS}:{nome}", "xz_scale": xz, "y_scale": y}


def clima(nome):
    return {"type": "minecraft:flat_cache", "argument": {
        "type": "minecraft:shifted_noise", "noise": f"{NS}:{nome}", "shift_x": "minecraft:shift_x",
        "shift_y": 0.0, "shift_z": "minecraft:shift_z", "xz_scale": 1.0, "y_scale": 0.0}}


def op(tipo, a, b):
    return {"type": f"minecraft:{tipo}", "argument1": a, "argument2": b}


def soma(a, b):
    return op("add", a, b)


def vezes(a, b):
    return op("mul", a, b)


def spline(coord, pontos):
    """pontos: [(local, valor)] com derivada zero (curvas suaves, sem ultrapassagem)."""
    return {"type": "minecraft:spline", "spline": {"coordinate": coord, "points": [
        {"location": float(x), "value": float(v), "derivative": 0.0} for x, v in pontos]}}


def prender(x, lo, hi):
    return {"type": "minecraft:clamp", "input": x, "min": float(lo), "max": float(hi)}


def modulo(x):
    return {"type": "minecraft:abs", "argument": x}


CONTINENTES = f"{NS}:continentes"
REINO = f"{NS}:reino"
ESTRANHEZA = f"{NS}:estranheza"
UMIDADE = f"{NS}:umidade"

# Limiares usados ao mesmo tempo no relevo e nos biomas.
C_PRAIA = 0.13
C_TERRA = 0.19
C_ALTO = 0.33
UMIDO = 0.22
ESPINHO = 0.34

funcoes = {
    "continentes": clima("ilhas"),
    "reino": clima("reinos"),
    "umidade": clima("recifes"),
    "estranheza": clima("espinhos"),
}

# 1 em Belamavia, 0 em Bravovento (a ilha menor), com transicao curta.
FRONTEIRA = -0.10
BELAMAVIA = spline(REINO, [(FRONTEIRA - 0.05, 0.0), (FRONTEIRA + 0.05, 1.0)])
BRAVOVENTO = soma(1.0, vezes(-1.0, BELAMAVIA))

base = spline(CONTINENTES, [(-1.0, 30), (-0.30, 38), (-0.05, 47), (0.07, 57), (C_PRAIA, 64),
                            (C_TERRA, 67), (0.30, 73), (0.50, 81), (1.0, 88)])
montanhas = vezes(
    vezes(spline(CONTINENTES, [(0.22, 0.0), (0.48, 1.0)]), BELAMAVIA),
    soma(20.0, vezes(58.0, prender(soma(1.0, vezes(-3.0, modulo(ruido("serras")))), 0.0, 1.0))))
# Bravovento: ilha menor (bordas recuadas) e picos finos como espinhos.
espinhos = vezes(
    vezes(spline(CONTINENTES, [(0.20, 0.0), (0.30, 1.0)]), BRAVOVENTO),
    spline(ESTRANHEZA, [(0.30, 0.0), (ESPINHO, 2.0), (0.48, 12.0), (0.75, 58.0)]))
encolhe = vezes(BRAVOVENTO, spline(CONTINENTES, [(0.07, 0.0), (0.18, -2.0), (0.40, -8.0)]))
recife = vezes(
    spline(UMIDADE, [(UMIDO - 0.05, 0.0), (UMIDO + 0.08, 1.0)]),
    spline(CONTINENTES, [(-0.36, 0.0), (-0.16, 13.0), (0.0, 10.0), (C_PRAIA, 0.0)]))

funcoes["altura"] = {"type": "minecraft:flat_cache", "argument": {"type": "minecraft:cache_2d", "argument":
    soma(base, soma(montanhas, soma(espinhos, soma(encolhe, recife))))}}

ALTURA_MENOS_Y = soma(f"{NS}:altura", {"type": "minecraft:y_clamped_gradient", "from_y": -64, "to_y": 320,
                                        "from_value": 64.0, "to_value": -320.0})
DENSIDADE = {"type": "minecraft:interpolated", "argument":
             soma(prender(vezes(ALTURA_MENOS_Y, 0.0625), -1.0, 1.0), vezes(0.30, ruido("relevo", 1.0, 1.0)))}


# ================================================================== avaliacao em numpy
class Perlin:
    GRAD = np.array([(1, 1, 0), (-1, 1, 0), (1, -1, 0), (-1, -1, 0), (1, 0, 1), (-1, 0, 1), (1, 0, -1),
                     (-1, 0, -1), (0, 1, 1), (0, -1, 1), (0, 1, -1), (0, -1, -1), (1, 1, 0), (0, -1, 1),
                     (-1, 1, 0), (0, -1, -1)], dtype=float)

    def __init__(self, rng):
        self.o = rng.random(3) * 256
        p = rng.permutation(256)
        self.p = np.concatenate([p, p])

    def __call__(self, x, z):
        x = x + self.o[0]
        y = np.zeros_like(x) + self.o[1]
        z = z + self.o[2]
        xi, yi, zi = np.floor(x).astype(int), np.floor(y).astype(int), np.floor(z).astype(int)
        xf, yf, zf = x - xi, y - yi, z - zi
        s = lambda t: t * t * t * (t * (t * 6 - 15) + 10)
        u, v, w = s(xf), s(yf), s(zf)
        p = self.p

        def g(dx, dy, dz):
            h = p[(p[(p[(xi + dx) & 255] + yi + dy) & 255] + zi + dz) & 255] & 15
            gr = self.GRAD[h]
            return gr[..., 0] * (xf - dx) + gr[..., 1] * (yf - dy) + gr[..., 2] * (zf - dz)

        lerp = lambda a, b, t: a + t * (b - a)
        return lerp(lerp(lerp(g(0, 0, 0), g(1, 0, 0), u), lerp(g(0, 1, 0), g(1, 1, 0), u), v),
                    lerp(lerp(g(0, 0, 1), g(1, 0, 1), u), lerp(g(0, 1, 1), g(1, 1, 1), u), v), w)


class Ruido:
    """Mesma composicao do NormalNoise do jogo (a semente nao precisa coincidir)."""

    def __init__(self, primeira, amps, rng):
        self.primeira, self.amps = primeira, amps
        n = len(amps)
        nao_zero = [i for i, a in enumerate(amps) if a != 0]
        self.fator = (1 / 6) / (0.1 * (1 + 1 / (max(nao_zero) - min(nao_zero) + 1)))
        self.a = [Perlin(rng) for _ in range(n)]
        self.b = [Perlin(rng) for _ in range(n)]

    def _um(self, camadas, x, z):
        n = len(self.amps)
        f, v = 2.0 ** self.primeira, 2.0 ** (n - 1) / (2.0 ** n - 1)
        total = 0
        for amp, c in zip(self.amps, camadas):
            total = total + amp * c(x * f, z * f) * v
            f, v = f * 2, v / 2
        return total

    def __call__(self, x, z):
        k = 1.0181268882175227
        return (self._um(self.a, x, z) + self._um(self.b, x * k, z * k)) * self.fator


def avaliar(f, x, z, ruidos, cache):
    if isinstance(f, (int, float)):
        return np.full(x.shape, float(f))
    if isinstance(f, str):
        if f not in cache:
            cache[f] = avaliar(funcoes[f.split(":")[1]], x, z, ruidos, cache)
        return cache[f]
    t = f["type"].split(":")[1]
    if t in ("flat_cache", "cache_2d", "interpolated"):
        return avaliar(f["argument"], x, z, ruidos, cache)
    if t in ("noise", "shifted_noise"):
        return ruidos[f["noise"].split(":")[1]](x, z)
    if t == "add":
        return avaliar(f["argument1"], x, z, ruidos, cache) + avaliar(f["argument2"], x, z, ruidos, cache)
    if t == "mul":
        return avaliar(f["argument1"], x, z, ruidos, cache) * avaliar(f["argument2"], x, z, ruidos, cache)
    if t == "abs":
        return np.abs(avaliar(f["argument"], x, z, ruidos, cache))
    if t == "clamp":
        return np.clip(avaliar(f["input"], x, z, ruidos, cache), f["min"], f["max"])
    if t == "spline":
        s = f["spline"]
        c = avaliar(s["coordinate"], x, z, ruidos, cache)
        loc = np.array([p["location"] for p in s["points"]])
        val = np.array([p["value"] for p in s["points"]])
        i = np.clip(np.searchsorted(loc, c, side="right") - 1, 0, len(loc) - 2)
        k = np.clip((c - loc[i]) / (loc[i + 1] - loc[i]), 0, 1)
        k = k * k * (3 - 2 * k)  # spline de Hermite com derivadas zero
        return val[i] + (val[i + 1] - val[i]) * k
    raise ValueError(t)


# ================================================================== biomas
TUDO = [-1.2, 1.2]
OCEANO, PRAIA, INTERIOR, ALTO = [-1.2, C_PRAIA], [C_PRAIA, C_TERRA], [C_TERRA, C_ALTO], [C_ALTO, 1.2]
BRAV, BELA = [-1.2, FRONTEIRA], [FRONTEIRA, 1.2]
MANSO, AGUDO = [-1.2, ESPINHO], [ESPINHO, 1.2]

ZONAS = [  # (bioma, reino, umidade, continentes, estranheza)
    ("mar_quebrado", TUDO, [-1.2, UMIDO], OCEANO, TUDO),
    ("recife_das_perolas", TUDO, [UMIDO, 1.2], OCEANO, TUDO),
    ("praia_de_bravovento", BRAV, TUDO, PRAIA, TUDO),
    ("campos_de_bravovento", BRAV, TUDO, INTERIOR, MANSO),
    ("campos_de_bravovento", BRAV, TUDO, ALTO, MANSO),
    ("espinhos_de_bravovento", BRAV, TUDO, INTERIOR, AGUDO),
    ("espinhos_de_bravovento", BRAV, TUDO, ALTO, AGUDO),
    ("selva_de_belamavia", BELA, TUDO, PRAIA, TUDO),
    ("selva_de_belamavia", BELA, TUDO, INTERIOR, TUDO),
    ("montes_de_belamavia", BELA, TUDO, ALTO, TUDO),
]


def mapa_biomas(valores):
    t, u, c, e = valores
    nomes = sorted({z[0] for z in ZONAS})
    saida = np.full(c.shape, -1)
    for nome, rt, ru, rc, re in ZONAS:
        m = (t >= rt[0]) & (t <= rt[1]) & (u >= ru[0]) & (u <= ru[1]) & (c >= rc[0]) & (c <= rc[1]) \
            & (e >= re[0]) & (e <= re[1])
        saida[m & (saida < 0)] = nomes.index(nome)
    return saida, nomes


def previa(pasta):
    from PIL import Image
    rng = np.random.default_rng(7)
    ruidos = {n: Ruido(a, b, rng) for n, (a, b) in RUIDOS.items()}
    passo, lado = 10, 600
    eixo = (np.arange(lado) - lado / 2) * passo
    x, z = np.meshgrid(eixo, eixo)
    cache = {}
    h = avaliar(f"{NS}:altura", x, z, ruidos, cache)
    valores = [avaliar(f"{NS}:{n}", x, z, ruidos, cache) for n in ("reino", "umidade", "continentes", "estranheza")]
    biomas, nomes = mapa_biomas(valores)
    cores = {"mar_quebrado": (30, 70, 130), "recife_das_perolas": (50, 170, 180),
             "praia_de_bravovento": (230, 215, 160),
             "campos_de_bravovento": (165, 185, 100), "espinhos_de_bravovento": (150, 150, 160),
             "selva_de_belamavia": (60, 140, 60), "montes_de_belamavia": (30, 90, 40)}
    img = np.zeros(x.shape + (3,))
    for i, n in enumerate(nomes):
        img[biomas == i] = cores[n]
    agua = h < MAR
    img[agua] = img[agua] * 0.35 + np.array((20, 60, 120)) * 0.65
    img[~agua] *= np.clip(0.75 + (h[~agua] - MAR) / 110, 0.7, 1.55)[..., None]
    Path(pasta).mkdir(parents=True, exist_ok=True)
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).save(Path(pasta) / "mapa.png")
    print("terra: %.1f%%  altura max %.0f  min %.0f" % (100 * (~agua).mean(), h.max(), h.min()))
    for n in nomes:
        print("  %-24s %.1f%%" % (n, 100 * (biomas == nomes.index(n)).mean()))
    print("  desvio dos ruidos:", {n: round(float(r(x, z).std()), 3) for n, r in ruidos.items()})


# ================================================================== superficie
def bloco(nome, **props):
    estado = {"Name": nome if ":" in nome else f"minecraft:{nome}"}
    if props:
        estado["Properties"] = {k: str(v) for k, v in props.items()}
    return estado


def por(nome):
    return {"type": "minecraft:block", "result_state": bloco(nome)}


def seq(*regras):
    return {"type": "minecraft:sequence", "sequence": list(regras)}


def se(cond, regra):
    return {"type": "minecraft:condition", "if_true": cond, "then_run": regra}


def bioma(*nomes):
    return {"type": "minecraft:biome", "biome_is": [f"{NS}:{n}" for n in nomes]}


def acima(y):
    return {"type": "minecraft:y_above", "anchor": {"absolute": y}, "surface_depth_multiplier": 0,
            "add_stone_depth": False}


def nao(cond):
    return {"type": "minecraft:not", "invert": cond}


def superficie():
    chao = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor",
            "add_surface_depth": False, "secondary_depth_range": 0}
    subsolo = dict(chao, add_surface_depth=True)
    seco = {"type": "minecraft:water", "offset": 0, "surface_depth_multiplier": 0, "add_stone_depth": False}
    topo = seq(
        se(bioma("mar_quebrado"), seq(se(nao(acima(46)), por("gravel")), por("sand"))),
        se(bioma("recife_das_perolas"), por("sand")),
        se(bioma("espinhos_de_bravovento"), seq(
            se(acima(104), por("calcite")),
            se(acima(86), seq(se({"type": "minecraft:noise_threshold", "noise": "minecraft:surface",
                                  "min_threshold": 0.0, "max_threshold": 10.0}, por("andesite")), por("stone"))))),
        se(nao(acima(65)), por("sand")),
        se(bioma("praia_de_bravovento"), por("sand")),
        se(bioma("montes_de_belamavia"), se({"type": "minecraft:steep"}, por("stone"))),
        se(seco, por("grass_block")),
        por("dirt"))
    fundo = seq(
        se(bioma("mar_quebrado", "recife_das_perolas", "praia_de_bravovento"), por("sandstone")),
        se(bioma("espinhos_de_bravovento"), se(acima(86), por("stone"))),
        se(nao(acima(65)), por("sandstone")),
        por("dirt"))
    return seq(
        se({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor",
            "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, por("bedrock")),
        se({"type": "minecraft:above_preliminary_surface"}, seq(se(chao, topo), se(subsolo, fundo))))


# ================================================================== vegetacao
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
        "palmeiras_praia": ("palmeira", [raro(3), NO_QUADRADO, sem_agua, altura_em("OCEAN_FLOOR"),
                                         filtro(solo_praia, VAZIO), NO_BIOMA]),
        "palmeiras_campos": ("palmeira", [raro(4), NO_QUADRADO, sem_agua, altura_em("OCEAN_FLOOR"),
                                          filtro(solo_praia, VAZIO), NO_BIOMA]),
        "erva_alva": ("erva_alva", [raro(9), NO_QUADRADO, altura_em("MOTION_BLOCKING"), NO_BIOMA]),
        "arbusto_lume": ("arbusto_lume", [raro(12), NO_QUADRADO, altura_em("MOTION_BLOCKING"), NO_BIOMA]),
        "cupinzeiros": ("cupinzeiro", [raro(14), NO_QUADRADO, altura_em("MOTION_BLOCKING_NO_LEAVES"),
                                       filtro(solo_terra, VAZIO), NO_BIOMA]),
        "ostras": ("ostras", [raro(2), NO_QUADRADO, altura_em("OCEAN_FLOOR_WG"), NO_BIOMA]),
        "ostras_raras": ("ostras", [raro(18), NO_QUADRADO, altura_em("OCEAN_FLOOR_WG"), NO_BIOMA]),
    }
    for nome, obj in configuradas.items():
        salvar(f"worldgen/configured_feature/{nome}.json", obj)
    for nome, (base_, lugar) in colocadas.items():
        salvar(f"worldgen/placed_feature/{nome}.json", {"feature": f"{NS}:{base_}", "placement": lugar})


# ================================================================== biomas
MINERIOS = [f"minecraft:{n}" for n in (
    "ore_dirt ore_gravel ore_granite_upper ore_granite_lower ore_diorite_upper ore_diorite_lower "
    "ore_andesite_upper ore_andesite_lower ore_tuff ore_coal_upper ore_coal_lower ore_iron_upper "
    "ore_iron_middle ore_iron_small ore_gold ore_gold_lower ore_redstone ore_redstone_lower ore_diamond "
    "ore_diamond_medium ore_diamond_large ore_diamond_buried ore_lapis ore_lapis_buried ore_copper "
    "disk_sand disk_clay disk_gravel").split()]

# Uma unica ordem global: biomas com ordens diferentes derrubam o jogo ("feature order cycle").
ORDEM_VEGETAL = [
    "minecraft:glow_lichen", f"{NS}:cupinzeiros", "minecraft:bamboo_light", f"{NS}:palmeiras_praia",
    f"{NS}:palmeiras_campos", "minecraft:trees_jungle", "minecraft:trees_sparse_jungle", "minecraft:flower_warm",
    f"{NS}:erva_alva", f"{NS}:arbusto_lume", "minecraft:patch_grass_jungle", "minecraft:patch_grass_plain",
    "minecraft:patch_sugar_cane", "minecraft:patch_melon_sparse", "minecraft:vines",
    "minecraft:warm_ocean_vegetation", "minecraft:seagrass_warm", "minecraft:seagrass_normal",
    "minecraft:kelp_warm", "minecraft:sea_pickle", f"{NS}:ostras", f"{NS}:ostras_raras"]


def nasce(tipo, peso, a, b):
    return {"type": tipo if ":" in tipo else f"minecraft:{tipo}", "weight": peso, "minCount": a, "maxCount": b}


def um_bioma(*, ceu, neblina, agua, fundo, grama=None, folha=None, chuva=True, temperatura=0.85,
             vegetal=(), monstros=(), ambiente=(), criaturas=(), peixes=True, musica=None):
    efeitos = {"sky_color": ceu, "fog_color": neblina, "water_color": agua, "water_fog_color": fundo,
               "particle": {"options": {"type": "minecraft:white_ash"}, "probability": 0.0007},
               "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000,
                              "block_search_extent": 8, "offset": 2.0}}
    if grama:
        efeitos["grass_color"] = grama
    if folha:
        efeitos["foliage_color"] = folha
    if musica:
        efeitos["music"] = {"sound": musica, "min_delay": 12000, "max_delay": 24000,
                            "replace_current_music": False}
    veg = [f for f in ORDEM_VEGETAL if f in {v if ":" in v else f"minecraft:{v}" for v in vegetal}]
    faltando = {v if ":" in v else f"minecraft:{v}" for v in vegetal} - set(veg)
    assert not faltando, faltando
    agua_viva = [nasce("squid", 8, 1, 3)]
    pequenos = [nasce("tropical_fish", 25, 4, 8), nasce("pufferfish", 8, 1, 3), nasce("cod", 10, 3, 6)]
    return {
        "has_precipitation": chuva, "temperature": temperatura, "downfall": 0.8, "effects": efeitos,
        "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground"]},
        "features": [[], [], ["minecraft:amethyst_geode"], [], [], [], MINERIOS, [],
                     ["minecraft:spring_water", "minecraft:spring_lava"], veg, ["minecraft:freeze_top_layer"]],
        "spawners": {
            "monster": list(monstros), "creature": list(criaturas), "ambient": list(ambiente), "axolotls": [],
            "underground_water_creature": [nasce("glow_squid", 8, 1, 4)],
            "water_creature": agua_viva if peixes else [], "water_ambient": pequenos if peixes else [],
            "misc": []},
        "spawn_costs": {}}


CARANGUEJO, POLVO, CUPIM, CANDEIA = (f"{NS}:{n}" for n in (
    "caranguejo_inquilino", "polvo_gatuno", "cupim_arquivista", "agua_viva_candeia"))


def biomas_json():
    mar = dict(ceu=0x9FC6DE, neblina=0xCBDADD, agua=0x1F86A8, fundo=0x06303F)
    brav = dict(ceu=0x8CC4EE, neblina=0xE3E6DF, agua=0x2BA6C4, fundo=0x0A4256, grama=0xA9BD62, folha=0x86B348)
    bela = dict(ceu=0x8FCBE0, neblina=0xCFDCCB, agua=0x24A7A0, fundo=0x07403C, grama=0x55B23C, folha=0x3AA52C)
    mato = ["glow_lichen"]
    lista = {
        "mar_quebrado": um_bioma(**mar, vegetal=["seagrass_normal", "kelp_warm", f"{NS}:ostras_raras"],
                                 monstros=[nasce(POLVO, 10, 1, 1)], ambiente=[nasce(CANDEIA, 10, 1, 3)]),
        "recife_das_perolas": um_bioma(
            ceu=0x97CFE6, neblina=0xD6E6E2, agua=0x35C7C4, fundo=0x0B5458,
            vegetal=["warm_ocean_vegetation", "seagrass_warm", "sea_pickle", f"{NS}:ostras"],
            monstros=[nasce(POLVO, 40, 1, 2), nasce(CARANGUEJO, 10, 1, 1)],
            ambiente=[nasce(CANDEIA, 10, 1, 4)], criaturas=[nasce("turtle", 6, 2, 4)]),
        "praia_de_bravovento": um_bioma(
            **brav, vegetal=mato + [f"{NS}:palmeiras_praia", "patch_sugar_cane", "seagrass_warm"],
            monstros=[nasce(CARANGUEJO, 80, 1, 3), nasce(POLVO, 30, 1, 1)], ambiente=[nasce(CANDEIA, 6, 1, 2)],
            criaturas=[nasce("turtle", 8, 2, 4)], musica="minecraft:music.overworld.meadow"),
        "campos_de_bravovento": um_bioma(
            **brav, vegetal=mato + [f"{NS}:palmeiras_campos", "flower_warm", "patch_grass_plain",
                                    "patch_sugar_cane", "patch_melon_sparse"],
            monstros=[nasce(CARANGUEJO, 50, 1, 2), nasce("spider", 20, 1, 2)],
            musica="minecraft:music.overworld.sparse_jungle"),
        "espinhos_de_bravovento": um_bioma(
            **brav, vegetal=mato + ["patch_grass_plain"],
            monstros=[nasce(CARANGUEJO, 70, 1, 2), nasce("spider", 30, 1, 2)],
            musica="minecraft:music.overworld.stony_peaks"),
        "selva_de_belamavia": um_bioma(
            **bela, vegetal=mato + [f"{NS}:cupinzeiros", "bamboo_light", "trees_jungle", "flower_warm",
                                    f"{NS}:erva_alva", f"{NS}:arbusto_lume", "patch_grass_jungle",
                                    "patch_sugar_cane", "patch_melon_sparse", "vines"],
            monstros=[nasce(CUPIM, 70, 1, 3), nasce("spider", 40, 1, 2), nasce(CARANGUEJO, 20, 1, 1)],
            criaturas=[nasce("frog", 8, 2, 4)], temperatura=0.95, musica="minecraft:music.overworld.jungle"),
        "montes_de_belamavia": um_bioma(
            **bela, vegetal=mato + [f"{NS}:cupinzeiros", "trees_sparse_jungle", "flower_warm",
                                    f"{NS}:erva_alva", f"{NS}:arbusto_lume", "patch_grass_jungle", "vines"],
            monstros=[nasce(CUPIM, 50, 1, 2), nasce("spider", 40, 1, 2), nasce(CARANGUEJO, 10, 1, 1)],
            temperatura=0.8, musica="minecraft:music.overworld.jungle"),
    }
    assert set(lista) == {z[0] for z in ZONAS}
    for nome, obj in lista.items():
        salvar(f"worldgen/biome/{nome}.json", obj)


def gerar():
    for nome, (primeira, amps) in RUIDOS.items():
        salvar(f"worldgen/noise/{nome}.json", {"firstOctave": primeira, "amplitudes": amps})
    for nome, f in funcoes.items():
        salvar(f"worldgen/density_function/{nome}.json", f)
    salvar("worldgen/noise_settings/arquipelago.json", {
        "sea_level": MAR, "disable_mob_generation": False, "aquifers_enabled": False,
        "ore_veins_enabled": False, "legacy_random_source": False,
        "default_block": bloco("stone"), "default_fluid": bloco("water", level=0),
        "noise": {"min_y": -64, "height": 320, "size_horizontal": 1, "size_vertical": 2},
        "noise_router": {
            "barrier": 0, "fluid_level_floodedness": 0, "fluid_level_spread": 0, "lava": 0,
            "temperature": REINO, "vegetation": UMIDADE, "continents": CONTINENTES, "erosion": 0,
            "depth": 0, "ridges": ESTRANHEZA,
            "initial_density_without_jaggedness": prender(ALTURA_MENOS_Y, -64, 64),
            "final_density": DENSIDADE, "vein_toggle": 0, "vein_ridged": 0, "vein_gap": 0},
        "spawn_target": [], "surface_rule": superficie()})
    salvar("dimension_type/vulnolom.json", {
        "ultrawarm": False, "natural": True, "coordinate_scale": 1.0, "has_skylight": True,
        "has_ceiling": False, "ambient_light": 0.0, "monster_spawn_light_level": uniforme(0, 7),
        "monster_spawn_block_light_limit": 0, "piglin_safe": False, "bed_works": True,
        "respawn_anchor_works": False, "has_raids": False, "logical_height": 320, "min_y": -64,
        "height": 320, "infiniburn": "#minecraft:infiniburn_overworld", "effects": "minecraft:overworld"})
    salvar("dimension/vulnolom.json", {"type": f"{NS}:vulnolom", "generator": {
        "type": "minecraft:noise", "settings": f"{NS}:arquipelago",
        "biome_source": {"type": "minecraft:multi_noise", "biomes": [
            {"biome": f"{NS}:{nome}", "parameters": {
                "temperature": t, "humidity": u, "continentalness": c, "weirdness": e,
                "erosion": 0.0, "depth": 0.0, "offset": 0.0}}
            for nome, t, u, c, e in ZONAS]}}})
    vegetacao()
    biomas_json()
    print("mundo gerado")


if __name__ == "__main__":
    gerar()
    if "--previa" in sys.argv:
        previa(sys.argv[sys.argv.index("--previa") + 1])
