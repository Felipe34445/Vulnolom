#!/usr/bin/env python3
"""Pixel art original de itens, blocos, armaduras e logotipo.

Uso, na raiz do projeto:  python3 tools/texturas.py [--previa pasta]
Itens sao desenhados a mao em grades 16x16; o contorno escuro e o brilho sao aplicados depois.
"""
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw

RAIZ = Path(__file__).resolve().parent.parent
TEX = RAIZ / "src/main/resources/assets/livida/textures"


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def tom(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3]) + (c[3],)


def salvar(img, rel):
    p = TEX / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)


def desenho(grade, paleta, contorno=0.62, sem_contorno=""):
    linhas = grade.strip("\n").split("\n")
    assert len(linhas) <= 16 and all(len(l) <= 16 for l in linhas), grade
    linhas = [l.ljust(16, ".") for l in linhas] + ["." * 16] * (16 - len(linhas))
    cheio = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and linhas[y][x] != "."
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rng = random.Random(grade)
    for y in range(16):
        for x in range(16):
            ch = linhas[y][x]
            if ch == ".":
                continue
            cor = rgb(paleta[ch])
            k = 1 + rng.uniform(-0.035, 0.035)
            if ch not in sem_contorno:
                borda_baixo = not cheio(x + 1, y) or not cheio(x, y + 1)
                borda_cima = not cheio(x - 1, y) or not cheio(x, y - 1)
                if borda_baixo:
                    k *= contorno
                elif borda_cima:
                    k *= 1.1
            img.putpixel((x, y), tom(cor, k))
    return img


ITENS = {}


def item(nome, grade, paleta, **kw):
    ITENS[nome] = desenho(grade, paleta, **kw)


# ------------------------------------------------------------------ materiais
item("ambar_vivo", """
................
................
.......oo.......
......oyyo......
.....oyywyo.....
.....oywwyyo....
....oyywyyyo....
....oyyyykyyo...
...oyyyykkyyo...
...oyyyyyyyqo...
...oqyyyyyqqo...
....oqqyyqqo....
.....ooqqoo.....
.......oo.......
""", {"o": "c46a12", "y": "f4a02e", "w": "ffe7a0", "q": "da8418", "k": "7a3c0a"}, contorno=0.7)

item("po_de_traca", """
................
................
................
.......w........
.....g...w......
....w......g....
.......ww.......
......wggw..w...
.....wgggggw....
....wggwgggpw...
...ggggggwgppp..
..gggwggggppppp.
..pppppppppppp..
""", {"w": "f4f2f6", "g": "c9c5d2", "p": "8f899c"})

item("cerne_oco", """
................
................
.....cccccc.....
....caaaaaac....
...caabbbbaac...
...cabkkkkbac...
...cabkkkkbac...
...cabkkkkbac...
...caabbbbaac...
...dcaaaaaacd...
...ddccccccdd...
...dddddddddd...
....dddddddd....
""", {"a": "d9d3c6", "b": "a69e92", "c": "bfb8ac", "d": "837c76", "k": "3a3036"})

item("galho_lanterneiro", """
................
..w.......w.....
..ww.....ww.....
...ww....w......
....wwwwww......
......ww........
......ww..d.....
.......ww.d.....
.......wwdddd...
........w.daad..
........ww.ayya.
.........w.ayya.
.........ww.aa..
..........w.....
""", {"w": "ddd8cc", "d": "6b4a2c", "a": "d67d18", "y": "ffd873"})

item("lasca_de_lembranca", """
................
..........h.....
.........hw.....
........hwww....
.......hwwwb....
......hwwwwb....
.....hwwkwwb....
.....hwkwkbb....
....hwwwkwb.....
....hwwwwbb.....
....hwwwbb......
....hwwbb.......
....hwbb........
.....bb.........
""", {"h": "ffffff", "w": "d4dbe8", "b": "8c97b2", "k": "5a6484"})

item("coracao_da_mae_raiz", """
................
...w.......w....
...ww..d..ww....
....wwdrddw.....
...drrrdrrrd....
..drrorrrrrrd...
..drorrdrrrrrd..
..drrrdrrrrrrd..
..drrrdrrrrrqd..
...drrrdrrrqd...
....drrrrrqd..w.
..ww.drrrqd.ww..
.w....drqd..w...
.......dd.......
""", {"d": "4a0a12", "r": "b51628", "o": "ff6a5a", "q": "7c0c1c", "w": "cfc9bd"})

item("brasa_do_despertar", """
................
........y.......
.......yo.......
.......oo.y.....
.....y.ooo......
.....ooyoo......
....ooyyyoo.....
....oyywyyoo....
....oywwwyoo....
...doyywyyodd...
...dddooooddd...
..ddrdddrdddrd..
...dddddddddd...
""", {"y": "ffd54f", "o": "f07c1a", "w": "fff4c2", "d": "4b4244", "r": "c43a1e"})

# ------------------------------------------------------------------ comidas e remedios
item("fruto_rubro", """
................
................
........gg......
.......g..g.....
......g....g....
....rrr...rrr...
...rwrrr.rrrrr..
...rrrrr.rwrrr..
...rrrrr.rrrrr..
...drrrd.rrrrr..
....ddd..drrrd..
..........ddd...
""", {"g": "8c8880", "r": "bc1a30", "w": "ff8c94", "d": "6e0a1c"})

item("fruto_palido", """
................
................
........k.......
.......k........
.....aak.aa.....
....awaaaaaa....
...awwaaaaaaa...
...awaaaaaaaa...
...aaaaaaaaab...
...aaaaaaaaab...
....aaaaaaab....
.....aaaaab.....
......bbbb......
""", {"a": "dedbd3", "w": "ffffff", "b": "a39f9b", "k": "5c5654"})

CARNE = """
................
................
................
.....aaaaa......
....abbbbbaa....
...abbcbbbbba...
..abbbbbbcbbba..
..abcbbbbbbbba..
..abbbbcbbbbaw..
...abbbbbbbaww..
....aabbbbaw....
......aaaaww....
..........www...
.........ww.w...
"""
item("carne_de_cervo_crua", CARNE, {"a": "8a3c48", "b": "c4707a", "c": "e8b8ba", "w": "e6e0d2"})
item("carne_de_cervo_assada", CARNE, {"a": "5a3018", "b": "94592c", "c": "c48a48", "w": "e6e0d2"})

item("pao_de_ambar", """
................
................
................
................
.....aaaaaa.....
...aabybbbbaa...
..abbbbbyybbba..
..abyybbbbbbba..
..abbbbbbbbyba..
..aabbbybbbbaa..
...caaaaaaaac...
....cccccccc....
""", {"a": "a8692a", "b": "d69a48", "c": "7a461a", "y": "ffd257"})

item("caldo_de_brasa", """
................
................
.....s...s......
......s...s.....
.....s...s......
................
..dddddddddddd..
..drroyrrrorrd..
..ddrrrryrrrdd..
...bbbbbbbbbb...
...abbbbbbbba...
....abbbbbba....
.....aaaaaa.....
""", {"s": "d8d6d2", "d": "5a3a22", "b": "8a6038", "a": "6a4628", "r": "b4301c", "o": "f08428", "y": "ffd257"},
     sem_contorno="s")

FRASCO = """
................
......kkkk......
......kkkk......
.......gg.......
.......gg.......
......gggg......
.....gllllg.....
....gllllllg....
...gllwllllLg...
...glwllllllg...
...gllllllLLg...
....gllllLLg....
.....gggggg.....
"""
item("tonico_de_cor", FRASCO, {"k": "8a5a30", "g": "d8e4ea", "l": "d4323c", "w": "ffffff", "L": "f08a2c"})
item("elixir_da_aurora", """
................
......kkkk......
......kyyk......
.......gg.......
.....ggggg......
....gaaaaag.....
...gaabbbaag....
...gwabbbbcg....
...gwccccccg....
...gcccddddg....
...gdddeeedg....
....gdeeeeg.....
.....ggggg......
""", {"k": "c9962c", "y": "ffe27a", "g": "eef2f6", "w": "ffffff", "a": "e8485a", "b": "f7a12e",
     "c": "f6e04a", "d": "54c46a", "e": "5a7ae0"})

item("semente_livida", """
................
................
.........ww.....
........ww......
.......ww.......
.....aaaaaa.....
....abbbbbba....
...abbyybbbba...
...abyywybbba...
...abbyybbbca...
...abbbbbbcca...
....abbbbcca....
.....aaccaa.....
.......aa.......
""", {"a": "77706c", "b": "d8d2c4", "c": "a8a094", "y": "f4a02e", "w": "e9e6de"})

# ------------------------------------------------------------------ ferramentas
item("lamina_de_ambar", """
..............yw
.............ywy
............yyy.
...........yyy..
..........yyo...
.........yyo....
........yyo.....
..d....yyo......
..dd..yyo.......
...dd.yo........
....ddd.........
....wdd.........
...wdwdd........
..wdw...........
.ww.............
ww..............
""", {"y": "f4a02e", "w": "ffe7a0", "o": "c46a12", "d": "b9b2a6"})

item("picareta_de_ambar", """
................
.....yyyyy......
...yywyyyyyy....
..yy.....yyyy...
..y.......wyyy..
..........dwyy..
.........dw.yy..
........dw...y..
.......dw....y..
......dw.....y..
.....dw.........
....dw..........
...dw...........
..dw............
.dw.............
""", {"y": "f4a02e", "w": "ffe7a0", "d": "8d867c"})

item("machado_de_ambar", """
................
........yy......
.......yyyy.....
......yywyyd....
......ywyyddw...
......yyydwyy...
.......ydwyyy...
.......dwyyyy...
......dw.yyy....
.....dw.........
....dw..........
...dw...........
..dw............
.dw.............
""", {"y": "f4a02e", "w": "ffe7a0", "d": "8d867c"})

item("cetro_da_mae_raiz", """
..........w..w..
.........ww.ww..
......w..wrrw...
......ww.rRoro..
.......wwrrrrww.
........wrrrww..
.........wwww...
........dwww....
.......dw.......
......dw........
.....dw.........
....dy..........
...dw...........
..dw............
.yy.............
.y..............
""", {"w": "ded8ca", "d": "8b837a", "r": "b51628", "R": "ff6a5a", "o": "e0304a", "y": "f4a02e"})

# ------------------------------------------------------------------ armaduras (icones)
ELMO = """
................
................
................
....aaaaaaaa....
...abbbbbbbba...
..abbwbbbbbbba..
..abwbbccbbbba..
..abbbccccbbba..
..abba....abba..
..abba....abba..
..aaa......aaa..
"""
PEITORAL = """
................
..aaa......aaa..
..abba....abba..
..abbbaaaabbba..
..abbbbbbbbbba..
..aabwbbbbbbaa..
...abwbccbbba...
...abbbccbbba...
...abbbbbbbba...
...abbccccbba...
...abbbbbbbba...
....aaaaaaaa....
"""
PERNEIRAS = """
................
................
....aaaaaaaa....
....abccccba....
....abwbbbba....
....abbaabba....
....abba.abba...
....abba.abba...
....abba.abba...
....abba.abba...
....aaaa.aaaa...
"""
BOTAS = """
................
................
................
................
................
...aaaa..aaaa...
...abwa..abwa...
...abba..abba...
...accca.accca..
..abbbba.abbbba.
..aaaaaa.aaaaaa.
"""
for nome, grade in (("elmo", ELMO), ("peitoral", PEITORAL), ("perneiras", PERNEIRAS), ("botas", BOTAS)):
    item(f"{nome}_de_cerne", grade, {"a": "6e6862", "b": "cbc5b8", "c": "9a938a", "w": "efebe0"})
    item(f"{nome}_de_ambar", grade, {"a": "8a4a0c", "b": "f4a02e", "c": "c97214", "w": "ffe7a0"})

item("coroa_da_aurora", """
................
................
.......yy.......
..y....rr....y..
..yy..yyyy..yy..
..ywy.ywwy.yyy..
..yyyyyyyyyyyy..
..yaayywwyybby..
..yaayyyyyybby..
..yyyyyyyyyyyy..
..qqqqqqqqqqqq..
""", {"y": "f2e3a8", "w": "ffffff", "r": "b51628", "a": "f4a02e", "b": "f4a02e", "q": "b99a4a"})


# ================================================================== blocos
def novo(cor=None):
    return Image.new("RGBA", (16, 16), cor if cor else (0, 0, 0, 0))


def ruido(cor, rng, var=0.07, tam=16):
    img = Image.new("RGBA", (16, tam), (0, 0, 0, 0))
    for y in range(tam):
        for x in range(16):
            img.putpixel((x, y), tom(rgb(cor), 1 + rng.uniform(-var, var)))
    return img


def ponto(img, x, y, cor, k=1.0):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), tom(rgb(cor), k))


def salpico(img, cor, quantos, rng, tam=1):
    for _ in range(quantos):
        x, y = rng.randrange(16), rng.randrange(16)
        for i in range(tam):
            ponto(img, x + i, y, cor, 1 + rng.uniform(-.06, .06))


def relva_topo():
    rng = random.Random(11)
    img = ruido("c9c9c2", rng, 0.07)
    salpico(img, "e8e8e1", 28, rng)
    salpico(img, "9d9c97", 18, rng, 2)
    return img


def terra():
    rng = random.Random(12)
    img = ruido("5d5957", rng, 0.09)
    salpico(img, "7d7874", 22, rng, 2)
    salpico(img, "423f40", 20, rng)
    return img


def relva_lado():
    rng = random.Random(13)
    img = terra()
    topo = relva_topo()
    for x in range(16):
        alt = 3 + rng.choice((0, 0, 1, 2, 3))
        for y in range(alt):
            img.putpixel((x, y), tom(topo.getpixel((x, y)), 1 if y < alt - 1 else 0.82))
    return img


def casca(semente, olhos=False):
    rng = random.Random(semente)
    img = ruido("cbc7bd", rng, 0.05)
    for x0 in (2, 6, 11, 14):
        x = x0
        for y in range(16):
            if rng.random() < 0.2:
                x += rng.choice((-1, 1))
            if rng.random() < 0.85:
                ponto(img, x % 16, y, "8b8681", 1 + rng.uniform(-.08, .08))
                ponto(img, (x + 1) % 16, y, "e6e2d8")
    if olhos:  # um no de madeira que parece um olho fechado
        for x in range(5, 11):
            ponto(img, x, 8 if x in (5, 10) else 9, "55504e")
        for x in (6, 8):
            ponto(img, x, 10, "6d6764")
    return img


def aneis(semente, cerne="a9a197"):
    rng = random.Random(semente)
    img = ruido("d6d0c3", rng, 0.04)
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 6.5:
                ponto(img, x, y, "b4afa6", 1 + rng.uniform(-.08, .08))
            elif int(d) in (2, 4):
                ponto(img, x, y, cerne, 1 + rng.uniform(-.05, .05))
    ponto(img, 7, 7, "6e2430")
    ponto(img, 8, 8, "6e2430")
    return img


def tabuas():
    rng = random.Random(15)
    img = ruido("cdc8bc", rng, 0.05)
    for i, y0 in enumerate((0, 4, 8, 12)):
        for x in range(16):
            ponto(img, x, y0 + 3, "8f897f", 1 + rng.uniform(-.06, .06))
            if rng.random() < 0.35:
                ponto(img, x, y0 + 1 + rng.randrange(2), "b3ada2")
        corte = (3, 11, 7, 14)[i]
        for y in range(y0, y0 + 3):
            ponto(img, corte, y, "969087")
    return img


def folhas():
    rng = random.Random(16)
    img = novo()
    for y in range(16):
        for x in range(16):
            if rng.random() < 0.8:
                ponto(img, x, y, rng.choice(("d9d9d1", "bdbdb6", "a6a5a2", "ebebe3", "c8c8c0")),
                      1 + rng.uniform(-.05, .05))
    return img


def muda():
    img = novo()
    for y in range(9, 16):
        ponto(img, 7, y, "8b8681")
        ponto(img, 8, y, "cbc7bd")
    rng = random.Random(17)
    for cx, cy, r in ((7, 5, 4), (4, 8, 2), (11, 8, 2)):
        for y in range(cy - r, cy + r + 1):
            for x in range(cx - r, cx + r + 1):
                if abs(x - cx) + abs(y - cy) <= r + 1 and rng.random() < 0.82:
                    ponto(img, x, y, rng.choice(("dededf", "bdbcb8", "eeeee8", "a5a3a1")))
    return img


def capim():
    rng = random.Random(18)
    img = novo()
    for x0, h, dx in ((2, 8, -1), (4, 11, 0), (6, 7, 1), (8, 13, 0), (10, 9, -1), (12, 11, 1), (14, 6, 0)):
        x = x0
        for i in range(h):
            y = 15 - i
            if i and i % 4 == 0:
                x += dx
            ponto(img, x, y, "a8a7a2" if i < h // 2 else "dcdcd4", 1 + rng.uniform(-.06, .06))
    return img


def flor():
    img = desenho("""
................
................
......ww........
.....wwww.......
..ww.wwww.ww....
..wwwwggwwwww...
...wwgyygwww....
..wwwwggwwww....
..ww.wwww.ww....
.....wwww.......
.......s........
....f..s........
....ff.s..f.....
.....ffs.ff.....
.......sff......
.......s........
""", {"w": "f2f3f6", "g": "b9bcc8", "y": "f4a02e", "s": "8e8c88", "f": "a9a8a2"}, contorno=0.82)
    return img


def arbusto(maduro):
    rng = random.Random(19)
    img = novo()
    for y in range(4, 16):
        meio = 7.5
        raio = 7.2 - abs(y - 10) * 0.75
        for x in range(16):
            if abs(x - meio) < raio and rng.random() < 0.72:
                ponto(img, x, y, rng.choice(("8f8d8a", "b2b1ab", "6f6c6c", "c4c3bc")))
    if maduro:
        for x, y in ((3, 9), (10, 7), (7, 12), (12, 11), (6, 6)):
            for dx, dy, c in ((0, 0, "ff5a66"), (1, 0, "bc1a30"), (0, 1, "bc1a30"), (1, 1, "7a0c1e")):
                ponto(img, x + dx, y + dy, c)
    return img


def cortina():
    rng = random.Random(20)
    img = novo()
    for x, h in ((2, 11), (3, 7), (5, 16), (7, 9), (8, 14), (10, 16), (11, 8), (13, 12)):
        for y in range(h):
            if rng.random() < 0.93:
                ponto(img, x, y, rng.choice(("c6c6bf", "a9a8a3", "dbdbd3")))
            if rng.random() < 0.28:
                ponto(img, x + rng.choice((-1, 1)), y, "b4b3ad")
    return img


def pedra(semente):
    rng = random.Random(semente)
    img = ruido("7c7c7e", rng, 0.07)
    salpico(img, "949496", 16, rng, 3)
    salpico(img, "66666a", 16, rng, 2)
    return img


def minerio():
    rng = random.Random(21)
    img = pedra(22)
    for cx, cy in ((3, 3), (11, 4), (7, 9), (3, 12), (12, 12)):
        for dx, dy, c in ((0, 0, "ffe7a0"), (1, 0, "f4a02e"), (0, 1, "f4a02e"), (1, 1, "c46a12"),
                          (-1, 0, "d67d18"), (0, -1, "f4a02e"), (2, 1, "7a3c0a"), (1, 2, "7a3c0a")):
            if rng.random() < 0.9:
                ponto(img, cx + dx, cy + dy, c)
    return img


def braseiro_lado():
    rng = random.Random(23)
    img = ruido("5a5658", rng, 0.07)
    for x in range(16):
        ponto(img, x, 4, "8a8488")
        ponto(img, x, 5, "3a363a")
        ponto(img, x, 15, "34303a")
    for x0 in (2, 7, 12):  # grades por onde se ve o ambar
        for y in range(7, 13):
            ponto(img, x0, y, "f4a02e" if y > 8 else "c46a12")
            ponto(img, x0 + 1, y, "ffd257" if 8 < y < 12 else "d67d18")
    return img


def braseiro_topo(aceso):
    rng = random.Random(24)
    img = ruido("4a4648", rng, 0.07)
    for y in range(3, 13):
        for x in range(3, 13):
            if aceso:
                d = max(abs(x - 7.5), abs(y - 7.5))
                cor = "fff1b8" if d < 1.5 else rng.choice(("ffd257", "f4a02e", "f4a02e", "c46a12"))
            else:
                cor = rng.choice(("2a272a", "3a363a", "57514f"))
            ponto(img, x, y, cor)
    return img


def lampiao():
    """Disposicao da lanterna do jogo (template_lantern)."""
    rng = random.Random(25)
    img = novo()
    for y in range(2, 9):  # lados do corpo
        for x in range(6):
            borda = x in (0, 5) or y in (2, 8)
            cor = "8b857c" if borda else ("fff1b8" if 1 < x < 4 and 3 < y < 7 else "f4a02e")
            ponto(img, x, y, cor, 1 + rng.uniform(-.05, .05))
    for y in range(9, 15):  # tampo e fundo
        for x in range(6):
            ponto(img, x, y, "8b857c" if x in (0, 5) or y in (9, 14) else "5c5752")
    for y in range(0, 2):  # chapeu
        for x in range(1, 5):
            ponto(img, x, y, "a49e94" if y == 0 else "6d675f")
    for y in range(10, 14):
        for x in range(1, 5):
            ponto(img, x, y, "8b857c" if x in (1, 4) or y in (10, 13) else "4c4743")
    for y in range(1, 12):  # argola
        for x in (11, 13):
            ponto(img, x, y, "6d675f")
        if y in (1, 5, 6, 11):
            ponto(img, 12, y, "a49e94")
    return img


def portal():
    """Animado: 8 quadros de um redemoinho palido com veios de ambar."""
    rng = random.Random(26)
    folha = Image.new("RGBA", (16, 128), (0, 0, 0, 0))
    ruidos = [[rng.random() for _ in range(16)] for _ in range(16)]
    for q in range(8):
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                raio = math.hypot(dx, dy)
                onda = math.sin(math.atan2(dy, dx) * 3 + raio * 0.9 - q * math.pi / 4)
                base = 170 + int(onda * 55) + int((ruidos[y][x] - .5) * 24)
                cor = (base, base, min(255, base + 14), 190)
                if onda > 0.9 and ruidos[y][x] > 0.45:
                    cor = (255, 190 + int(ruidos[y][x] * 40), 90, 215)
                folha.putpixel((x, q * 16 + y), cor)
    return folha


def coracao_bloco():
    rng = random.Random(27)
    img = ruido("7c1220", rng, 0.12)
    for _ in range(6):
        x, y = rng.randrange(16), rng.randrange(16)
        for _ in range(9):
            ponto(img, x, y, "3e060e")
            ponto(img, x + 1, y, "c4283a")
            x = (x + rng.choice((-1, 0, 1))) % 16
            y = (y + 1) % 16
    salpico(img, "ff6a5a", 6, rng)
    return img


def no_raiz():
    rng = random.Random(28)
    img = ruido("514a4c", rng, 0.08)
    for k in range(4):
        fase = k * 1.7
        for x in range(16):
            y = int(2 + k * 4 + math.sin(x * 0.7 + fase) * 2) % 16
            ponto(img, x, y, "b9b2a6")
            ponto(img, x, (y + 1) % 16, "7d756f")
    for x, y in ((4, 4), (11, 8), (6, 12)):
        for dx, dy, c in ((0, 0, "ff6a5a"), (1, 0, "c4283a"), (0, 1, "c4283a"), (1, 1, "7c1220")):
            ponto(img, x + dx, y + dy, c)
    return img


def lembranca_lado():
    img = casca(29)
    for x in (4, 5, 10, 11):
        ponto(img, x, 6, "ffd257")
        ponto(img, x, 7, "c46a12")
    for x in (3, 4, 5, 6, 9, 10, 11, 12):
        ponto(img, x, 5, "4a4442")
    for x in range(6, 10):
        ponto(img, x, 11, "3a3436")
        if x in (7, 8):
            ponto(img, x, 12, "3a3436")
    for x in (4, 11):
        for y in range(8, 12):
            ponto(img, x, y, "f4a02e", 1 - (y - 8) * 0.14)
    return img


def blocos():
    return {
        "relva_palida_top": relva_topo(), "relva_palida_side": relva_lado(), "terra_cinzenta": terra(),
        "tronco_livido": casca(14), "tronco_livido_top": aneis(30), "tronco_livido_olho": casca(14, True),
        "tabuas_lividas": tabuas(), "folhas_lividas": folhas(), "muda_livida": muda(), "capim_palido": capim(),
        "flor_fantasma": flor(), "arbusto_rubro_0": arbusto(False), "arbusto_rubro_1": arbusto(True),
        "cortina_de_musgo": cortina(), "minerio_de_ambar": minerio(), "braseiro_lado": braseiro_lado(),
        "braseiro_topo_aceso": braseiro_topo(True), "braseiro_topo_apagado": braseiro_topo(False),
        "lampiao_de_ambar": lampiao(), "portal_oco": portal(), "coracao_adormecido": coracao_bloco(),
        "no_de_raiz": no_raiz(), "tronco_lembranca": lembranca_lado(),
    }


ICONE_LAMPIAO = """
................
.......gg.......
......g..g......
.......gg.......
.....gggggg.....
....gdddddddg...
....gyyyyyyg....
....gyywwyyg....
....gywwwwyg....
....gyywwyyg....
....gyyyyyyg....
....gggggggg....
.....dddddd.....
"""
item("lampiao_de_ambar", ICONE_LAMPIAO, {"g": "9a948a", "d": "625c55", "y": "f4a02e", "w": "fff1b8"})


# ================================================================== armaduras (64x32)
def pintar(img, x, y, w, h, cor, rng, var=0.07, sombra=True):
    for j in range(h):
        for i in range(w):
            k = 1 + rng.uniform(-var, var)
            if sombra and (j == h - 1 or i == w - 1):
                k *= 0.78
            img.putpixel((x + i, y + j), tom(rgb(cor), k))


def cabeca(img, linhas_de, linhas_ate, cor, rng, topo=True):
    for x in (0, 8, 16, 24):
        pintar(img, x, 8 + linhas_de, 8, linhas_ate - linhas_de, cor, rng)
    if topo:
        pintar(img, 8, 0, 8, 8, cor, rng)


def torso(img, de, ate, cor, rng):
    for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)):
        pintar(img, x, 20 + de, w, ate - de, cor, rng)


def braco(img, de, ate, cor, rng):
    for x in (40, 44, 48, 52):
        pintar(img, x, 20 + de, 4, ate - de, cor, rng)


def perna(img, de, ate, cor, rng):
    for x in (0, 4, 8, 12):
        pintar(img, x, 20 + de, 4, ate - de, cor, rng)


def camada():
    return Image.new("RGBA", (64, 32), (0, 0, 0, 0))




def armaduras():
    saida = {}
    for nome, base, escuro, claro in (("cerne", "cbc5b8", "8b857c", "efebe0"), ("ambar", "f4a02e", "a85c0e", "ffe7a0")):
        rng = random.Random(nome)
        a, b = camada(), camada()
        # capacete aberto no rosto
        cabeca(a, 0, 8, base, rng)
        for y in range(11, 16):
            for x in range(9, 15):
                a.putpixel((x, y), (0, 0, 0, 0))
        for x in range(32):
            a.putpixel((x, 10), tom(rgb(escuro), 1))
        pintar(a, 11, 8, 2, 3, claro, rng, sombra=False)
        # peitoral e ombreiras
        torso(a, 0, 12, base, rng)
        torso(a, 9, 10, escuro, rng)
        pintar(a, 22, 22, 4, 3, claro, rng)
        braco(a, 0, 5, base, rng)
        braco(a, 4, 5, escuro, rng)
        pintar(a, 44, 16, 4, 4, claro, rng)
        # botas
        perna(a, 7, 12, base, rng)
        perna(a, 7, 8, claro, rng)
        pintar(a, 8, 16, 4, 4, escuro, rng)
        # calcas
        torso(b, 8, 12, base, rng)
        torso(b, 8, 9, escuro, rng)
        perna(b, 0, 10, base, rng)
        perna(b, 5, 6, escuro, rng)
        pintar(b, 4, 16, 4, 4, base, rng)
        if nome == "cerne":  # veios da casca
            for img in (a, b):
                px = img.load()
                for y in range(32):
                    for x in range(64):
                        if px[x, y][3] and x % 4 == 1 and rng.random() < 0.6:
                            px[x, y] = tom(rgb(escuro), 1 + rng.uniform(-.08, .08))
        saida[f"{nome}_layer_1"], saida[f"{nome}_layer_2"] = a, b
    # Coroa da Aurora: so um aro com pontas no alto da cabeca.
    rng = random.Random(99)
    a = camada()
    for face in (0, 8, 16, 24):
        for x in range(8):
            topo = 8 if x in (0, 7) else (9 if x in (3, 4) else 10)
            if x in (3, 4) and face == 8:
                topo = 8
            for y in range(topo, 12):
                a.putpixel((face + x, y), tom(rgb("f2e3a8" if y < 11 else "b99a4a"), 1 + rng.uniform(-.05, .05)))
    for x, cor in ((11, "f4a02e"), (12, "f4a02e"), (9, "b51628"), (14, "b51628"), (3, "f4a02e"), (19, "f4a02e"),
                   (27, "b51628"), (28, "b51628")):
        a.putpixel((x, 10), rgb(cor))
    saida["aurora_layer_1"], saida["aurora_layer_2"] = a, camada()
    return saida


# ================================================================== logotipo
def logotipo():
    """Uma arvore palida de olhos fechados, com um coracao de ambar."""
    rng = random.Random(3)
    img = Image.new("RGBA", (48, 48), rgb("24222a"))
    for _ in range(90):
        ponto(img, rng.randrange(48), rng.randrange(48), "4a4754")
    for cx, cy, r in ((24, 13, 11), (13, 18, 7), (35, 18, 7), (18, 9, 6), (31, 9, 6)):
        for y in range(cy - r, cy + r + 1):
            for x in range(cx - r, cx + r + 1):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r and rng.random() < 0.92:
                    ponto(img, x, y, rng.choice(("d9d9d1", "bdbdb6", "a6a5a2", "ebebe3")))
    for y in range(20, 44):
        meia = 5 + max(0, y - 38) + (1 if y < 24 else 0)
        for x in range(24 - meia, 24 + meia):
            ponto(img, x, y, "cbc7bd" if (x * 7 + y // 3) % 5 else "8b8681", 1 + rng.uniform(-.05, .05))
    for x0, dx in ((15, -1), (32, 1), (20, -1), (27, 1)):
        x = x0
        for y in range(41, 46):
            ponto(img, x, y, "8b8681")
            ponto(img, x + dx, y, "a49e94")
            x += dx
    for x in (20, 21, 26, 27):
        ponto(img, x, 25, "24222a")
    for x in (20, 27):
        for y in (26, 27, 28):
            ponto(img, x, y, "a31622")
    for x, y, c in ((23, 31, "f4a02e"), (24, 31, "f4a02e"), (22, 32, "f4a02e"), (23, 32, "ffe7a0"),
                    (24, 32, "ffd257"), (25, 32, "f4a02e"), (22, 33, "c46a12"), (23, 33, "ffd257"),
                    (24, 33, "f4a02e"), (25, 33, "c46a12"), (23, 34, "c46a12"), (24, 34, "c46a12")):
        ponto(img, x, y, c)
    return img.resize((192, 192), Image.NEAREST)


def gerar():
    bl = blocos()
    for nome, img in ITENS.items():
        salvar(img, f"item/{nome}.png")
    for nome, img in bl.items():
        salvar(img, f"block/{nome}.png")
    (TEX / "block/portal_oco.png.mcmeta").write_text('{"animation": {"frametime": 3, "interpolate": true}}\n')
    ar = armaduras()
    for nome, img in ar.items():
        salvar(img, f"models/armor/{nome}.png")
    logotipo().save(RAIZ / "src/main/resources/livida.png")
    return bl, ar


def previa(pasta, bl, ar):
    pasta.mkdir(parents=True, exist_ok=True)
    todos = list(ITENS.items()) + [(n, i.crop((0, 0, 16, 16))) for n, i in bl.items()]
    cols, cel = 10, 96
    linhas = (len(todos) + cols - 1) // cols
    folha = Image.new("RGBA", (cols * cel, linhas * (cel + 14) + 200), (96, 110, 130, 255))
    d = ImageDraw.Draw(folha)
    for i, (nome, img) in enumerate(todos):
        x, y = (i % cols) * cel, (i // cols) * (cel + 14)
        g = img.resize((80, 80), Image.NEAREST)
        folha.paste(g, (x + 8, y + 4), g)
        d.text((x + 2, y + 86), nome[:15], fill=(255, 255, 255, 255))
    y = linhas * (cel + 14) + 8
    for i, (nome, img) in enumerate(ar.items()):
        g = img.resize((192, 96), Image.NEAREST)
        x = (i % 3) * 200 + 8
        folha.paste(g, (x, y + (i // 3) * 100), g)
    folha.save(pasta / "texturas.png")


def main():
    bl, ar = gerar()
    if "--previa" in sys.argv:
        previa(Path(sys.argv[sys.argv.index("--previa") + 1]), bl, ar)
    print(f"{len(ITENS)} itens, {len(bl)} blocos, {len(ar)} camadas de armadura")


if __name__ == "__main__":
    main()
