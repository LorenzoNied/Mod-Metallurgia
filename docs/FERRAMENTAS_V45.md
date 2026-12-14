# Ferramentas V45

## Entrega

Seis famílias elaboradas em sequência: picareta, pá, enxada, machado, martelo do ferreiro e tenaz. Cada família possui 56 modelos por material, totalizando 336 aparências principais. O formato da cabeça, proporções, encaixe, ornamentos e acabamento variam conforme o minério, além da paleta.

Os desenhos preservam a leitura da ferramenta: picareta com duas pontas, pá com folha e nervura, enxada com lâmina lateral, machado de trabalho com um fio e martelo de forja com face de impacto e pena. Cabos estreitos, contornos em degraus e detalhes em pixels seguem o estilo Minecraft.

## Texturas e pegada

- Densidade física de um texel por unidade do modelo e filtragem em pixels.
- Texturas feitas e aplicadas pelo motor `plugins/weapon_textures/engine.py`, com manifestos e backups em `work/tools_v45` e `work/weapon_textures/backups`.
- 27 materiais animados por família; oito quadros com oito ticks por quadro. Mapas PBR seguem a infraestrutura LabPBR existente. A aparência com shaders depende do shader utilizado.
- Partes cristalinas possuem transparência discreta, alfa 228/255.
- Âncora do cabo em `[8,4,8]`, ajustada à posição da mão dos modelos nativos para as duas mãos, em primeira e terceira pessoa.
- Picareta, pá, enxada e machado usam a referência `minecraft:item/handheld`; martelo usa `minecraft:item/handheld_mace`. O tenaz mantém a posição da palma e recebe orientação própria para transportar o recipiente em pé.

## Tenaz com cadinho

O modelo consulta o componente sincronizado `HELD_CRUCIBLE` já usado pelo jogo. Vazio, mostra as garras abertas. Carregado, combina as garras do material com o modelo do cadinho efetivamente transportado.

São três tamanhos de garras por material, totalizando 168 estados carregados, e seis recipientes comuns: pequeno, médio e grande, em cerâmica ou refratário. Os recipientes reutilizam a geometria e as texturas dos cadinhos existentes, incluindo as cintas quando presentes. As garras encostam no pescoço do recipiente.

Esvaziar o conteúdo mantém o recipiente visível; pousar o cadinho retorna às garras abertas. O conteúdo e a temperatura continuam nos dados originais do item. Esta alteração exibe o recipiente; não acrescenta representação visual dinâmica do metal líquido ou da temperatura dentro dele.

Os itens básicos `tongs` e `smith_hammer` também recebem os modelos novos em cobre.

## Implementação e reprodução

- Geometria compartilhada: `tools/tool_fantasy_v45.py` e módulos `tools/tool_<família>_v45.py`.
- Referências nativas: `tools/tool_native_v45.json`.
- Seleção do recipiente: `client/property/TongsHeldCrucible.java`.
- Geração nativa de seletores: `datagen/HeldTongsModels.java` e `ModWeaponModels.java`.
- Recursos principais: `models/item/weapons/<material>`, `textures/item/weapons/<material>` e `models/item/tool_accessories`.

Para regenerar uma família, executar a geração completa direcionada, seguida da exportação e aplicação de texturas:

```powershell
python tools/generate_weapons.py --kinds pickaxe
python plugins/weapon_textures/engine.py generate --material all --weapon pickaxe --preset fantasy --output work/tools_v45/pickaxe-textures
python plugins/weapon_textures/engine.py apply --manifest work/tools_v45/pickaxe-textures/manifest.json
python tools/validate_tool_family_v45.py pickaxe
```

Substituir `pickaxe` por `shovel`, `hoe`, `axe`, `smith_hammer` ou `tongs`. Usar a geração completa por família; não usar o modo legado `--poses-only` neste fluxo. Para tenaz, o motor também exporta os três tamanhos de garras carregadas.

## Verificação

Os relatórios individuais verificam os 56 modelos distintos, a posição da mão, animação, transparência e aplicação das texturas de cada família. `tools/validate_tongs_contacts_v45.py` confere o contato das garras, os recipientes em pé, as poses compartilhadas e a preservação do arsenal anterior por SHA-256.

O verificador Java em `work/tools_v45/ToolsVisualCheck.java` usa as classes reais do Minecraft para leitura dos seletores e malhas, paridade com o datagen, sincronização dos seis tipos de cadinho e transições vazio/carregado/esvaziado/pousado. Seu registro temporário existe somente no processo de verificação; não altera o registro de produção.

O relatório final `validacao-ferramentas-v45.json` registra os resultados efetivamente concluídos da compilação e das verificações, além da integridade e correspondência dos recursos e classes do JAR. As prévias são renderizações dos modelos reais, sem captura do jogo. O cliente e os GameTests não foram iniciados; a avaliação visual dentro do jogo permanece para o usuário.
