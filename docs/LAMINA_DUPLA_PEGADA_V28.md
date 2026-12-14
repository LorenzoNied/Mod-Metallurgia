# Lâmina dupla — empunhadura em terceira pessoa V28

Ajuste restrito às duas mãos em terceira pessoa, nos 56 materiais e nas fases
de cristal. Primeira pessoa, geometria, texturas e as outras armas preservadas.

O modelo já tinha a origem no cabo central, mas a camada de item na mão do
Minecraft aplica outra transformação: Rx(-90°), Ry(180°) e translação
(±1, 2, -10)/16 após a transformação do braço. Portanto, translação zero no
JSON deixava o centro do cabo na extremidade da mão, fora de sua palma.

A compensação em terceira pessoa é (0, -2, 2)/16. Isso leva a pegada ao centro
da palma (∓1, 8, 0)/16 no espaço do braço adulto. O modelo usa rotação
(0, ∓90°, ±10°), equivalente à inclinação longitudinal da espada vanilla,
que é desenhada na diagonal e usa ±55°. A escala continua 0,85.

O encaixe usa a transformação real da camada ItemInHandLayer e o cubo do braço
do PlayerModel, consultados no JAR do Minecraft 26.3 do projeto. A compensação
de braço fino que o PlayerModel aplica mantém o mesmo referencial da mão.

## Verificação

- 80 modelos e fases, 160 verificações de mão.
- Centro do cabo dentro da palma e eixo igual ao da espada vanilla.
- Comparação de todos os campos dos modelos, exceto os dois transforms
  autorizados; primeira pessoa, malhas e UVs permanecem iguais.
- Hashes dos 10.645 outros arquivos de arma/textura preservados.
- Compilação e conferência dos recursos e classes dentro do JAR.

A prévia é uma reconstrução técnica da transformação e do braço, não uma
captura do jogo. O teste em jogo continua manual pelo usuário: observar as
duas mãos em terceira pessoa, parado e atacando. Não foram executados galeria,
cliente ou GameTests.

Reprodução da alteração: `python work/double_blade_grip_v28/adjust.py`.
Validação: `python work/double_blade_grip_v28/validate.py`.
