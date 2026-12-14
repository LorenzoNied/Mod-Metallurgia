# Armaduras de cavalo V48

São 69 desenhos de textura: os 63 materiais do Metallurgia, incluindo as sete
fusões, e as seis armaduras vanilla (couro, cobre, ferro, ouro, diamante e
netherita). A mudança aparece na armadura vestida pelo cavalo.

Cada material tem um emblema, guarnições e um arranjo de detalhes próprio.
As estruturas incluem costuras, escamas, placas rebitadas, placas largas,
filetes, motivos de folhas, entalhes, facetas e inscrições. Os desenhos seguem
as paletas já usadas pelas armaduras do jogador; as fusões recebem paletas
derivadas dos seus dois materiais. Couro vanilla continua aceitando tintura:
a base neutra recebe a cor e a camada das fivelas/costuras permanece separada.

## Modelo e texturas

O modelo, as UVs e a animação continuam nativos do Minecraft 26.3. As texturas
têm 64 × 64 pixels, a resolução nativa, sem suavização. A máscara de cobertura
preserva os espaços dos olhos e do focinho. Nenhum novo modelo de cavalo ou
alteração de proporções é aplicado.

Há mapas normais e de material no padrão LabPBR, com emissão em inscrições
mágicas compatíveis; o efeito desses mapas depende do shader. As texturas de
entidade são estáticas: metadados de animação de sprites não são usados como
se animassem automaticamente texturas avulsas de entidades.

Os ícones acompanham os materiais. Os modelos 3D de item já existentes são
preservados fora da interface; os materiais sem modelo antigo usam o novo
ícone nativo. A armadura vanilla mantém sua seleção e equipamento originais.

## Integração

`HorseArmorVisuals` seleciona um recurso de equipamento por minério somente
numa cópia de renderização da armadura forjada. O objeto salvo, a cor de
tintura, os atributos e as regras de equipamento permanecem intactos. Isso
também atende armaduras criadas antes da V48. A troca está limitada à camada
nativa `HORSE_BODY` e a itens forjados do tipo `HORSE_ARMOR`.

`HorseArmorModels` preserva os seletores de ícones em execuções futuras do
datagen. Os recursos usam `equipment/horse_v48/<material>.json` e
`textures/entity/equipment/horse_body/horse_v48/<material>.png`.

O Mixar foi consultado e retornou “iniciando ou indisponível”. O trabalho foi
feito no formato nativo do projeto. As prévias são renderizações das malhas
e UVs extraídas das classes reais do jogo, com as texturas finais aplicadas,
sem shader. Não são capturas dentro do Minecraft. Uma compensação mínima de
profundidade no renderizador de prévia evita superfícies coplanares; nenhum
vértice do modelo de produção é alterado.

## Reprodução e validação

1. Java 25: `gradlew.bat --offline --no-daemon -I work/horse_v48/check.init.gradle extractHorseNative`
2. `python tools/horse_armor_v48.py`
3. `python tools/validate_horse_armor_v48.py`
4. Java 25: `gradlew.bat --offline --no-daemon -I work/horse_v48/check.init.gradle checkHorseVisuals`
5. `gradlew.bat --offline --no-daemon --no-parallel --console=plain build -x sourcesJar`

A conferência nativa roda sem cliente ou mundo: verifica os códigos de
equipamento, a seleção por material, a preservação dos componentes do item,
o seletor do datagen e o ponto de injeção da camada nativa. A validação de
recursos compara os padrões sem depender das cores, as máscaras, as UVs,
as camadas de tintura, os mapas PBR e os hashes dos demais recursos.
O teste visual dentro do jogo fica com Lorenzo, conforme sua preferência.
