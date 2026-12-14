# Foices V19 — curvas suaves e fio fino (revisão 5)

56 foices com lâminas refeitas após o retorno do usuário: uma curva leve e contínua em toda a extensão, com fio estreito e espessura reduzida. Os cabos e a pegada aprovada da glaiva são preservados. Esta versão mantém as 12 lâminas alongadas e afina os encaixes e ornamentos traseiros, com diagonais em degraus e cristais salientes em volume.

## Perfil da lâmina

As duas bordas seguem arcos quadráticos suaves desde o encaixe até a ponta. Não há uma seção reta seguida por uma dobra na extremidade. A largura diminui gradualmente, preservando corpo suficiente para o metal, cristal e símbolos. As curvas variam por perfil de mineral e são rasterizadas em uma grade quadrada de 0,5 unidade. As faces finais continuam ortogonais, com degraus Minecraft.

As hastes medem 42–62 unidades físicas e o alcance da lâmina é de 16–33 unidades a partir do encaixe. A descida da ponta foi reduzida para 3,5–6,5 unidades; a largura na base varia de 2,75 a 4,5 unidades. Os contrapesos continuam variando entre martelos, asas, raízes, mandíbulas, coroas, prismas e órbitas.

## Lâminas alongadas e traseiras

As lâminas de prata, mithril, adamantita, carbeto de tungstênio, astrálio, aurorita, tempestita e cristais etéreo, de sangue, do vazio, glacial e espiritual foram alongadas entre aproximadamente 16% e 27%. O perfil das outras 44 lâminas foi preservado. Nas versões alongadas, o alcance aumenta e a descida se mantém, conservando o arco suave.

As traseiras receberam reforços mais finos e incrustações menores nas duas faces. Os encaixes e pescoços também foram reduzidos para evitar blocos muito grossos. As molduras mantêm o centro vazado; a largura mínima do contorno conserva uma conexão contínua na grade quadrada, sem travessas criadas pela rasterização. As juntas elevadas seguem diagonais em degraus. Martelos e bastiões têm placas e juntas elevadas; asas, mandíbulas e prismas têm pequenas pontas; raízes têm novas ramificações; coroas e sóis recebem pontas na borda; gaiolas têm um pequeno pendente sustentado; o santuário espiritual tem uma cobertura com beirais. As órbitas e eclipses preservam os centros vazados, com incrustações apoiadas na moldura. Os 13 materiais cristalinos têm três cristais afilados saindo da estrutura em direções diferentes, inclusive nos dois sentidos de profundidade. Os cristais são volumes 3D conectados, modelados em uma grade de 0,25 unidade, com corpo facetado e ponta fina. As versões mágicas conservam a animação e o brilho LabPBR. Todos os ornamentos se conectam fisicamente à estrutura.

## Fio de corte e espessura

O fio ocupa uma única célula de 0,5 unidade por coluna e tem apenas 0,18 unidade de espessura. Uma faixa intermediária de 0,45 unidade liga o fio ao corpo, que tem 0,8–0,95 unidade de espessura. Essa redução em degraus quadrados é geometria real. A faixa clara da textura fica no fio; o contorno inteiro não recebe mais uma borda branca grossa.

Os relevos do encaixe foram afinados para 1–2,75 unidades. As peças principais da traseira têm 0,65–1,24 unidade de espessura; filetes, placas e incrustações permanecem abaixo de 1,65 unidade. As pontas de cristal podem se projetar além dessas peças finas. A nervura da espinha é estreita e os rebites são pequenos para preservar a leitura da lâmina curva. Os furos e símbolos abstratos são recortes reais; não representam escrita japonesa autêntica.

## Cabo e pegada

A haste tem seção base de 1 × 0,8 e o revestimento 1,2 × 1 antes da escala do material. A pegada mede 9,5 unidades antes da escala e está centrada a 36% da haste. A posição e a orientação usam exatamente a função das glaivas, com espelhamento da mão esquerda. Os ângulos são 62 graus em primeira pessoa e 10 em terceira, com escalas 0,68 e 0,85. O centro da palma continua alinhado à espada vanilla.

## Texturas e efeitos

As texturas mantêm densidade de 1 texel por unidade, paletas Minecraft, facetas, marcas e detalhes quadrados. Somente o fio dos 13 materiais cristalinos é levemente translúcido (alfa 228/255); corpo e faixa intermediária permanecem opacos. Os 27 materiais mágicos têm 8 quadros de 4 ticks, sem interpolação, e emissão LabPBR para shaders compatíveis.

As pranchas e o GIF desta revisão são renderizados diretamente dos modelos e texturas exportados. A vista frontal permite examinar o arco sem o encurtamento causado pela perspectiva.

## Referências

- [Death Incarnate and Reaper's Scythe — KEOS MASONS](https://keos-masons.artstation.com/projects/Le4New): pesquisa de proporções e presença de uma foice fantasy.
- [Cursed scythe concept art — Hitsu](https://hitsuki.artstation.com/projects/3EZv3o): pesquisa de silhuetas normais e mágicas.
- [Concept Art — Bone Scythe, Celio Santos](https://wolfy.artstation.com/projects/BYmmk?album_id=94147): inspiração para integrar volumes orgânicos, encaixe e lâmina.

Nenhum modelo ou arquivo de textura externo foi incorporado. O conceito inicial foi criado com image_gen integrado; o prompt está em `foices-v19-prompts.txt`. As proporções desse conceito foram reduzidas nesta revisão conforme o retorno do usuário. As pranchas de modelos reais, os relevos laterais e o GIF usam os arquivos exportados finais.

## Verificação

O validador verifica as curvas das duas bordas sem inversão, a transição gradual das tangentes, o fio estreito, as três espessuras, as pontas, 56 lâminas e contrapesos distintos, os recortes, as faces ortogonais, 224 combinações de mão/câmera, folga para a palma, alfa, animação e PBR. A checagem de contato verifica a conexão das 56 montagens completas em X, Y e Z. Uma comparação confirma que os 56 perfis aprovados das lâminas, incluindo as 12 versões alongadas, e todas as dimensões de cabos e pegadas foram preservados durante o afinamento traseiro. O validador também verifica o limite de espessura das peças traseiras e a presença de cristais salientes nos dois sentidos de profundidade.

O teste isolado `-PfocusScythe` registra 104 capturas no Minecraft: mãos e câmeras, 12 detalhes das cabeças, 4 comparações com a espada vanilla, 16 vistas com armadura e 8 cenas noturnas com shader. O FOV é 70 em ambas as câmeras. A entrega exige build concluído, capturas novas e correspondência exata entre os recursos fonte e o JAR.

Código: `tools/scythe_v19.py`. Validação: `tools/validate_scythes.py`. A lógica e os números de combate existentes foram preservados, assim como os 11.455 arquivos de outras armas registrados antes da revisão das foices.

## Dimensões por mineral

Valores em unidades físicas. O alcance parte do encaixe da lâmina.

| Material | Tema | Haste | Alcance | Descida | Largura na base | Relevo lateral | Alongada |
|---|---|---:|---:|---:|---:|---:|---|
| Estanho | Foice do artesão | 42 | 16 | 3.5 | 2.75 | 1 |  |
| Chumbo | Ceifadora de contrapesos | 46 | 18.5 | 4 | 3.5 | 1.75 |  |
| Zinco | Espinha galvanizada | 44 | 17 | 3.5 | 2.75 | 1 |  |
| Prata | Crescente de prata | 48 | 22.5 | 4.5 | 2.75 | 1 | Sim |
| Níquel | Ceifadora acetinada | 45 | 17.5 | 4 | 3 | 1 |  |
| Cobalto | Asas do falcão | 48 | 19 | 4.5 | 3 | 1.25 |  |
| Titânio | Ceifadora de vanguarda | 49.5 | 19 | 4.5 | 2.75 | 1 |  |
| Platina | Coroa palaciana | 47.5 | 19.5 | 4.5 | 3 | 1.25 |  |
| Brasânio | Mandíbula da fornalha | 54 | 22 | 5 | 4 | 2 |  |
| Umbrálio | Lua oculta | 52 | 20.5 | 5 | 3 | 1.5 |  |
| Tungstênio | Ceifadora de cerco | 51 | 20.5 | 4.5 | 4.25 | 2 |  |
| Astrálio | Órbita das constelações | 59.5 | 31.5 | 5.5 | 4 | 2.25 | Sim |
| Cromo | Crescente espelhado | 47 | 18 | 4 | 2.75 | 1 |  |
| Bismuto | Terraços iridescentes | 50 | 20.5 | 4.5 | 3.5 | 1.75 |  |
| Oricalco | Relíquia das marés | 52 | 21 | 5 | 3.5 | 1.75 |  |
| Mithril | Plumas do inverno | 56 | 28 | 5.5 | 2.75 | 1.25 | Sim |
| Adamantita | Espinhos da sentinela | 56.5 | 28 | 5 | 4.25 | 2.25 | Sim |
| Lumínio | Ramos luminosos | 52 | 20.5 | 5 | 3 | 1.5 |  |
| Ignita | Fornalha do ceifador | 58 | 24 | 6 | 4.5 | 2.5 |  |
| Glaciar | Coroa da geada | 57.5 | 23 | 6 | 4 | 2 |  |
| Umbrita | Ceifadora do exílio | 57 | 23 | 6 | 3.5 | 2 |  |
| Solarita | Sol da aurora | 56 | 22.5 | 5 | 4 | 2 |  |
| Fulgurita | Relâmpago violeta | 57 | 23 | 5.5 | 3 | 1.75 |  |
| Abissita | Barbatanas do abismo | 57.5 | 23.5 | 6 | 4 | 2 |  |
| Vontadita | Bastião da vontade | 54.5 | 21.5 | 5 | 4 | 2 |  |
| Coragita | Garras do leão | 54 | 22 | 5 | 4 | 1.75 |  |
| Furorita | Mandíbula carmesim | 59.5 | 25 | 6 | 4.5 | 2.75 |  |
| Esperita | Raízes da esperança | 55 | 22 | 5.5 | 3.5 | 1.75 |  |
| Ouro | Foice votiva | 43 | 17 | 4 | 2.75 | 1 |  |
| Cobre | Folha de cobre | 42.5 | 16.5 | 3.5 | 2.75 | 1 |  |
| Ferro | Ceifadora do ferreiro | 44.5 | 17 | 4 | 2.75 | 1 |  |
| Bronze | Foice do templo | 46.5 | 18.5 | 4.5 | 3 | 1.25 |  |
| Latão | Lanterna de latão | 46 | 18 | 4 | 3 | 1.25 |  |
| Electrum | Dois crescentes | 50 | 20 | 4.5 | 3.25 | 1.5 |  |
| Aço | Foice de cavalaria | 49 | 19 | 4.5 | 3 | 1.25 |  |
| Aço-níquel | Espinha reforçada | 52 | 21 | 4.5 | 4 | 1.75 |  |
| Carbeto de Tungstênio | Monólito da ruptura | 59 | 31 | 5.5 | 4.5 | 2.75 | Sim |
| Aurorita | Aurora boreal | 61 | 32 | 6 | 4 | 2.25 | Sim |
| Aço Inox | Ceifadora polida | 48 | 19 | 4.5 | 2.75 | 1.25 |  |
| Aço Damasco | Ondas de aço dobrado | 51 | 20.5 | 5 | 3.25 | 1.5 |  |
| Vaporita | Duas estações | 59.5 | 24.5 | 6 | 4.25 | 2.25 |  |
| Eclipsita | Crescente do eclipse | 61.5 | 25.5 | 6.5 | 4 | 2.25 |  |
| Tempestita | Ceifadora da tormenta | 61 | 30 | 6 | 3.5 | 2.25 | Sim |
| Jade | Foice de jade | 48 | 19 | 4.5 | 3 | 1.25 |  |
| Rubi | Coração coroado | 51 | 20.5 | 4.5 | 4 | 1.75 |  |
| Safira | Maré da safira | 52 | 21 | 5 | 3.25 | 1.5 |  |
| Topázio | Garras de âmbar | 49.5 | 20 | 4.5 | 3 | 1.25 |  |
| Esmeralda | Terraços da floresta | 51.5 | 20.5 | 5 | 4 | 1.75 |  |
| Ametista | Geodo do ceifador | 51 | 20.5 | 5 | 4 | 1.75 |  |
| Quartzo | Crescente leitoso | 48 | 19 | 4.5 | 3 | 1.25 |  |
| Cristal Etéreo | Asas do serafim | 62 | 33 | 6 | 3.25 | 2 | Sim |
| Cristal de Sangue | Mandíbula dracônica | 61 | 31 | 6.5 | 4.5 | 2.75 | Sim |
| Cristal do Vazio | Eclipse espectral | 62 | 32.5 | 6.5 | 4 | 2.5 | Sim |
| Cristal Solar | Sol imperial | 59 | 24.5 | 5.5 | 4.5 | 2.25 |  |
| Cristal Glacial | Coroa glacial | 61.5 | 30.5 | 6.5 | 4.25 | 2.25 | Sim |
| Cristal Espiritual | Santuário dos espíritos | 60 | 29 | 6 | 4 | 2.25 | Sim |
