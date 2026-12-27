#!/usr/bin/env python3
"""Constroi as estruturas de Vulnolom (NBT) e o JSON de jigsaw que as espalha pelo mundo.

Uso, na raiz do projeto:  python3 tools/estruturas.py [--previa pasta]

As pecas sao colocadas pelo jogo sem recalcular vizinhos, entao as conexoes de cercas e
vidracas sao resolvidas aqui.
"""
import gzip
import json
import math
import random
import struct
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
DADOS = RAIZ / "src/main/resources/data/vulnolom"
NS = "vulnolom"
VERSAO_DADOS = 3955  # 1.21.1
DIRS = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}
OPOSTO = {"north": "south", "south": "north", "east": "west", "west": "east"}


# ------------------------------------------------------------------ NBT
def _tipo(v):
    if isinstance(v, bool):
        return 1
    if isinstance(v, int):
        return 3
    if isinstance(v, str):
        return 8
    if isinstance(v, list):
        return 9
    if isinstance(v, dict):
        return 10
    raise TypeError(v)


def _texto(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def _corpo(v):
    t = _tipo(v)
    if t == 1:
        return struct.pack(">b", v)
    if t == 3:
        return struct.pack(">i", v)
    if t == 8:
        return _texto(v)
    if t == 9:
        et = _tipo(v[0]) if v else 0
        assert all(_tipo(e) == et for e in v)
        return struct.pack(">bi", et, len(v)) + b"".join(_corpo(e) for e in v)
    out = b""
    for k, e in v.items():
        out += struct.pack(">b", _tipo(e)) + _texto(k) + _corpo(e)
    return out + b"\x00"


def salvar_nbt(caminho, raiz):
    caminho.parent.mkdir(parents=True, exist_ok=True)
    dados = b"\x0a" + _texto("") + _corpo(raiz)
    with open(caminho, "wb") as f, gzip.GzipFile(filename="", mode="wb", fileobj=f, mtime=0) as g:
        g.write(dados)


def salvar_json(rel, obj):
    p = DADOS / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def nome_completo(n):
    return n if ":" in n else "minecraft:" + n


# ------------------------------------------------------------------ construtor
class Peca:
    def __init__(self, sx, sy, sz, semente=1):
        self.tam = (sx, sy, sz)
        self.blocos = {}
        self.rng = random.Random(semente)

    def por(self, x, y, z, nome, nbt=None, **props):
        sx, sy, sz = self.tam
        assert 0 <= x < sx and 0 <= y < sy and 0 <= z < sz, (x, y, z, self.tam, nome)
        self.blocos[(x, y, z)] = (nome_completo(nome), {k: str(v).lower() for k, v in props.items()}, nbt)

    def encher(self, x1, y1, z1, x2, y2, z2, nome, **props):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.por(x, y, z, nome, **props)

    def nome_em(self, x, y, z):
        b = self.blocos.get((x, y, z))
        return b[0] if b else None

    # -- pecas prontas
    def bau(self, x, y, z, frente, tabela):
        self.por(x, y, z, "chest", facing=frente,
                 nbt={"id": "minecraft:chest", "LootTable": f"{NS}:chests/{tabela}"})

    def barril(self, x, y, z, tabela=None, face="up"):
        nbt = {"id": "minecraft:barrel"}
        if tabela:
            nbt["LootTable"] = f"{NS}:chests/{tabela}"
        self.por(x, y, z, "barrel", facing=face, nbt=nbt)

    def porta(self, x, y, z, nome, para):
        self.por(x, y, z, nome, facing=para, half="lower", hinge="left")
        self.por(x, y + 1, z, nome, facing=para, half="upper", hinge="left")

    def cama(self, x, y, z, cor, para):
        dx, dz = DIRS[para]
        self.por(x, y, z, f"{cor}_bed", facing=para, part="foot")
        self.por(x + dx, y, z + dz, f"{cor}_bed", facing=para, part="head")

    def lanterna(self, x, y, z, pendurada=True, nome="lantern"):
        self.por(x, y, z, nome, hanging="true" if pendurada else "false")

    def jigsaw(self, x, y, z, frente, nome, alvo="minecraft:empty", pool="minecraft:empty", vira="minecraft:dirt_path"):
        self.por(x, y, z, "jigsaw", orientation=f"{frente}_up", nbt={
            "id": "minecraft:jigsaw", "name": nome, "target": alvo, "pool": pool,
            "final_state": vira, "joint": "aligned"})

    # -- acabamento
    def _conectar(self):
        finos = ("_fence", "iron_bars", "glass_pane")
        nao_solidos = ("air", "_stairs", "_slab", "lantern", "chest", "_bed", "_door", "trapdoor", "vine",
                       "cobweb", "potted", "flower_pot", "carpet", "candle", "pressure_plate", "chain",
                       "cauldron", "brewing_stand", "lectern", "composter", "jigsaw", "sino_nau", "leaves",
                       "cultivo", "wheat", "carrots", "erva_alva", "arbusto", "ostra", "ladder", "water",
                       "pumpkin", "melon")
        for (x, y, z), (nome, props, nbt) in list(self.blocos.items()):
            curto = nome.split(":")[1]
            if not any(curto.endswith(f) for f in finos):
                continue
            eh_cerca = curto.endswith("_fence")
            for d, (dx, dz) in DIRS.items():
                v = self.nome_em(x + dx, y, z + dz)
                liga = False
                if v:
                    vc = v.split(":")[1]
                    if eh_cerca:
                        liga = vc.endswith("_fence")
                    else:
                        liga = any(vc.endswith(f) for f in finos[1:])
                    liga = liga or not any(n in vc for n in nao_solidos + finos)
                props[d] = "true" if liga else "false"

    def salvar(self, nome):
        self._conectar()
        paleta, indice, blocos = [], {}, []
        for pos in sorted(self.blocos, key=lambda p: (p[1], p[2], p[0])):
            n, props, nbt = self.blocos[pos]
            chave = (n, tuple(sorted(props.items())))
            if chave not in indice:
                indice[chave] = len(paleta)
                entrada = {"Name": n}
                if props:
                    entrada["Properties"] = dict(sorted(props.items()))
                paleta.append(entrada)
            b = {"pos": list(pos), "state": indice[chave]}
            if nbt:
                b["nbt"] = nbt
            blocos.append(b)
        salvar_nbt(DADOS / f"structure/{nome}.nbt", {
            "DataVersion": VERSAO_DADOS, "size": list(self.tam), "palette": paleta, "blocks": blocos,
            "entities": []})
        return self


def telhado(p, x1, z1, x2, z2, y, escada, forro, cume, niveis=99):
    """Telhado de quatro aguas: aneis de escadas que sobem ate fechar (ou ate `niveis`, com topo plano)."""
    k = 0
    while x1 + k <= x2 - k and z1 + k <= z2 - k:
        a, b, c, d = x1 + k, z1 + k, x2 - k, z2 - k
        if a == c or b == d or k == niveis:
            p.encher(a, y + k, b, c, y + k, d, cume, type="bottom")
            break
        for x in range(a, c + 1):
            p.por(x, y + k, b, escada, facing="south", shape="straight")
            p.por(x, y + k, d, escada, facing="north", shape="straight")
        for z in range(b + 1, d):
            p.por(a, y + k, z, escada, facing="east", shape="straight")
            p.por(c, y + k, z, escada, facing="west", shape="straight")
        p.por(a, y + k, b, escada, facing="south", shape="outer_left")
        p.por(c, y + k, b, escada, facing="south", shape="outer_right")
        p.por(a, y + k, d, escada, facing="north", shape="outer_right")
        p.por(c, y + k, d, escada, facing="north", shape="outer_left")
        if k == 0:
            p.encher(a + 1, y, b + 1, c - 1, y, d - 1, forro)
        k += 1


# ================================================================== BELAMAVIA
def casa_belamaviana(nome, cor, detalhe, semente):
    p = Peca(9, 10, 9, semente)
    parede, faixa = f"{NS}:estuque_{cor}", f"{NS}:estuque_{detalhe}"
    p.encher(0, 0, 0, 8, 0, 1, "bamboo_mosaic")
    p.encher(0, 0, 2, 8, 0, 8, "jungle_planks")
    p.encher(0, 1, 0, 8, 8, 8, "air")
    for y in (1, 2, 3):
        for x in range(9):
            for z in range(2, 9):
                if x in (0, 8) or z in (2, 8):
                    canto = x in (0, 8) and z in (2, 8)
                    mat = "stripped_jungle_log" if canto else (faixa if y == 2 and (x + z) % 2 == 0 else parede)
                    p.por(x, y, z, mat)
    # Muitas janelas: o ar precisa circular.
    for x in (1, 2, 6, 7):
        p.por(x, 2, 2, f"{NS}:trelica_belamavia")
    for x in (2, 3, 5, 6):
        for y in (2, 3):
            p.por(x, y, 8, f"{NS}:trelica_belamavia")
    for z in (4, 5, 6):
        for y in (2, 3):
            p.por(0, y, z, f"{NS}:trelica_belamavia")
            p.por(8, y, z, f"{NS}:trelica_belamavia")
    p.porta(4, 1, 2, "jungle_door", "south")
    telhado(p, 0, 1, 8, 8, 4, "mangrove_stairs", "bamboo_planks", "mangrove_slab")
    # Varanda com jardineiras.
    for x in (0, 8):
        for y in (1, 2, 3):
            p.por(x, y, 1, "jungle_fence")
    for x in (1, 7):
        p.por(x, 1, 1, "flowering_azalea_leaves", persistent="true")
    p.por(2, 1, 1, "potted_red_tulip")
    p.por(6, 1, 1, "potted_orange_tulip")
    p.cama(1, 1, 6, "orange" if cor != "orange" else "red", "south")
    p.bau(7, 1, 7, "north", "casa_belamaviana")
    p.por(1, 1, 3, "crafting_table")
    p.barril(7, 1, 3)
    p.por(7, 2, 3, "potted_fern")
    p.por(4, 1, 7, "loom", facing="north")
    p.lanterna(4, 3, 5)
    for x, z in ((3, 4), (4, 4), (5, 4), (3, 5), (4, 5), (5, 5)):
        p.por(x, 1, z, f"{'green' if (x + z) % 2 else 'yellow'}_carpet")
    p.jigsaw(4, 0, 0, "north", f"{NS}:porta")
    return p.salvar(nome)


def praca_belamaviana():
    p = Peca(13, 8, 13, 5)
    p.encher(0, 1, 0, 12, 7, 12, "air")
    for x in range(13):
        for z in range(13):
            d = abs(x - 6) + abs(z - 6)
            mat = ["orange_terracotta", "green_terracotta", "red_terracotta", "smooth_sandstone"][(d // 2) % 4]
            p.por(x, 0, z, mat)
    # Jardim central.
    for x in range(4, 9):
        for z in range(4, 9):
            borda = x in (4, 8) or z in (4, 8)
            if borda:
                p.por(x, 1, z, "jungle_slab", type="bottom")
            else:
                p.por(x, 0, z, "moss_block")
                p.por(x, 1, z, p.rng.choice(["red_tulip", "orange_tulip", "fern", "azure_bluet", "allium"]))
    p.por(6, 0, 6, "rooted_dirt")
    for y in (1, 2, 3, 4):
        p.por(6, y, 6, "jungle_log")
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if abs(dx) + abs(dz) <= 3:
                p.por(6 + dx, 5, 6 + dz, "jungle_leaves", persistent="true")
            if abs(dx) + abs(dz) <= 1:
                p.por(6 + dx, 6, 6 + dz, "jungle_leaves", persistent="true")
    for x, z in ((1, 1), (11, 1), (1, 11), (11, 11)):
        p.por(x, 1, z, "jungle_fence")
        p.por(x, 2, z, "jungle_fence")
        p.lanterna(x, 3, z, pendurada=False)
    for x, z, frente in ((6, 0, "north"), (6, 12, "south"), (0, 6, "west"), (12, 6, "east")):
        p.jigsaw(x, 0, z, frente, f"{NS}:praca", f"{NS}:porta", f"{NS}:belamavia/ruas")
    return p.salvar("belamavia/praca")


def rua(nome, piso, borda, pool_casas, cerca):
    p = Peca(5, 5, 13, 9)
    p.encher(0, 1, 0, 4, 4, 12, "air")
    for z in range(13):
        p.por(0, 0, z, borda)
        p.por(4, 0, z, borda)
        for x in (1, 2, 3):
            p.por(x, 0, z, piso(p.rng))
    for x in (0, 4):
        p.por(x, 1, 2, cerca)
        p.lanterna(x, 2, 2, pendurada=False)
    p.jigsaw(2, 0, 0, "north", f"{NS}:porta", vira="minecraft:dirt_path")
    for x, frente in ((0, "west"), (4, "east")):
        p.jigsaw(x, 0, 6, frente, f"{NS}:rua", f"{NS}:porta", pool_casas)
    p.jigsaw(2, 0, 12, "south", f"{NS}:rua", f"{NS}:porta", pool_casas)
    return p.salvar(nome)


def horta():
    p = Peca(9, 6, 9, 11)
    p.encher(0, 1, 0, 8, 5, 8, "air")
    p.encher(0, 0, 0, 8, 0, 8, "coarse_dirt")
    for x in range(1, 8):
        for z in range(2, 8):
            if x == 4:
                p.por(x, 0, z, "water", level=0)
            else:
                p.por(x, 0, z, "farmland", moisture=7)
                if x < 4:
                    p.por(x, 1, z, f"{NS}:cultivo_grao", age=p.rng.choice([7, 7, 6, 4]))
                else:
                    p.por(x, 1, z, p.rng.choice(["wheat", "carrots"]), age=7)
    for x in range(9):
        p.por(x, 0, 8, "stripped_jungle_log", axis="x")
        p.por(x, 0, 1, "stripped_jungle_log", axis="x")
    for z in range(2, 8):
        p.por(0, 0, z, "stripped_jungle_log", axis="z")
        p.por(8, 0, z, "stripped_jungle_log", axis="z")
    p.barril(1, 1, 1, "horta")
    p.por(7, 1, 1, "composter", level=4)
    # Espantalho.
    p.por(8, 1, 8, "jungle_fence")
    p.por(8, 2, 8, "hay_block")
    p.por(8, 3, 8, "carved_pumpkin", facing="north")
    p.jigsaw(4, 0, 0, "north", f"{NS}:porta")
    return p.salvar("belamavia/horta")


def mercado():
    p = Peca(9, 6, 8, 13)
    p.encher(0, 1, 0, 8, 5, 7, "air")
    p.encher(0, 0, 0, 8, 0, 7, "smooth_sandstone")
    for x1, x2 in ((0, 3), (5, 8)):
        for x in (x1, x2):
            for z in (2, 5):
                for y in (1, 2, 3):
                    p.por(x, y, z, "bamboo_fence")
        for x in range(x1, x2 + 1):
            for z in range(1, 7):
                p.por(x, 4, z, f"{['red', 'orange', 'green'][(x + 0) % 3]}_wool")
    p.barril(1, 1, 5, "mercado")
    p.por(2, 1, 5, "melon")
    p.barril(6, 1, 5, "mercado")
    p.por(7, 1, 5, "pumpkin")
    p.por(1, 1, 3, "hay_block")
    p.por(2, 1, 3, "composter", level=6)
    p.por(6, 1, 3, "jungle_slab", type="top")
    p.por(7, 1, 3, "jungle_slab", type="top")
    p.por(6, 2, 3, "potted_bamboo")
    p.por(7, 2, 3, "potted_dandelion")
    p.lanterna(2, 3, 4)
    p.lanterna(6, 3, 4)
    p.jigsaw(4, 0, 0, "north", f"{NS}:porta")
    return p.salvar("belamavia/mercado")


def biblioteca():
    p = Peca(17, 11, 15, 21)
    rng = p.rng
    p.encher(0, 1, 0, 16, 10, 14, "air")
    for x in range(17):
        for z in range(15):
            p.por(x, 0, z, rng.choice(["stone_bricks"] * 5 + ["mossy_stone_bricks"] * 3 + ["cracked_stone_bricks"]))
    # Paredes com a faixa geometrica de Belamavia.
    for y in range(1, 7):
        for x in range(1, 16):
            for z in range(2, 14):
                if x not in (1, 15) and z not in (2, 13):
                    continue
                if (x in (1, 15) and z in (2, 13)) or (z in (2, 13) and x % 4 == 0):
                    mat = "stripped_dark_oak_log"
                elif y == 1:
                    mat = rng.choice(["mossy_stone_bricks", "stone_bricks"])
                elif y == 5 and (x + z) % 2 == 0:
                    mat = f"{NS}:estuque_laranja"
                else:
                    mat = f"{NS}:estuque_vermelho"
                p.por(x, y, z, mat)
    for x in (3, 5, 11, 13):
        for y in (2, 3, 4):
            p.por(x, y, 2, f"{NS}:trelica_belamavia")
            p.por(x, y, 13, f"{NS}:trelica_belamavia")
    for z in (5, 6, 9, 10):
        for y in (2, 3, 4):
            p.por(1, y, z, f"{NS}:trelica_belamavia")
            p.por(15, y, z, f"{NS}:trelica_belamavia")
    for x in (7, 8, 9):
        for y in (1, 2, 3):
            p.por(x, y, 2, "air")
    p.porta(7, 1, 2, "dark_oak_door", "south")
    p.por(8, 3, 2, f"{NS}:trelica_belamavia")
    p.por(8, 1, 2, "air")
    p.por(8, 2, 2, "air")
    p.por(9, 1, 2, "cobweb")
    p.por(9, 2, 2, "stripped_dark_oak_log")
    p.por(9, 3, 2, "stripped_dark_oak_log")
    # Telhado com buracos abertos pela umidade.
    telhado(p, 0, 1, 16, 14, 7, "dark_oak_stairs", "dark_oak_planks", "dark_oak_slab", niveis=3)
    for _ in range(14):
        x, z = rng.randrange(3, 14), rng.randrange(4, 12)
        p.por(x, 7, z, "air")
    # Estantes: o que os cupins deixaram.
    for z in (5, 8, 11):
        for x in list(range(3, 7)) + list(range(10, 14)):
            for y in (1, 2, 3):
                sorte = rng.random()
                if sorte < 0.62:
                    p.por(x, y, z, "bookshelf")
                elif sorte < 0.74:
                    p.por(x, y, z, "cobweb")
                elif sorte < 0.80 and y == 1:
                    p.por(x, y, z, f"{NS}:cupinzeiro")
    for x, z, h in ((2, 3, 2), (14, 3, 1), (2, 12, 3), (14, 12, 2), (13, 12, 1), (3, 12, 1)):
        for y in range(1, h + 1):
            p.por(x, y, z, f"{NS}:cupinzeiro")
    p.por(8, 1, 10, "lectern", facing="north")
    p.por(6, 1, 12, "cartography_table")
    p.por(10, 1, 12, "lectern", facing="north")
    p.bau(8, 1, 12, "north", "biblioteca")
    p.bau(2, 1, 7, "east", "biblioteca")
    p.bau(14, 1, 10, "west", "biblioteca")
    for x, z in ((8, 5), (8, 9), (4, 4), (12, 4)):
        p.por(x, 6, z, "chain", axis="y")
        p.lanterna(x, 5, z)
    for y in (2, 3, 4, 5):
        p.por(0, y, 8, "vine", east="true")
        p.por(16, y, 6, "vine", west="true")
        if y > 2:
            p.por(6, y, 1, "vine", south="true")
    p.por(7, 0, 0, "smooth_sandstone")
    p.por(8, 0, 0, "smooth_sandstone")
    return p.salvar("biblioteca/biblioteca_de_registros")


# ================================================================== BRAVOVENTO
def casa_brava(nome, semente, deque):
    p = Peca(9, 10, 10, semente)
    p.encher(0, 1, 0, 8, 9, 9, "air")
    p.encher(0, 0, 0, 8, 0, 9, "spruce_planks")
    for y in (1, 2, 3, 4):
        for x in range(9):
            for z in range(2, 9):
                if x not in (0, 8) and z not in (2, 8):
                    continue
                if x in (0, 8) and z in (2, 8):
                    mat = "stripped_spruce_log"
                elif y == 1:
                    mat = p.rng.choice(["cobblestone", "cobblestone", "andesite"])
                elif y == 4:
                    mat = "blue_concrete"
                else:
                    mat = f"{NS}:pedra_caiada"
                p.por(x, y, z, mat)
    for x in (2, 6):
        p.por(x, 2, 2, f"{NS}:argila_perolada")
        p.por(x, 3, 2, f"{NS}:argila_perolada")
    for z in (4, 6):
        p.por(0, 2, z, "glass_pane")
        p.por(8, 2, z, "glass_pane")
    p.por(3, 2, 8, "glass_pane")
    p.por(5, 2, 8, "glass_pane")
    p.porta(4, 1, 2, "spruce_door", "south")
    p.lanterna(3, 3, 1)
    p.por(3, 4, 1, "spruce_slab", type="bottom")
    telhado(p, 0, 1, 8, 9, 5, "smooth_quartz_stairs", "spruce_planks", "smooth_quartz_slab")
    p.cama(7, 1, 6, "blue", "south")
    p.bau(1, 1, 7, "north", "casa_bravovento")
    p.barril(2, 1, 7)
    p.por(7, 1, 3, "cartography_table")
    p.por(1, 1, 3, "spruce_fence")
    p.por(1, 2, 3, "yellow_carpet")
    p.lanterna(4, 4, 5)
    p.por(1, 1, 5, f"{NS}:argila_perolada")
    p.por(1, 2, 5, "potted_blue_orchid")
    if deque:
        for x in (0, 8):
            p.por(x, 1, 0, "spruce_fence")
            p.lanterna(x, 2, 0, pendurada=False)
            p.por(x, 1, 1, "spruce_fence")
        p.barril(1, 1, 0, "deque")
        p.por(7, 1, 1, "composter", level=2)
    p.jigsaw(4, 0, 0, "north", f"{NS}:porta", vira="minecraft:spruce_planks")
    return p.salvar(nome)


def bar(nome, largura, semente):
    p = Peca(largura, 10, 11, semente)
    lx = largura - 1
    meio = largura // 2
    p.encher(0, 1, 0, lx, 9, 10, "air")
    p.encher(0, 0, 0, lx, 0, 10, "spruce_planks")
    for y in (1, 2, 3):
        for x in range(largura):
            p.por(x, y, 10, "stripped_spruce_log" if x in (0, lx) else f"{NS}:pedra_caiada")
        for z in range(5, 10):
            for x in (0, lx):
                p.por(x, y, z, "cobblestone" if y == 1 else f"{NS}:pedra_caiada")
        for x, z in ((0, 2), (lx, 2)):
            p.por(x, y, z, "stripped_spruce_log")
    for x in (2, lx - 2):
        p.por(x, 2, 10, f"{NS}:argila_perolada")
    telhado(p, 0, 1, lx, 10, 4, "spruce_stairs", "spruce_planks", "spruce_slab")
    # Balcao.
    for x in range(2, lx - 1):
        p.por(x, 1, 7, "barrel", facing="north", nbt={"id": "minecraft:barrel"})
        p.por(x, 1, 6, "spruce_stairs", facing="south", half="bottom", shape="straight")
    p.por(3, 2, 7, "brewing_stand")
    p.por(lx - 3, 2, 7, "flower_pot")
    p.barril(1, 1, 9, "bar", face="north")
    p.barril(1, 2, 9, None, face="north")
    p.bau(meio, 1, 9, "north", "bar")
    p.por(lx - 1, 1, 9, "water_cauldron", level=3)
    p.por(lx - 2, 1, 9, "smoker", facing="north", nbt={"id": "minecraft:smoker"})
    for x in (2, lx - 2):
        p.por(x, 1, 3, "spruce_fence")
        p.por(x, 2, 3, "spruce_pressure_plate")
        p.por(x - 1, 1, 3, "spruce_stairs", facing="west", half="bottom", shape="straight")
        p.por(x + 1, 1, 3, "spruce_stairs", facing="east", half="bottom", shape="straight")
    for x in (2, meio, lx - 2):
        p.lanterna(x, 3, 5)
    p.por(meio, 3, 9, "bell", attachment="single_wall", facing="north")
    for x in (0, lx):
        p.por(x, 1, 1, "spruce_fence")
        p.lanterna(x, 2, 1, pendurada=False)
    p.jigsaw(meio, 0, 0, "north", f"{NS}:porta", vira="minecraft:spruce_planks")
    return p.salvar(nome)


def quiosque():
    p = Peca(7, 7, 7, 31)
    p.encher(0, 1, 0, 6, 6, 6, "air")
    p.encher(0, 0, 0, 6, 0, 6, "smooth_sandstone")
    for x, z in ((1, 2), (5, 2), (1, 5), (5, 5)):
        for y in (1, 2, 3):
            p.por(x, y, z, "spruce_fence")
    for x in range(7):
        for z in range(1, 7):
            p.por(x, 4, z, "blue_wool" if x % 2 == 0 else "white_wool")
    for x in range(1, 6):
        for z in range(2, 6):
            p.por(x, 5, z, "yellow_wool" if x == 3 else "white_wool")
    for x in (2, 3, 4):
        p.por(x, 1, 3, "spruce_trapdoor", half="top", facing="north")
    p.barril(2, 1, 5, "bar")
    p.por(3, 1, 5, "water_cauldron", level=2)
    p.por(4, 1, 5, "melon")
    p.lanterna(3, 3, 4)
    p.jigsaw(3, 0, 0, "north", f"{NS}:porta", vira="minecraft:smooth_sandstone")
    return p.salvar("bravovento/quiosque")


def deque():
    p = Peca(7, 6, 15, 41)
    p.encher(0, 1, 0, 6, 5, 14, "air")
    for x in range(7):
        for z in range(15):
            p.por(x, 0, z, "stripped_spruce_log" if x in (0, 6) else "spruce_planks")
    for z in (1, 5, 9, 14):
        for x in (0, 6):
            p.por(x, 1, z, "spruce_fence")
        p.por(0, 2, z, "spruce_fence")
        p.lanterna(6, 2, z, pendurada=False)
    for z in range(10, 14):
        p.por(0, 1, z, "spruce_fence")
        p.por(6, 1, z, "spruce_fence")
    for x in range(1, 6):
        p.por(x, 1, 14, "spruce_fence")
    p.barril(1, 1, 7, "deque")
    p.barril(1, 2, 7, None)
    p.barril(1, 1, 8, None)
    p.bau(5, 1, 12, "west", "deque")
    p.por(5, 1, 3, "cobweb")
    p.por(5, 1, 4, "composter", level=3)
    p.jigsaw(3, 0, 0, "north", f"{NS}:porta", vira="minecraft:spruce_planks")
    return p.salvar("bravovento/deque")


def largo():
    p = Peca(13, 9, 13, 51)
    p.encher(0, 1, 0, 12, 8, 12, "air")
    for x in range(13):
        for z in range(13):
            anel = max(abs(x - 6), abs(z - 6))
            p.por(x, 0, z, {6: "blue_concrete", 4: "yellow_concrete"}.get(anel, f"{NS}:pedra_caiada"))
    # Marco central: duas agulhas, como as montanhas da ilha.
    for bx, altura in ((5, 6), (7, 5)):
        for y in range(1, altura):
            p.por(bx, y, 6, f"{NS}:pedra_caiada" if y % 2 else f"{NS}:argila_perolada")
        p.por(bx, altura, 6, "end_rod", facing="up")
    for x, z in ((2, 2), (10, 2), (2, 10), (10, 10)):
        p.por(x, 1, z, "spruce_fence")
        p.por(x, 2, z, "spruce_fence")
        p.lanterna(x, 3, z, pendurada=False)
    for x, z in ((3, 6), (9, 6)):
        p.por(x, 1, z, "spruce_stairs", facing="west" if x < 6 else "east", half="bottom", shape="straight")
    for x, z, frente in ((6, 0, "north"), (6, 12, "south"), (0, 6, "west"), (12, 6, "east")):
        p.jigsaw(x, 0, z, frente, f"{NS}:praca", f"{NS}:porta", f"{NS}:bravovento/ruas",
                 vira="minecraft:spruce_planks")
    return p.salvar("bravovento/largo")


# ================================================================== PORTO DA NAU
PISO_ARENA = 9  # camada do piso dentro da peca; start_height 55 poe esse piso em y=63


def porto_da_nau():
    lado, c, raio = 39, 19, 18
    p = Peca(lado, PISO_ARENA + 13, lado, 61)
    rng = p.rng
    f = PISO_ARENA
    for x in range(lado):
        for z in range(lado):
            d = math.hypot(x - c, z - c)
            if d > raio + 0.4:
                continue
            p.encher(x, f + 1, z, x, f + 12, z, "air")
            if d > raio - 1.6:
                piso = "stripped_spruce_wood"
            elif 10.5 < d <= 12:
                piso = "blue_concrete"
            elif 3 < d <= 4.2:
                piso = "yellow_concrete"
            elif d <= 3:
                piso = f"{NS}:pedra_caiada"
            else:
                piso = rng.choice([f"{NS}:pedra_caiada"] * 4 + ["stone_bricks", "cracked_stone_bricks", "andesite"])
            p.por(x, f, z, piso)
            if d > raio - 1.6:
                p.por(x, f - 1, z, "spruce_planks")
    # Estacas ate o fundo.
    for x in range(1, lado, 6):
        for z in range(1, lado, 6):
            if math.hypot(x - c, z - c) <= raio:
                for y in range(0, f):
                    p.por(x, y, z, "spruce_log", axis="y")
    # Balizas na borda.
    for i in range(16):
        a = i * math.tau / 16
        x, z = round(c + math.cos(a) * (raio - 0.6)), round(c + math.sin(a) * (raio - 0.6))
        p.por(x, f + 1, z, "spruce_fence")
        if i % 2 == 0:
            p.por(x, f + 2, z, "spruce_fence")
            p.lanterna(x, f + 3, z, pendurada=False, nome=f"{NS}:lanterna_candeia")
    # Pilares para atordoar a investida do chefe.
    for ang in (0, 60, 120, 180, 240, 300):
        px = round(c + math.cos(math.radians(ang)) * 12 - 0.5)
        pz = round(c + math.sin(math.radians(ang)) * 12 - 0.5)
        for x in (px, px + 1):
            for z in (pz, pz + 1):
                for y in range(f + 1, f + 6):
                    p.por(x, y, z, rng.choice(["stone_bricks", "stone_bricks", "mossy_stone_bricks"]))
                p.por(x, f + 6, z, "stone_brick_slab", type="bottom")
    # O sino do porto e o bau de quem montava guarda.
    p.por(c, f + 1, c - 10, f"{NS}:sino_nau")
    for x in (c - 2, c + 2):
        for y in (f + 1, f + 2, f + 3):
            p.por(x, y, c - 10, "stripped_dark_oak_log", axis="y")
    for x in range(c - 2, c + 3):
        p.por(x, f + 4, c - 10, "dark_oak_slab", type="bottom")
    p.bau(c - 4, f + 1, c - 11, "south", "porto_da_nau")
    p.barril(c + 4, f + 1, c - 11, "deque")
    # Destrocos.
    for _ in range(14):
        a, r = rng.random() * math.tau, rng.uniform(14, 16)
        x, z = round(c + math.cos(a) * r), round(c + math.sin(a) * r)
        if p.nome_em(x, f + 1, z) == "minecraft:air":
            p.por(x, f + 1, z, rng.choice(["spruce_slab", "cobweb", "composter"]))
    return p.salvar("porto_da_nau/arena")


# ================================================================== JSON
def pool(nome, elementos):
    salvar_json(f"worldgen/template_pool/{nome}.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": peso, "element": {"element_type": "minecraft:single_pool_element", "location": f"{NS}:{local}",
                                     "processors": "minecraft:empty", "projection": "rigid"}}
        for local, peso in elementos]})


def estrutura(nome, biomas, inicio, tamanho, espaco, separacao, sal, adaptacao="beard_thin", altura=0,
              projetar=True, longe_das_vilas=0):
    obj = {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{nome}", "step": "surface_structures",
           "spawn_overrides": {}, "terrain_adaptation": adaptacao, "start_pool": f"{NS}:{inicio}",
           "size": tamanho, "start_height": {"absolute": altura}, "max_distance_from_center": 80,
           "use_expansion_hack": False}
    if projetar:
        obj["project_start_to_heightmap"] = "WORLD_SURFACE_WG"
    salvar_json(f"worldgen/structure/{nome}.json", obj)
    lugar = {"type": "minecraft:random_spread", "spacing": espaco, "separation": separacao, "salt": sal}
    if longe_das_vilas:
        lugar["exclusion_zone"] = {"other_set": "minecraft:villages", "chunk_count": longe_das_vilas}
    salvar_json(f"worldgen/structure_set/{nome}.json", {
        "structures": [{"structure": f"{NS}:{nome}", "weight": 1}], "placement": lugar})
    salvar_json(f"tags/worldgen/biome/has_structure/{nome}.json",
                {"values": [b if b.startswith("#") else f"minecraft:{b}" for b in biomas]})


def gerar():
    casas_bela = [casa_belamaviana("belamavia/casa_a", "vermelho", "laranja", 1),
                  casa_belamaviana("belamavia/casa_b", "laranja", "verde", 2),
                  casa_belamaviana("belamavia/casa_c", "verde", "vermelho", 3)]
    praca_belamaviana()
    rua("belamavia/rua", lambda r: r.choice(["dirt_path", "dirt_path", "coarse_dirt"]), "mossy_cobblestone",
        f"{NS}:belamavia/construcoes", "jungle_fence")
    horta()
    mercado()
    biblioteca()
    casa_brava("bravovento/casa_pedra", 71, False)
    casa_brava("bravovento/casa_deque", 72, True)
    bar("bravovento/bar_velho", 11, 81)
    bar("bravovento/bar_grande", 15, 82)
    quiosque()
    deque()
    largo()
    rua("bravovento/rua", lambda r: "spruce_planks", "stripped_spruce_log",
        f"{NS}:bravovento/construcoes", "spruce_fence")
    porto_da_nau()

    pool("belamavia/praca", [("belamavia/praca", 1)])
    pool("belamavia/ruas", [("belamavia/rua", 1)])
    pool("belamavia/construcoes", [("belamavia/casa_a", 3), ("belamavia/casa_b", 3), ("belamavia/casa_c", 3),
                                   ("belamavia/horta", 3), ("belamavia/mercado", 2)])
    pool("biblioteca/inicio", [("biblioteca/biblioteca_de_registros", 1)])
    pool("bravovento/largo", [("bravovento/largo", 1)])
    pool("bravovento/ruas", [("bravovento/rua", 1)])
    pool("bravovento/construcoes", [("bravovento/casa_pedra", 4), ("bravovento/casa_deque", 3),
                                    ("bravovento/bar_velho", 1), ("bravovento/bar_grande", 1),
                                    ("bravovento/quiosque", 3), ("bravovento/deque", 2)])
    pool("porto_da_nau/inicio", [("porto_da_nau/arena", 1)])

    # Biomas comuns e espacamento curto: ruinas faceis de achar.
    estrutura("aldeia_belamaviana", ["#minecraft:is_jungle", "#minecraft:is_savanna", "plains", "sunflower_plains"],
              "belamavia/praca", 3, 20, 8, 481516231, longe_das_vilas=5)
    estrutura("biblioteca_de_registros", ["#minecraft:is_forest", "#minecraft:is_jungle", "plains",
                                          "sunflower_plains", "meadow"],
              "biblioteca/inicio", 1, 22, 9, 731942853, longe_das_vilas=4)
    estrutura("porto_de_bravovento", ["#minecraft:is_beach", "stony_shore", "swamp", "mangrove_swamp", "plains",
                                      "sunflower_plains"],
              "bravovento/largo", 3, 21, 8, 294837165, longe_das_vilas=5)
    estrutura("porto_da_nau", ["#minecraft:is_ocean"], "porto_da_nau/inicio", 1, 24, 10, 918273645,
              adaptacao="none", altura=55, projetar=False)
    salvar_json("tags/worldgen/structure/nos_mapas_do_porto.json", {"values": [f"{NS}:porto_da_nau"]})
    print("estruturas geradas")


if __name__ == "__main__":
    gerar()
