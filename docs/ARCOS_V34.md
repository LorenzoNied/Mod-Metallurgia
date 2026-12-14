# Arcos V34 — simetria dos quatro braços

Correção restrita aos 25 arcos de quatro braços. O eixo da abertura lateral
agora é constante: Z=4. A versão anterior deslocava esse eixo durante a
curva, o que produzia percursos diferentes entre um lado e o outro.

Um único braço fornece os outros três por espelhamento, nos planos Y=8 e
Z=4. Comprimento, curva, largura, recortes, ornamentos, UVs, transparência
e emissão correspondem nos quatro quadrantes. O espelhamento lateral
exportado é conferido nos 225 modelos desses arcos (repouso + oito puxadas).

## Pegada e flecha

O cabo continua fino e alinhado à estrutura. Nos arcos em X, seu eixo e a
corda compartilham o centro lateral Z=4. A âncora da mão fica na parte
encapada inferior do cabo, abaixo da linha da flecha. As transformações
compensam essa âncora para manter a palma no referencial nativo das duas
mãos e das duas câmeras. A orientação de disparo continua igual à vanilla.
A flecha permanece centralizada, reta e rígida durante a puxada.

## Preservação

Os 31 arcos de dois braços, incluindo os oito japoneses grandes, não são
regenerados. Seus recursos são comparados por SHA-256 antes e depois.
As outras famílias de armas, detalhes por minério, animações e PBR também
são preservados.

## Arquivos e verificação

- `tools/bow_v29.py`: eixo lateral fixo, geração dos quatro braços e pegada.
- `tools/bow_symmetry_v33.py`: reflexão das peças em Y ou Z.
- `tools/bow_lateral_v34.py`: espelhamento lateral das faces e UVs exportadas.
- `tools/validate_bows_v34.py`: iguala os conjuntos de células dos braços,
  compara faces e UVs dos quadrantes em todas as puxadas, confere a mão no
  cabo, a flecha e os efeitos, além das verificações anteriores.
- `work/bow_v29/check_assembly.py`: contatos reais entre as peças em 3D.
- `tools/validate_weapons.py`: validação geral dos recursos.

As prévias usam modelos e atlas reais. A vista frontal sem inclinação da
câmera torna a comparação dos quatro braços direta. O JAR é compilado e
seus recursos e classes são comparados ao projeto. O teste dentro do jogo
fica com o usuário; não são executados cliente, galeria ou GameTests.
