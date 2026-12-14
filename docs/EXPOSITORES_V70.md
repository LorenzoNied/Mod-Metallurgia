# Expositores refeitos e gemas 2D — V70

## Gemas originais

Jade, rubi, safira e topázio voltam aos sprites originais de 16 × 16 pixels, no inventário e na mão. As texturas, modelos planos e referências de item são idênticos aos arquivos da versão anterior às gemas 3D. O datagen agora mantém os quatro como itens planos.

As malhas e ícones experimentais das revisões anteriores permanecem arquivados e sem referência ativa. IDs, nomes, receitas e propriedades das gemas não mudam.

## Coleção de expositores

Foram refeitas sete famílias, totalizando dezessete variantes:

- Suportes de parede: placas com cantos recortados, moldura trabalhada, fundo de veludo e ganchos metálicos.
- Suportes de escudo: moldura recortada, fundo acolchoado e suporte central de metal.
- Suportes de katanas: pés e postes mais esbeltos, remates metálicos e berços finos ajustados à superfície da lâmina.
- Armeiros: estrutura aberta de madeira, pés largos, reforços e ganchos delicados.
- Prateleiras de lingotes: madeira trabalhada e ferragens discretas, mantendo a posição dos dois níveis de armazenamento.
- Pedestal: base lapidada com cantos recortados, frisos de metal e apoio acolchoado.
- Vitrine: base lapidada, perfis metálicos finos, remates de latão e cinco painéis de vidro liso.

Carvalho combina madeira quente e detalhes dourados; abeto recebe madeira escura e aço; carvalho escuro combina madeira profunda e dourado. Onze materiais de 32 × 32 pixels têm mapas normais e LabPBR próprios. O vidro mantém cor uniforme e alfa 9/255, sem riscos ou linhas pintadas.

Os dezessete ícones de inventário foram refeitos a partir dos novos móveis, com pixels nítidos e fundo transparente. A GUI usa sprites próprios; a vitrine na mão mantém uma malha 3D separada para evitar o antigo desaparecimento do ícone.

## Encaixe e tamanho das armas

As armas mantêm o tamanho da mão do jogador e as mesmas matrizes de posicionamento. Os contatos das 63 katanas continuam medidos na superfície real da lâmina. Os berços grandes foram substituídos por almofadas rasas, hastes finas e pequenos lábios de retenção. As peças móveis do suporte usam o metal correspondente ao acabamento da madeira.

A vitrine continua crescendo em torno do item inteiro. Sua nova estrutura não diminui a arma para fazê-la caber. Os IDs, slots, conteúdo armazenado, receitas e orientação dos móveis são preservados. A interação da vitrine ampliada continua no centro da base original.

## Arquivos e verificação

`tools/display_furniture_v70.py` exporta primeiro os materiais, modelos e ícones para `work/display_furniture_v70/stage`. A classe de datagen aponta para as referências V70. Os arquivos de execução em desenvolvimento também recebem os recursos e classes verificados; é necessário reiniciar o cliente para carregar as novas classes.

Compilação Java 25 dos quatro fontes de renderização/datagen alterados. Conferência de doze arquivos originais de gemas por igualdade de bytes, leitura nativa de 51 modelos, dezessete gráficos de item e 170 contextos, 58 peças de vitrine e 348 faces do item, nove dimensões de vitrine e vidro uniforme. O teste dos apoios confere 63 katanas, 189 pares e 756 contatos sem alterar a escala ou pose das armas.

As prévias usam os modelos, texturas e matrizes reais. São renderizações externas, sem shaders; não foi aberto Minecraft, mundo, servidor ou GameTests. A conferência visual no jogo fica com o usuário. Substituir o JAR anterior pelo V70 ou reiniciar o cliente de teste do projeto.
