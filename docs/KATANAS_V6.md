# Katanas e nodachis — revisão V6

Escopo: somente as 56 aparências de katana. Os 12.879 arquivos das outras
armas foram comparados por SHA-256 antes e depois da geração e permanecem iguais.

## Exemplos antes da implementação

Foram geradas duas pranchas de conceito: a primeira explorou seis materiais;
a segunda corrigiu a barriga do fio e reduziu a curvatura a pedido do usuário.
A implementação usa a segunda direção: corpo quase paralelo, leve afunilamento,
curva discreta e contínua, ponta oblíqua e cabo fino. As imagens são estudos de
direção visual; a geometria final pode ser conferida nas prévias do próprio modelo.

## Referências pesquisadas

- [Met, katana 91.2.68](https://www.metmuseum.org/art/collection/search/21900):
  lâmina curva, montagem, contraste entre metal, cabo e ferragens.
- [Worcester, parts for a Katana sword](https://worcester.emuseum.com/objects/59435/parts-for-a-katana-sword):
  lâmina de um gume, cabo e montagem. O registro de busca foi acessível;
  a página completa retornou HTTP 403.
- [Tochigi, odachi de Bishu Osafune Tomomitsu](https://www.digitalmuseum.pref.tochigi.lg.jp/museweb_e/detail?cls=collect3a&pkey=1113003):
  referência para a lâmina longa e o cabo de nodachi. O catálogo informa
  126 cm de comprimento e curvatura de 5,8 cm para esse exemplar.

Os comprimentos do mod são decisões de arte fantasy, sem pretensão de reproduzir
as medidas das peças históricas.

## Construção

`tools/katana_v6.py` contém 56 perfis explícitos: comprimento da lâmina, cabo,
largura, curva, construção de tsuba e linguagem de têmpera. Há 24 perfis de
nodachi, além de versões tradicionais e longas. A variação não depende só da cor.

As versões de lâmina acima de 50 unidades têm cabo 30% mais comprido,
mantendo a mesma espessura e a âncora da mão abaixo da guarda.

A lâmina tem largura constante no corpo, terminando em ponta oblíqua.
As duas bordas são quantizadas juntas por fileira para evitar oscilações de
meio pixel no gume. Não há função ondulada ou alargamento central. O deslocamento
lateral máximo dos perfis é aproximadamente 2,13% do comprimento da lâmina.
O gume fica em um lado, com dorso escuro no lado oposto. A geometria é feita
em degraus quadrados, sem bisel arredondado. A tsuba é uma placa pequena no
plano X/Z, perpendicular à lâmina, com seppa, habaki, fuchi e kashira separados.

As texturas têm tons discretos, contraste do gume, trançado intercalado no cabo,
marcas de têmpera e inscrições conforme o minério. Mantêm a densidade física
de um texel por unidade e as paletas existentes. As imagens de conceito não
são usadas como textura dentro do jogo.

Dezoito materiais mágicos/cristalinos têm movimento explícito na textura:
oito quadros sem interpolação, quatro ticks por quadro. Uma faixa estreita de
têmpera percorre a lâmina e pequenos pontos de inscrição pulsam; a base do
metal permanece estável. O ciclo dura 1,6 segundo. A animação usa os atlas PNG
e metadados nativos, com mapas auxiliares nas mesmas dimensões e cadência.

## Pegada vanilla

Foram lidos `assets/minecraft/models/item/handheld.json` e a textura da espada
de ferro diretamente do JAR Minecraft 26.3 usado pelo projeto.

A posição do centro do cabo vanilla, `(3.5, 3.5, 8)`, é usada como âncora.
A lâmina diagonal vanilla é comparada à lâmina vertical da katana com uma
compensação de -45°; as escalas de exibição vanilla são mantidas. A translação
é calculada para o personagem fechar a mão na parte superior do cabo,
abaixo da guarda. O cabo livre pode ser longo nas nodachis sem deslocar a mão
para a ponta do cabo. Os espelhamentos nativos de `ItemTransform.apply` são
considerados separadamente para as duas mãos.

## Verificação

- `python tools/generate_weapons.py --kinds katana`
- `python tools/validate_weapons.py`
- `python tools/validate_katanas.py` — 224 combinações de material/mão/câmera,
  afunilamento sem barriga e limite de escopo por hash.
- `gradlew.bat --offline build runWeaponGallery -PfocusKatana` — compara a
  espada de ferro vanilla e seis katanas nas duas mãos, em primeira e terceira
  pessoa, sem a armadura ocultando o punho.
