# Maças flangeadas V18 — Metallurgia

56 receitas visuais próprias por mineral: 44 maças de flanges radiais e 12 variantes alongadas inspiradas em kanabō. As variantes conservam o item e o comportamento de combate existentes.

## Forma

As maças têm flanges reais em quatro direções e, em algumas variantes, reforços adicionais em quatro diagonais. Esses reforços são barras quadradas em degraus, sem planos girados ou cilindros arredondados. As cabeças têm volume em X, Y e Z. Os perfis incluem crescentes, plumas, coroas, folhas, monólitos, prismas e raios.

As versões de kanabō têm corpo de impacto alongado, cravos nas faces e, em algumas, também nas quinas, cintas e tampa reforçada. Há 12 variantes: chumbo, brasanio, tungstênio, adamantita, ignita, umbrita, furorita, bronze, aço níquel, carbeto de tungstênio, cristal de sangue e cristal espiritual.

As hastes têm de 11 a 18 unidades físicas. As cabeças radiais têm de 8 a 15 unidades de comprimento; as de kanabō têm de 19 a 25. As flanges têm perfis e aberturas próprios. As aberturas atravessam as flanges; a espinha central permanece sólida. Alguns recortes podem ficar ocultos por outra flange dependendo do ângulo da câmera.

## Pegada e textura

O cabo tem seção fina retangular, com haste de 1 × 0,8 e revestimento de 1,2 × 1 antes da escala de largura do mineral. A área principal tem 8 unidades físicas e fica livre de ferragens. As versões alongadas recebem uma segunda área revestida. O centro da mão usa a referência da espada vanilla nas duas mãos, em primeira e terceira pessoa.

As texturas preservam densidade de 1 texel por unidade, blocos de cor, veios, bandas e símbolos quadrados. Arestas de impacto têm contraste próprio. Enrolamentos e pomos seguem o tema de cada material. Não há filtros suaves ou ruído fotográfico.

Nos 13 materiais cristalinos, somente as arestas externas de impacto e as pontas dos cravos usam alfa 228/255. Núcleo, corpo, cabo e encaixe permanecem opacos. Como são armas de impacto, essa transparência corresponde às áreas que atingem o alvo.

Os 27 materiais mágicos têm 8 quadros de 4 ticks, sem interpolação. Os mapas de normal e especular LabPBR acompanham as texturas e permitem brilho em shaders compatíveis. As inscrições dos kanabō mágicos pulsam em pixels. O GIF de prévia usa as texturas reais sem shader.

## Referências

- [Maça italiana — Met Museum](https://www.metmuseum.org/art/collection/search/32223): construção com flanges radiais e decoração do conjunto.
- [Maça com flanges vazadas — Met Museum](https://www.metmuseum.org/art/collection/search/33836): flanges triangulares perfuradas e cabo fino facetado.
- [Fantasy Mace — Lara James](https://larajames.artstation.com/projects/L2aenA): leitura de uma maça fantasy em três dimensões.
- [Fotografia de kanabō/tetsubō — Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Kanabo_tetsubo.jpg): corpo alongado com cravos e reforços.

Nenhum modelo ou arquivo de textura externo foi incorporado. O conceito foi gerado com image_gen integrado e seu prompt está em `macas-v18-prompts.txt`. As pranchas de modelos reais mostram os recursos nativos finais.

## Verificação

O validador confere 56 cabeças diferentes após normalizar posição e escala, volume nas três dimensões, flanges/cravos, limites de coordenadas do Minecraft, pegada vanilla em 224 combinações, folga para a mão larga de Steve, alfa, animação e PBR. Uma checagem de contato verifica as 56 armas completas, incluindo cabo, pomo e detalhes.

O estudo isolado `-PfocusMace` captura as duas mãos e câmeras, detalhes das cabeças, comparação com a espada vanilla, armadura e cenas noturnas com shader. O relatório de entrega registra os testes concluídos, a preservação das outras armas e a correspondência entre os recursos fonte e o JAR.

Código principal: `tools/mace_v18.py`. Validador: `tools/validate_maces.py`.

## Receitas por mineral

Haste e cabeça em unidades físicas; direções radiais incluem reforços diagonais nas versões com oito.

| Material | Tema | Tipo | Haste | Cabeça | Direções | Fileiras de cravos |
|---|---|---|---:|---:|---:|---:|
| Estanho | Maça do artesão | Maça radial | 11 | 8 | 4 | 0 |
| Chumbo | Kanabō de contrapesos | Kanabō | 14 | 20 | 4 | 5 |
| Zinco | Aletas galvanizadas | Maça radial | 12 | 9 | 4 | 0 |
| Prata | Crescente de prata | Maça radial | 13 | 10.5 | 4 | 0 |
| Níquel | Coroa acetinada | Maça radial | 12.5 | 9.5 | 8 | 0 |
| Cobalto | Asas do falcão | Maça radial | 13.5 | 11 | 4 | 0 |
| Titânio | Aletas de vanguarda | Maça radial | 14 | 10 | 4 | 0 |
| Platina | Coroa palaciana | Maça radial | 13 | 10 | 8 | 0 |
| Brasânio | Kanabō da fornalha | Kanabō | 15 | 22 | 4 | 6 |
| Umbrálio | Lua oculta | Maça radial | 14 | 12 | 4 | 0 |
| Tungstênio | Kanabō de cerco | Kanabō | 15 | 23 | 8 | 6 |
| Astrálio | Constelação de impacto | Maça radial | 17 | 14 | 8 | 0 |
| Cromo | Aletas espelhadas | Maça radial | 13 | 10 | 8 | 0 |
| Bismuto | Terraços iridescentes | Maça radial | 14 | 11.5 | 8 | 0 |
| Oricalco | Relíquia das marés | Maça radial | 14.5 | 12 | 4 | 0 |
| Mithril | Plumas de inverno | Maça radial | 16 | 13 | 4 | 0 |
| Adamantita | Kanabō da sentinela | Kanabō | 16 | 23 | 8 | 6 |
| Lumínio | Broto luminoso | Maça radial | 14 | 12.5 | 4 | 0 |
| Ignita | Kanabō da caldeira | Kanabō | 16.5 | 24 | 4 | 7 |
| Glaciar | Coroa da geada | Maça radial | 16 | 14 | 8 | 0 |
| Umbrita | Kanabō do exílio | Kanabō | 16 | 22 | 4 | 6 |
| Solarita | Sol de impacto | Maça radial | 15 | 13 | 8 | 0 |
| Fulgurita | Relâmpago violeta | Maça radial | 16 | 13.5 | 4 | 0 |
| Abissita | Barbatanas do abismo | Maça radial | 16 | 14 | 4 | 0 |
| Vontadita | Bastião da vontade | Maça radial | 15 | 12.5 | 8 | 0 |
| Coragita | Garras do leão | Maça radial | 15 | 12 | 8 | 0 |
| Furorita | Kanabō carmesim | Kanabō | 17 | 25 | 8 | 7 |
| Esperita | Ramos da esperança | Maça radial | 15.5 | 13 | 4 | 0 |
| Ouro | Insígnia votiva | Maça radial | 11.5 | 8.5 | 4 | 0 |
| Cobre | Folhas de cobre | Maça radial | 11.5 | 9 | 4 | 0 |
| Ferro | Maça do ferreiro | Maça radial | 12 | 9 | 4 | 0 |
| Bronze | Kanabō do templo | Kanabō | 13 | 19 | 4 | 4 |
| Latão | Lanterna de latão | Maça radial | 12.5 | 9.5 | 8 | 0 |
| Electrum | Duas ligas | Maça radial | 14 | 11.5 | 8 | 0 |
| Aço | Maça de cavalaria | Maça radial | 13.5 | 10.5 | 4 | 0 |
| Aço-níquel | Kanabō reforçado | Kanabō | 14.5 | 21 | 8 | 5 |
| Carbeto de Tungstênio | Kanabō monolítico | Kanabō | 17 | 24 | 8 | 7 |
| Aurorita | Aurora boreal | Maça radial | 18 | 14.5 | 8 | 0 |
| Aço Inox | Maça polida | Maça radial | 13 | 10.5 | 4 | 0 |
| Aço Damasco | Ondas de aço dobrado | Maça radial | 14 | 11.5 | 8 | 0 |
| Vaporita | Duas estações | Maça radial | 17 | 14.5 | 4 | 0 |
| Eclipsita | Coroa do eclipse | Maça radial | 18 | 15 | 8 | 0 |
| Tempestita | Maça da tormenta | Maça radial | 18 | 15 | 8 | 0 |
| Jade | Broto de jade | Maça radial | 13 | 10.5 | 4 | 0 |
| Rubi | Coração coroado | Maça radial | 14 | 11.5 | 8 | 0 |
| Safira | Coroa das marés | Maça radial | 14.5 | 12 | 8 | 0 |
| Topázio | Garras de âmbar | Maça radial | 13.5 | 11 | 4 | 0 |
| Esmeralda | Terraços da floresta | Maça radial | 14 | 12 | 4 | 0 |
| Ametista | Geodo de impacto | Maça radial | 14 | 11.5 | 8 | 0 |
| Quartzo | Prisma leitoso | Maça radial | 13 | 10.5 | 4 | 0 |
| Cristal Etéreo | Asas do serafim | Maça radial | 18 | 15 | 8 | 0 |
| Cristal de Sangue | Kanabō dracônico | Kanabō | 17 | 24 | 8 | 7 |
| Cristal do Vazio | Coroa espectral | Maça radial | 18 | 15 | 4 | 0 |
| Cristal Solar | Sol imperial | Maça radial | 17 | 14 | 8 | 0 |
| Cristal Glacial | Coroa glacial | Maça radial | 18 | 15 | 8 | 0 |
| Cristal Espiritual | Kanabō do santuário | Kanabō | 17 | 23 | 4 | 6 |
