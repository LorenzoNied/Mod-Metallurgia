# Alabardas V16 — Metallurgia

56 alabardas com receitas geométricas próprias por material, mantendo a linguagem das katanas, espadas e piques aprovados.

## Forma e construção

Cada cabeça reúne uma lâmina de machado lateral, uma ponta superior e um bico ou gancho traseiro. O conjunto varia em proporção, recorte, abertura, encaixe e reforço, além da paleta. Há lâminas militares retas, crescentes, asas, folhas, mandíbulas, monólitos, raios e prismas.

As hastes medem de 40 a 62 unidades de modelo e são menores que as dos piques; as pontas superiores têm de 12 a 23 unidades. A extensão lateral do machado varia de 7 a 14 unidades antes da compensação de largura do mineral. As alturas dos machados são de 11 a 24 unidades físicas. Os três elementos são unidos por uma espinha metálica, encaixe e reforços longitudinais. Todas as faces e detalhes têm contornos quadrados em degraus.

As formas mais exuberantes recebem raízes, penas, garras, circuitos ou estruturas sobre a face do machado. Esses relevos são recortados contra as células sólidas para preservar os furos e o fio de cristal. Os símbolos são motivos abstratos, sem atribuição a uma escrita real.

## Pegada e textura

A haste é retangular, com seção 1 × 0,8 antes da escala do material. A faixa principal tem 9,5 unidades e a secundária tem 5. O revestimento sobressai da madeira, evitando faces sobrepostas no mesmo plano. As ferragens ficam fora do volume conservador da mão.

O centro da mão corresponde à referência da espada vanilla em primeira e terceira pessoa, em ambas as mãos. A apresentação em primeira pessoa usa 62 graus e a escala física segue a dos piques, sem encolher a arma para caber no ícone. O inventário tem ajuste próprio.

As texturas nativas têm densidade de 1 texel por unidade, blocos de cor, linhas e inscrições quadradas, sem filtros suaves. Metais, madeira, enrolamentos e incrustações mantêm contraste legível. O atlas inclui normal e especular LabPBR.

As 13 variantes de cristal mantêm núcleo, haste e encaixe opacos. Somente o contorno externo de corte usa alfa 228/255. As 27 variantes mágicas têm 8 quadros com 4 ticks por quadro, sem interpolação, além de emissão nas faces e mapas LabPBR para shaders compatíveis. A intensidade do brilho depende do shader.

## Referências consultadas

- [Alabarda alemã, Met Museum](https://www.metmuseum.org/art/collection/search/25898): leitura dos três elementos da cabeça e das proporções.
- [Alabarda francesa perfurada, Met Museum](https://www.metmuseum.org/art/collection/search/26786): recortes ornamentais, bico descendente e reforços do encaixe.
- [Feybruary I: Halberd — Magical Kaleidoscope](https://www.artstation.com/artwork/vDVK3E): exemplo de direção fantasy para uma arma mágica.
- [Fantasy Knight with Halberd — VertEdge](https://vertedge.artstation.com/projects/aY1xnz): leitura da silhueta em um conjunto fantasy.

As referências orientam as proporções e a variedade; nenhum modelo ou arquivo de textura externo foi incorporado. A prancha de conceito foi gerada com a ferramenta image_gen integrada; o prompt está em `alabardas-v16-prompts.txt`. As pranchas de modelos reais e o GIF são renderizações dos arquivos nativos, sem shader.

## Verificação e entrega

O validador específico verifica as 56 silhuetas e encaixes distintos, três elementos nas cabeças, pontas finas, faces ortogonais, união das lâminas, pegada vanilla em 224 combinações e folga para o braço largo de Steve. Também confere animação, PBR, alfa e preservação dos arquivos das outras armas.

O estudo isolado no Minecraft registra 104 capturas: vistas com as duas mãos e câmeras, 12 detalhes de cabeça, 4 comparações com a espada vanilla, 16 vistas com peitoral e 8 vistas noturnas com shader. O relatório de entrega registra os resultados efetivamente concluídos, a correspondência entre recursos fonte e JAR e seu SHA-256.

Código principal: `tools/halberd_v16.py`. Validador: `tools/validate_halberds.py`. O estudo usa `-PfocusHalberd`. A seleção existente por mineral e o comportamento de combate são preservados.

## Receitas por mineral

Unidades físicas para haste e ponta. O alcance lateral é anterior à escala de largura do mineral.

| Material | Tema | Haste | Ponta superior | Alcance lateral do machado | Altura do machado |
|---|---|---:|---:|---:|---:|
| Estanho | Alabarda do artesão | 40 | 12 | 7 | 11 |
| Chumbo | Baluarte de chumbo | 42 | 13 | 9 | 12 |
| Zinco | Dentes galvanizados | 42 | 14 | 7.5 | 12 |
| Prata | Lua perfurada | 45 | 15 | 9 | 15 |
| Níquel | Ponte acetinada | 43 | 13.5 | 8 | 12.5 |
| Cobalto | Falcão de cobalto | 46 | 16 | 9 | 14 |
| Titânio | Asa de vanguarda | 48 | 17 | 7 | 13 |
| Platina | Coroa palaciana | 46 | 16 | 9.5 | 14 |
| Brasânio | Mandíbula da fornalha | 51 | 18 | 11.5 | 19 |
| Umbrálio | Crescente oculto | 49 | 17 | 10.5 | 18 |
| Tungstênio | Alabarda de cerco | 48 | 16 | 11 | 15 |
| Astrálio | Cartografia celeste | 57 | 21 | 12 | 20 |
| Cromo | Gume espelhado | 45 | 15.5 | 8 | 13 |
| Bismuto | Espiral de terraços | 47 | 16 | 10.5 | 16 |
| Oricalco | Relíquia das marés | 49 | 17 | 10 | 17 |
| Mithril | Pluma de geada | 53 | 20 | 10.5 | 19 |
| Adamantita | Espinhos da fortaleza | 54 | 19 | 12.5 | 18 |
| Lumínio | Ramo luminoso | 50 | 17 | 10 | 17 |
| Ignita | Coroa da caldeira | 55 | 20 | 13 | 21 |
| Glaciar | Lâmina da geada | 54 | 19.5 | 11.5 | 20 |
| Umbrita | Gancho do exílio | 54 | 20 | 11 | 20 |
| Solarita | Estandarte da aurora | 53 | 18 | 11.5 | 18 |
| Fulgurita | Arco do trovão | 55 | 20 | 10 | 19 |
| Abissita | Gancho do abismo | 54 | 19 | 12 | 20 |
| Vontadita | Vigília da vontade | 51 | 18 | 10.5 | 17 |
| Coragita | Leão da vanguarda | 52 | 18.5 | 11 | 17 |
| Furorita | Carniceira carmesim | 56 | 21 | 14 | 22 |
| Esperita | Raízes da esperança | 53 | 18 | 11.5 | 19 |
| Ouro | Insígnia votiva | 41 | 13.5 | 8.5 | 13 |
| Cobre | Folha de cobre | 41 | 12.5 | 7.5 | 12 |
| Ferro | Alabarda do ferreiro | 43 | 14 | 8 | 12.5 |
| Bronze | Lâmina do templo | 44 | 15 | 9 | 14 |
| Latão | Lanterna de latão | 43 | 14.5 | 9 | 13.5 |
| Electrum | Eclipse de duas ligas | 47 | 16.5 | 10 | 15.5 |
| Aço | Guarda de cavalaria | 47 | 16 | 9.5 | 14.5 |
| Aço-níquel | Espinha reforçada | 50 | 17.5 | 11 | 15.5 |
| Carbeto de Tungstênio | Monólito de ruptura | 57 | 20 | 13.5 | 20 |
| Aurorita | Aurora boreal | 59 | 22 | 12.5 | 21 |
| Aço Inox | Sentinela polida | 46 | 15.5 | 8.5 | 14 |
| Aço Damasco | Aço de ondas dobradas | 49 | 17 | 10 | 16 |
| Vaporita | Duas estações | 57 | 21 | 12 | 21 |
| Eclipsita | Crescente do eclipse | 59 | 21.5 | 12 | 22 |
| Tempestita | Tormenta em degraus | 60 | 22 | 11 | 21 |
| Jade | Jardim de jade | 46 | 15 | 9.5 | 15 |
| Rubi | Coração rubro | 49 | 17 | 10.5 | 17 |
| Safira | Barbatana real | 50 | 18 | 10 | 17.5 |
| Topázio | Falcão de âmbar | 47 | 16 | 9.5 | 15.5 |
| Esmeralda | Terraços da floresta | 49 | 17 | 11 | 18 |
| Ametista | Geodo coroado | 49 | 17.5 | 11.5 | 18 |
| Quartzo | Crescente leitoso | 46 | 15.5 | 9 | 15 |
| Cristal Etéreo | Asas do serafim | 62 | 23 | 12 | 23 |
| Cristal de Sangue | Mandíbula dracônica | 59 | 22 | 14 | 23 |
| Cristal do Vazio | Crescente espectral | 61 | 22.5 | 12.5 | 24 |
| Cristal Solar | Sol imperial | 57 | 21 | 13.5 | 21 |
| Cristal Glacial | Prisma glacial | 60 | 22 | 13 | 23 |
| Cristal Espiritual | Portal dos espíritos | 59 | 21.5 | 12 | 22 |
