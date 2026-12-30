#!/usr/bin/env python3
"""Constroi as estruturas de Livida (NBT) e o JSON de jigsaw que as espalha pelo mundo.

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
DADOS = RAIZ / "src/main/resources/data/livida"
NS = "livida"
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
                       "cauldron", "brewing_stand", "lectern", "composter", "jigsaw", "leaves", "capim", "flor", "cortina", "muda", "lampiao", "arbusto", "braseiro", "ladder", "water",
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


# ================================================================== pecas comuns
L = "livida:"
TRONCO, TABUAS, FOLHAS = L + "tronco_livido", L + "tabuas_lividas", L + "folhas_lividas"
RELVA, TERRA = L + "relva_palida", L + "terra_cinzenta"


def tronco(p, x, y, z, eixo="y"):
    p.por(x, y, z, TRONCO, axis=eixo)


def folha(p, x, y, z):
    if p.nome_em(x, y, z) in (None, "minecraft:air"):
        p.por(x, y, z, FOLHAS, persistent=True, distance=7, waterlogged=False)


def lampiao(p, x, y, z, pendurado=False):
    p.por(x, y, z, L + "lampiao_de_ambar", hanging=pendurado, waterlogged=False)


def braseiro(p, x, y, z, aceso=True):
    p.por(x, y, z, L + "braseiro_de_ambar", lit=aceso)


def cortina(p, x, y, z, comprimento):
    for i in range(comprimento):
        if y - i < 0 or p.nome_em(x, y - i, z) not in (None, "minecraft:air"):
            break
        p.por(x, y - i, z, L + "cortina_de_musgo")


def copa(p, cx, cy, cz, raio, cortinas=0.25):
    sx, sy, sz = p.tam
    for x in range(cx - raio, cx + raio + 1):
        for y in range(cy - raio // 2 - 1, cy + raio // 2 + 2):
            for z in range(cz - raio, cz + raio + 1):
                if not (0 <= x < sx and 0 <= y < sy and 0 <= z < sz):
                    continue
                d = (x - cx) ** 2 + ((y - cy) * 1.8) ** 2 + (z - cz) ** 2
                if d <= raio * raio + p.rng.random() * 2 - 1:
                    folha(p, x, y, z)
    for x in range(cx - raio, cx + raio + 1):
        for z in range(cz - raio, cz + raio + 1):
            for y in range(cy - raio, cy + 1):
                if 0 <= x < sx and 0 < y < sy and 0 <= z < sz and p.nome_em(x, y, z) == FOLHAS \
                        and p.nome_em(x, y - 1, z) in (None, "minecraft:air") and p.rng.random() < cortinas:
                    cortina(p, x, y - 1, z, p.rng.randint(1, 3))
                    break


def relva_no_chao(p, cx, cz, raio, y=0, enfeite=0.16):
    sx, _, sz = p.tam
    for x in range(sx):
        for z in range(sz):
            d = math.hypot(x - cx, z - cz)
            if d > raio + p.rng.random() * 1.4 - 0.7:
                continue
            p.por(x, y, z, RELVA if p.rng.random() < 0.82 else TERRA)
            if p.nome_em(x, y + 1, z) in (None, "minecraft:air") and p.nome_em(x, y, z) == RELVA \
                    and p.rng.random() < enfeite:
                p.por(x, y + 1, z, L + ("flor_fantasma" if p.rng.random() < 0.18 else "capim_palido"))


# ================================================================== Toco do Lenhador (mundo normal)
def toco():
    p = Peca(15, 16, 15, 101)
    cx, cz = 7, 7
    relva_no_chao(p, cx, cz, 7, enfeite=0.2)
    # o grande toco oco, aberto para o sul
    for x in range(15):
        for z in range(15):
            d = math.hypot(x - cx, z - cz)
            if d <= 3.6:
                p.por(x, 0, z, TABUAS)
                for y in range(1, 5):
                    p.por(x, y, z, "air")
            if 2.6 < d <= 3.6:
                if z > cz + 2 and abs(x - cx) <= 1:
                    continue  # entrada
                alto = 3 + (x * 3 + z * 5) % 3
                for y in range(1, alto):
                    tronco(p, x, y, z)
    for dx, dz, eixo in ((-5, 0, "x"), (5, 0, "x"), (0, -5, "z"), (-4, 4, "x"), (4, -4, "z")):
        tronco(p, cx + dx, 1, cz + dz, eixo)
        tronco(p, cx + dx - (1 if dx > 0 else -1 if dx < 0 else 0), 1, cz + dz - (1 if dz > 0 else -1 if dz < 0 else 0),
               eixo)
    p.bau(cx, 1, cz - 2, "south", "toco")
    p.por(cx - 2, 1, cz, "crafting_table")
    p.por(cx + 2, 1, cz, "hay_block", axis="y")
    lampiao(p, cx + 2, 2, cz)
    p.por(cx + 2, 1, cz - 1, "barrel", facing="up", nbt={"id": "minecraft:barrel"})
    p.por(cx, 1, cz + 5, "campfire", facing="south", lit=True, signal_fire=False, waterlogged=False)
    lampiao(p, cx - 2, 1, cz + 4)
    # a arvore morta que se ve de longe
    for y in range(1, 11):
        tronco(p, 2, y, 3)
    for y, dx, dz in ((7, 1, 0), (8, 2, 0), (9, 0, 1), (10, 0, 2), (10, -1, 0)):
        tronco(p, 2 + dx, y, 3 + dz, "x" if dx else "z")
    copa(p, 3, 12, 4, 4, 0.4)
    p.por(11, 1, 10, L + "muda_livida", stage=0)
    return p.salvar("toco")


# ================================================================== Torre do Vigia Palido
def torre():
    p = Peca(13, 27, 13, 202)
    cx, cz = 6, 6
    relva_no_chao(p, cx, cz, 6.4, enfeite=0.12)
    andares = (0, 6, 12, 18)

    def raio_em(x, z):
        return max(abs(x - cx), abs(z - cz))

    for x in range(13):
        for z in range(13):
            r = raio_em(x, z)
            canto = abs(x - cx) == 4 and abs(z - cz) == 4
            if r > 4:
                continue
            for y in range(0, 24):
                if y in andares:
                    p.por(x, y, z, "tuff_bricks" if r == 4 or y == 0 else TABUAS)
                elif y > 18:
                    p.por(x, y, z, "air")
                elif canto:
                    tronco(p, x, y, z)
                elif r == 4:
                    bloco = "tuff_bricks"
                    if p.rng.random() < 0.12:
                        bloco = "tuff"
                    if y in (3, 9, 15) and (x == cx or z == cz):
                        bloco = "iron_bars"
                    p.por(x, y, z, bloco)
                else:
                    p.por(x, y, z, "air")
    # porta ao sul
    for y in (1, 2, 3):
        p.por(cx, y, cz + 4, "air")
    p.por(cx - 1, 4, cz + 5, "tuff_brick_slab", type="top", waterlogged=False)
    p.por(cx, 4, cz + 5, "tuff_brick_slab", type="top", waterlogged=False)
    p.por(cx + 1, 4, cz + 5, "tuff_brick_slab", type="top", waterlogged=False)
    lampiao(p, cx - 2, 1, cz + 5)
    lampiao(p, cx + 2, 1, cz + 5)
    # escada continua na parede norte
    for y in range(1, 19):
        p.por(cx, y, cz - 3, "ladder", facing="south", waterlogged=False)
    for y in (6, 12, 18):
        p.por(cx, y, cz - 3, "ladder", facing="south", waterlogged=False)
    for y in (5, 11, 17):
        lampiao(p, cx + 2, y, cz + 2, True)
        lampiao(p, cx - 2, y, cz - 2, True)
    p.bau(cx + 3, 7, cz, "west", "torre")
    p.por(cx - 3, 7, cz, "bookshelf")
    p.por(cx - 3, 7, cz + 1, "bookshelf")
    p.por(cx - 3, 8, cz, "bookshelf")
    p.por(cx + 3, 13, cz - 1, "cartography_table")
    p.cama(cx - 2, 13, cz + 2, "gray", "west")
    p.barril(cx + 3, 13, cz + 3, "torre")
    # mirante
    for x in range(13):
        for z in range(13):
            r = raio_em(x, z)
            if r == 4:
                p.por(x, 19, z, "tuff_brick_wall" if (x + z) % 2 else "tuff_bricks")
    for dx in (-4, 4):
        for dz in (-4, 4):
            for y in range(19, 23):
                tronco(p, cx + dx, y, cz + dz)
    for k, y in enumerate((23, 24, 25)):
        r = 5 - k * 2
        for x in range(cx - r, cx + r + 1):
            for z in range(cz - r, cz + r + 1):
                p.por(x, y, z, "deepslate_tiles" if max(abs(x - cx), abs(z - cz)) == r else TABUAS)
    for y in (26,):
        tronco(p, cx, y, cz)
    braseiro(p, cx, 19, cz)
    lampiao(p, cx - 3, 22, cz, True)
    lampiao(p, cx + 3, 22, cz, True)
    p.bau(cx + 2, 19, cz + 2, "north", "torre")
    return p.salvar("torre")


# ================================================================== Vila das Lanternas
def casa(p, x0, z0, porta, bau=True):
    """Casa 7x7 com a porta voltada para `porta`."""
    x1, z1 = x0 + 6, z0 + 6
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            borda = x in (x0, x1) or z in (z0, z1)
            canto = x in (x0, x1) and z in (z0, z1)
            p.por(x, 0, z, "tuff_bricks" if borda else TABUAS)
            for y in range(1, 5):
                if canto:
                    tronco(p, x, y, z)
                elif borda:
                    p.por(x, y, z, TABUAS)
                else:
                    p.por(x, y, z, "air")
    for x, z in ((x0 + 3, z0), (x0 + 3, z1), (x0, z0 + 3), (x1, z0 + 3)):
        p.por(x, 2, z, "glass_pane")
    # telhado em degraus
    for k in range(4):
        a, b, c, d = x0 - 1 + k, z0 - 1 + k, x1 + 1 - k, z1 + 1 - k
        for x in range(a, c + 1):
            for z in range(b, d + 1):
                if x in (a, c) or z in (b, d) or k == 3:
                    p.por(x, 4 + k, z, "deepslate_tiles" if k < 3 else TABUAS)
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            if p.nome_em(x, 4, z) == "minecraft:air":
                p.por(x, 4, z, "air")
    dx, dz = DIRS[porta]
    px, pz = x0 + 3 + 3 * dx, z0 + 3 + 3 * dz
    p.porta(px, 1, pz, "spruce_door", OPOSTO[porta])
    p.por(px, 3, pz, TABUAS)
    lampiao(p, x0 + 3, 4, z0 + 3, True)
    p.por(x0 + 3, 5, z0 + 3, TABUAS)
    p.cama(x0 + 1, 1, z0 + 2, "light_gray", "north")
    if bau:
        p.bau(x1 - 1, 1, z0 + 1, "south", "vila")
    p.por(x1 - 1, 1, z1 - 1, "crafting_table")
    p.por(x0 + 1, 1, z1 - 1, "smoker", facing="east", lit=False, nbt={"id": "minecraft:smoker"})


def vila():
    p = Peca(31, 18, 31, 303)
    c = 15
    relva_no_chao(p, c, c, 16.5, enfeite=0.1)
    for x in range(31):
        for z in range(31):
            if math.hypot(x - c, z - c) <= 15:
                for y in range(1, 9):
                    if p.nome_em(x, y, z) is None:
                        p.por(x, y, z, "air")
            caminho = (abs(x - c) <= 1 and 3 <= z <= 27) or (abs(z - c) <= 1 and 3 <= x <= 27) \
                or math.hypot(x - c, z - c) <= 5
            if caminho:
                p.por(x, 0, z, "tuff" if p.rng.random() < 0.6 else "gravel" if p.rng.random() < 0.4 else "tuff_bricks")
                if p.nome_em(x, 1, z) not in (None, "minecraft:air"):
                    p.por(x, 1, z, "air")
    casa(p, 3, 3, "south")
    casa(p, 21, 3, "south")
    casa(p, 3, 21, "north")
    casa(p, 21, 21, "north", bau=False)
    # a grande lanterna da praca
    for y in range(1, 10):
        tronco(p, c, y, c)
    for d, (dx, dz) in DIRS.items():
        eixo = "x" if dx else "z"
        for i in (1, 2, 3):
            tronco(p, c + dx * i, 8, c + dz * i, eixo)
        p.por(c + dx * 3, 7, c + dz * 3, "chain", axis="y", waterlogged=False)
        p.por(c + dx * 3, 6, c + dz * 3, "chain", axis="y", waterlogged=False)
        lampiao(p, c + dx * 3, 5, c + dz * 3, True)
    copa(p, c, 12, c, 5, 0.18)
    for dx, dz in ((2, 2), (-2, 2), (2, -2), (-2, -2)):
        braseiro(p, c + dx, 1, c + dz)
    # canteiros de arbusto rubro e um poco
    for x, z in ((12, 5), (13, 5), (12, 6), (13, 6), (18, 24), (17, 24), (18, 25), (17, 25)):
        p.por(x, 0, z, TERRA)
        p.por(x, 1, z, L + "arbusto_rubro", age=1)
    for x in range(4, 9):
        for z in range(11, 12):
            p.por(x, 1, z, "spruce_fence", waterlogged=False)
    lampiao(p, 4, 2, 11)
    lampiao(p, 8, 2, 11)
    return p.salvar("vila")


# ================================================================== Santuario da Mae-Raiz
def santuario():
    p = Peca(43, 22, 43, 404)
    c = 21
    R = 19
    for x in range(43):
        for z in range(43):
            d = math.hypot(x - c, z - c)
            if d > R + 1.5:
                continue
            anel = int(d)
            piso = "polished_tuff" if anel in (4, 9, 15) else "tuff_bricks"
            if d > R - 1:
                piso = "tuff"
            elif p.rng.random() < 0.08:
                piso = TERRA
            elif p.rng.random() < 0.05:
                piso = "chiseled_tuff_bricks"
            p.por(x, 0, z, piso)
            for y in range(1, 20):
                p.por(x, y, z, "air")
    # veios vermelhos apontando para o coracao
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 8
        for r in range(2, 16):
            x = int(round(c + math.cos(a) * r + math.sin(r) * 0.6))
            z = int(round(c + math.sin(a) * r + math.cos(r) * 0.6))
            p.por(x, 0, z, "crimson_hyphae", axis="y")
    # muro baixo com quatro entradas
    for x in range(43):
        for z in range(43):
            d = math.hypot(x - c, z - c)
            if R - 0.5 < d <= R + 0.7 and abs(x - c) > 2 and abs(z - c) > 2:
                for y in range(1, 3 + (x * 7 + z * 3) % 2):
                    p.por(x, y, z, "tuff_bricks")
    # oito raizes que sobem e se curvam sobre a arena
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 8
        for passo in range(40):
            t = passo / 39
            r = R - 0.5 - 8.5 * t * t
            y = 1 + int(round(15 * math.sin(t * math.pi / 2)))
            x = int(round(c + math.cos(a) * r))
            z = int(round(c + math.sin(a) * r))
            tronco(p, x, y, z)
            if t < 0.55:
                for ox, oz in ((1, 0), (0, 1)):
                    tronco(p, x + ox, y, z + oz)
        topo_x = int(round(c + math.cos(a) * (R - 9)))
        topo_z = int(round(c + math.sin(a) * (R - 9)))
        copa(p, topo_x, 17, topo_z, 3, 0.5)
        p.por(topo_x, 15, topo_z, "chain", axis="y", waterlogged=False)
        lampiao(p, topo_x, 14, topo_z, True)
    # braseiros (o unico abrigo da Florada)
    for i in range(8):
        a = i * math.pi / 4
        x = int(round(c + math.cos(a) * 12))
        z = int(round(c + math.sin(a) * 12))
        p.por(x, 0, z, "polished_tuff")
        braseiro(p, x, 1, z)
    # pilares para se esconder
    for dx in (-6, 6):
        for dz in (-6, 6):
            for y in range(1, 4):
                p.por(c + dx, y, c + dz, "tuff_bricks")
            p.por(c + dx, 4, c + dz, "chiseled_tuff_bricks")
    # o altar
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            p.por(c + dx, 0, c + dz, "chiseled_tuff_bricks")
    p.por(c, 1, c, L + "coracao_adormecido")
    p.bau(c - 16, 1, c + 6, "east", "santuario")
    p.bau(c + 16, 1, c - 6, "west", "santuario")
    return p.salvar("santuario")


# ================================================================== JSON
def pool(nome, local):
    salvar_json(f"worldgen/template_pool/{nome}.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": f"{NS}:{local}",
                                  "processors": "minecraft:empty", "projection": "rigid"}}]})


def estrutura(nome, peca, biomas, espaco, separacao, sal, adaptacao="beard_thin", longe_de=None):
    pool(nome, peca)
    salvar_json(f"worldgen/structure/{nome}.json", {
        "type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{nome}", "step": "surface_structures",
        "spawn_overrides": {}, "terrain_adaptation": adaptacao, "start_pool": f"{NS}:{nome}", "size": 1,
        "start_height": {"absolute": 0}, "project_start_to_heightmap": "WORLD_SURFACE_WG",
        "max_distance_from_center": 80, "use_expansion_hack": False})
    lugar = {"type": "minecraft:random_spread", "spacing": espaco, "separation": separacao, "salt": sal}
    if longe_de:
        lugar["exclusion_zone"] = {"other_set": longe_de[0], "chunk_count": longe_de[1]}
    salvar_json(f"worldgen/structure_set/{nome}.json", {
        "structures": [{"structure": f"{NS}:{nome}", "weight": 1}], "placement": lugar})
    salvar_json(f"tags/worldgen/biome/has_structure/{nome}.json", {"values": biomas})


# ------------------------------------------------------------------ previa isometrica
CORES = {"tronco_livido": (205, 200, 190), "tabuas_lividas": (190, 184, 170), "folhas_lividas": (232, 232, 224),
         "relva_palida": (178, 178, 170), "terra_cinzenta": (96, 92, 90), "lampiao_de_ambar": (255, 190, 60),
         "braseiro_de_ambar": (240, 140, 30), "coracao_adormecido": (190, 20, 40), "crimson_hyphae": (120, 30, 50),
         "cortina_de_musgo": (200, 200, 190), "capim_palido": (160, 160, 150), "flor_fantasma": (245, 245, 255),
         "tuff_bricks": (112, 112, 104), "tuff": (100, 102, 96), "polished_tuff": (132, 134, 126),
         "chiseled_tuff_bricks": (150, 150, 140), "deepslate_tiles": (60, 60, 66), "chest": (150, 100, 30),
         "arbusto_rubro": (170, 30, 40), "campfire": (255, 120, 20), "iron_bars": (170, 170, 170)}


def previa(pecas, pasta):
    from PIL import Image, ImageDraw
    pasta.mkdir(parents=True, exist_ok=True)
    for nome, p in pecas:
        sx, sy, sz = p.tam
        e = 7
        larg = (sx + sz) * e + 20
        alt = (sx + sz) * e // 2 + sy * e + 20
        img = Image.new("RGB", (larg, alt), (40, 40, 52))
        d = ImageDraw.Draw(img)
        for (x, y, z), (n, _, _) in sorted(p.blocos.items(), key=lambda kv: (kv[0][0] + kv[0][2] + kv[0][1], kv[0][1])):
            curto = n.split(":")[1]
            if curto == "air":
                continue
            cor = CORES.get(curto, (140, 120, 110))
            ox = 10 + (x - z + sz) * e
            oy = 10 + sy * e + (x + z) * e // 2 - y * e
            topo = [(ox, oy), (ox + e, oy + e // 2), (ox, oy + e), (ox - e, oy + e // 2)]
            esq = [(ox - e, oy + e // 2), (ox, oy + e), (ox, oy + 2 * e), (ox - e, oy + e // 2 + e)]
            dire = [(ox, oy + e), (ox + e, oy + e // 2), (ox + e, oy + e // 2 + e), (ox, oy + 2 * e)]
            d.polygon(esq, fill=tuple(int(v * 0.72) for v in cor))
            d.polygon(dire, fill=tuple(int(v * 0.55) for v in cor))
            d.polygon(topo, fill=cor)
        img.save(pasta / f"{nome}.png")


def gerar():
    pecas = [("toco", toco()), ("torre", torre()), ("vila", vila()), ("santuario", santuario())]
    mata = [f"{NS}:bosque_livido", f"{NS}:brejo_das_cinzas", f"{NS}:campo_branco"]
    santo = (f"{NS}:santuario_da_mae_raiz", 5)
    estrutura("toco_do_lenhador", "toco", ["#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains",
                                           "minecraft:sunflower_plains", "minecraft:meadow",
                                           "minecraft:savanna", "minecraft:snowy_plains"], 16, 6, 640118001)
    estrutura("santuario_da_mae_raiz", "santuario", mata, 22, 9, 640118002)
    estrutura("torre_do_vigia", "torre", mata, 14, 5, 640118003, longe_de=santo)
    estrutura("vila_das_lanternas", "vila", mata, 18, 7, 640118004, longe_de=santo)
    if "--previa" in sys.argv:
        previa(pecas, Path(sys.argv[sys.argv.index("--previa") + 1]))
    print("estruturas geradas")


if __name__ == "__main__":
    gerar()
