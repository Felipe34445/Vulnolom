#!/usr/bin/env python3
"""Modelos, estados de bloco, traducoes, sons, receitas, saques, etiquetas e conquistas.

Uso, na raiz do projeto:  python3 tools/dados.py
"""
import json
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
ASSETS = RAIZ / "src/main/resources/assets/vulnolom"
DATA = RAIZ / "src/main/resources/data"
NS = "vulnolom"


def salvar(caminho, obj):
    caminho.parent.mkdir(parents=True, exist_ok=True)
    caminho.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def v(nome):
    """Id completo: nomes simples sao do mod; 'mc:x' vira 'minecraft:x'."""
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


def cubo(de, ate, textura, rot=None):
    faces = {f: {"texture": f"#{textura}"} for f in ("down", "up", "north", "south", "east", "west")}
    el = {"from": de, "to": ate, "faces": faces}
    if rot:
        el["rotation"] = rot
    return el


def modelos():
    for n in ("estuque_vermelho", "estuque_laranja", "estuque_verde", "argila_perolada", "pedra_caiada",
              "trelica_belamavia"):
        obj = {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{n}"}}
        if n == "trelica_belamavia":
            obj["render_type"] = "minecraft:cutout"
        modelo_bloco(n, obj)
        estados(n, {"": {"model": f"{NS}:block/{n}"}})
        modelo_item(n, {"parent": f"{NS}:block/{n}"})

    modelo_bloco("cupinzeiro", {"parent": "minecraft:block/cube_column",
                                "textures": {"end": f"{NS}:block/cupinzeiro_topo",
                                             "side": f"{NS}:block/cupinzeiro_lado"}})
    estados("cupinzeiro", {"": {"model": f"{NS}:block/cupinzeiro"}})
    modelo_item("cupinzeiro", {"parent": f"{NS}:block/cupinzeiro"})

    modelo_bloco("ostra", {"parent": "minecraft:block/block", "textures": {
        "c": f"{NS}:block/ostra", "p": f"{NS}:block/ostra_perola", "particle": f"{NS}:block/ostra"},
        "elements": [
            cubo([2, 0, 3], [14, 3, 14], "c"),
            cubo([2, 3, 3], [14, 5, 14], "c",
                 {"origin": [8, 3, 14], "axis": "x", "angle": 22.5}),
            cubo([6.5, 3, 6], [9.5, 5.5, 9], "p")]})
    estados("ostra", {"": {"model": f"{NS}:block/ostra"}})
    modelo_item("ostra", {"parent": f"{NS}:block/ostra"})

    modelo_bloco("erva_alva", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                               "textures": {"cross": f"{NS}:block/erva_alva"}})
    estados("erva_alva", {"": {"model": f"{NS}:block/erva_alva"}})
    modelo_item("erva_alva", plano(f"{NS}:block/erva_alva"))

    for i in range(3):
        modelo_bloco(f"arbusto_lume_stage{i}", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                                                "textures": {"cross": f"{NS}:block/arbusto_lume_stage{i}"}})
    estados("arbusto_lume", {f"age={i}": {"model": f"{NS}:block/arbusto_lume_stage{i}"} for i in range(3)})
    modelo_item("arbusto_lume", plano(f"{NS}:block/arbusto_lume_stage2"))

    for i in range(8):
        modelo_bloco(f"cultivo_grao_stage{i}", {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
                                                "textures": {"crop": f"{NS}:block/cultivo_grao_stage{i}"}})
    estados("cultivo_grao", {f"age={i}": {"model": f"{NS}:block/cultivo_grao_stage{i}"} for i in range(8)})

    modelo_bloco("sino_nau", {"parent": "minecraft:block/block", "textures": {
        "s": f"{NS}:block/sino_nau", "m": "minecraft:block/dark_oak_planks", "particle": f"{NS}:block/sino_nau"},
        "elements": [
            cubo([1, 0, 6], [3, 15, 10], "m"), cubo([13, 0, 6], [15, 15, 10], "m"),
            cubo([1, 15, 6], [15, 16, 10], "m"),
            cubo([7, 13, 7], [9, 15, 9], "s"), cubo([5, 6, 5], [11, 13, 11], "s"),
            cubo([4, 4, 4], [12, 6, 12], "s"), cubo([7, 2, 7], [9, 4, 9], "s")]})
    estados("sino_nau", {"": {"model": f"{NS}:block/sino_nau"}})
    modelo_item("sino_nau", {"parent": f"{NS}:block/sino_nau"})

    for nome, pai in (("lanterna_candeia", "template_lantern"),
                      ("lanterna_candeia_pendurada", "template_hanging_lantern")):
        modelo_bloco(nome, {"parent": f"minecraft:block/{pai}", "render_type": "minecraft:cutout",
                            "textures": {"lantern": f"{NS}:block/lanterna_candeia"}})
    estados("lanterna_candeia", {"hanging=false": {"model": f"{NS}:block/lanterna_candeia"},
                                 "hanging=true": {"model": f"{NS}:block/lanterna_candeia_pendurada"}})
    modelo_item("lanterna_candeia", plano(f"{NS}:item/lanterna_candeia"))

    maos = {"facao_mandibula", "ancora_nau_errante"}
    for png in sorted((ASSETS / "textures/item").glob("*.png")):
        n = png.stem
        if n == "lanterna_candeia":
            continue
        obj = plano(f"{NS}:item/{n}", "item/handheld" if n in maos else "item/generated")
        if n == "ancora_nau_errante":
            obj["display"] = {
                "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 5.5, 1],
                                          "scale": [1.5, 1.5, 1.2]},
                "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 5.5, 1],
                                         "scale": [1.5, 1.5, 1.2]},
                "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.6, 1.13],
                                          "scale": [1.0, 1.0, 1.0]},
                "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.6, 1.13],
                                         "scale": [1.0, 1.0, 1.0]}}
        modelo_item(n, obj)
    for n in ("caranguejo_inquilino", "polvo_gatuno", "cupim_arquivista", "agua_viva_candeia", "nau_errante"):
        modelo_item(f"ovo_{n}", {"parent": "minecraft:item/template_spawn_egg"})


# ================================================================== textos
ITENS = {
    "linho": ("Linho", "Linen"),
    "carapaca_inquilino": ("Carapaça de Inquilino", "Tenant Carapace"),
    "mandibula_cupim": ("Mandíbula de Cupim", "Termite Mandible"),
    "perola_bravovento": ("Pérola de Bravovento", "Bravovento Pearl"),
    "gel_candeia": ("Gel de Candeia", "Candle Gel"),
    "bala_canhao": ("Bala de Canhão", "Cannonball"),
    "carne_caranguejo_crua": ("Carne de Caranguejo Crua", "Raw Crab Meat"),
    "carne_caranguejo_cozida": ("Carne de Caranguejo Cozida", "Cooked Crab Meat"),
    "tentaculo_cru": ("Tentáculo Cru", "Raw Tentacle"),
    "tentaculo_grelhado": ("Tentáculo Grelhado", "Grilled Tentacle"),
    "grao_belamavia": ("Grão de Belamavia", "Belamavian Grain"),
    "semente_grao": ("Semente de Grão de Belamavia", "Belamavian Grain Seeds"),
    "fruta_lume": ("Fruta-Lume", "Glowfruit"),
    "pao_colheita": ("Pão da Colheita", "Harvest Bread"),
    "tigela_colheita": ("Tigela do Dia da Colheita", "Harvest Day Bowl"),
    "caldeirada_porto": ("Caldeirada do Porto", "Harbor Stew"),
    "conserva_esquecida": ("Conserva Esquecida", "Forgotten Preserves"),
    "cha_erva_alva": ("Chá de Erva-Alva", "Paleherb Tea"),
    "elixir_quatro_filhas": ("Elixir das Quatro Filhas", "Elixir of the Four Daughters"),
    "mascara_linho": ("Máscara de Linho", "Linen Mask"),
    "luvas_marinheiro": ("Luvas de Marinheiro", "Sailor Gloves"),
    "chapeu_navegante": ("Chapéu de Navegante", "Navigator Hat"),
    "casaco_navegante": ("Casaco de Navegante", "Navigator Coat"),
    "calcas_navegante": ("Calças de Navegante", "Navigator Trousers"),
    "botas_navegante": ("Botas de Navegante", "Navigator Boots"),
    "elmo_carapaca": ("Elmo de Carapaça", "Carapace Helmet"),
    "peitoral_carapaca": ("Peitoral de Carapaça", "Carapace Chestplate"),
    "perneiras_carapaca": ("Perneiras de Carapaça", "Carapace Leggings"),
    "botas_carapaca": ("Botas de Carapaça", "Carapace Boots"),
    "termometro": ("Termômetro", "Thermometer"),
    "carta_nautica": ("Carta Náutica de Vŭlnolom", "Sea Chart of Vŭlnolom"),
    "fragmento_registro": ("Fragmento de Registro", "Record Fragment"),
    "apito_contramestre": ("Apito do Contramestre", "Boatswain's Whistle"),
    "facao_mandibula": ("Facão de Mandíbula", "Mandible Machete"),
    "ancora_nau_errante": ("Âncora da Nau Errante", "Anchor of the Wandering Ship"),
    "garrafa_navio": ("Navio na Garrafa", "Ship in a Bottle"),
    "ovo_caranguejo_inquilino": ("Ovo Gerador de Caranguejo-Inquilino", "Tenant Crab Spawn Egg"),
    "ovo_polvo_gatuno": ("Ovo Gerador de Polvo Gatuno", "Pilfering Octopus Spawn Egg"),
    "ovo_cupim_arquivista": ("Ovo Gerador de Cupim Arquivista", "Archivist Termite Spawn Egg"),
    "ovo_agua_viva_candeia": ("Ovo Gerador de Água-Viva Candeia", "Candle Jellyfish Spawn Egg"),
    "ovo_nau_errante": ("Ovo Gerador da Nau Errante", "Wandering Ship Spawn Egg"),
}
BLOCOS = {
    "estuque_vermelho": ("Estuque Vermelho", "Red Stucco"),
    "estuque_laranja": ("Estuque Laranja", "Orange Stucco"),
    "estuque_verde": ("Estuque Verde", "Green Stucco"),
    "trelica_belamavia": ("Treliça de Belamavia", "Belamavian Lattice"),
    "argila_perolada": ("Argila Perolada", "Pearl Clay"),
    "pedra_caiada": ("Pedra Caiada", "Whitewashed Stone"),
    "ostra": ("Ostra Perolífera", "Pearl Oyster"),
    "erva_alva": ("Erva-Alva", "Paleherb"),
    "arbusto_lume": ("Arbusto-Lume", "Glowfruit Bush"),
    "cultivo_grao": ("Grão de Belamavia", "Belamavian Grain"),
    "cupinzeiro": ("Cupinzeiro", "Termite Mound"),
    "sino_nau": ("Sino do Porto", "Harbor Bell"),
    "lanterna_candeia": ("Lanterna de Candeia", "Candle Jelly Lantern"),
}
ENTIDADES = {
    "caranguejo_inquilino": ("Caranguejo-Inquilino", "Tenant Crab"),
    "polvo_gatuno": ("Polvo Gatuno", "Pilfering Octopus"),
    "cupim_arquivista": ("Cupim Arquivista", "Archivist Termite"),
    "agua_viva_candeia": ("Água-Viva Candeia", "Candle Jellyfish"),
    "nau_errante": ("A Nau Errante", "The Wandering Ship"),
    "bala_canhao": ("Bala de Canhão", "Cannonball"),
    "ancora_lancada": ("Âncora Lançada", "Thrown Anchor"),
    "bote_voador": ("Bote Voador", "Flying Skiff"),
    "cadaver": ("Corpo", "Body"),
}
DICAS = {
    "luvas_marinheiro": ("Na mão secundária, evitam o contágio por contato.",
                         "Held in the off hand, they prevent contact infection."),
    "apito_contramestre": ("Sopre junto ao sino do Porto da Nau.", "Blow it at the bell of the Ship's Harbor."),
    "termometro": ("Use em você ou em alguém para medir a febre.", "Use on yourself or others to check for fever."),
    "carta_nautica": ("Use dentro de um barco, no oceano, para viajar.", "Use from a boat on the ocean to travel."),
    "cha_erva_alva": ("Adia a febre por 5 minutos. Não cura.", "Holds the fever back for 5 minutes. No cure."),
    "elixir_quatro_filhas": ("Cura a Febre Pálida e imuniza por 20 minutos.",
                             "Cures the Pale Fever and grants 20 minutes of immunity."),
    "garrafa_navio": ("Destampe para embarcar em um bote voador. A bordo, use para atirar.",
                      "Uncork to board a flying skiff. Use again aboard to fire."),
    "ancora_nau_errante": ("Clique direito: lança a âncora.", "Right-click: throw the anchor."),
}
TEXTOS = {
    "itemGroup.vulnolom": ("Vŭlnolom", "Vŭlnolom"),
    "item.vulnolom.ancora_nau_errante.dica2": ("Agachado: salto e onda de choque. Sem dano de queda.",
                                               "Sneaking: leap and shockwave. No fall damage."),
    "entity.vulnolom.cadaver.de": ("Corpo de %s", "Body of %s"),
    "effect.vulnolom.febre_palida": ("Febre Pálida", "Pale Fever"),
    "gamerule.vulnolomContagio": ("Contágio da Febre Pálida", "Pale Fever contagion"),
    "gamerule.vulnolomContagio.description": ("Desligado: ninguém novo é infectado.",
                                              "Off: no new infections happen."),
    "death.attack.vulnolom.febre_palida": ("%1$s sucumbiu à Febre Pálida", "%1$s succumbed to the Pale Fever"),
    "death.attack.vulnolom.febre_palida.player": ("%1$s sucumbiu à Febre Pálida enquanto lutava com %2$s",
                                                  "%1$s succumbed to the Pale Fever while fighting %2$s"),
    "vulnolom.febre.fase2": ("Seu corpo pesa. Vem a febre.", "Your body feels heavy. The fever sets in."),
    "vulnolom.febre.fase3": ("Cada passo custa. Você está em declínio.", "Every step hurts. You are declining."),
    "vulnolom.febre.curado": ("A febre se foi.", "The fever is gone."),
    "vulnolom.febre.sem_cura": ("Não há cura neste mundo.", "There is no cure in this world."),
    "vulnolom.febre.alivio": ("O chá alivia... por enquanto.", "The tea helps... for now."),
    "vulnolom.fase.0": ("saudável", "healthy"),
    "vulnolom.fase.1": ("incubação", "incubation"),
    "vulnolom.fase.2": ("enfraquecimento", "weakening"),
    "vulnolom.fase.3": ("declínio", "decline"),
    "vulnolom.comando.status": ("%s: %s (há %ss na fase, %ss de imunidade)",
                                "%s: %s (%ss in stage, %ss of immunity)"),
    "vulnolom.comando.infectados": ("%s jogador(es) infectado(s), fase %s", "Infected %s player(s), stage %s"),
    "vulnolom.comando.curados": ("%s jogador(es) curado(s)", "Cured %s player(s)"),
    "vulnolom.termometro": ("%s: %s °C. %s", "%s: %s °C. %s"),
    "vulnolom.termometro.normal": ("Parece tudo bem.", "Seems fine."),
    "vulnolom.termometro.leve": ("Um pouco morno... talvez seja o sol.", "Slightly warm... maybe the sun."),
    "vulnolom.termometro.fase2": ("Febre. Enfraquecimento.", "Fever. Weakening."),
    "vulnolom.termometro.fase3": ("Febre muito alta. Declínio.", "Very high fever. Decline."),
    "vulnolom.viagem.impossivel": ("O mar não leva a lugar nenhum agora.", "The sea leads nowhere right now."),
    "vulnolom.viagem.chegada": ("Vŭlnolom. As casas estão de pé, mas ninguém acena.",
                                "Vŭlnolom. The houses still stand, but no one waves."),
    "vulnolom.viagem.volta": ("Você deixa o Quebra-mar para trás.", "You leave the Breakwater behind."),
    "vulnolom.viagem.sem_barco": ("Você precisa estar em um barco.", "You need to be in a boat."),
    "vulnolom.viagem.sem_oceano": ("Só o mar aberto leva a Vŭlnolom.", "Only the open ocean leads to Vŭlnolom."),
    "vulnolom.procedencia_desconhecida": ("Procedência desconhecida. Lave antes.",
                                          "Unknown origin. Wash it first."),
    "vulnolom.cadaver.vazio": ("Não há nada aqui.", "There is nothing here."),
    "vulnolom.polvo.roubou": ("Um polvo levou o que era seu!", "An octopus took your things!"),
    "vulnolom.sino.pacifico": ("Nada responde em águas pacíficas.", "Nothing answers in peaceful waters."),
    "vulnolom.sino.ja_chamada": ("Ela já está aqui.", "It is already here."),
    "vulnolom.sino.dica": ("O sino ecoa. Falta o apito do contramestre.",
                           "The bell echoes. A boatswain's whistle is missing."),
    "vulnolom.nau.fase2": ("A Nau range: os canhões despertam!", "The Ship creaks: the cannons wake!"),
    "vulnolom.nau.fase3": ("O inquilino abandona o casco!", "The tenant leaves its hull!"),
}
REGISTROS = [
    (("Romena", "Romena"),
     ("Ninguém sabe de onde veio. Uniu as aldeias sem guerra, ouvindo a todos. Assim nasceu Belamavia.",
      "No one knows where she came from. She joined the villages without war. So Belamavia was born.")),
    (("As quatro filhas", "The four daughters"),
     ("Uma delas sucedeu a mãe. Qual? Bastavam seus atos, disse o escriba. O nome nunca foi escrito.",
      "One of them followed her mother. Which? Deeds were enough, said the scribe. No name was written.")),
    (("Dia da Colheita", "Harvest Day"),
     ("Mesas postas para todos, casas enfeitadas de folhas. Damos graças pela safra e pedimos sorte.",
      "Tables set for all, houses dressed in leaves. We give thanks for the crop and ask for luck.")),
    (("Os animais", "The animals"),
     ("Currais em silêncio. Há dias nenhum pássaro pousa nos telhados. Algo anda errado.",
      "Silent pens. No bird has sat on our roofs for days. Something is wrong.")),
    (("Primeiros casos", "First cases"),
     ("Febre e cansaço. Outros trabalham sem sentir nada... e talvez já levem o mal consigo.",
      "Fever and weariness. Others work and feel nothing... and may already carry it.")),
    (("Por ordem", "By order"),
     ("Suspensas as festas e reuniões. Não se recebam viajantes de outras ilhas. Cuidem dos seus.",
      "Feasts and gatherings are suspended. Receive no travelers from other isles. Care for your own.")),
    (("Herbário", "Herbarium"),
     ("A erva de flores brancas abranda a febre por pouco tempo. Não cura. Seguimos tentando.",
      "The white-flowered herb eases the fever for a short while. It is no cure. We keep trying.")),
    (("Folha rasurada", "Crossed-out leaf"),
     ("Erva, fruta-lume, luz do mar e uma pérola. Elixir das Quatro Filhas. Não houve tempo de testar.",
      "Herb, glowfruit, sea light and a pearl. Elixir of the Four Daughters. No time to test it.")),
    (("Diário de bordo", "Ship's log"),
     ("Não aceito comida deles. Lavo tudo, calço luvas, cozinho o meu. Chamam-me desconfiado.",
      "I take no food from them. I wash it all, wear gloves, cook my own. They call me wary.")),
    (("As duas naus", "The two ships"),
     ("Sumiram as duas grandes. Um pescador jura: viu uma voltar devagar, com patas sob o casco.",
      "Both great ships are gone. A fisher swears one came back slowly, with legs under its hull.")),
    (("Rumo à Fonte", "To the Fountain"),
     ("Vamos a Fonte Branca saber se lá também há febre. Se voltarmos, contaremos.",
      "We sail to Fonte Branca to learn if the fever is there too. If we return, we will tell.")),
]
SONS = {  # id -> (evento do jogo reaproveitado, legenda pt, legenda en)
    "febre.tosse": ("entity.panda.sneeze", "Alguém tosse", "Someone coughs"),
    "febre.alivio": ("block.brewing_stand.brew", "Alívio", "Relief"),
    "nau.sino": ("block.bell.use", "Sino do porto", "Harbor bell tolls"),
    "ancora.arremesso": ("item.trident.throw", "Âncora arremessada", "Anchor thrown"),
    "ancora.impacto": ("block.anvil.land", "Âncora despenca", "Anchor crashes"),
    "nau.rugido": ("entity.ravager.roar", "A Nau ruge", "The Ship roars"),
    "nau.canhao": ("entity.generic.explode", "Canhão dispara", "Cannon fires"),
    "nau.morte": ("entity.elder_guardian.death", "A Nau naufraga", "The Ship founders"),
    "caranguejo.clique": ("block.bone_block.hit", "Pinças estalam", "Claws click"),
    "cupim.roer": ("entity.zombie.attack_wooden_door", "Algo rói madeira", "Something gnaws wood"),
    "polvo.roubo": ("entity.item.pickup", "Algo foi surrupiado", "Something was snatched"),
    "candeia.pulso": ("block.amethyst_block.chime", "Candeia pulsa", "Candle jelly pulses"),
    "viagem.nevoa": ("block.conduit.activate", "Névoa do mar", "Sea mist"),
}

# id, pai, icone, moldura, titulo (pt, en), descricao (pt, en), gatilho, condicoes, extra
def tem(item):
    return "minecraft:inventory_changed", {"items": [{"items": v(item)}]}


def matou(tipo):
    return "minecraft:player_killed_entity", {"entity": [{
        "condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": v(tipo)}}]}


CONQUISTAS = [
    ("raiz", None, "carta_nautica", "task", ("Quebra-mar", "Breakwater"),
     ("Há um arquipélago onde ninguém mais atende à porta.", "An archipelago where no one answers the door."),
     tem("carta_nautica"), {}),
    ("chegar", "raiz", "mc:oak_boat", "task", ("Terra à vista", "Land ho"),
     ("Navegue até Vŭlnolom.", "Sail to Vŭlnolom."),
     ("minecraft:changed_dimension", {"to": f"{NS}:vulnolom"}), {}),
    ("habitos", "chegar", "mascara_linho", "task", ("Hábitos de marinheiro", "Sailor habits"),
     ("Cubra o rosto antes que seja tarde.", "Cover your face before it is too late."), tem("mascara_linho"), {}),
    ("doente", "chegar", "termometro", "task", ("Você não parece bem", "You look unwell"),
     ("Sinta a Febre Pálida.", "Feel the Pale Fever."),
     ("minecraft:effects_changed", {"effects": {f"{NS}:febre_palida": {}}}), {"hidden": True}),
    ("curado", "doente", "elixir_quatro_filhas", "goal", ("Quatro nomes esquecidos", "Four forgotten names"),
     ("Beba o Elixir das Quatro Filhas.", "Drink the Elixir of the Four Daughters."),
     ("minecraft:consume_item", {"item": {"items": v("elixir_quatro_filhas")}}), {}),
    ("registros", "chegar", "fragmento_registro", "task", ("Páginas roídas", "Gnawed pages"),
     ("Encontre um Fragmento de Registro.", "Find a Record Fragment."), tem("fragmento_registro"), {}),
    ("biblioteca", "registros", "mc:bookshelf", "task", ("Silêncio na biblioteca", "Quiet in the library"),
     ("Encontre a Biblioteca de Registros.", "Find the Library of Records."),
     ("minecraft:location", {"player": [{"condition": "minecraft:entity_properties", "entity": "this",
                                         "predicate": {"location": {"structures": f"{NS}:biblioteca_de_registros"}}}]}),
     {}),
    ("despejo", "chegar", "carapaca_inquilino", "task", ("Ordem de despejo", "Eviction notice"),
     ("Desaloje um Caranguejo-Inquilino.", "Evict a Tenant Crab."), matou("caranguejo_inquilino"), {}),
    ("perola", "despejo", "perola_bravovento", "task", ("Mergulhador de Bravovento", "Bravovento diver"),
     ("Consiga uma pérola.", "Get a pearl."), tem("perola_bravovento"), {}),
    ("apito", "perola", "apito_contramestre", "goal", ("Todos a bordo", "All aboard"),
     ("Faça o Apito do Contramestre.", "Craft the Boatswain's Whistle."), tem("apito_contramestre"), {}),
    ("nau", "apito", "ancora_nau_errante", "challenge", ("O que o mar guardou", "What the sea kept"),
     ("Afunde a Nau Errante.", "Sink the Wandering Ship."), matou("nau_errante"),
     {"rewards": {"experience": 1000}}),
    ("garrafa", "nau", "garrafa_navio", "goal", ("Capitão engarrafado", "Bottled captain"),
     ("Leve o Navio na Garrafa.", "Take the Ship in a Bottle."), tem("garrafa_navio"), {}),
]


def textos():
    pt, en = {}, {}

    def t(chave, par):
        pt[chave], en[chave] = par

    for k, par in ITENS.items():
        t(f"item.{NS}.{k}", par)
    for k, par in BLOCOS.items():
        t(f"block.{NS}.{k}", par)
    for k, par in ENTIDADES.items():
        t(f"entity.{NS}.{k}", par)
    for k, par in DICAS.items():
        t(f"item.{NS}.{k}.dica", par)
    for k, par in TEXTOS.items():
        t(k, par)
    for i, (titulo, texto) in enumerate(REGISTROS, 1):
        t(f"registro.{NS}.{i}.titulo", titulo)
        t(f"registro.{NS}.{i}.texto", texto)
    for k, (_, a, b) in SONS.items():
        t(f"subtitles.{NS}.{k}", (a, b))
    for nome, _, _, _, titulo, desc, _, _ in CONQUISTAS:
        t(f"advancements.{NS}.{nome}.title", titulo)
        t(f"advancements.{NS}.{nome}.description", desc)
    salvar(ASSETS / "lang/pt_br.json", pt)
    salvar(ASSETS / "lang/en_us.json", en)
    salvar(ASSETS / "sounds.json", {k: {"subtitle": f"subtitles.{NS}.{k}",
                                        "sounds": [{"name": f"minecraft:{ev}", "type": "event"}]}
                                    for k, (ev, _, _) in SONS.items()})


def conquistas():
    for nome, pai, icone, moldura, _, _, (gatilho, condicoes), extra in CONQUISTAS:
        obj = {"display": {"icon": {"id": v(icone), "count": 1},
                           "title": {"translate": f"advancements.{NS}.{nome}.title"},
                           "description": {"translate": f"advancements.{NS}.{nome}.description"},
                           "frame": moldura, "announce_to_chat": pai is not None,
                           "show_toast": True, "hidden": extra.get("hidden", False)},
               "criteria": {"feito": {"trigger": gatilho, "conditions": condicoes}},
               "requirements": [["feito"]]}
        if pai:
            obj["parent"] = f"{NS}:{pai}"
        else:
            obj["display"]["background"] = "minecraft:textures/block/dark_prismarine.png"
        if "rewards" in extra:
            obj["rewards"] = extra["rewards"]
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


def assar(cru, pronto):
    for tipo, sufixo, tempo in (("smelting", "fornalha", 200), ("smoking", "defumador", 100),
                                ("campfire_cooking", "fogueira", 600)):
        receita(f"{pronto}_{sufixo}", {"type": f"minecraft:{tipo}", "category": "food", "ingredient": ing(cru),
                                       "result": {"id": v(pronto)}, "experience": 0.35, "cookingtime": tempo})


def receitas():
    moldada("linho", ["###"], {"#": "mc:string"}, 2)
    moldada("mascara_linho", ["s#s"], {"s": "mc:string", "#": "linho"}, categoria="equipment")
    solta("luvas_marinheiro", ["mc:leather", "mc:leather", "linho", "linho"], categoria="equipment")
    moldada("chapeu_navegante", [" W ", "WBW"], {"W": "mc:wheat", "B": "mc:blue_dye"}, categoria="equipment")
    moldada("casaco_navegante", ["# #", "#B#", "#G#"],
            {"#": "linho", "B": "mc:blue_dye", "G": "mc:gold_nugget"}, categoria="equipment")
    moldada("calcas_navegante", ["#L#", "# #", "# #"], {"#": "linho", "L": "mc:leather"}, categoria="equipment")
    moldada("botas_navegante", ["L L", "# #"], {"L": "mc:leather", "#": "linho"}, categoria="equipment")
    for nome, padrao in (("elmo_carapaca", ["###", "# #"]), ("peitoral_carapaca", ["# #", "###", "###"]),
                         ("perneiras_carapaca", ["###", "# #", "# #"]), ("botas_carapaca", ["# #", "# #"])):
        moldada(nome, padrao, {"#": "carapaca_inquilino"}, categoria="equipment")
    moldada("facao_mandibula", ["M", "M", "S"], {"M": "mandibula_cupim", "S": "mc:stick"}, categoria="equipment")
    moldada("termometro", ["  G", " G ", "R  "], {"G": "mc:glass_pane", "R": "mc:redstone"})
    solta("carta_nautica", ["mc:compass", "mc:paper", "mc:paper", "mc:paper", "mc:ink_sac", "mc:blue_dye"])
    moldada("apito_contramestre", ["CPC", "JGM"], {"C": "carapaca_inquilino", "P": "perola_bravovento",
            "J": "gel_candeia", "G": "mc:gold_ingot", "M": "mandibula_cupim"})
    solta("cha_erva_alva", ["erva_alva", "erva_alva", "mc:glass_bottle"], categoria="misc")
    moldada("elixir_quatro_filhas", [" F ", "JCP", " A "], {"F": "fruta_lume", "J": "gel_candeia",
            "C": "cha_erva_alva", "P": "perola_bravovento", "A": "erva_alva"})
    solta("semente_grao", ["grao_belamavia"], 2)
    moldada("pao_colheita", ["###"], {"#": "grao_belamavia"})
    solta("tigela_colheita", ["mc:bowl", "grao_belamavia", "fruta_lume", "mc:carrot", "#mc:fishes"])
    solta("caldeirada_porto", ["mc:bowl", "carne_caranguejo_cozida", "tentaculo_grelhado", "mc:potato",
                               "mc:dried_kelp"])
    assar("carne_caranguejo_crua", "carne_caranguejo_cozida")
    assar("tentaculo_cru", "tentaculo_grelhado")
    for cor, tinta in (("vermelho", "red"), ("laranja", "orange"), ("verde", "green")):
        moldada(f"estuque_{cor}", ["###", "#D#", "###"], {"#": "mc:sandstone", "D": f"mc:{tinta}_dye"}, 8,
                categoria="building")
    moldada("trelica_belamavia", ["S S", " S ", "S S"], {"S": "mc:stick"}, 4, categoria="building")
    moldada("argila_perolada", ["###", "#P#", "###"], {"#": "mc:clay", "P": "perola_bravovento"}, 8,
            categoria="building")
    moldada("pedra_caiada", ["###", "#B#", "###"], {"#": "mc:cobblestone", "B": "mc:bone_meal"}, 8,
            categoria="building")
    moldada("lanterna_candeia", ["NNN", "NGN", "NNN"], {"N": "mc:iron_nugget", "G": "gel_candeia"})


# ================================================================== saques
def qtd(a, b=None):
    n = a if b is None else {"type": "minecraft:uniform", "min": a, "max": b}
    return {"function": "minecraft:set_count", "count": n}


PILHAGEM = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}
SUSPEITO = {"function": "minecraft:set_components", "components": {f"{NS}:procedencia_desconhecida": True}}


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


def chance(base, por_nivel=0.02):
    return [{"condition": "minecraft:killed_by_player"},
            {"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
             "unenchanted_chance": base,
             "enchanted_chance": {"type": "minecraft:linear", "base": base + por_nivel,
                                  "per_level_above_first": por_nivel}}]


def paginas():
    return [entrada("fragmento_registro", 1, {"function": "minecraft:set_components",
                                              "components": {f"{NS}:pagina": i}})
            for i in range(1, len(REGISTROS) + 1)]


def saque(caminho, tipo, *reservas):
    salvar(DATA / NS / f"loot_table/{caminho}.json", {"type": f"minecraft:{tipo}", "pools": list(reservas)})


def mapa_do_porto():
    return entrada("mc:map", 1, {"function": "minecraft:exploration_map",
                                 "destination": f"{NS}:nos_mapas_do_porto", "decoration": "minecraft:red_x",
                                 "zoom": 2, "search_radius": 100, "skip_existing_chunks": False},
                   {"function": "minecraft:set_name", "target": "item_name",
                    "name": {"translate": "entity.vulnolom.nau_errante"}})


def saques():
    saque("entities/caranguejo_inquilino", "entity",
          reserva([entrada("carapaca_inquilino", 1, qtd(0, 2), PILHAGEM)]),
          reserva([entrada("carne_caranguejo_crua", 1, qtd(0, 2), PILHAGEM)]),
          # Os "pertences" que ficaram dentro da casca.
          reserva([entrada("conserva_esquecida", 6, SUSPEITO), entrada("linho", 6, qtd(1, 2)),
                   entrada("mc:gold_nugget", 6, qtd(1, 4)), entrada("perola_bravovento", 2), nada(30)]))
    saque("entities/polvo_gatuno", "entity",
          reserva([entrada("tentaculo_cru", 1, qtd(1, 2), PILHAGEM)]),
          reserva([entrada("mc:ink_sac", 1, qtd(0, 2), PILHAGEM)]),
          reserva([entrada("perola_bravovento")], condicoes=chance(0.06)))
    saque("entities/cupim_arquivista", "entity",
          reserva([entrada("mandibula_cupim", 1, qtd(0, 1), PILHAGEM)]),
          reserva([entrada("mc:paper", 1, qtd(0, 2), PILHAGEM)]),
          reserva(paginas(), condicoes=chance(0.10)))
    saque("entities/agua_viva_candeia", "entity",
          reserva([entrada("gel_candeia", 1, qtd(0, 2), PILHAGEM)]))

    erva = entrada("erva_alva", 5, qtd(1, 3))
    saque("chests/casa_belamaviana", "chest",
          reserva([entrada("linho", 8, qtd(1, 3)), entrada("grao_belamavia", 8, qtd(1, 4)),
                   entrada("semente_grao", 6, qtd(1, 3)), entrada("fruta_lume", 6, qtd(1, 2)), erva,
                   entrada("mc:bread", 4, qtd(1, 2), SUSPEITO), entrada("conserva_esquecida", 4, SUSPEITO),
                   entrada("mc:emerald", 3, qtd(1, 3))], rolls=(3, 6)),
          reserva([entrada("mascara_linho", 2), entrada("cha_erva_alva", 2), nada(8)]),
          reserva(paginas() + [nada(50)]))
    saque("chests/biblioteca", "chest",
          reserva(paginas(), rolls=(2, 4)),
          reserva([entrada("mc:paper", 10, qtd(2, 6)), entrada("mc:book", 6, qtd(1, 3)),
                   entrada("mc:ink_sac", 3, qtd(1, 3)), erva, entrada("cha_erva_alva", 3)], rolls=(2, 5)),
          reserva([entrada("elixir_quatro_filhas", 1), nada(9)]))
    saque("chests/mercado", "chest",
          reserva([entrada("conserva_esquecida", 8, SUSPEITO), entrada("semente_grao", 6, qtd(2, 5)),
                   entrada("fruta_lume", 6, qtd(1, 4)), entrada("grao_belamavia", 8, qtd(2, 6)),
                   entrada("linho", 6, qtd(2, 4)), entrada("mc:emerald", 3, qtd(1, 4)),
                   entrada("mc:gold_ingot", 2, qtd(1, 2))], rolls=(4, 7)))
    saque("chests/horta", "chest",
          reserva([entrada("semente_grao", 8, qtd(2, 6)), entrada("mc:wheat_seeds", 6, qtd(2, 5)),
                   entrada("mc:carrot", 5, qtd(1, 4)), erva, entrada("mc:bone_meal", 5, qtd(2, 6))],
                  rolls=(3, 5)))
    saque("chests/casa_bravovento", "chest",
          reserva([entrada("linho", 8, qtd(1, 3)), entrada("mc:cooked_cod", 6, qtd(1, 3), SUSPEITO),
                   entrada("conserva_esquecida", 6, SUSPEITO), entrada("mc:gold_nugget", 6, qtd(2, 7)),
                   entrada("mc:string", 5, qtd(2, 5)), entrada("cha_erva_alva", 2)], rolls=(3, 5)),
          reserva([entrada("perola_bravovento", 4), entrada("chapeu_navegante", 2), entrada("luvas_marinheiro", 1),
                   nada(7)]))
    saque("chests/bar", "chest",
          reserva([entrada("mc:glass_bottle", 8, qtd(1, 4)), entrada("mc:bread", 6, qtd(1, 3), SUSPEITO),
                   entrada("carne_caranguejo_cozida", 5, qtd(1, 2), SUSPEITO),
                   entrada("caldeirada_porto", 3, SUSPEITO), entrada("conserva_esquecida", 5, SUSPEITO),
                   entrada("mc:gold_nugget", 5, qtd(3, 9))], rolls=(3, 6)),
          reserva([entrada("luvas_marinheiro", 1), nada(3)]),
          reserva([mapa_do_porto(), nada(2)]))
    saque("chests/deque", "chest",
          reserva([entrada("mc:string", 8, qtd(2, 6)), entrada("mc:kelp", 6, qtd(2, 8)),
                   entrada("mc:fishing_rod", 3), entrada("mc:cod", 5, qtd(1, 4), SUSPEITO),
                   entrada("linho", 6, qtd(1, 3)), entrada("mc:iron_nugget", 5, qtd(2, 8))], rolls=(2, 5)),
          reserva([entrada("carta_nautica", 1), entrada("casaco_navegante", 1), entrada("botas_navegante", 1),
                   nada(12)]),
          reserva([mapa_do_porto(), nada(1)]))
    saque("chests/porto_da_nau", "chest",
          reserva([entrada("cha_erva_alva", 1, qtd(2, 4))]),
          reserva([entrada("elixir_quatro_filhas")]),
          reserva([entrada("linho", 4, qtd(2, 6)), entrada("perola_bravovento", 4, qtd(1, 3)),
                   entrada("mandibula_cupim", 2), entrada("gel_candeia", 2),
                   entrada("mc:gold_ingot", 3, qtd(2, 5))], rolls=(3, 5)),
          reserva([entrada("fragmento_registro", 1, {"function": "minecraft:set_components",
                                                     "components": {f"{NS}:pagina": 10}})]))

    # Blocos
    sobrevive = [{"condition": "minecraft:survives_explosion"}]

    def bloco(nome, *reservas):
        saque(f"blocks/{nome}", "block", *reservas)

    for n in ("estuque_vermelho", "estuque_laranja", "estuque_verde", "trelica_belamavia", "argila_perolada",
              "pedra_caiada", "erva_alva", "sino_nau", "lanterna_candeia"):
        bloco(n, reserva([entrada(n)], condicoes=sobrevive))
    seda = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    bloco("cupinzeiro", reserva([entrada("cupinzeiro")], condicoes=[seda]))
    bloco("ostra", reserva([{"type": "minecraft:alternatives", "children": [
        dict(entrada("ostra"), conditions=[seda]),
        dict(entrada("perola_bravovento"), conditions=[
            {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune",
             "chances": [0.2, 0.25, 0.32, 0.4]}])]}]))

    def idade(bloco_id, valor):
        return {"condition": "minecraft:block_state_property", "block": v(bloco_id),
                "properties": {"age": str(valor)}}

    bloco("arbusto_lume", reserva([entrada("arbusto_lume")], condicoes=sobrevive),
          reserva([entrada("fruta_lume", 1, qtd(1, 2))], condicoes=[idade("arbusto_lume", 2)]))
    fortuna = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune",
               "formula": "minecraft:binomial_with_bonus_count", "parameters": {"extra": 3, "probability": 0.5714286}}
    bloco("cultivo_grao",
          reserva([{"type": "minecraft:alternatives", "children": [
              dict(entrada("grao_belamavia", 1, qtd(1, 2)), conditions=[idade("cultivo_grao", 7)]),
              entrada("semente_grao")]}]),
          reserva([entrada("semente_grao", 1, fortuna)], condicoes=[idade("cultivo_grao", 7)]))


# ================================================================== etiquetas e dano
def etiqueta(namespace, caminho, valores):
    salvar(DATA / namespace / f"tags/{caminho}.json", {"values": [v(x) for x in valores]})


def etiquetas():
    etiqueta("minecraft", "block/mineable/pickaxe", ["estuque_vermelho", "estuque_laranja", "estuque_verde",
             "argila_perolada", "pedra_caiada", "sino_nau", "lanterna_candeia", "ostra"])
    etiqueta("minecraft", "block/mineable/axe", ["trelica_belamavia"])
    etiqueta("minecraft", "block/mineable/shovel", ["cupinzeiro"])
    etiqueta("minecraft", "block/needs_iron_tool", ["sino_nau"])
    etiqueta("minecraft", "block/crops", ["cultivo_grao"])
    etiqueta("minecraft", "entity_type/can_breathe_under_water",
             ["polvo_gatuno", "agua_viva_candeia", "nau_errante", "caranguejo_inquilino"])
    etiqueta(NS, "entity_type/sangue_quente", [f"mc:{n}" for n in (
        "cow mooshroom pig sheep chicken horse donkey mule llama trader_llama wolf cat ocelot rabbit fox goat "
        "panda polar_bear parrot bat camel armadillo villager wandering_trader pillager vindicator evoker witch "
        "illusioner piglin piglin_brute hoglin").split()])
    etiqueta("minecraft", "item/head_armor", ["mascara_linho", "chapeu_navegante", "elmo_carapaca"])
    etiqueta("minecraft", "item/chest_armor", ["casaco_navegante", "peitoral_carapaca"])
    etiqueta("minecraft", "item/leg_armor", ["calcas_navegante", "perneiras_carapaca"])
    etiqueta("minecraft", "item/foot_armor", ["botas_navegante", "botas_carapaca"])
    etiqueta("minecraft", "item/swords", ["facao_mandibula", "ancora_nau_errante"])
    for tag in ("bypasses_armor", "bypasses_enchantments", "bypasses_resistance", "no_knockback",
                "bypasses_shield"):
        etiqueta("minecraft", f"damage_type/{tag}", ["febre_palida"])
    salvar(DATA / NS / "damage_type/febre_palida.json",
           {"message_id": "vulnolom.febre_palida", "scaling": "never", "exhaustion": 0.0})


if __name__ == "__main__":
    modelos()
    textos()
    conquistas()
    receitas()
    saques()
    etiquetas()
    print("dados gerados")
