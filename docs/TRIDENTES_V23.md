# Tridentes fantasy V23

Os 56 materiais recebem tridentes próprios: três lâminas grandes separadas,
ponta central mais alta, cabos longos e finos, coroas ornamentadas, virolas,
encaixes, relevos nas raízes das lâminas e pomos ligados à identidade do mineral.

## Direção visual

- Ferro e estanho: pontas de lança, pontes estruturais e rebites.
- Chumbo, tungstênio e carbeto: lâminas largas e coroas de fortaleza.
- Prata, umbrálio e aço damasco: luas e contraganchos.
- Cobre, jade, esmeralda, lumínio e esperita: folhas e ramos.
- Cobalto, mithril e aço inoxidável: plumas e aletas.
- Oricalco, bronze, safira e abissita: lâminas de maré e barbatanas traseiras.
- Brasânio, ignita, furorita, adamantita e cristal de sangue: presas e chifres.
- Astrálio, aurorita e electrum: coroas orbitais.
- Fulgurita e tempestita: raios em degraus.
- Ouro, solarita, topázio e cristal solar: coroas radiantes.
- Cristal etéreo: asas vazadas sobrepostas.
- Cristal espiritual: armação ritual e talismãs.
- Ametista, quartzo, glacita, vaporita e cristal glacial: prismas e brotos cristalinos.

O material altera proporção, silhueta, ornamentação e revestimento. As 56
combinações são explícitas em `tools/trident_v23.py`; não se trata apenas de
uma troca de cor. A pegada utiliza o mesmo encaixe vanilla das glaives, em
ambas as mãos e nas duas câmeras. A zona de pegada fica livre de ornamentos.

## Construção Minecraft

Todas as faces são ortogonais; diagonais e curvas são construídas com degraus.
As lâminas têm núcleo de 0,8–0,95 unidade, bisel em degraus de 0,45 e fio
estreito de 0,18. Furos atravessam a geometria. Não há cilindros suavizados.
Texturas pixeladas originais, amostradas sem interpolação e com densidade
física consistente com as outras armas do mod.

Os 13 materiais cristalinos têm apenas o fio levemente translúcido (alpha
228/255), mantendo o corpo legível. Os 27 materiais mágicos têm oito quadros
de quatro ticks e mapas LabPBR de emissão. A emissão mantém a superfície
visível e pode produzir brilho com shaders compatíveis; não é luz dinâmica
projetada sobre os blocos vizinhos.

Comprimentos físicos autorais: hastes de 46–65 unidades; lâmina central de
18–36,5 unidades. A cabeça tem três pontas principais, maior na central.
Algumas coroas traseiras são amplas, com estruturas finas e suportadas.

## Referências

- [Atlantean Crystal Trident — Ryan Grady](https://ryegrady.artstation.com/projects/rJoAvG)
- [Weapon's of the Gods — Andrea Graf](https://agraf95.artstation.com/projects/r4YrL)
- [Trident Weapon Fantasy Artwork](https://www.artstation.com/artwork/6NLJKW)

As referências servem para estudar proporção, coroas, cristais e contraste.
Nenhum modelo ou textura desses artistas é distribuído. A prancha de conceito
feita com imagegen é uma referência visual; as prévias identificadas como
modelos reais são renderizadas diretamente dos JSONs e atlas exportados.

## Gerar e conferir

1. `python tools/generate_weapons.py --kinds trident`
2. `python tools/validate_tridents.py`
3. `python work/trident_v23/check_assembly.py`
4. `python tools/validate_voxel_weapons.py`
5. `python tools/validate_weapons.py`
6. `gradlew.bat --offline --no-daemon build runWeaponGallery -PfocusTrident -x sourcesJar`

A galeria isolada confere mãos, câmeras, braço largo do Steve, armadura,
detalhes das cabeças, comparação física com a espada vanilla e cenas noturnas
com shader. A execução da galeria foi interrompida a pedido do usuário, que
assumiu os testes no jogo. As validações dos modelos e as prévias nativas
acompanham o pacote com os martelos V24. O combate, os registros e os modelos
das outras armas mantêm seus sistemas existentes.

Durante a abertura da galeria, foram encontradas três receitas antigas de
montagem e três entradas na tag de espadas apontando para âncora, chakram e
garras, cujos itens já haviam sido removidos do registro do projeto. Essas
referências obsoletas foram retiradas para corrigir a carga dos registros do
mundo. Os arquivos originais estão preservados em
`work/trident_v23/obsolete_registry_references`; nenhuma dessas armas foi
reintroduzida.
