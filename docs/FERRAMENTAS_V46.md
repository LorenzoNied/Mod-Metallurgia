# Enxadas e pás V46

Revisão das 56 enxadas e 56 pás, mantendo o acabamento Minecraft, os detalhes por minério e as posições de pegada da V45.

## Formato

- Enxadas: a lâmina possui uma curva contínua e suave, discretizada em pequenos degraus quadrados. A mudança de altura ao longo do centro da lâmina é de 1,5 a 2 unidades, sem o cotovelo vertical abrupto anterior. O fio e os ornamentos de cada material permanecem.
- Pás: a folha ficou mais estreita e com menor espessura. Na região superior da cabeça, a redução medida nos modelos é de 14,3–33,3% na largura e de 44,6–55,2% na espessura. Nervura e linhas decorativas também foram afinadas. Cabos e posições da mão foram preservados.

Os mapas de cor, normal e especular foram refeitos com o motor de texturas do projeto. Animação dos 27 materiais mágicos de cada família, transparência discreta dos cristais e emissão PBR continuam presentes.

## Arquivos e reprodução

Geometria: `tools/tool_hoe_v45.py` e `tools/tool_shovel_v45.py`. São os mesmos módulos usados pela infraestrutura V45, agora com os perfis revisados.

```powershell
python tools/generate_weapons.py --kinds hoe
python plugins/weapon_textures/engine.py generate --material all --weapon hoe --preset fantasy --output work/tools_v46/hoe-textures
python plugins/weapon_textures/engine.py apply --manifest work/tools_v46/hoe-textures/manifest.json
python tools/validate_tool_family_v45.py hoe --workdir work/tools_v46
```

Repetir para `shovel`. O validador agora aceita `--workdir`; o diretório padrão da V45 continua funcionando.

Backups anteriores à revisão: `work/tools_v46/before`. Os dois lotes de texturas também têm backups próprios do motor.

## Verificação e limites

Os relatórios em `work/tools_v46` verificam os 112 modelos distintos, as poses nativas, texturas, UVs, animações e transparência. A comparação de forma confere a curva suave e as reduções de largura e espessura, além das 448 poses de mão sem alteração. Os 15.142 recursos fora destas duas famílias são comparados por SHA-256 com a versão anterior.

O relatório entregue `validacao-enxadas-pas-v46.json` registra os resultados concluídos da compilação, validação geral, integridade do JAR e correspondência entre recursos/classes e o pacote. As prévias mostram os modelos reais; a comparação antes/depois usa a mesma escala dentro de cada par. O cliente e os GameTests não foram iniciados. A conferência visual no jogo fica com o usuário.
