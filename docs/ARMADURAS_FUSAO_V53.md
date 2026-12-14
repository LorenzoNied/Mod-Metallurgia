# Armaduras das sete fusões — V53

Sete conjuntos originais, com capacete, peitoral, calças e botas: **28 peças**. Revisão de 5 de novembro de 2026. Os materiais e itens já registrados continuam com seus IDs, componentes salvos, receitas, qualidade, defesa e poderes existentes.

| Material | Origens e cores principais | Identidade física |
| --- | --- | --- |
| Cristal Astral | Etéreo + Vazio; marfim frio e violeta | Diadema em crescente, faces de serafim, lâminas laterais e estrela peitoral |
| Cristal Anímico | Sangue + Espírito; carmesim e verde espiritual | Aba ritual larga, chifres curvos, ombreiras e tassets lamelares, inscrições em placas |
| Cristal Prismático | Solar + Glacial; dourado e azul de gelo | Coroa prismática, leques facetados nos ombros e peito em V |
| Ascendita | Resolvita + Esperita; prata e verde | Galhadas ramificadas, viseira com rosto aberto, folhas e árvore no peito |
| Valorita | Coragita + Furorita; ouro e vinho | Casco com crista, máscara projetada, presas e ombreiras agressivas |
| Cataclismita | Vaporita + Tempestita; lilás e azul | Capuz de placas inclinadas, condutores laterais e raios no peito e pernas |
| Infernita | Eclipsita + Ignita; metal escuro e vermelho | Chifres voltados, biqueira angular, aletas e costelas de brasa |

As duas cores são distribuídas em placas, ombreiras, braços, proteções das pernas e botas. As peças usam desenho próprio por conjunto, em vez da antiga cópia da malha de um material de origem. As referências de cor vêm das armaduras existentes, com maior saturação no Cristal de Sangue para a mistura continuar legível.

## Textura e montagem

- Pixels nítidos, sem reamostragem ou suavização; **um texel por unidade de modelo**. Atlas de 256×128 são espaço para ilhas UV e não aumento de densidade.
- Pintura com luz, sombra de borda, gravações e motivos diferentes; mapas normal e especular LabPBR correspondem ao mesmo atlas.
- Peitorais opacos, com volume superior e abdômen recuado. Vidro selecionado nas peças laterais dos três cristais, nunca na placa frontal do peito.
- Brilho em duas cores por conjunto, com 16 quadros e quatro ticks por quadro. Somente gemas e inscrições entram na camada emissiva compacta; o brilho funciona pelo renderer de armaduras existente. Reflexo depende do suporte/opções do shader.
- Capacetes e ornamentos fixos no osso da cabeça. Ombreiras e braceletes seguem os braços. Proteções pendentes e joelheiras acompanham cada perna.
- Cobertura de pele e envelopes para encaixe de cosméticos foram calculados para os sete modelos. As entradas dos demais materiais são preservadas.
- Nenhuma capa, cabelo ou asa cosmética é equipado automaticamente. O pedido cobre os quatro tipos de armadura de placas; outras aparências especiais ficam fora desta revisão.

## Ferramentas e regeneração

`tools/fusion_armor_v53.py` substitui a geração antiga que copiava as armaduras de origem. `tools/generate_fusion_armor.py` é o ponto de entrada compatível por nome e encaminha ao novo gerador; os argumentos agora são `--output` e `--apply`.

1. Gerar em stage: `python tools/fusion_armor_v53.py`.
2. Usar o fixture descartável em `work/armor_v53` para carregar o parser e o montador reais de `ForgedArmorRenderer`, exportando a malha nativa e conferindo UVs, ossos e poses.
3. Renderizar os 28 ícones das malhas reais e conferir as prévias. A instalação exige esses ícones; não se copiam os de outro minério.
4. Executar `python tools/validate_fusion_armor_v53.py`.
5. Instalar somente os recursos validados com `install(stage)`. A instalação da revisão está em `work/armor_v53/installed.json`; o baseline anterior e hashes de preservação ficam ao lado.
6. Compilar o mod completo e comparar o conteúdo do JAR aos recursos e classes compiladas.

Os seletores dos quatro itens recebem sete novos casos de `cast_metal`. O `ModModelProvider` atual já inclui esses materiais em sua geração; as rotas e os IDs seguem essa mesma convenção. Não são necessários novos itens ou uma migração dos inventários.

## Validação e limites

O fixture chama o parser e o baker reais do mod, testa os quatro slots em adulto/bebê e cinco poses, confere geometria finita e UVs e exporta as mesmas faces usadas nas prévias. A validação de recursos confere as 28 geometrias, cores, ilhas emissivas, quadros animados, ícones, cobertura de pele e preservação dos arquivos fora do escopo.

As imagens são prévias externas da geometria nativa e textura real, com iluminação simples, sem shader. O Mixar respondeu “iniciando ou indisponível”; não foi usado para produzir os modelos. **Nenhum cliente, servidor, mundo ou GameTest foi iniciado.**

Teste manual: vestir cada conjunto, misturar peças com outros materiais, girar a cabeça, caminhar, agachar e levantar os braços com arco. Conferir os dois modelos de skin, os cosméticos já possuídos e o brilho com/sem shader. O relatório de entrega registra os resultados efetivamente executados.
