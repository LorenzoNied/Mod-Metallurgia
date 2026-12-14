# Escudos fantasy V37

São 56 escudos originais, um por minério, com geometria própria. Os materiais diferenciam contorno, proporções, brasão em relevo, moldura, reforços e ornamentos. As famílias incluem broquéis, escudos de cavaleiro, escudos altos de cerco, folhas élficas, escudos prismáticos, lanternas e brasões dracônicos.

## Construção e aparência

As placas e os detalhes são extrusões de contornos rasterizados, com faces ortogonais, bordas quadradas e pixels nítidos. Cada escudo possui uma placa principal conectada, moldura de metal, painel rebaixado, friso, brasão e selo inferior. As guarnições externas variam entre penas, raízes, presas, chamas, aletas, cristais, coroas, ameias e órbitas. A forma principal continua legível por trás da ornamentação.

Os materiais comuns usam contraste de metal, madeira e couro. Prata, ferro, titânio, chumbo e tungstênio têm acabamentos próprios; os especiais conservam as identidades de armas anteriores, como o astrálio azul, o brasânio incandescente, o cristal de sangue e o marfim dourado do cristal etéreo.

São mantidos um texel por unidade física, tons discretos, mapas normais e especulares LabPBR. Materiais mágicos têm oito quadros, sem interpolação, com duração de oito ticks por quadro e inscrições autoiluminadas. As aplicações de cristal têm transparência leve (alpha 228), apoiadas numa placa sólida.

## Pegada e bloqueio iguais ao vanilla

Foram lidos os modelos `shield`, `shield_blocking` e a definição do item do Minecraft 26.3, além da geometria nativa de `ShieldModel`. A alça fica no mesmo ponto da alça vanilla: centro local nativo `(0,0,2)`, convertido pelo espelhamento nativo `(1,-1,-1)` e pelo centro do modelo comum para `(8,8,6)`.

O verso usa uma alça vertical fina, com espaço para a mão e suportes ligados à placa. Os quatro contextos de mão (primeira/terceira pessoa, direita/esquerda) reutilizam exatamente os valores vanilla, tanto em repouso quanto bloqueando. A transformação de coordenadas do renderizador especial nativo já está incorporada à geometria; ela não é aplicada uma segunda vez na definição do item.

Cada material agora alterna `shield` / `shield_blocking` por `minecraft:using_item`. O datagen Java mantém essa mesma seleção ao regenerar os recursos. O bloqueio continua usando os componentes e a lógica de escudo já existentes, sem novos mixins de cliente ou alterações de combate.

## Conferência

`tools/validate_shields_v37.py` confere 56 geometrias distintas, 112 modelos de estado, 2.688 correspondências de posição/orientação com o escudo nativo, painéis conectados, mapas PBR, quadros mágicos, cristais e integridade das outras famílias. `tools/validate_weapons.py` também confere os recursos do arsenal completo, incluindo agora os mapas PBR dos escudos.

As prévias são renderizações dos modelos JSON e atlas reais, sem imagem de conceito, Mixar ou captura do jogo. O JAR é compilado e comparado com os arquivos do projeto. Lorenzo realiza o teste dentro do Minecraft, conforme solicitado; cliente e GameTests não são abertos nesta etapa.

## Arquivos

- `tools/shield_v37.py`: contornos, relevos, alças, pintura e seleção de estados.
- `tools/shield_v37_native.json`: poses vanilla consultadas.
- `tools/generate_weapons.py`: integração dos modelos, atlas e estado de bloqueio.
- `src/main/java/com/metallurgia/datagen/ModWeaponModels.java`: seleção persistente no datagen.
- `tools/validate_shields_v37.py`: verificações de recursos e pegada.
- `work/shield_v37`: registros, comparação com os recursos nativos e prévias.

Os arcos V36 e as demais armas permanecem preservados.
