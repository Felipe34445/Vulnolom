#!/usr/bin/env python3
"""Fonte unica dos modelos de entidade: gera o codigo Java, as texturas e uma previa em PNG.

Uso (na raiz do projeto):  python3 tools/modelos.py [--previa pasta]
Cada caixa recebe um "material", que decide como sua textura e pintada.
Coordenadas no padrao do Minecraft: y para baixo, chao em y=24, frente do bicho em -z.
"""
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw

RAIZ = Path(__file__).resolve().parent.parent
JAVA = RAIZ / "src/main/java/com/reinoguri/vulnolom/client/model"
TEX = RAIZ / "src/main/resources/assets/vulnolom/textures/entity"


# ------------------------------------------------------------------ estrutura
class Caixa:
    def __init__(self, x, y, z, w, h, d, mat, **extra):
        self.x, self.y, self.z, self.w, self.h, self.d = x, y, z, w, h, d
        self.mat = mat
        self.extra = extra
        self.u = self.v = 0


class Parte:
    def __init__(self, nome, pivo, caixas=(), pai=None, rot=(0.0, 0.0, 0.0)):
        self.nome, self.pivo, self.caixas, self.pai, self.rot = nome, pivo, list(caixas), pai, rot


class Modelo:
    def __init__(self, nome, classe, entidade, partes, anim, imports=(), translucido=False, sombra=""):
        self.nome, self.classe, self.entidade = nome, classe, entidade
        self.partes, self.anim, self.imports = partes, anim, imports
        self.translucido = translucido
        self.largura = self.altura = 64

    def empacotar(self):
        """Distribui os retangulos UV (2*(d+w) x d+h) em prateleiras numa textura potencia de 2."""
        caixas = [c for p in self.partes for c in p.caixas]
        ordem = sorted(caixas, key=lambda c: -(c.d + c.h))
        for larg, alt in [(64, 32), (64, 64), (128, 64), (128, 128), (256, 128), (256, 256), (512, 256), (512, 512)]:
            x = y = linha = 0
            ok = True
            for c in ordem:
                cw, ch = 2 * (c.d + c.w), c.d + c.h
                if x + cw > larg:
                    x, y, linha = 0, y + linha, 0
                if cw > larg or y + ch > alt:
                    ok = False
                    break
                c.u, c.v = x, y
                x += cw
                linha = max(linha, ch)
            if ok:
                self.largura, self.altura = larg, alt
                return
        raise ValueError("textura grande demais: " + self.nome)


def faces(c):
    """Regioes UV de uma caixa: nome -> (x, y, largura, altura)."""
    u, v, w, h, d = c.u, c.v, c.w, c.h, c.d
    return {
        "topo": (u + d, v, w, d),
        "base": (u + d + w, v, w, d),
        "oeste": (u, v + d, d, h),
        "frente": (u + d, v + d, w, h),
        "leste": (u + d + w, v + d, d, h),
        "costas": (u + 2 * d + w, v + d, w, h),
    }


# ------------------------------------------------------------------ pintura
def tom(cor, k):
    return tuple(max(0, min(255, int(round(ch * k)))) for ch in cor[:3]) + ((cor[3],) if len(cor) > 3 else (255,))


def base_ruido(img, r, cor, rng, var=0.09):
    x0, y0, w, h = r
    for y in range(h):
        for x in range(w):
            img.putpixel((x0 + x, y0 + y), tom(cor, 1 + rng.uniform(-var, var)))


def borda(img, r, cor):
    x0, y0, w, h = r
    d = ImageDraw.Draw(img)
    d.rectangle([x0, y0, x0 + w - 1, y0 + h - 1], outline=cor)


def pontos(img, r, cor, n, rng):
    x0, y0, w, h = r
    for _ in range(n):
        img.putpixel((x0 + rng.randrange(w), y0 + rng.randrange(h)), cor)


def linha_h(img, r, y, cor):
    x0, y0, w, h = r
    if 0 <= y < h:
        for x in range(w):
            img.putpixel((x0 + x, y0 + y), cor)


def linha_v(img, r, x, cor):
    x0, y0, w, h = r
    if 0 <= x < w:
        for y in range(h):
            img.putpixel((x0 + x, y0 + y), cor)


def lisa(cor, var=0.08, sombra_base=True):
    def p(img, face, r, rng):
        k = 1.12 if face == "topo" else 0.72 if face == "base" else 1.0
        base_ruido(img, r, tom(cor, k), rng, var)
        if sombra_base and face not in ("topo", "base") and r[3] > 2:
            linha_h(img, r, r[3] - 1, tom(cor, 0.7))
    return p


def manchada(cor, mancha, densidade=0.08, ventre=None):
    def p(img, face, r, rng):
        c = ventre if (ventre and face == "base") else cor
        lisa(c, 0.07)(img, face, r, rng)
        pontos(img, r, tom(mancha, 1), int(r[2] * r[3] * densidade), rng)
    return p


def barril(img, face, r, rng):
    madeira, ferro = (143, 101, 58), (92, 92, 98)
    if face in ("topo", "base"):
        base_ruido(img, r, tom(madeira, 0.95), rng)
        for x in range(2, r[2], 3):
            linha_v(img, r, x, tom(madeira, 0.7))
        borda(img, r, tom(madeira, 0.55))
        return
    base_ruido(img, r, madeira, rng)
    for x in range(0, r[2], 3):
        linha_v(img, r, x, tom(madeira, 0.68))
    for y in (1, r[3] - 3):
        linha_h(img, r, y, ferro + (255,))
        linha_h(img, r, y + 1, tom(ferro, 0.7))


def bau(img, face, r, rng):
    madeira = (160, 108, 46)
    base_ruido(img, r, madeira, rng)
    for y in range(3, r[3], 4):
        linha_h(img, r, y, tom(madeira, 0.75))
    borda(img, r, tom(madeira, 0.45))
    if face not in ("topo", "base"):
        linha_h(img, r, r[3] // 3, tom(madeira, 0.4))
    if face == "frente":
        cx, cy = r[0] + r[2] // 2 - 1, r[1] + r[3] // 3 - 1
        ImageDraw.Draw(img).rectangle([cx, cy, cx + 1, cy + 3], fill=(214, 178, 74, 255))


def vaso(img, face, r, rng):
    barro = (182, 96, 62)
    base_ruido(img, r, tom(barro, 1.08 if face == "topo" else 1.0), rng)
    if face == "topo":
        x0, y0, w, h = r
        ImageDraw.Draw(img).rectangle([x0 + 2, y0 + 2, x0 + w - 3, y0 + h - 3], fill=(60, 30, 22, 255))
    elif face != "base":
        linha_h(img, r, r[3] // 2, (236, 219, 180, 255))
        for x in range(0, r[2], 4):
            y = r[1] + r[3] // 2 + 1
            if y < r[1] + r[3]:
                img.putpixel((r[0] + x, y), (236, 219, 180, 255))
        linha_h(img, r, 0, tom(barro, 0.75))


def olho(cor_iris=(20, 16, 24)):
    def p(img, face, r, rng):
        base_ruido(img, r, cor_iris, rng, 0.04)
        if face == "frente" and r[2] >= 2:
            img.putpixel((r[0] + 1, r[1]), (250, 250, 250, 255))
    return p


def cabeca_polvo(img, face, r, rng):
    manchada((128, 56, 112), (178, 96, 160), 0.09, ventre=(196, 140, 180))(img, face, r, rng)
    if face == "frente":
        d = ImageDraw.Draw(img)
        x0, y0, w, h = r
        for ex in (x0 + 1, x0 + w - 4):
            d.rectangle([ex, y0 + h - 5, ex + 2, y0 + h - 3], fill=(240, 204, 70, 255))
            d.line([ex, y0 + h - 4, ex + 2, y0 + h - 4], fill=(25, 12, 20, 255))


def tentaculo(img, face, r, rng):
    lisa((122, 52, 108), 0.07)(img, face, r, rng)
    if face == "base":
        for y in range(0, r[3], 2):
            img.putpixel((r[0] + r[2] // 2, r[1] + y), (228, 180, 210, 255))


def palha(img, face, r, rng):
    cor = (214, 180, 104)
    base_ruido(img, r, cor, rng, 0.1)
    x0, y0, w, h = r
    for y in range(h):
        for x in range(w):
            if (x + y) % 3 == 0:
                img.putpixel((x0 + x, y0 + y), tom(cor, 0.8))


def copa(img, face, r, rng):
    palha(img, face, r, rng)
    if face not in ("topo", "base"):
        linha_h(img, r, r[3] - 1, (46, 92, 158, 255))
        linha_h(img, r, r[3] - 2, (46, 92, 158, 255))


def cupim_corpo(img, face, r, rng):
    cor = (214, 190, 142)
    lisa(cor, 0.06)(img, face, r, rng)
    if face in ("topo", "base"):
        for y in range(2, r[3], 3):
            linha_h(img, r, y, tom(cor, 0.72))
    else:
        for x in range(2, r[2], 3):
            linha_v(img, r, x, tom(cor, 0.72))


def cupim_cabeca(img, face, r, rng):
    lisa((140, 86, 44), 0.08)(img, face, r, rng)
    if face == "frente":
        for x in (r[0] + 1, r[0] + r[2] - 2):
            img.putpixel((x, r[1] + 1), (20, 10, 6, 255))


def pagina(img, face, r, rng):
    base_ruido(img, r, (232, 220, 188), rng, 0.05)
    x0, y0, w, h = r
    for y in range(1, h - 1, 2):
        for x in range(1, w - 1):
            if rng.random() < 0.75:
                img.putpixel((x0 + x, y0 + y), (96, 74, 58, 255))
    if w > 3 and h > 3:
        for _ in range(3):
            img.putpixel((x0 + rng.randrange(w), y0 + rng.choice((0, h - 1))), (0, 0, 0, 0))


def sino_agua_viva(img, face, r, rng):
    base_ruido(img, r, (96, 190, 214, 165), rng, 0.08)
    x0, y0, w, h = r
    for x in range(1, w, 3):
        for y in range(h):
            img.putpixel((x0 + x, y0 + y), (168, 232, 240, 190))
    if face not in ("topo", "base"):
        linha_h(img, r, h - 1, (220, 250, 250, 220))


def nucleo_luz(img, face, r, rng):
    base_ruido(img, r, (255, 232, 140), rng, 0.08)
    borda(img, r, (255, 190, 90, 255))


def fio_luz(img, face, r, rng):
    base_ruido(img, r, (150, 220, 232, 200), rng, 0.12)
    for y in range(0, r[3], 3):
        linha_h(img, r, y, (255, 240, 170, 230))


def carapaca_nau(img, face, r, rng):
    cor = (164, 58, 40)
    manchada(cor, (214, 110, 64), 0.07, ventre=(214, 160, 120))(img, face, r, rng)
    x0, y0, w, h = r
    for _ in range(max(1, w * h // 90)):
        cx, cy = x0 + rng.randrange(w), y0 + rng.randrange(h)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if cx + dx < x0 + w and cy + dy < y0 + h:
                img.putpixel((cx + dx, cy + dy), (206, 200, 180, 255) if (dx or dy) else (96, 90, 80, 255))


def ponta_garra(img, face, r, rng):
    manchada((232, 204, 164), (180, 140, 108), 0.1)(img, face, r, rng)


def casco_navio(img, face, r, rng):
    madeira = (100, 66, 42)
    if face == "topo":
        tabuas((156, 118, 76))(img, face, r, rng)
        return
    base_ruido(img, r, madeira, rng, 0.07)
    x0, y0, w, h = r
    for y in range(3, h, 4):
        linha_h(img, r, y, tom(madeira, 0.62))
    for y in range(1, h, 4):
        for x in range((y % 8) + 2, w, 9):
            img.putpixel((x0 + x, y0 + y), (52, 40, 34, 255))
    if face != "base" and h >= 8:
        # Cores de Bravovento: faixa branca, azul e friso dourado.
        linha_h(img, r, 1, (212, 172, 68, 255))
        linha_h(img, r, 2, (236, 236, 228, 255))
        linha_h(img, r, 3, (236, 236, 228, 255))
        linha_h(img, r, 4, (44, 90, 160, 255))
        linha_h(img, r, 5, (44, 90, 160, 255))
        for _ in range(w * h // 40):
            cx, cy = x0 + rng.randrange(w), y0 + h - 1 - rng.randrange(max(1, h // 3))
            img.putpixel((cx, cy), (84, 128, 96, 255))


def janelas(img, face, r, rng):
    casco_navio(img, face, r, rng)
    if face in ("leste", "oeste", "costas"):
        x0, y0, w, h = r
        d = ImageDraw.Draw(img)
        for x in range(3, w - 4, 6):
            d.rectangle([x0 + x, y0 + h // 2, x0 + x + 2, y0 + h // 2 + 2], fill=(255, 214, 120, 255),
                        outline=(212, 172, 68, 255))


def tabuas(cor):
    def p(img, face, r, rng):
        base_ruido(img, r, cor, rng, 0.07)
        for x in range(2, r[2], 4):
            linha_v(img, r, x, tom(cor, 0.7))
    return p


def vela(img, face, r, rng):
    pano = (230, 222, 202)
    base_ruido(img, r, pano, rng, 0.05)
    x0, y0, w, h = r
    if w < 4 or h < 4:
        return
    for x in range(5, w, 7):
        linha_v(img, r, x, tom(pano, 0.88))
    linha_h(img, r, h // 2, (44, 90, 160, 255))
    linha_h(img, r, h // 2 + 1, (44, 90, 160, 255))
    d = ImageDraw.Draw(img)
    for _ in range(w * h // 110):
        cx, cy = x0 + rng.randrange(w - 2), y0 + h // 2 + 3 + rng.randrange(max(1, h // 2 - 5))
        d.rectangle([cx, cy, cx + 1, cy + 1], fill=(0, 0, 0, 0))
    for x in range(w):
        for y in range(h - rng.randrange(0, 3), h):
            img.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))


def bandeira(img, face, r, rng):
    base_ruido(img, r, (38, 78, 150), rng, 0.06)
    x0, y0, w, h = r
    if w > 4 and h > 3:
        ImageDraw.Draw(img).ellipse([x0 + w // 2 - 2, y0 + h // 2 - 2, x0 + w // 2 + 1, y0 + h // 2 + 1],
                                    fill=(246, 240, 226, 255), outline=(212, 172, 68, 255))


def ferro(img, face, r, rng):
    lisa((66, 68, 78), 0.08)(img, face, r, rng)
    if face == "frente":
        x0, y0, w, h = r
        if w > 2 and h > 2:
            ImageDraw.Draw(img).rectangle([x0 + 1, y0 + 1, x0 + w - 2, y0 + h - 2], fill=(14, 12, 16, 255))


def ventre_mole(img, face, r, rng):
    cor = (222, 140, 128)
    lisa(cor, 0.07)(img, face, r, rng)
    for y in range(3, r[3], 5):
        linha_h(img, r, y, tom(cor, 0.78))
    pontos(img, r, (240, 180, 160, 255), r[2] * r[3] // 25, rng)


def linho(img, face, r, rng):
    cor = (212, 204, 186)
    base_ruido(img, r, cor, rng, 0.07)
    x0, y0, w, h = r
    for y in range(h):
        for x in range(w):
            if (x + 2 * y) % 7 == 0:
                img.putpixel((x0 + x, y0 + y), tom(cor, 0.82))


def corda(img, face, r, rng):
    lisa((140, 112, 74), 0.15)(img, face, r, rng)


# ------------------------------------------------------------------ modelos
def caranguejo():
    crab = manchada((206, 86, 46), (236, 140, 82), 0.1, ventre=(230, 180, 140))
    partes = [
        Parte("casco_barril", (0, 24, 1), [Caixa(-6, -13, -5, 12, 13, 12, barril)]),
        Parte("casco_bau", (0, 24, 1), [Caixa(-7, -11, -5, 14, 11, 12, bau)]),
        Parte("casco_vaso", (0, 24, 1), [Caixa(-6, -9, -5, 12, 9, 12, vaso), Caixa(-4, -12, -3, 8, 3, 8, vaso),
                                          Caixa(-5, -14, -4, 10, 2, 10, vaso)]),
        Parte("corpo", (0, 19, -4), [Caixa(-4, -2, -4, 8, 4, 5, crab)]),
        Parte("olho_d", (-2, -2, -3), [Caixa(-0.5, -4, -0.5, 1, 4, 1, crab), Caixa(-1, -6, -1, 2, 2, 2, olho())],
              pai="corpo"),
        Parte("olho_e", (2, -2, -3), [Caixa(-0.5, -4, -0.5, 1, 4, 1, crab), Caixa(-1, -6, -1, 2, 2, 2, olho())],
              pai="corpo"),
        Parte("garra_d", (-5, 20, -6), [Caixa(-4, -2, -5, 4, 4, 5, crab), Caixa(-4, -3, -8, 4, 2, 3, ponta_garra),
                                        Caixa(-4, 1, -8, 4, 1, 3, ponta_garra)], rot=(0, 0.35, 0)),
        Parte("garra_e", (5, 20, -6), [Caixa(0, -1.5, -4, 3, 3, 4, crab), Caixa(0, -2.5, -6, 3, 1, 2, ponta_garra),
                                       Caixa(0, 1, -6, 3, 1, 2, ponta_garra)], rot=(0, -0.35, 0)),
    ]
    for i, (z, ry) in enumerate(((-3, 0.45), (0, 0.0), (3, -0.45))):
        partes.append(Parte(f"perna_d{i}", (-4, 20, z), [Caixa(-6, -1, -1, 6, 2, 2, crab),
                                                          Caixa(-7, -1, -1, 2, 5, 2, crab)], rot=(0, ry, -0.12)))
        partes.append(Parte(f"perna_e{i}", (4, 20, z), [Caixa(0, -1, -1, 6, 2, 2, crab),
                                                         Caixa(5, -1, -1, 2, 5, 2, crab)], rot=(0, -ry, 0.12)))
    anim = """
        boolean recolhido = entity.recolhido();
        int casca = entity.casca();
        ModelPart barril = root.getChild("casco_barril");
        ModelPart bau = root.getChild("casco_bau");
        ModelPart vaso = root.getChild("casco_vaso");
        barril.visible = casca == 0;
        bau.visible = casca == 1;
        vaso.visible = casca == 2;
        ModelPart corpo = root.getChild("corpo");
        ModelPart garraD = root.getChild("garra_d");
        ModelPart garraE = root.getChild("garra_e");
        corpo.visible = !recolhido;
        garraD.visible = !recolhido;
        garraE.visible = !recolhido;
        for (int i = 0; i < 3; i++) {
            ModelPart d = root.getChild("perna_d" + i);
            ModelPart e = root.getChild("perna_e" + i);
            d.visible = !recolhido;
            e.visible = !recolhido;
            float passo = Mth.cos(limbSwing * 1.3F + i * 2.1F) * 0.5F * limbSwingAmount;
            d.yRot += passo;
            e.yRot += passo;
        }
        if (!recolhido) {
            float balanco = Mth.sin(limbSwing * 1.3F) * 0.08F * limbSwingAmount;
            for (ModelPart casco : new ModelPart[] {barril, bau, vaso}) {
                casco.y -= 3.0F;
                casco.zRot += balanco;
                casco.xRot -= 0.12F;
            }
            float bote = Mth.sin(attackTime * (float) Math.PI);
            garraD.xRot -= bote * 1.2F;
            garraE.xRot -= bote * 0.8F;
            garraD.yRot += Mth.sin(ageInTicks * 0.09F) * 0.08F;
            garraE.yRot -= Mth.sin(ageInTicks * 0.11F) * 0.08F;
            corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.07F) * 0.12F;
            corpo.getChild("olho_e").zRot -= Mth.cos(ageInTicks * 0.06F) * 0.12F;
        }"""
    return Modelo("caranguejo_inquilino", "CaranguejoModel", "CaranguejoInquilino", partes, anim)


def polvo():
    partes = [
        Parte("cabeca", (0, 18, 1), [Caixa(-5, -9, -5, 10, 10, 10, cabeca_polvo)]),
        Parte("chapeu", (0, -9, 0), [Caixa(-7, -1, -7, 14, 1, 14, palha), Caixa(-4, -5, -4, 8, 4, 8, copa)],
              pai="cabeca", rot=(-0.12, 0, 0.1)),
    ]
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 8
        partes.append(Parte(f"tentaculo{i}", (round(math.sin(a) * 3, 2), 20, round(math.cos(a) * 3 + 1, 2)),
                            [Caixa(-1, 0, -1, 2, 3, 6, tentaculo), Caixa(-1, 1, 5, 2, 2, 5, tentaculo)],
                            rot=(-0.12, round(a, 4), 0)))
    anim = """
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.getChild("chapeu").visible = entity.temChapeu();
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.5F;
        cabeca.y += Mth.sin(ageInTicks * 0.12F) * 0.5F;
        for (int i = 0; i < 8; i++) {
            ModelPart t = root.getChild("tentaculo" + i);
            t.xRot += Mth.sin(ageInTicks * 0.15F + i * 1.6F) * 0.12F
                    + Mth.cos(limbSwing * 1.2F + i * (float) Math.PI) * 0.35F * limbSwingAmount;
        }"""
    return Modelo("polvo_gatuno", "PolvoModel", "PolvoGatuno", partes, anim)


def cupim():
    partes = [
        Parte("torax", (0, 19, -1), [Caixa(-3, -2, -3, 6, 5, 6, cupim_corpo)]),
        Parte("abdomen", (0, 18, 2), [Caixa(-5, -4, 0, 10, 8, 11, cupim_corpo)], rot=(-0.08, 0, 0)),
        Parte("cabeca", (0, 19, -4), [Caixa(-4, -3, -6, 8, 6, 6, cupim_cabeca)]),
        Parte("mandibula_d", (-2, 1, -6), [Caixa(-1.5, -1, -4, 2, 2, 4, lisa((70, 40, 20)))], pai="cabeca",
              rot=(0, -0.3, 0)),
        Parte("mandibula_e", (2, 1, -6), [Caixa(-0.5, -1, -4, 2, 2, 4, lisa((70, 40, 20)))], pai="cabeca",
              rot=(0, 0.3, 0)),
        Parte("antena_d", (-2, -3, -5), [Caixa(-0.5, -6, -0.5, 1, 6, 1, lisa((110, 70, 36)))], pai="cabeca",
              rot=(0.6, 0, -0.45)),
        Parte("antena_e", (2, -3, -5), [Caixa(-0.5, -6, -0.5, 1, 6, 1, lisa((110, 70, 36)))], pai="cabeca",
              rot=(0.6, 0, 0.45)),
        Parte("folha0", (-2, 14, 5), [Caixa(-3, -6, 0, 6, 7, 1, pagina)], rot=(-0.5, 0.2, -0.25)),
        Parte("folha1", (2, 14, 9), [Caixa(-3, -5, 0, 6, 6, 1, pagina)], rot=(-0.8, -0.3, 0.3)),
    ]
    perna = lisa((150, 100, 56))
    for i, (z, ry) in enumerate(((-3, 0.6), (0, 0.0), (2, -0.6))):
        partes.append(Parte(f"perna_d{i}", (-3, 21, z), [Caixa(-6, -1, -0.5, 6, 1, 1, perna),
                                                          Caixa(-6, -1, -0.5, 1, 4, 1, perna)], rot=(0, ry, -0.1)))
        partes.append(Parte(f"perna_e{i}", (3, 21, z), [Caixa(0, -1, -0.5, 6, 1, 1, perna),
                                                         Caixa(5, -1, -0.5, 1, 4, 1, perna)], rot=(0, -ry, 0.1)))
    anim = """
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.6F;
        cabeca.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.4F;
        float morder = Math.abs(Mth.sin(ageInTicks * 0.25F)) * 0.25F + Mth.sin(attackTime * (float) Math.PI) * 0.5F;
        cabeca.getChild("mandibula_d").yRot -= morder;
        cabeca.getChild("mandibula_e").yRot += morder;
        cabeca.getChild("antena_d").xRot += Mth.sin(ageInTicks * 0.2F) * 0.15F;
        cabeca.getChild("antena_e").xRot += Mth.cos(ageInTicks * 0.2F) * 0.15F;
        root.getChild("folha0").xRot += Mth.sin(ageInTicks * 0.13F) * 0.1F;
        root.getChild("folha1").xRot += Mth.cos(ageInTicks * 0.11F) * 0.1F;
        for (int i = 0; i < 3; i++) {
            float passo = Mth.cos(limbSwing * 1.4F + i * 2.1F) * 0.6F * limbSwingAmount;
            root.getChild("perna_d" + i).yRot += passo;
            root.getChild("perna_e" + i).yRot += passo;
        }"""
    return Modelo("cupim_arquivista", "CupimModel", "CupimArquivista", partes, anim)


def candeia():
    partes = [
        Parte("sino", (0, 14, 0), [Caixa(-6, -6, -6, 12, 7, 12, sino_agua_viva),
                                    Caixa(-4, -9, -4, 8, 3, 8, sino_agua_viva)]),
        Parte("nucleo", (0, 12, 0), [Caixa(-2.5, -3, -2.5, 5, 4, 5, nucleo_luz)]),
    ]
    pos = [(-4, -4), (0, -4), (4, -4), (-4, 0), (4, 0), (-4, 4), (0, 4), (4, 4)]
    for i, (x, z) in enumerate(pos):
        partes.append(Parte(f"fio{i}", (x, 15, z), [Caixa(-0.5, 0, -0.5, 1, 6 + (i % 3) * 2, 1, fio_luz)]))
    anim = """
        ModelPart sino = root.getChild("sino");
        float pulso = Mth.sin(ageInTicks * 0.15F);
        sino.xScale = 1.0F + pulso * 0.08F;
        sino.zScale = 1.0F + pulso * 0.08F;
        sino.yScale = 1.0F - pulso * 0.08F;
        root.getChild("nucleo").yRot = ageInTicks * 0.05F;
        for (int i = 0; i < 8; i++) {
            ModelPart fio = root.getChild("fio" + i);
            fio.xRot += Mth.sin(ageInTicks * 0.1F + i) * 0.22F;
            fio.zRot += Mth.cos(ageInTicks * 0.09F + i * 1.3F) * 0.22F;
        }"""
    return Modelo("agua_viva_candeia", "CandeiaModel", "AguaVivaCandeia", partes, anim, translucido=True)


def nau():
    casca = carapaca_nau
    partes = [
        Parte("corpo", (0, 12, -10), [Caixa(-14, -6, -10, 28, 12, 16, casca), Caixa(-10, -10, -8, 20, 4, 12, casca)]),
        Parte("olho_d", (-6, -10, -7), [Caixa(-1, -8, -1, 2, 8, 2, casca),
                                         Caixa(-2, -12, -2, 4, 4, 4, olho((255, 176, 40)))], pai="corpo",
              rot=(0.25, 0, -0.2)),
        Parte("olho_e", (6, -10, -7), [Caixa(-1, -8, -1, 2, 8, 2, casca),
                                        Caixa(-2, -12, -2, 4, 4, 4, olho((255, 176, 40)))], pai="corpo",
              rot=(0.25, 0, 0.2)),
        Parte("garra_d", (-14, 13, -14), [Caixa(-8, -4, -10, 8, 8, 12, casca), Caixa(-13, -7, -24, 14, 12, 14, casca),
                                           Caixa(-12, -7, -34, 12, 5, 10, ponta_garra)], rot=(0.1, 0.3, 0)),
        Parte("pinca_d", (-6, 2, -24), [Caixa(-6, 0, -9, 11, 3, 10, ponta_garra)], pai="garra_d", rot=(0.15, 0, 0)),
        Parte("garra_e", (14, 13, -14), [Caixa(0, -3, -9, 7, 7, 11, casca), Caixa(-1, -5, -19, 11, 9, 11, casca),
                                          Caixa(0, -5, -27, 9, 4, 8, ponta_garra)], rot=(0.1, -0.3, 0)),
        Parte("pinca_e", (4, 2, -19), [Caixa(-4, 0, -7, 8, 2, 8, ponta_garra)], pai="garra_e", rot=(0.15, 0, 0)),
        Parte("navio", (0, 14, 2), [Caixa(-15, -14, -4, 30, 14, 36, casco_navio),
                                    Caixa(-11, 0, 0, 22, 6, 28, casco_navio)], rot=(0.08, 0, 0)),
        Parte("popa", (0, -14, 22), [Caixa(-13, -11, -6, 26, 11, 16, janelas),
                                     Caixa(-14, -13, -7, 28, 2, 18, tabuas((156, 118, 76)))], pai="navio"),
        Parte("proa", (0, -14, -4), [Caixa(-12, -4, -4, 24, 6, 6, casco_navio),
                                     Caixa(-1, -3, -16, 2, 2, 12, tabuas((86, 58, 38)))], pai="navio",
              rot=(-0.12, 0, 0)),
        Parte("mastro_a", (0, -14, 3), [Caixa(-1, -36, -1, 2, 36, 2, tabuas((86, 58, 38))),
                                        Caixa(-14, -32, -2, 28, 2, 2, tabuas((86, 58, 38)))], pai="navio",
              rot=(-0.06, 0, 0.03)),
        Parte("vela_a", (0, -30, -2), [Caixa(-12, 0, -1, 24, 20, 1, vela)], pai="mastro_a"),
        Parte("mastro_b", (0, -14, 14), [Caixa(-1, -44, -1, 2, 44, 2, tabuas((86, 58, 38))),
                                         Caixa(-16, -40, -2, 32, 2, 2, tabuas((86, 58, 38)))], pai="navio",
              rot=(-0.14, 0, -0.04)),
        Parte("vela_b", (0, -38, -2), [Caixa(-14, 0, -1, 28, 22, 1, vela)], pai="mastro_b"),
        Parte("bandeira", (0, -44, 0), [Caixa(0, -6, 0, 1, 7, 12, bandeira)], pai="mastro_b"),
        Parte("abdomen", (0, 12, -2), [Caixa(-10, -7, 0, 20, 13, 16, ventre_mole),
                                       Caixa(-7, -4, 16, 14, 10, 9, ventre_mole),
                                       Caixa(-4, 0, 25, 8, 7, 7, ventre_mole)], rot=(-0.15, 0, 0)),
    ]
    for lado, s in (("d", -1), ("e", 1)):
        for i, z in enumerate((-4, 4)):
            partes.append(Parte(f"canhao_{lado}{i}", (s * 15, -6, 4 + z * 2),
                                [Caixa(-4 if s < 0 else 0, -2, -2, 4, 4, 4, ferro)], pai="navio"))
        for i, z in enumerate((-12, -2, 8)):
            x = s * 12
            ry = (0.5, 0.0, -0.5)[i] * -s
            caixas = [Caixa(-10 if s < 0 else 0, -2, -2, 10, 4, 4, casca),
                      Caixa(-12 if s < 0 else 9, -2, -1.5, 3, 16, 3, casca)]
            partes.append(Parte(f"perna_{lado}{i}", (x, 12, z), caixas, rot=(0, ry, -0.12 * -s)))
    anim = """
        int estado = entity.estado();
        float t = ageInTicks - entity.inicioEstado;
        boolean semAbrigo = entity.fase() >= 3 && estado != NauErrante.ABANDONANDO;
        root.getChild("navio").visible = !semAbrigo;
        root.getChild("abdomen").visible = entity.fase() >= 3;

        ModelPart corpo = root.getChild("corpo");
        ModelPart garraD = root.getChild("garra_d");
        ModelPart garraE = root.getChild("garra_e");
        ModelPart navio = root.getChild("navio");
        float respira = Mth.sin(ageInTicks * 0.06F);
        corpo.y += respira * 0.4F;
        garraD.y += respira * 0.6F;
        garraE.y += Mth.sin(ageInTicks * 0.06F + 1.5F) * 0.6F;
        corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.05F) * 0.14F;
        corpo.getChild("olho_e").zRot -= Mth.cos(ageInTicks * 0.045F) * 0.14F;
        float abre = Math.max(0.0F, Mth.sin(ageInTicks * 0.09F)) * 0.3F;
        garraD.getChild("pinca_d").xRot += abre;
        garraE.getChild("pinca_e").xRot += abre;

        for (int i = 0; i < 3; i++) {
            float fase = limbSwing * 0.9F + i * 2.1F;
            float passo = Mth.cos(fase) * 0.4F * limbSwingAmount;
            float sobe = Math.max(0.0F, Mth.sin(fase)) * 0.3F * limbSwingAmount;
            ModelPart d = root.getChild("perna_d" + i);
            ModelPart e = root.getChild("perna_e" + i);
            d.yRot += passo;
            e.yRot += passo;
            d.zRot += sobe;
            e.zRot -= sobe;
        }
        navio.zRot += Mth.sin(limbSwing * 0.45F) * 0.07F * limbSwingAmount;
        navio.getChild("mastro_a").getChild("vela_a").xRot += 0.06F + Mth.sin(ageInTicks * 0.08F) * 0.07F;
        navio.getChild("mastro_b").getChild("vela_b").xRot += 0.06F + Mth.sin(ageInTicks * 0.07F + 1.0F) * 0.07F;
        navio.getChild("mastro_b").getChild("bandeira").yRot += Mth.sin(ageInTicks * 0.2F) * 0.3F;

        float bote = Mth.sin(attackTime * (float) Math.PI);
        garraD.xRot -= bote * 1.0F;
        garraD.yRot -= bote * 0.5F;

        switch (estado) {
            case NauErrante.CANHAO -> {
                float coice = Math.max(0.0F, Mth.sin(t * 1.1F)) * 1.5F;
                for (int i = 0; i < 2; i++) {
                    navio.getChild("canhao_d" + i).x += coice;
                    navio.getChild("canhao_e" + i).x -= coice;
                }
                garraD.xRot -= 0.35F;
                garraE.xRot -= 0.35F;
            }
            case NauErrante.ANCORA -> {
                float estica = Mth.clamp(t / 30.0F, 0.0F, 1.0F);
                garraE.xRot -= 0.9F * estica;
                garraE.z -= 6.0F * estica;
                garraE.getChild("pinca_e").xRot += 0.7F * estica;
            }
            case NauErrante.MARE -> {
                float ergue = t < 20.0F ? t / 20.0F : Math.max(0.0F, 1.0F - (t - 20.0F) / 4.0F);
                garraD.xRot -= 1.3F * ergue;
                garraE.xRot -= 1.3F * ergue;
            }
            case NauErrante.INVESTIDA -> {
                float baixa = Mth.clamp(t / 20.0F, 0.0F, 1.0F);
                corpo.xRot += 0.25F * baixa;
                garraD.yRot -= 0.45F * baixa;
                garraE.yRot += 0.45F * baixa;
                if (t < 24.0F) {
                    navio.x += Mth.sin(ageInTicks * 2.3F) * 0.6F;
                }
            }
            case NauErrante.ATORDOADA -> {
                garraD.xRot += 0.45F;
                garraE.xRot += 0.45F;
                corpo.zRot += Mth.sin(ageInTicks * 0.3F) * 0.1F;
                corpo.getChild("olho_d").zRot += Mth.sin(ageInTicks * 0.5F) * 0.5F;
                corpo.getChild("olho_e").zRot += Mth.cos(ageInTicks * 0.5F) * 0.5F;
            }
            case NauErrante.ABANDONANDO, NauErrante.EMERGINDO -> {
                navio.x += Mth.sin(ageInTicks * 1.9F) * 0.9F;
                garraD.xRot -= 0.7F;
                garraE.xRot -= 0.7F;
            }
            default -> {
            }
        }"""
    return Modelo("nau_errante", "NauErranteModel", "NauErrante", partes, anim)


def bote():
    madeira = tabuas((168, 122, 74))
    mastro = tabuas((96, 66, 42))
    partes = [
        Parte("casco", (0, 24, 0), [Caixa(-8, -4, -11, 16, 4, 22, casco_navio), Caixa(-9, -9, -12, 2, 5, 24, casco_navio),
                                    Caixa(7, -9, -12, 2, 5, 24, casco_navio), Caixa(-7, -9, 10, 14, 5, 2, casco_navio),
                                    Caixa(-7, -9, -12, 14, 5, 2, casco_navio), Caixa(-5, -8, -17, 10, 4, 5, casco_navio),
                                    Caixa(-1, -10, -24, 2, 2, 8, madeira), Caixa(-7, -5, 3, 14, 1, 4, madeira)]),
        Parte("mastro", (0, 20, -5), [Caixa(-1, -30, -1, 2, 30, 2, mastro), Caixa(-10, -27, -2, 20, 1, 1, mastro)]),
        Parte("vela", (0, -26, -2), [Caixa(-9, 0, -1, 18, 15, 1, vela)], pai="mastro"),
        Parte("flamula", (0, -30, 0), [Caixa(0, -3, 0, 1, 4, 8, bandeira)], pai="mastro"),
        Parte("canhao", (0, 14, -11), [Caixa(-2, -2, -5, 4, 4, 7, ferro)]),
    ]
    anim = """
        root.getChild("mastro").getChild("vela").xRot += 0.08F + Mth.sin(ageInTicks * 0.1F) * 0.06F;
        root.getChild("mastro").getChild("flamula").yRot += Mth.sin(ageInTicks * 0.3F) * 0.35F;
        root.getChild("casco").zRot += Mth.sin(ageInTicks * 0.05F) * 0.02F;"""
    return Modelo("bote_voador", "BoteModel", "BoteVoador", partes, anim)


def cadaver():
    partes = [
        Parte("corpo", (0, 24, 0), [Caixa(-4, -6, -15, 8, 6, 7, linho), Caixa(-6, -5, -8, 12, 5, 11, linho),
                                    Caixa(-4.5, -4, 3, 4, 4, 13, linho), Caixa(0.5, -4, 3, 4, 4, 13, linho),
                                    Caixa(-6.5, -5.5, -4, 13, 6, 1, corda), Caixa(-5, -4.5, 9, 10, 5, 1, corda)]),
    ]
    return Modelo("cadaver", "CadaverModel", "Cadaver", partes, "")


MODELOS = [caranguejo, polvo, cupim, candeia, nau, bote, cadaver]


# ------------------------------------------------------------------ saidas
def num(v):
    return f"{float(v):g}F" if float(v) != int(float(v)) else f"{int(v)}.0F"


def textura(m):
    img = Image.new("RGBA", (m.largura, m.altura), (0, 0, 0, 0))
    rng = random.Random(m.nome)
    for p in m.partes:
        for c in p.caixas:
            for face, r in faces(c).items():
                r = tuple(int(v) for v in r)
                if r[2] > 0 and r[3] > 0:
                    c.mat(img, face, r, rng)
    return img


def java(m):
    linhas = []
    nomes = {}
    for p in m.partes:
        var = "p_" + p.nome
        nomes[p.nome] = var
        pai = nomes[p.pai] if p.pai else "raiz"
        caixas = "CubeListBuilder.create()"
        for c in p.caixas:
            caixas += (f"\n                        .texOffs({c.u}, {c.v}).addBox({num(c.x)}, {num(c.y)}, {num(c.z)}, "
                       f"{num(c.w)}, {num(c.h)}, {num(c.d)})")
        px, py, pz = p.pivo
        if any(p.rot):
            pose = (f"PartPose.offsetAndRotation({num(px)}, {num(py)}, {num(pz)}, "
                    f"{num(p.rot[0])}, {num(p.rot[1])}, {num(p.rot[2])})")
        else:
            pose = f"PartPose.offset({num(px)}, {num(py)}, {num(pz)})"
        atrib = f"PartDefinition {var} = " if any(q.pai == p.nome for q in m.partes) else ""
        linhas.append(f'        {atrib}{pai}.addOrReplaceChild("{p.nome}", {caixas},\n                {pose});')

    imports = {
        "com.reinoguri.vulnolom.Vulnolom",
        f"com.reinoguri.vulnolom.entity.{m.entidade}",
        "net.minecraft.client.model.HierarchicalModel",
        "net.minecraft.client.model.geom.ModelLayerLocation",
        "net.minecraft.client.model.geom.ModelPart",
        "net.minecraft.client.model.geom.PartPose",
        "net.minecraft.client.model.geom.builders.CubeListBuilder",
        "net.minecraft.client.model.geom.builders.LayerDefinition",
        "net.minecraft.client.model.geom.builders.MeshDefinition",
        "net.minecraft.client.model.geom.builders.PartDefinition",
    }
    if "Mth." in m.anim:
        imports.add("net.minecraft.util.Mth")
    construtor = "        this.root = root;\n"
    if m.translucido:
        imports.add("net.minecraft.client.renderer.RenderType")
        construtor = "        super(RenderType::entityTranslucent);\n" + construtor
    txt = "package com.reinoguri.vulnolom.client.model;\n\n"
    txt += "".join(f"import {i};\n" for i in sorted(imports))
    txt += f"""
/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class {m.classe} extends HierarchicalModel<{m.entidade}> {{
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Vulnolom.id("{m.nome}"), "main");
    private final ModelPart root;

    public {m.classe}(ModelPart root) {{
{construtor}    }}

    public static LayerDefinition criarCamada() {{
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
{chr(10).join(linhas)}
        return LayerDefinition.create(malha, {m.largura}, {m.altura});
    }}

    @Override
    public ModelPart root() {{
        return root;
    }}

    @Override
    public void setupAnim({m.entidade} entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {{
        root.getAllParts().forEach(ModelPart::resetPose);{m.anim}
    }}
}}
"""
    return txt


# ------------------------------------------------------------------ previa (rasterizador simples)
def previa(m, tex, tam=420, giro=35.0, inclina=18.0, ocultar=()):
    import numpy as np

    t = np.array(tex)
    por_nome = {p.nome: p for p in m.partes}

    def rot(ax, ay, az):
        cx, sx, cy, sy, cz, sz = math.cos(ax), math.sin(ax), math.cos(ay), math.sin(ay), math.cos(az), math.sin(az)
        rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
        ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
        rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
        return rz @ ry @ rx

    def escondida(p):
        while p:
            if p.nome in ocultar:
                return True
            p = por_nome.get(p.pai)
        return False

    quads = []
    for p in m.partes:
        if escondida(p):
            continue
        cadeia = []
        q = p
        while q:
            cadeia.append(q)
            q = por_nome.get(q.pai)
        for c in p.caixas:
            x0, y0, z0, x1, y1, z1 = c.x, c.y, c.z, c.x + c.w, c.y + c.h, c.z + c.d
            # cantos na ordem: (u0,v0), (u1,v0), (u0,v1)
            cantos = {
                "frente": [(x0, y0, z0), (x1, y0, z0), (x0, y1, z0)],
                "costas": [(x1, y0, z1), (x0, y0, z1), (x1, y1, z1)],
                "oeste": [(x0, y0, z1), (x0, y0, z0), (x0, y1, z1)],
                "leste": [(x1, y0, z0), (x1, y0, z1), (x1, y1, z0)],
                "topo": [(x0, y0, z1), (x1, y0, z1), (x0, y0, z0)],
                "base": [(x0, y1, z0), (x1, y1, z0), (x0, y1, z1)],
            }
            for face, r in faces(c).items():
                pts = [np.array(v, float) for v in cantos[face]]
                for parte in cadeia:
                    mat = rot(*parte.rot)
                    pts = [mat @ v + np.array(parte.pivo, float) for v in pts]
                pts = [np.array([v[0], 24 - v[1], v[2]]) for v in pts]  # mundo: y para cima, frente em -z
                quads.append((pts, r, {"topo": 1.0, "frente": 0.92, "oeste": 0.75, "leste": 0.82,
                                       "costas": 0.7, "base": 0.55}[face]))

    g, inc = math.radians(giro), math.radians(inclina)
    ry = np.array([[math.cos(g), 0, math.sin(g)], [0, 1, 0], [-math.sin(g), 0, math.cos(g)]])
    rx = np.array([[1, 0, 0], [0, math.cos(inc), -math.sin(inc)], [0, math.sin(inc), math.cos(inc)]])

    def cam(v):
        w = ry @ v
        # camera em -z olhando para +z; inclinada para baixo
        y = w[1] * math.cos(inc) + w[2] * math.sin(inc)
        z = w[2] * math.cos(inc) - w[1] * math.sin(inc)
        return np.array([w[0], y, z])

    proj = [([cam(v) for v in pts], r, k) for pts, r, k in quads]
    todos = np.array([v for pts, _, _ in proj for v in (pts + [pts[1] + pts[2] - pts[0]])])
    mn, mx = todos.min(0), todos.max(0)
    escala = (tam - 30) / max(mx[0] - mn[0], mx[1] - mn[1])
    centro = (mn + mx) / 2
    saida = np.zeros((tam, tam, 4), np.uint8)
    saida[:] = (36, 44, 58, 255)
    zbuf = np.full((tam, tam), 1e9)

    def tela(v):
        return np.array([tam / 2 + (v[0] - centro[0]) * escala, tam / 2 - (v[1] - centro[1]) * escala])

    for pts, r, k in proj:
        a, b, c = (tela(v) for v in pts)
        e1, e2 = b - a, c - a
        det = e1[0] * e2[1] - e1[1] * e2[0]
        if abs(det) < 1e-6:
            continue
        d = b + c - a
        xs = [a[0], b[0], c[0], d[0]]
        ys = [a[1], b[1], c[1], d[1]]
        bx0, bx1 = max(0, int(min(xs))), min(tam - 1, int(max(xs)) + 1)
        by0, by1 = max(0, int(min(ys))), min(tam - 1, int(max(ys)) + 1)
        if bx1 <= bx0 or by1 <= by0:
            continue
        gx, gy = np.meshgrid(np.arange(bx0, bx1 + 1) + 0.5, np.arange(by0, by1 + 1) + 0.5)
        dx, dy = gx - a[0], gy - a[1]
        s = (dx * e2[1] - dy * e2[0]) / det
        q = (e1[0] * dy - e1[1] * dx) / det
        dentro = (s >= 0) & (s <= 1) & (q >= 0) & (q <= 1)
        prof = pts[0][2] + s * (pts[1][2] - pts[0][2]) + q * (pts[2][2] - pts[0][2])
        rx0, ry0, rw, rh = (int(v) for v in r)
        if rw <= 0 or rh <= 0:
            continue
        tu = np.clip((rx0 + s * rw).astype(int), rx0, rx0 + rw - 1)
        tv = np.clip((ry0 + q * rh).astype(int), ry0, ry0 + rh - 1)
        cor = t[np.clip(tv, 0, t.shape[0] - 1), np.clip(tu, 0, t.shape[1] - 1)]
        sl = (slice(by0, by1 + 1), slice(bx0, bx1 + 1))
        vis = dentro & (cor[..., 3] > 20) & (prof < zbuf[sl])
        alfa = cor[..., 3:4] / 255.0
        novo = (cor[..., :3] * k * alfa + saida[sl][..., :3] * (1 - alfa)).astype(np.uint8)
        saida[sl][..., :3] = np.where(vis[..., None], novo, saida[sl][..., :3])
        zbuf[sl] = np.where(vis, prof, zbuf[sl])
    return Image.fromarray(saida)


def main():
    JAVA.mkdir(parents=True, exist_ok=True)
    TEX.mkdir(parents=True, exist_ok=True)
    pasta = Path(sys.argv[sys.argv.index("--previa") + 1]) if "--previa" in sys.argv else None
    quadros = []
    for fabrica in MODELOS:
        m = fabrica()
        m.empacotar()
        img = textura(m)
        img.save(TEX / f"{m.nome}.png")
        (JAVA / f"{m.classe}.java").write_text(java(m), encoding="utf-8")
        print(f"{m.nome}: textura {m.largura}x{m.altura}, {sum(len(p.caixas) for p in m.partes)} caixas")
        if pasta:
            ocultar = {"caranguejo_inquilino": ("casco_bau", "casco_vaso"), "nau_errante": ("abdomen",)}.get(m.nome, ())
            quadros.append((m.nome, previa(m, img, ocultar=ocultar)))
    if pasta:
        pasta.mkdir(parents=True, exist_ok=True)
        cols = 4
        folha = Image.new("RGBA", (cols * 420, ((len(quadros) + cols - 1) // cols) * 440), (24, 28, 38, 255))
        d = ImageDraw.Draw(folha)
        for i, (nome, q) in enumerate(quadros):
            x, y = (i % cols) * 420, (i // cols) * 440
            folha.paste(q, (x, y + 20))
            d.text((x + 8, y + 5), nome, fill=(255, 255, 255, 255))
        folha.save(pasta / "mobs.png")


if __name__ == "__main__":
    main()
