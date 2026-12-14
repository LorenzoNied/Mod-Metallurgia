# Geração e manutenção das armaduras de Metallurgia

Na V62, limitar a inclinação adicional dos mantos das sete fusões a 0,02 radiano quando o personagem está parado, inclusive com a armadura completa. Aplicar esse limite depois da consulta ao cache e preservar a faixa superior presa. As articulações não devem acrescentar abertura constante em repouso. Consultar [AJUSTES_EQUIPAMENTOS_V62.md](AJUSTES_EQUIPAMENTOS_V62.md).

Na V61, os mantos das sete fusões usam uma referência única para tecido, bordados e brilho, com a faixa superior presa à parte contínua do peitoral. A inclinação começa abaixo dos ombros. Consultar [AJUSTES_EQUIPAMENTOS_V61.md](AJUSTES_EQUIPAMENTOS_V61.md); não calcular uma origem diferente para cada passe de renderização da mesma capa.

As sete fusões também têm mantos épicos independentes na V60, com silhuetas, bordados, fechos, animações e tingimento próprios. A autoria e as regras de reprodução estão em [CAPAS_FUSAO_V60.md](CAPAS_FUSAO_V60.md). Usar o slot cosmético de capa e preservar o sistema nativo de ajuste e articulação do tecido.

Direção de arte, regras técnicas e registro de decisões do Lorenzo. Revisão **vazio-cosmeticos**, outubro de 2026. As orientações mais recentes substituem as antigas quando houver conflito. Este documento deve acompanhar toda regeneração, para não reintroduzir defeitos já corrigidos.

## 1. Linguagem visual e autoria

Fantasia RPG original, reconhecível como Minecraft: textura pixelada rica, sombreado pintado, silhuetas fortes e volumes tridimensionais selecionados. Quanto mais raro o material, mais épica pode ser a armadura. Essa progressão deve vir de identidade, contorno, contraste e acabamento, não de dezenas de pequenos cubos.

O usuário aprovou o estilo atual das texturas. Preservar essa pintura ao corrigir geometria. Evitar realismo, brilho indiscriminado, metal chapado, olhos pintados no visor e pequenos enfeites excessivos. A forma pode usar placas inclinadas, cubos girados formando losangos, cunhas e pontas sem perder o aspecto voxel.

Referências fornecidas: Samurai Dynasty, Wizard Samurai, Fantasy Armor, Dungeons and Combat, Cataclysm Spellbooks, Hazen N Stuff, Armory, Armor of the Ages e Crystal Chronicles. Estudar proporções, chifres, máscaras, mantos e construção dos detalhes. É permitido inspirar-se em detalhes pontuais; **não copiar uma armadura inteira, sua malha ou seu atlas**. As aparências ativas são construções procedurais próprias. Não afirmar ter analisado um arquivo sem abri-lo de fato.

## 2. Decisões que prevalecem hoje

- Pixels de tamanho físico uniforme. Preferir pintura e sombreado a microgeometria.
- Manter chifres, ombreiras, saias, capas elegíveis, asas e características grandes aprovadas. Reduzir pequenos detalhes redundantes.
- Coroas e halos físicos **não giram**. Esse pedido mais recente substitui a aprovação antiga de rotação. Flutuação leve continua permitida. Discos ornamentais aprovados, como o bi da Jade, mantêm seu movimento.
- Cabelos e capas deixam de ser partes automáticas dos conjuntos. Cada um é um acessório craftável. Quatro slots cosméticos permitem escolher cabelo, capa, asas e ornamento simultaneamente. A antiga regra de excluir capa com cabelo foi substituída por essa escolha explícita; corrigir o encaixe da combinação. Ocultar o sashimono físico quando há cabelo equipado.
- Sete ornamentos, 19 asas, 29 cabelos e 21 capas são cosméticos independentes: 76 cosméticos. Preservar os desenhos antigos ao separá-los. Os 49 acessórios de poderes continuam nos dois slots originais; agora existem quatro slots adicionais tipados.
- Placas compridas penduradas no capacete somente em Esperita e Tempestita. Prata conserva uma união em V sem fenda. Isso prevalece sobre a antiga sugestão de estender todos os capacetes pelos ombros.
- Peito dos cristais sólido; vidro em outras regiões deve mostrar a skin real.
- Juba traseira inteira no osso da cabeça; mechas sobre as ombreiras nos braços. Nunca girar as mechas dianteiras junto com a cabeça.

## 3. Pixel, paleta, UV e materiais

A densidade das peças físicas é **um texel por unidade de modelo**. Um pixel deve ocupar o mesmo tamanho no casco, peito, cabelo e tecido. Atlas maiores não significam pixels fisicamente menores: apenas comportam mais ilhas. Usar uv_density=1, uv_floor=false e UVs explícitos por face. Não mudar resolução somente para desenhar fios minúsculos ou guarnições menores.

Pintar com paleta limitada: sombra profunda, sombra intermediária, meio-tom, plano iluminado e borda; metal, guarnição, tecido, marfim e magia separados. Colocar sombra nas juntas e abaixo das sobreposições. Evitar ruído aleatório. A malha precisa mostrar anéis/entrelaçamento e contraste local, não um preenchimento de cor única.

Acentos pequenos que não alteram a silhueta devem ser pintados. Volumes grandes continuam geométricos. Interseção intencional entre peças estruturais pode fechar uma união; atravessar pele, disputar profundidade em faces coplanares ou deixar frestas involuntárias é defeito. Não cobrir uma falha com outra placa que cria duas falhas novas.

O atlas emissivo compacto possui UVs próprios. Ele recorta as ilhas luminosas dos quadros originais sem reamostragem: não reduz a densidade nem altera o desenho. Cor, normal e especular de cada camada precisam usar o atlas correspondente.

## 4. Peito, ombros, mãos e pernas

### Peitoral

O usuário rejeitou peitorais como cubos iguais em todas as armaduras. A placa superior projeta o peito mais para a frente e a barriga recua; separar a leitura do cinto. Variar painel central, comprimento, bordas, facetas e perfil lateral. Algumas peças podem ter volume fantasy maior, sem apagar essa estrutura. Cristais podem usar vidro lateral, porém a placa frontal principal continua opaca.

### Ombreiras e manoplas

Variar formato e assimetria. Algumas ombreiras podem ter boca de dragão, outras lâminas, penas ou facetas. A boca do dragão olha **para o lado externo**, não para a frente. Mandíbula, interior escuro e dentes devem ligar-se sem frestas ou fragmentos flutuantes. Observar levantamento dos braços e giro da cabeça.

Manoplas em quase todos os conjuntos, com poucas exceções. Garras são permitidas; não atravessar o objeto segurado ou esconder a mão de maneira incoerente. O Mithril já apresentou UV defeituoso no punho: verificar todas as faces, inclusive inferior e interior.

### Cinto medieval e saia

Painéis externos, com folga real para as pernas. Podem ser grandes e detalhados em conjuntos épicos, com tecido, placas facetadas e guarnições. Não entrar nas pernas em repouso, caminhada ou agachamento. Separar o que segue a pelve do que segue cada perna. A saia grande de Cristal de Sangue é uma característica importante, não removê-la para mascarar penetração.

### Capas e penugem

Nem todos os conjuntos precisam de capa. Prender as capas elegíveis no peitoral/ombros, com uma ponte ou fecho visível; caimento para trás e ligeiramente inclinado como elytra. Não começar nos pés, ficar solta ou atravessar o centro das pernas. Cosméticos mágicos/cristais podem ter mantos longos quase no chão, com gola Viking de penugem pixelada. Não usar pelo realista.

Alternativas traseiras físicas: espinhos, crista, cabelo ou sashimono. Sashimono fica atrás e orientado de lado, como estandarte nas costas, nunca como uma placa de frente para o player. Não combinar com cabelo. Ornamentos mágicos independentes são tratados na seção 8.

## 5. Capacetes, visores e máscaras

### Casco e perfil

Variar aba, crista romana, capuz, aletas para trás, chifres, coroas e face angular. Não repetir a mesma caixa trocando a cor. O usuário rejeitou o topo em pirâmide de degraus. Chifres precisam de ligação real ao casco; o da Jade fica centralizado e alinhado. Testa, laterais e topo não podem ter fendas horizontais ou cantos abertos.

Usar peças contínuas quando duas metades deixam uma junta ruim. Rotação deve criar um detalhe intencional, não uma peça torta. Bevor e proteção da boca podem formar um bico curto e facetado: nem achatado nem enorme. Arestas diagonais precisam terminar fechadas. As exceções das placas longas são as da seção 2.

### Tipos de viseira

Alternar T profundo, V, T combinado com V, grade, linha horizontal, duas entradas e proteção somente dos olhos com boca livre. Janela quadrada deve ter acabamento discreto; não exagerar nos enfeites. Abrir suficientemente a região dos olhos e posicioná-la na altura correta. Não fechar demais o V.

O fundo é escuro e **recuado** em relação à moldura. Não desenhar olhos brilhantes e não colocar uma barra preta saliente na frente da face. T e grade devem encostar na moldura sem fresta. Evitar a combinação de dois olhos e um vão de boca que lembra uma carinha. Um risco claro no meio de uma região escura é um defeito, não um detalhe.

Em modelos com boca livre, usar degradê do escuro até a transparência em direção à boca. A borda superior do degradê sobrepõe o fundo opaco sem linha aberta. Capacete fechado não pode ter buraco fora da abertura intencional dos olhos. Não tornar todo o rosto invisível para esconder um erro de encaixe.

### Samurai e Oni

Três opções com receitas existentes distintas: Kabuto sem máscara; máscara Oni só da boca; Kabuto com máscara. Kabutos mostram os olhos reais da skin, inclusive quando há máscara. Não pôr um visor preto no lugar desses olhos. Oni deve ter leitura demoníaca de boca/mandíbula, dentes e acabamento unidos, sem cobrir o rosto todo ou parecer fragmentado.

Coroas/cristas samurais seguem a direção da face. Espadas decorativas ficam voltadas e deslocadas para fora do corpo. Latão já teve espadas entrando no torso; conferir os outros materiais também.

## 6. Cabelos aprovados

Misturar os quatro estilos A/B/C/D conforme o conjunto: rabos médios, longos, juba em camadas e juba épica. Referências de leitura incluem Uchiha e Super Saiyajin, executadas como desenho voxel próprio. Mechas grossas, agrupadas, pontiagudas e sombreadas. Não criar fios finos, massa preta reta ou partes soltas desproporcionais.

### Rabos de cavalo

Uma ligação central alta no canto superior traseiro do capacete. Socket e arco afastam a queda do casco. Depois desse ponto, o cabelo permanece livre e não se liga novamente à nuca/armadura. Curva lateral em S, meio grosso e final afinando em uma única ponta principal. Não terminar plano ou em três pontas equivalentes.

Presilha envolve a direção inclinada da mecha: faixa de quatro lados perpendicular ao eixo do cabelo, guarnição unida e pequena gema. Não colocar cubo maciço ou placa larga no eixo errado. Rabos ficam sem mechas frontais. A capa é uma escolha cosmética independente. Preservar a parte inferior aprovada ao corrigir a raiz.

### Jubas

Volume maior no topo ligado ao casco; camadas largas e pontas variadas. Parte interna voltada às costas recebe uma leve barriga convexa, em vez de perfil reto. Versões grandes chegam perto do chão sem atravessá-lo. Fechar a cavidade do início com cabelo contínuo; uma joia pode finalizar a união, mas não disfarçar um buraco ainda aberto. Conferir de cima, de trás e com cabeça girada.

A massa traseira inteira, inclusive o trecho comprido, segue a cabeça. As duas mechas que passam sobre os ombros ficam apoiadas nas ombreiras e seguem os braços. Não flutuar, atravessar a pele ou girar essas mechas quando a cabeça vira. Conferir a mecha frontal direita do Cristal de Sangue, que já desapareceu em uma revisão.

### Cores

Cores harmoniosas e contrastantes com o metal. Branco, marfim, cinza frio e tons azulados/violetas são permitidos, com degradê pixelado e sombras entre camadas. Não deixar todos os cabelos pretos nem idênticos à armadura. Cristal de Sangue usa cabelo branco.

## 7. Identidades próprias

- **Etéreo:** serafim elegante, marfim/luz fria, penas curvas e auréola própria. Vidro selecionado fora do peito.
- **Sangue:** cavaleiro demoníaco, ombreira de dragão para fora, juba branca grande com mechas dianteiras, saia ampla e relicário/crescente. Runas luminosas selecionadas no dragão; peito sólido. Visor escuro recuado, nunca barra saliente.
- **Vazio:** espectro, capuz e constelação quebrada, rabo longo claro contrastante. Abertura escura intencional não se confunde com falha de UV.
- **Solar:** imperador com crista e mandala; V aberto e bem acabado. Rabo médio conforme catálogo; sem capa com cabelo.
- **Glacial:** gelo, chifres e garras, leque prismático e rabo médio. Espírito Dracônico detalhado pode acompanhá-lo sem mudar o poder.
- **Espiritual:** samurai com juba épica e talismãs, camadas rituais próprias. Kabuto com olhos reais livres.
- **Jade:** pedra verde com veios claros e guarnição dourada; dragão alongado com cabeça alta acima do ombro olhando para a frente. Movimento suave e disco bi com nuvens/trigramas girando atrás. Dragão e disco são um acessório independente, não parte automática do peito.
- **Rubi:** coração/facetas, detalhes próprios de casco, peito, ombreiras e tassets.
- **Safira:** azul royal forte #174BB1, cristas/aletas de maré e leitura diferente dos metais cinzentos.

## 8. Acessórios traseiros e asas craftáveis

São **26 novos cosméticos**: sete ornamentos e 19 asas lendárias. Exportar as peças com geometria, UVs, paleta, pivôs e movimentos exatos. Não redesenhar o acessório durante a separação. Retirar os sete ornamentos da aparência padrão e variantes de armadura. Capas, cabelo, ombros, chifres e saias continuam físicos.

Os cosméticos ocupam um dos dois slots já existentes e funcionam sem conjunto lendário. Não concedem voo, defesa ou poderes extras. A identidade vem do material do próprio acessório. Não mudar sua cor quando o player veste outro metal. Os **49 acessórios anteriores** conservam seus poderes e a exigência de conjunto lendário completo. guardianMetal é exclusivo dos guardiões; armorMetal identifica os novos cosméticos.

As asas especiais antigas já são equipamentos de peito craftáveis e continuam existindo para compatibilidade, conservando planar. As novas asas cosméticas usam o mesmo desenho sem esse poder. Vestir as duas versões simultaneamente pode duplicar o visual; usar uma versão por vez. Não apagar itens antigos nem converter inventários silenciosamente.

Asas épicas e grandes, com curvas acolhedoras ao redor do player; variar anjo, demônio, fogo, luz, trevas e pontas elevadas. Articulação leve e contínua. Não reduzir o contorno para otimizar antes de retirar trabalho invisível das passadas.

### Receita comum aos novos cosméticos

Bancada 3×3, rende um item. Linhas: **GMG / ACA / GMG**. C é um fragmento de ametista. M são duas gemas do material específico (Jade/cristais) ou dois lingotes específicos (demais materiais). G são quatro pepitas de ouro para ornamentos ou quatro penas para asas. A são dois itens do motivo na tabela; nas asas são duas membranas de phantom. Não aceitar outra gema como substituta. IDs persistentes não devem ser renomeados.

| Acessório | ID | 2× material M | 2× motivo A | 4× G |
|---|---|---|---|---|
| Dragão e Disco de Jade | metallurgia:accessory_armor_jade_dragon | metallurgia:jade | minecraft:prismarine_shard | minecraft:gold_nugget |
| Auréola Seráfica de Cristal | metallurgia:accessory_armor_ethereal_aureole | metallurgia:ethereal_crystal | minecraft:feather | minecraft:gold_nugget |
| Relicário de Cristal de Sangue | metallurgia:accessory_armor_blood_reliquary | metallurgia:blood_crystal | minecraft:nether_wart | minecraft:gold_nugget |
| Constelação do Vazio | metallurgia:accessory_armor_void_constellation | metallurgia:void_crystal | minecraft:echo_shard | minecraft:gold_nugget |
| Mandala Imperial Solar | metallurgia:accessory_armor_solar_mandala | metallurgia:solar_crystal | minecraft:sunflower | minecraft:gold_nugget |
| Leque Real Glacial | metallurgia:accessory_armor_glacial_fan | metallurgia:glacial_crystal | minecraft:prismarine_crystals | minecraft:gold_nugget |
| Roda de Talismãs Espirituais | metallurgia:accessory_armor_spirit_talismans | metallurgia:spirit_crystal | minecraft:paper | minecraft:gold_nugget |
| Asas de Ignita | metallurgia:accessory_armor_wings_ignite | metallurgia:ignite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Glaciar | metallurgia:accessory_armor_wings_glacite | metallurgia:glacite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Umbrita | metallurgia:accessory_armor_wings_umbrite | metallurgia:umbrite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Solarita | metallurgia:accessory_armor_wings_solarite | metallurgia:solarite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Fulgurita | metallurgia:accessory_armor_wings_fulgurite | metallurgia:fulgurite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Abissita | metallurgia:accessory_armor_wings_abyssite | metallurgia:abyssite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Vontadita | metallurgia:accessory_armor_wings_resolvite | metallurgia:resolvite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Coragita | metallurgia:accessory_armor_wings_couragite | metallurgia:couragite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Furorita | metallurgia:accessory_armor_wings_furorite | metallurgia:furorite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Esperita | metallurgia:accessory_armor_wings_esperite | metallurgia:esperite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Vaporita | metallurgia:accessory_armor_wings_vaporite | metallurgia:vaporite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Eclipsita | metallurgia:accessory_armor_wings_eclipsite | metallurgia:eclipsite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Tempestita | metallurgia:accessory_armor_wings_tempestite | metallurgia:tempestite_ingot | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal Etéreo | metallurgia:accessory_armor_wings_ethereal_crystal | metallurgia:ethereal_crystal | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal de Sangue | metallurgia:accessory_armor_wings_blood_crystal | metallurgia:blood_crystal | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal do Vazio | metallurgia:accessory_armor_wings_void_crystal | metallurgia:void_crystal | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal Solar | metallurgia:accessory_armor_wings_solar_crystal | metallurgia:solar_crystal | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal Glacial | metallurgia:accessory_armor_wings_glacial_crystal | metallurgia:glacial_crystal | minecraft:phantom_membrane | minecraft:feather |
| Asas de Cristal Espiritual | metallurgia:accessory_armor_wings_spirit_crystal | metallurgia:spirit_crystal | minecraft:phantom_membrane | minecraft:feather |

## 9. Guardiões, efeitos e partículas

Cada guardião mágico/cristal tem acessório e craft próprios. Aparece acima e um pouco atrás do player; pernas com transparência gradual, ficando forte até metade do torso. Sete heróis preservam braços cruzados. Os abertos acolhem o player com palmas para cima, como abraço, não palmas viradas para a frente. Asas protegem o player; halo/coroa flutua, sem giro contínuo.

Proteção e cooldown antigos do Anjo Guardião são compartilhados pelas variantes. Trocar de guardião não reinicia cooldown nem permite empilhar ressurreições. Os novos cosméticos não entram nesse sistema.

Fênix Ascendente: ave legível, penas facetadas, transparência, camadas de fogo e núcleo intenso com brasas. Não um bloco opaco ou massa que esconda o player. Manter densidade pixelada. O Espírito Dracônico glacial tem detalhes e leitura de gelo, sem mudança de poderes.

Partículas variam por elemento: calor/brasas, geada, faíscas, runas, luz e vazio. Evitar simplesmente recolorir todas, e evitar emissões ilimitadas por frame. Orbitais e estruturas podem ser épicos sem bloquear a visão permanentemente. Não acrescentar um novo efeito automático quando a regra atual pede item craftável.

Animação guarda eixo, amplitude, velocidade e fase. Peças de um mesmo objeto devem compartilhar movimento/pivô quando necessário. Restaurar poses de repouso antes de animar, evitando acumular deslocamento. float é flutuação; wheel é para discos/rodas aprovados. Não usar o eixo crown para reintroduzir giro removido.

## 10. Pele, vidro e Complementary

A placa principal do peito permanece sólida. Vidro lateral selecionado permite ver a skin real. A camada exterior da skin não deve atravessar metal totalmente fechado. O mapa de cobertura esconde somente células realmente fechadas por placas opacas próximas. Olhos abertos, boca aberta e vidro continuam visíveis; desequipar restaura tudo. Testar modelos de jogador padrão e fino. Não esconder o braço inteiro por causa de uma manopla pequena.

Alvo informado: Complementary via Iris, materiais LabPBR. Fornecer cor, normal (_n) e especular (_s) coerentes com o UV de cada camada. O shader e suas opções controlam o reflexo; o mod não implementa ray tracing por conta própria. Sem shader o sombreado pixelado deve continuar legível.

Cabelo, tecido e fundo do visor são foscos. Metal/gemas/vidro recebem reflexo selecionado. Cristais têm polimento forte nas facetas e transparência somente nos painéis definidos. Não colocar emissão máxima na armadura inteira. Runas e gemas são pontos luminosos, placas são superfícies refletoras.

Parâmetros atuais de implementação: cristais polidos R230–245 e resposta selecionada G64 no mapa especular; vidro R250/G35, alpha da cor aproximadamente 90–145; Jade R240/G24 nas áreas polidas. Conferir no cliente o carregamento dos materiais, não apenas existência dos arquivos. Mapas emissivos compactos possuem UVs próprios; nunca aplicar esses UVs à textura de cor principal.

## 11. Catálogo dos 56 materiais

Nível é visual, não mudança de raridade ou estatística mecânica. Família construtiva é ponto de partida; a identidade final inclui viseira, peito e módulos específicos. Materiais de uma mesma família não devem virar clones de cor.

| Material / ID | Nível | Estilo / motivo | Metal / guarnição / magia | Cabelo | Ornamento independente |
|---|---:|---|---|---|---|
| Estanho / tin | 1 | kettle / brim | #A9BDC8 / #D99748 / #7BCECD | — | — |
| Chumbo / lead | 1 | greathelm / cross | #5C6384 / #BFA477 / #B76CD7 | — | — |
| Zinco / zinc | 1 | sallet / tail | #9FAF9F / #D4BE77 / #D58D4E | — | — |
| Prata / silver | 2 | temple / wings | #E1ECF3 / #E2BE64 / #85CFFF | — | — |
| Níquel / nickel | 2 | barbute / studs | #C5BE96 / #B77B45 / #C8E59D | — | — |
| Cobalto / cobalt | 3 | samurai / crescent | #3157BD / #E8BA4E / #D64246 | Rabo longo | — |
| Titânio / titanium | 3 | shinobi / headband | #A5A0BC / #D9D7E5 / #AC66D9 | — | — |
| Platina / platinum | 3 | knight / crown | #D5E6ED / #E8C46B / #3C8DCE | — | — |
| Brasânio / brasanium | 4 | oni / horns | #61271D / #E6A03E / #FF5A1B | — | — |
| Umbrálio / umbralium | 4 | warden / raven | #432754 / #9B7CC4 / #3ED1BC | — | — |
| Tungstênio / tungsten | 4 | dwarf / horns | #655D56 / #C49155 / #F0A844 | — | — |
| Astrálio / astralium | 4 | samurai / star | #56C2DA / #D6EBF3 / #B17DF0 | Rabo médio | — |
| Cromo / chromium | 2 | knight / plume | #BDC8D8 / #EBE6D8 / #C94749 | — | — |
| Bismuto / bismuth | 1 | oracle / steps | #C48FAC / #58B8B0 / #E7BB65 | — | — |
| Oricalco / orichalcum | 3 | corinthian / fins | #269E86 / #D3B76A / #7BDBDA | — | — |
| Mithril / mithril | 3 | elf / leaves | #A2D8E6 / #E5EDF3 / #64BDD1 | — | — |
| Adamantita / adamantite | 4 | warlord / spikes | #791E30 / #C59959 / #DB3E51 | — | — |
| Lumínio / luminium | 3 | temple / sun | #DDD56F / #F4E7AC / #8FCD68 | — | — |
| Ignita / ignite | 5 | dragon / dragon | #9E2732 / #F5B44E / #FF711F | — | Asas de Ignita |
| Glaciar / glacite | 5 | crystal / crystal | #82BDCD / #E3F7EE / #86F5FF | — | Asas de Glaciar |
| Umbrita / umbrite | 5 | wraith / wraith | #35304F / #9D8AAC / #AD6BFF | — | Asas de Umbrita |
| Solarita / solarite | 5 | sun / sun | #DBC66F / #FFF2B2 / #FFF176 | — | Asas de Solarita |
| Fulgurita / fulgurite | 5 | storm / storm | #626995 / #D1C9EA / #C6ADFF | — | Asas de Fulgurita |
| Abissita / abyssite | 5 | tide / tide | #24557B / #90BFB4 / #44E8D4 | — | Asas de Abissita |
| Vontadita / resolvite | 5 | sentinel / sentinel | #A9B9C9 / #F4E3AC / #C5E9FF | — | Asas de Vontadita |
| Coragita / couragite | 5 | lion / lion | #B88D3C / #F2D982 / #FFCA63 | — | Asas de Coragita |
| Furorita / furorite | 5 | berserker / berserker | #5B293D / #B57765 / #FF3458 | Juba épica | Asas de Furorita |
| Esperita / esperite | 5 | grove / grove | #3C8B7E / #E9D7A2 / #79FFD0 | — | Asas de Esperita |
| Ouro / gold | 2 | emperor / crown | #DDB03D / #F3D994 / #D43D50 | — | — |
| Cobre / copper | 1 | nomad / scales | #B86B42 / #61B09B / #D7AD6E | — | — |
| Ferro / iron | 1 | knight / visor | #ADB4BF / #C39553 / #AA3842 | — | — |
| Bronze / bronze | 1 | corinthian / crest | #A56B36 / #DBB65C / #769E85 | — | — |
| Latão / brass | 1 | morion / swept | #CCAB58 / #E8D58D / #9C493C | — | — |
| Electrum / electrum | 2 | temple / split | #DDD092 / #B9D2DF / #909CDF | — | — |
| Aço / steel | 2 | samurai / crest | #66778D / #B9C3D0 / #B73749 | — | — |
| Aço-níquel / nickel_steel | 3 | warden / antlers | #91A294 / #D6CAB0 / #B2C37F | — | — |
| Carbeto de Tungstênio / tungsten_carbide | 4 | greathelm / bastion | #343C48 / #BF985C / #DC7B36 | — | — |
| Aurorita / aurorite | 4 | oracle / spires | #9C76C8 / #72CFDD / #DC8DCB | — | — |
| Aço Inox / stainless_steel | 2 | greathelm / cross | #CAD7E2 / #D9BF77 / #4C94D4 | — | — |
| Aço Damasco / damascus_steel | 3 | samurai / shogun | #788694 / #D3A34D / #C24A50 | Juba | — |
| Vaporita / vaporite | 5 | duality / duality | #9B689C / #E4B68E / #E8B6FF | — | Asas de Vaporita |
| Eclipsita / eclipsite | 5 | eclipse / eclipse | #453948 / #CDA45B / #FFC76A | — | Asas de Eclipsita |
| Tempestita / tempestite | 5 | tempest / tempest | #436997 / #A8C6E6 / #89D4FF | — | Asas de Tempestita |
| Jade / jade | 1 | samurai / — | #43896B / #B9A365 / #7BE0B4 | — | Dragão e Disco de Jade |
| Rubi / ruby | 2 | fortress / — | #A51B38 / #D7A47B / #FF5E75 | — | — |
| Safira / sapphire | 2 | ocean / — | #174BB1 / #D6E7FF / #58CFFF | — | — |
| Topázio / topaz | 2 | pharaoh / — | #8E582B / #E6B24F / #FFD05A | — | — |
| Esmeralda / emerald | 2 | elven / — | #DAE5C9 / #A6C997 / #36F58E | — | — |
| Ametista / amethyst | 1 | mage / — | #252035 / #A48AE0 / #C779FF | — | — |
| Quartzo / quartz | 1 | temple / — | #E0DFCE / #B8795A / #FFF4DE | — | — |
| Cristal Etéreo / ethereal_crystal | 5 | aether / — | #D4E7EF / #F0E8CC / #91F4FF | Rabo longo | Auréola Seráfica de Cristal, Asas de Cristal Etéreo |
| Cristal de Sangue / blood_crystal | 5 | demon / — | #3B2632 / #BE9F69 / #FF304C | Juba épica branca | Relicário de Cristal de Sangue, Asas de Cristal de Sangue |
| Cristal do Vazio / void_crystal | 5 | void / — | #272135 / #8975AB / #B66AFF | Rabo longo | Constelação do Vazio, Asas de Cristal do Vazio |
| Cristal Solar / solar_crystal | 5 | sun / — | #DBA03F / #FFF1AB / #FFCA3B | Rabo médio | Mandala Imperial Solar, Asas de Cristal Solar |
| Cristal Glacial / glacial_crystal | 5 | frost / — | #A6C8E4 / #ECF9FF / #73DCFF | Rabo médio | Leque Real Glacial, Asas de Cristal Glacial |
| Cristal Espiritual / spirit_crystal | 5 | spirit / — | #276F67 / #EFE5C3 / #74FFE0 | Juba épica | Roda de Talismãs Espirituais, Asas de Cristal Espiritual |

### Regra para próximas revisões de cada linha

Comparar frente, perfil e costas com pelo menos dois vizinhos. Conferir casco, abertura, chifres/crista, proporção do peito, assimetria dos ombros, cinto/tassets, punhos, caneleiras e costas. Se apenas a cor muda, alterar uma característica principal. Se há confusão visual, reduzir microgeometria e reforçar pintura. Materiais comuns devem lembrar equipamento de ferreiro; mágicos têm assinatura elemental; cristais seguem as seis identidades já aprovadas.

## 12. Defeitos rejeitados e critérios de regressão

| Área/material | Defeito apontado | Conferência obrigatória |
|---|---|---|
| Estanho placas e malha | Capacete atravessando rosto | Folga do casco e cobertura sem apagar abertura |
| Chumbo, Prata, Cromo, Vaporita | Capa dentro das pernas ou presa nos pés | Fixação no peito, queda inclinada e folga |
| Níquel, Cobalto, Oricalco, Adamantita, Lumínio | Proteção das pernas entrando no corpo | Painéis externos e pivôs corretos ao andar |
| Cobalto/cabelos | Peça traseira sem ligação | Raiz conectada; rabo livre após socket alto |
| Samurai/Latão | Espadas ao contrário ou dentro do corpo | Direção e afastamento corretos |
| Astrálio, Brasânio, Tempestita | Coroas/capacetes tortos | Orientação frontal e eixos alinhados |
| Mithril | Textura quebrada nos punhos | UV de todas as faces |
| Adamantita/Jade | Chifres soltos/tortos | Base ligada ao casco e alinhamento intencional |
| Abissita, Fulgurita, Umbrita, Ignita | Falhas de casco e peito | Sem faces/texturas ausentes; visor próprio |
| Todos os cascos | Pirâmide no topo, caixa igual, carinha | Silhueta variada e abertura intencional |
| T/V/grade | Fendas, riscos claros, buracos nos cantos | Moldura contínua e fundo escuro recuado |
| Visores | Olhos pintados, barra preta para fora | Sem olhos fictícios e com profundidade real |
| Oni | Fragmentos sem aspecto demoníaco | Boca/mandíbula unida; olhos reais livres |
| Peito | Cubo igual em todas | Peito avançado, barriga recuada, identidade |
| Ombreira de dragão | Boca para frente ou com frestas | Boca para fora, mandíbula/dentes unidos |
| Cabelo | Massa preta reta, peças soltas exageradas | Mechas agrupadas, grossas e com pontas |
| Raiz da juba | Anel vazio/buraco de cima | Preenchimento contínuo e joia apoiada |
| Rabo | Presilha torta e nova ligação inferior | Faixa perpendicular, socket único alto |
| Rabo | Meio fino, final plano ou várias pontas iguais | S contínuo, meio grosso e ponta terminal |
| Juba traseira | Parte longa não segue cabeça | Tudo no osso head |
| Mechas dianteiras | Flutuam, cortam corpo ou giram com cabeça | Apoio nas ombreiras, vínculo aos braços |
| Cristal de Sangue | Mecha direita ausente | Conferir ambos os braços e variantes |
| Cabelo com capa/estandarte | Sobreposição | Capas independentes com encaixe próprio; ocultar sashimono com cabelo; não recolocar cabelo/capa na malha automática |
| Cristais | Peito inteiro transparente | Placa frontal sólida e vidro selecionado |
| Cristais | Designs iguais em outras cores | Identidades e formas distintas |
| Fênix | Opaca, feia, sem leitura de ave | Transparência, penas e fogo |
| Guardiões abertos | Palmas para frente | Palmas para cima e braços acolhedores |
| Coroas | Giro após pedido de remoção | Float sem rotação; exceção discos aprovados |
| Todos | Microdetalhes 3D excessivos | Sombreado pintado e silhueta clara |
| Reflexos | Arquivo existe mas não aparece | Verificar carregamento e opções do shader |

## 13. Arquitetura e geração

Projeto do usuário: C:/Users/Lorenzo/Projetos/metallurgia. Área desta revisão: C:/Users/Lorenzo/Documents/Codex/2026-10-24/c-users-lorenzo-projetos-metallurgia/work/leve-acessorios. Entregas na pasta outputs/leve-acessorios da mesma área.

| Fonte | Responsabilidade |
|---|---|
| build.py | 56 aparências, variantes, texturas e 16 quadros luminosos |
| designs.py / base_designs.py | Composição e estrutura básica |
| approved_helmets.py | Capacetes e visores aprovados |
| fantasy_details.py / rpg_designs.py / epic_designs.py | Grandes características e famílias |
| crystal_sets.py / jade_set.py / gem_details.py | Identidades próprias e vidro |
| hair_v2.py | Rabos S, presilha, jubas, raiz e mechas ajustadas |
| effects.py | Efeitos e guardiões existentes |
| adornment-catalog.json | 26 IDs, origem, seleção e receitas cosméticas |
| ModRecipeProvider.armorAdornmentRecipes | Regenera os 76 crafts cosméticos, 50 receitas de tingimento e desbloqueios no runDatagen oficial |
| separate-optimize.py | Exportação exata, retirada automática e atlas emissivo compacto |
| skin-coverage.py | Células de pele cobertas por placas opacas |
| render.cjs / accessory-icons.cjs / adornment-icons.cjs | Ícones da geometria real |
| ForgedArmorRenderer | Modelos/caches e camadas sólidas, vidro, degradê e brilho |
| MotionAnimator | Agrupamento de movimentos, trigonometria e rotação reutilizada |
| ArmorSkinCoverage / PlayerArmorCoverageMixin | Cobertura parcial e restauração de skin |
| HairTipMesh / PixelUvMapper | Pontas e UV autoral preservados sob Sodium |
| AccessoryEffect / Accessories | Registro e separação cosméticos/poderes |
| AccessoryLayer / AccessoryVisuals | Renderização conforme acessório equipado |

### Pipeline seguro

1. Ler guia e STATUS. Criar baseline de hashes do projeto atual e backup dos arquivos que serão alterados. Não sobrescrever mecânicas mais novas de outra revisão.
2. Gerar todos os materiais em stage com build.py. Isso ainda não instala nada no projeto original.
3. Gerar efeitos com effects.py.
4. Executar separate-optimize.py uma vez após o build. Não compactar atlas já compactado sem reconstruir antes o original.
5. Recalcular skin-coverage e executar validações de densidade, UV, olhos samurais, ligações dos cabelos, visor e palmas dos guardiões.
6. Renderizar ícones. Gerar itens/receitas do catálogo, conservando IDs e materiais específicos.
7. Sincronizar cópia descartável de validação com fontes atuais, aplicando só as diferenças da revisão. Compilar antes de instalar.
8. Testar receitas no servidor, material incorreto, ativação de cosméticos sem conjunto e restrição antiga dos 49 poderes. Conferir slots, desequipar e persistência.
9. Testar cliente real com Sodium/Iris/Complementary: frente, trás, perfil, cima, giro de cabeça, caminhada, agachamento e braços levantados. Projeção externa não substitui teste no jogo.
10. Instalar com backup e escopo fechado. Traduções são mescladas por chave, preservando alterações de outros trabalhos.
11. Construir JAR completo com Java 25; comparar classes e recursos, incluindo combat embutido. Classes descartáveis de auditoria não entram na entrega.

### Arquivos gerados

Designs em assets/metallurgia/armor_designs; ornamentos independentes em armor_adornments; cor/LabPBR em textures/entity/equipment; brilho em textures/entity/armor_fx_v4; receitas novas em src/generated/resources/data/metallurgia/recipe. Adicionar campos emissive_texture_size, emissive_uv e emissive_uv_faces sem alterar o UV base.

## 14. Otimização sem perda visual

Os números de redução registrados nesta seção são medições da revisão anterior; consultar o relatório da revisão atual para novas contagens. Não transformá-los em promessa de FPS.

A passada antiga de brilho submetia todas as placas opacas, inclusive as que eram totalmente transparentes no atlas emissivo. Agora somente material accent é submetido nessa passada; slots sem geometria de uma camada são pulados. As ilhas luminosas são empacotadas sem reamostragem, mantendo todos os pixels da cor, normal e especular dos quadros.

Material/variante e tipos de render ficam cacheados. Movimentos iguais compartilham seno; quaternion e vetor temporários são reutilizados. Guardar rotação de repouso em vez de reconstruí-la para cada peça a cada frame. Restaurar pose antes de animar.

Não reduzir cabelo, asas, chifres ou resolução para alegar ganho. Registrar cubos submetidos por camada e texels dos mapas. Não confundir PNG menor com VRAM medida. Ganho real de FPS depende de hardware, shader, entidades, sombras e outros mods; métricas estruturais não são benchmark de FPS. Conferir equivalência das rotações e preservação dos recortes luminosos.

## 15. Escopo e decisões históricas

O trabalho começou só com texturas; depois foram autorizados JSONs visuais e renderização de armadura no cliente. Armas e ferramentas passaram de 16×16 iniciais para 32×32, com detalhes voxel conforme referências posteriores. Ferramentas próximas do tamanho vanilla, armas maiores e estilizadas; empunhadura e escudo devem encaixar na mão. Tamanho visual não muda dano/alcance. Blocos têm volume e textura encaixada no modelo.

Correções pontuais de sintaxe e três imports da fundição foram autorizadas em fase anterior; isso não autoriza reescrever mecânicas. Depois foram autorizados novos acessórios e crafts. Esta revisão adiciona 26 cosméticos sem poderes, preservando equipamentos e buffs antigos. Mudanças de poder/balanceamento exigem novo pedido.

## 16. Aceitação antes de entregar

- 56 conjuntos carregam com densidade uniforme, UVs válidos e identidade própria.
- Viseiras profundas, sem carinha, barra saliente, fendas ou aberturas fechadas demais.
- Samurai mostra olhos reais; Oni só na boca; três opções preservadas.
- Raiz da juba preenchida; presilha alinhada; S com meio grosso e uma ponta; barriga interna leve.
- Traseira acompanha cabeça e frente segue os braços, sem flutuar; Sangue com duas mechas brancas.
- Sem capa/sashimono com cabelo. Capas restantes ligadas ao peito e fora das pernas.
- Saia, manoplas, ombros e capacete sem penetração involuntária ao animar.
- Cristais com peito sólido e vidro revelando skin; remoção restaura modelo padrão e fino.
- Sete ornamentos removidos do padrão, 26 cosméticos com ícones, traduções e receitas.
- Cosméticos sem conjunto funcionam; 49 poderes antigos continuam restritos.
- Asas antigas preservam planar; cosméticas não concedem voo.
- Coroas sem giro; discos autorizados animados; guardiões abertos com palmas para cima.
- Materiais realmente carregam no shader; glow compacto preserva pixels e fase.
- Backup, manifesto, relatório de testes e JAR completo acompanhados da revisão correta.

## 17. Cosméticos separados: contrato atual de montagem

Esta seção incorpora a autorização para todos os 12 novos cabelos, todas as seis novas capas, quatro slots cosméticos e correções de encaixe. É a regra atual quando uma seção histórica menciona dois slots, cabelo obrigatório de um metal ou proibição de combinar capa e cabelo.

### Slots, compatibilidade e salvamento

| Índice persistente | Uso | Regra |
| --- | --- | --- |
| 0 e 1 | Poderes originais | Mantêm condições de conjunto lendário, atributos e tempos próprios |
| 2 | Cabelo | Só acessórios de cabelo; inclui a massa traseira e todas as mechas dianteiras do mesmo item |
| 3 | Capa | Só capa/manto; gola e fechos pertencem ao mesmo item |
| 4 | Asas | Um par cosmético; não dá voo ou atributos por si só |
| 5 | Ornamento | Dragão de Jade, discos, relicários, constelações e outros ornamentos separados |

O attachment `accessories` conserva o nome e os dois primeiros índices. Listas antigas com dois itens devem carregar sem falha. Se um cosmético antigo estiver no slot 0/1, transferi-lo ao seu slot próprio somente se o destino estiver vazio. Nunca sobrescrever um item, jogar no chão ou apagar o que estava salvo. Quando houver conflito, o cosmético do slot dedicado tem prioridade visual e o antigo continua recuperável no inventário. Não alterar os poderes para resolver uma disputa visual.

Validar categoria no contêiner, Slot.mayPlace, shift-click e pacote criativo do servidor. O inventário sobrevivência mantém os poderes em x77/y26 e44; os quatro cosméticos usam x136/154 e y46/64. O criativo tem disposição própria: poderes x129/y6 e33; cosméticos x149/167/y15 e33. Não sobrepor os itens vanilla nem deslocar silenciosamente os índices46..51. Ao clicar ou mover com Shift, o item retorna ao inventário correto.

### O que sai da armadura

Extrair cabelo, presilha, joias da raiz, cachos e mechas sobre os dois ombros como um único acessório. Mechas dianteiras continuam vinculadas aos braços; a parte traseira continua vinculada à cabeça. Extrair tecido, bordas, fechos, pontes e gola como uma capa completa. Não deixar uma presilha ou um punhado de pelos automático no conjunto vazio. Completar a parte traseira do casco/couraça antes escondida pelo cabelo, mantendo vidro apenas onde intencional. A placa frontal do peito dos cristais é opaca.

Espinhos dorsais físicos e aletas do capacete continuam sendo partes estruturais da armadura. Asas, efeitos circulares e dragões ornamentais são itens separados. Sashimono pode continuar estrutural quando não há cabelo equipado; cabelo equipado oculta o estandarte para evitar a antiga colisão. A variante antiga de peitoral com asas conserva sua mecânica de planeio, mas seu par integrado cede visualmente ao par cosmético equipado.

### Receita e tingimento

Os 76 cosméticos usam a grade `GMG / ACA / GMG`: duas unidades do material M, duas do motivo A, uma ametista no centro C, quatro cantos G. Cabelo usa barbante nos cantos; capa usa lã branca; asas usam penas; ornamentos usam pepitas de ouro. A tabela de cada item é a autoridade do motivo/material. Ouro, ferro e cobre usam itens vanilla; Ametista, Quartzo e Esmeralda usam respectivamente amethyst_shard, quartz e emerald vanilla, nunca IDs inexistentes do mod.

Os 50 cabelos/capas aceitam os 16 corantes pelo sistema vanilla de mistura de cores, preservando nome personalizado e outros componentes. Não apenas substituir a cor por um RGB arbitrário: respeitar a mistura nativa com a cor anterior. As peças também podem ser lavadas em caldeirão pela tag apropriada. As receitas de tingimento são geradas por `dyedItem`; não inventar tag dyeable ou API de versão antiga.

A textura tingível é neutra e tem sombreado real. Tingir somente cabelo/tecido. Ferragens, pedras luminosas e penugem que não pertencem à área tingível usam camada independente, tanto no ícone quanto no modelo vestido. Os dois ícones compartilham câmera, escala e máscara de oclusão: não renderizar cada camada com enquadramento automático independente. As cores padrão contrastam com o metal; o cabelo de Sangue é branco. O jogador pode escolher outras cores.

## 18. Catálogo de novos estilos e critérios próprios

### Doze cabelos novos aprovados

| Estilo | Silhueta e conexão | Restrições de montagem |
| --- | --- | --- |
| Juba Imperial | Massa longa e espessa, topo unido e camadas pontudas; duas mechas apoiadas nos ombros | Cabeça dirige a traseira; braços dirigem as mechas; preencher a raiz |
| Juba Ascendente | Pontas altas ascendentes e queda larga; leitura de energia sem fios finos | Não virar coroa; volume convexo do lado das costas |
| Juba Selvagem | Camadas irregulares grossas e pontas alternadas, contraste de sombra | Assimetria intencional; evitar fragmentos flutuantes |
| Juba Espectral | Queda alongada com pontas etéreas e núcleo contínuo | Não formar fatias separadas nem esconder vazios com brilho |
| Rabo Samurai | Presilha alta, curva em S, meio grosso e ponta dominante | Um único ponto de conexão; sem mechas frontais |
| Rabo de Cavaleiro | S médio mais compacto, presilha metálica e queda elegante | Não ligar novamente na nuca ou na couraça |
| Rabo Trançado | Volumes encadeados contínuos, leitura de trança em pixel | Ponta terminal única; não desenhar fios realistas |
| Rabos Duplos | Dois volumes contínuos simétricos, caída curva | Cada rabo tem ligação própria; nada flutua separado |
| Moicano Romano | Crista de penacho alta com suporte firme e degradê | Não virar uma pirâmide de degraus no casco |
| Moicano Dracônico | Crista serrilhada inclinada, pontas largas para trás | Raízes ligadas; não confundir com chifres sem base |
| Moicano de Guerra | Crista pesada, camadas de combate e sombra entre blocos | Não cobrir olhos e não colidir com casco frontal |
| Curto em Pontas | Pontas menores agrupadas com topo preenchido | Mantém a mesma densidade de pixels dos cabelos grandes |

### Seis capas novas aprovadas

| Estilo | Forma e pintura | Encaixe |
| --- | --- | --- |
| Viking | Manto longo, gola de penugem voxel, nós discretos pintados | Pelos apoiados nas ombreiras, não suspensos |
| Real Bordada | Queda longa e elegante, borda bordada, motivo central | Tecido e bordas se afastam juntos; não esticar UV |
| Samurai Dividida | Dois painéis e costura pixelada, leitura oriental própria | Divisão intencional; painel não atravessa a perna |
| Espectral | Pontas rasgadas controladas, motivos frios | Transparência intencional apenas; sem buracos acidentais |
| De um Ombro | Silhueta assimétrica, um apoio dominante | Verificar lado da fixação e braço elevado |
| Manto de Mago | Gola alta e superfície para runas pintadas | Gola fora do casco, tecido fora da couraça |

As 32 separações antigas (17 cabelos e15 capas) mantêm o desenho já aprovado. Os 18 novos estilos somam 29 cabelos e21 capas. Não trocar a parte inferior aprovada de um cabelo só para melhorar a raiz.

## 19. Encaixe, voo e animação

### Capas adaptáveis

O encaixe considera a armadura realmente vestida, incluindo peças de metais misturados, braços, pernas e mudanças de pose. O envelope é calculado no espaço do torso. O pano principal e suas bordas recebem a mesma rotação rígida adicional de cerca de16 graus para trás, a partir da linha dos ombros. O ajuste usa a projeção inclinada do envelope, recortada abaixo da fixação, e uma folga de uma unidade. Isso evita afastar toda a capa por causa de uma ponta alta do capacete ou de uma proteção baixa das pernas. Suportes estruturais fazem a ponte com a couraça. Manter o ponto de origem no peito/ombros e a queda inclinada. Nunca deslocar só o pano deixando a borda parada. Não escalar tecido/UV para alcançar um ponto: o pixel físico deve permanecer igual.

Usar perfis das 56 armaduras, placa e malha, com os quatro slots. Um conjunto novo exige regenerar armor_fit_profiles.json. Conferir posições de ombros/espinhos e movimentos de andar, agachar, inclinar e voar. Evitar um afastamento enorme sem ligação; verificar os elos de suporte e a gola Viking. A escolha simultânea de cabelo e capa pede inspeção lateral e traseira, inclusive com asas e ornamento.

As mechas dianteiras do cabelo se adaptam à altura e ao perfil da ombreira da armadura atual. Não usar posições fixas só da armadura de origem; o acessório agora pode ser vestido em qualquer conjunto. Não transferir essas mechas ao osso da cabeça como atalho para corrigir separação.

### Asas maleáveis

Manter exatamente as formas, UVs e cores dos 19 pares aprovados. Cada lado recebe três articulações encadeadas. A mudança de pose deve ser contínua do arnês até a ponta, com atraso de fase entre segmentos. Penas, nervuras e gemas do mesmo trecho acompanham a mesma junta; não separar a gema da asa. Em repouso o movimento é sutil; em voo/planeio a flexão é maior, com transição suave ao entrar e sair do estado. A pose é compartilhada entre camada sólida e emissiva para não aparecer brilho atrasado. Nenhuma coroa começa a girar por causa dessa animação.

### Efeitos que precisavam de afastamento

Pilar de Luz e Coro Cristalino devem ficar atrás do personagem com centros e órbitas afastados. Conferir orientação de bodyYaw, não apenas o sinal da translação. Partículas do Pilar acompanham o mesmo centro visual. Não alterar atributos, cooldown ou funcionalidade por causa dessa correção visual. Quando um efeito contém braços, discos ou pontas orbitais, testar o ciclo inteiro e não só uma captura frontal.

## 20. Cristal do Vazio: identidade desta revisão

Casco violeta muito escuro com aletas/espinhos varridos para trás em ambos os lados, guarnição fria e visor profundo preservado. As aletas são ligadas ao casco; não usar pequenos dentes desconexos. Ombreiras assimétricas com lâminas inclinadas; o lado dominante tem leitura própria. Couraça traseira opaca com facetas cruzadas e espinhos dorsais físicos. Punhos com braceletes reforçados e aletas para trás: **não são garras** e não alongam os dedos.

A saia em U envolve laterais e traseira, com abertura frontal para as pernas, bordas e articulação adequada. Não formar um painel dentro das coxas. Usar vidro somente fora da placa frontal do peito. O cabelo do Vazio e a Constelação do Vazio permanecem escolhas independentes; o conjunto sem acessórios precisa continuar completo, reconhecível e sem uma região transparente involuntária nas costas.

## 21. Otimização e manutenção desta revisão

Separar emissivo real, vidro, tinta e ferragem. Não renderizar uma passada inteira vazia. Reutilizar modelos e dados por combinação material/variante, sem criar malha por frame. Guardar envelopes por pose/equipamento em cache limitado; invalidar em recarga de recursos. Reutilizar amostra de voo por ator entre passadas. Não misturar IDs de entidades entre mundos; limpar caches quando o mundo troca.

Cor, normal e especular devem ser recarregados com os recursos. Ícones, crafting e atlas devem ser reproduzíveis pelo gerador oficial ou pelos scripts de autoria. A remoção de dados antigos só pode atingir a árvore temporária ou arquivos reconhecidamente gerados desta revisão. Não apagar o trabalho de forja, combate ou outros sistemas do projeto.

Otimizar depois da arte e repetir os testes quando houver mudança real. Registrar contagem de peças emissivas, área de atlas e caches; não anunciar ganho percentual de FPS sem benchmark comparável. Conferência nativa continua necessária: compilar e gerar JSON não demonstra que a capa está presa nem que o cabelo segue a cabeça.

## 22. Catálogo completo dos cabelos e capas craftáveis

Todas as linhas abaixo usam o centro C=minecraft:amethyst_shard. O material, o motivo e os cantos são listados sem abreviar para evitar reconstruir uma receita com item inexistente.

| Nome | ID do item | Material M | Motivo A | Cantos G | Cor padrão |
| --- | --- | --- | --- | --- | --- |
| Capa de Chumbo | metallurgia:accessory_armor_cape_lead | metallurgia:lead_ingot | minecraft:leather | minecraft:white_wool | #262032 |
| Capa de Prata | metallurgia:accessory_armor_cape_silver | metallurgia:silver_ingot | minecraft:leather | minecraft:white_wool | #22385B |
| Cabelo de Cobalto | metallurgia:accessory_armor_hair_cobalt | metallurgia:cobalt_ingot | minecraft:string | minecraft:string | #F2ECE0 |
| Cabelo de Titânio | metallurgia:accessory_armor_hair_titanium | metallurgia:titanium_ingot | minecraft:string | minecraft:string | #D9D9D9 |
| Capa de Platina | metallurgia:accessory_armor_cape_platinum | metallurgia:platinum_ingot | minecraft:leather | minecraft:white_wool | #202D4B |
| Cabelo de Brasânio | metallurgia:accessory_armor_hair_brasanium | metallurgia:brasanium_ingot | minecraft:string | minecraft:string | #D9D9D9 |
| Cabelo de Astrálio | metallurgia:accessory_armor_hair_astralium | metallurgia:astralium_ingot | minecraft:string | minecraft:string | #3C274E |
| Capa de Cromo | metallurgia:accessory_armor_cape_chromium | metallurgia:chromium_ingot | minecraft:leather | minecraft:white_wool | #24272D |
| Capa de Lumínio | metallurgia:accessory_armor_cape_luminium | metallurgia:luminium_ingot | minecraft:leather | minecraft:white_wool | #35533B |
| Cabelo de Umbrita | metallurgia:accessory_armor_hair_umbrite | metallurgia:umbrite_ingot | minecraft:string | minecraft:string | #D9D9D9 |
| Capa de Solarita | metallurgia:accessory_armor_cape_solarite | metallurgia:solarite_ingot | minecraft:leather | minecraft:white_wool | #263454 |
| Capa de Vontadita | metallurgia:accessory_armor_cape_resolvite | metallurgia:resolvite_ingot | minecraft:leather | minecraft:white_wool | #283A4E |
| Cabelo de Coragita | metallurgia:accessory_armor_hair_couragite | metallurgia:couragite_ingot | minecraft:string | minecraft:string | #D9D9D9 |
| Capa de Coragita | metallurgia:accessory_armor_cape_couragite | metallurgia:couragite_ingot | minecraft:leather | minecraft:white_wool | #4A2739 |
| Cabelo de Furorita | metallurgia:accessory_armor_hair_furorite | metallurgia:furorite_ingot | minecraft:string | minecraft:string | #1D294B |
| Capa de Esperita | metallurgia:accessory_armor_cape_esperite | metallurgia:esperite_ingot | minecraft:leather | minecraft:white_wool | #183B35 |
| Capa de Ouro | metallurgia:accessory_armor_cape_gold | minecraft:gold_ingot | minecraft:leather | minecraft:white_wool | #4B2530 |
| Cabelo de Aço | metallurgia:accessory_armor_hair_steel | metallurgia:steel_ingot | minecraft:string | minecraft:string | #D9D9D9 |
| Cabelo de Aço Damasco | metallurgia:accessory_armor_hair_damascus_steel | metallurgia:damascus_steel_ingot | minecraft:string | minecraft:string | #D9DCE6 |
| Capa de Eclipsita | metallurgia:accessory_armor_cape_eclipsite | metallurgia:eclipsite_ingot | minecraft:leather | minecraft:white_wool | #211D2D |
| Cabelo de Jade | metallurgia:accessory_armor_hair_jade | metallurgia:jade | minecraft:string | minecraft:string | #D9D9D9 |
| Cabelo de Ametista | metallurgia:accessory_armor_hair_amethyst | minecraft:amethyst_shard | minecraft:string | minecraft:string | #D9D9D9 |
| Capa de Quartzo | metallurgia:accessory_armor_cape_quartz | minecraft:quartz | minecraft:leather | minecraft:white_wool | #9C3F31 |
| Cabelo de Cristal Etéreo | metallurgia:accessory_armor_hair_ethereal_crystal | metallurgia:ethereal_crystal | minecraft:string | minecraft:string | #6A5D86 |
| Capa de Cristal Etéreo | metallurgia:accessory_armor_cape_ethereal_crystal | metallurgia:ethereal_crystal | minecraft:leather | minecraft:white_wool | #263D64 |
| Cabelo de Cristal de Sangue | metallurgia:accessory_armor_hair_blood_crystal | metallurgia:blood_crystal | minecraft:string | minecraft:string | #F4F0E8 |
| Cabelo de Cristal do Vazio | metallurgia:accessory_armor_hair_void_crystal | metallurgia:void_crystal | minecraft:string | minecraft:string | #E9D5AC |
| Cabelo de Cristal Solar | metallurgia:accessory_armor_hair_solar_crystal | metallurgia:solar_crystal | minecraft:string | minecraft:string | #F4F0DE |
| Capa de Cristal Solar | metallurgia:accessory_armor_cape_solar_crystal | metallurgia:solar_crystal | minecraft:leather | minecraft:white_wool | #F1E6D1 |
| Cabelo de Cristal Glacial | metallurgia:accessory_armor_hair_glacial_crystal | metallurgia:glacial_crystal | minecraft:string | minecraft:string | #283957 |
| Capa de Cristal Glacial | metallurgia:accessory_armor_cape_glacial_crystal | metallurgia:glacial_crystal | minecraft:leather | minecraft:white_wool | #294A83 |
| Cabelo de Cristal Espiritual | metallurgia:accessory_armor_hair_spirit_crystal | metallurgia:spirit_crystal | minecraft:string | minecraft:string | #EAE0CB |
| Juba Imperial | metallurgia:accessory_armor_hair_style_imperial_mane | minecraft:iron_ingot | minecraft:feather | minecraft:string | #E6DDD0 |
| Juba Ascendente | metallurgia:accessory_armor_hair_style_ascending_mane | minecraft:iron_ingot | minecraft:amethyst_shard | minecraft:string | #EDCC70 |
| Juba Selvagem | metallurgia:accessory_armor_hair_style_wild_mane | minecraft:iron_ingot | minecraft:bone | minecraft:string | #875843 |
| Juba Espectral | metallurgia:accessory_armor_hair_style_spectral_mane | minecraft:iron_ingot | minecraft:echo_shard | minecraft:string | #B5B7DE |
| Rabo Samurai | metallurgia:accessory_armor_hair_style_samurai_tail | minecraft:iron_ingot | minecraft:gold_nugget | minecraft:string | #DDDDE5 |
| Rabo de Cavaleiro | metallurgia:accessory_armor_hair_style_knight_tail | minecraft:iron_ingot | minecraft:leather | minecraft:string | #9A644E |
| Rabo Trançado | metallurgia:accessory_armor_hair_style_braided_tail | minecraft:iron_ingot | minecraft:iron_nugget | minecraft:string | #DFB563 |
| Rabos Duplos | metallurgia:accessory_armor_hair_style_twin_tails | minecraft:iron_ingot | minecraft:quartz | minecraft:string | #CED9E8 |
| Moicano Romano | metallurgia:accessory_armor_hair_style_roman_mohawk | minecraft:iron_ingot | minecraft:copper_ingot | minecraft:string | #B54F43 |
| Moicano Dracônico | metallurgia:accessory_armor_hair_style_draconic_mohawk | minecraft:iron_ingot | minecraft:flint | minecraft:string | #6F9895 |
| Moicano de Guerra | metallurgia:accessory_armor_hair_style_war_mohawk | minecraft:iron_ingot | minecraft:blaze_powder | minecraft:string | #C08D52 |
| Cabelo Curto em Pontas | metallurgia:accessory_armor_hair_style_short_spikes | minecraft:iron_ingot | minecraft:white_dye | minecraft:string | #C9CFD8 |
| Capa Viking | metallurgia:accessory_armor_cape_style_viking | minecraft:iron_ingot | minecraft:rabbit_hide | minecraft:white_wool | #425766 |
| Capa Real Bordada | metallurgia:accessory_armor_cape_style_royal | minecraft:iron_ingot | minecraft:gold_ingot | minecraft:white_wool | #A63657 |
| Capa Samurai Dividida | metallurgia:accessory_armor_cape_style_samurai | minecraft:iron_ingot | minecraft:red_dye | minecraft:white_wool | #374D79 |
| Capa Espectral | metallurgia:accessory_armor_cape_style_spectral | minecraft:iron_ingot | minecraft:phantom_membrane | minecraft:white_wool | #6A568E |
| Capa de um Ombro | metallurgia:accessory_armor_cape_style_asymmetric | minecraft:iron_ingot | minecraft:string | minecraft:white_wool | #5E775A |
| Manto de Mago | metallurgia:accessory_armor_cape_style_mage | minecraft:iron_ingot | minecraft:book | minecraft:white_wool | #65518E |

## 23. Evidência desta revisão e limites

A geração oficial e os 67 GameTests de servidor passaram, incluindo filtros dos seis slots, shift-click, migração das listas antigas, conflitos preservados, 50 crafts distintos e800 resultados de tingimento. O catálogo estático conferiu56 materiais,76 cosméticos,50 receitas novas distintas e50 itens laváveis, sem cabelos/capas ainda embutidos nas variantes de armadura. O cliente testa7056 combinações de21capas×56materiais×6poses e1520 amostras dos19pares de asas. Vinte casos verificam pele opaca, vidro, olhos samurais, remoção da armadura e modelos padrão/slim. Consultar relatorio-validacao.json e capturas da revisão para resultados finais.

Os mapas LabPBR oferecem reflexão e iluminação conforme as opções e capacidades do Complementary/Iris. Isso não implementa ray tracing próprio do mod. O cliente de teste registrou avisos do Iris na criação de atlas PBR de blocos; a auditoria específica de texturas de armadura confirmou o carregamento das normais e especulares. Não prometer que um arquivo especular dá o mesmo reflexo em qualquer versão/configuração de shader.


Na otimização final, as56 armaduras padrão passaram de9962 para8703 peças somadas, principalmente porque cabelo/capa agora só são desenhados se equipados. Os50 novos modelos são carregados sob demanda. O cache de encaixe e o cache de voo são limitados a512 entradas; perfis de pele/encaixe são compartilhados por recarga de recursos. Essa medição de geometria não é um benchmark de FPS.


## Revisão de encaixes, órbitas e asas funcionais — 27/10/2026

Esta seção substitui as orientações anteriores sobre afastamento dos dois efeitos, flutuação das coroas e asas cosméticas sem planeio. A separação em seis slots e os crafts existentes continuam.

### Órbitas dos efeitos

- Pilar de Luz: o centro deve coincidir com o eixo vertical do jogador, nunca ficar 2,35 blocos atrás. As quatro colunas e as runas compõem uma envoltória mais larga, girando ao redor do personagem. As partículas acompanham a mesma região circular.
- Coro Cristalino: retirar o centro deslocado 2,8 blocos atrás; anel maior, centrado acima do personagem. Sua rotação é permitida. Coro e Pilar possuem atlas próprios para evitar alterar a textura compartilhada dos outros efeitos.
- Não mudar os poderes, duração, resistência ou absorção desses itens ao corrigir seus modelos.

### Cabelos desta revisão

- Titânio, Brasanio, Umbrita, Coragita, Aço, Jade e Ametista: dois rabos, com fixações superiores pareadas e ligadas ao capacete. Corpo de cada rabo em S, espessura generosa na raiz e no meio, afinamento progressivo e ponta final. Não acrescentar mechas frontais nesses sete estilos.
- Continuar tingíveis; preservar a divisão entre cabelo e ferragens do item. Corantes não devem pintar presilhas, encaixes e gemas. Não criar outro craft nem mudar IDs para essas novas formas.
- Moicanos Romano, Dracônico e de Guerra: crista superior e juba comprida para trás, mais cheia no meio, terminando em ponta. O Dracônico recebe pontas laterais. Não usar uma placa reta fina como juba inteira.
- Cabelo Curto em Pontas: pontas e volume maiores que na primeira versão, mantendo sua identidade curta.
- Toda a traseira segue a cabeça. Nas demais jubas que mantêm mechas frontais, estas continuam apoiadas nas ombreiras e vinculadas aos braços. Não mover mechas frontais com a rotação do capacete.

### Capas e encaixe

- Etéreo, Solar e Glacial precisam de tecido completo até os pés. Um suporte de ombro sem painéis não é uma capa.
- A gola e o yoke fixo começam junto ao tronco. O tecido se afasta gradualmente para trás. Eliminar o afastamento uniforme exagerado e as barras longas aparentes entre corpo e tecido.
- Usar envelopes por peça da armadura, evitando o grande volume vazio criado por uma caixa única envolvendo todas as pontas da ombreira. Considerar o corredor central efetivamente coberto pela capa.
- Painéis e suas bordas devem receber exatamente a mesma transformação. As peças fixas da gola e os suportes não entram no cálculo da origem móvel do tecido. Preservar UVs e tamanho físico dos pixels; não esticar a textura para chegar aos pés.
- Ombreiras de pelos finas e apoiadas na proteção do ombro; as pequenas pontas frontais podem lembrar as mechas apoiadas, mas devem ser curtas. Não usar grandes blocos de pelugem altos flutuando.
- Acrescentar acabamento em tecido, bordados pixelados, brasão e poucas peças em relevo. Manter variação: capa Samurai/Glacial dividida, capa Espectral com terminais irregulares, manto de Mago com gola alta, capa de um Ombro assimétrica e mantos Viking/Etéreo/Solar com gola apropriada.
- Testar repouso, caminhar, agachar, olhar para os lados, voo e combinações com armadura de ombreiras grandes. Folga numérica não substitui inspeção visual da ligação ao corpo.

### Cristal do Vazio e asas

- Fechar o vão superior entre cinto e saia traseira em U, com uma transição física ligada à cintura. Preservar punhos sem garras e o restante do desenho aprovado.
- Nas 19 asas, preencher a transição entre suporte dorsal e parte interna da asa com nervura e penas/lâminas sobrepostas, sem um buraco grande ao lado das ombreiras. Essas novas peças acompanham a junta da raiz e não flutuam independentemente.
- As asas continuam com três juntas de cada lado e flexão em voo; não voltar a uma placa rígida.
- **Autorização expressa desta revisão:** todas as 19 asas no slot próprio permitem planar como élitro, mesmo com peitoral normal ou peito vazio. Não concedem voo criativo. Usar a extensão oficial Fabric `EntityElytraEvents.CUSTOM`, preservando input e física vanilla, sem alterar atributos do peitoral.
- O planeio requer estar no ar, fora de líquido, sem montaria, sem levitação e fora do modo espectador/voo criativo. Retirar as asas interrompe a elegibilidade. Os peitorais legados com `GLIDER` continuam funcionando.
- Testar início com todos os 19 pares, voo sustentado por mais de 20 ticks, retirada durante o voo e restauração do comportamento vanilla sem acessório. Não acessar uma lista vazia de equipamentos vanilla ao aplicar desgaste de élitro: a extensão Fabric gerencia o caminho customizado.

### Coroas e auréolas vestidas

- As variantes de capacete Coroa e Auréola devem assentar no topo da cabeça, acompanhando o osso da cabeça. Não há bob vertical, rotação orbital nem distância de flutuação entre cabelo/skin e base da peça.
- Nos efeitos de coroa vestida de fogo/tempestade e halo rúnico, usar o mesmo princípio de ancoragem à cabeça. A textura pode emitir brilho; a peça física não deve subir e descer.
- Esta regra é específica das peças vestidas pelo jogador. Não deslocar as coroas dos Anjos Guardiões para a cabeça do jogador. O disco chinês traseiro da Jade e as órbitas de Pilar/Coro mantêm suas animações próprias.

### Regra de entrega

Manter materiais LabPBR e emissivos aprovados, densidade física de um texel por unidade, crafts/tingimentos e slots persistentes. Atualizar ícones dos cabelos/capas redesenhados. Conferir o JAR completo, incluindo o submod de combate. Guardar backup e relatar limites da validação; não alegar ganho de FPS sem medição comparativa.


### Ajuste final solicitado durante a revisão: início colado e pontas em V

O início da capa deve ficar em contato com a armadura. Não usar uma translação global do tecido para resolver colisões: ela cria uma ponte longa e faz a capa flutuar. A origem acompanha o envelope real do peito na altura do encaixe; a inclinação é calculada a partir daí. O painel superior é mais estreito, alargando abaixo dos ombros. Suportes adaptativos longos ficam ocultos; gola, fechos e tecido começam juntos.

Espinhos dorsais e estandartes que ficariam fisicamente debaixo do tecido são ocultados apenas enquanto a capa está equipada e retirados do envelope de encaixe nessa situação. Ao remover a capa, os detalhes reaparecem. Não apagar o desenho padrão das costas. As ombreiras e os demais elementos externos permanecem.

Variar as terminações: uma ponta central em V; ou um corte em V com duas pontas laterais. A forma deve existir na geometria, incluindo bordas bordadas que acompanhem a ponta; não desenhar um V num retângulo. Manter o pano comprido, com pequenas diferenças entre os estilos e acabamento em pixels uniformes. O Glacial e a capa Samurai usam duas pontas; outros mantos alternam pontas únicas e duplas.

No planeio, acentuar o recuo da ponta das asas e acrescentar torção no punho, com atraso suave em relação ao meio. Evitar que toda a asa apenas arqueie num U rígido. Referência de movimento: estudo de Stowers et al., “How pigeons couple three-dimensional elbow and wrist motion to morph their wings” (2017), https://pmc.ncbi.nlm.nih.gov/articles/PMC5582118/ ; referência complementar sobre articulação no planeio: https://pmc.ncbi.nlm.nih.gov/articles/PMC9477410/ . A adaptação é artística e fantasy, sem pretensão de simulação aerodinâmica. A raiz permanece relativamente estável; cotovelo e punho têm recuo, torção e pequena flexão com fases diferentes. Não escalar a geometria ou os pixels durante a animação.


### Capa como tecido em movimento

A gola continua fixa à superfície do peito. O primeiro painel e o brasão superior ficam estáveis. As regiões seguintes recebem transformações cumulativas em quatro níveis, com pivôs nos encontros entre painéis: a dobra do meio propaga até a ponta, sem arrancar as peças umas das outras. Caminhar ativa balanço moderado, predominantemente para trás, com pequena oscilação lateral e atraso maior na barra. Em repouso resta uma dobra suave e brisa discreta. Não usar deslocamentos independentes por cubo, não fazer a capa inteira girar no encaixe e não esticar geometria ou UVs. Bordas, bordados, pontas em V e suas peças em relevo seguem a mesma transformação do painel correspondente.

O tecido recebe sombreado pixelado com dobras verticais/diagonais contínuas entre regiões. Evitar faixas claras horizontais repetidas em cada placa, pois isso dá aparência de madeira ou armadura articulada. Preservar brasões, bordados, corantes e acabamento fosco do pano; ferragens permanecem com seu material separado. Testar ao menos dois momentos do passo: a barra precisa mudar de orientação e a gola precisa manter exatamente o contato anterior. Transições de caminhar/parar e agachamento também entram na inspeção visual. Os cálculos reutilizam matrizes e quaternions sem alocação por peça e mantêm os caches limitados existentes.


## Correções posteriores: penas de Sangue, membranas, Oni e saia do Vazio

- **Cristal de Sangue:** asas em penas sobrepostas na construção das asas do Cristal Etéreo, adaptadas à paleta de Sangue: marfim nas penas, ferragens em dourado/metal escuro e acentos rubros. Esta preferência substitui a antiga asa demoníaca desse material. Atualizar acessório e peitoral de asas legado, ícones, texturas/PBR, emissão e hierarquia das três juntas. Não trocar IDs, crafts nem a mecânica de planeio.
- **Asas demoníacas:** preencher a membrana proximal entre o suporte perto do ombro, o arco superior e o primeiro dedo comprido descendente. A área triangular interna não deve ficar vazia. Preservar cor/material próprio de cada par, densidade dos pixels, relevo e animação de cotovelo/punho. Evitar tampar apenas com penas curtas na raiz, que não chegam à abertura grande. As novas superfícies finas formam uma membrana contínua com a asa existente; não usar cubos grossos dentro da abertura.
- **Máscara Oni isolada e capacete com Oni:** a skin da cabeça precisa permanecer completa e visível sob ambas as variantes, inclusive olhos, bochechas e camada de skin. Não recortar pixels da cabeça com o sistema de ocultação da armadura nesses dois casos. A própria geometria opaca do capacete/máscara cobre a região necessária. A ocultação das demais partes do corpo e dos outros capacetes mantém suas regras anteriores. Testar alternância de capacete fechado para máscara, os56materiais, skin padrão/slim e restauração da malha original da cabeça, não apenas o booleano `visible`.
- **Saia traseira do Cristal do Vazio:** placa traseira, barra e suas conexões acompanham a perna que se move para trás durante o passo. O cinto principal mantém a posição da cintura; a proteção traseira articula no referencial do quadril, com uma folga adicional menor que um pixel físico. Não deixar a placa fixa no caminho das pernas. Bordas e conexões precisam receber a mesma transformação, sem escala/UV esticado. Os perfis usados pelas capas devem considerar a proteção traseira em movimento, para não resolver uma colisão criando outra sob a capa.
- Validar repouso, passada positiva e negativa, fases intermediárias e planeio. Em especial, conferir as asas de Sangue e Eclipsita no jogo, além da posição das duas variantes Oni sobre a skin real. O mapa481 continua válido porque os mesmos itens são revisados.


## Retificação: cabeça Oni completa, material da membrana e costura fixa do Vazio

Estas regras substituem o movimento da proteção traseira descrito na revisão anterior.

### Cabeça sob máscara Oni

- A máscara isolada e o capacete com máscara preservam a cabeça inteira da skin: seis faces, textura original e segunda camada quando habilitada. Não deixar apenas a faixa dos olhos, nem recortar bochechas ou têmporas.
- Restaurar a malha completa também depois de usar um capacete fechado que ocultava células. Resetar `visible` e `skipDraw`; usar faces autorais completas para evitar que um caminho de renderização otimizado retenha o recorte anterior. Não reconstruir essa malha a cada quadro: guardar as listas por ModelPart.
- A regra vale para todos os materiais. Cobalto, Titânio, Aço de Damasco e Brasânio são os quatro casos relatados no próprio personagem e precisam de capturas específicas, além dos testes com os56materiais em modelos padrão e slim.
- Outros capacetes continuam ocultando apenas as células cobertas por superfície opaca. Peças transparentes continuam mostrando a skin abaixo. Não alterar a abertura dos olhos ou a arte aprovada da máscara para contornar o defeito de visibilidade.

### Continuidade das asas demoníacas

- As novas membranas triangulares internas usam a mesma granulação/cor do painel vizinho da própria asa, não uma superfície lisa ou material metálico diferente. Copiar também normal e especular correspondentes, preservando o padrão LabPBR.
- Modificar apenas as ilhas UV da nova membrana. Preservar todos os demais pixels dos atlases, dimensões, geometria, seis faces UV e densidade física de1texel por unidade. Aplicar a todas as três camadas de equipamento e às variantes placa/malha.
- Eclipsita, Fulgurita, Furorita, Ignita, Tempestita, Umbrita e Cristal do Vazio recebem essa continuidade. Cristal de Sangue permanece com penas conforme preferência posterior do usuário.

### Proteção traseira do Cristal do Vazio

- A borda superior começa na costura da cintura, sem translação de afastamento. Pontes superiores e junções laterais ficam fixas no cinto.
- Apenas placa inferior e barra articulam ao redor do ponto fixo local `(0,-0.1,6.15)` no referencial da cintura. Inclinação inicial suave de0.22rad; aumenta em1.15vezes o ângulo da passada para permitir passagem das pernas. Limite de1.45rad para poses extremas. Nunca girar a peça inteira em torno da origem do quadril, pois isso move a conexão para longe da cintura.
- Preservar espessura, forma em U, textura e tamanho dos pixels: transformar posição e rotação sem escala. A ponta se afasta gradualmente do corpo; o começo continua preso.
- Perfis de colisão das capas devem representar esse pivô fixo, com envelope conservador amostrado, e não usar a antiga duplicação no referencial das duas pernas. Conferir repouso, marcha e passagem da perna em ambas as variantes.

### Validação e instalação

- Rodar cliente nativo de validação separado com Sodium/Iris e Complementary, capturar o próprio personagem e testar alternância de equipamentos. Não interromper o cliente do usuário ou escrever no mundo em uso.
- Gerar JAR completo com módulo de combate, conferir hashes de classes/recursos, excluir auxiliares de auditoria, guardar backup e substituir o mesmo arquivo de mod instalado. Mudanças de renderização Java exigem reiniciar o cliente para aparecer.


## Revisão guiada por capturas: faixa da testa, membrana lisa e raiz da saia

As três imagens enviadas após a instalação mostraram que a simples integridade dos arquivos não bastava para aceitar a revisão. Fazer inspeção visual próxima, inclusive sem shader, e comparar a região marcada. As regras seguintes prevalecem sobre as medidas anteriores do encaixe do Vazio.

- **Oni:** não colocar uma placa baixa/forro escuro na testa parecendo um recorte da cabeça. Retirar o `kabuto_forehead_liner` que descia até a abertura e encurtar a borda inferior da ponte frontal atéy=-6.4. A testa da skin fica exposta abaixo da borda do capacete. A máscara continua protegendo apenas a boca; olhos são os do jogador. Preservar a regra de cabeça inteira e segunda camada. O kabuto sem máscara compartilha essa abertura e também deve preservar a cabeça completa; validar os três itens samurai. Conferir também usando só o capacete com máscara, sem peitoral, em câmera de cima como a print.
- **Membrana das asas:** não amostrar o primeiro painel encontrado sem verificar seu tamanho. O painel usado anteriormente tinha apenas1texel de altura e deixou a área grande quase uniforme. Usar uma área maior do material da própria asa e continuar as dobras em leque com linhas/sombras pixeladas visíveis mesmo sem shader. Ranhuras e luzes com um texel físico, sem degradê borrado. Os mapas normal/especular mantêm material de membrana, sem tornar pano em metal ou adicionar emissão indevida. Preservar o resto dos atlases e a geometria das asas, inclusive peitorais legados e acessórios.
- **Raiz do U do Vazio:** a placa começa realmente junto ao cinto. Não construir um bloco saliente grosso para preencher o vão entre cinto e uma placa distante. O centro superior da placa passa az=3.9 na cintura e a face dianteira az=3.3. Ponte fixa baixa de0.8unidade, embutida de z=2.8a4.5, em contato com o cinto. Remover os suportes laterais grossos antigos.
- **Articulação do U:** pivô fixo `(0,-0.1,3.9)`, inclinação de repouso0.18rad e aumento de1.2vezes a maior passada absoluta, limitado1.45rad. Incluir cantos e barras inferiores na montagem animada; não deixar peças antigas estacionadas na ligação enquanto só o painel central se afasta. Tassets e tabardos laterais fazem parte da saia e são ancorados à cintura (preservando posição de repouso), para suas raízes não voarem com as pernas. As calças e joelheiras continuam nas pernas.
- Recalcular o perfil de colisão das capas para a nova montagem completa. Conferir contato na cintura, perfil de lado, costas e caminhada. Não resolver atravessamento afastando toda a saia do corpo.
- O início do cliente registra `ARMOR_VISUAL_REVISION prints-oni-wing-waist-v2` para futuras conferências. Não tratar uma nova queixa visual como falta de reinício sem conferir log, recursos e classes. O usuário havia reiniciado e os arquivos já estavam certos.
- Não modificar o mapa em uso nem interromper o cliente do usuário. Fotografar a revisão em mundo de validação separado, com e sem Complementary; só depois compilar o JAR final com o módulo de combate e fazer a instalação com backup.


## Fusões V54: direção de arte atual (5 de novembro de 2026)

Lorenzo rejeitou as fusões V53 por cor fragmentada e pouca distinção. A revisão ativa dos sete conjuntos é [ARMADURAS_FUSAO_V54.md](ARMADURAS_FUSAO_V54.md), gerada por `tools/fusion_armor_v54.py` e pelo ponto de entrada `tools/generate_fusion_armor.py`.

- Uma cor dominante nas placas e a segunda em gravações, bordas, guarnições e tecido selecionado. Não alternar cores grandes entre braços, pernas ou metades de casco; não usar gemas de várias cores numa mesma armadura.
- Usar cores minerais harmonizadas, com sombra e luz da mesma família. O brilho é pontual, em uma variação clara do detalhe. Evitar aspecto de fantasia carnavalesca.
- Diferenciar silhueta, casco/visor, peitoral esculpido, ombreiras, cintura/saia, manoplas e grevas. Analisar as 14 armaduras de origem e combinar suas construções com estruturas próprias da fusão; não copiar um conjunto inteiro e apenas recolorir.
- Manter densidade Minecraft, cristal selecionado fora do peito, encaixes de ossos e cosméticos independentes. Detalhes pequenos podem ser pintados; volumes de identidade precisam aparecer na geometria.
- Os sete materiais são astral_crystal, animic_crystal, prismatic_crystal, ascendite, valorite, cataclysmite e infernite. Fora deles, preservar os modelos aprovados.
- O usuário prefere testar o jogo. Gerar prévias reais e rodar validações/compilação; não iniciar cliente, servidor, mundo ou GameTests sem novo pedido explícito que autorize esses testes. Esta preferência prevalece sobre o antigo roteiro de abrir o cliente automaticamente.


## Fusões V55: grandes silhuetas, asas e cores auxiliares

Lorenzo pediu formatos mais épicos e diferentes, asas, chifres grandes, novos peitorais, viseiras próprias e proteções maiores nas pernas. O capacete Anímico precisa de mandíbula e bochechas contínuas, boca recuada e olhos livres. A revisão atual é [ARMADURAS_FUSAO_V55.md](ARMADURAS_FUSAO_V55.md), gerada por `tools/fusion_armor_v55.py` e `tools/fusion_armor_epic_v55.py`.

O pedido mais recente permite cores extras que não correspondem aos minérios de origem: usar esmaltes, marfim e outros acabamentos pontuais sem perder a harmonia. Isso substitui a restrição V54 de somente duas famílias de cor. Também autoriza asas integradas visuais em alguns conjuntos; as asas cosméticas independentes têm prioridade visual quando equipadas. Não adicionar poder de voo a esse pedido de modelagem.

Priorizar mudanças grandes de silhueta e construção, não apenas recortes pequenos ou mais gemas na mesma armadura. Distinguir casque/visor, peito, ombros, cintura, pernas e costas. Nas sete fusões V55, os cascos e proteções externas são próprios e não importam as malhas dos materiais de origem. Manter pixels Minecraft e as armaduras aprovadas dos outros 56 materiais.

## Fusões V56: gemas alinhadas, detalhes dorsais e magia própria

A revisão atual é [ARMADURAS_FUSAO_V56.md](ARMADURAS_FUSAO_V56.md), gerada por `tools/fusion_armor_v56.py`. Gemas alongadas precisam de simetria vertical real; não girar um retângulo desigual para imitar um losango. O Astral usa penas afiladas no capacete em lugar do arco fechado. Máscara oni, chifres e leque dorsal Anímicos são dourados metálicos. Relevos das costas devem ficar visíveis para fora da couraça; saias, espinhos e pontas seguem os ajustes individuais pedidos pelo usuário. Conferir os quatro slots e 16 quadros diferentes de animação em todos os sete conjuntos, com um padrão próprio de movimento por material. O mundo da galeria mantém os mesmos itens e funciona ao trocar o JAR.
