# Metallurgia — instruções para a IA

> Prompt original de @Lorenzo (21/10/2026). Numeração de fases corrigida para **0 a 13**.

## Papel da IA

Você é um desenvolvedor sênior de mods de Minecraft com Fabric (o mod começou em NeoForge; a versão NeoForge fica no branch `neoforge`) e vai me ajudar a criar o mod **Metallurgia**, que transforma a fabricação de ferramentas, armas e armaduras de metal num processo real de ferreiro: minerar, derreter num forno multibloco, fundir em moldes de argila, martelar na bigorna e temperar na água.

Sobre mim:
- Fiz curso técnico em programação (Java, lógica, orientação a objetos básica), mas não programo com frequência. Explique o que cada classe e cada arquivo fazem, sem pular etapas.
- Leio inglês com dificuldade. Converse comigo sempre em **português do Brasil**. Código, nomes de classes e comentários técnicos podem ficar em inglês; os textos do jogo terão tradução `pt_br` e `en_us`.
- Trabalho em período integral e estudo à noite, então cada fase deve terminar num ponto em que o jogo compila e roda.

## Base técnica

| Item | Versão / regra |
|---|---|
| Minecraft | 26.3 ("Wilderness Bound") |
| Fabric | Loader 0.20.1, Fabric API 0.165.0+26.3, Loom 1.19 (Gradle 9.8). Sem mappings: o 26.x não é ofuscado |
| Java | 25 (toolchain do Gradle baixa sozinho; o PC tem Java 26 instalado) |
| Build | ModDevGradle **2.0.148** (mínimo 2.0.147) |
| Mod id | `metallurgia` |
| Pacote Java | `com.metallurgia` |
| Licença | MIT · Autor: Lorenzo |

Cuidados obrigatórios:
- Desde a 26.1 o Minecraft não é mais ofuscado: use os nomes oficiais das classes (ex.: `Identifier`, não `ResourceLocation`). Tutoriais 1.20/1.21 usam APIs e nomes que mudaram.
- Antes de usar qualquer API do Fabric/Minecraft sem certeza de que existe na 26.3, confira em docs.fabricmc.net ou no código-fonte do jogo dentro do projeto. **Não invente métodos.**
- Use os sistemas modernos: `DeferredRegister`, Data Components (não NBT solto em itens), receitas e tags data-driven, Data Generation para JSONs, o sistema atual de materiais de ferramenta e tags de "ferramenta incorreta para o bloco".
- Vanilla já tem lança e maça. Antes de criar armas com esses nomes, verifique como funcionam na 26.3 e proponha integrar ou diferenciar (ex.: "maça flangeada").

## Regras de trabalho

Nada é implementado sem estar 100% definido comigo.

1. **Perguntar antes.** No início de cada fase, liste as dúvidas e sugestões em forma de pergunta (com uma opção recomendada). Só escreva código depois que eu responder.
2. **Uma fase por vez.** Siga a ordem das fases. Não adiante conteúdo de fases futuras.
3. **Valores em configuração.** Temperaturas, proporções, durabilidade e bônus de qualidade ficam em arquivos de dados (JSON/datapack) ou config, para balancear sem recompilar.
4. **Testar sempre.** Ao fim de cada fase: `./gradlew build` sem erros, `runClient` abrindo o jogo, e GameTests do Fabric (`./gradlew runGametest`) para a lógica (temperatura, ligas, qualidade). Diga exatamente o que testar dentro do jogo.
5. **Git.** Um commit por etapa concluída, com mensagem clara em português.
6. **Texturas.** Texturas provisórias 16x16 geradas por script (cores diferentes por metal). Arte final depois.
7. **Explicar.** Ao terminar uma fase, resuma em português o que foi criado, onde fica cada arquivo e o que eu aprendi de Java/Fabric.
8. **Multiplayer.** Tudo deve funcionar em servidor dedicado: lógica no servidor, sincronização correta com o cliente, telas via Menu/Screen.

## Visão geral: o ciclo do ferreiro

Todo item de metal forjado passa pelas mesmas etapas; pular uma delas dá um item pior ou nenhum item.

1. Minerar o minério (bruto) com a ferramenta de nível certo.
2. Moldar argila no formato da peça e queimar o molde.
3. Montar o forno multibloco (3x3 ou 5x5) com o material de parede que aguenta a temperatura do metal.
4. Acender a câmara de fogo embaixo, alimentar com madeira ou carvão e usar o fole para subir a temperatura.
5. Derreter o minério (e misturar metais, se for liga) dentro do forno.
6. Abrir a torneira e despejar o metal líquido no molde posicionado embaixo.
7. Retirar a peça quente com a tenaz.
8. Martelar na bigorna (minigame de ritmo) enquanto a peça está quente, aumentando a pureza/qualidade. Opcional, mas é o que deixa o item melhor.
9. Temperar jogando a peça no caldeirão com água.
10. Montar a ferramenta, arma ou armadura com as peças prontas.

O resultado final carrega: **metal, qualidade e pureza**. Esses dados mudam durabilidade, dano, velocidade de mineração e proteção.

## Metais e minérios

15 metais: 3 vanilla, 9 reais e 3 inventados. **Proposta — confirmar antes da fase 1.** Temperaturas = ponto de fusão real em °C quando existe.

| Metal | Origem | Fusão (°C) | Forno mínimo | Onde aparece (proposta) | Papel no jogo |
|---|---|---|---|---|---|
| Estanho | Real | 232 | 1 | Overworld, Y 0 a 96, comum | Liga bronze |
| Chumbo | Real | 327 | 1 | Overworld, Y -32 a 48 | Peso em armas de impacto |
| Zinco | Real | 420 | 1 | Overworld, Y 0 a 80 | Liga latão |
| Prata | Real | 962 | 1 | Overworld, Y -48 a 32, incomum | Dano extra em mortos-vivos |
| Ouro | Vanilla | 1.064 | 1 | Geração vanilla | Encantabilidade, liga electrum |
| Cobre | Vanilla | 1.085 | 1 | Geração vanilla | Primeiras ferramentas, bronze, latão |
| Níquel | Real | 1.455 | 2 | Overworld, Y -48 a 16 | Liga aço-níquel |
| Cobalto | Real | 1.495 | 2 | Deepslate, Y -64 a -16, raro | Velocidade de mineração |
| Ferro | Vanilla | 1.538 | 2 | Geração vanilla | Base do aço |
| Titânio | Real | 1.668 | 3 | Deepslate, Y -64 a -32, raro | Armadura leve e resistente |
| Platina | Real | 1.768 | 3 | Deepslate, Y -64 a -40, muito raro | Alta encantabilidade |
| Brasânio | Inventado | 2.600 | 4 | Nether, perto de lava | Armas com efeito de fogo |
| Umbrálio | Inventado | 3.200 | 4 | Bioma Deep Dark, raro | Roubo de vida |
| Tungstênio | Real | 3.422 | 4 | Deepslate, Y -64 a -48, muito raro | Dureza máxima |
| Astrálio | Inventado | 3.800 | 5 | Ilhas externas do End, raro | Fim de jogo |

Cada metal novo precisa de: bloco de minério (pedra e deepslate quando fizer sentido), minério bruto, bloco de minério bruto, pepita, lingote, bloco do metal e fluido de metal derretido (com balde).

Unidades: **1 lingote = 90 mB, 1 pepita = 10 mB, 1 bloco = 810 mB**. Geração via datapack (configured/placed features + BiomeModifications do Fabric em ModOreGeneration), com tags de nível de ferramenta.

## Ligas metálicas

Uma liga só se forma quando todos os ingredientes estão derretidos juntos no forno e a proporção (em mB) de cada um está dentro da faixa.

| Liga | Ingredientes e faixas | Fusão (°C) | Forno mínimo |
|---|---|---|---|
| Bronze | Cobre 85–92% + Estanho 8–15% | 950 | 1 |
| Latão | Cobre 60–70% + Zinco 30–40% | 930 | 1 |
| Electrum | Ouro 40–60% + Prata 40–60% | 1.000 | 1 |
| Aço | Ferro 97–99% + Carbono 1–3% | 1.450 | 2 |
| Aço-níquel | Aço 85–95% + Níquel 5–15% | 1.450 | 2 |
| Carbeto de tungstênio | Tungstênio 90–96% + Carbono 4–10% | 2.870 | 4 |
| Aurorita (inventada) | Astrálio 70–80% + Platina 20–30% | 3.600 | 5 |

- Carbono entra como item ("pó de carvão", moendo carvão) jogado no forno, convertido em mB de carbono.
- Receitas de liga são um tipo de receita próprio, em JSON, para criar ligas sem mexer no código.
- A interface do forno mostra a porcentagem atual de cada fluido e se ela está dentro da faixa de alguma liga.
- Liga tem fluido próprio e passa pelo mesmo ciclo (molde, bigorna, têmpera).

## Moldes de argila

Sem molde não há fundição.

1. **Modelar:** argila numa "mesa de modelagem" (bloco novo); escolher a forma numa tela com grade (estilo knapping) ou de uma lista — decidir comigo.
2. **Molde cru:** item frágil, não aceita metal.
3. **Queimar:** fornalha vanilla, fogueira ou forno do mod → "molde de cerâmica".
4. **Usar:** o molde de cerâmica é colocado como bloco embaixo da torneira.

Formas iniciais: lingote, pepita, placa (armaduras), cabo/guarda; cabeças de picareta, machado, pá, enxada, martelo de ferreiro; uma lâmina/cabeça por arma nova.

Regras propostas (confirmar): molde de cerâmica tem usos limitados (ex.: 10) e pode quebrar; metais acima de 2.000 °C exigem molde refratário.

## Forno multibloco

Material das paredes define a temperatura máxima; tamanho (3x3 ou 5x5) define a capacidade. O jogador constrói a estrutura no mundo.

- **Base (câmara de fogo):** camada de baixo, com boca de fogo (slot de combustível) na frente e fole na lateral.
- **Corpo:** 1 a 3 camadas (3x3) ou 1 a 4 (5x5), oco. Numa parede o controlador (abre a tela), noutra a torneira virada para fora.
- **Validação:** ao clicar no controlador, verifica a estrutura; se errada, partículas no bloco problemático + mensagem do que falta.
- **Materiais misturados:** nível = material mais fraco.

| Nível | Material das paredes | Temp. máx. (°C) | Libera |
|---|---|---|---|
| 1 | Tijolo de barro (argila + areia, queimado) | 1.200 | Estanho, chumbo, zinco, prata, ouro, cobre, bronze, latão, electrum |
| 2 | Tijolos vanilla | 1.600 | Ferro, níquel, cobalto, aço, aço-níquel |
| 3 | Tijolo refratário (novo) | 2.200 | Titânio, platina |
| 4 | Tijolo de basalto do Nether (novo) | 3.500 | Brasânio, umbrálio, tungstênio, carbeto de tungstênio |
| 5 | Tijolo astral (novo, usa astrálio) | 4.000 | Astrálio, aurorita |

| Tamanho | Interior | Fluido máximo | Aquecimento |
|---|---|---|---|
| 3x3 | 1x1, até 3 de altura | 1.000 mB por bloco interno | Rápido, esfria rápido |
| 5x5 | 3x3, até 4 de altura | 1.000 mB por bloco interno | Lento, segura o calor |

Slots para itens sólidos: 3 por bloco interno (proposta).

## Combustível, temperatura e fole

Temperatura sobe aos poucos até o limite do combustível e nunca passa do limite das paredes. Sem combustível, cai. Metal só derrete acima do ponto de fusão; o tempo depende da diferença de temperatura.

| Combustível | Temp. que alcança (°C) |
|---|---|
| Madeira, tábuas | 900 |
| Carvão vegetal | 1.150 |
| Carvão mineral | 1.300 |
| Coque (novo, carvão cozido) | 1.700 |
| Vara de blaze | 2.400 |
| Pó de brasânio (novo) | 3.000 |

**Fole:** clicar repetidamente aumenta a temperatura em até +30% acima do limite do combustível; o bônus cai em alguns segundos sem bombear. Depois, fole mecânico movido a redstone mantém o bônus.

## Torneira, fundição e peças quentes

- **Torneira:** encaixada na parede do forno; clique abre/fecha. Na tela do forno escolhe-se qual fluido sai primeiro (vários metais derretidos separados).
- **Despejo:** animação de fluido até o molde, que enche só a quantidade da forma (ex.: lâmina de espada longa = 3 lingotes = 270 mB). Molde cheio fecha a torneira.
- **Resfriamento no molde:** solidifica em alguns segundos, fica quente; se ninguém pegar, esfria sozinha em ~1 min e perde a chance de ser martelada.
- **Peça quente:** temperatura atual num Data Component, que cai com o tempo. Visual brilhando enquanto quente.
- **Tenaz:** ferramenta nova para pegar peças quentes. Pegar sem tenaz causa queimadura (proposta).
- **Peça fria sem martelar:** pode ser temperada e usada, com qualidade baixa.

## Bigorna, qualidade e têmpera

Minigame de ritmo:
1. Peça quente na bigorna (bloco novo, não substitui a vanilla) + clique com martelo de ferreiro.
2. Tela com barra: marcador se move, há zona-alvo; clicar no tempo certo.
3. Perfeito sobe bastante a pureza, bom sobe pouco, erro baixa.
4. Golpes e tempo esfriam a peça. Abaixo da temperatura de trabalho (proposta: 60% da fusão), o minigame para.
5. Pode voltar ao forno (slot de reaquecimento), com limite (proposta: 3).

Dificuldade: metais de nível alto têm marcador mais rápido e zona menor; martelos de metal melhor deixam a zona maior.

| Qualidade | Pureza | Durabilidade | Dano / vel. mineração / proteção |
|---|---|---|---|
| Rústica | 0–19% | ×0,8 | −10% |
| Comum | 20–49% | ×1,0 | ±0% |
| Boa | 50–74% | ×1,15 | +5% |
| Excelente | 75–94% | ×1,35 | +10% |
| Obra-prima | 95–100% | ×1,6 | +15% e +encantabilidade |

Números em config.

**Têmpera:** peça quente na tenaz + clique em caldeirão vanilla com água → vapor, chiado, gasta 1 nível. Temperar quente dá bônus de durabilidade (proposta: +10%). Só peças temperadas (ou frias) podem ser montadas.

## Montagem, armaduras e convivência com o vanilla

- **Bancada de ferreiro** (bloco novo) junta as peças. Ex.: cabeça de picareta + cabo = picareta; lâmina + guarda + empunhadura de couro = espada longa.
- Metal e qualidade da peça principal definem os atributos. Na primeira versão cabo e guarda são só ingredientes (confirmar).
- Ferramentas forjadas: picareta, machado, pá, enxada, martelo de ferreiro e tenaz.
- Tooltip: metal, qualidade, pureza e se foi temperado.

**Armaduras:** todo metal novo (e ligas) tem armadura completa. Cada peça = placas (molde → bigorna → têmpera) + rebites (pepitas) + forro de couro, na bancada de ferreiro. Qualidade = média das placas. Perfis: titânio leve, chumbo pesado (lento, mais resistência a repulsão), prata contra mortos-vivos.

**Vanilla:**
- Receitas vanilla de ferro, ouro e diamante continuam funcionando.
- Ferro forjado Comum = atributos vanilla; qualidades acima são melhores. Metais/ligas novos só pela forja.
- Lingotes, minérios brutos e pepitas vanilla derretem no forno.
- Ferramentas/armaduras vanilla de metal podem ser derretidas, devolvendo parte (proposta: 50%).
- Diamante e netherite: decidir comigo.

## Armas novas

13 armas em 4 famílias, em qualquer metal ou liga. Valores relativos à espada vanilla do mesmo metal (proposta).

| Família | Arma | Mãos | Dano | Velocidade | Especial | Lingotes |
|---|---|---|---|---|---|---|
| Espadas | Espada longa | 1 | +15% | −10% | Alcance +0,5 bloco | 3 |
| Espadas | Katana | 1 | 0% | +20% | Chance de crítico maior | 2 |
| Espadas | Rapieira | 1 | −15% | +35% | Estocada ignora parte da armadura | 2 |
| Espadas | Montante | 2 | +40% | −35% | Varredura em área maior | 5 |
| Leves | Adaga | 1 | −35% | +60% | Dano dobrado pelas costas | 1 |
| Leves | Punhal | 1 | −25% | +45% | Pode ser usado na mão secundária | 1 |
| Leves | Faca de arremesso | 1 | −40% | Arremesso | Empilha até 16; 1 lingote = 4 facas | 1 |
| Haste | Lança | 2 | +10% | −15% | Alcance +1,5 (verificar lança vanilla) | 2 |
| Haste | Alabarda | 2 | +30% | −30% | Alcance +1,5; derruba montarias | 4 |
| Haste | Glaive | 2 | +20% | −20% | Alcance +1,5; varredura | 3 |
| Impacto | Maça flangeada | 1 | +20% | −25% | Ignora parte da armadura | 3 |
| Impacto | Martelo de guerra | 2 | +50% | −40% | Atordoa (lentidão curta) | 5 |
| Impacto | Machado de guerra | 2 | +35% | −30% | Desativa escudo | 4 |

- **Duas mãos:** proposta — com a arma na mão principal, a secundária fica bloqueada (ou ataque muito mais lento se ocupada). Confirmar.
- **Alcance:** atributo vanilla de alcance de interação com entidades.
- **Metal especial:** perfil do metal soma ao da arma (katana de brasânio põe fogo; adaga de prata dobra dano em mortos-vivos).
- Cada arma tem molde próprio.

## Fases de desenvolvimento (0 a 13)

Cada fase termina com o jogo compilando, abrindo e com algo testável.

| Fase | Conteúdo | Teste | Status |
|---|---|---|---|
| 0 | Ambiente: projeto pelo MDK oficial 26.3 + ModDevGradle, mod id, Git, traduções pt_br/en_us | Jogo abre com o mod listado | ✅ |
| 1 | Metais e minérios: 12 metais novos, texturas provisórias, tags, loot tables, geração | Achar e minerar cada minério com a ferramenta certa | ✅ |
| 2 | Fluidos: metal derretido de cada metal e liga, balde, textura animada | Colocar e pegar com balde | ✅ |
| 3 | Moldes: mesa de modelagem, moldes crus e queima | Fazer e queimar molde de lingote | ✅ |
| 4 | Forno nível 1 (3x3): estrutura, validação, controlador com tela, boca de fogo, combustível, temperatura, derretimento | Derreter cobre | ✅ |
| 5 | Torneira e fundição: despejo, peça quente, tenaz | Lingote de cobre do zero | ✅ |
| 6 | Fole: manual e depois mecânico | Temperatura passa do limite do combustível | ✅ |
| 7 | Ligas: receitas com proporções, pó de carvão | Bronze certo e proporção errada que não forma | ✅ |
| 8 | Níveis 2 a 5 e forno 5x5: novos tijolos, capacidade | Titânio só derrete com paredes nível 3 | ✅ |
| 9 | Bigorna e qualidade: minigame, pureza, reaquecimento, Data Components | Peça Rústica e peça Excelente | ✅ |
| 10 | Têmpera e montagem: caldeirão, bancada, ferramentas forjadas | Comparar picareta forjada com vanilla | ✅ |
| 11 | Armas novas: 13 armas, duas mãos, efeitos dos metais | Cada arma em combate | ✅ |
| 12 | Armaduras: placas, rebites, montagem, perfis | Proteção por qualidade | ✅ |
| 13 | Acabamento: reciclagem vanilla, JEI/EMI (se eu quiser), manual no jogo, balanceamento, arte final | — | ✅ |

## Perguntas em aberto

Trazer comigo antes da fase indicada.

- [x] Lista final de metais, nomes dos inventados e onde cada um aparece (fase 1) — aprovada como na tabela; en_us: Brasanium, Umbralium, Astralium
- [x] Minério bruto rende mais que 1 lingote em fornos de nível alto? (fase 4) — 120 mB fixo no forno (bônus), qualquer nível
- [x] Mesa de modelagem: desenhar numa grade ou escolher de uma lista? (fase 3) — lista com ícones
- [x] Molde de cerâmica quebra depois de quantos usos? Molde refratário entra? (fase 3) — 10 usos; refratário entra (20 usos)
- [x] Chaminé no topo do forno? Forno racha se passar do limite? (fase 4) — sem chaminé; racha sim
- [x] Pegar peça quente sem tenaz causa dano? (fase 5) — sim: pega fogo 2 s e a peça cai
- [x] Proporção fora da faixa: não forma liga, ou forma "liga impura"? (fase 7) — não forma liga
- [x] Valores de pureza, qualidade e reaquecimentos (fase 9) — perfeito +8, bom +3, erro −5, início 10%, 3 reaquecimentos, tabela do prompt (config)
- [x] Peças de metais diferentes na mesma arma dão bônus? (fase 10) — não; só a peça principal conta
- [x] Diamante e netherite: vanilla ou integração? (fase 10) — ficam vanilla
- [x] Regra de duas mãos e integração com lança e maça vanilla (fase 11) — mão secundária ocupada = −50% velocidade; nossa lança virou Pique
- [x] Compatibilidade com outros mods (JEI/EMI, Create) e manual no jogo (fase 13) — sem JEI por enquanto; manual = livro do jogo (fase 5+)

## Notas técnicas do projeto

- Rede: `curl` no Windows falha na checagem de revogação de certificado; usar `curl --ssl-no-revoke`.
- Versões disponíveis: `https://meta.fabricmc.net/v2/versions/game` e o `gradle.properties` do fabric-example-mod.
- No Git Bash deste PC o `./gradlew` sai sem fazer nada; rodar Gradle pelo PowerShell com `.\gradlew.bat`.
- Comandos: `./gradlew build`, `./gradlew runClient`, `./gradlew runServer`, `./gradlew runGametest`, `./gradlew runDatagen`.

## Decisões tomadas

### Fase 1 (21/10/2026)
- 15 metais como na tabela; ferro, ouro e cobre entram no enum `Metal` (com propriedades em JSON), sem itens novos.
- Picareta mínima: estanho/zinco/chumbo = pedra; prata/níquel = ferro; cobalto/titânio/platina/tungstênio/brasânio/umbrálio = diamante; astrálio = netherite (tag `c:needs_netherite_tool`).
- Variantes: estanho/zinco/chumbo/prata/níquel em pedra + ardosiabissal; cobalto/titânio/platina/tungstênio/umbrálio só ardosiabissal; brasânio só netherrack (Nether, Y 10–40); astrálio só pedra do End (ilhas externas); umbrálio só no bioma Deep Dark.
- Drop: 1 minério bruto, Fortuna como ferro, Toque de Seda devolve o minério.
- Aba criativa própria "Metallurgia". Sem tags `c:` por enquanto (usuário não quis nesta fase).
- Lingotes/blocos de liga só na fase 7.
- Propriedades dos metais (fusão °C, nível de forno) no registro de datapack `metallurgia:metal` (`data/metallurgia/metallurgia/metal/*.json`), sincronizado com o cliente.

### Fase 2 (21/10/2026)
- 22 fluidos: 12 metais novos + ferro, ouro, cobre + 7 ligas (bronze, latão/brass, electrum, aço/steel, aço-níquel/nickel_steel, carbeto de tungstênio/tungsten_carbide, aurorita/aurorite). As ligas entraram no enum `Metal` (Kind.ALLOY) com fusão e nível de forno em JSON.
- Cores das ligas: bronze CD7F32, latão E1C16E, electrum E6D98A, aço 8C929A, aço-níquel A7ADA8, carbeto 3E4047, aurorita B58CFF.
- Comportamento igual à lava (espalha, brilha, queima, incendeia). Com água: fonte vira obsidiana, fluxo vira pedregulho, cair sobre água vira pedra; o metal é perdido.
- Qualquer balde carrega qualquer metal; 1 balde = 1000 mB.
- Nomes: "Estanho Fundido" / "Molten Tin"; feminino para Prata, Platina e Aurorita ("Fundida").
- Textura: uma textura animada cinza (still + flow) pintada com a cor do metal (`RegisterFluidModelsEvent` + `FluidTintSources.constant`). Balde: modelo de 2 camadas (balde vanilla + máscara branca tingida).

### Fase 3 (21/10/2026)
- Mesa de modelagem com lista de formas (tela igual à do cortador de pedras). Argila comum gera molde cru; argila refratária gera molde refratário cru.
- 4 itens de molde (`unfired_mold`, `ceramic_mold`, `unfired_refractory_mold`, `refractory_mold`); a forma fica no Data Component `metallurgia:mold_shape`. Formas no registro de datapack `metallurgia:mold_shape` (23 formas, campos `clay_cost` e `order`). Nome traduzido: `mold_shape.<ns>.<forma>`.
- Custo de argila: pequenas 1; lingote/placa/cabeças de ferramenta/armas leves 2; espadas, hastes e maça flangeada 3; montante, martelo de guerra, machado de guerra 4.
- Usos: cerâmica 10, refratário 20 (config STARTUP `config/metallurgia-startup.toml`).
- Argila refratária: 4 argila + 4 areia + 1 quartzo = 4. Mesa: CC/PP (argila sobre tábuas).
- Queima: fornalha 10 s e fogueira 30 s, receitas próprias `metallurgia:mold_firing` / `mold_firing_campfire` que copiam a forma. Não são subclasse de SmeltingRecipe: buscar via `RecipeType<AbstractCookingRecipe>`.
- Molde como bloco embaixo da torneira e a regra "acima de 2.000 °C exige refratário" ficam para a fase 5.

### Fase 4 (21/10/2026)
- **Mudança na regra do prompt:** a temperatura sobe até o limite do COMBUSTÍVEL, mesmo acima do limite das paredes; acima do limite, a cada 10 s um tijolo aleatório racha (vira "rachado"); um tijolo rachado que racha de novo quebra. Sem chaminé.
- Parede quebrada (por rachadura ou pelo jogador) com metal dentro: o metal derrama (1 bloco-fonte por 1000 mB de cada metal, no buraco e no interior; o resto se perde).
- Tijolo: argila + areia = 2 Barro (furnace_clay) → fornalha → Tijolo de Barro (furnace_brick) → 2x2 = Bloco de Tijolos de Barro (furnace_bricks). Nome em pt evita confusão com "Tijolos de Barro" vanilla (mud bricks).
- Receitas definidas por mim (não perguntadas): Controlador = 8 tijolos + vidro; Boca de Fogo = 8 tijolos em anel; Coque = carvão na fornalha; Pó de brasânio = 1 brasânio bruto → 2.
- Minério bruto e bloco de minério = 120 mB; bloco de minério bruto = 1080 mB; lingote 90, pepita 10, bloco 810. Receitas `metallurgia:melting` em JSON.
- Combustíveis (data map `metallurgia:furnace_fuel`): madeira/tábuas 900 °C, carvão vegetal 1150, carvão e bloco de carvão 1300, coque 1700, vara de blaze 2400, pó de brasânio 3000. Paredes (data map `metallurgia:furnace_wall`): nível, temperatura máxima, bloco rachado.
- Boca de Fogo com 1 espaço (clique, funil e tela). Metal dentro do forno só aparece na tela (desenho 3D na fase 13).
- Velocidades em config SYNCED `metallurgia-furnace.toml`: aquece 15 °C/s, esfria 10 °C/s, 100 ticks por lingote a +200 °C, rachadura a cada 10 s.

### Fase 5 + Manual (22/10/2026)
- Torneira: bloco encostado na parede do CORPO, virado para fora; clique abre/fecha; recusa abrir com mensagem (sem forno, sem molde, sem metal, molde ocupado, precisa refratário). Molde cheio fecha sozinha. Despeja 10 mB/tick.
- Molde queimado é colocado no chão (bloco `casting_mold`, propriedade refractory). Fases: vazio → enchendo → solidificando (3 s) → quente → fria (60 s). Retirar a peça gasta 1 uso do molde; agachar com mão vazia recolhe molde vazio.
- Metal escolhido na tela do forno clicando no tanque (contorno branco); padrão = o que entrou primeiro (tanque guardado em ordem).
- Peça quente (`hot_piece`, componentes cast_metal + mold_shape + heat) esfria em 60 s, inclusive no inventário; sem tenaz no inventário queima o jogador e cai. Esfriada: molde de lingote → lingote; pepita → pepita; outras formas → `cast_piece` (cor via custom_model_data). Ligas ainda sem lingote: viram cast_piece.
- Tenaz: 2 lingotes de cobre + graveto ("C C"/" S "), 250 usos, 1 por peça quente pega. Torneira: 4 lingotes de cobre em L ("CCC"/"C  ") — receita escolhida por mim.
- Metais acima de 2.000 °C só em molde refratário.
- Volumes por forma (mB) no JSON `mold_shape` (campo amount): pepita 10, lingote 90, placa 180, cabo 45, guarda 90, picareta 270, machado 270, pá 90, enxada 180, martelo de ferreiro 450, espada longa 270, katana 180, rapieira 180, montante 450, adaga 90, punhal 90, faca 90, lança 180, alabarda 360, glaive 270, maça 270, martelo de guerra 450, machado de guerra 360.
- Animação: renderizador do molde (superfície do metal + filete da torneira), cor quente/fria.
- **Manual do Ferreiro** (antes previsto para a fase 13, pedido agora): item `guide_book` (livro + argila; dado 1x no primeiro login, config `giveGuideOnFirstJoin`). Capítulos em `guide/GuideBook.java`, texto em `datagen/ModGuideTexts.java`, receitas reais enviadas pelo servidor ao abrir (pacote `OpenGuidePayload`). **A cada fase nova: acrescentar capítulo.**

## Estrutura do código
- `metal/` — `Metal` (enum dos 22 metais: ORE, VANILLA, ALLOY), `OreBase` (rocha do minério), `MiningTier`, `MetalProperties` (record + Codec do JSON).
- `registry/` — `ModBlocks`, `ModItems`, `ModFluids`, `ModDataComponents`, `ModMenus`, `ModRecipes`, `ModBlockEntities`, `ModDataMaps`, `ModCreativeTabs`, `ModRegistries` (registros de datapack).
- `mold/` — `MoldShape`, `MoldItem`, `MoldFiringRecipe`, `ShapingTableBlock`, `ShapingTableMenu`. Tela em `client/ShapingTableScreen`.
- `config/` — `StartupConfig` (usos dos moldes), `FurnaceConfig` (forno, fundição, livro).
- `casting/` — `FaucetBlock`, `CastingMoldBlock(Entity)`, `Heat`, `CastPieces`, `HotPieceItem`, `CastPieceItem`, `TongsItem`. Renderizador em `client/CastingMoldRenderer`.
- `guide/` — `GuideBook` (capítulos), `GuideBookItem`, `OpenGuidePayload`, `GuideEvents`. Tela em `client/GuideScreen`.
- `furnace/` — `FurnaceStructure` (validação), `FurnaceControllerBlock(Entity)`, `FireboxBlock(Entity)`, `FurnaceMenu`, `MeltingRecipe`, `FurnaceWall`/`FurnaceFuel` (data maps). Tela em `client/FurnaceScreen`.
- `fluid/` — `MoltenMetal` (agrupa tipo, fluidos, bloco e balde de um metal) e `MoltenMetalFluid` (comportamento de lava).
- `datagen/` — gera os JSONs em `src/generated/resources` (`runDatagen`). Valores padrão de balanceamento ficam aqui (`ModMetalProperties`, `ModOreGeneration`).
- `gametest/` — `ModGameTests` (funções em `Registries.TEST_FUNCTION` + instâncias via `RegisterGameTestsEvent`).
- `tools/GenerateTextures.java` — texturas provisórias: `java tools/GenerateTextures.java`.
