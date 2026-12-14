# Armaduras de fusão V55 — silhuetas grandes e conjuntos próprios

Revisão de 5 de novembro de 2026. Atende aos pedidos mais recentes de Lorenzo: corrigir a máscara do Cristal Anímico, diferenciar mais as fusões dos minérios originais, permitir cores extras de acabamento e criar armaduras épicas com asas, chifres, peitorais esculpidos, viseiras e proteções de pernas maiores.

São **sete conjuntos / 28 peças**. Todas as estruturas externas desta revisão são construções próprias das fusões: não são importadas malhas dos 14 conjuntos de origem. A associação aos dois minérios continua identificando a fusão, seus IDs, receitas e poderes existentes.

| Conjunto | Construção principal | Costas e grande silhueta | Cores extras pontuais |
|---|---|---|---|
| Cristal Astral | Elmo astral com arco ligado ao casco, viseira em V esculpida, peito de pinhões e nervuras celestes | Asas abertas de lâminas e penas metálicas, faixa inferior do vazio | Ouro pálido e esmalte noturno |
| Cristal Anímico | Casco ritual, mandíbula contínua com boca recuada, presas ligadas e olhos reais livres; peito convexo com nervuras rituais | Chifres ramificados maiores, leque dorsal e talismãs compridos | Marfim envelhecido e bronze ritual |
| Cristal Prismático | Capacete de catedral com contrafortes e queixeira contínua; peito convexo com coração prismático vertical | Asas de prismas, facetas de vidro selecionadas e ombreiras de cristal | Esmalte ameixa e madrepérola |
| Ascendita | Capacete de folhas com proteção central do rosto; peito esculpido como árvore, grandes ombreiras de raízes | Asas de folhas com ramificações e guarnições claras | Cobre de folhas e âmbar |
| Valorita | Casco de guerra com nariz central, queixeira e presas; leão volumoso esculpido no peito | Grandes ombreiras de escudo, cristas dorsais e proteções pesadas nas pernas | Esmalte petróleo e aço envelhecido |
| Cataclismita | Casco de tempestade com viseira em degraus e máscara facetada; peito de circuitos com bobina octogonal | Asas abertas de condutores/raios e crista bifurcada alta | Bronze cinzento e porcelana |
| Infernita | Máscara de fornalha com barras verticais, escamas convexas e coração incandescente comprido | Asas escuras de membrana, nervuras de brasa e garras | Aço de cinzas e marfim queimado |

## Máscara do Cristal Anímico

A imagem do usuário marcou a boca e as laterais inferiores. O desenho anterior tinha tiras e placas pequenas com aparência solta. Na V55, a mandíbula é uma placa contínua ligada às bochechas, com nariz, lábios e queixo conectados. A boca escura está recuada em relação à moldura; as presas são pequenas e presas ao lábio. A testa e a região dos olhos permanecem abertas, mostrando a skin real. A comparação é renderizada da geometria nativa em `capacete-animico-v55-antes-depois.png`.

## Cores, textura e volume

A regra anterior de usar somente as duas famílias de cor foi flexibilizada pelo usuário. Manter uma cor dominante nas placas e outra nas guarnições, mas permitir esmalte, marfim, cobre e outros acabamentos em áreas pontuais. Não transformar toda placa em uma cor diferente. As cores auxiliares constam de `palette.finish`, `palette.enamel` e `paint_color` nas peças correspondentes.

Texturas com um texel por unidade, sombreado pixelado, UVs explícitos, sem blur. Cada conjunto recebe um motivo de gravação próprio: estrela, selo ritual, prisma, árvore, garras, raio ou chama. Bordas superiores polidas, sombras de contato e sulcos gravados têm respostas distintas no normal e especular LabPBR. Marfim e esmaltes usam resposta dielétrica nos recortes próprios; metal mantém reflexão metálica. Gemas, inscrições e veios selecionados têm 16 quadros emissivos, **seis ticks por quadro**, em um ciclo suave de 4,8 segundos. O mapa emissivo base foi suavizado para deixar a pulsação aparecer. Reflexo real depende do shader e não foi testado em uma sessão do jogo.

Os volumes superiores avançam sobre o abdômen recuado. Ombreiras são maiores e seguem os braços; faulds e placas das coxas seguem as pernas; joelheiras têm aletas externas. As viseiras diferem em abertura e construção, com molduras, contrafortes, nariz central, folhas, máscara de fornalha e menpo ritual. Asas e demais detalhes dorsais seguem o peitoral.

O último ajuste aumenta novamente a saia: placas externas com maior largura e profundidade e escala vertical de 1,36 ao redor da própria ligação. Chifres, coroas e espinhos selecionados usam escala vertical de 1,65 ao redor do topo do casco; olhos e máscara não entram nessa ampliação. As UVs são recalculadas na densidade original, sem esticar os pixels.

## Asas integradas e acessórios

O pedido atual autoriza asas visuais nas armaduras. Cinco conjuntos possuem pares integrados; Anímico e Valorita possuem grandes estruturas dorsais de outros formatos. As asas são construídas com volume em profundidade e recortes entre lâminas, folhas, condutores ou membranas. São estruturas rígidas visuais do peitoral; não foi acrescentado voo nem alterado qualquer poder.

Ao equipar asas cosméticas independentes, o renderer oculta somente os elementos integrados com prefixo `wing55_`, nas camadas sólida, translúcida e emissiva. Ao retirar o cosmético, as asas do conjunto reaparecem. Os cosméticos e os demais materiais mantêm sua lógica anterior. A alteração Java é limitada a essa visibilidade em `ForgedArmorRenderer`; o restante da revisão é visual e de recursos.

## Arquivos e regeneração

- `tools/fusion_armor_v55.py`: cascos, máscara, ombreiras, proteções e acabamento.
- `tools/fusion_armor_epic_v55.py`: sete peitorais, asas, estruturas dorsais e grandes volumes.
- `tools/fusion_armor_v54.py`: exportador compartilhado, com parâmetros opcionais para a revisão atual.
- `tools/fusion_armor_v53.py`: helpers compartilhados de UV, encaixe e cobertura.
- `tools/generate_fusion_armor.py`: encaminha para V55.
- `tools/validate_fusion_armor_v55.py`: recursos, densidade, cores, modelos, animação e preservação.

Gerar em stage → parser/baker nativo → prévias e ícones reais → validação → instalação do manifesto → compilação → conferência do conteúdo do JAR. O baseline da V54 e os hashes estão em `work/armor_v55/before` e `preserved.json`. As 56 armaduras dos demais materiais, armas, minérios, estandartes e armaduras de cavalo são preservados.

## Verificações e teste manual

O fixture descartável carrega o parser e o baker de produção, mede UVs e densidade nas arestas reais, confere os quatro slots em adulto/bebê e cinco poses, além das ilhas emissivas e dos pares de materiais da receita. Consultas de visibilidade que exigem um mundo real são desativadas somente nas listas do fixture, mantendo a aparência padrão sem acessórios; não se alteram as malhas ou o renderer instalado para a auditoria.

As imagens são renderizações externas da geometria nativa e textura real, sem shader. A prancha de detalhes amplia o corpo sem as grandes asas para facilitar a leitura das placas; a prancha de conjuntos e os arquivos por material mostram a montagem completa.

Nenhum cliente, servidor, mundo ou GameTest é iniciado automaticamente. O usuário testa no jogo: girar cabeça, caminhar, agachar, levantar arco, misturar armaduras e equipar/desequipar asas cosméticas. Conferir essas combinações com as skins padrão/fina e o shader usado. Os resultados executados, o hash do JAR e os limites ficam no relatório de entrega.

## Correção V55.1 — topo da Cataclismita

O adorno alto em haste bifurcada foi removido a pedido do usuário. O capacete agora tem duas aletas baixas e simétricas, inclinadas para trás, apoiadas em bases sobre o casco, com uma nervura central baixa. Essas aletas não recebem a ampliação de chifres dos outros conjuntos. Viseira, peitoral, asas, saia, paleta, reflexos PBR e pulsação mágica foram mantidos.
