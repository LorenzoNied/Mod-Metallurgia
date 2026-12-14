# Espadas grandes V9 — perfis individuais

Revisão limitada à família `greatsword`: 56 materiais, com silhueta, comprimento,
largura, cabo, guarda e construção interna definidos em `tools/greatsword_v9.py`.
As katanas V8 e os demais modelos e texturas de armas foram preservados.

## Pesquisa e conceitos

Foram produzidas duas pranchas com seis estudos cada, antes da geração dos
modelos: metais/magia e cristais. Uma revisão da primeira prancha reforçou a
diferença entre espadas normais, longas e colossais. As imagens são conceitos;
as prévias adicionais renderizam a geometria e os atlas efetivamente exportados.

Referências consultadas em 29/10/2026:

- [Met — Two-Handed Sword](https://www.metmuseum.org/art/collection/search/35388):
  relação entre cabo, guarda, lâmina e ponta de uma espada de duas mãos.
- [Nishant Gaurav — IGNIS](https://nishant_gaurav.artstation.com/projects/dL8nk3):
  direção de fantasia elemental com construção geométrica e inscrições.
- [Daniel Hackman — Crystal Sword](https://daniel_hackman.artstation.com/projects/48lwr8):
  exploração de uma espada grande de cristal estilizado.
- [Rurik Guedes — Fantasy Greatsword](https://www.artstation.com/artwork/vzADBD):
  pesquisa de guarda, núcleo e contraste entre metal e energia. A descrição
  estava disponível na busca; a abertura da página exibiu a tela de acesso.

Os conceitos foram gerados com imagegen. As texturas usadas pelo mod são
procedurais e seguem as paletas existentes do projeto. Nenhum atlas ou modelo
dessas referências foi importado para o mod.

## Construção

- Lâminas-base de 32 a 70 unidades, com cabos de 8 a 17 unidades. A escala por
  material já existente no gerador é aplicada depois desses perfis.
- Lâminas normais de cavaleiro, perfis estreitos, folhas largas, monólitos,
  presas, terraços, geodos, formas assimétricas e estruturas de catedral.
- Os cabos mantêm seção fina de 1,25 × 1 unidade antes da escala por material.
- Guardas com barras, blocos, asas, luas, raios, prismas, coroas e torii.
- Cortes e curvas rasterizados em células de meia unidade; faces ortogonais,
  sem bisel suave, cilindros ou arredondamento.
- Vazados preservam pontes sólidas. A união de todos os materiais da lâmina
  continua conectada. Os recortes são aberturas reais na geometria.
- A âncora da mão usa a mesma referência vanilla validada para as katanas,
  abaixo da guarda e independente do comprimento total do cabo.

## Texturas e efeitos

Pixels nítidos, tons controlados, gume contrastante, têmpera e inscrições
discretas. O aço damasco usa faixas quadradas; o bismuto tem blocos iridescentes;
a vaporita distingue os lados frio e quente.

As 13 aparências de gemas/cristais usam corpo opaco e uma partição geométrica
separada para o fio levemente translúcido, com alpha 228/255 e material
translúcido real. A transparência não é aplicada ao corpo inteiro da lâmina,
às guardas ou aos cabos. As partições compartilham a grade sem lacunas ou
sobreposição de células. Uma partição pode ter ilhas; o conjunto da lâmina é
contínuo e conectado.

Os 27 materiais tratados como mágicos usam oito quadros de textura, quatro
ticks por quadro, sem interpolação: inscrições pulsantes e reflexos estreitos
em movimento. As superfícies preservam uma base legível. Os mapas LabPBR `_n`
e `_s` acompanham as dimensões e a cadência do atlas principal; a emissão é
separada do alpha de opacidade. O brilho com shaders depende da configuração
de materiais LabPBR, como no ambiente de teste Complementary do projeto.

## Gerar e conferir

Executar na raiz do projeto, com o Python e o JDK configurados:

```powershell
python tools/generate_weapons.py --kinds greatsword
python tools/validate_greatswords.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusGreatsword
```

O validador específico confere 56 geometrias distintas, continuidade das
lâminas, faces quadradas, 224 âncoras de mão/câmera, opacidade dos núcleos,
translucidez exclusiva do fio, animações e mapas de emissão. A comparação por
hash das outras armas é realizada quando o snapshot anterior estiver presente.

O estudo no cliente usa a espada de ferro vanilla e 12 materiais nas duas mãos,
em primeira e terceira pessoa, mais quatro materiais em duas câmeras à noite.
As capturas ajudam a conferir pegada, escala, recortes, translucidez e shaders.
