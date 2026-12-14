# Machados de guerra fantasy V25

56 materiais com silhuetas e detalhes próprios. Há machados de uma lâmina com
contrapeso ou gancho traseiro, e versões de duas lâminas; alguns exemplares
têm lâminas desiguais. Cabos de 25–60 unidades autorais, com pegadas finas,
revestimentos, virolas, pomos e encaixes reforçados. Os exemplares mais longos
têm uma segunda faixa de pegada.

## Direção visual

Ferro e estanho usam lâminas barbadas com rebites e contrapeso. Chumbo,
tungstênio e carbeto têm cutelos largos e reforços de fortaleza. Prata e
umbrálio têm crescentes e ganchos; cobalto e mithril usam plumas. Brasânio,
ignita, furorita e cristal de sangue têm presas, chifres e aberturas na lâmina.
Astrálio e aurorita usam lâminas celestiais e estrelas vazadas. Cristal glacial
tem duas lâminas prismáticas desiguais; cristal etéreo usa asas de marfim,
guarnições douradas e cristal violeta. Os demais materiais têm combinações
explícitas de folhas, raízes, marés, terraços, raios, coroas e portais rituais.

## Estilo Minecraft e efeitos

Todas as faces são ortogonais. Curvas e diagonais usam degraus; os furos
atravessam a geometria. O fio tem 0,18 unidade de espessura, o bisel em degraus
tem 0,45 e o corpo tem 0,9–1,1. O encaixe é mais espesso e recebe relevos,
placas e nervuras que avançam sobre a raiz da lâmina.

Texturas originais pixeladas, sem suavização, com densidade física de um
texel por unidade. Os 13 materiais cristalinos têm somente o fio levemente
translúcido (alpha 228/255); o corpo se mantém legível. Os 27 materiais mágicos
têm oito quadros de quatro ticks e mapas LabPBR de emissão. Isso permite brilho
com shaders compatíveis e inscrições autoiluminadas, sem adicionar luz dinâmica
nos blocos vizinhos.

## Conferência e entrega

`tools/validate_war_axes.py` confere silhuetas, espessura do fio, atlas,
transparência, animações, faces quadradas e 224 combinações de mão/câmera.
`work/war_axe_v25/check_assembly.py` confere a conexão física de cada montagem.
Os demais arquivos de armas são preservados por hash, incluindo os martelos
V24 e os tridentes V23. O JAR é comparado com todos os recursos canônicos.

O usuário assumiu os testes no jogo. Esta entrega faz a compilação e a revisão
das prévias reais, sem iniciar a galeria automática. No jogo, conferir sobretudo
as duas mãos, o alcance visual dos cabos longos e o brilho com shader.

Na preparação desta entrega, o Gradle gravou o JAR completo, mas não retornou
da finalização da tarefa `jar`. A conferência independente confirmou o CRC de
todo o arquivo e a correspondência das 403 classes com a compilação. O build
final reutilizou esse arquivo já verificado (`-x :jar`), e a entrega compara
também todos os modelos e texturas do pacote com os recursos exportados.

## Referências

- [Fantasy Axe Concept — Kieran Stephen](https://k_stephen.artstation.com/projects/xzkbNO)
- [Battle Axe — Billy Jackman](https://billyjackman3d.com/projects/nQ9KVX)
- [Battle Axe Concept — Aleksey Niko](https://aleksys.artstation.com/projects/g2RqlZ)

A prancha conceitual foi gerada com a ferramenta integrada imagegen; ela serve
para orientar a composição e os detalhes. Os modelos e os atlas do mod são
produzidos em código e não incorporam arquivos dos artistas. As imagens
identificadas como modelos reais são renderizadas diretamente dos JSONs e
texturas exportados. O prompt exato acompanha a prancha em `outputs` do chat.
