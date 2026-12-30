#!/usr/bin/env python3
"""Modelos, estados de bloco, traducoes, sons, receitas, saques, etiquetas e conquistas.

Uso, na raiz do projeto:  python3 tools/dados.py
"""
import json
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
NS = "livida"
ASSETS = RAIZ / f"src/main/resources/assets/{NS}"
DATA = RAIZ / "src/main/resources/data"


def salvar(caminho, obj):
    caminho.parent.mkdir(parents=True, exist_ok=True)
    caminho.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def v(nome):
    """Id completo: nomes simples sao do mod; 'mc:x' vira 'minecraft:x'."""
    if nome.startswith("#"):
        return "#" + v(nome[1:])
    if nome.startswith("mc:"):
        return "minecraft:" + nome[3:]
    return nome if ":" in nome else f"{NS}:{nome}"


# ================================================================== modelos
def modelo_bloco(nome, obj):
    salvar(ASSETS / f"models/block/{nome}.json", obj)


def modelo_item(nome, obj):
    salvar(ASSETS / f"models/item/{nome}.json", obj)


def estados(nome, variantes):
    salvar(ASSETS / f"blockstates/{nome}.json", {"variants": variantes})


def plano(textura, pai="item/generated"):
    return {"parent": f"minecraft:{pai}", "textures": {"layer0": textura}}


def bl(n):
    return f"{NS}:block/{n}"


def simples(nome, obj, item=True):
    modelo_bloco(nome, obj)
    estados(nome, {"": {"model": bl(nome)}})
    if item:
        modelo_item(nome, {"parent": bl(nome)})


def cubo_todo(textura, render=None):
    obj = {"parent": "minecraft:block/cube_all", "textures": {"all": bl(textura)}}
    if render:
        obj["render_type"] = f"minecraft:{render}"
    return obj


def cruz(textura):
    return {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": bl(textura)}}


def faces(textura):
    return {f: {"texture": f"#{textura}"} for f in ("down", "up", "north", "south", "east", "west")}


def modelos():
    simples("relva_palida", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": bl("relva_palida_top"), "side": bl("relva_palida_side"), "bottom": bl("terra_cinzenta")}})
    for n in ("terra_cinzenta", "tabuas_lividas", "minerio_de_ambar", "no_de_raiz"):
        simples(n, cubo_todo(n))
    # tronco: de pe, as vezes mostra um rosto adormecido
    for nome, lado in (("tronco_livido", "tronco_livido"), ("tronco_livido_olho", "tronco_livido_olho")):
        for sufixo, pai in (("", "cube_column"), ("_deitado", "cube_column_horizontal")):
            modelo_bloco(nome + sufixo, {"parent": f"minecraft:block/{pai}", "textures": {
                "end": bl("tronco_livido_top"), "side": bl(lado)}})
    estados("tronco_livido", {
        "axis=y": [{"model": bl("tronco_livido"), "weight": 14}, {"model": bl("tronco_livido_olho")}],
        "axis=x": {"model": bl("tronco_livido_deitado"), "x": 90, "y": 90},
        "axis=z": {"model": bl("tronco_livido_deitado"), "x": 90}})
    modelo_item("tronco_livido", {"parent": bl("tronco_livido")})
    simples("folhas_lividas", {"parent": "minecraft:block/leaves", "render_type": "minecraft:cutout_mipped",
                               "textures": {"all": bl("folhas_lividas")}})
    for n in ("muda_livida", "capim_palido", "flor_fantasma", "cortina_de_musgo"):
        simples(n, cruz(n), item=False)
        modelo_item(n, plano(bl(n)))
    for i in (0, 1):
        modelo_bloco(f"arbusto_rubro_{i}", cruz(f"arbusto_rubro_{i}"))
    estados("arbusto_rubro", {f"age={i}": {"model": bl(f"arbusto_rubro_{i}")} for i in (0, 1)})
    modelo_item("arbusto_rubro", plano(bl("arbusto_rubro_1")))
    for nome, topo in (("braseiro_de_ambar", "aceso"), ("braseiro_de_ambar_apagado", "apagado")):
        modelo_bloco(nome, {"parent": "minecraft:block/block", "textures": {
            "lado": bl("braseiro_lado"), "topo": bl(f"braseiro_topo_{topo}"), "particle": bl("braseiro_lado")},
            "elements": [{"from": [1, 0, 1], "to": [15, 12, 15], "faces": {
                "down": {"texture": "#lado"}, "up": {"texture": "#topo"}, "north": {"texture": "#lado"},
                "south": {"texture": "#lado"}, "east": {"texture": "#lado"}, "west": {"texture": "#lado"}}}]})
    estados("braseiro_de_ambar", {"lit=true": {"model": bl("braseiro_de_ambar")},
                                  "lit=false": {"model": bl("braseiro_de_ambar_apagado")}})
    modelo_item("braseiro_de_ambar", {"parent": bl("braseiro_de_ambar")})
    for nome, pai in (("lampiao_de_ambar", "template_lantern"), ("lampiao_de_ambar_pendurado", "template_hanging_lantern")):
        modelo_bloco(nome, {"parent": f"minecraft:block/{pai}", "render_type": "minecraft:cutout",
                            "textures": {"lantern": bl("lampiao_de_ambar")}})
    estados("lampiao_de_ambar", {"hanging=false": {"model": bl("lampiao_de_ambar")},
                                 "hanging=true": {"model": bl("lampiao_de_ambar_pendurado")}})
    modelo_item("lampiao_de_ambar", plano(f"{NS}:item/lampiao_de_ambar"))
    simples("portal_oco", cubo_todo("portal_oco", "translucent"), item=False)
    modelo_bloco("coracao_adormecido", {"parent": "minecraft:block/block", "textures": {
        "c": bl("coracao_adormecido"), "r": bl("no_de_raiz"), "particle": bl("coracao_adormecido")},
        "elements": [
            {"from": [3, 2, 3], "to": [13, 14, 13], "faces": faces("c")},
            {"from": [1, 0, 6], "to": [4, 9, 10], "faces": faces("r")},
            {"from": [12, 0, 6], "to": [15, 9, 10], "faces": faces("r")},
            {"from": [6, 0, 1], "to": [10, 7, 4], "faces": faces("r")},
            {"from": [6, 0, 12], "to": [10, 7, 15], "faces": faces("r")}]})
    estados("coracao_adormecido", {"": {"model": bl("coracao_adormecido")}})
    modelo_item("coracao_adormecido", {"parent": bl("coracao_adormecido")})
    simples("tronco_lembranca", {"parent": "minecraft:block/cube_column", "textures": {
        "end": bl("tronco_livido_top"), "side": bl("tronco_lembranca")}}, item=False)

    ferramentas = {"lamina_de_ambar", "picareta_de_ambar", "machado_de_ambar", "cetro_da_mae_raiz"}
    for n in ITENS:
        if n in BLOCOS:
            continue
        if n.startswith("ovo_"):
            modelo_item(n, {"parent": "minecraft:item/template_spawn_egg"})
        else:
            modelo_item(n, plano(f"{NS}:item/{n}", "item/handheld" if n in ferramentas else "item/generated"))


# ================================================================== traducoes
ITENS = {
    "ambar_vivo": ("Âmbar Vivo", "Living Amber"), "po_de_traca": ("Pó de Traça", "Moth Dust"),
    "cerne_oco": ("Cerne Oco", "Hollow Heartwood"), "galho_lanterneiro": ("Galho Lanterneiro", "Lantern Antler"),
    "lasca_de_lembranca": ("Lasca de Lembrança", "Memory Shard"),
    "coracao_da_mae_raiz": ("Coração da Mãe-Raiz", "Heart of the Root Mother"),
    "brasa_do_despertar": ("Brasa do Despertar", "Waking Ember"),
    "fruto_rubro": ("Fruto Rubro", "Crimson Fruit"), "fruto_palido": ("Fruto Pálido", "Pale Fruit"),
    "carne_de_cervo_crua": ("Carne de Cervo Crua", "Raw Venison"),
    "carne_de_cervo_assada": ("Carne de Cervo Assada", "Cooked Venison"),
    "pao_de_ambar": ("Pão de Âmbar", "Amber Bread"), "caldo_de_brasa": ("Caldo de Brasa", "Ember Stew"),
    "tonico_de_cor": ("Tônico de Cor", "Color Tonic"), "elixir_da_aurora": ("Elixir da Aurora", "Aurora Elixir"),
    "semente_livida": ("Semente Lívida", "Livid Seed"),
    "lamina_de_ambar": ("Lâmina de Âmbar", "Amber Blade"), "picareta_de_ambar": ("Picareta de Âmbar", "Amber Pickaxe"),
    "machado_de_ambar": ("Machado de Âmbar", "Amber Axe"),
    "cetro_da_mae_raiz": ("Cetro da Mãe-Raiz", "Scepter of the Root Mother"),
    "elmo_de_cerne": ("Elmo de Cerne", "Heartwood Helmet"), "peitoral_de_cerne": ("Peitoral de Cerne", "Heartwood Chestplate"),
    "perneiras_de_cerne": ("Perneiras de Cerne", "Heartwood Leggings"), "botas_de_cerne": ("Botas de Cerne", "Heartwood Boots"),
    "elmo_de_ambar": ("Elmo de Âmbar", "Amber Helmet"), "peitoral_de_ambar": ("Peitoral de Âmbar", "Amber Chestplate"),
    "perneiras_de_ambar": ("Perneiras de Âmbar", "Amber Leggings"), "botas_de_ambar": ("Botas de Âmbar", "Amber Boots"),
    "coroa_da_aurora": ("Coroa da Aurora", "Crown of Dawn"),
    "ovo_traca_palida": ("Ovo gerador de Traça Pálida", "Pale Moth Spawn Egg"),
    "ovo_oco": ("Ovo gerador de Oco", "Hollow Stump Spawn Egg"),
    "ovo_cervo_lanterneiro": ("Ovo gerador de Cervo Lanterneiro", "Lantern Deer Spawn Egg"),
    "ovo_reflexo_palido": ("Ovo gerador de Reflexo Pálido", "Pale Reflection Spawn Egg"),
    "ovo_mae_raiz": ("Ovo gerador da Mãe-Raiz", "Root Mother Spawn Egg"),
}

BLOCOS = {
    "relva_palida": ("Relva Pálida", "Pale Turf"), "terra_cinzenta": ("Terra Cinzenta", "Ashen Dirt"),
    "tronco_livido": ("Tronco Lívido", "Livid Log"), "tabuas_lividas": ("Tábuas Lívidas", "Livid Planks"),
    "folhas_lividas": ("Folhas Lívidas", "Livid Leaves"), "muda_livida": ("Muda Lívida", "Livid Sapling"),
    "capim_palido": ("Capim Pálido", "Pale Grass"), "flor_fantasma": ("Flor-Fantasma", "Ghost Flower"),
    "arbusto_rubro": ("Arbusto Rubro", "Crimson Bush"), "cortina_de_musgo": ("Cortina de Musgo", "Moss Curtain"),
    "minerio_de_ambar": ("Minério de Âmbar", "Amber Ore"), "braseiro_de_ambar": ("Braseiro de Âmbar", "Amber Brazier"),
    "lampiao_de_ambar": ("Lampião de Âmbar", "Amber Lantern"), "portal_oco": ("Oco Vivo", "Living Hollow"),
    "coracao_adormecido": ("Coração Adormecido", "Sleeping Heart"), "no_de_raiz": ("Nó de Raiz", "Root Knot"),
    "tronco_lembranca": ("Árvore-Lembrança", "Memory Tree"),
}

ENTIDADES = {
    "traca_palida": ("Traça Pálida", "Pale Moth"), "oco": ("Oco", "Hollow Stump"),
    "cervo_lanterneiro": ("Cervo Lanterneiro", "Lantern Deer"), "reflexo_palido": ("Reflexo Pálido", "Pale Reflection"),
    "reflexo_de": ("Reflexo de %s", "%s's Reflection"), "mae_raiz": ("Mãe-Raiz", "Root Mother"),
    "raiz_brotante": ("Raiz", "Root"), "esporo_cadente": ("Semente Cadente", "Falling Seed"),
}

TEXTOS = {
    "itemGroup.livida": ("Lívida", "Livid"),
    "item.livida.tonico_de_cor.dica": ("Devolve 60% da cor roubada.", "Restores 60% of your stolen color."),
    "item.livida.elixir_da_aurora.dica": ("Cura a febre e protege por 20 minutos.",
                                          "Cures the fever and protects you for 20 minutes."),
    "item.livida.semente_livida.dica": ("Plante na terra: nasce a árvore-porta para a Mata Lívida.",
                                        "Plant on dirt: a door-tree to the Livid Wood grows."),
    "item.livida.lamina_de_ambar.dica": ("Cada golpe queima o alvo e aquece suas cores.",
                                         "Each hit burns the target and warms your colors."),
    "item.livida.cetro_da_mae_raiz.dica1": ("Usar: uma onda de raízes avança e arremessa tudo.",
                                            "Use: a wave of roots surges forward and launches everything."),
    "item.livida.cetro_da_mae_raiz.dica2": ("Agachado, toque uma criatura: vira estátua. De novo: desperta.",
                                            "Sneak-use on a creature: statue. Again: it wakes."),
    "livida.febre.pegou": ("Algo está errado. As cores parecem mais fracas... (Febre Pálida)",
                           "Something is wrong. The colors look weaker... (Pale Fever)"),
    "livida.febre.curou": ("As cores voltaram.", "Your colors are back."),
    "livida.febre.estagio0": ("Você se sente um pouco melhor.", "You feel a little better."),
    "livida.febre.estagio1": ("O mundo está desbotando.", "The world is fading."),
    "livida.febre.estagio2": ("Seus braços pesam como madeira.", "Your arms are heavy as wood."),
    "livida.febre.estagio3": ("Há casca sob a sua pele. Ache calor ou um remédio, agora!",
                              "There is bark under your skin. Find warmth or medicine, now!"),
    "livida.hud.cor": ("Cor %s%%", "Color %s%%"),
    "livida.lembranca.nasceu": ("Você virou árvore em %s, %s, %s. Seus pertences estão guardados nela.",
                                "You became a tree at %s, %s, %s. It keeps your belongings."),
    "livida.lembranca.devolvida": ("A árvore devolve o que era seu.", "The tree returns what was yours."),
    "livida.mae.pacifico": ("Ela não acorda no modo Pacífico.", "She does not wake in Peaceful."),
    "livida.mae.precisa_brasa": ("O coração está frio. Falta uma Brasa do Despertar.",
                                 "The heart is cold. It needs a Waking Ember."),
    "livida.mae.nos": ("Nós de raiz alimentam a Mãe-Raiz. Quebre-os!", "Root knots feed the Root Mother. Break them!"),
    "livida.mae.exposta": ("A casca se abre: o coração está exposto!", "The bark opens: her heart is exposed!"),
    "livida.mae.fase2": ("Os nós renascem. Ela está furiosa.", "The knots grow back. She is furious."),
    "livida.mae.fase3": ("A Mãe-Raiz arranca as próprias raízes!", "The Root Mother tears her roots free!"),
    "livida.mae.florada": ("A FLORADA! Fique junto a um braseiro aceso!", "THE BLOOM! Stand by a lit brazier!"),
    "livida.mae.abrigado": ("O calor do âmbar protegeu você.", "The amber's warmth sheltered you."),
    "livida.mae.morte": ("A Mãe-Raiz se cala. A cor volta à mata... por enquanto.",
                         "The Root Mother falls silent. Color returns to the wood... for now."),
    "livida.oco.engolido": ("Você foi engolido! Ataque por dentro!", "You were swallowed! Strike from inside!"),
    "livida.reflexo.surge": ("Alguém com o seu rosto está atrás de você.", "Someone wearing your face is behind you."),
    "livida.reflexo.derrotado": ("Você recuperou parte de si.", "You took part of yourself back."),
    "livida.semente.dimensao": ("A semente não vinga aqui.", "The seed will not take here."),
    "livida.semente.sem_espaco": ("Falta espaço: a árvore precisa de uma área livre de 3x3 e 5 de altura.",
                                  "Not enough room: the tree needs a clear 3x3 area, 5 blocks tall."),
    "death.attack.livida.palidez": ("%1$s perdeu todas as cores", "%1$s lost all color"),
    "death.attack.livida.palidez.player": ("%1$s perdeu todas as cores fugindo de %2$s",
                                           "%1$s lost all color while fleeing %2$s"),
    "livida.diario.1": ("Dia 3.\n\nO bosque além do rio ficou branco. Não é neve. É como se a cor tivesse ido embora.",
                        "Day 3.\n\nThe wood past the river turned white. It is not snow. It is as if color just left."),
    "livida.diario.2": ("Dia 7.\n\nMinha irmã tocou uma traça. A febre leva as cores, depois a força, e no fim a pessoa vira árvore.",
                        "Day 7.\n\nA moth touched my sister. The fever takes color, then strength, and at last you become a tree."),
    "livida.diario.3": ("O que segura a febre: fogo aceso por perto, âmbar e comida com cor. O tônico ajuda. Só o elixir cura.",
                        "What holds the fever: a fire nearby, amber and colorful food. The tonic helps. Only the elixir cures."),
    "livida.diario.4": ("A PORTA\n\nUma muda no meio, farinha de osso nos quatro lados, ametista nos cantos. Plante na terra e entre no oco.",
                        "THE DOOR\n\nA sapling in the middle, bone meal on four sides, amethyst in the corners. Plant it and step into the hollow."),
    "livida.diario.5": ("Lá dentro só o âmbar tem cor. Desconfie de tocos que respiram e de quem tiver o seu rosto.",
                        "In there only amber keeps color. Distrust stumps that breathe and anyone wearing your face."),
    "livida.diario.6": ("A origem dorme no Santuário. Para acordá-la: pó de traça, cerne oco, âmbar, lembrança e um galho de luz.",
                        "The source sleeps in the Sanctuary. To wake it: moth dust, hollow heartwood, amber, a memory and a lit antler."),
    "livida.diario.7": ("Se ela florescer, corra para um braseiro aceso.\n\nNão há outro abrigo.",
                        "If she blooms, run to a lit brazier.\n\nThere is no other shelter."),
}

SONS = {
    "febre.pegar": ("entity.warden.heartbeat", "Um coração falha", "A heartbeat stumbles"),
    "febre.alivio": ("block.amethyst_block.resonate", "As cores voltam", "Colors return"),
    "portal.crescer": ("block.sculk_catalyst.bloom", "Uma árvore brota", "A tree erupts"),
    "traca.asas": ("entity.phantom.flap", "Asas empoeiradas", "Dusty wings"),
    "oco.engolir": ("entity.generic.eat", "O Oco engole", "The stump swallows"),
    "oco.cuspir": ("entity.llama.spit", "O Oco cospe", "The stump spits"),
    "cervo.chamado": ("block.amethyst_block.chime", "Cervo lanterneiro", "Lantern deer"),
    "reflexo.sussurro": ("ambient.cave", "Um sussurro com a sua voz", "A whisper in your voice"),
    "mae.despertar": ("entity.warden.emerge", "A Mãe-Raiz desperta", "The Root Mother wakes"),
    "mae.golpe": ("entity.zombie.attack_wooden_door", "Madeira estala", "Wood cracks"),
    "mae.gemido": ("entity.warden.ambient", "A Mãe-Raiz geme", "The Root Mother moans"),
    "mae.florada": ("entity.warden.sonic_charge", "A florada se forma", "The bloom gathers"),
    "mae.morte": ("entity.warden.death", "A Mãe-Raiz tomba", "The Root Mother falls"),
    "raiz.brotar": ("block.mangrove_roots.break", "Raízes rompem o chão", "Roots break through"),
}


# ================================================================== conquistas
def tem(item):
    return "minecraft:inventory_changed", {"items": [{"items": v(item)}]}


def matou(tipo):
    return "minecraft:player_killed_entity", {"entity": [{
        "condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": v(tipo)}}]}


def esta_em(estrutura):
    return "minecraft:location", {"player": [{"condition": "minecraft:entity_properties", "entity": "this",
                                              "predicate": {"location": {"structures": v(estrutura)}}}]}


# id, pai, icone, moldura, titulo (pt, en), descricao (pt, en), gatilho
CONQUISTAS = [
    ("raiz", None, "flor_fantasma", "task", ("Lívida", "Livid"),
     ("As florestas estão perdendo a cor.", "The forests are losing their color."), ("minecraft:tick", {})),
    ("toco", "raiz", "mc:oak_log", "task", ("O último lenhador", "The last woodcutter"),
     ("Encontre um Toco do Lenhador.", "Find a Woodcutter's Stump."), esta_em("toco_do_lenhador")),
    ("semente", "toco", "semente_livida", "task", ("Uma porta que cresce", "A door that grows"),
     ("Crie a Semente Lívida.", "Craft the Livid Seed."), tem("semente_livida")),
    ("mata", "semente", "tronco_livido", "goal", ("Para dentro do oco", "Into the hollow"),
     ("Entre na Mata Lívida.", "Enter the Livid Wood."),
     ("minecraft:changed_dimension", {"to": f"{NS}:mata_livida"})),
    ("desbotado", "mata", "po_de_traca", "task", ("Desbotado", "Faded"),
     ("Deixe uma Traça Pálida beber sua cor.", "Let a Pale Moth drink your color."),
     ("minecraft:entity_hurt_player", {"damage": {"source_entity": {"type": f"{NS}:traca_palida"}}})),
    ("tonico", "desbotado", "tonico_de_cor", "task", ("Um gole de cor", "A sip of color"),
     ("Beba um Tônico de Cor.", "Drink a Color Tonic."),
     ("minecraft:consume_item", {"item": {"items": f"{NS}:tonico_de_cor"}})),
    ("torre", "mata", "lampiao_de_ambar", "task", ("Vigília", "Vigil"),
     ("Encontre a Torre do Vigia Pálido.", "Find the Pale Watchtower."), esta_em("torre_do_vigia")),
    ("vila", "mata", "ambar_vivo", "task", ("Luz acesa", "A light left on"),
     ("Encontre a Vila das Lanternas.", "Find the Lantern Hamlet."), esta_em("vila_das_lanternas")),
    ("oco", "mata", "cerne_oco", "task", ("Indigesto", "Indigestible"),
     ("Derrube um Oco.", "Fell a Hollow Stump."), matou("oco")),
    ("reflexo", "mata", "lasca_de_lembranca", "goal", ("Eu contra eu", "Me against me"),
     ("Vença o seu próprio reflexo.", "Defeat your own reflection."), matou("reflexo_palido")),
    ("brasa", "vila", "brasa_do_despertar", "task", ("Hora de acordar", "Time to wake"),
     ("Forje a Brasa do Despertar.", "Forge the Waking Ember."), tem("brasa_do_despertar")),
    ("mae", "brasa", "coracao_da_mae_raiz", "challenge", ("Cortar o mal pela raiz", "Pull it out by the root"),
     ("Derrote a Mãe-Raiz.", "Defeat the Root Mother."), matou("mae_raiz")),
    ("coroa", "mae", "coroa_da_aurora", "goal", ("Aurora", "Dawn"),
     ("Faça a Coroa da Aurora.", "Craft the Crown of Dawn."), tem("coroa_da_aurora")),
]


def textos():
    pt, en = {}, {}

    def t(chave, par):
        pt[chave], en[chave] = par

    for k, par in ITENS.items():
        if k not in BLOCOS:
            t(f"item.{NS}.{k}", par)
    for k, par in BLOCOS.items():
        t(f"block.{NS}.{k}", par)
    for k, par in ENTIDADES.items():
        t(f"entity.{NS}.{k}", par)
    for k, par in TEXTOS.items():
        t(k, par)
    for k, (_, a, b) in SONS.items():
        t(f"subtitles.{NS}.{k}", (a, b))
    for nome, _, _, _, titulo, desc, _ in CONQUISTAS:
        t(f"advancements.{NS}.{nome}.title", titulo)
        t(f"advancements.{NS}.{nome}.description", desc)
    salvar(ASSETS / "lang/pt_br.json", pt)
    salvar(ASSETS / "lang/en_us.json", en)
    salvar(ASSETS / "sounds.json", {k: {"subtitle": f"subtitles.{NS}.{k}",
                                        "sounds": [{"name": f"minecraft:{ev}", "type": "event"}]}
                                    for k, (ev, _, _) in SONS.items()})


def conquistas():
    for nome, pai, icone, moldura, _, _, (gatilho, condicoes) in CONQUISTAS:
        obj = {"display": {"icon": {"id": v(icone), "count": 1},
                           "title": {"translate": f"advancements.{NS}.{nome}.title"},
                           "description": {"translate": f"advancements.{NS}.{nome}.description"},
                           "frame": moldura, "announce_to_chat": pai is not None,
                           "show_toast": pai is not None, "hidden": False},
               "criteria": {"feito": {"trigger": gatilho, "conditions": condicoes}},
               "requirements": [["feito"]]}
        if pai:
            obj["parent"] = f"{NS}:{pai}"
        else:
            obj["display"]["background"] = f"{NS}:textures/block/tronco_livido.png"
        if moldura == "challenge":
            obj["rewards"] = {"experience": 1500}
        salvar(DATA / NS / f"advancement/{nome}.json", obj)


# ================================================================== receitas
def ing(x):
    return {"tag": v(x[1:])} if x.startswith("#") else {"item": v(x)}


def receita(nome, obj):
    salvar(DATA / NS / f"recipe/{nome}.json", obj)


def moldada(resultado, padrao, chave, qtd=1, nome=None, categoria="misc"):
    receita(nome or resultado, {"type": "minecraft:crafting_shaped", "category": categoria, "pattern": padrao,
                                "key": {k: ing(x) for k, x in chave.items()},
                                "result": {"id": v(resultado), "count": qtd}})


def solta(resultado, ingredientes, qtd=1, nome=None, categoria="misc"):
    receita(nome or resultado, {"type": "minecraft:crafting_shapeless", "category": categoria,
                                "ingredients": [ing(x) for x in ingredientes],
                                "result": {"id": v(resultado), "count": qtd}})


def receitas():
    moldada("semente_livida", ["ABA", "BSB", "ABA"],
            {"A": "mc:amethyst_shard", "B": "mc:bone_meal", "S": "#mc:saplings"})
    moldada("brasa_do_despertar", [" T ", "CAL", " G "], {"T": "po_de_traca", "C": "cerne_oco", "A": "ambar_vivo",
            "L": "lasca_de_lembranca", "G": "galho_lanterneiro"})
    solta("tabuas_lividas", ["tronco_livido"], 4, categoria="building")
    moldada("lamina_de_ambar", ["A", "A", "S"], {"A": "ambar_vivo", "S": "mc:stick"}, categoria="equipment")
    moldada("picareta_de_ambar", ["AAA", " S ", " S "], {"A": "ambar_vivo", "S": "mc:stick"}, categoria="equipment")
    moldada("machado_de_ambar", ["AA", "AS", " S"], {"A": "ambar_vivo", "S": "mc:stick"}, categoria="equipment")
    for peca, padrao in (("elmo", ["AAA", "A A"]), ("peitoral", ["A A", "AAA", "AAA"]),
                         ("perneiras", ["AAA", "A A", "A A"]), ("botas", ["A A", "A A"])):
        moldada(f"{peca}_de_ambar", padrao, {"A": "ambar_vivo"}, categoria="equipment")
    for peca, padrao in (("elmo", ["TCT", "T T"]), ("peitoral", ["T T", "TCT", "TTT"]),
                         ("perneiras", ["TCT", "T T", "T T"]), ("botas", ["T T", "C C"])):
        moldada(f"{peca}_de_cerne", padrao, {"T": "tabuas_lividas", "C": "cerne_oco"}, categoria="equipment")
    moldada("coroa_da_aurora", ["ALA", "AKA"], {"A": "ambar_vivo", "L": "lasca_de_lembranca",
            "K": "coracao_da_mae_raiz"}, categoria="equipment")
    solta("pao_de_ambar", ["mc:wheat", "mc:wheat", "ambar_vivo"], 2)
    solta("caldo_de_brasa", ["mc:bowl", "fruto_rubro", "ambar_vivo"])
    solta("tonico_de_cor", ["mc:glass_bottle", "po_de_traca", "fruto_rubro"])
    solta("elixir_da_aurora", ["mc:glass_bottle", "lasca_de_lembranca", "cerne_oco", "po_de_traca", "fruto_rubro"])
    moldada("lampiao_de_ambar", ["NNN", "NAN", "NNN"], {"N": "mc:iron_nugget", "A": "ambar_vivo"})
    moldada("braseiro_de_ambar", ["TAT", "TTT"], {"T": "mc:tuff", "A": "ambar_vivo"})
    for tipo, sufixo, tempo in (("smelting", "fornalha", 200), ("smoking", "defumador", 100),
                                ("campfire_cooking", "fogueira", 600)):
        receita(f"carne_de_cervo_assada_{sufixo}", {"type": f"minecraft:{tipo}", "category": "food",
                "ingredient": ing("carne_de_cervo_crua"), "result": {"id": v("carne_de_cervo_assada")},
                "experience": 0.35, "cookingtime": tempo})


# ================================================================== saques
def qtd(a, b=None):
    n = a if b is None else {"type": "minecraft:uniform", "min": a, "max": b}
    return {"function": "minecraft:set_count", "count": n}


PILHAGEM = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}
TOQUE_SUAVE = {"condition": "minecraft:match_tool", "predicate": {"predicates": {
    "minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
TESOURA = {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}


def entrada(item, peso=1, *funcoes):
    e = {"type": "minecraft:item", "name": v(item)}
    if peso != 1:
        e["weight"] = peso
    if funcoes:
        e["functions"] = list(funcoes)
    return e


def nada(peso):
    return {"type": "minecraft:empty", "weight": peso}


def reserva(entradas, rolls=1, condicoes=None):
    p = {"rolls": rolls if isinstance(rolls, int) else {"type": "minecraft:uniform", "min": rolls[0],
                                                         "max": rolls[1]}, "entries": entradas}
    if condicoes:
        p["conditions"] = condicoes
    return p


def saque(caminho, tipo, *reservas):
    salvar(DATA / NS / f"loot_table/{caminho}.json", {"type": f"minecraft:{tipo}", "pools": list(reservas)})


def proprio(bloco):
    saque(f"blocks/{bloco}", "block", reserva([entrada(bloco)], condicoes=[{"condition": "minecraft:survives_explosion"}]))


def alternativas(*filhos):
    return {"type": "minecraft:alternatives", "children": list(filhos)}


def se(condicao, e):
    return {**e, "conditions": [condicao]}


def saques_de_blocos():
    for b in ("terra_cinzenta", "tronco_livido", "tabuas_lividas", "muda_livida", "flor_fantasma",
              "braseiro_de_ambar", "lampiao_de_ambar"):
        proprio(b)
    saque("blocks/relva_palida", "block", reserva([alternativas(
        se(TOQUE_SUAVE, entrada("relva_palida")), entrada("terra_cinzenta"))]))
    saque("blocks/folhas_lividas", "block",
          reserva([alternativas(se({"condition": "minecraft:any_of", "terms": [TOQUE_SUAVE, TESOURA]},
                                   entrada("folhas_lividas")),
                                se({"condition": "minecraft:random_chance", "chance": 0.06}, entrada("muda_livida")))]),
          reserva([entrada("mc:stick", 1, qtd(1, 2))],
                  condicoes=[{"condition": "minecraft:random_chance", "chance": 0.03}]),
          reserva([entrada("fruto_palido")], condicoes=[{"condition": "minecraft:random_chance", "chance": 0.02}]))
    saque("blocks/capim_palido", "block", reserva([alternativas(
        se(TESOURA, entrada("capim_palido")),
        se({"condition": "minecraft:random_chance", "chance": 0.1}, entrada("mc:wheat_seeds")))]))
    saque("blocks/cortina_de_musgo", "block", reserva([se(TESOURA, entrada("cortina_de_musgo"))]))
    saque("blocks/arbusto_rubro", "block",
          reserva([entrada("arbusto_rubro")]),
          reserva([entrada("fruto_rubro", 1, qtd(1, 2))], condicoes=[{
              "condition": "minecraft:block_state_property", "block": f"{NS}:arbusto_rubro",
              "properties": {"age": "1"}}]))
    saque("blocks/minerio_de_ambar", "block", reserva([alternativas(
        se(TOQUE_SUAVE, entrada("minerio_de_ambar")),
        entrada("ambar_vivo", 1, qtd(1, 2),
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}))]))


def saques_de_criaturas():
    saque("entities/traca_palida", "entity", reserva([entrada("po_de_traca", 1, qtd(0, 2), PILHAGEM)]))
    saque("entities/oco", "entity", reserva([entrada("cerne_oco", 1, qtd(1, 2), PILHAGEM)]),
          reserva([entrada("mc:stick", 1, qtd(0, 3))]))
    saque("entities/cervo_lanterneiro", "entity",
          reserva([entrada("galho_lanterneiro", 1, qtd(0, 1), PILHAGEM)]),
          reserva([entrada("carne_de_cervo_crua", 1, qtd(1, 3), {
              "function": "minecraft:furnace_smelt", "conditions": [{
                  "condition": "minecraft:entity_properties", "entity": "this",
                  "predicate": {"flags": {"is_on_fire": True}}}]}, PILHAGEM)]))
    saque("entities/reflexo_palido", "entity", reserva([entrada("lasca_de_lembranca", 1, PILHAGEM)]))
    saque("entities/mae_raiz", "entity")


def diario():
    paginas = [{"raw": json.dumps({"translate": f"{NS}.diario.{i}"})} for i in range(1, 8)]
    return entrada("mc:written_book", 1, {"function": "minecraft:set_components", "components": {
        "minecraft:written_book_content": {"title": {"raw": "Diário do Lenhador"}, "author": "Um lenhador",
                                           "pages": paginas, "resolved": True}}})


def saques_de_bau():
    saque("chests/toco", "chest",
          reserva([diario()]),
          reserva([entrada("mc:bone_meal", 1, qtd(4, 6))]),
          reserva([entrada("mc:amethyst_shard", 1, qtd(4, 5))]),
          reserva([entrada("mc:oak_sapling", 1, qtd(1, 2))]),
          reserva([entrada("mc:bread", 4, qtd(2, 4)), entrada("mc:torch", 3, qtd(4, 10)),
                   entrada("mc:apple", 3, qtd(1, 3)), entrada("mc:iron_axe", 1), entrada("mc:campfire", 2)], (2, 4)))
    saque("chests/torre", "chest",
          reserva([entrada("ambar_vivo", 1, qtd(3, 6))]),
          reserva([entrada("tonico_de_cor", 1, qtd(1, 2))]),
          reserva([entrada("pao_de_ambar", 8, qtd(1, 3)), entrada("mc:iron_ingot", 6, qtd(2, 5)),
                   entrada("mc:gold_ingot", 3, qtd(1, 3)), entrada("mc:spyglass", 2), entrada("mc:diamond", 1, qtd(1, 2)),
                   entrada("lampiao_de_ambar", 4), entrada("lasca_de_lembranca", 1), entrada("elixir_da_aurora", 1),
                   entrada("semente_livida", 2)], (3, 5)))
    saque("chests/vila", "chest",
          reserva([entrada("fruto_rubro", 1, qtd(2, 4))]),
          reserva([entrada("ambar_vivo", 6, qtd(1, 4)), entrada("carne_de_cervo_assada", 5, qtd(1, 3)),
                   entrada("mc:bowl", 3, qtd(1, 2)), entrada("tonico_de_cor", 3), entrada("galho_lanterneiro", 1),
                   entrada("po_de_traca", 3, qtd(1, 2)), entrada("mc:emerald", 2, qtd(1, 3)),
                   entrada("muda_livida", 3, qtd(1, 2)), entrada("mc:book", 3, qtd(1, 2))], (3, 6)))
    saque("chests/santuario", "chest",
          reserva([entrada("ambar_vivo", 1, qtd(2, 5))]),
          reserva([entrada("tonico_de_cor", 5, qtd(1, 2)), entrada("elixir_da_aurora", 2),
                   entrada("po_de_traca", 4, qtd(1, 3)), entrada("cerne_oco", 2), entrada("mc:golden_apple", 2),
                   entrada("mc:arrow", 5, qtd(8, 20)), entrada("caldo_de_brasa", 4, qtd(1, 2))], (3, 5)))


# ================================================================== etiquetas e dano
def etiqueta(namespace, caminho, valores):
    salvar(DATA / namespace / f"tags/{caminho}.json", {"values": [v(x) for x in valores]})


def etiquetas():
    m = "minecraft"
    for tipo in ("block", "item"):
        etiqueta(m, f"{tipo}/logs_that_burn", ["tronco_livido"])
        etiqueta(m, f"{tipo}/planks", ["tabuas_lividas"])
        etiqueta(m, f"{tipo}/leaves", ["folhas_lividas"])
        etiqueta(m, f"{tipo}/saplings", ["muda_livida"])
        etiqueta(m, f"{tipo}/small_flowers", ["flor_fantasma"])
    etiqueta(m, "block/dirt", ["relva_palida", "terra_cinzenta"])
    etiqueta(m, "block/mineable/axe", ["tronco_livido", "tabuas_lividas", "no_de_raiz", "tronco_lembranca"])
    etiqueta(m, "block/mineable/shovel", ["relva_palida", "terra_cinzenta"])
    etiqueta(m, "block/mineable/hoe", ["folhas_lividas"])
    etiqueta(m, "block/mineable/pickaxe", ["minerio_de_ambar", "braseiro_de_ambar", "lampiao_de_ambar"])
    etiqueta(m, "block/needs_stone_tool", ["minerio_de_ambar"])
    etiqueta(m, "block/replaceable_by_trees", ["capim_palido", "cortina_de_musgo", "flor_fantasma"])
    for tag in ("wither_immune", "dragon_immune"):
        etiqueta(m, f"block/{tag}", ["portal_oco", "coracao_adormecido", "tronco_lembranca"])
    etiqueta(m, "item/head_armor", ["elmo_de_cerne", "elmo_de_ambar", "coroa_da_aurora"])
    etiqueta(m, "item/chest_armor", ["peitoral_de_cerne", "peitoral_de_ambar"])
    etiqueta(m, "item/leg_armor", ["perneiras_de_cerne", "perneiras_de_ambar"])
    etiqueta(m, "item/foot_armor", ["botas_de_cerne", "botas_de_ambar"])
    etiqueta(m, "item/swords", ["lamina_de_ambar"])
    etiqueta(m, "item/pickaxes", ["picareta_de_ambar"])
    etiqueta(m, "item/axes", ["machado_de_ambar"])
    etiqueta(NS, "item/alimentos_coloridos", [f"mc:{n}" for n in (
        "apple golden_apple enchanted_golden_apple carrot golden_carrot sweet_berries glow_berries melon_slice "
        "beetroot beetroot_soup pumpkin_pie cookie honey_bottle rabbit_stew suspicious_stew chorus_fruit").split()])
    etiqueta("c", "entity_type/bosses", ["mae_raiz"])
    for tag in ("bypasses_armor", "bypasses_enchantments", "bypasses_resistance", "no_knockback", "bypasses_shield"):
        etiqueta(m, f"damage_type/{tag}", ["palidez"])
    salvar(DATA / NS / "damage_type/palidez.json",
           {"message_id": "livida.palidez", "scaling": "never", "exhaustion": 0.0})


if __name__ == "__main__":
    modelos()
    textos()
    conquistas()
    receitas()
    saques_de_blocos()
    saques_de_criaturas()
    saques_de_bau()
    etiquetas()
    print("dados gerados")
