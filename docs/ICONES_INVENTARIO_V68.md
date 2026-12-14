# Ícones dos expositores — V68

Criadas dezessete texturas próprias de inventário, com 32 × 32 pixels, fundo transparente, contornos nítidos e cores coerentes com os móveis. Sem suavização. A vitrine mantém o vidro limpo, sem riscos decorativos.

Inclui suportes de parede, suportes de escudo, suportes de katanas, armeiros e prateleiras de lingotes em carvalho, abeto e carvalho escuro, além do pedestal e da vitrine.

## Aplicação

Cada definição de item usa um seletor nativo `minecraft:display_context`: o contexto `gui` recebe o novo sprite; as outras vistas recebem exatamente o modelo usado na V67. Os modelos colocados, as poses na mão, o encaixe das armas e as dimensões da vitrine não mudam.

`ModModelProvider.displayModels` gera os sprites e o seletor ao executar datagen, para as referências não voltarem ao modelo anterior. As texturas ficam em `textures/item/display_icons_v68`, e os respectivos modelos planos, em `models/item/display_icons_v68`.

O gerador procedural `tools/display_icons_v68.py` exporta os recursos primeiro em `work/inventory_v68/stage`, com uma prévia ao lado. Não depende de serviços de imagens.

## Texturas dos minerais já incluídas

A auditoria do JAR V67 confirmou, por comparação de bytes, os 563 arquivos da revisão V51 de minérios, blocos refinados e estandartes em `mineral_v51`. Também confirmou os dezesseis arquivos dos modelos/texturas PBR das gemas 3D da V63 e as quatro referências de itens: rubi, jade, safira e topázio.

Esses arquivos continuam intactos na V68. As alterações de asas da V67 e os outros recursos do mod também são preservados. Reflexos dinâmicos dos materiais continuam dependendo de shader compatível com os mapas PBR.

## Verificação

Compilação Java 25 da classe de datagen alterada. Leitura e regravação pelo codec nativo de dezessete definições de item, leitura dos dezessete modelos planos e 170 verificações da propriedade nativa de contexto. O JSON produzido corresponde ao codificador usado pelo datagen; os modelos de fallback são iguais aos da V67.

Conferidas dimensões, transparência e dezessete PNGs diferentes, integridade CRC do JAR, ausência de entradas duplicadas e preservação dos registros comprimidos de todos os arquivos anteriores não alterados.

As prévias ampliam os PNGs reais com vizinho mais próximo. Nenhum jogo, mundo, servidor ou GameTests foi iniciado. Substitua o JAR V67 pelo V68 e reinicie; confira os ícones no inventário criativo, barra de acesso rápido e baús.
