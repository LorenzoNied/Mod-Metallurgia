# Armas de fusão V58 — ornamentos monumentais, cetros, escudos e misturas

As 154 aparências dos sete materiais recebem ornamentos maiores. As lâminas,
cabos e encaixes aprovados na V57 permanecem; as guardas recebem novas aletas,
nervuras luminosas, engastes e detalhes que sobem pelas laterais das lâminas.
O núcleo dos cabos continua fino e quadrado. As armaduras e suas correções V57
ficam preservadas byte por byte.

## Identidade das coleções

| Material | Armas e cetro | Escudo |
|---|---|---|
| Cristal Astral | Penas claras afiladas, relicário violeta e canais de constelação | Três pares de penas, brasão estrelado e relevo central |
| Cristal Anímico | Máscara oni vinho, chifres dourados e jade luminoso | Máscara dourada saliente, talismãs e guarnição ritual |
| Cristal Prismático | Torres de cristal, pontas translúcidas e contrafortes dourados | Facetas altas, nervuras douradas e aletas de cristal |
| Ascendita | Árvore, folhas prateadas e raízes luminosas | Ramos laterais, raiz central e gema clara |
| Valorita | Cabeça de leão, juba, presas e metais dourados com vinho | Leão em relevo, coroa e aletas heráldicas |
| Cataclismita | Bobinas abertas, condutores azuis e arcos violetas | Circuitos, núcleo de tormenta e aletas de condutor |
| Infernita | Grandes chifres, presas, cobre queimado e núcleo em brasa | Chifres, grelha de fornalha e espinhos de escória |

Os sete cetros têm coroas grandes e distintas. Os sete escudos têm ornamentos
na face externa: a alça traseira fica livre. A montagem deles foi habilitada
para todas as fusões. A V57 entregue tinha os modelos, mas o filtro de fusões
ainda recusava cetros e escudos na bancada. A V58 corrige esse filtro, sem
alterar os materiais-base, os catalisadores, os poderes, as armas especializadas
ou as restrições de ferramentas das fusões.

## Crafts das misturas

Na **Mesa de Metalurgia**, use um de cada ingrediente, em qualquer posição.
Cada craft produz uma mistura. Cristais usam o cristal bruto; minerais e ligas
usam lingotes. As sete receitas já existentes foram mantidas e verificadas com
o código real de crafting do mod.

| Mistura | Ingrediente 1 | Ingrediente 2 |
|---|---|---|
| Cristal Astral | 1 Cristal Etéreo | 1 Cristal do Vazio |
| Cristal Anímico | 1 Cristal de Sangue | 1 Cristal Espiritual |
| Cristal Prismático | 1 Cristal Solar | 1 Cristal Glacial |
| Ascendita | 1 lingote de Resolvita | 1 lingote de Esperita |
| Valorita | 1 lingote de Coragita | 1 lingote de Furorita |
| Cataclismita | 1 lingote de Vaporita | 1 lingote de Tempestita |
| Infernita | 1 lingote de Eclipsita | 1 lingote de Ignita |

A mistura entra no cadinho. As três fusões de cristal usam sopro do dragão
como catalisador; as quatro minerais usam estrela do Nether. O processo mantém
a temperatura alta exigida pela fusão e o nível 40 de ferreiro. O catalisador
é usado na fusão, separado do craft inicial da mistura.

Depois de fundir e forjar as peças:

- **Cetro:** 1 peça de cabo do material + 1 lingote de ouro + 1 pepita/rebite.
- **Escudo:** 3 placas do material + 1 peça de cabo + 2 pepitas/rebites.

As peças devem estar forjadas. O material das peças principais e sua qualidade
passam para o equipamento. As receitas usam a montagem existente da bancada;
não há um atalho que substitua a metalurgia por crafting vanilla.

## Pixels, animações, reflexo e pegada

Todos os estados têm texturas em pixels, mapas `_n` e `_s` e oito quadros de
animação. Cristais conservam alpha 228 nas faces designadas como vidro. As
superfícies opacas, o couro e o metal mantêm acabamentos separados. Os mapas
LabPBR conservam reflexos e emissão para shaders compatíveis.

Arcos mantêm as barras contínuas e os espelhamentos superior/inferior e lateral
nos quatro braços. Os novos ornamentos passam pelos mesmos espelhamentos.
Flechas ficam retas e centradas, com escolha do material da munição. A lâmina
dupla continua com a mão no cabo central. Os transforms de primeira e terceira
pessoa das 154 aparências são comparados com a V57 e devem ser idênticos.

## Autoria e geração

`tools/fusion_weapons_v58.py` contém as novas coroas, aletas, enxertos e relevos.
`tools/fusion_weapons_v57.py` conserva a construção anterior e chama os detalhes
maiores. `tools/generate_fusion_weapons_v58.py` gera o lote em
`work/weapons_v58/stage`, incluindo as sete receitas e todos os estados de
arco, besta, escudo e cristal. `--install` verifica os hashes e aplica o lote,
guardando os arquivos anteriores em `work/weapons_v58/before`.

O JAR usa a versão V57 entregue como base e substitui apenas os recursos desta
revisão e a classe `Fusions`, que libera cetros e escudos. As definições de
fusão são comparadas com o próprio JAR V57. Arquivos de outros trabalhos no
projeto não são revertidos nem incorporados parcialmente à entrega.

As prévias vêm dos modelos e texturas reais, em render externo sem shaders.
Não são capturas no jogo nem imagens conceituais.

## Validação

O verificador de recursos confere cobertura, geometria distinta, UVs, pixels,
PBR, transparência, oito quadros diferentes, pegadas, simetria e referências.
O verificador Java usa os codecs e parsers reais do Minecraft sobre o JAR
entregue. O teste das receitas exercita a mistura com ambas as ordens dos
ingredientes, rejeita ingredientes faltando ou errados e monta os quatorze
cetros/escudos com material e qualidade preservados.

No teste de montagem fora do Fabric, apenas a inicialização do attachment de
XP do jogador é omitida em uma cópia descartável de `SmithSkill`; o bytecode
de cálculo de bônus, as receitas e `ForgedStats` continuam reais. Essa cópia
não entra no mod. A classe original do JAR base é preservada e verificada.
Nenhum cliente, servidor ou mundo é iniciado. O teste visual dentro do jogo e
com o shader habitual fica com o usuário.
