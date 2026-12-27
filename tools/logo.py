"""Gera o logo do mod (lista de mods) a partir do modelo do chefe. Rode depois de modelos.py."""
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import modelos

RAIZ = Path(__file__).resolve().parent.parent
TAM = 512


def fonte(tam):
    for caminho in ("/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf", "DejaVuSerif-Bold.ttf", "georgiab.ttf"):
        try:
            return ImageFont.truetype(caminho, tam)
        except OSError:
            pass
    return ImageFont.load_default()


def main():
    m = next(x for x in (f() for f in modelos.MODELOS) if x.nome == "nau_errante")
    m.empacotar()
    chefe = np.array(modelos.previa(m, modelos.textura(m), tam=400, giro=32.0, inclina=14.0, ocultar=("abdomen",)))
    chefe[np.all(chefe[..., :3] == (36, 44, 58), axis=-1), 3] = 0

    cima, baixo = np.array((214, 210, 196)), np.array((34, 58, 82))
    t = np.linspace(0, 1, TAM)[:, None, None]
    fundo = (cima * (1 - t) + baixo * t).astype(np.uint8)
    fundo = np.repeat(fundo, TAM, axis=1)
    img = Image.fromarray(fundo).convert("RGBA")
    img.alpha_composite(Image.fromarray(chefe), ((TAM - 400) // 2, 45))

    d = ImageDraw.Draw(img)
    for texto, tam, y, cor in (("V\u016dlnolom", 68, 14, (30, 30, 40)), ("A Febre P\u00e1lida", 40, 448, (236, 232, 214))):
        f = fonte(tam)
        largura = d.textlength(texto, font=f)
        d.text(((TAM - largura) / 2, y), texto, font=f, fill=cor)
    img.save(RAIZ / "src" / "main" / "resources" / "vulnolom.png")


if __name__ == "__main__":
    main()
