# Adagas V13 — identidade própria em cada minério

Revisão exclusiva da família `dagger` nos 56 materiais. As receitas seguem
as regras aprovadas nas katanas, espadas e rapieiras: geometria quadrada,
texturas pixeladas, cabos finos, ponto da mão baseado na espada vanilla,
detalhes de fantasia e identidade de construção por material.

## Referências e prévias

- [Daniel Carter — Worn Fantasy Dagger](https://dannycarter.artstation.com/projects/K2QYB):
  referência de construção de um objeto fantasy e tratamento do metal usado.
- [Banzz — Crystal Daggers](https://www.deviantart.com/banzz/art/Crystal-Daggers-886356096):
  pesquisa visual de contraste entre cristais coloridos, guarnições e cabos.
- [Cleveland Museum of Art — Parrying Dagger](https://www.clevelandart.org/art/1916.1891):
  relação entre lâmina, quillons e anel lateral.
- [Walters Art Museum — Parrying Dagger](https://art.thewalters.org/object/51.517/):
  ornamentação vazada e guarda como parte expressiva da adaga.

Foram geradas duas pranchas de seis conceitos com a ferramenta image_gen.
A primeira aborda ferro, cobre, prata, mithril, brasanium e astrálio; a
segunda, ametista, cristais glacial, do vazio, solar, espiritual e esperita.
As imagens são conceitos. As pranchas identificadas como modelos reais
renderizam a geometria e as texturas efetivamente exportadas para o mod.
As referências orientam estilos; texturas e modelos externos não são
incluídos no projeto.

## Proporção e diferenciação

`tools/dagger_v13.py` define 56 receitas explícitas com comprimento de lâmina,
cabo, largura, contorno, vazados, família de guarda, extensão, altura,
terminação, pomo, revestimento, ornamento na raiz e deslocamento da ponta.

As lâminas têm aproximadamente 16,75 a 19,75 unidades de modelo após a escala
de comprimento por minério. O gerador compensa essa escala na receita da
lâmina para evitar que os materiais lendários virem outra espada longa.
A referência diagonal da lâmina de ferro vanilla ocupa aproximadamente
14 a 15 unidades ao longo do eixo; a comparação visual final usa os dois
itens na mesma escala física, com as pegadas alinhadas. A grade de meio
pixel pode arredondar levemente a medida de cada silhueta.

Há pontas de lança, folhas, lancetas, perfis de falcão, presas, recortes de
geodo, terraços, ganchos discretos, ondas, raios e lâminas rituais. Cada
receita combina um contorno com proporções, ponta e detalhes próprios.
O validador verifica 56 silhuetas de lâmina e 56 geometrias de guarda
distintas, além da conectividade das peças.

Guardas compactas usam travessas, luas, raízes, plumas, garras, prismas,
órbitas e portais. Alguns materiais têm aros laterais em profundidade.
Ornamentos de raiz avançam somente um pequeno trecho sobre o ricasso.
Todos os metais, cristais e engastes permanecem conectados à montagem.
Os vazados são aberturas reais na malha, com pontes sólidas entre canais;
os símbolos angulares são abstratos, sem afirmar leitura de escrita real.

## Pegada e textura

Cabos-base de 7,25 a 9 unidades, retangulares, finos, com a mão 2,75 unidades
abaixo da guarda. Os revestimentos usam faixas, costuras, diagonais,
losangos, nervuras, padrões vegetais e motivos associados ao minério.
O pomo e as guarnições inferiores ficam fora da região da palma.

O encaixe mantém os mesmos pontos de referência da espada vanilla nas
duas mãos e câmeras. A cavidade é conferida em três dimensões. O cliente
de teste usa Steve com braço largo e inclui verificações com peitoral.

Geometria em degraus quadrados, sem cilindros ou biséis suaves. Texturas
com aproximadamente um texel por unidade, amostragem pixelada, contraste
moderado e detalhes colocados deliberadamente. A resolução do atlas maior
organiza as faces; não transforma a textura em pintura suavizada.

As 13 aparências de gemas e cristais usam núcleo e cabo opacos; somente
o fio tem alpha 228/255 e material translúcido. Os 27 materiais mágicos
usam oito quadros a quatro ticks por quadro, sem interpolação, emissão
nas faces e mapas LabPBR. O alpha da textura base controla transparência;
o alpha do mapa `_s` controla emissão e não usa 255 para brilho ativo.

## Verificação e reprodução

```powershell
python tools/generate_weapons.py --kinds dagger
python tools/validate_daggers.py
python work/dagger_v13/check_assembly.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusDagger -x sourcesJar
```

O estudo de cliente contempla espada vanilla e 15 materiais nas duas mãos
e câmeras, 12 montagens vistas de perto, 16 vistas com armadura, quatro
comparações físicas com vanilla e oito capturas noturnas. As outras
famílias são preservadas por comparação de 12.861 arquivos de modelos e
texturas com o snapshot anterior à alteração.

O ponto da mão também é exportado em `metallurgia:grip_anchor` nos modelos
das adagas para alinhar as comparações sem estimar posição pela lâmina.
O estudo visual roda na instância isolada de desenvolvimento com Iris,
Sodium e Complementary; não muda a instalação normal ou a conta do jogador.
