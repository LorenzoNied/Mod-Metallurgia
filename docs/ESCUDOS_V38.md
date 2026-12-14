# Escudos V38 — contornos, tamanhos e encaixe da mão

## Contornos menos quadrados

A placa, moldura e painel frontal agora são extrusões contínuas de polígonos. As bordas usam diagonais e curvas em facetas, com cantos suavizados por pequenos chanfros. Os broquéis têm contorno mais circular; os escudos de folha, gota, prisma e brasão conservam sua identidade. Os relevos continuam em pixels nítidos, sem filtro de suavização.

A malha principal deixa de ser uma escada de células. Cada camada principal é fechada, com frente, verso e paredes laterais. As texturas mantêm a densidade física do Minecraft e seus mapas PBR.

## Três tamanhos reais

- 14 pequenos, com placas de aproximadamente 10,5 a 14 unidades de altura: broquéis e escudos de visual ágil para parry.
- 26 médios, com placas de aproximadamente 18 a 23 unidades.
- 16 grandes, com placas de aproximadamente 28 a 34 unidades.

O tamanho altera a geometria do corpo e dos ornamentos. A alça e seus suportes permanecem dimensionados para a mão. A imagem de comparação usa câmera e escala física iguais. O pedido de escudos de estilo parry foi tratado como direção visual; os poderes e regras de bloqueio existentes foram preservados.

## Correção da pegada

A revisão V37 copiou os valores de exibição do escudo especial vanilla, mas não compensou a diferença de origem entre esse renderizador e os modelos comuns. Isso afastou os escudos do braço. O código nativo de `ItemTransform.apply` confirma uma translação de -0,5 bloco em todos os eixos, também no caminho especial. O teste anterior comparava posições com a mesma hipótese incorreta de origem e não detectava esse afastamento.

Na V38, as poses em primeira pessoa compensam explicitamente essa origem. Em terceira pessoa, a posição é calculada com o `ItemInHandLayer` real: rotação X=-90/Y=180, deslocamento da mão e espelhamento esquerdo. A alça fina fica centrada na palma do braço, em repouso e bloqueio, preservando as rotações nativas.

A validação usa a palma local (-1,8,0) para a direita e (1,8,0) para a esquerda. Confere 224 encaixes em terceira pessoa e 1.344 correspondências de origem em primeira pessoa. A prévia do braço é uma reconstrução técnica com os modelos exportados, comparando o JAR V37 com V38; não é captura dentro do Minecraft.

## Preservado

Os 56 brasões e identidades de material, efeitos mágicos animados, aplicações de cristal levemente transparentes e troca de repouso/bloqueio continuam. Os arcos V36 e as demais armas são conferidos por hashes.

Os arquivos principais continuam em `tools/shield_v37.py`, com validação nova em `tools/validate_shields_v38.py`. Os registros ficam em `work/shield_v38`. O teste final dentro do Minecraft fica com Lorenzo, conforme solicitado.
