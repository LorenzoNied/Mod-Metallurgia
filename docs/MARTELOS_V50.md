# Martelos de guerra V50 — traseiras maiores

Correção da proporção dos 26 martelos com bico traseiro, usando a captura
enviada pelo usuário. O bico passa a ter base mais alta, maior alcance lateral
e mais espessura. Um colar sólido liga a traseira à cabeça original. Presas,
veios e inscrições acompanham o novo volume e conservam o tema do minério.

Os 30 malhos de duas faces conservam exatamente os arquivos anteriores.
Todas as outras peças dos 56 martelos, incluindo cabeça principal, cabo,
empunhadura, pomo e coroa, mantêm as mesmas geometrias. As transformações
de primeira e terceira pessoa, nas duas mãos, permanecem idênticas.

As texturas são reempacotadas para as novas faces mantendo o pintor em pixels,
um texel por unidade física, os mapas PBR e a transparência existente.
A animação dos martelos conserva oito quadros de quatro ticks; o gerador
agora registra essa duração por família para evitar que regenerar a geometria
adote os oito ticks usados por famílias posteriores.

## Reprodução e validação

O autor da geometria continua em `tools/warhammer_v24.py`, com a correção
V50 no bloco do bico. Os nomes das peças foram preservados para reaproveitar
os pintores, emissão e mapas PBR existentes.

```powershell
python tools/generate_weapons.py --kinds warhammer
python tools/validate_warhammers.py --preserved work/warhammer_v50/preserved.json --report warhammer_v50_validation.json --revision 50 --only-rear
python tools/validate_warhammer_rears_v50.py
python work/warhammer_v24/check_assembly.py
gradlew.bat --offline --no-daemon --no-parallel --console=plain -I work/warhammer_v50/check.init.gradle checkWarhammerVisuals build -x sourcesJar
```

A geração geral também pode reescrever a triangulação de modelos antigos,
por otimizações posteriores do exportador. Nesta entrega, os arquivos dos
30 malhos sem bico foram preservados diretamente do backup da etapa.

O verificador V50 compara com a geometria anterior: aumento real nas três
dimensões do bico, densidade das UVs, timing dos três mapas animados,
preservação das peças restantes e das 224 transformações de pegada.
Confere ainda os hashes dos 31.943 assets fora do lote e as outras entradas
do mapa de limites da galeria.

O teste Java lê os modelos pelo parser real `WeaponMesh`, confere o codec
nativo dos itens, a paridade com o datagen, os estados de cristal e os
fallbacks de materiais. Não abre cliente, mundo ou servidor.

As prévias são renderizações da geometria e dos atlas exportados. O comparativo
usa a mesma câmera e escala para o antes/depois de cada material.
Teste no jogo a cargo do usuário, conforme sua preferência.
