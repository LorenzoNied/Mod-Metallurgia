# Arcos V30 — cordas retas e flecha central

> Atualização em `ARCOS_V31.md`: novas silhuetas, oito Yumi assimétricos
> gigantes e flecha rígida em todos os estágios.

Revisão dos 56 arcos. Mantém as três classes de tamanho e os modelos de dois
ou quatro braços em X, com oito estágios de puxada e uso padrão do Minecraft.

## Corda e flecha

Em repouso, as extremidades opostas e o encaixe central pertencem à mesma
reta. Nos arcos tradicionais há uma corda reta; nos arcos em X são duas cordas
retas cruzadas no centro. Não existe o deslocamento lateral/vertical nem a
pequena dobra que havia no estado parado da V29.

A flecha fica no centro da armação e das cordas, inclusive em profundidade.
Sua haste passa por uma janela central. O cabo permanece na posição de pegada
aprovada, afastado do plano da flecha, unido à armação por suportes nas
extremidades da empunhadura. A flecha não atravessa o cabo nem a palma.

Durante a puxada, o encaixe central recua; os braços flexionam e as cordas
passam a formar o V de tensão. A haste, ponta e penas acompanham o mesmo
ponto central em todos os oito estágios. Ao soltar, o modelo retorna ao estado
parado pelo seletor de uso existente. A velocidade por material, munição,
projéteis e habilidades não foram alterados.

Internamente, o centro da armação/flecha é Y=8, Z=4, e a pegada fica em
(8,8,8). A separação de quatro unidades deixa passagem real para a flecha.
Em repouso, X do encaixe é exatamente igual ao X das pontas; na puxada,
somente o recuo em X altera o alinhamento das cordas. O eixo da flecha é -X.

## Diferenciação por material

Os contornos foram refinados com perfis de folha, onda, gancho, dentes,
terraços, prismas e asas. Além das proporções já próprias de cada material,
há uma tabela explícita de 56 combinações de suporte, terminais, alcance e
número de painéis em tools/bow_details_v30.py.

Metais comuns têm ferragens e rebites; chumbo/tungstênio usam painéis de
contrapeso; ligas polidas têm trilhos; materiais lunares usam ganchos; astrais
usam anéis vazados; cristais têm brotos e engastes; materiais de fogo ganham
mandíbulas/presas; etéreo e mithril recebem pinhões; materiais naturais usam
folhas com nervuras. Os detalhes acompanham a deformação dos braços.

Preserva faces quadradas, diagonais em degraus, textura na densidade física
Minecraft, cabos finos, mapas PBR e animações mágicas. Pontas e brotos de gema
usam alpha 228/255. O intervalo das texturas continua definido pelo gerador.

## Validar e gerar

```powershell
python tools/generate_weapons.py --kinds bow
python tools/validate_bows_v30.py
python work/bow_v29/check_assembly.py
python tools/validate_weapons.py
python work/bow_v30/render.py
python work/bow_v30/scale.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

A validação específica confere retidão em repouso, pontas opostas, posição
real da haste nas 448 variantes de puxada, ligação da corda ao encaixe,
estágios distintos, pegada e eixos comparados ao arco vanilla, transparência,
animações e preservação das demais armas. A verificação 3D confere contato
entre braço, ornamentos, cordas, apoio e flecha em repouso e puxada completa.

Prévias são renders dos modelos e atlas finais, com GIF da puxada e pranchas
de repouso, puxada completa, todos os materiais, vista frontal dos X e escala
comum com referência do player. Não são capturas do jogo.

Teste no jogo permanece manual pelo usuário. Conferir o arco parado, o início
da puxada, a carga completa e a soltura, nas duas mãos e câmeras. Nenhum
cliente, galeria ou GameTest foi executado nesta revisão.
