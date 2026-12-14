# Arcos V47 — ornamentos RPG por material

Os 56 arcos recebem novas peças físicas próprias da identidade de cada minério,
além das guarnições já aprovadas. O corpo contínuo curvado, os oito Yumi grandes,
os arcos de quatro braços, as cordas e as poses da mão conservam a geometria anterior.

- Brasânio, adamantita, umbrito, furorita e cristal de sangue: chifres curvados
  com seção quadrada, base larga, ponta afilada, nervuras e um esporão menor.
- Cobre, esperita e esmeralda: galhadas ramificadas; lumínio e jade: folhas.
- Prata, umbrálio, eclipsita e cristal do vazio: crescentes vazados e joias.
- Astrálio, electrum e aurorita: astrolábios com espaço vazio no centro.
- Materiais nobres: coroas com pontas separadas e joias encaixadas.
- Materiais glaciais e prismáticos: estilhaços saindo de armações de metal.
- Outros materiais recebem penas, barbatanas, chamas, relâmpagos, lancetas,
  terraços, rebites ou armações de fortaleza, em dimensões e arranjos próprios.

As peças se prendem à barra por uma guarnição e ficam fora da janela central
da flecha e da mão. Todas acompanham a puxada. São modeladas uma única vez
no braço superior e espelhadas, inclusive UVs e emissão. Nos arcos em X,
a mesma fonte produz os quatro quadrantes.

Seguindo a marcação enviada por Lorenzo, duas aletas ornamentais espelhadas
saem das extremidades da empunhadura, na região do descanso da flecha. São
finas e voltadas para a parte externa do arco: presas, folhas, crescentes,
cristais ou armações, conforme o minério. O menor vão vertical até o eixo
da flecha é verificado em todos os estados. O cabo continua reto e as poses
da mão permanecem iguais às anteriores.

As texturas permanecem pixeladas, na densidade física do projeto. Os materiais
mágicos mantêm oito quadros de animação, oito ticks por quadro e mapas PBR.
As faces de vidro/cristal compatíveis preservam alpha 228. Emissão e PBR são
preservados; o brilho final depende do shader utilizado.

## Referências visuais

- [Bone Bow, Biprojit Paul](https://biprofx.artstation.com/projects/AZnNyX):
  chifres, estrutura óssea, amarrações e encaixes.
- [Fantasy Bow & Arrows, Charlotte](https://sketchfab.com/3d-models/fantasy-bow-arrows-8901933ab6e34d9db7e709516a6523fd):
  direção fantasy com cristais.
- [Moon Elves' Bow, Rittik-Designs](https://www.deviantart.com/rittik-designs/art/Moon-Elves-Bow-CLOSED-513014353):
  guarnições vazadas, curvas e joias.

As referências orientam desenhos próprios para Minecraft. Nenhum recurso dos
artistas foi importado. Trabalho feito com os geradores nativos do Metallurgia,
sem Mixar ou ImageGen.

## Reprodução e verificações

1. `python tools/generate_weapons.py --kinds bow`
2. `python plugins/weapon_textures/engine.py generate --material all --weapon bow --preset fantasy --output work/bow_v47/textures_riser`
3. `python plugins/weapon_textures/engine.py apply --manifest work/bow_v47/textures_riser/manifest.json`
4. `python tools/validate_bows_v47.py`
5. `python tools/validate_weapons.py`
6. Java 25: `gradlew.bat --offline --no-daemon --no-parallel --console=plain build -x sourcesJar`

A validação V47 usa o backup de `work/bow_v47/before` e hashes em
`work/bow_v47/preserved.json`. Confere os 504 modelos, simetria exata superior/
inferior e lateral nos quatro braços, poses nativas, integridade de toda a
geometria anterior, seleção e deslocamento rígido da munição e preservação
das demais armas e ferramentas. As prévias usam malhas e atlas reais.
O teste visual no Minecraft fica com Lorenzo; não se abre cliente ou GameTests.
