# Rapieiras V12 — guardas em volume e pegada mais baixa

Revisão da família `rapier` nos 56 materiais. O foco é aproximar os modelos
das pranchas de conceito aprovadas: copos perfurados, aros cruzados, cestos,
raízes, prismas e engastes, construídos em três dimensões. A solicitação
adicional de alongar o cabo para o braço do Steve não esconder a guarda foi
incorporada à modelagem e à conferência no cliente.

## Referências e conceitos

- [Met — Cup-Hilted Rapier](https://www.metmuseum.org/art/collection/search/27409):
  relação entre lâmina fina, proteção da mão e ornamentação da montagem.
- [Sándor Bálint Bátori — Azulae's Rapier](https://sandorbatori.artstation.com/projects/1Nzwm8?album_id=14869192):
  direção de fantasia com trepadeiras e cristal na montagem.
- [Smithsonian — Swept Hilt Spanish Rapier](https://americanhistory.si.edu/collections/object/nmah_1347385):
  referência catalográfica de guarda entrelaçada; a busca encontrou o registro,
  mas a abertura da página expirou, portanto não foi usada como fonte de
  medidas ou de detalhes não visíveis na busca.

Foram geradas duas pranchas de seis conceitos com imagegen. A segunda inclui
cabos mais compridos conforme a instrução posterior do usuário. As imagens
orientam diretamente a construção dos copos, aros e engastes. As prévias de
produção renderizam os modelos e atlas reais, com todos os contornos em
degraus quadrados e sem tubos, biséis ou suavização geométrica.

## Construção e diferenciação por material

`tools/rapier_v12.py` contém 56 receitas explícitas de comprimento de lâmina,
cabo, largura, família e raio da guarda, detalhes do ricasso, pomo,
revestimento e tema. As lâminas-base têm de 39 a 67 unidades, com largura de
1,5 a 2,75 unidades e extrusão de 0,5 ou 0,6 unidade. Esses valores precedem
a escala por minério já aplicada pelo gerador.

As guardas são estruturas em volume, com 17 famílias: entrelaçada, copo,
concha, crescente, treliça, aros, coroa, órbitas, pappenheimer, plumas, raízes,
prismas, sol, garras, tempestade, portal e duas estações. Os nomes identificam
linguagem de fantasia; não afirmam reconstrução histórica literal.

Os aros e nervuras são amostrados antes de serem convertidos à grade. Assim,
o contorno pode sugerir uma curva, mas as faces continuam ortogonais. Há aros
à frente e atrás, travessas em profundidade, ligações laterais e, em alguns
materiais, órbitas horizontais. Os copos usam camadas de tiras nativas em X/Z,
com janelas verdadeiras entre a base, os suportes e a borda. Prata, astrálio,
mithril, esperita e os cristais têm receitas próprias para seus aros,
nervuras e engastes.

Metais convencionais usam predominantemente o tom do próprio metal nos aros;
guarnições e pequenas ferragens contrastam com essa base. Materiais mágicos e
cristalinos mantêm a paleta existente, inscrições e incrustações associadas
ao minério. Os pomos e padrões do cabo são combinados por receita, sem a
afirmação de que todos os pomos isolados tenham contornos exclusivos.

## Cabo e espaço para Steve

Os cabos têm de 9 a 11,5 unidades, permanecendo finos, com seção próxima de
1,1–1,25 por 0,9–1 unidade antes da escala. A mão fica 3,25 unidades abaixo
da guarda, em vez das 2,25 usadas como referência nas espadas anteriores.
O posicionamento das duas mãos e câmeras continua ancorado na espada vanilla.

A cavidade reservada para uma mão larga é conferida em X, Y e Z. Aros que
passam à frente da mão na projeção ficam afastados em profundidade, e as
ligações centrais ficam acima ou abaixo da palma. Anéis e pomos inferiores
não engrossam a região onde a mão fecha.

O cliente de teste isolado usa o recurso nativo `wide/steve` e confirma o
modelo `WIDE` no log. Isso substitui a seleção aleatória de skins somente
durante a sessão de teste; não altera conta, skin ou instalação normal do
usuário. Há conferência adicional com peitoral de diamante nas duas mãos e
nas duas câmeras.

## Texturas e efeitos

Texturas pixeladas, tons discretos, fio quadrado e densidade aproximada de
um texel por unidade. Os 49 símbolos vazados do ricasso são aberturas reais.
As 13 aparências de gemas/cristais mantêm o núcleo opaco e somente o fio
levemente translúcido, com alpha 228/255 e material translúcido real. Os 27
materiais mágicos usam emissão LabPBR e oito quadros de animação a quatro
ticks por quadro, sem interpolação. Ferragens e cabos permanecem opacos.

## Gerar e verificar

```powershell
python tools/generate_weapons.py --kinds rapier
python tools/validate_rapiers.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusRapier
```

O estudo do cliente produz 100 capturas: espada vanilla e 15 materiais nas
duas mãos e câmeras; 12 guardas em expositores vistos de perto; quatro
materiais com peitoral de diamante nas duas mãos e câmeras; quatro materiais
mágicos/cristalinos nas duas câmeras à noite.

O validador específico confere 56 guardas e lâminas distintas, 224 âncoras,
cavidades livres, pontas, translucidez e emissão. A checagem de montagem
verifica contato entre as peças reais. Quando o snapshot estiver disponível,
12.870 arquivos de modelos e texturas das outras armas são comparados por
hash. As imagens por software mostram geometria e atlas; as capturas do
Minecraft são usadas para avaliar visibilidade da guarda e o shader.
