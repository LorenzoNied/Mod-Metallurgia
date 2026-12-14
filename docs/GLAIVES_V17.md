# Glaives V17 — Metallurgia

56 glaives com receitas próprias por mineral, seguindo a linguagem Minecraft das famílias anteriores.

## Direção de forma

Cada glaive tem uma lâmina longa de corte único sobre uma haste. O fio fica de um lado e a espinha reforçada do outro. A ponta se inclina discretamente para o lado do corte e termina em degraus, com uma célula fina.

As hastes têm de 35 a 50 unidades físicas e as lâminas de 23 a 42. A largura base varia de 3,5 a 13 unidades antes da escala do material. Titânio e mithril têm versões estreitas; chumbo, tungstênio, carbeto e furorita recebem lâminas largas. Há contornos de folha, cutelo, pluma, presa, geodo, monólito, chama e crescente.

As aberturas são reais. Janelas divididas conservam pontes sólidas; os símbolos são motivos abstratos, sem alegação de escrita real. Os relevos da espinha são recortados contra as células sólidas para preservar os furos e o fio. Encaixes, reforços, selos, ponteiras e enrolamentos seguem o tema de cada mineral.

## Texturas, cristal e magia

As faces e detalhes têm contornos quadrados em degraus. Os atlas mantêm 1 texel por unidade, blocos de cor e inscrições legíveis, sem filtros suaves ou ruído fotográfico. O conjunto inclui albedo, normal e especular LabPBR.

As 13 variantes de cristal deixam somente o fio de corte esquerdo e o extremo da ponta levemente translúcidos, com alfa 228/255. O dorso, as bordas internas dos furos, a haste e o encaixe permanecem opacos. O validador confere a opacidade do dorso antes da ponta.

As 27 variantes mágicas têm 8 quadros de 4 ticks, sem interpolação. Emissão nas faces e mapas LabPBR permitem brilho em shaders compatíveis; a intensidade depende do shader. O GIF de prévia mostra os quadros nativos sem shader.

## Pegada

A haste é retangular, com seção base de 1 × 0,8. O revestimento tem seção base de 1,2 × 1 e sobressai da madeira, evitando faces no mesmo plano. A faixa principal tem 9,5 unidades e a secundária 5, antes da escala de comprimento do material. As ferragens ficam fora da região da palma.

O centro da mão segue a referência da espada vanilla em primeira e terceira pessoa, nas duas mãos. São mantidas as escalas de 0,68 em primeira pessoa e 0,85 em terceira, com apresentação frontal de 62 graus. A escala do inventário é independente. A animação e a lógica de combate existentes foram preservadas.

## Referências consultadas

- [Glaive de Rudolf II — Met Museum](https://www.metmuseum.org/art/collection/search/22899): lâmina semelhante a uma faca, gravações e haste retangular.
- [Glaive veneziano — Met Museum](https://www.metmuseum.org/art/collection/search/26689): lâmina alongada sobre haste e ornamentação.
- [Ballpoint pen Weapon Concepts — Luca Zeccoli](https://www.artstation.com/artwork/0Xx01w): estudo de variedade em cabeças de glaives fantasy.
- [Enigma Glaive — Tobias Kwan](https://tobiaskwan.artstation.com/projects/14B2m8): leitura de uma arma fantasy em um jogo.

Nenhum modelo ou arquivo de textura externo foi incorporado. A prancha `glaives-v17-conceitos.png` foi criada com image_gen integrado; o prompt está em `glaives-v17-prompts.txt`. As pranchas de modelos reais usam os arquivos nativos finais.

## Verificação

O validador específico confere silhuetas distintas ignorando a posição na haste, encaixes distintos após normalizar escala e posição, ponta fina, comprimento físico, união das lâminas, faces ortogonais, folga para o braço largo de Steve e pegada vanilla em 224 combinações. Também verifica alfa, animação, PBR e preservação dos arquivos das outras famílias.

O estudo isolado `-PfocusGlaive` registra 104 capturas: as duas mãos e câmeras, 12 detalhes de lâmina e encaixe, 4 comparações com a espada vanilla, 16 vistas com peitoral e 8 capturas noturnas com shader. O relatório de entrega registra os resultados concluídos, a correspondência dos recursos fonte com o JAR e seu SHA-256.

Código principal: `tools/glaive_v17.py`. Validador: `tools/validate_glaives.py`. As demais famílias e os valores de combate foram preservados.

### Ajuste de compatibilidade para o build

A primeira compilação encontrou `BlockPos.getCenter()` em `HotPieceItem.useOn`, uma chamada ausente na API usada pelo projeto. Foi substituída por `Vec3.atCenterOf(pos)`, já usada em outras classes, mantendo o ponto das partículas e do som ao temperar uma peça. O arquivo anterior e o log da primeira tentativa estão em `work/glaive_v17/`.

## Receitas por mineral

36 famílias de contorno, combinadas em 56 receitas. Haste e lâmina em unidades físicas; largura anterior à escala do material.

| Material | Tema | Haste | Lâmina | Largura base | Contorno |
|---|---|---:|---:|---:|---|
| Estanho | Glaive do artesão | 35 | 23 | 4.0 | utility |
| Chumbo | Cutelo de contrapesos | 37 | 27 | 10.5 | cleaver |
| Zinco | Canal galvanizado | 36 | 25 | 6 | channel |
| Prata | Lua de prata | 39 | 29 | 4.75 | naginata |
| Níquel | Lâmina acetinada | 37 | 26 | 5.75 | parallel |
| Cobalto | Asa do falcão | 40 | 30 | 5.25 | hawk |
| Titânio | Vanguarda leve | 42 | 31 | 3.5 | slim |
| Platina | Insígnia palaciana | 40 | 29.5 | 5.5 | royal |
| Brasânio | Presa da fornalha | 43 | 34 | 9.5 | fang |
| Umbrálio | Lua oculta | 42 | 33 | 5.5 | recurve |
| Tungstênio | Cutelo de campanha | 41 | 32 | 11 | bastion |
| Astrálio | Rastro das estrelas | 47 | 39 | 8.5 | comet |
| Cromo | Glaive espelhado | 39 | 28 | 4.25 | lancet |
| Bismuto | Terraços iridescentes | 40 | 30 | 9 | terrace |
| Oricalco | Marés antigas | 42 | 32 | 8 | wave |
| Mithril | Pluma de inverno | 45 | 36 | 4.5 | feather |
| Adamantita | Espinho da sentinela | 44 | 35 | 10 | thorn |
| Lumínio | Broto luminoso | 42 | 31 | 5.5 | leaf |
| Ignita | Língua da caldeira | 46 | 38 | 11 | flame |
| Glaciar | Geada em degraus | 45 | 37 | 8.5 | ice |
| Umbrita | Glaive do exílio | 45 | 37 | 7 | hook |
| Solarita | Lâmina da aurora | 44 | 35 | 9 | radiant |
| Fulgurita | Relâmpago violeta | 45 | 36 | 4.75 | bolt |
| Abissita | Barbatana do abismo | 45 | 36.5 | 10 | fin |
| Vontadita | Bastião da vontade | 43 | 34 | 9 | channel |
| Coragita | Garra do leão | 42 | 33.5 | 8.5 | royal |
| Furorita | Mandíbula carmesim | 46 | 39 | 13 | barb |
| Esperita | Ramos da esperança | 44 | 34.5 | 7.5 | willow |
| Ouro | Glaive votivo | 36 | 25 | 5.5 | royal |
| Cobre | Folha de cobre | 35 | 24 | 6.5 | leaf |
| Ferro | Glaive do ferreiro | 38 | 26 | 5.5 | utility |
| Bronze | Lâmina do templo | 38 | 27.5 | 7.5 | ancient |
| Latão | Lanterna de latão | 37 | 27 | 6.5 | channel |
| Electrum | Duas ligas | 41 | 31 | 7.5 | duality |
| Aço | Glaive de cavalaria | 41 | 30 | 6 | knight |
| Aço-níquel | Espinha reforçada | 43 | 33 | 9.5 | parallel |
| Carbeto de Tungstênio | Monólito de ruptura | 46 | 40 | 12.5 | monolith |
| Aurorita | Aurora boreal | 49 | 40 | 8 | comet |
| Aço Inox | Glaive polido | 40 | 29.5 | 4.5 | lancet |
| Aço Damasco | Onda de aço dobrado | 42 | 32 | 5.75 | saber |
| Vaporita | Duas estações | 48 | 39 | 9 | duality |
| Eclipsita | Crescente do eclipse | 49 | 40 | 8 | recurve |
| Tempestita | Tormenta em degraus | 49 | 41 | 7 | bolt |
| Jade | Folha de jade | 39 | 28 | 7.5 | willow |
| Rubi | Coração coroado | 41 | 31 | 9 | royal |
| Safira | Barbatana real | 42 | 32.5 | 7.5 | fin |
| Topázio | Garra de âmbar | 40 | 29.5 | 7 | hawk |
| Esmeralda | Terraços da floresta | 41 | 31.5 | 8.5 | terrace |
| Ametista | Geodo violeta | 41 | 31 | 9 | geode |
| Quartzo | Lâmina leitosa | 39 | 28.5 | 7 | shard |
| Cristal Etéreo | Asa do serafim | 50 | 42 | 5.0 | seraph |
| Cristal de Sangue | Presa dracônica | 48 | 40 | 11 | dragon |
| Cristal do Vazio | Glaive espectral | 50 | 41 | 6.0 | hook |
| Cristal Solar | Gume imperial | 47 | 38 | 10.5 | radiant |
| Cristal Glacial | Presa glacial | 49 | 40 | 9.5 | ice |
| Cristal Espiritual | Glaive do santuário | 48 | 39 | 8 | ritual |
