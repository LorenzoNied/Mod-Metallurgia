# Armas dos materiais de fusão — V57

154 aparências próprias: 22 famílias para os sete materiais de fusão. Usam os
itens forjados e o componente `metallurgia:cast_metal` existentes; não é preciso
converter itens ou refazer receitas. A entrega inclui as duas correções de
armadura solicitadas durante o trabalho: chifres demoníacos na Infernita e
placas fechando o peitoral da Ascendita. Os outros cinco conjuntos V56 são
idênticos aos anteriores.

## Coleções

| Material | Construção e acabamento |
|---|---|
| Cristal Astral | Metal claro, violeta dessaturado, estrelas vazadas, pinhões afilados, relicários e canais de constelação. Montante em catedral e arco de quatro braços. |
| Cristal Anímico | Corpo vinho, guarnição dourada e luz jade. Máscaras de oni, presas, selos e talismãs. Nodachi de curva discreta e grande arco de dois braços inspirado no yumi, simétrico. |
| Cristal Prismático | Cristal azulado, metal dourado envelhecido, facetas de aurora e contrafortes. Lâminas prismáticas, pontas em cristal e arco de quatro braços. |
| Ascendita | Metal verde escuro, prata acetinada, nervuras verdes e folhas. Raízes bifurcadas avançam sobre a raiz das lâminas; grande arco simétrico de dois braços. |
| Valorita | Placas douradas, vinho nos recessos e runas âmbar. Escudos heráldicos, asas de leão e raios de conquista; cabeças de impacto robustas. |
| Cataclismita | Aço azul escuro, liga violeta e canais elétricos claros. Bobinas, lamelas, dentes de condutor e lâminas em raio; arco de quatro braços. |
| Infernita | Metal de cinza, cobre queimado e brasas. Chifres afilados, nervuras de escória, grelhas e núcleos da fornalha; grandes lâminas flamejantes. |

As cores principais acompanham as armaduras aprovadas. A forma de cada família
parte dos construtores já usados pelo mod e recebe dimensões e arquitetura de
fusão próprias. A validação compara a geometria com as armas anteriores para
impedir que uma troca de paleta seja entregue como um modelo novo.

## Famílias

Espada longa, katana, rapieira, espada grande, adaga, estilete, pique, alabarda,
glaiva, maça flangeada, martelo de guerra, machado de guerra, cutelo, foice,
tridente, lança de cavaleiro, lâmina dupla, arco, besta, flecha, escudo e cetro.

Há versões grandes de lâminas e hastes, guardas distintas, relevos na raiz das
lâminas, engastes, recortes físicos e detalhes no contrapeso. As katanas mantêm
curva leve e cabo longo; a lâmina dupla mantém a mão entre as duas lâminas. Os
escudos e as bestas usam os encaixes nativos previamente ajustados. Os cabos de
armas brancas continuam finos, com secção quadrada.

As seis famílias de ferramentas não foram redesenhadas nesta revisão. Seu
fallback visual anterior em ferro continua válido para os materiais de fusão,
inclusive após regeneração dos dados.

## Texturas e efeitos

- Pixels nítidos, densidade física mantida pelo empacotador de UV existente.
- Placa, fio, couro, guarnição, gema e inscrições têm acabamentos separados.
- Todas as armas têm oito quadros de animação em seus detalhes mágicos, sem
  interpolação. O período segue a família de arma já existente.
- Cristais usam alpha 228 nas faces designadas como vidro, mantendo corpo e
  estrutura opacos. Gumes e facetas selecionadas usam `force_translucent`.
- Mapas `_n` e `_s` LabPBR acompanham cada estado, com metadados de animação.
  A superfície metálica usa IDs metálicos válidos; o cristal usa acabamento
  dielétrico. Inscrições também usam emissão na geometria nativa.
- O efeito final de reflexo e bloom depende do shader configurado pelo jogador.

## Arcos, bestas e projéteis

Os arcos preservam as barras contínuas, espelhamento superior/inferior, descanso
da flecha e os oito estados de puxada. Os quatro braços vêm de um único
quadrante espelhado, incluindo UVs e ornamentos. Os dois braços normais ficam
no mesmo plano. Cordas retas no repouso e flecha rígida no ponto de encaixe.

As flechas novas medem 44 a 51,5 unidades. Cada uma tem modelo de item, modelo
encaixado no arco e modelo na calha da besta. A seleção considera o material
da munição, independentemente do material da arma. O seletor foi ampliado
também nos arcos e bestas anteriores: 63 materiais mais três flechas vanilla.
O renderizador de projéteis existente recebe o mesmo material após o disparo.

## Autoria, geração e manutenção

`tools/fusion_weapons_v57.py` contém perfis, dimensões, ornamentos e pintura.
`tools/generate_fusion_weapons_v57.py` gera o lote isolado em
`work/weapons_v57/stage`, incluindo todos os estados e seletores. O manifesto
registra hashes dos 2.037 arquivos. `--install` aplica apenas esse lote e salva
os arquivos anteriores em `work/weapons_v57/before`.

O gerador geral e a ferramenta de texturas reconhecem os novos materiais.
As novas aparências continuam alcançáveis após datagen por meio de
`ModWeaponModels`; `ArrowAppearance` reconhece os sete materiais para munição.

As prévias são renders externos da geometria e das texturas efetivas. Não são
capturas do jogo, imagens conceituais geradas por IA ou renders do Mixar.

## Verificação

Executar `python tools/validate_fusion_weapons_v57.py` antes de instalar e
`python tools/validate_fusion_weapons_v57.py --installed` depois. O relatório
confere cobertura, modelos distintos, atlas, PBR, transparência, quadros de
animação, reflexões dos arcos, gumes, pontas, seletores, munição e encaixes.
Também compara os hashes dos arquivos anteriores fora do escopo, incluindo
todas as armaduras.

O verificador Java em `work/weapons_v57` usa os parsers reais `WeaponMesh` e
`CuboidModel`, codecs nativos de itens, transforms de mão e o datagen do mod,
sem criar cliente, servidor ou mundo. A compilação final usa `build -x sourcesJar`.

No jogo, conferir as sete coleções com as armaduras correspondentes, primeira
e terceira pessoa, bloqueio com escudo, lâmina dupla, puxada de arco e besta,
munição de outro material e flecha depois do disparo. Testar reflexo e emissão
com o shader habitual. O teste visual dentro do jogo fica com o usuário.

## Correções de armadura incluídas

Infernita: os dois triângulos largos foram substituídos por chifres volumétricos
de secção quadrada, com cinco segmentos curvos e uma ponta afilada de cada
lado. A raiz é grossa e os chifres retornam para dentro na parte superior,
formando a silhueta demoníaca. Fissuras de brasa acompanham a base.

Ascendita: duas placas sobrepostas e uma ligação na clavícula fecham o vão
atrás do relevo de folhas e do cristal central. O relevo e o engaste continuam
visíveis. Nenhuma geometria das outras peças foi alterada. Os cinco conjuntos
restantes e seus arquivos continuam idênticos aos da V56.

As correções passaram pelo parser/baker real de armaduras: 56 modelos de slot,
28 modelos luminosos e 280 poses verificadas. Os novos ícones das oito peças
dos dois conjuntos vêm das malhas reais exportadas por esse renderizador.

## Isolamento da entrega

Durante o trabalho ocorreram edições simultâneas em seis arquivos Java de
outro trabalho de combate. Nenhuma delas foi revertida ou sobrescrita. Para
não incorporá-las parcialmente, o JAR entregue usa a V56 já entregue como
base, os 2.107 recursos desta revisão e somente as duas classes Java de
integração de aparências e munição. Essas classes foram compiladas contra a
própria base V56. O teste nativo de armas carrega o JAR isolado e confere
266 árvores de item/datagen, 278 malhas, 769.861 faces e 1.112 transforms.

As alterações simultâneas permanecem no projeto. O relatório de entrega
registra seus hashes e comprova que todos os demais arquivos do JAR base
foram preservados. Não usar o JAR de `build/libs` como equivalente a este
pacote isolado quando houver alterações de outro trabalho em andamento.
