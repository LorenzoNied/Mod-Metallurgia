# Asas ajustadas — V67

Revisão das sete asas de fusão já aprovadas na V66: Cristal Astral, Cristal Anímico, Cristal Prismático, Ascendita, Valorita, Cataclismita e Infernita.

## Frente

Nervuras, encaixes, penas de cobertura, ornamentos, inscrições e detalhes luminosos foram acrescentados à face da frente. Cada camada usa a posição real da respectiva membrana ou fileira de penas; os detalhes não ficam enterrados na superfície. Paletas, pixels nítidos, cristal semitransparente, PBR e doze quadros de brilho por material foram preservados.

## Movimento

A batida agora é conduzida pelo ombro, com ritmo mais lento, curvas arredondadas e uma pequena diferença de tempo na resposta das pontas. A membrana, os ossos, as penas e os detalhes luminosos recebem a mesma deformação contínua. As faces largas são subdivididas apenas onde necessário à curvatura; não abrem frestas entre partes articuladas. As normais acompanham a dobra para que a iluminação não permaneça plana.

Abertura e recolhimento usam suavização exponencial independente da taxa de quadros, compartilhada entre os passes do mesmo personagem. No chão, o conjunto fica mais alto e inclinado para cima, com leve curvatura nas pontas. O movimento não concede novos poderes de voo: a mecânica de planar da V66 continua igual.

Referências consultadas:

- [Animation Mentor — Tutorial: How to Animate Birds in Flight](https://www.animationmentor.com/blog/tutorial-how-to-animate-birds-in-flight/): ombro conduzindo, dobra no cotovelo/punho e atraso das pontas.
- [Animation Mentor — Animating Toothless](https://www.animationmentor.com/blog/animating-toothless-insider-tips-from-how-to-train-your-dragon-2/): controles de curvatura e abertura das estruturas de uma asa de dragão.

O movimento é uma adaptação original desses princípios ao formato dos acessórios do Metallurgia; não foram copiadas animações prontas.

## Verificação

Compilação Java 25 dos quatro arquivos de renderização. O teste usa o parser, construtor de modelos e emissor de vértices reais do Minecraft/mod: 14 modelos adulto/bebê, 7 modelos emissivos, 364 poses, 3.000 verificações de simetria e 1.417 contornos triangulados. As UVs permanecem dentro dos atlas. A transição foi comparada em intervalos de tempo inteiros e fracionados.

Na pose adulta parada medida pelo teste, as sete asas ficam acima do plano dos pés. A menor folga é de aproximadamente 1,57 unidades de modelo, cerca de 0,098 bloco, na Infernita. A conferência visual no jogo, com caminhada, terreno irregular e diferentes armaduras, permanece manual.

As prévias mostram malhas compiladas. O GIF usa 24 poses por ciclo e câmera/escala fixas para não simular movimento com reenquadramento. Não foi aberto Minecraft, mundo ou GameTests.

Substitua o JAR V66 pelo V67, reinicie o jogo e confira frente/costas, repouso e voo em terceira pessoa. Os itens, receitas, escudos, capas e vidro liso permanecem os mesmos da V66.
