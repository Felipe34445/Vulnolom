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
JAVA = RAIZ / "src/main/java/com/reinoguri/livida/client/model"
TEX = RAIZ / "src/main/resources/assets/livida/textures/entity"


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




# ------------------------------------------------------------------ materiais da mata (tudo cinza, menos ambar e seiva)
CASCA = (196, 192, 184)
CASCA_SOMBRA = (128, 124, 120)
RAIZ_COR = (112, 108, 106)
OSSO = (232, 228, 214)
ESCURO = (30, 26, 30)
AMBAR = (244, 160, 46)
SEIVA = (168, 20, 34)


def casca(base=CASCA, veio=CASCA_SOMBRA):
    """Casca palida com veios verticais irregulares."""
    def p(img, face, r, rng):
        lisa(base, 0.07)(img, face, r, rng)
        if face in ("topo", "base"):
            pontos(img, r, tom(veio, 1), r[2] * r[3] // 6, rng)
            return
        x = rng.randrange(1, 4)
        while x < r[2]:
            y = 0
            desvio = 0
            while y < r[3]:
                if rng.random() < 0.25:
                    desvio += rng.choice((-1, 1))
                xx = max(0, min(r[2] - 1, x + desvio))
                if rng.random() < 0.85:
                    img.putpixel((r[0] + xx, r[1] + y), tom(veio, 1 + rng.uniform(-.1, .1)))
                y += 1
            x += rng.randrange(3, 6)
    return p


def mascara(img, face, r, rng):
    lisa(OSSO, 0.04, False)(img, face, r, rng)
    if face != "frente":
        return
    w, h = r[2], r[3]
    for ox in (w // 4 - 1, 3 * w // 4 - 1):
        for x in range(3):
            for y in range(3):
                img.putpixel((r[0] + ox + x, r[1] + h // 3 + y), tom(ESCURO, 1))
        for y in range(h // 3 + 3, h - 1):  # lagrimas de seiva
            if rng.random() < 0.85:
                img.putpixel((r[0] + ox + 1, r[1] + y), tom(SEIVA, 1 - (y / h) * 0.3))
    for x in range(w // 3, w - w // 3):
        img.putpixel((r[0] + x, r[1] + h - 3), tom(ESCURO, 1))
    linha_v(img, r, w // 2, tom(CASCA_SOMBRA, 1))


def brasa(cor, claro):
    """Superficie que emite luz (vai tambem para a camada de brilho)."""
    def p(img, face, r, rng):
        for y in range(r[3]):
            for x in range(r[2]):
                dx = abs(x - (r[2] - 1) / 2) / max(1, r[2] / 2)
                dy = abs(y - (r[3] - 1) / 2) / max(1, r[3] / 2)
                t = min(1.0, (dx * dx + dy * dy) ** 0.5)
                base = tuple(int(claro[i] * (1 - t) + cor[i] * t) for i in range(3))
                img.putpixel((r[0] + x, r[1] + y), tom(base, 1 + rng.uniform(-.08, .08)))
    return p


def coracao_mat(img, face, r, rng):
    brasa(SEIVA, (255, 96, 80))(img, face, r, rng)
    for _ in range(max(2, r[2] // 2)):
        x, y = rng.randrange(r[2]), rng.randrange(r[3])
        for _ in range(4):
            img.putpixel((r[0] + x, r[1] + y), tom((70, 6, 14), 1))
            x = max(0, min(r[2] - 1, x + rng.choice((-1, 0, 1))))
            y = min(r[3] - 1, y + 1)


def lanterna_mat(img, face, r, rng):
    brasa((214, 112, 20), (255, 224, 130))(img, face, r, rng)
    borda(img, r, tom((86, 62, 40), 1))


def folhagem(img, face, r, rng):
    for y in range(r[3]):
        for x in range(r[2]):
            if rng.random() < 0.14 or (y > r[3] - 3 and face not in ("topo", "base") and rng.random() < 0.5):
                continue
            img.putpixel((r[0] + x, r[1] + y), tom((214, 214, 208), rng.uniform(.72, 1.08)))


def asa(olho_x):
    def p(img, face, r, rng):
        if face not in ("topo", "base"):
            lisa((150, 146, 150), 0.1, False)(img, face, r, rng)
            return
        w, h = r[2], r[3]
        for y in range(h):
            for x in range(w):
                d = x / max(1, w - 1)
                ponta = d if olho_x < 0.5 else 1 - d
                base = 226 - int(ponta * 70)
                if rng.random() < 0.07:
                    continue
                img.putpixel((r[0] + x, r[1] + y), (base, base - 3, base + 2, 255))
        cx, cy = int(w * olho_x), h // 2
        for y in range(-2, 3):
            for x in range(-2, 3):
                if 0 <= cx + x < w and 0 <= cy + y < h and abs(x) + abs(y) <= 3:
                    cor = ESCURO if abs(x) + abs(y) <= 1 else (108, 100, 112)
                    img.putpixel((r[0] + cx + x, r[1] + cy + y), tom(cor, 1))
        if 0 <= cx - 1 < w:
            img.putpixel((r[0] + cx - 1, r[1] + max(0, cy - 1)), tom(OSSO, 1))
    return p


def penugem(img, face, r, rng):
    lisa((206, 202, 204), 0.14, False)(img, face, r, rng)
    if face not in ("frente", "costas"):
        for y in range(2, r[3], 3):
            linha_h(img, r, y, tom((110, 102, 116), 1))
    pontos(img, r, tom((244, 242, 240), 1), r[2] * r[3] // 7, rng)


def rosto_traca(img, face, r, rng):
    penugem(img, face, r, rng)
    if face == "frente":
        for ox in (0, r[2] - 2):
            for x in range(2):
                for y in range(2):
                    img.putpixel((r[0] + ox + x, r[1] + 1 + y), tom(ESCURO, 1))


def pelo(img, face, r, rng):
    base = (188, 184, 180) if face != "base" else (222, 219, 212)
    lisa(base, 0.08)(img, face, r, rng)
    if face == "topo":
        for x in range(r[2] // 2 - 1, r[2] // 2 + 1):
            linha_v(img, r, x, tom((120, 115, 116), 1))
    if face in ("oeste", "leste"):
        for _ in range(r[2] * r[3] // 22):
            img.putpixel((r[0] + rng.randrange(r[2]), r[1] + rng.randrange(max(1, r[3] // 2))), tom(OSSO, 1.04))


def focinho(img, face, r, rng):
    pelo(img, face, r, rng)
    if face == "frente":
        base_ruido(img, (r[0], r[1] + r[3] - 3, r[2], 3), (64, 56, 60), rng, .06)
    if face in ("oeste", "leste"):
        x = 2 if face == "leste" else r[2] - 3
        for dx in range(2):
            img.putpixel((r[0] + max(0, min(r[2] - 1, x + dx)), r[1] + 1), tom(ESCURO, 1))


def toco(img, face, r, rng):
    if face in ("topo", "base"):
        lisa((168, 160, 148), 0.06)(img, face, r, rng)
        for k in range(1, min(r[2], r[3]) // 2, 2):
            borda(img, (r[0] + k, r[1] + k, r[2] - 2 * k, r[3] - 2 * k), tom((120, 110, 102), 1))
    else:
        casca((170, 165, 156), (104, 98, 94))(img, face, r, rng)


# ------------------------------------------------------------------ criaturas
def traca():
    partes = [
        Parte("corpo", (0, 18.5, 0), [Caixa(-2, -2, -3, 4, 4, 9, penugem)]),
        Parte("cabeca", (0, 18, -3), [Caixa(-2.5, -2.5, -3, 5, 5, 3, rosto_traca)]),
        Parte("antena_d", (-1.5, -2, -2), [Caixa(-0.5, -6, -0.5, 1, 6, 1, lisa((120, 112, 124)))], "cabeca",
              (0.5, 0.0, -0.5)),
        Parte("antena_e", (1.5, -2, -2), [Caixa(-0.5, -6, -0.5, 1, 6, 1, lisa((120, 112, 124)))], "cabeca",
              (0.5, 0.0, 0.5)),
        Parte("asa_d", (-2, 17, -1), [Caixa(-12, 0, -5, 12, 1, 8, asa(0.35))]),
        Parte("asa_e", (2, 17, -1), [Caixa(0, 0, -5, 12, 1, 8, asa(0.65))]),
        Parte("asa_td", (-2, 17.6, 2), [Caixa(-9, 0, -1, 9, 1, 7, asa(0.4))], rot=(0.0, 0.25, 0.0)),
        Parte("asa_te", (2, 17.6, 2), [Caixa(0, 0, -1, 9, 1, 7, asa(0.6))], rot=(0.0, -0.25, 0.0)),
    ]
    for i, z in enumerate((-2, 0, 2)):
        for lado, x, rz in (("d", -1.5, 0.45), ("e", 1.5, -0.45)):
            partes.append(Parte(f"pata_{lado}{i}", (x, 20, z), [Caixa(-0.5, 0, -0.5, 1, 4, 1, lisa(ESCURO))],
                                rot=(0.0, 0.0, rz)))
    anim = """
        boolean grudada = entity.grudada();
        float bater = Mth.sin(ageInTicks * (grudada ? 0.45F : 1.5F)) * (grudada ? 0.35F : 0.85F);
        root.getChild("asa_d").zRot = bater;
        root.getChild("asa_e").zRot = -bater;
        root.getChild("asa_td").zRot = bater * 0.7F;
        root.getChild("asa_te").zRot = -bater * 0.7F;
        ModelPart cabeca = root.getChild("cabeca");
        cabeca.getChild("antena_d").xRot += Mth.sin(ageInTicks * 0.2F) * 0.2F;
        cabeca.getChild("antena_e").xRot += Mth.cos(ageInTicks * 0.23F) * 0.2F;"""
    return Modelo("traca_palida", "TracaModel", "TracaPalida", partes, anim)


def oco():
    dente = lisa(OSSO, 0.05, False)
    raiz = casca(RAIZ_COR, (70, 66, 66))
    partes = [
        Parte("casco", (0, 24, 0), [
            Caixa(-10, -17, -10, 20, 17, 3, toco), Caixa(-10, -17, 7, 20, 17, 3, toco),
            Caixa(-10, -17, -7, 3, 17, 14, toco), Caixa(7, -17, -7, 3, 17, 14, toco),
            Caixa(-7, -2, -7, 14, 2, 14, lisa((70, 30, 40)))]),
        Parte("tampa", (0, 7, 10), [Caixa(-10.5, -5, -20.5, 21, 5, 21, toco)]),
        Parte("galho", (4, -5, -6), [Caixa(-0.5, -6, -0.5, 1, 6, 1, raiz), Caixa(-3, -10, -3, 6, 4, 6, folhagem)],
              "tampa", (0.0, 0.0, 0.35)),
        Parte("olho_d", (-5, -2.5, -20.6), [Caixa(-1.5, -1, -0.5, 3, 2, 1, brasa(SEIVA, (255, 120, 90)), brilho=True)],
              "tampa"),
        Parte("olho_e", (5, -2.5, -20.6), [Caixa(-1.5, -1, -0.5, 3, 2, 1, brasa(SEIVA, (255, 120, 90)), brilho=True)],
              "tampa"),
    ]
    dentes = [Caixa(x, -20, -9.5, 2, 3, 1, dente) for x in (-8, -4, 0, 4)]
    dentes += [Caixa(x, -20, 8, 2, 3, 1, dente) for x in (-6, -2, 2, 6)]
    partes.append(Parte("dentes_baixo", (0, 24, 0), dentes))
    partes.append(Parte("dentes_cima", (0, 0, 0),
                        [Caixa(x, 0, -19.5, 2, 3, 1, dente) for x in (-6, -2, 2, 6)], "tampa"))
    for nome, x, z, giro in (("raiz_fd", -8, -8, 0.8), ("raiz_fe", 8, -8, -0.8),
                             ("raiz_td", -8, 8, 2.35), ("raiz_te", 8, 8, -2.35)):
        partes.append(Parte(nome, (x, 21, z), [Caixa(-2, -1, -9, 4, 4, 9, raiz)], rot=(0.0, giro, 0.0)))
    anim = """
        ModelPart tampa = root.getChild("tampa");
        boolean acordado = entity.acordado();
        tampa.getChild("olho_d").visible = acordado;
        tampa.getChild("olho_e").visible = acordado;
        if (entity.isVehicle()) {
            tampa.xRot = -0.12F - Math.abs(Mth.sin(ageInTicks * 0.45F)) * 0.18F;
            root.getChild("casco").zRot = Mth.sin(ageInTicks * 0.9F) * 0.03F;
        } else if (acordado) {
            tampa.xRot = -0.5F - Mth.sin(ageInTicks * 0.2F) * 0.1F - Mth.sin(attackTime * (float) Math.PI) * 0.6F;
        }
        String[] raizes = {"raiz_fd", "raiz_fe", "raiz_td", "raiz_te"};
        for (int i = 0; i < raizes.length; i++) {
            root.getChild(raizes[i]).yRot += Mth.cos(limbSwing * 1.2F + i * 1.7F) * 0.5F * limbSwingAmount;
        }"""
    return Modelo("oco", "OcoModel", "Oco", partes, anim)


def cervo():
    galho = casca((206, 198, 184), (150, 140, 128))
    perna = lisa((160, 156, 154))
    casco_mat = lisa((60, 54, 58))
    partes = [
        Parte("corpo", (0, 9, 0), [Caixa(-5, -4, -9, 10, 9, 18, pelo)]),
        Parte("pescoco", (0, 8, -7), [Caixa(-2.5, -10, -3, 5, 11, 5, pelo)], rot=(0.35, 0.0, 0.0)),
        Parte("cabeca", (0, -10, -0.5), [Caixa(-3, -4, -6, 6, 6, 8, focinho), Caixa(-2, -1, -9, 4, 3, 3, focinho)],
              "pescoco", (-0.35, 0.0, 0.0)),
        Parte("orelha_d", (-3, -3, 0), [Caixa(-3, -1, -0.5, 3, 2, 1, pelo)], "cabeca", (0.0, 0.0, 0.4)),
        Parte("orelha_e", (3, -3, 0), [Caixa(0, -1, -0.5, 3, 2, 1, pelo)], "cabeca", (0.0, 0.0, -0.4)),
        Parte("cauda", (0, 6, 9), [Caixa(-1.5, 0, -0.5, 3, 5, 2, pelo)], rot=(0.6, 0.0, 0.0)),
    ]
    for lado, s in (("d", -1), ("e", 1)):
        x = lambda v, w: v if s > 0 else -v - w
        partes += [
            Parte(f"galhada_{lado}", (2 * s, -4, 0), [
                Caixa(x(-0.7, 1.4), -12, -0.7, 1.4, 12, 1.4, galho),
                Caixa(x(0.5, 6), -6, -0.5, 6, 1, 1, galho),
                Caixa(x(0.5, 5), -11, -0.5, 5, 1, 1, galho),
                Caixa(x(-0.5, 1), -11.5, -5, 1, 1, 5, galho)], "cabeca", (0.0, 0.0, 0.45 * s)),
            Parte(f"lampiao_{lado}", (5.5 * s, -5, 0), [
                Caixa(-0.25, 0, -0.25, 0.5, 2, 0.5, casco_mat),
                Caixa(-1.5, 2, -1.5, 3, 4, 3, lanterna_mat, brilho=True)], f"galhada_{lado}", (0.0, 0.0, -0.45 * s)),
        ]
    for nome, x, z in (("perna_fd", -3, -6), ("perna_fe", 3, -6), ("perna_td", -3, 6), ("perna_te", 3, 6)):
        partes.append(Parte(nome, (x, 13, z), [Caixa(-1.5, 0, -1.5, 3, 9, 3, perna),
                                                Caixa(-1.25, 9, -1.25, 2.5, 2, 2.5, casco_mat)]))
    anim = """
        ModelPart pescoco = root.getChild("pescoco");
        ModelPart cabeca = pescoco.getChild("cabeca");
        cabeca.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.7F;
        cabeca.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.5F;
        pescoco.xRot += Mth.sin(ageInTicks * 0.05F) * 0.04F + Mth.sin(attackTime * (float) Math.PI) * 0.9F;
        cabeca.getChild("galhada_d").getChild("lampiao_d").xRot += Mth.sin(ageInTicks * 0.09F) * 0.2F;
        cabeca.getChild("galhada_e").getChild("lampiao_e").xRot += Mth.cos(ageInTicks * 0.08F) * 0.2F;
        root.getChild("cauda").zRot = Mth.sin(ageInTicks * 0.15F) * 0.2F;
        float passo = Mth.cos(limbSwing * 0.9F) * 1.1F * limbSwingAmount;
        root.getChild("perna_fd").xRot = passo;
        root.getChild("perna_te").xRot = passo;
        root.getChild("perna_fe").xRot = -passo;
        root.getChild("perna_td").xRot = -passo;"""
    return Modelo("cervo_lanterneiro", "CervoModel", "CervoLanterneiro", partes, anim)


def mae_raiz():
    tronco = casca()
    escuro = casca((150, 145, 140), (92, 86, 86))
    raiz = casca(RAIZ_COR, (66, 60, 64))
    partes = [
        Parte("tudo", (0, 24, 0)),
        Parte("torso", (0, 0, 0), [Caixa(-9, -34, -7, 18, 34, 14, tronco), Caixa(-11, -30, -8, 3, 30, 5, escuro),
                                   Caixa(8, -28, 3, 3, 28, 5, escuro)], "tudo"),
        Parte("peito", (0, -34, 0), [Caixa(-12, -9, -8, 24, 9, 16, escuro)], "torso"),
        Parte("coracao", (0, -18, -7.5), [Caixa(-4, -5, -1.5, 8, 10, 2, coracao_mat, brilho=True)], "torso"),
        Parte("grade_d", (-4, -18, -9.5), [Caixa(-1, -7, 0, 2, 14, 1, raiz), Caixa(1, -3, 0, 3, 1.5, 1, raiz),
                                           Caixa(1, 2, 0, 3, 1.5, 1, raiz)], "torso"),
        Parte("grade_e", (4, -18, -9.5), [Caixa(-1, -7, 0, 2, 14, 1, raiz), Caixa(-4, -5.5, 0, 3, 1.5, 1, raiz),
                                          Caixa(-4, 4.5, 0, 3, 1.5, 1, raiz)], "torso"),
        Parte("face", (0, -9, -8), [Caixa(-6, -13, -2, 12, 13, 2, mascara)], "peito"),
        Parte("olho_d", (-3, -7.5, -2.3), [Caixa(-1, -1, -0.2, 2, 2, 0.5, brasa(SEIVA, (255, 130, 100)), brilho=True)],
              "face"),
        Parte("olho_e", (3, -7.5, -2.3), [Caixa(-1, -1, -0.2, 2, 2, 0.5, brasa(SEIVA, (255, 130, 100)), brilho=True)],
              "face"),
        Parte("copa", (0, -9, 1), [Caixa(-2, -14, -2, 4, 14, 4, escuro)], "peito"),
        Parte("copa_folhas", (0, -14, 0), [Caixa(-9, -7, -8, 18, 9, 16, folhagem)], "copa"),
    ]
    for lado, s in (("d", -1), ("e", 1)):
        x = lambda v, w: v if s > 0 else -v - w
        partes += [
            Parte(f"chifre_{lado}", (6 * s, -9, 0), [
                Caixa(-1.5, -18, -1.5, 3, 18, 3, escuro), Caixa(x(1, 9), -12, -1, 9, 2, 2, escuro),
                Caixa(x(6, 8), -20, -4, 8, 6, 8, folhagem)], "peito", (0.0, 0.0, 0.55 * s)),
            Parte(f"braco_{lado}", (11 * s, -4, 0), [Caixa(x(0, 11), -3, -3.5, 11, 6, 7, escuro)], "peito",
                  (0.0, 0.0, 0.25 * s)),
            Parte(f"antebraco_{lado}", (10 * s, 0, 0), [
                Caixa(-3.5, 0, -3.5, 7, 20, 7, tronco), Caixa(-4.5, 17, -4.5, 9, 6, 9, raiz)],
                  f"braco_{lado}", (0.0, 0.0, -0.25 * s)),
            Parte(f"garras_{lado}", (0, 22, 0), [
                Caixa(-4, 0, -4, 2, 9, 2, raiz), Caixa(-1, 0, -4.5, 2, 11, 2, raiz), Caixa(2, 0, -4, 2, 8, 2, raiz),
                Caixa(-1, 0, 2.5, 2, 9, 2, raiz)], f"antebraco_{lado}"),
        ]
    for i in range(6):
        giro = i * math.pi / 3 + 0.35
        partes.append(Parte(f"raiz{i}", (round(math.sin(giro) * -6, 1), -5, round(math.cos(giro) * -5, 1)), [
            Caixa(-3, -2, -13, 6, 6, 13, raiz), Caixa(-2, 1, -20, 4, 4, 8, raiz)], "tudo", (0.0, giro, 0.0)))
    anim = """
        ModelPart tudo = root.getChild("tudo");
        ModelPart torso = tudo.getChild("torso");
        ModelPart peito = torso.getChild("peito");
        ModelPart face = peito.getChild("face");
        ModelPart bd = peito.getChild("braco_d");
        ModelPart be = peito.getChild("braco_e");
        int estado = entity.estado();
        float t = ageInTicks - entity.inicioEstado;

        // respiracao, galhos e raizes
        float folego = Mth.sin(ageInTicks * 0.06F);
        peito.y += folego * 0.6F;
        bd.zRot += folego * 0.06F;
        be.zRot -= folego * 0.06F;
        peito.getChild("copa").zRot += Mth.sin(ageInTicks * 0.04F) * 0.05F;
        face.yRot += netHeadYaw * ((float) Math.PI / 180.0F) * 0.3F;
        face.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.2F;
        for (int i = 0; i < 6; i++) {
            ModelPart r = tudo.getChild("raiz" + i);
            float passo = Mth.cos(limbSwing * 0.8F + i * 2.1F) * limbSwingAmount;
            r.yRot += passo * 0.35F;
            r.y -= Math.max(0.0F, passo) * 5.0F;
        }
        torso.zRot += Mth.cos(limbSwing * 0.4F) * 0.08F * limbSwingAmount;

        // o coracao pulsa; sem os nos, a grade se abre
        float pulso = 1.0F + Math.max(0.0F, Mth.sin(ageInTicks * 0.3F)) * 0.12F;
        ModelPart coracao = torso.getChild("coracao");
        coracao.xScale = pulso;
        coracao.yScale = pulso;
        if (!entity.protegida()) {
            torso.getChild("grade_d").x -= 3.5F;
            torso.getChild("grade_e").x += 3.5F;
        }

        switch (estado) {
            case MaeRaiz.DESPERTANDO -> {
                float falta = Math.max(0.0F, 1.0F - ageInTicks / 100.0F);
                tudo.y += falta * 56.0F;
                bd.zRot += falta * 1.1F;
                be.zRot -= falta * 1.1F;
            }
            case MaeRaiz.CHICOTE -> {
                float ergue = t < 14.0F ? t / 14.0F : Math.max(0.0F, 1.0F - (t - 14.0F) / 4.0F);
                float desce = t >= 14.0F ? Math.max(0.0F, 1.0F - (t - 24.0F) / 14.0F) : 0.0F;
                bd.xRot += -2.6F * ergue - 0.9F * Math.min(1.0F, desce);
                be.xRot += -2.6F * ergue - 0.9F * Math.min(1.0F, desce);
                torso.xRot += 0.25F * Math.min(1.0F, desce) - 0.15F * ergue;
            }
            case MaeRaiz.ESPINHOS -> {
                float crava = Math.min(1.0F, t / 8.0F);
                torso.xRot += 0.3F * crava;
                bd.xRot -= 0.7F * crava;
                be.xRot -= 0.7F * crava;
                bd.zRot -= 0.4F * crava;
                be.zRot += 0.4F * crava;
            }
            case MaeRaiz.SEMENTES -> {
                bd.zRot += 1.5F;
                be.zRot -= 1.5F;
                peito.getChild("copa").zRot += Mth.sin(ageInTicks * 1.3F) * 0.14F;
                peito.getChild("chifre_d").zRot += Mth.sin(ageInTicks * 1.5F) * 0.1F;
                peito.getChild("chifre_e").zRot -= Mth.sin(ageInTicks * 1.5F) * 0.1F;
            }
            case MaeRaiz.SOPRO -> {
                float puxa = t < 20.0F ? t / 20.0F : 0.0F;
                torso.xRot += t < 20.0F ? -0.25F * puxa : 0.35F;
                face.y += t >= 20.0F ? 1.5F : 0.0F;
            }
            case MaeRaiz.FLORADA -> {
                float abre = Math.min(1.0F, t / 30.0F);
                bd.zRot += 2.0F * abre;
                be.zRot -= 2.0F * abre;
                torso.xRot -= 0.2F * abre;
                float cresce = 1.0F + abre * 0.7F + Mth.sin(ageInTicks * 0.8F) * 0.1F * abre;
                coracao.xScale = cresce;
                coracao.yScale = cresce;
            }
            default -> {
                bd.xRot -= Mth.sin(attackTime * (float) Math.PI) * 1.6F;
            }
        }"""
    return Modelo("mae_raiz", "MaeRaizModel", "MaeRaiz", partes, anim)


def raiz_brotante():
    raiz = casca(RAIZ_COR, (60, 56, 60))
    ponta = casca((196, 188, 180), SEIVA)
    partes = [
        Parte("espinho", (0, 24, 0), [Caixa(-4, -9, -4, 8, 9, 8, raiz)]),
        Parte("meio", (0, -9, 0), [Caixa(-2.5, -9, -2.5, 5, 9, 5, raiz), Caixa(-5, -5, -0.5, 3, 1, 1, ponta),
                                   Caixa(2, -8, -0.5, 3, 1, 1, ponta)], "espinho", (0.0, 0.3, 0.08)),
        Parte("ponta", (0, -9, 0), [Caixa(-1.5, -7, -1.5, 3, 7, 3, ponta), Caixa(-0.5, -11, -0.5, 1, 4, 1, ponta)],
              "meio", (0.0, 0.0, -0.18)),
    ]
    return Modelo("raiz_brotante", "RaizModel", "RaizBrotante", partes, "")


MODELOS = [traca, oco, cervo, mae_raiz, raiz_brotante]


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
        "com.reinoguri.livida.Livida",
        f"com.reinoguri.livida.entity.{m.entidade}",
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
    txt = "package com.reinoguri.livida.client.model;\n\n"
    txt += "".join(f"import {i};\n" for i in sorted(imports))
    txt += f"""
/** Gerado por tools/modelos.py: altere o script, nao este arquivo. */
public class {m.classe} extends HierarchicalModel<{m.entidade}> {{
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(Livida.id("{m.nome}"), "main");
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


def brilho(m, img):
    """Camada luminosa: so as caixas marcadas com brilho=True."""
    camada = Image.new("RGBA", img.size, (0, 0, 0, 0))
    tem = False
    for p in m.partes:
        for c in p.caixas:
            if not c.extra.get("brilho"):
                continue
            tem = True
            for r in faces(c).values():
                x, y, w, h = (int(v) for v in r)
                if w > 0 and h > 0:
                    camada.paste(img.crop((x, y, x + w, y + h)), (x, y))
    return camada if tem else None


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
        luz = brilho(m, img)
        if luz:
            luz.save(TEX / f"{m.nome}_brilho.png")
        codigo = java(m)
        if "MaeRaiz." in m.anim:
            pass  # mesma classe importada pelo tipo da entidade
        (JAVA / f"{m.classe}.java").write_text(codigo, encoding="utf-8")
        print(f"{m.nome}: textura {m.largura}x{m.altura}, {sum(len(p.caixas) for p in m.partes)} caixas")
        if pasta:
            quadros.append((m.nome, previa(m, img, giro=30.0)))
    if pasta:
        pasta.mkdir(parents=True, exist_ok=True)
        cols = 3
        folha = Image.new("RGBA", (cols * 420, ((len(quadros) + cols - 1) // cols) * 440), (24, 28, 38, 255))
        d = ImageDraw.Draw(folha)
        for i, (nome, q) in enumerate(quadros):
            x, y = (i % cols) * 420, (i // cols) * 440
            folha.paste(q, (x, y + 20))
            d.text((x + 8, y + 5), nome, fill=(255, 255, 255, 255))
        folha.save(pasta / "mobs.png")


if __name__ == "__main__":
    main()
