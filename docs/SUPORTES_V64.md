# Suportes de armas e vitrine ampliada — V64

As armas e os escudos nos expositores usam o tamanho normal do jogador adulto em terceira pessoa. O ajuste ocorre no renderizador dos suportes; as poses dos modelos segurados e a arte das armas permanecem iguais à V63.

## Escala e orientação

`DisplayRenderer` resolve o modelo sem pose de item (`NONE`) e uma referência com `THIRD_PERSON_RIGHT_HAND`. `DisplayItemPose.measure` compara a dispersão dos mesmos pontos de extensão nos dois estados: a razão remove rotação e translação e recupera a escala uniforme autoral. Depois aplica 15/16, fator confirmado em `AvatarRenderer.scale` do Minecraft 26.3.

O posicionamento usa os limites reais resolvidos, incluindo lâminas laterais, pontas, guardas, cabos e relevos. As referências de escala de `FIXED` e os antigos fatores adicionais dos expositores deixam de diminuir as armas. A correção diagonal dos sprites vanilla é aplicada antes da orientação do suporte. Itens especiais sem extensões válidas voltam à pose anterior.

- Parede: arma centralizada, com a ponta para baixo e rotação de 45 graus preservada; a parte posterior fica à frente dos ganchos.
- Escudo: frente decorada voltada para fora, com espaço para a empunhadura traseira.
- Katanas: horizontais em duas alturas. O nível superior sobe quando necessário; extensões dos postes e novos berços acompanham o tamanho.
- Armeiro: distância entre itens calculada pela largura completa. A base e a travessa se prolongam; postes e pinos acompanham o eixo dos cabos. As armas não são reduzidas para caber em um bloco.
- Pedestal: lâminas adequadas ficam com a ponta encaixada; escudos, arcos e armas de impacto ficam apoiados na base, sem inversão indevida.
- Vitrine: arma completa dentro do vidro. A cúpula cresce em altura e largura para conter todo o giro do item.

## Vitrine e materiais

`DisplayCaseGeometry` desenha a vitrine inteira: base de pedra em três níveis, forro de veludo, postes de metal, reforços de latão, quatro paredes e teto de vidro. Sua dimensão visual mínima é aproximadamente 2,08 × 2,81 × 2,08 blocos. Com uma arma grande, a dimensão aumenta conforme o raio de giro e a altura reais. O objeto continua no tamanho da mão do jogador.

O modelo estático do bloco fica vazio para não deixar a antiga caixa de vidro atravessando a arma. O item de colocação tem uma malha 3D própria, com as mesmas 180 faces da vitrine vazia, centralizada para caber no inventário. O renderizador evita o desaparecimento das peças grandes quando só a base sai do enquadramento.

Há onze materiais próprios em pixels de 32 × 32: tábuas e madeira de carvalho, abeto e carvalho escuro, metal, latão, pedra, veludo e vidro. O acabamento usa cores limitadas, grãos e entalhes discretos, bordas iluminadas e junções escuras. Os mapas LabPBR diferenciam metal, madeira áspera, tecido e vidro liso; a aparência dos reflexos depende do shader instalado. Barras longas são divididas em trechos de um bloco para preservar a densidade dos pixels.

As ampliações pertencem à apresentação visual do móvel. O bloco de inventário e interação continua na posição original: coloque e retire itens pelo centro da base. Quantidade de slots, seleção dos slots, receitas, armazenamento e sincronização permanecem iguais. A prateleira de lingotes mantém sua disposição e seus materiais anteriores.

## Arquivos

- `client/render/DisplayRenderer.java`: resolução dos itens, seleção da pose e submissão dos móveis e das armas.
- `client/pose/DisplayItemPose.java`: medição, escala, folgas e disposição dos suportes.
- `client/mesh/DisplayCaseGeometry.java`: peças da vitrine dimensionadas conforme o item.
- `tools/display_assets_v64.py`: geração dos materiais, modelos de mobília e referências persistentes do datagen.
- `models/block/display/`, `models/item/display_case_v64.json` e `textures/block/display_v64/`: recursos visuais.
- `datagen/ModModelProvider.java`: mantém as novas referências ao regenerar os recursos, incluindo as gemas 3D da V63.

```powershell
python tools/display_assets_v64.py
```

Não corrigir apenas os suportes alterando `display.fixed` dos modelos das armas: essa pose também é usada em outros lugares. Não voltar a reduzir os itens para acomodar armas grandes; adaptar a mobília e as folgas.

## Verificação

Java 25 compilou as classes alteradas contra as dependências reais e o Minecraft preparado pelo Loom. Os testes executam `ItemStackRenderState.visitExtents`, `ItemTransform`, `PoseStack`, os cálculos de produção e a leitura nativa do item da vitrine no JAR candidato. Foram conferidos 1.685 modelos, 51.402 posicionamentos, 134.800 orientações e 422 conjuntos mistos. O maior erro de escala observado foi aproximadamente 0,00000012. Todos os perfis testados permanecem dentro da vitrine durante o giro.

As prévias mostram geometria com as matrizes exportadas pelo teste nativo; são renderizações externas, sem shaders, não capturas do jogo. Nenhum cliente, servidor ou mundo foi aberto. O empacotamento mantém os registros comprimidos de todos os arquivos anteriores que não mudaram. A compilação completa pelo Gradle não foi repetida nesta correção; foram compiladas as quatro classes fonte modificadas e executadas as verificações nativas do JAR.

Substitua o JAR V63 pelo V64 e reinicie o Minecraft. Confira uma arma pequena e uma grande na parede; o escudo visto de frente e de lado; duas katanas; quatro armas diferentes no armeiro; o pedestal; e a arma inteira dentro da vitrine. Deixe espaço ao redor dos móveis para exibir suas partes maiores.

## Vidro liso — V65

A textura do vidro agora usa uma única cor com alfa 9/255 em todos os pixels, sem riscos, bordas pintadas ou faixas. Os mapas de normal e reflexão continuam iguais. No renderizador, cada parede de vidro é desenhada como um painel contínuo, sem faces internas entre os trechos de um bloco; isso evita linhas de divisão por transparência. As barras opacas continuam divididas para preservar a densidade da textura.

Foram compiladas as classes do renderizador alterado com Java 25. A verificação do JAR executou o callback real de desenho do vidro e confirmou cinco painéis, trinta faces externas e nenhuma face interna. A integridade do arquivo foi conferida e os modelos, tamanhos, poses, materiais restantes e mapas PBR anteriores foram preservados. Nenhum jogo foi aberto. Substituir o JAR V64 pelo V65 e reiniciar o Minecraft.
