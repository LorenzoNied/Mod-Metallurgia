# Sete mantos épicos de fusão — V60

Sete capas cosméticas completas, feitas para combinar com as armaduras V56/V57 e os escudos V59. São mantos longos, próximos aos pés, com tecido em dobras, barras próprias, bordados em relevo discreto e fechos com gemas.

| Material | Capa | Identidade |
|---|---|---|
| Cristal Astral | Manto do Firmamento | Azul profundo, relicário estrelado prateado, penas lilás, constelações e barra afilada. |
| Cristal Anímico | Haori do Oni Anímico | Vinho, grande oni dourado com olhos de jade, chifres, talismãs e barra ritual. |
| Cristal Prismático | Véu da Aurora Prismática | Azul frio, bordado dourado facetado, diamantes de luz e barra em pontas prismáticas. |
| Ascendita | Manto da Árvore Ancestral | Tronco prateado, folhas verdes, coração mágico e raízes ramificadas na barra. |
| Valorita | Manto do Leão Soberano | Carmesim, leão coroado, gola dourada e barra com recortes de estandarte. |
| Cataclismita | Manto do Olho da Tempestade | Azul noturno, anéis lilás e aço, relâmpago central e condutores laterais. |
| Infernita | Manto do Arquidemônio | Vinho escuro, brasão demoníaco em carvão e cobre, olhos de brasa, chifres e barra bifurcada. |

## Equipar e fabricar

Equipe o item no **slot cosmético de capa** do inventário. A capa é independente da armadura. O craft segue o padrão atual das capas na mesa de trabalho 3×3:

```text
L M L
C A C
L F L
```

`L`: lã branca; `M`: um lingote da fusão; `C`: couro; `A`: fragmento de ametista; `F`: fecho fundido de qualquer metal, com a forma `clasp`. As misturas e a fundição dos sete materiais continuam nas receitas anteriores.

As capas aceitam os 16 corantes com mistura de cores nativa. O tingimento modifica somente o tecido; metais, bordados, gemas e luzes mantêm as cores próprias. Nome personalizado e outros componentes são preservados. A tag de lavagem no caldeirão inclui as sete capas.

## Construção e efeitos

- Pixels nítidos, sem blur, com UVs na densidade física de um texel por unidade.
- Cada tecido tem silhueta própria e malha conectada, com reforço nos ombros e fechos reais.
- O ajuste sobre a armadura e as articulações reutilizam o sistema existente de capas. O ponto superior acompanha o peitoral e as dobradiças conectadas movimentam a barra.
- Dezesseis quadros por capa animam pequenos detalhes mágicos, com seis ticks por quadro; o tecido principal não pisca.
- Mapas de normal e especular acompanham a superfície: tecido com baixa reflexão, metais e gemas com reflexos seletivos. O efeito com shaders depende do pacote e da configuração do jogador.
- A revisão não altera dano, defesa, alcance, armaduras, armas ou suas receitas.

## Reprodução

`tools/fusion_capes_v60.py` gera e instala o lote. `tools/fusion_cape_items_v60.py` mantém receitas, idiomas e lavagem. A base anterior e os hashes de preservação desta revisão ficam em `work/capes_v60`.

```powershell
python tools/fusion_capes_v60.py
python tools/validate_fusion_capes_v60.py
python tools/fusion_capes_v60.py --install
python tools/validate_fusion_capes_v60.py --installed
```

## Validação e prévias

O leitor e o construtor reais do mod conferem sete capas, personagens adulto e pequeno, detalhes emissivos e 84 poses: repouso, marcha, agachamento, voo e uso sobre a armadura do material. Os testes de fabricação usam o padrão real e o ingrediente de componentes do Fabric, com rejeição de fecho ausente ou de outra forma. Também são verificadas as 112 combinações de corante.

Os testes nativos rodam fora do jogo, sem mundo ou servidor. A cópia descartável de teste desativa somente consultas ao inventário cosmético de um mundo ao vivo e aplica os acessos à classe `Ingredient` declarados pelo próprio Fabric Recipe API. Essas adaptações não entram no JAR entregue. Caimento, articulações, geometria, craft e tingimento usam seus métodos reais.

As imagens usam modelos exportados pelo construtor nativo, com as texturas reais e a cor padrão do tecido. São prévias externas sem shaders; não são capturas no jogo ou renders do Mixar. O GIF mostra os 16 quadros emissivos reais. A conferência visual com seu personagem e seus shaders fica para o teste manual no jogo.
