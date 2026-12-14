# Armaduras de fusão — V56

Revisão visual dos sete conjuntos a partir das capturas do usuário. Continua o estilo Minecraft: pixels nítidos, volumes com seção quadrada, placas e detalhes distintos por minério, sem mudar receitas, atributos ou os IDs salvos nos itens.

## Mudanças por conjunto

| Conjunto | Revisão |
|---|---|
| Cristal Astral | O arco fechado e os pequenos adornos que se cruzavam no capacete foram removidos. Seis penas grandes, afiladas e simétricas saem das laterais superiores, com encaixes próprios. Novas bochechas ligadas à viseira, nervuras na nuca, escudo dorsal, penas em relevo e estrela cristalina nas costas. |
| Cristal Anímico | A máscara oni, os chifres, a coroa e o leque/talismãs dorsais receberam amarelo dourado. Placas vinho e detalhes verdes continuam dominantes no corpo. As áreas douradas têm resposta de metal no especular, em vez do antigo acabamento dielétrico de marfim. |
| Cristal Prismático | Oito novas facetas laterais, quatro por perna, formam saias articuladas. Cinco espinhos mais espessos no capacete se inclinam para trás. Contrafortes, nervuras douradas, cristal e filetes animados nas costas. |
| Ascendita | Gema central alinhada na vertical. Árvore dorsal elevada, seis folhas com veios vivos, semente luminosa e amarrações de cobre. |
| Valorita | Forma e cores aprovadas preservadas. Recebeu a conferência dos pequenos detalhes animados nos quatro slots e um padrão próprio de gravação incandescente lenta. |
| Cataclismita | Gema central alinhada, mantendo as aletas baixas aprovadas na V55.1. Conjunto dorsal com bobina octogonal, ressonador, condutores e cargas animadas. |
| Infernita | Dois chifres contínuos, grandes e grossos na raiz, afinando até a ponta; filetes de brasa e colares de cinzas. Saia lateral alongada, pontas de proteção inferiores e fornalha dorsal com quatro respiros luminosos. |

## Gemas alinhadas e separação das superfícies

As gemas centrais de Astral, Ascendita e Cataclismita eram retângulos girados 45 graus; a diferença entre largura e altura fazia a joia parecer inclinada. Agora são duas pirâmides de base retangular unidas no centro, com eixo vertical real, rotação zero e pontas superior/inferior espelhadas. As molduras também seguem esse eixo. Não se usou um retângulo inclinado para imitar um cristal.

Os relevos dorsais substituem as marcações rasas anteriores e avançam para fora da couraça. Bases, guarnições e emissão têm profundidades diferentes; as sobreposições ficam no interior da ligação entre as peças, sem duas superfícies decorativas coplanares expostas. Olhos e máscara do Astral continuam livres dos grandes adornos superiores.

## Texturas e animações

Cada conjunto possui 16 quadros diferentes, seis ticks por quadro: ciclo de 4,8 segundos. As peças de cabeça, peito, pernas e pés de todos os sete conjuntos têm pequenos detalhes emissivos. O movimento aparece em filetes, inscrições, veios, gemas e respiros, sem fazer a placa inteira piscar.

| Conjunto | Movimento |
|---|---|
| Astral | Varredura diagonal de constelações e pequenos pontos de luz nas penas do capacete e no relevo dorsal. |
| Anímico | Inscrições rituais que percorrem os detalhes verdes; ouro permanece estável. |
| Prismático | Reflexos animados em faixas diagonais das facetas. |
| Ascendita | Veios que sobem lentamente e pequenos brilhos vivos. |
| Valorita | Gravações de brasa com avanço lento. |
| Cataclismita | Cargas que percorrem as linhas elétricas e a bobina. |
| Infernita | Pequenas brasas ascendentes e respiros de fornalha. |

As UVs conservam um texel por unidade; as pontas usam a malha triangular já suportada pelo renderer. Albedo, normal e especular LabPBR são gerados juntos. Mantêm-se bordas polidas, sulcos gravados e variação de rugosidade. Ouro ritual é metálico; esmaltes continuam dielétricos. Reflexos dependem do shader e de seu suporte/configuração de LabPBR.

## Arquivos e validação

- `tools/fusion_armor_v56.py`: gerador, acabamentos e sete padrões de animação.
- `tools/fusion_armor_details_v56.py`: gemas, capacetes, dourados, saias e relevos dorsais.
- `tools/validate_fusion_armor_v56.py`: geometria, UVs, PBR, quadros, peças e preservação dos demais recursos.
- `tools/generate_fusion_armor.py`: entrada atual, encaminhando para V56.

A base V55.1 e seus hashes estão em `work/armor_v56/before` e `preserved.json`. A validação usa o parser e o baker reais de `ForgedArmorRenderer`, modelos adulto/bebê, quatro slots, cinco poses, mapas de textura, ícones renderizados das peças reais e integridade do JAR. As consultas de acessórios que exigem um mundo são desativadas somente no fixture descartável. Nenhum renderer de produção foi alterado nesta revisão.

As prévias são da geometria nativa e das texturas reais, renderizadas externamente; não são capturas do jogo nem demonstrações de shader. Nenhum cliente, servidor, mundo ou GameTest é iniciado automaticamente. O teste visual no jogo fica com o usuário, incluindo movimento, agachamento, asas cosméticas e shaders.

O mapa da galeria V55.1 continua compatível: as armaduras nele são os mesmos itens com os mesmos materiais. Basta usar o JAR V56 para ver a revisão no mapa existente. Não é necessário trocar ou recriar o mundo.

## Base da entrega e edições simultâneas

Na conferência final surgiram edições simultâneas em fontes Java dos sistemas de minérios e geração de dados. Essas edições foram preservadas no projeto. O JAR desta entrega foi isolado imediatamente após sua compilação e comparado com o JAR V55.1: as 431 classes e todos os demais arquivos fora dos recursos são idênticos à base aceita. A conferência final exige que toda diferença no arquivo pertença aos 545 recursos de armadura autorizados e corresponda ao stage V56 validado. Assim, esta entrega visual usa a base V55.1; o relatório registra separadamente as edições concorrentes do diretório de trabalho, sem substituí-las ou incorporá-las parcialmente.
