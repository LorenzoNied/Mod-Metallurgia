# Correção das capas, escudos e tridentes — V61

## Capas das sete fusões

As camadas de tecido tingível, bordados opacos e luzes usavam limites traseiros calculados separadamente. Isso colocava o bordado dentro do tecido, escondendo a face decorada quando a capa estava equipada. Os três passes agora usam a mesma referência da malha completa.

A fixação superior passa a considerar a parte contínua do peitoral, sem tomar a ponta das asas ou dos ombros como ponto de apoio. A faixa superior do tecido permanece presa às costas. A inclinação suave começa abaixo dessa faixa e as articulações mantêm o movimento da barra.

As alterações de caimento são específicas dos mantos das sete fusões. O solver legado continua disponível para as demais capas. Texturas, tingimentos, quadros de animação, reflexos e receitas são preservados.

## Escudos em primeira pessoa

Os escudos dos 63 materiais têm tamanho e enquadramento próprios para primeira pessoa, independentes da escala épica usada no mundo. Em repouso ficam no canto inferior, abaixo da linha de mira. No bloqueio ficam mais elevados, preservando a parte superior da visão.

O enquadramento considera os limites completos de cada modelo, incluindo chifres, raízes e relevos. As duas mãos usam a mesma regra espelhada. Terceira pessoa, inventário, modelos no chão e exposição conservam suas poses anteriores.

## Tridente preparado para arremesso

Cada um dos 63 tridentes recebe o estado `trident_throwing`, selecionado pela propriedade nativa `minecraft:using_item`. A mão permanece no mesmo ponto do cabo. A orientação em terceira pessoa acompanha `THROW_TRIDENT`; a de primeira pessoa segue a apresentação do tridente do Minecraft.

A aparência em repouso, o ciclo visual de cristais e o modelo do projétil lançado continuam nos recursos existentes. Não há alteração de dano, velocidade, alcance, retorno ou colisão do tridente.

## Geração e verificações

`tools/equipment_fit_v61.py` atualiza somente posições das capas, poses dos escudos e estado de uso do tridente a partir da V60. `tools/equipment_pose_v61.py` também integra as regras ao gerador geral, evitando regressão em uma geração futura. O gerador de capas conserva a nova faixa superior presa.

```powershell
python tools/equipment_fit_v61.py
python tools/validate_equipment_fit_v61.py
python tools/equipment_fit_v61.py --install
python tools/validate_equipment_fit_v61.py --installed
```

Os testes nativos usam o leitor, as transformações de item, os modelos de braço, o construtor de armadura e o solver reais. São comparadas as posições das três camadas da capa, a faixa superior presa, o bordado voltado para fora, a direção do tridente ao mirar e o enquadramento dos escudos para as duas mãos. As receitas e o tingimento das capas também são exercitados no JAR final.

Esses testes não abrem cliente, servidor ou mundo. A consulta ao inventário cosmético de um mundo ao vivo é desativada somente na cópia descartável de teste. Nenhuma adaptação de teste é incluída no mod entregue. A prévia de câmera é uma projeção de verificação, não uma captura no jogo; a confirmação visual com o FOV e os shaders do jogador fica para o teste manual.
