# Vŭlnolom: A Febre Pálida

Mod para **Minecraft 1.21.1 / NeoForge 21.1.x**, versão 1.1.0.

> Versão 1.1.0. Faça um teste em um mundo novo antes de levar para o server. O `.jar` pronto fica em **Releases**.

## Como compilar

**Pelo GitHub (não precisa instalar nada):**
1. Crie um repositório e envie o conteúdo desta pasta (incluindo a pasta oculta `.github`).
2. Abra a aba **Actions** e espere "Compilar o mod" terminar.
3. Baixe o artefato `vulnolom-jar`.

**No PC:** instale o Java 21 (JDK) e, dentro da pasta, rode `gradlew.bat build` (Windows) ou `./gradlew build` (Linux/Mac). O mod sai em `build/libs/vulnolom-1.1.0.jar`. Para testar direto: `gradlew runClient`.

## Como instalar

Instale o NeoForge 21.1.x e coloque o `.jar` na pasta `mods`, **no servidor e em cada jogador**.

Se vier da primeira versão, **crie um mundo novo**: aquele mundo tinha uma dimensão própria que não existe mais e pode não abrir. As estruturas só aparecem em áreas ainda não exploradas.

## Onde encontrar

Tudo fica no mundo normal.

| Estrutura | Biomas | Comando |
|---|---|---|
| Aldeia Belamaviana | selva, savana, planície | `/locate structure vulnolom:aldeia_belamaviana` |
| Biblioteca de Registros | floresta, selva, planície, campina | `/locate structure vulnolom:biblioteca_de_registros` |
| Porto de Bravovento | praia, pântano, planície | `/locate structure vulnolom:porto_de_bravovento` |
| Porto da Nau (chefe) | oceano | `/locate structure vulnolom:porto_da_nau` |

Os baús dos bares e deques de Bravovento podem ter um mapa para o Porto da Nau.

## A Febre Pálida

| Estágio | O que acontece |
|---|---|
| Incubação | Quase silenciosa (às vezes uma tosse), já transmite |
| Enfraquecimento | Tosse, lentidão, golpes fracos, mais fome |
| Declínio | Vida máxima cai aos poucos, cura reduzida |
| Morte | O jogador deixa um corpo que se decompõe em 3 dias; animais somem |

- **Contágio:** pelo ar (perto e à vista), por comida de procedência desconhecida e ao abrir pela primeira vez os baús das ruínas.
- **Proteção:** máscara de linho, luvas (mão secundária) ou o conjunto de navegante. Reduzem o risco, nunca zeram.
- **Higiene:** lave o item suspeito jogando na água ou usando em um caldeirão com água.
- **Termômetro:** mede a sua febre ou a de outra pessoa.
- **Chá de Erva-Alva:** adia a doença por 5 minutos.
- **Elixir das Quatro Filhas:** cura e imuniza por 20 minutos.

## Criaturas

São raras de propósito: aparecem perto de você no bioma certo (leva um minuto ou dois) e só há uma de cada tipo por região. Para mais ou menos bichos, mude `frequenciaDasCriaturas` na configuração.

| Criatura | Onde | Mecânica | Dá |
|---|---|---|---|
| Caranguejo-Inquilino | praias | Esconde-se na casca: machado em barril e baú, picareta em vaso | Carapaça, carne |
| Polvo Gatuno | oceanos mornos | Rouba o item da mão ou da cabeça e foge. Bata para recuperar | Tentáculo, às vezes chapéu |
| Cupim Arquivista | selvas e cupinzeiros | Rói madeira | Mandíbula, páginas de registro |
| Água-Viva Candeia | oceano, à noite | Ao apanhar, faz tudo ao redor brilhar | Gel (também com frasco de vidro) |

## O chefe: A Nau Errante

Um caranguejo gigante que veste um dos navios desaparecidos de Bravovento. **900 de vida** (o Dragão tem 200 e o Wither 300), armadura pesada, no máximo 30 de dano por golpe, e mais resistente a cada jogador extra.

**Como chamar:** crie o **Apito do Contramestre** (2 carapaças, pérola, gel de candeia, lingote de ouro e mandíbula) e use no **Sino do Porto**.

1. **Canhões, âncora e investida.** Projéteis causam metade do dano. Esconda-se atrás de algo sólido para a âncora errar.
2. **Abaixo de 66%:** chama a tripulação, atira mais rápido e salta criando maré.
3. **Abaixo de 33%:** abandona o navio, fica mais rápida e faz chover destroços.

**Dica:** faça a investida bater em um pilar. A Nau fica atordoada e leva 60% a mais de dano. Se todos saírem de perto por 30 segundos, ela se recupera.

## Recompensas

- **Âncora da Nau Errante:** inquebrável. Clique direito lança a âncora (puxa inimigos ou puxa você). Agachado, salta e desce com onda de choque. Sem dano de queda.
## Também no mod

Armaduras de linho, navegante e carapaça; Facão de Mandíbula; Pão da Colheita, Tigela do Dia da Colheita, Caldeirada do Porto, Fruta-Lume e outras comidas; estuques nas cores de Belamavia, treliça, argila perolada, pedra caiada, lanterna de candeia; 11 fragmentos de registro e 11 conquistas. As receitas aparecem no livro de receitas ou no JEI.

## Para quem administra o RP

Comandos (precisam de permissão de operador):

```
/febrepalida status <jogador>
/febrepalida infectar <jogadores> [1-3]
/febrepalida curar <jogadores>
/febrepalida imunizar <jogadores> <segundos>
```

- `/gamerule vulnolomContagio false` impede novas infecções (útil fora de eventos).
- Configurações em `<mundo>/serverconfig/vulnolom-server.toml`: duração dos estágios, chances de contágio, `febrePodeMatar`, `curaHabilitada`, `animaisAdoecem` (desligado, para não matar fazendas), `cadaveres`, `cupimRoiBlocos`, `frequenciaDasCriaturas` e `vidaNauErrante` (até 1024).
- Para RP, considere `febrePodeMatar = false` até combinar a morte de personagens.

## Invenções que não estão na lore original

Revise antes de tratar como canônico:

- o Elixir das Quatro Filhas e o chá de erva-alva;
- o chefe ser um dos navios desaparecidos de Bravovento;
- o texto dos fragmentos de registro;
- as criaturas e o Porto da Nau.

Na lore, Vŭlnolom é um arquipélago separado. No mod, as ruínas ficam espalhadas pelo mundo normal.

Fonte Branca não aparece no mod, porque ainda não foi escrita.

## Observações

- Os sons usam áudios do próprio Minecraft. Dá para trocar por resource pack.
- Os modelos, texturas, estruturas e dados são gerados pelos scripts em `tools/` (Python com Pillow e NumPy).
- Licença: All Rights Reserved. Altere em `gradle.properties` se quiser outra.
