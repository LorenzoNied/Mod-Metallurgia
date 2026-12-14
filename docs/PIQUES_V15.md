# Piques V15 — hastes longas e cabeças próprias por minério

Revisão exclusiva da família `pike` nos 56 materiais, seguindo o estilo
aprovado: geometria quadrada, textura pixelada, regiões de pegada finas,
ornamentos por minério, fios cristalinos translúcidos e efeitos mágicos.

## Pesquisa e conceitos

- [Historic Jamestowne — Pike](https://historicjamestowne.org/collections/artifacts/pike/):
  relação entre haste longa, cabeça pontuda e tiras de reforço que prendem
  o encaixe à madeira.
- [Michele D'Agostino — Set of Spear](https://maicherart.artstation.com/projects/rRVQ3e):
  pesquisa de uma família de armas fantasy com cabeças e montagens distintas.
- [Isaiah Griffin — Fantasy Spear](https://yaboyzay.artstation.com/projects/v115dA):
  referência de apresentação de um objeto fantasy modelado a partir de
  conceito atribuído pelo artista a Roman Guro.

São referências de direção visual, não reconstruções históricas literais.
Modelos e texturas externos não são incluídos no projeto. Duas pranchas de
seis conceitos foram geradas com image_gen: metais/magia e cristais/raízes.
As pranchas de modelos reais renderizam a geometria e os atlas exportados.
Os prompts completos acompanham os arquivos de saída.

## Proporção e identidade

`tools/pike_v15.py` contém 56 receitas explícitas de comprimento de haste,
cabeça, largura, contorno, vazados, família do encaixe, extensão, altura,
terminação, ponteira inferior, revestimento, ornamento, deslocamento da
ponta, tema, tratamento da haste e quantidade de guarnições.

As hastes têm de 48 a 74 unidades físicas de modelo; as lâminas têm de
12 a 24, antes do pequeno arredondamento pela grade. A escala de comprimento
do minério é compensada na receita para manter essas proporções. A haste
ocupa a maior parte da arma e a cabeça permanece uma ponta central, com
ornamentos menores em volta do encaixe.

Há perfis em lança, folha, lanceta, presa, geodo, terraços, falcão, onda,
raio e ritual. Cada combinação tem proporções, vazados e detalhes próprios.
Pontas laterais e braços do encaixe são ornamentos curtos; não são três
lâminas principais de um tridente. Os 83 vazados são aberturas reais com
pontes sólidas. Os pequenos símbolos são abstratos, sem afirmar uma leitura
de escrita real.

Os encaixes incluem cruzes, janelas, crescentes, plumas, raízes, garras,
prismas, sóis, órbitas e portais. Tiras longitudinais descem pelo alto da
haste com rebites, e ornamentos curtos avançam sobre a raiz da lâmina.
As ponteiras inferiores variam em famílias como semente, presa, escudo,
estrela, crescente, forquilha, terraço e âncora.

As hastes usam tratamentos próprios: freixo, madeira escura, avermelhada,
ébano, marfim, carvão, floresta, geada, astral, abissal e violeta. Faixas,
engastes e guarnições seguem a paleta do minério.

## Pegada e geometria

A pegada principal fica a 36% do comprimento da haste medido desde a base.
Sua região revestida tem 9,5 unidades-base, com seção fina de cerca de
1,2 por 1 antes da escala por minério. O revestimento tem pequena espessura
sobre a haste, sem faces coincidentes. Uma segunda faixa de 5 unidades fica acima,
como detalhe para apoio; esta revisão não adiciona uma nova animação de
duas mãos. As ferragens ficam fora do volume reservado à palma.

O ponto de contato permanece no local de referência da espada vanilla nas
duas mãos e câmeras. A apresentação em primeira pessoa usa rotação própria
para apontar a haste para a frente, mantendo a localização da mão. A terceira
pessoa conserva a apresentação já usada nas outras armas da coleção.

Todos os componentes finais são malhas ortogonais: isso permite uma haste
longa sem ultrapassar o limite de coordenadas dos cuboides nativos nem
reduzir a arma para caber nesse limite. A haste é contínua, os relevos são
prismas quadrados e as peças da montagem mantêm contato real. As pequenas
ferragens são convertidas para uma grade de um quarto de unidade; a haste
e a cabeça usam principalmente meia unidade. Não há cilindros, tubos ou
biséis suaves.

## Texturas e efeitos

Texturas pixeladas com densidade aproximada de um texel por unidade. Os
revestimentos usam faixas, costuras, diagonais, losangos, motivos vegetais
e símbolos associados ao minério. A madeira tem variação discreta ao longo
da haste, sem ruído fotográfico ou pintura suavizada.

As 13 aparências de gemas e cristais têm núcleo, encaixe e haste opacos;
somente o fio recebe alpha 228/255 e material translúcido real. Os 27
materiais mágicos usam oito quadros a quatro ticks por quadro, sem
interpolação, emissão nas faces e mapas LabPBR. Alpha da textura base é
opacidade; alpha do mapa `_s` controla emissão e fica abaixo de 255 quando
ativo. As nervuras não cobrem os vazados nem o fio translúcido.

## Reprodução e conferência

```powershell
python tools/generate_weapons.py --kinds pike
python tools/validate_pikes.py
python work/pike_v15/check_assembly.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusPike -x sourcesJar
```

O validador específico confere 56 cabeças, 56 encaixes, pontas finas,
224 âncoras de mão/câmera, cavidades livres, animação, transparência,
emissão e os arquivos exportados. A checagem de montagem completa inclui
haste, nervuras, rebites, guarnições e ponteiras.

A sessão isolada usa Steve de braço largo, Iris, Sodium e Complementary
com LabPBR. O estudo contempla 104 capturas: vanilla e 15 materiais nas
duas mãos e câmeras; 12 cabeças aproximadas; quatro comparações em escala
física igual com a espada vanilla; 16 vistas com peitoral; oito capturas
noturnas. A instalação normal e a conta do jogador não são alteradas.

`metallurgia:grip_anchor` e `metallurgia:pike_head_start` registram os pontos
de apoio para a conferência visual. 11.491 arquivos de modelos e texturas
das outras armas são preservados por comparação com o snapshot anterior.
A limpeza externa de mangual, faca de arremesso, machado de arremesso e
martelo do trovão foi respeitada: 1.352 arquivos dessas famílias foram
removidos fora desta revisão. O snapshot original foi mantido, e o registro
`work/pike_v15/external_cleanup.json` documenta a diferença. Os inventários
de conferência agora seguem as famílias ainda ativas no registro do mod.
Também foram removidas 28 referências geradas que ainda apontavam para
esses itens/peças: quatro na tag `minecraft:swords` e quatro em cada um
dos seis seletores de moldes e peças. As referências da tag impediam o
carregamento do mundo e dos encantamentos. O gerador Java já usa o registro
atual; os JSONs gerados estavam desatualizados.

Na conferência final, esses sete JSONs foram sincronizados de forma dirigida
com a saída de recursos já processada e o comando de build usou também
`-x processResources`. O conteúdo de cada um é comparado por hash com o JAR
entregue. O comando normal acima continua válido para reconstruções futuras.
Antes do empacotamento definitivo, 10.441 arquivos duplicados antigos foram
removidos somente do cache de saída, nas pastas aninhadas `weapons/weapons`.
Nenhum deles existia nas duas árvores de fontes de recursos. O conjunto
de modelos e texturas de armas do JAR é comparado integralmente com as
fontes, além da comparação dos conteúdos por hash.
