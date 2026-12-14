# Minérios, blocos refinados e estandartes V51

Foram refeitos os 51 blocos naturais de minério do mod (38 materiais), os
47 blocos refinados de metal/liga e os 47 estandartes de parede existentes.
Não foram acrescentados registros, receitas ou materiais. Armas, armaduras,
mineração, loot e propriedades dos metais conservam seus sistemas atuais.

## Texturas

As novas texturas de minério e metal usam 16 × 16 pixels, com um texel por
unidade física do bloco. A rocha continua sendo a textura nativa do Minecraft:
pedra, ardósia, netherrack ou pedra do End. A camada mineral transparente tem
grãos, placas, agulhas, veios bifurcados, estratos, fissuras, prismas ou cristais
conforme o material. Bismuto recebe terraços com reflexos iridescentes.

Os blocos refinados têm superfícies polidas, reflexos em faixas quadradas,
juntas, engastes e marcas próprias. O aço Damasco tem linhas de dobra;
bismuto tem terraços; as ligas mágicas recebem pequenos acentos luminosos.
As assinaturas de estrutura são distintas para todos os materiais de cada lote.

Cada PNG acompanha mapas `_n` e `_s` no mesmo formato LabPBR já usado pelo
arsenal. Faces minerais recebem mais polimento; juntas e tecido continuam
foscos. Os reflexos pintados aparecem no jogo padrão. Reflexo dinâmico depende
do shader e de seu suporte/configuração PBR. O shader não foi executado nesta
etapa. As prévias mostram o albedo real com iluminação simples, sem simular
reflexos de shader.

Os acentos mágicos animados usam oito quadros de oito ticks, sem interpolação,
com os três mapas sincronizados. A pedra e as silhuetas permanecem imóveis.

## Estandartes

O tecido aumenta de 14 × 16 para 16 × 28 unidades físicas. Os PNGs de tecido
têm 16 × 32 pixels; as últimas quatro linhas são transparentes. Os UVs usam
os 28 pixels correspondentes ao tecido, mantendo a densidade original do
Minecraft. Não é uma textura pequena esticada num modelo maior.

Brasões grandes, escudos bordados, costuras, barras metálicas, ponteiras e
recortes na bainha variam por material. Oito construções de suporte se
combinam com 47 pinturas distintas. As barras usam a nova superfície do
respectivo metal. O tecido permanece opaco onde existe, com recortes duros
transparentes e sem desfoque.

A barra fica no ponto de fixação anterior na parede e o tecido cresce para
baixo. A caixa de seleção acompanha as novas dimensões nas quatro direções;
o tecido continua sem colisão e usa o mesmo sistema de colocação do bloco.
Os estandartes existentes nos mundos mantêm seus IDs e orientações.

## Arquivos e reprodução

- `tools/minerals_v51.py`: fonte procedural dos pixels, mapas PBR, animações e modelos.
- `src/main/resources/assets/metallurgia/{textures,models}/block/mineral_v51`: novos recursos.
- `datagen/MineralDecorModels.java`: definições compartilhadas com o datagen.
- `display/TapestryBlock.java`: seleção maior, mantendo fixação e ausência de colisão.
- `tools/validate_minerals_v51.py`: cobertura, estruturas distintas, UVs, mapas, animação e preservação.

```powershell
python tools/minerals_v51.py
python tools/validate_minerals_v51.py
gradlew.bat --offline --no-daemon --no-parallel --console=plain -I work/minerals_v51/check.init.gradle checkMineralVisuals build -x sourcesJar
```

O teste Java usa o parser nativo `CuboidModel`, compara os 145 modelos com as
definições do datagen e verifica as quatro caixas de seleção. Não abre cliente,
servidor ou mundo. A comparação de hashes protege 32.128 assets fora do lote,
incluindo o arsenal e as armaduras de cavalo. O pacote final é conferido contra
todos os assets e classes compiladas atuais.

Teste visual no Minecraft a cargo do usuário: conferir os estandartes nas
quatro paredes, os símbolos e as faces polidas com o shader escolhido e PBR
habilitado. As prévias são renderizadas dos modelos e texturas exportados.
