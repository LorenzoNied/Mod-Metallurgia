# Espadas longas V11 e ponta da espada grande de chumbo

Revisão solicitada: criar a família `longsword` seguindo o acabamento das
espadas grandes, com lâminas alongadas e larguras diferentes, guarda, cabo,
pomo, recortes e detalhes associados a cada material. Inclui a correção da
ponta da espada grande de chumbo, que antes não entrava na revisão restrita
aos perfis colossais.

## Referências e conceitos

Pesquisa realizada em 29/10/2026:

- [Anton Cermak — Fantasy Sword concept art](https://scifica.artstation.com/projects/abEP9):
  estudo de formas de espadas de fantasia para jogos.
- [Jared Dittamo — Crystal Charged Sword](https://jareddittamo.artstation.com/projects/yJ4165):
  silhueta, combinação de cristal com metal e guarda angular com inspiração
  em asas; referência de distribuição dos detalhes.
- [Clara Dies Valls — Crystal sword design](https://diesclara.artstation.com/projects/XgN6Xy):
  variação de proporções de lâmina e montagem de uma espada mágica de cristal.

Foram geradas duas pranchas de conceitos com imagegen, totalizando 12 estudos
de metais, materiais mágicos e cristais. As imagens orientam a direção de
arte. Os atlas e as geometrias usados pelo jogo foram produzidos pelo gerador
do projeto, sem importar modelos ou texturas dessas referências.

## Construção das 56 espadas longas

`tools/longsword_v11.py` contém 56 perfis explícitos. As lâminas-base têm de
44 a 82 unidades; os cabos têm de 8,5 a 15 unidades. As larguras variam de
2,75 a 8,5 unidades, com espessura de extrusão entre 0,65 e 0,95 unidade.
Essas dimensões precedem a escala por material já existente no projeto.

As proporções são mais alongadas que as das espadas grandes. Há perfis
estreitos, de cavaleiro, ombros reforçados, folhas, terraços, gelo, formas
astrais, nervuras e ondulações discretas. A ponta final fica centrada na
grade e termina em uma célula, com degraus quadrados. Todas as lâminas são
conectadas e todas as faces seguem a construção ortogonal de Minecraft.

As 56 guardas têm geometrias distintas mesmo depois de remover a escala por
minério e a posição do cabo. Cada perfil também escolhe a forma do pomo,
o padrão de revestimento do cabo e os detalhes associados ao material.
As famílias de pomos são combinadas com cores, engastes e acabamentos próprios;
não se afirma que todos os pomos isolados tenham contornos exclusivos.

As primitivas de montagem já validadas são reutilizadas com receitas próprias
da espada longa. Não há alteração temporária de tabelas globais das espadas
grandes durante a geração. As armas comuns têm construção mais discreta;
algumas versões especiais recebem raízes, garras, plumas, prismas ou nervuras
que avançam sobre uma pequena parte da base da lâmina.

## Pegada, texturas e efeitos

Os cabos permanecem finos e a mão fecha abaixo da guarda. A âncora usa a
espada vanilla como referência para primeira e terceira pessoa, nas duas
mãos. Anéis e pomos ficam abaixo da área da palma.

As texturas mantêm pixels nítidos, contraste do fio, paletas existentes e
densidade de aproximadamente um texel por unidade. Há padrões de aço dobrado,
faixas, costuras, inscrições e facetas quadradas. Os 87 vazados são aberturas
reais, e não manchas escuras pintadas na superfície.

Os 13 materiais de gemas/cristais têm corpo opaco e somente o fio levemente
translúcido, com alpha 228/255 e partição geométrica própria. Os 27 materiais
mágicos têm emissão LabPBR e animação de oito quadros, quatro ticks por quadro,
sem interpolação. Textura e mapas auxiliares acompanham a mesma cadência.

## Correção do chumbo

O perfil `lead/greatsword` recebe a ponta alta e centralizada mesmo tendo
lâmina-base menor que o limite das colossais. A correção preserva o corpo
abaixo do novo trecho final e a montagem V10. As outras 55 espadas grandes
permanecem com os arquivos anteriores.

## Validação

```powershell
python tools/generate_weapons.py --kinds greatsword --only lead
python tools/generate_weapons.py --kinds longsword
python tools/validate_longswords.py
python tools/validate_greatswords.py
python tools/validate_greatsword_details.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusLongsword
```

O validador específico confere 56 lâminas distintas e pontiagudas, 56 guardas,
224 âncoras, área da palma livre, continuidade, separação entre corpo e fio,
animação e emissão. O estudo visual do cliente compara a espada vanilla e
15 materiais nas duas mãos e duas câmeras, seis pontas de espadas longas,
a ponta da espada grande de chumbo e quatro materiais em duas câmeras à
noite: 79 capturas no total.

A comparação de escopo confere 12.875 arquivos das demais armas quando o
snapshot anterior estiver disponível. As prévias por software renderizam os
modelos e atlas reais; as capturas do cliente mostram o resultado com shader.
