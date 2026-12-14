# Mapa do mod Metallurgia

Guia para alterar o mod **sem ler todo o código**. Primeiro ache a mudança na tabela **"Quero mudar…"** (seção 4). Depois abra só o arquivo indicado e procure pelo **nome do método**.

- Base dos caminhos Java: `src/main/java/com/metallurgia/` (módulo de combate: `combat/src/main/java/com/metallurgia/combat/`)
- JSONs feitos à mão: `src/main/resources/`
- JSONs gerados pelo datagen, **não editar à mão**: `src/generated/resources/`
- Atualize este mapa sempre que criar, mover ou renomear uma classe listada aqui.

---

## 1. O ciclo do ferreiro, classe por classe

```mermaid
flowchart LR
  ORE[Minério<br/>metal/Metal + registry/ModOreGeneration] --> CRUSH[Britador opcional<br/>processing/Crushing]
  ORE --> CRU[Cadinho<br/>forge/CrucibleItem + forge/Crucibles]
  CRUSH --> CRU
  HEARTH[Forja: braseiro 1x1 ou leito 3x3<br/>forge/HearthBlockEntity + forge/ForgeHeat] -->|calor| CRU
  BELLOWS[Fole + tubeira<br/>furnace/BellowsBlock + forge/TuyereBlock] --> HEARTH
  CLAY[Mesa de moldar<br/>mold/ShapingTableMenu] --> MOLD[Molde no chão<br/>casting/CastingMoldBlockEntity]
  CRU -->|tenaz despeja| MOLD
  MOLD --> HOT[Peça quente<br/>casting/HotPieceItem + casting/Heat]
  HOT --> ANVIL[Bigorna: minigame<br/>forging/station/ForgingAnvilBlockEntity + ForgingMenu]
  ANVIL --> QUENCH[Têmpera no caldeirão<br/>forging/Temper]
  QUENCH --> BENCH[Bancada: montagem<br/>forging/station/SmithingBenchBlockEntity + WeaponBenchMenu]
  BENCH --> ITEM[Item forjado<br/>forging/item/ForgedItem + ForgedStats]
  ITEM --> SHARP[Afiação no rebolo<br/>forging/Sharpening + SharpeningMenu]
  GEM[Gema bruta] --> LAPI[Mesa de lapidação<br/>gem/LapidaryTableBlockEntity + LapidaryMenu] --> BENCH
```

O item final carrega **metal, qualidade e pureza** em Data Components (`registry/ModDataComponents`). O `ForgedStats.apply` transforma esses dados em dano, durabilidade e proteção.

---

## 2. Pacotes

| Pacote | O que tem | Classes principais |
|---|---|---|
| (raiz) | Entradas do mod | `Metallurgia` (servidor e comum), `MetallurgiaClient` (só cliente) |
| `metal` | A lista fixa de metais e os seus dados | `Metal` (enum), `MiningTier`, `OreBase`, `MetalProperties`, `MetalStats` |
| `registry` | Tudo que é registrado no jogo | `ModBlocks`, `ModItems`, `ModDataComponents`, `ModBlockEntities`, `ModMenus`, `ModOreGeneration`, `ModRegistries` |
| `platform` | Camada que imita a API do NeoForge sobre o Fabric | `DeferredRegister`, `ModConfigSpec` |
| `config` | Balanceamento editável sem recompilar | `FurnaceConfig` (lido ao vivo), `StartupConfig` (lido ao iniciar) |
| `furnace` | Fole, combustível, receitas de fusão e ligas | `BellowsBlock`, `FurnaceFuel`, `MeltingRecipe`, `Alloy` |
| `forge` | Forja: braseiro, leito 3x3, grelha, cadinho | `HearthBlockEntity`, `ForgeHeat`, `Crucibles`, `GrillBlockEntity`, `ForgeInteractions` |
| `fluid` | Metal derretido no mundo | `MoltenMetal`, `MoltenMetalFluid` |
| `mold` | Moldes de argila | `ShapingTableMenu`, `MoldItem`, `MoldShape` |
| `casting` | Despejar, peça quente, tenaz | `CastingMoldBlockEntity`, `HotPieceItem`, `Heat`, `TongsItem` |
| `forging` | Regras do ferreiro: tipos de peça, atributos, têmpera, afiação, fusões, nível de ferreiro | `ForgedKind`, `ForgedStats`, `SmithSkill`, `Fusions`, `Sharpening`, `Temper` |
| `forging/station` | Bigorna, bancadas e os menus dos minigames | `ForgingAnvilBlockEntity`, `SmithingBenchBlockEntity`, `WeaponBenchMenu`, `MinigameGuard`, `MinigameTiming` |
| `forging/item` | Itens e entidades forjados: armas, arcos, flechas, tridente, martelo | `ForgedItem`, `ForgedBowItem`, `ForgedArrowEntity`, `ForgedTridentEntity` |
| `forging/power` | Poderes ao acertar e de conjunto, sangramento, runas | `LegendaryPowers`, `NetherPowers`, `ArrowPowers`, `FusionArmor`, `Runes` |
| `forging/legend` | Nomes e histórias das obras-primas, marca do ferreiro | `LegendNames`, `LegendWords`, `LegendLedger`, `MakersMark` |
| `gem` | Gemas e lapidação | `Gems`, `GemPowers`, `LapidaryTableBlockEntity` |
| `skill` | Habilidades de arma e ferramenta, elementos | `WeaponSkills`, `ToolSkills`, `Signatures`, `Element`, `Movesets` |
| `processing` | Britador e lavagem | `CrusherBlockEntity`, `Crushing` |
| `crafting` | Mesa de metalurgia 4x4 | `MetalworkingMenu`, `MetalworkingRecipe` |
| `display` | Expositores, espécimes, tapeçarias | `DisplayBlock`, `DisplayType`, `SpecimenBlock` |
| `accessory` | Cabelo, capa e asas (3 slots de visual) | `Accessories`, `AccessoryEffect`, `AccessorySlot` |
| `guide` | O Manual do Ferreiro (livro) | `GuideBook` (conteúdo), `GuideProgress` (o que o jogador descobriu), `GuideRecipes` |
| `client` | Só cliente: entrada, foco da câmera, visuais de acessórios | `MechanicsClient`, `WorkFocus` (câmera dos minigames), `AccessoryVisuals` |
| `client/screen` | Telas: minigames, livro, avisos | `ForgingScreen`, `SharpeningScreen`, `GuideScreen`, `GuideToasts` |
| `client/render` | Renderizadores de blocos e entidades, camadas no jogador | `CrucibleRenderer`, `HearthRenderer`, `ForgedArmorRenderer`, `WeaponCarryLayer` |
| `client/mesh` | Malhas 3D e geometria | `WeaponMesh`, `WingPanelMesh`, `HorizontalCaseGeometry` |
| `client/pose` | Poses e animações de peças | `CosmeticFitPose`, `DisplayItemPose`, `WeaponCarryPose`, `MotionAnimator` |
| `client/property` | Propriedades de modelo de item (arco puxado, munição, ciclo de metal) | `ForgedBowDraw`, `ForgedCrossbowAmmo`, `ForgedVisualCycle` |
| `datagen` | Gera os JSONs (modelos, receitas, tags, textos PT/EN) | `ModDataGenerators`, `ModRecipeProvider`, `ModModelProvider`, `ModMetalStats`, `ModMetalProperties`, `ModMechanicTexts` |
| `mixin` | Alterações em classes do Minecraft | `mixin/*` (servidor e comum), `mixin/client/*` (só cliente) |
| `gametest` | Testes automáticos | Por assunto: `OreGameTests`, `ForgeGameTests`, `SmithingGameTests`, `PowerGameTests`, `DecorGameTests`, `NetherGameTests`, `SecurityGameTests`, `LookGameTests`, `SamuraiGameTests`; ajudas comuns em `GameTestSupport` |
| `combat` (módulo) | Golpe especial (segurar o ataque), rastro, tremor de tela | `CombatServer`, `api/CombatApi`, `api/Moveset` |

---

## 3. Servidor x cliente

- **Regra de ouro:** a lógica e os itens vivem no **servidor**. O cliente só desenha e manda cliques. Nada em `client/` (e subpastas) ou `mixin/client/` pode ser chamado por código comum, porque não existe num servidor dedicado.
- **Sincronização:** os números da tela chegam pelo `ContainerData` do menu (ex.: `ForgingMenu.DATA_*`). Os itens mostrados chegam por slots escondidos (ex.: `SharpeningMenu.shown`).
- **Pacotes de rede próprios:**

| Pacote | Direção | Onde é tratado | Proteção |
|---|---|---|---|
| `GuideProgress.SeenPayload` | cliente → servidor | `GuideProgress.register` | texto < 64 caracteres, até 2.000 itens |
| `GuideProgress.NotePayload` | cliente → servidor | `GuideProgress.register` | só material descoberto, texto cortado em `NOTE_LIMIT` |
| `CombatPayloads.Release` | cliente → servidor | `CombatServer.register` | `honestHold`: o "tempo segurado" não passa do tempo real desde a soltura anterior |
| `OpenGuidePayload`, `ToastPayload`, `FuelSync`, `Feedback` | servidor → cliente | `MetallurgiaClient`, `MechanicsClient`, `CombatClient` | — |

- **Botões de menu** (`clickMenuButton`): o cliente manda um número, e o servidor **sempre** confere faixa, `stillValid` e o ritmo. Os minigames (bigorna, afiação, lapidação, bancadas) passam pelo `forging/station/MinigameGuard`:
  - resultado mais rápido que o jogo permite → cortado;
  - botões de faísca/braço → no máximo 1 a cada 150 ms.

  As fórmulas de ritmo ficam no `forging/station/MinigameTiming`, usado pela tela e pelo servidor: **mude ali, nunca só na tela.**

---

## 4. Quero mudar…

| Quero mudar… | Onde |
|---|---|
| Adicionar um metal novo | `metal/Metal` (entrada do enum) + `datagen/ModMetalStats` + `datagen/ModMetalProperties` + `datagen/ModOreGeneration` + `registry/ModOreGeneration` (biomas) + `skill/Element.of` + textos em `datagen/ModLanguageProvider` |
| Status de um metal (dano, durabilidade, armadura) | `datagen/ModMetalStats` (gera `data/metallurgia/metallurgia/metal_stats/`) |
| Ponto de fusão e forno mínimo | `datagen/ModMetalProperties` |
| Onde e quanto o minério nasce | `datagen/ModOreGeneration` (veios, altura) + `registry/ModOreGeneration` (bioma) |
| Calor da forja, fole, Nether | `forge/HearthBlockEntity.tick`, `forge/ForgeHeat`, `config/FurnaceConfig` |
| Quando um metal derrete no cadinho | `forge/Crucibles.tick` / `Crucibles.meltsHere` |
| Pureza ganha por golpe na bigorna | `config/FurnaceConfig` (`PURITY_*`) + `forging/station/ForgingAnvilBlockEntity.strike` |
| Velocidade/dificuldade dos círculos (bigorna, bancadas) | `forging/station/MinigameTiming` |
| Afiação (fio, bônus, quantos golpes) | `forging/Sharpening` + `MinigameTiming.SHARPEN_EDGE_PER_TICK` |
| Arma/ferramenta nova (tipo) | `forging/ForgedKind` + `datagen/ModAssembly` (receita) + `datagen/ModWeaponModels` + `datagen/ModMoldShapes` |
| Receita de montagem na bancada | `datagen/ModAssembly` (gera `metallurgia/assembly/`) |
| Poder de metal lendário | `forging/power/LegendaryPowers` (golpe e conjunto) + `skill/Signatures` (habilidade) |
| Poder de metal do Nether | `forging/power/NetherPowers` |
| Nível de ferreiro, XP, bônus por nível | `forging/SmithSkill` |
| Habilidades de arma (segurar ataque) | `skill/WeaponSkills` + `skill/Movesets` |
| Habilidades de ferramenta (área, árvore) | `skill/ToolSkills` |
| Cabelo, capa, asas | `accessory/AccessoryEffect` + `client/AccessoryVisuals` |
| Capítulo ou texto do livro | `guide/GuideBook` (estrutura) + `datagen/ModMechanicTexts` / `ModGuideTexts` (texto PT/EN) |
| Quando um capítulo desbloqueia | `guide/GuideBook.UNLOCKS` + `guide/GuideProgress` (flags) |
| Textos do jogo (PT/EN) | `datagen/ModLanguageProvider` e os `datagen/Mod*Texts` |
| Conquistas | `forging/Achievements` + `src/main/resources/data/metallurgia/advancement/` |
| Encomendas dos aldeões | `forging/VillagerOrders` |
| Tela de um minigame (desenho) | `client/screen/ForgingScreen`, `SharpeningScreen`, `LapidaryScreen`, `WeaponBenchScreen` |
| Visual 3D de armas | `client/mesh/WeaponMesh` + `datagen/ModWeaponModels` |
| Visual de armadura no corpo | `client/render/ForgedArmorRenderer` |

---

## 5. Dados e configuração

- **Datagen → JSON:** `./gradlew runDatagen` reescreve `src/generated/resources/`. Antes de rodar, apague `src/generated/resources/.cache`, senão arquivos velhos não são reescritos.
- **Registros por JSON** (`registry/ModRegistries`): metais, propriedades, status e formatos de molde vêm de `data/metallurgia/metallurgia/...`. Um datapack pode mudá-los sem recompilar.
- **Config:**
  - `config/metallurgia-furnace.json` (`FurnaceConfig`, lido ao vivo);
  - `config/metallurgia-startup.json` (`StartupConfig`, lido ao iniciar).

---

## 6. Testes

- **Testes de servidor:** `./gradlew runGametest` roda todos os `@GameTest` das classes listadas em `fabric.mod.json` → `fabric-gametest`.
  - Classe de teste nova precisa entrar nessa lista.
  - Apague `build/gametest/world` antes: o mundo reaproveitado guarda nomes lendários já usados e quebra o teste de nomes repetidos.
- **Testes de cliente:** `./gradlew runClientGametest` (`ModClientGameTests`, `WeaponGalleryClientTest`). São lentos e abrem o jogo.

---

## 7. Convenções do código

- **Idioma:** código, nomes e comentários em inglês; textos do jogo em PT e EN pelo datagen.
- **Comentários:** toda classe começa com um comentário dizendo o que ela é **no jogo**.
- **Valores de balanceamento:** ficam em `FurnaceConfig`/`StartupConfig` ou em JSON, não no meio do código.
- **Imports:** use `import`, não o nome completo (`net.minecraft...`) no meio do código.
- **Estado estático por jogador ou por entidade:**
  - limpe ao sair: `ServerPlayConnectionEvents.DISCONNECT`;
  - limpe ao fechar o mundo: `ServerLifecycleEvents.SERVER_STOPPED`;
  - ou use `WeakHashMap`.
- **Nunca confie no cliente:** todo número que vem de um pacote ou botão é conferido no servidor (faixa, distância, ritmo).
