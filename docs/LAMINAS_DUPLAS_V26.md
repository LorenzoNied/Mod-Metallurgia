# Lâminas duplas fantasy — V26

> Atualização V26.1: a origem passou para o centro do cabo e as translações
> das mãos foram zeradas. Ver `LANCAS_CAVALEIRO_V27.md` para a correção de
> pegada que substitui o alinhamento anterior por comparação com a espada.

56 materiais, cada um com duas lâminas opostas e cabo central livre. As duas
pontas têm comprimentos e perfis próprios: folhas, agulhas, cutelos, presas,
ondas, raios, geodos e lâminas de serafim. As guardas e os engastes variam
conforme o material. A família usa os itens e seletores double_blade existentes.

## Construção e estilo

- Cabo central de 16–28 unidades, largura de base 1,2 e profundidade 1.
  Pegada no centro, alinhada matematicamente à palma da espada vanilla nas
  duas mãos e nas duas câmeras. Guardas ficam nas extremidades, fora da palma.
- Lâminas de 23–50 unidades, com largura própria e comprimentos assimétricos.
  Pontas dos cutelos largos terminam em um afunilamento deliberado.
- Núcleo de 0,85 ou 1,05, bisel de 0,45 e fio de corte de 0,18 unidades.
  Os recortes são vazios geométricos: janelas, glifos, olhos e estrelas.
- Faces ortogonais, diagonais em degraus, pixels na escala física existente,
  detalhes geométricos de raízes, nervuras, asas, presas, prismas e órbitas.
  Ferragens finas, rebites e engastes; sem cabos cilíndricos ou bordas lisas.
- 27 materiais mágicos com 8 quadros de 4 ticks, sem interpolação, mapas
  LabPBR e inscrições emissivas. Os 13 materiais de gema/cristal têm alpha
  228/255 somente nos fios; corpo e bisel permanecem opacos.
  Emissão de superfície não equivale a iluminar blocos próximos.

## Referências e prévias

Referências de composição e ornamentação:

- [Simon Edwards — Silverlight Twinblade](https://simonjedwards3d.artstation.com/projects/eReAzY)
- [Stephanie Heubel — Weapon Concept Art](https://komachisama.artstation.com/projects/6Lwqe5)

O conceito foi gerado com imagegen integrado. Os modelos e atlas finais foram
construídos no gerador nativo do projeto; nenhuma imagem de referência foi
incorporada às texturas. Mixar não foi usado nesta etapa.

Prévias reais renderizam os JSONs e os atlas exportados: seis exemplares,
guardas ampliadas, verso, todos os 56 materiais e animação de quatro materiais.
As imagens individuais são enquadradas para mostrar os detalhes; não são uma
comparação em escala comum. O prompt está em laminas-duplas-v26-prompt.txt.

## Gerar e validar

```powershell
python tools/generate_weapons.py --kinds double_blade
python tools/validate_double_blades.py
python work/double_blade_v26/check_assembly.py
python tools/validate_weapons.py
python work/double_blade_v26/render.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

Validação específica: 56 pares únicos, 112 lâminas conectadas, 148 aberturas,
faces quadradas, fios finos, transparência, quadros, emissividade, 224 âncoras
de mão e preservação dos arquivos das outras armas. A validação de montagem
confere contato físico entre todos os componentes de cada arma.

Os machados V25, martelos V24, tridentes V23 e demais famílias foram preservados.
As referências obsoletas de registro removidas anteriormente continuam ausentes.
O pacote é conferido contra os modelos, texturas e classes compiladas do projeto.

Teste no jogo: manual pelo usuário, conforme solicitado. Não foram executados
galeria, cliente ou GameTests nesta etapa; shaders e a posição visual durante
animações de combate ainda devem ser conferidos no jogo.

No teste, comparar Ferro, Chumbo, Brasânio, Astrálio, Cristal Glacial e Cristal
Etéreo; observar as duas extremidades, a palma no centro, o braço perto das
guardas, os furos e os efeitos com o shader utilizado pelo usuário.
