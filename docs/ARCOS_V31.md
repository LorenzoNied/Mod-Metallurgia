# Arcos V31 — silhuetas e Yumi gigantes

Os 56 materiais foram distribuídos entre onze famílias de silhueta, inspiradas
na imagem enviada: longo/plano inglês, angular, egípcio, persa, mongol,
coreano, chinês, turco, assírio e Yumi. São adaptações fantasy em voxels, com
detalhes próprios por minério; não são réplicas históricas.

## Arcos japoneses simétricos

Prata, Cobalto, Platina, Mithril, Aço, Aço Damasco, Jade e Cristal Espiritual
ganharam arcos japoneses de 40–48 unidades. Conforme a correção final do
usuário, os braços superior e inferior têm o mesmo comprimento, e a flecha
fica no centro.
Os modelos têm acabamento mais fino, faixas de amarração, pequenos engastes
e inscrições, deixando a curva longa legível.

A inspiração visual vem da imagem fornecida. A simetria é uma adaptação
fantasy solicitada pelo usuário. Na escala de terceira pessoa, os arcos
japoneses ficam com cerca de 2,25–2,70 blocos de altura nominal. A comparação
em escala comum inclui uma referência do player de 1,8 m.

Todos os arcos têm pegada e encaixe da flecha no centro, braços de igual
comprimento e corda reta em repouso. Os 25 modelos de quatro braços em X
foram mantidos.

## Flecha reta e rígida

Haste, ponta e penas agora são construídas uma única vez e recebem somente
uma translação em X entre os oito estágios. A geometria não é recalculada em
uma posição diferente nem recebe curvatura, rotação ou mudança de escala
independente. Isso mantém toda a flecha reta e com a mesma forma na puxada.

Os braços e a corda se deformam; o cabo fica na mão. O encaixe recua na mesma
linha da flecha, Y=8 e Z=4. As poses de uso vanilla, velocidade por material,
munição, projéteis e habilidades permanecem nos sistemas existentes.

Preservados: estilo Minecraft, faces quadradas e diagonais em degraus,
texturas e PBR por minério, animações mágicas, transparência discreta de
pontas cristalinas e os detalhes da V30 nos arcos que não são Yumi.

## Arquivos e validação

- `tools/bow_shapes_v31.py`: 56 perfis, comprimentos, proporções e curvas.
- `tools/bow_v29.py`: gerador atualizado, animação e flecha rígida.
- `tools/bow_details_v30.py`: detalhes existentes e acabamento dos Yumi.
- `tools/validate_bows_v31.py`: corda reta, simetria, 448 variantes de
  flecha rígida, posições nativas, estágios, efeitos e preservação de recursos.
- `work/bow_v29/check_assembly.py`: contato exato das peças em 3D, incluindo
  o deslocamento da flecha como um conjunto rígido.

```powershell
python tools/generate_weapons.py --kinds bow
python tools/validate_bows_v31.py
python work/bow_v29/check_assembly.py
python tools/validate_weapons.py
python work/bow_v31/render.py
python work/bow_v31/scale.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

As prévias usam os modelos e atlas reais. O GIF mostra repouso, puxada e
retorno com câmera fixa. A prancha dos Yumi e a comparação com o player são
renders técnicos, sem abrir o cliente. Mixar não foi usado nesta revisão.

Teste no jogo: manual pelo usuário, conforme solicitado. Conferir os arcos japoneses
grandes, as duas mãos/câmeras, a corda parada e a flecha do início à carga
completa e na soltura. Cliente, galeria e GameTests não foram executados.

Correção final: simetria superior/inferior e flecha exatamente no meio, conforme pedido posterior do usuário.
