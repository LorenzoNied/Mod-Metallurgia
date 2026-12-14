# Armaduras de cavalo V49 — detalhes com volume real

Os 69 desenhos da V48 recebem relevos em cubos: os 63 materiais do Metallurgia
e as seis variantes vanilla. São placas sobrepostas nas laterais, proteção do
peito e do focinho, joelheiras, molduras dos emblemas e pequenos rebites. Alguns
materiais têm coroas, presas, galhadas ou cristais na proteção da cabeça.
Os volumes são moderados e respeitam o estilo Minecraft.

As peças se prendem às partes nativas do corpo, da cabeça e das pernas. O
modelo nativo continua fornecendo os movimentos de caminhada, pastejo e
empinada. A escala vem da transformação raiz do modelo original, atendendo
os cavalos vivos e os modelos de cavalos mortos-vivos. Nenhum atributo,
componente salvo, receita ou regra de equipamento foi alterado.

As texturas da V48 são preservadas, pixel por pixel, no quadrante original de
64 × 64. O atlas passa a 128 × 128 para comportar as UVs das peças extras;
isso mantém a densidade original de pixels. O couro continua com uma camada
tingível separada das fivelas e dos detalhes de cor fixa. Os mapas PBR também
são preservados e estendidos para os novos relevos.

O centro superior das costas permanece livre para a sela. As aberturas dos
olhos e das orelhas e a região dos cascos são verificadas. A camada da sela
continua usando o seu próprio modelo e textura nativos.

## Implementação

- `tools/horse_relief_v49.py`: gera os 69 desenhos de cubos e os novos espaços
  dos atlas. Usa as paletas e motivos da V48.
- `assets/metallurgia/horse_armor_relief_v49.json`: peças, partes de encaixe,
  coordenadas, materiais e UVs.
- `HorseArmorRelief`: cria e guarda um modelo por material e por modelo nativo.
  Os modelos antigos são liberados com seus renderizadores após recarga de
  recursos; não se troca a geometria de um modelo já enviado à fila de render.
- `HorseArmorLayerMixin`: mantém a seleção de texturas da V48 e escolhe o
  modelo com relevos somente na camada de armadura de cavalo.

O ponto de integração foi conferido no bytecode do jogo e segue a assinatura
documentada de [ModifyVariable](https://javadoc.io/static/net.fabricmc/sponge-mixin/0.17.4%2Bmixin.0.8.7/org/spongepowered/asm/mixin/injection/ModifyVariable.html).

## Reprodução e verificações

1. `python tools/horse_relief_v49.py`
2. Java 25: `gradlew.bat --offline --no-daemon -I work/horse_v49/check.init.gradle checkHorseRelief`
3. `python tools/validate_horse_relief_v49.py`
4. `gradlew.bat --offline --no-daemon --no-parallel --console=plain build -x sourcesJar`

Para refazer também a arte base, execute primeiro `python tools/horse_armor_v48.py`
e depois o gerador V49, antes de compilar. O validador compara a arte à cópia
V48 em `work/horse_v49/before`; mudanças intencionais na arte exigem nova base.

A conferência Java roda sem cliente ou mundo. Ela monta os cubos com as
classes reais do jogo, verifica 345 combinações de modelo/pose, a seleção dos
69 materiais, as UVs e a igualdade da geometria nativa original. As prévias
são renderizações desses modelos reais, sem shader; não são capturas do jogo.
O teste visual dentro do Minecraft fica com Lorenzo, conforme sua preferência.
