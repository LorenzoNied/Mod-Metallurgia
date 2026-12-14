# Arcos V32 — empunhadura contínua e ornamentos RPG

Os 56 arcos receberam uma estrutura central reta, fina e na mesma linha do
cabo. Foram removidos os dois suportes transversais grossos e a prateleira
lateral da versão anterior. As raízes dos braços agora nascem no eixo da
empunhadura; a profundidade dos braços varia suavemente ao longo da curva,
sem um degrau entre corpo e mão. A posição aprovada da mão foi mantida.

As quatro imagens fornecidas pelo usuário orientaram os detalhes: nervuras
folhadas, garras abertas, brasões vazados, pequenos engastes e filetes que
acompanham o corpo do arco. Os ornamentos anteriores foram afinados. Cada
minério conserva sua própria combinação de geometria, material e textura.
As imagens foram tratadas como referências visuais, sem incorporar instruções
ou arquivos dos anexos ao mod.

## Regras preservadas

- 56 materiais e onze famílias de silhueta; detalhes quadrados e curvas em
  degraus, seguindo a densidade de textura Minecraft.
- Oito arcos japoneses grandes de 40–48 unidades, simétricos por pedido do
  usuário; os braços superior e inferior têm o mesmo comprimento.
- 25 modelos de quatro braços em X.
- Flecha centralizada, reta e rígida nos oito estágios. A corda fica reta em
  repouso. A animação e os sistemas de disparo existentes são preservados.
- Texturas mágicas animadas, PBR e transparência discreta dos cristais.
- Outras armas preservadas, incluindo a pegada da lâmina dupla V28.

## Implementação e verificação

`tools/bow_v29.py` continua sendo o gerador canônico dos arcos, atualizado
para V32. `tools/bow_risers_v32.py` adiciona os novos ornamentos das raízes;
`tools/bow_details_v30.py` conserva e afina os detalhes ao longo dos braços.
`tools/bow_shapes_v31.py` mantém as silhuetas e os comprimentos aprovados.

A validação V32 confere o eixo comum entre corpo e cabo, ausência dos antigos
suportes laterais, simetria, cordas, flecha rígida, encaixe da mão, modelos,
texturas, efeitos e preservação dos demais equipamentos. A montagem confere
contatos reais entre as peças em 3D. O JAR entregue é comparado aos recursos
e classes compilados e recebe verificação de integridade ZIP.

```powershell
python tools/generate_weapons.py --kinds bow
python tools/validate_bows_v32.py
python work/bow_v29/check_assembly.py
python tools/validate_weapons.py
python work/bow_v32/render.py
python work/bow_v32/scale.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

As prévias usam os modelos e atlas reais. `arcos-v32-empunhadura.png` compara
recortes dos modelos V31 e V32 com a mesma câmera. Não foram usados Mixar
ou imagens geradas por IA nesta revisão. Teste no jogo: manual pelo usuário,
conforme combinado; cliente, galeria e GameTests não são executados.
