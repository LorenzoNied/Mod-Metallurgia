# Foices V21 — seis referências fantasy fornecidas pelo usuário

Revisão das 56 foices a partir das seis imagens anexadas. As lâminas deixam o perfil triangular da V20 e recebem crescentes com arco contínuo, largura variável e ponta fina. Cada minério mantém sua paleta e suas proporções; os seis estilos distribuem detalhes e contornos diferentes pelo conjunto.

## Referências aplicadas

Os arquivos abaixo foram analisados como referências visuais. As imagens não foram importadas como texturas; os modelos e atlas finais são produzidos pela geometria e pintura do projeto.

| Imagem fornecida | Estilo | Características adaptadas |
|---|---|---|
| 6010704ac756b204e83931f4f5d69d13.jpg | crimson | Crescente ornamentada, canais e ganchos |
| decf6df3d2508764b14f2ec77d20fb5b.jpg | lunar | Crescente fina, recortes e pequeno gancho traseiro |
| 7ace2046f68df98ac56999c8ae7c83c6.jpg | relic | Nervuras longitudinais, encaixe bifurcado e revestimento |
| 23a7f09249a8657f8babfd6c1c11e342.jpg | raven | Máscara com bico, penas em camadas e talismã |
| 856f1b62f21bc057fde87ef278e8cfc0.jpg | spectral | Coroa, recortes de energia e pontas divergentes |
| bd3dec8477813f9858a2af69cd6239d8.jpg | abyssal | Olhos vazados, nervuras e ganchos orgânicos |

## Construção Minecraft

As lâminas têm bordas em arcos suaves, discretizadas na grade quadrada de 0,5 unidade. As curvas podem subir levemente antes de terminar na ponta, formando um crescente. As faces continuam ortogonais e os detalhes diagonais são degraus, sem cilindros ou suavização.

O fio mantém 0,18 unidade de espessura e uma célula de largura por coluna. A faixa intermediária mede 0,45 unidade e o corpo 0,8–0,95 unidade. Os recortes são reais: olhos/diamantes nos orgânicos, triângulos nas lunares, inscrições nas espectrais, canais e janelas nas relíquias. As pontas terminam em uma célula, sem tampas grossas.

Os encaixes agora são bifurcados, com revestimentos, pequenos engastes e nervuras que acompanham a curva. As versões de corvo recebem bico e penas; as orgânicas têm ganchos e cintas sinuosas na parte alta da haste; as espectrais usam coroas. As traseiras são menores e substituem as grandes molduras circulares por penas, pontas, bifurcações e contrapesos próprios. Talismãs têm tiras de sustentação. Os 13 materiais cristalinos mantêm cristais salientes em três dimensões, além do fio levemente translúcido (alfa 228/255).

As texturas mantêm densidade de 1 texel por unidade e as paletas de cada material. Os 27 materiais mágicos têm oito quadros de quatro ticks e emissão LabPBR para shaders compatíveis. As cores dos JPGs não substituem as identidades dos minérios.

## Dimensões e pegada

O alcance longo de 21–44 unidades e as hastes de 42–62 unidades da V20 foram preservados. A mão continua no revestimento, com posição e orientação da glaiva e referência de centro da palma da espada vanilla. Os novos detalhes ficam acima da área de pegada. A lógica e os números de combate não mudaram.

## Verificação

O validador confere as seis referências distribuídas pelos 56 materiais, contornos e traseiras distintos, arcos sem quinas bruscas, pontas finas, recortes, três espessuras da lâmina, detalhes conectados, folga para a palma, transparência, PBR e animação. A preservação confirma que os alcances, hastes e pegadas da V20 não mudaram. Os 11.455 arquivos registrados de outras armas permanecem iguais.

A entrega exige build concluído, 104 capturas novas no Minecraft com shader, pranchas renderizadas dos recursos finais e correspondência exata entre todos os recursos fonte de armas e o JAR.

Código dos estilos: `tools/scythe_references_v21.py`. Integração: `tools/scythe_v19.py`. Validação: `tools/validate_scythes.py`.

## Distribuição por minério

| Material | Referência | Alcance | Haste |
|---|---|---:|---:|
| Estanho | Relíquia com nervuras | 21 | 42 |
| Chumbo | Relíquia com nervuras | 24 | 46 |
| Zinco | Relíquia com nervuras | 22 | 44 |
| Prata | Crescente lunar vazada | 29 | 48 |
| Níquel | Relíquia com nervuras | 23 | 45 |
| Cobalto | Máscara e penas de corvo | 24.5 | 48 |
| Titânio | Crescente lunar vazada | 24.5 | 49.5 |
| Platina | Crescente lunar vazada | 25.5 | 47.5 |
| Brasânio | Crescente com veios e ganchos | 34 | 54 |
| Umbrálio | Máscara e penas de corvo | 26.5 | 52 |
| Tungstênio | Relíquia com nervuras | 26.5 | 51 |
| Astrálio | Coroa e lâmina espectral | 42 | 59.5 |
| Cromo | Crescente lunar vazada | 23.5 | 47 |
| Bismuto | Relíquia com nervuras | 26.5 | 50 |
| Oricalco | Crescente lunar vazada | 27.5 | 52 |
| Mithril | Crescente lunar vazada | 38 | 56 |
| Adamantita | Crescente com veios e ganchos | 36.5 | 56.5 |
| Lumínio | Máscara e penas de corvo | 26.5 | 52 |
| Ignita | Crescente com veios e ganchos | 31 | 58 |
| Glaciar | Coroa e lâmina espectral | 30 | 57.5 |
| Umbrita | Nervuras e olhos abissais | 30 | 57 |
| Solarita | Crescente com veios e ganchos | 29 | 56 |
| Fulgurita | Coroa e lâmina espectral | 30 | 57 |
| Abissita | Nervuras e olhos abissais | 30.5 | 57.5 |
| Vontadita | Relíquia com nervuras | 28 | 54.5 |
| Coragita | Máscara e penas de corvo | 28.5 | 54 |
| Furorita | Crescente com veios e ganchos | 32.5 | 59.5 |
| Esperita | Máscara e penas de corvo | 28.5 | 55 |
| Ouro | Máscara e penas de corvo | 22 | 43 |
| Cobre | Relíquia com nervuras | 21.5 | 42.5 |
| Ferro | Relíquia com nervuras | 27 | 44.5 |
| Bronze | Relíquia com nervuras | 24 | 46.5 |
| Latão | Relíquia com nervuras | 23.5 | 46 |
| Electrum | Crescente lunar vazada | 26 | 50 |
| Aço | Relíquia com nervuras | 24.5 | 49 |
| Aço-níquel | Relíquia com nervuras | 27.5 | 52 |
| Carbeto de Tungstênio | Relíquia com nervuras | 42 | 59 |
| Aurorita | Coroa e lâmina espectral | 41.5 | 61 |
| Aço Inox | Crescente lunar vazada | 24.5 | 48 |
| Aço Damasco | Máscara e penas de corvo | 26.5 | 51 |
| Vaporita | Coroa e lâmina espectral | 32 | 59.5 |
| Eclipsita | Nervuras e olhos abissais | 33 | 61.5 |
| Tempestita | Coroa e lâmina espectral | 39 | 61 |
| Jade | Nervuras e olhos abissais | 24.5 | 48 |
| Rubi | Crescente com veios e ganchos | 26.5 | 51 |
| Safira | Nervuras e olhos abissais | 27.5 | 52 |
| Topázio | Coroa e lâmina espectral | 26 | 49.5 |
| Esmeralda | Nervuras e olhos abissais | 26.5 | 51.5 |
| Ametista | Nervuras e olhos abissais | 26.5 | 51 |
| Quartzo | Coroa e lâmina espectral | 24.5 | 48 |
| Cristal Etéreo | Coroa e lâmina espectral | 44 | 62 |
| Cristal de Sangue | Crescente com veios e ganchos | 42 | 61 |
| Cristal do Vazio | Nervuras e olhos abissais | 43 | 62 |
| Cristal Solar | Coroa e lâmina espectral | 32 | 59 |
| Cristal Glacial | Coroa e lâmina espectral | 42 | 61.5 |
| Cristal Espiritual | Coroa e lâmina espectral | 39 | 60 |
