# Asas das sete fusões — V66

Sete modelos próprios para o slot de asas do Metallurgia. A mecânica continua sendo a de planar; o visual abre e bate as asas ao planar ou voar no criativo. Não concede voo criativo no sobrevivência.

| Material | Visual | Pares |
| --- | --- | --- |
| Cristal Astral | Serafim prateado, penas cristalinas, crescentes e selos violetas | 2 |
| Cristal Anímico | Dragão de membrana vinho, ossatura dourada e amuletos verdes | 1 |
| Cristal Prismático | Grandes lâminas de cristal azul, facetas luminosas e encaixes dourados | 2 |
| Ascendita | Arcanjo de penas claras, ramos e folhas de luz verde | 2 |
| Valorita | Grifo de penas rubras, lâminas e garras douradas | 1 |
| Cataclismita | Dragão de tempestade, cristas angulares, raios e cristais suspensos | 1 |
| Infernita | Arquidemônio, membranas rubras, chifres curvos, placas e fissuras de fogo | 2 |

## Textura e movimento

Pixels nítidos na densidade de um texel por unidade física do modelo, sem blur. Membranas e penas têm espessura fina e contorno poligonal real; não são caixas preenchendo a silhueta. As asas de Astral e Prismático têm partes de cristal semitransparente.

Cada conjunto tem textura própria, mapas `_n` e `_s` e doze quadros de emissão nos detalhes. O renderizador alterna os quadros a cada quatro ticks. O suporte a reflexo depende do shader instalado. A emissão permanece visível pelo passe emissivo do próprio mod.

O ombro recolhe para trás em repouso. Em voo, abre com batida espelhada dos dois lados. As pontas das asas de penas/cristal acompanham articulações de cotovelo e pulso; membranas mantêm um painel contínuo durante a batida do ombro. A transição leva aproximadamente dez ticks. O passe opaco, o cristal e o brilho usam a mesma amostra por personagem e quadro.

## Itens e montagem

IDs: `metallurgia:accessory_armor_wings_<material>` com `astral_crystal`, `animic_crystal`, `prismatic_crystal`, `ascendite`, `valorite`, `cataclysmite` e `infernite`.

Monte na bancada de armaduras usando **2 placas da fusão correspondente, 2 membranas de phantom e 4 rebites/pepitas**. São receitas nativas do registro de montagem do mod, sem substituir receitas antigas. Equipe no slot de asas do inventário.

## Implementação

- `client/mesh/WingPanelMesh.java`: triangula contornos côncavos e extruda os painéis finos; preserva a malha no caminho de renderização compatível com Sodium.
- `client/pose/FusionWingPose.java`: recolhimento, abertura e batida, com transição compartilhada entre passes.
- `client/render/ForgedArmorRenderer.java`: lê `wing_outline` e encaminha exclusivamente os novos modelos `wing66_` à animação própria.
- `tools/fusion_wings_v66.py`: gera os desenhos, atlas, PBR, quadros luminosos e ícones, exportando primeiro para `work/wings_v66/stage`.
- `armor_adornments/armor_wings_<material>.json`: modelos equipados; `textures/entity/wings_v66`: texturas e quadros.

O código-fonte do projeto já define os sete acessórios. Para o JAR incremental baseado no V65, `WingRegistryPatch.java` acrescenta somente esses sete valores ao enum compilado e preserva os 132 valores anteriores e suas posições. Isso evita levar remoções e mudanças não relacionadas do checkout para esta entrega. As futuras compilações normais usam o enum-fonte existente.

## Verificação

Compilação Java 25 dos renderizadores contra Minecraft 26.3/Fabric do projeto. Testes nativos do leitor, construtor de modelos, compilador de polígonos e fórmulas de animação: 14 modelos adulto/bebê, 7 modelos de brilho, 196 poses, 3.000 verificações de articulações espelhadas e 792 contornos triangulados. Verificação nativa dos sete registros e dos sete codecs de receitas. Os doze quadros de brilho de cada conjunto são distintos.

As prévias são renderizações externas das malhas efetivamente compiladas, não capturas no jogo. O manequim neutro mostra a proporção de um personagem adulto. Não foi iniciado cliente, servidor, mundo ou GameTests; o teste dentro do Minecraft fica com o usuário.

Substitua o JAR V65 pelo V66 e reinicie o Minecraft. Confira cada item no slot de asas, em terceira pessoa, parado, agachado, planando e em voo criativo. Confira com e sem shader e com a armadura correspondente.
