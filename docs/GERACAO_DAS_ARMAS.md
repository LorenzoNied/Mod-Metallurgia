# Armas fantasy — outubro de 2026

**Materiais de fusão: V58.** Consulte `ARMAS_FUSAO_V58.md` para os ornamentos
maiores, os sete cetros e escudos liberados para montagem e os sete crafts das
misturas. A V57 continua documentada em `ARMAS_FUSAO_V57.md` para as 154 aparências
novas dos sete materiais: 22 famílias com geometria própria, PBR, animação e
seleção de munição. Os materiais anteriores conservam suas revisões aprovadas.

**Construção base: V5 voxel.** Consulte `ARMAS_VOXEL_V5.md` para a construção
quadrada, os cabos finos, as foices refeitas e a validação adicional com
`python tools/validate_voxel_weapons.py`. A direção visual abaixo registra
também as revisões anteriores.

Arte original de Metallurgia: 56 materiais, 23 categorias de armas corpo a corpo/arremesso, arco, besta, flecha, escudo e cetro. São **1.531 aparências**: 27 famílias em todos os materiais e cetros nos 19 materiais lendários. Não são 1.531 novos itens de registro: os componentes existentes selecionam as aparências sem converter inventários.

## Gerar e conferir

1. `python tools/generate_weapons.py` — requer Pillow. Os perfis explícitos de cada material ficam em `PROFILES`; as paletas vêm das armaduras aprovadas. Produz modelos e atlas em `src/main/resources/assets/metallurgia/{models,textures}/item/weapons` e inventários em `art/weapons`.
2. `python tools/validate_weapons.py` — confere referências, cobertura, animações, transparência, densidade das UVs e geometria distinta por material. Não basta mudar a paleta para passar na validação.
3. `gradlew.bat runDatagen` — `ModWeaponModels` mantém a seleção de todas as aparências. Ferramentas e armaduras conservam seus sistemas anteriores.
4. `gradlew.bat build runGametest` — compilação e lógica existente.
5. `gradlew.bat runWeaponGallery` — abre o cliente real, constrói o mapa e tira capturas. O caminho do save é gravado em `work/weapon-gallery-save.txt`. A geração do mapa só roda nessa tarefa; não modifica mundos normais.

## Direção visual

Um texel por unidade física do modelo, igual à escala das armaduras. Atlas maiores acomodam mais faces; não introduzem pixels menores. Pintura com biséis, juntas escuras, faixas de couro, metais e guarnições separados. Os recortes grandes são geométricos; não usar ruído aleatório para simular detalhe. Os perfis variam folha, sabre, cutelo, presa, ondas, gume serrilhado e prismas. Metais densos ganham cabeças mais largas; a progressão de raridade aumenta as lâminas e a ornamentação sem alterar alcance ou dano.

Os cristais fantásticos têm seis famílias exclusivas:

| Material | Identidade das armas |
|---|---|
| Etéreo | Pinhões de serafim, cristal frio e engastes de marfim |
| Sangue | Mandíbulas de dragão, presas carmesins e coração rubro |
| Vazio | Gume fraturado, pontes de vidro mágico e constelação suspensa |
| Solar | Coroa octagonal aberta, raios e núcleo de luz |
| Glacial | Presas prismáticas, aletas de vidro e pontas divergentes |
| Espiritual | Guarda de portão ritual, talismãs e lâmina de samurai |

## Efeitos e limitações

Na V64, armas e escudos nos suportes usam a escala da mão em terceira pessoa, incluindo o fator nativo de tamanho do jogador. Adaptar a largura, a altura e os apoios da mobília; não diminuir o item nem alterar sua pose `fixed` para fazê-lo caber. A vitrine aumenta para conter toda a arma durante o giro. Consultar [SUPORTES_V64.md](SUPORTES_V64.md).

Na V62, os escudos forjados usam a verificação visual de escudo nativo ao bloquear: preservar `FirstPersonShieldMixin`, pois a rotação genérica de bloqueio de espada faz o modelo sair da tela. Manter o enquadramento maior no canto inferior esquerdo, avançando para perto do centro durante a defesa. As lanças de cavaleiro devem alinhar o eixo da malha à base nativa antes de `SpearAnimations`, mantendo a mão no cabo. Os geradores usam `equipment_pose_v62`. Consultar [AJUSTES_EQUIPAMENTOS_V62.md](AJUSTES_EQUIPAMENTOS_V62.md).

Na V61, os escudos têm enquadramento limitado em primeira pessoa para as duas mãos, sem mudar sua escala em terceira pessoa. Os tridentes usam o estado `trident_throwing` ao preparar o arremesso, conservando o ponto da mão no cabo. Consultar [AJUSTES_EQUIPAMENTOS_V61.md](AJUSTES_EQUIPAMENTOS_V61.md).

Os sete escudos de fusão têm uma construção exclusiva na V59: corpos colossais, relevos e ornamentos próprios de cada minério, com animação e PBR. O lote específico usa `tools/generate_fusion_shields_v59.py`; as regras, os desenhos e a validação estão em [ESCUDOS_FUSAO_V59.md](ESCUDOS_FUSAO_V59.md). As outras famílias conservam suas revisões anteriores.

As texturas mágicas têm oito quadros de quatro ticks, sem interpolação. Reflexos e inscrições pulsam em pixels. Os seis cristais usam ainda quatro estados de modelo para suspender pequenos prismas; o relógio visual existente do cliente controla o movimento, sem escrever dados no servidor. Arcos têm três estágios reais de puxada; bestas preservam puxada, flecha carregada e foguete carregado.

Inscrições específicas usam `light_emission`; algumas facetas usam alpha e `force_translucent`, suportados pelo motor 26.3. Isso dá autoiluminação da superfície, sem obrigar shaders externos. Não equivale a iluminar blocos vizinhos dinamicamente. Poderes de combate, projéteis e efeitos elementais já existentes continuam nos sistemas de habilidades; esta etapa trata da aparência. Não foram adicionadas dependências de renderização.

## Mapa

56 alas, em oito colunas e sete fileiras. Cada ala tem um exemplar visível de cada família compatível, dois barris com cópias funcionais (pureza 80) e um manequim com a armadura do material segurando uma espada grande. As flechas ficam em pilhas de 64. As cópias são produzidas pelos métodos reais `ForgedStats.apply`, `ForgedBows.apply` e `ForgedArrowItem.setMetal`.

Índice da ala: a ordem dos materiais em `Metal.java`, excluindo carbono. Para a ala de índice zero `i`, a origem é `(28*(i%8), 64, 30*(i/8))`. Ponto de chegada recomendado: centro da ala do Ferro. O mapa é independente dos saves antigos.

## Referências e autoria

Foram abertos os sete JARs fornecidos pelo usuário. Inspecionadas amostras de texturas/atlas e JSONs: Hazen N Stuff, Soulscraft Tarnished Legacy, Project Babylon Weapons, TDM Weapons Reforged, Crystal Chronicles e Gears of Valor. `p1nero_ec` tem principalmente código/animações e não ofereceu texturas de armas nessa versão. Referências usadas para estudar contraste, uso de volume, proporção e leitura de efeitos. Nenhum PNG, modelo ou animação desses JARs foi incorporado ao mod.

Os arquivos de referência foram tratados como dados. As decisões desta etapa seguem o pedido atual de arte final; as antigas texturas provisórias continuam apenas onde ainda são usadas por outros equipamentos.
