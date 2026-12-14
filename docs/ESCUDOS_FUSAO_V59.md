# Escudos colossais de fusão — V59

Os sete escudos receberam corpos originais, maiores que os anteriores, com bordas espessas, campos rebaixados e figuras em alto relevo. O desenho e a construção variam por material; a identidade não depende apenas da paleta.

| Material | Escudo | Construção e detalhes |
|---|---|---|
| Cristal Astral | Relicário do Firmamento | Relicário de quatro pontas, coração facetado, quatro penas blindadas de cada lado e selos de constelação. Prata fria e lavanda. |
| Cristal Anímico | Bastião do Oni Dourado | Máscara oni dourada volumétrica, presas, olhos de jade, grandes chifres curvos e cinco lâminas rituais inferiores. Fundo vinho. |
| Cristal Prismático | Catedral Prismática | Seis agulhas de cristal, contrafortes dourados, lente central alongada, lâminas laterais e quilha inferior. |
| Ascendita | Égide da Árvore Ancestral | Tronco e raízes em relevo, oito folhas largas, nervuras prateadas e sementes luminosas sobre uma placa de formato vegetal. |
| Valorita | Muralha do Leão Soberano | Corpo de torre com ameias, grande rosto de leão, juba carmesim, focinho, presas e coroa dourada. |
| Cataclismita | Reator do Cataclismo | Corpo octogonal, três aros escalonados, oito nós luminosos, núcleo profundo e condutores de relâmpago bifurcados. |
| Infernita | Couraça do Arquidemônio | Crânio demoníaco, dois chifres grandes e curvos afinando até a ponta, maçãs do rosto em cobre, presas, olhos mágicos e seis lâminas laterais. |

## Estilo e efeitos

- Texturas em pixels nítidos, com densidade física de um texel por unidade do modelo. Atlas de 128 ou 256 pixels acomodam as faces sem diminuir a escala dos pixels.
- Cada escudo tem oito quadros distintos de animação. A pulsação fica nos detalhes mágicos; a placa principal mantém sua leitura.
- Facetas dos três cristais têm transparência discreta, com alpha 228. A estrutura de proteção continua sólida e fechada.
- Mapas de normal e especular LabPBR acompanham os atlas e suas animações. Reflexo e bloom dependem do shader e da configuração do jogador. Emissão da superfície não adiciona iluminação dinâmica ao mundo.
- Os relevos são geometria real: as máscaras, gemas, folhas e aros avançam sobre a placa. Os chifres têm seção quadrada e redução gradual de espessura.

## Pegada, bloqueio e fabricação

O centro da empunhadura fica em `[8, 8, 6]`. A alça traseira e seus suportes deixam espaço para a mão. As quatro transformações de mão, em repouso e bloqueio, são iguais às da V58; a comparação nativa das 56 poses teve deslocamento zero. A pose no chão foi centralizada e elevada para não enterrar a borda inferior.

A seleção do material e o bloqueio continuam no sistema existente de escudos. Os sete materiais continuam liberados para fabricação. As receitas de mistura, a forja, as armaduras e as demais armas da V58 foram preservadas.

## Arquivos e reprodução

Implementação: `tools/fusion_shields_v59.py`, integrada ao gerador de armas. O lote isolado atualiza somente os sete escudos, seus estados, atlas e limites de galeria.

```powershell
python tools/generate_fusion_shields_v59.py
python tools/validate_fusion_shields_v59.py
python tools/generate_fusion_shields_v59.py --install
python tools/validate_fusion_shields_v59.py --installed
```

A validação usa a cópia anterior em `work/shields_v59/before` e os hashes de preservação preparados para esta revisão. A geração produz 70 arquivos, dos quais 69 são recursos do mod; o restante é o inventário de arte.

## Verificação e prévias

Foram conferidos contornos distintos, corpo conectado, UVs, faces, animações, transparência, espaço traseiro e preservação das outras aparências. O leitor de malhas e os codecs reais do Minecraft também carregaram os recursos do JAR final: 14 modelos, 85.504 faces e sete seletores, além dos 12 pais de fases dos cristais.

As prévias mostram a geometria e as texturas reais exportadas, incluindo frente, perfil, traseira e comparação na mesma escala. Foram renderizadas fora do jogo, sem Mixar e sem shaders. O GIF mostra os oito quadros reais dos atlas.

O pacote inclui a compilação do mod e os relatórios de validação. A conferência visual dentro do jogo fica com o jogador: primeira e terceira pessoa, mão principal/secundária, repouso/bloqueio e reflexos com seu shader.
