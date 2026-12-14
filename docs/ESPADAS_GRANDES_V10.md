# Espadas grandes V10 — pontas, cabos e guardas

Revisão baseada na captura anotada do usuário: alongar e centralizar a ponta
das espadas muito grandes; dar identidade própria aos cabos e guardas; em
algumas armas, avançar a ornamentação da guarda sobre a base da lâmina.

## Pontas

Os 27 perfis com lâmina-base de pelo menos 50 unidades recebem uma ponta mais
longa. O trecho final começa em aproximadamente 82% da lâmina anterior; o novo
ápice fica próximo do eixo central, com meia célula de ajuste para terminar
em um único bloco na grade, sem uma tampa larga ou ponta deslocada.

A largura das fileiras só diminui em direção ao ápice. A lâmina abaixo desse
trecho, os recortes existentes e os 29 perfis menores mantêm suas células
anteriores. A extensão do ápice é de pelo menos duas unidades e acompanha a
largura nas versões mais largas. Tudo continua com faces e degraus quadrados.

## Cabos e guardas

`tools/greatsword_hilts_v10.py` define 56 combinações explícitas por material:
tema, família de guarda, abertura, altura, terminais, pomo, revestimento do
cabo e ornamentação sobre a lâmina. As 56 guardas e os 56 conjuntos de cabo e
guarda têm geometrias diferentes mesmo depois de remover a escala por minério
e a posição vertical do cabo.

Os cabos continuam finos, com seção de 1,1–1,25 por 0,9–1 unidade antes da
escala do material. Trançados, faixas duplas, costuras, trilhos, escamas,
constelações e inscrições são pintados em pixels. Os pequenos anéis e os
pomos ficam na parte inferior, longe da área em que a mão fecha. A referência
vanilla e o ponto de pegada continuam sendo conferidos para ambas as mãos e
câmeras.

## Detalhes avançando sobre a lâmina

São 28 materiais com enxertos curtos e conectados nos dois lados da lâmina:

- Raízes: lumínio, esperita, jade, esmeralda e cristal espiritual.
- Garras/presas: brasânio, adamantita, furorita e cristal de sangue.
- Chama e frio: ignita, glaciar e cristal glacial.
- Penas: mithril e cristal etéreo.
- Constelações: astrálio e aurorita.
- Aletas: oricalco, abissita e safira.
- Raios solares: solarita e cristal solar.
- Crescentes, fraturas e circuitos: umbrálio, umbrita, eclipsita, cristal do
  vazio, fulgurita e tempestita.
- Duas estações: vaporita.

Esses detalhes saem da estrutura da guarda e percorrem uma pequena parte da
base da lâmina. São caminhos quadrados com ramificações, prismas ou nervuras,
conectados por encaixe real. Não há ornamentos soltos perto da mão. Em jade e
esmeralda, as raízes usam tons discretos de madeira; nos demais materiais, a
ornamentação acompanha as ferragens e a paleta do minério.

A transparência leve continua restrita ao fio dos 13 materiais de gemas e
cristais. Os núcleos ficam opacos e os 27 materiais mágicos mantêm animação e
emissão LabPBR.

## Validação

```powershell
python tools/generate_weapons.py --kinds greatsword
python tools/validate_greatswords.py
python tools/validate_greatsword_details.py
python tools/validate_weapons.py
python tools/validate_voxel_weapons.py
.\gradlew.bat --offline build runWeaponGallery -PfocusGreatsword
```

O teste visual usa 15 materiais e a espada vanilla, nas duas mãos e nas duas
câmeras; seis aproximações de pontas em expositores verticais; e quatro
materiais mágicos/cristalinos em duas câmeras à noite. São 78 capturas.

A conferência de montagem verifica contato entre as peças reais, incluindo
ornamentos, pomos e engastes. Comparações históricas de células e hashes são
executadas quando os snapshots anteriores estão disponíveis. As prévias de
detalhe renderizam a geometria e os atlas reais; não simulam o bloom do shader.
