# Gemas naturais 3D — V63

Os itens `metallurgia:ruby`, `metallurgia:jade`, `metallurgia:sapphire` e `metallurgia:topaz` agora usam malhas facetadas completas. Não são sprites extrudados: frente, verso, laterais e terminações têm volume próprio.

| Gema | Forma | Facetas |
|---|---|---:|
| Rubi | Coroa octogonal baixa, cintura larga e pavilhão profundo | 48 |
| Jade | Peça alongada de seção retangular e cantos chanfrados | 40 |
| Safira | Prisma hexagonal largo com terminação pontuda | 30 |
| Topázio | Prisma âmbar estreito e comprido com duas terminações | 30 |

As texturas são atlas RGBA de 128 × 128, com áreas de 16 × 16 por faceta, cores limitadas, inclusões pequenas e reflexos pintados em pixels. Não usar suavização ou gradientes fotográficos. Cada gema tem mapas LabPBR `_n` e `_s`; o material é dielétrico, sem marca de metal nem emissão mágica. Reflexos dinâmicos dependem do shader instalado.

O carregador existente `metallurgia:weapon_mesh` desenha as malhas usando o atlas normal de itens. Não foi criado outro renderizador. O inventário mostra uma vista inclinada; as transformações de primeira pessoa, terceira pessoa, chão e moldura seguem a base de `minecraft:item/generated`. A mão esquerda é espelhada pelo próprio código nativo.

## Arquivos e reprodução

- `tools/gem_items_v63.py`: gera as quatro malhas, as texturas e as referências dos itens.
- `src/main/resources/assets/metallurgia/models/item/gems_v63/`: modelos originais.
- `src/main/resources/assets/metallurgia/textures/item/gems_v63/`: atlas e mapas PBR.
- `src/generated/resources/assets/metallurgia/items/`: referências dos quatro itens.
- `ModModelProvider.gemModels`: mantém essas referências ao executar datagen novamente; as demais gemas continuam com seus modelos existentes.

```powershell
python tools/gem_items_v63.py
```

Somente os quatro itens de gema foram redesenhados. Blocos de minério, geodos, espécimes, armas, armaduras e cristais mágicos mantêm a arte anterior. Os ícones planos antigos permanecem disponíveis como texturas de partículas. Receitas, IDs, empilhamento e comportamento dos itens não mudam.

## Verificação desta revisão

As malhas são fechadas, com cada aresta compartilhada por duas faces, orientação externa consistente e UVs em áreas opacas do atlas. Os testes usam `WeaponMesh.read`, o método real de bake de `WeaponMeshModel`, o leitor nativo `CuboidModel` e os `ItemTransform` do Minecraft 26.3: 148 faces, 4.824 posições de vértices e 16 poses de mão verificadas. O teste fornece apenas uma região de atlas em memória para mapear UVs, sem GPU; essa adaptação não entra no mod.

A classe de datagen alterada foi compilada com Java 25 e com o JAR de Minecraft preparado pelo Loom do projeto. O JAR de entrega preserva os registros comprimidos de todos os arquivos anteriores que não mudaram, incluindo as correções V62. CRCs, ausência de duplicatas e exclusão de classes de teste são conferidos na entrega. Não foi aberta uma instância do jogo.

Substitua o JAR V62 pelo V63 e reinicie o Minecraft. No inventário criativo, procure Rubi, Jade, Safira e Topázio; confira o volume no inventário, segurando o item, no chão e em uma moldura. Com shader compatível, confira os reflexos das facetas.
