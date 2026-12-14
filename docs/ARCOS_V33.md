# Arcos V33 — simetria exata e identidades RPG

A parte superior de cada arco é a referência única para a parte inferior.
Geometria, recortes, espinhos, engastes, ornamentos, UVs, transparência e
emissão são espelhados no plano central da flecha (Y=8). Não basta que os
braços tenham a mesma altura: os detalhes correspondem face por face.
O espelhamento é aplicado nos 504 modelos, inclusive os oito estágios de
puxada dos 56 materiais. A flecha permanece uma peça rígida independente.

## Detalhes por material

`tools/bow_details_v33.py` define 56 identidades explícitas. Exemplos:
prata lunar; cobalto de falcão; platina coroada; mithril élfico; jade folhado;
aço samurai; damasco ondulado; brasanium de mandíbula; astralium de
astrolábio; bismuto escalonado; cristais de gelo, sangue, vazio, sol,
serafim e santuário. Cada perfil tem assinatura, alcance e posição próprios.
As novas marcas somam-se aos acabamentos de raiz e aos detalhes dos braços.

Foram mantidos os oito arcos japoneses grandes, os 25 modelos de quatro
braços, a empunhadura contínua fina da V32 e a pose aprovada na mão. Também
permanecem a corda reta em repouso, a flecha central e reta durante a puxada,
a textura Minecraft, as animações mágicas, o PBR e os cristais discretamente
transparentes. Outras famílias de armas não são alteradas.

## Validação

- `tools/bow_symmetry_v33.py`: copia os conjuntos de peças e espelha as faces
  e UVs exportadas; as duas metades usam o mesmo trecho do atlas.
- `tools/validate_bows_v33.py`: verifica cada par de faces, winding, UVs,
  transparência e emissão nos 504 modelos, além dos testes de pegada,
  flecha, efeitos, tamanhos e preservação dos recursos existentes.
- `work/bow_v29/check_assembly.py`: contatos reais de todas as peças em 3D.
- `tools/validate_weapons.py`: validação geral de recursos e densidade.
- `work/bow_v33/deliver.py`: integridade ZIP e comparação exata dos recursos
  e classes do JAR com o projeto compilado.

As prévias usam os modelos e atlas reais. A vista frontal usa câmera sem
inclinação vertical para permitir comparar a simetria; a animação usa
câmera fixa. Mixar e geração de imagens por IA não são usados nesta revisão.
O usuário realiza o teste no jogo, conforme combinado. Não são executados
cliente, galeria ou GameTests.
