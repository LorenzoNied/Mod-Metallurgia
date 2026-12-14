# Lanças de cavaleiro V27 e pegada central da lâmina dupla

56 lanças com comprimento, volume, contorno, recortes, proteção da mão e
contrapeso próprios por material. As pontas dianteiras medem 51–98 unidades;
as guardas ficam à frente da mão, em y≈18, e a pegada fica em (8,8,8).

## Direção visual

As lanças seguem a prévia de conceito: haste dianteira longa, larga na base e
progressivamente afunilada; proteção da mão em forma de copa quadrada; cabo
fino atrás da guarda e contrapeso ornamentado. O corpo tem seis níveis de
profundidade, de até 8 unidades na base, formando volume nos quatro lados.
Biséis de 0,45 e fios de corte de 0,18 unidades. Contornos em degraus, faces
ortogonais e texturas de pixels na densidade física existente do mod.

Metais comuns recebem ferragens, rebites e janelas estruturais. Materiais
mágicos recebem raízes, presas, asas, raios e órbitas abertas. Cristais recebem
prismas e engastes. Cabos, guarnições e contrapesos variam por material.
São 27 materiais mágicos animados, com oito quadros de quatro ticks e mapas
LabPBR; 13 materiais de gema/cristal têm fios com alpha 228/255. A parte
estrutural permanece opaca. Emissão da superfície não ilumina blocos vizinhos.

## Correção da lâmina dupla — V26.1

A origem física dos modelos passou para o centro do cabo entre as lâminas.
As translações das duas mãos nas duas câmeras são zero: a arma gira em torno
da pegada, sem herdar o deslocamento da espada vanilla. As 80 variantes e fases
de cristal receberam a correção. A geometria relativa ao cabo e os 249 arquivos
de textura foram comparados ao JAR V26 e permanecem iguais.

O alinhamento anterior comparava com um ponto da espada vanilla; a nova
verificação exige que o centro do cabo coincida com a origem de ItemTransform.
O teste quantitativo não substitui a conferência visual das animações no jogo.

## Referências e autoria

- [Eric Gregory — Jousting Lance](https://ericgomesgregory.artstation.com/projects/Z4D81)
- [Tanner Myers — Crystal Lance](https://tomyersart.artstation.com/projects/RneaLW)
- [Met — Vamplate of a Jousting Lance](https://www.metmuseum.org/art/collection/search/34876)

O conceito foi gerado com imagegen integrado, com prompt salvo em
lancas-v27-prompt.txt. Modelos e atlas foram feitos no gerador nativo do
projeto; Mixar não foi usado nesta etapa. Nenhum modelo ou textura das
referências foi incorporado. As prévias reais usam os JSONs e atlas exportados.
As pranchas individuais ajustam o enquadramento para leitura dos detalhes.

## Validação e reprodução

```powershell
python tools/generate_weapons.py --kinds double_blade,lance
python tools/validate_double_blades.py
python work/lance_v27/check_grip.py
python tools/validate_lances.py
python work/lance_v27/check_assembly.py
python tools/validate_weapons.py
python work/lance_v27/render.py
./gradlew.bat --offline --no-daemon --no-parallel --no-build-cache build -x sourcesJar
```

São conferidos os pares e modelos únicos, comprimento e pontas, volume,
transparência, animação, mapas PBR, área livre da mão e contato físico de todas
as peças. O pacote é comparado com os recursos e classes do projeto. As outras
famílias de armas são preservadas, incluindo os machados V25 e martelos V24.

Teste no jogo: manual pelo usuário, conforme solicitado. Não foram executados
cliente, galeria ou GameTests. Conferir a mão no centro da lâmina dupla em
primeira/terceira pessoa e nas animações de combate; na lança, conferir a mão
atrás da guarda, a postura a cavalo e os efeitos com o shader utilizado.
