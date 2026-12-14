# Estiletes V14 — agulhas de fantasia por minério

Revisão exclusiva da família `stiletto` nos 56 materiais. A direção segue
as armas aprovadas: faces quadradas, textura pixelada, cabo fino, pegada
baseada na espada vanilla e desenhos associados a cada minério.

## Pesquisa e conceitos

- [Cleveland Museum of Art — Stiletto](https://www.clevelandart.org/art/1916.1699):
  lâmina muito estreita e montagem expressiva como referência de proporção.
- [Théa B. — Flower Stiletto Dagger](https://angeruthea.artstation.com/projects/mqQJn1):
  pesquisa de conceito fantasy de estilete com linguagem vegetal.
- [Wrotzal — Dagger Nihilvath](https://wrotzal.artstation.com/projects/1Noq9Z):
  pesquisa de contraste entre cristal, guarnição, cor e identidade mágica.
- [Julio Nicoletti — Stylized Fantasy Daggers](https://julionicoletti.artstation.com/projects/89Xb6):
  pesquisa de silhuetas e montagens distintas em uma mesma família.

As referências orientam a direção visual; modelos e texturas externos não
são incluídos no mod. A pesquisa adicional da Royal Collection encontrou
o registro de um estilete, mas a página aberta não expôs a ficha do objeto;
por isso ela não fundamenta detalhes de construção ou medidas.

Duas pranchas de seis conceitos foram geradas com image_gen: metais e
magia; cristais e raízes. São estudos visuais. As pranchas de modelos reais
renderizam a geometria e os atlas efetivamente exportados para o jogo.
Os prompts completos acompanham os arquivos de saída.

## Construção e identidade

`tools/stiletto_v14.py` contém 56 receitas explícitas de lâmina, comprimento,
cabo, largura, ricasso, vazado, guarda, extensão, altura, terminações,
pomo, revestimento, ornamento, ponta, tema e tipo de nervura.

Comprimentos físicos de lâmina de aproximadamente 17,5 a 20,5 unidades de
modelo, compensando a escala de comprimento do material. São moderadamente
maiores que a lâmina da espada vanilla, mantendo a família estreita e
evitando as proporções das espadas longas e grandes. A rasterização em
meia unidade pode arredondar levemente cada medida.

As lâminas principais têm largura-base de 1,5 a 3 unidades; o ricasso
reforçado tem de 2,75 a 4,5. Os primeiros 30% carregam ombros, recortes,
terraços, aberturas e símbolos. O trecho superior fica estreito e afunila
até uma única célula na ponta. Deslocamentos discretos da ponta diferenciam
alguns minérios sem transformar o estilete numa lâmina de gancho larga.

Há 23 famílias de contorno combinadas com proporções e detalhes próprios.
Seções planas, nervura central, nervuras pareadas e relevos em terraços
variam o volume. Esses relevos são prismas quadrados ligados à lâmina,
recortados pelas células realmente ocupadas; não cobrem as aberturas.
Nos cristais, os relevos ficam limitados ao núcleo opaco e deixam o fio
translúcido livre.

As guardas variam entre cruzes, forquilhas, janelas, crescentes, plumas,
raízes, garras, prismas, sóis, órbitas e portais. Cabos, pomos, engastes,
costuras e ornamentos usam a receita do próprio estilete. As rotinas
compartilhadas recebem o perfil por argumento, sem modificar tabelas das
adagas e demais armas já aprovadas.

## Pegada e materiais

Cabos de 7,25 a 9 unidades-base, seção fina e retangular. A mão fica 2,75
unidades abaixo da guarda. O encaixe é conferido nas duas mãos e câmeras,
usando os pontos da espada vanilla. A cavidade para mão larga é verificada
em X, Y e Z. Engastes e guarnições inferiores ficam fora da palma.

Textura de aproximadamente um texel por unidade, sem pintura suavizada,
com faixas, costuras, nervuras e motivos associados ao minério. Geometria
em degraus, sem tubos, cilindros ou biséis suaves. Os 67 vazados são reais;
os pequenos símbolos são abstratos, sem afirmar leitura de escrita real.

As 13 aparências de gemas e cristais usam núcleo e montagem opacos, com
alpha 228/255 somente no fio e material translúcido real. Os 27 materiais
mágicos têm oito quadros a quatro ticks, sem interpolação, emissão em
faces e mapas LabPBR. Alpha da textura base é opacidade; alpha do mapa `_s`
é emissão e fica abaixo de 255 quando ativo.

## Verificação e reprodução

```powershell
python tools/generate_weapons.py --kinds stiletto
python tools/validate_stilettos.py
python work/stiletto_v14/check_assembly.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusStiletto -x sourcesJar
```

O validador específico confere 56 lâminas, 56 guardas, pontas finas,
224 âncoras de mão/câmera, cavidades livres, animação, translucidez,
emissão e arquivos exportados. A montagem completa verifica contato entre
peças, inclusive nervuras, guarnições e pomos.

A sessão isolada do cliente usa Steve de braço largo, Iris, Sodium e
Complementary com LabPBR. O estudo contempla 104 capturas: vanilla e 15
materiais nas duas mãos e câmeras; 12 montagens vistas de perto; quatro
comparações em escala física igual com a espada vanilla; 16 vistas com
peitoral; oito capturas noturnas. A instalação normal e a conta do jogador
não são alteradas.

Os modelos exportam `metallurgia:grip_anchor` para alinhar as comparações.
12.852 arquivos de modelos e texturas das outras armas são preservados
por comparação com o snapshot anterior à alteração.
