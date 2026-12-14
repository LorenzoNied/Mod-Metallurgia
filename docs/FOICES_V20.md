# Foices V20 — lâminas longas e detalhes do conceito

Revisão das 56 foices baseada na comparação direta com `foices-v19-conceitos.png`: lâminas mais compridas, dorsos mais altos em 28 materiais, escudos com símbolos no encaixe, lâminas sobrepostas e mecanismos no centro das molduras traseiras. O fio fino, a curva suave e a referência de pegada da glaiva continuam presentes.

## Lâminas

Todas as lâminas foram alongadas em relação à V19 entregue. O alcance varia de 21 a 44 unidades físicas. Em 28 materiais, a borda superior sobe entre 2 e 6 unidades na raiz e diminui suavemente até a ponta. Isso amplia a lâmina para cima, preservando a curva inferior do fio de corte. As duas bordas mantêm curvas contínuas com contornos em degraus quadrados.

O fio tem 0,18 unidade de espessura e uma única célula por coluna, seguido de uma faixa intermediária de 0,45 unidade e corpo de 0,8–0,95 unidade. Os recortes são geométricos: janelas com pontes nas versões de forja/fortaleza, estrelas e símbolos nas mágicas. Os símbolos são abstratos.

## Encaixes e traseiras

Cada início de lâmina recebe um escudo de metal com painel rebaixado visualmente, símbolo contrastante nas duas faces, colares, rebites e placas diagonais sobrepostas. Mithril e materiais de asas têm camadas longas em forma de penas, limitadas ao corpo sólido da lâmina para conservar os furos.

As molduras astrais têm uma estrela central sustentada por quatro braços. As do vazio/eclipse têm um portal interno vazado, com ligações diagonais à moldura externa. As versões solares usam mecanismo e raios. Martelos, bastiões e gaiolas recebem placas rebitadas e travessas; mandíbulas, asas, âncoras e raízes têm aletas sobrepostas. O santuário espiritual preserva seu telhado fino.

Os 13 materiais cristalinos têm três cristais salientes na traseira e dois no encaixe da lâmina. Os volumes afilados são construídos em grade de 0,25 unidade e saem em direções diferentes nos três eixos. As peças de suporte continuam finas. Nenhum símbolo ou cristal fica sem ligação física à arma.

## Textura e efeitos

As texturas mantêm densidade de 1 texel por unidade, paletas Minecraft e detalhes quadrados. O Astrálio/Aurorita têm painéis de lâmina mais escuros para destacar as constelações. O fio dos 13 materiais cristalinos usa alfa 228/255; os corpos e estruturas permanecem opacos. Os 27 materiais mágicos mantêm oito quadros de quatro ticks e emissão LabPBR para shaders compatíveis.

As prévias finais são renderizadas diretamente dos JSONs e PNGs exportados. O conceito serve como referência visual; os modelos finais usam as limitações e a densidade Minecraft.

## Pegada e preservação

As hastes continuam com 42–62 unidades, seção fina, revestimento e centro de mão idênticos à referência da glaiva. Os encaixes não ocupam a palma. As posições das duas mãos e câmeras são verificadas contra a espada vanilla. A revisão preserva a lógica e os números de combate, além dos 11.455 arquivos de outras armas registrados antes da revisão das foices.

## Referências

- [Death Incarnate and Reaper's Scythe — KEOS MASONS](https://keos-masons.artstation.com/projects/Le4New): pesquisa de proporções e presença de uma foice fantasy.
- [Cursed scythe concept art — Hitsu](https://hitsuki.artstation.com/projects/3EZv3o): pesquisa de silhuetas normais e mágicas.
- [Concept Art — Bone Scythe, Celio Santos](https://wolfy.artstation.com/projects/BYmmk?album_id=94147): inspiração para integrar volumes orgânicos, encaixe e lâmina.

Nenhum modelo ou arquivo de textura externo foi incorporado. O conceito inicial foi criado com image_gen integrado; o prompt está em `foices-v19-prompts.txt`. As proporções desse conceito foram reduzidas nesta revisão conforme o retorno do usuário. As pranchas de modelos reais, os relevos laterais e o GIF usam os arquivos exportados finais.

## Validação

O validador verifica 56 lâminas e traseiras distintas, 56 encaixes com camadas, curvas contínuas, fio fino, cristais em volume, recortes, transparência, animação/PBR e 224 combinações de mão/câmera. A checagem de contato examina a conexão das 56 montagens completas em XYZ. Uma comparação com a V19 confirma o alongamento de todas as lâminas, a elevação dos dorsos selecionados e a preservação da curva inferior e das dimensões das hastes e pegadas.

A entrega exige build concluído, 104 capturas novas no Minecraft com shader e correspondência exata entre os recursos fonte e o JAR. As capturas incluem mãos, câmeras, armadura, 12 estudos da cabeça, 4 comparações vanilla e 8 cenas noturnas.

Geometria: `tools/scythe_v19.py` e `tools/scythe_concept_details.py`. Validação: `tools/validate_scythes.py`.

## Dimensões por material

Valores em unidades físicas; o alcance começa na raiz da lâmina.

| Material | Haste | Alcance | Descida | Elevação adicional do dorso |
|---|---:|---:|---:|---:|
| Estanho | 42 | 21 | 3.5 | 0 |
| Chumbo | 46 | 24 | 4 | 3 |
| Zinco | 44 | 22 | 3.5 | 0 |
| Prata | 48 | 29 | 4.5 | 0 |
| Níquel | 45 | 23 | 4 | 0 |
| Cobalto | 48 | 24.5 | 4.5 | 0 |
| Titânio | 49.5 | 24.5 | 4.5 | 0 |
| Platina | 47.5 | 25.5 | 4.5 | 0 |
| Brasânio | 54 | 34 | 5 | 5 |
| Umbrálio | 52 | 26.5 | 5 | 0 |
| Tungstênio | 51 | 26.5 | 4.5 | 3.5 |
| Astrálio | 59.5 | 42 | 5.5 | 6 |
| Cromo | 47 | 23.5 | 4 | 0 |
| Bismuto | 50 | 26.5 | 4.5 | 2.5 |
| Oricalco | 52 | 27.5 | 5 | 2.5 |
| Mithril | 56 | 38 | 5.5 | 3.5 |
| Adamantita | 56.5 | 36.5 | 5 | 4.5 |
| Lumínio | 52 | 26.5 | 5 | 0 |
| Ignita | 58 | 31 | 6 | 5.5 |
| Glaciar | 57.5 | 30 | 6 | 4 |
| Umbrita | 57 | 30 | 6 | 3.5 |
| Solarita | 56 | 29 | 5 | 0 |
| Fulgurita | 57 | 30 | 5.5 | 0 |
| Abissita | 57.5 | 30.5 | 6 | 0 |
| Vontadita | 54.5 | 28 | 5 | 3 |
| Coragita | 54 | 28.5 | 5 | 3 |
| Furorita | 59.5 | 32.5 | 6 | 6 |
| Esperita | 55 | 28.5 | 5.5 | 0 |
| Ouro | 43 | 22 | 4 | 0 |
| Cobre | 42.5 | 21.5 | 3.5 | 0 |
| Ferro | 44.5 | 27 | 4 | 2 |
| Bronze | 46.5 | 24 | 4.5 | 0 |
| Latão | 46 | 23.5 | 4 | 0 |
| Electrum | 50 | 26 | 4.5 | 0 |
| Aço | 49 | 24.5 | 4.5 | 0 |
| Aço-níquel | 52 | 27.5 | 4.5 | 3 |
| Carbeto de Tungstênio | 59 | 42 | 5.5 | 5 |
| Aurorita | 61 | 41.5 | 6 | 4.5 |
| Aço Inox | 48 | 24.5 | 4.5 | 0 |
| Aço Damasco | 51 | 26.5 | 5 | 0 |
| Vaporita | 59.5 | 32 | 6 | 0 |
| Eclipsita | 61.5 | 33 | 6.5 | 4.5 |
| Tempestita | 61 | 39 | 6 | 0 |
| Jade | 48 | 24.5 | 4.5 | 0 |
| Rubi | 51 | 26.5 | 4.5 | 3 |
| Safira | 52 | 27.5 | 5 | 0 |
| Topázio | 49.5 | 26 | 4.5 | 0 |
| Esmeralda | 51.5 | 26.5 | 5 | 2.5 |
| Ametista | 51 | 26.5 | 5 | 3 |
| Quartzo | 48 | 24.5 | 4.5 | 0 |
| Cristal Etéreo | 62 | 44 | 6 | 3.5 |
| Cristal de Sangue | 61 | 42 | 6.5 | 5.5 |
| Cristal do Vazio | 62 | 43 | 6.5 | 4.5 |
| Cristal Solar | 59 | 32 | 5.5 | 4.5 |
| Cristal Glacial | 61.5 | 42 | 6.5 | 5 |
| Cristal Espiritual | 60 | 39 | 6 | 3.5 |
