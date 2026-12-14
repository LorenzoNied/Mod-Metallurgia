# Martelos fantasy V24

Revisão posterior: [V50 — traseiras maiores](MARTELOS_V50.md), corrigindo
os bicos pequenos sem alterar a pegada nem as demais peças aprovadas.

56 martelos de guerra seguindo a prancha conceitual aprovada: cabeças maciças
em três dimensões, placas nas faces de impacto, aros, rebites, painéis,
insígnias, coroas, cabos finos e pomos reforçados. Cada material tem proporções
e ornamentação próprias. Algumas hastes são muito compridas, conforme o pedido.

Ferro tem face de impacto e bico traseiro; chumbo e tungstênio são malhos de
duas faces com contrapesos; brasânio tem mandíbula, presas e veios em brasa;
astrálio e aurorita têm gaiolas abertas e núcleo estelar; cristal glacial tem
prismas e engastes; cristal etéreo tem arcos abertos, asas e núcleo luminoso.
Os outros minerais combinam folhas, marés, luas, raios, fortalezas, terraços
e coroas com dimensões e detalhes explícitos por material.

## Proporção e estilo

Hastes de 21–55 unidades físicas e cabeças com 5,5–12 unidades de espessura.
Pegadas finas, com cabos secundários nos exemplares longos. A mão se alinha ao
mesmo ponto da espada vanilla; as guardas e os ornamentos ficam fora da palma.
Todas as faces são ortogonais, e as diagonais são degraus quadrados. As texturas
pixeladas mantêm um texel por unidade física, sem suavização ou ruído realista.

Os 27 materiais mágicos têm oito quadros de quatro ticks e mapas LabPBR de
emissão. Nos 13 materiais cristalinos, a placa externa das faces de impacto
é levemente translúcida (alpha 228/255); a armação e o corpo mantêm a leitura
do volume. As cabeças vazadas têm barras e suportes reais para os núcleos.

## Conferência

`tools/validate_warhammers.py` confere as 56 geometrias, os atlas, as animações,
as faces quadradas e 224 combinações de mão/câmera. A verificação da montagem
confere a ligação entre cabeças, cabos, coroas, cristais e pomos. Os arquivos
das outras armas, incluindo todos os tridentes V23, são preservados por hash.

O usuário assumiu os testes no jogo. Por esse pedido, não são iniciadas novas
galerias automáticas; o pacote acompanha as prévias renderizadas dos modelos
reais e a compilação do mod. No jogo, conferir principalmente os cabos longos
de astrálio, aurorita, carbeto e cristais, as duas mãos e o brilho com shader.

## Referências e autoria

- [Witch's Ram Hammer — Alexandra Anton](https://alexandraanton1.artstation.com/projects/EzKaGK)
- [Fantasy Hammer Model & Concept — Ethan Salter](https://esalter.artstation.com/projects/8eqQxO)

A prancha `martelos-v24-conceitos.png` foi criada pela ferramenta integrada
imagegen e aprovada como direção visual. Os modelos e as texturas do mod são
originais e produzidos pelo gerador; nenhuma textura ou malha desses artistas
foi incorporada. A prancha é uma referência conceitual; as imagens identificadas
como modelos reais mostram os assets efetivamente exportados.

O pacote inclui os tridentes V23. Durante a preparação deles, foram removidas
três receitas e três entradas de tag que apontavam para os itens já retirados
do projeto (âncora, chakram e garras), corrigindo a carga dos registros. Os
originais estão guardados em `work/trident_v23/obsolete_registry_references`.
