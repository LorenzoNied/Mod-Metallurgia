# Arcos fantasy V29

> Revisado em `ARCOS_V30.md`: cordas retas em repouso, flecha no centro e
> novos detalhes por material. Este documento registra a versão anterior.

56 materiais com perfis próprios, em três classes: normal (18–22 unidades de
modelo), médio (24–30) e grande (31–34), próximo à altura do player quando
segurado em terceira pessoa. Os tamanhos usam dimensões físicas explícitas;
não são reduzidos para caber em limites de cubos vanilla.

Há modelos tradicionais de dois braços e modelos de quatro braços em X,
com braços distribuídos no plano vertical e em profundidade. As quatro cordas
convergem no mesmo encaixe de flecha. A vista frontal evidencia o X; a vista
em três quartos mostra a curvatura e a profundidade dos braços.

## Estilo e materiais

Faces ortogonais, contornos em degraus, cabos finos retangulares e pixels na
densidade física do arsenal. Os materiais variam recurve, largura, curvatura,
proteções, janelas, rebites, anéis, presas, raízes, barbatanas, asas e prismas.
Detalhes acompanham os braços durante a puxada. As aberturas são geométricas.

Os 27 materiais mágicos usam oito quadros e mapas LabPBR. O intervalo de
animação respeita ANIMATION_TICKS do gerador existente, atualmente 8 ticks.
Os 13 materiais de gema/cristal têm pontas com alpha 228/255; estruturas e
cabos permanecem opacos. A emissão de superfície não ilumina blocos vizinhos.

## Pegada e animação

A origem (8,8,8) está no cabo. A terceira pessoa compensa a transformação
real de ItemInHandLayer, usando a palma do braço adulto e a orientação do
arco vanilla. Em primeira pessoa, o ponto de pegada corresponde ao centro do
revestimento do sprite vanilla (6,10,8), com orientação convertida do sprite
diagonal para o modelo. A pose é constante entre todos os estágios, de modo
que a puxada não arrasta o cabo para fora da mão.

O arco tem repouso e oito modelos de puxada. As pontas recuam e se aproximam,
os braços flexionam, as cordas permanecem conectadas e o encaixe da flecha
recua. A flecha acompanha a corda, com haste, ponta e penas. A prateleira fica
ao lado do cabo e a corda permanece afastada da palma.

São usados os seletores minecraft:using_item e metallurgia:bow_draw existentes.
O progresso continua ligado ao tempo real de uso e à velocidade por material
de ForgedBows. Ao soltar, o seletor volta ao repouso e a lógica existente de
tiro, munição e disparo mágico permanece responsável pelos projéteis.
Não foram alteradas classes Java nem adicionadas dependências.

## Referências e prévias

- [Aaron May — Fantasy Weapon Designs](https://xodiac.artstation.com/projects/RY5n2m)
- [Minerva Navarro — Fantasy yumi bow](https://nervats.artstation.com/projects/ZaDD0m)
- Modelos, transformações e pixels do arco padrão do Minecraft 26.3 no cache
  local do projeto, incluindo sua árvore de modelos durante o uso.

Conceito feito com imagegen integrado; prompt em arcos-v29-prompt.txt.
Os modelos finais são feitos no gerador nativo do projeto. Mixar não foi usado.
Nenhum modelo ou textura de referência foi incorporado ao mod.
Prévias reais: seis exemplos, puxada completa, todos os materiais, frente dos
arcos em X, comparação de tamanhos e GIF da puxada. São renders dos arquivos
exportados, sem abrir o cliente. O enquadramento individual varia; a prancha
de escala comum mantém a mesma câmera para comparar as três classes.

## Verificar

```powershell
python tools/generate_weapons.py --kinds bow
python tools/validate_bows.py
python work/bow_v29/check_assembly.py
python tools/validate_weapons.py
python work/bow_v29/render.py
python work/bow_v29/scale.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

São conferidos 504 modelos de repouso/puxada, pegadas e eixos das flechas nas
duas mãos/câmeras, curvas diferentes por material, classes de tamanho, efeitos,
UVs, conexão física exata em 3D e preservação das outras armas, incluindo a
pegada V28 da lâmina dupla. O JAR é comparado com os recursos e classes atuais.

Teste no jogo: manual pelo usuário, conforme solicitado. Não foram executados
cliente, galeria ou GameTests. Conferir equipar, puxar, manter puxado e soltar;
testar as duas mãos, primeira/terceira pessoa e ao menos um arco de cada
tamanho, um tradicional e um em X, com o shader utilizado pelo usuário.
