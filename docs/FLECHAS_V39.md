# Flechas V39 — modelos e identidade da munição

## Aparências

São 56 flechas, com comprimentos de 18 a 44 unidades físicas. Há 14 modelos normais, nove intermediários e 33 longos. Cada material varia a ponta, a largura, a haste, as virolas e as quatro penas. As pontas incluem agulhas, folhas, farpas, lanças, coroas, estrelas e prismas. As texturas continuam pixeladas, com mapas PBR, animação mágica e aplicações de cristal levemente transparentes.

## Item, arco e projétil

O atlas da flecha como item é também o atlas da flecha encaixada no arco. O modelo encaixado é uma rotação e translação rígidas da mesma malha, sem esticar a haste, dobrar a flecha ou reaplicar a cor do arco. A ponta do modelo de voo fica na origem da entidade para coincidir com a posição de impacto.

A puxada do arco passa a combinar duas camadas: o corpo aprovado do arco e a munição. A propriedade `metallurgia:bow_ammunition` consulta `LivingEntity.getProjectile`, a mesma seleção nativa usada ao disparar, incluindo a prioridade da munição nas mãos/inventário. Os oito estágios mudam apenas a posição de encaixe e a flexão do arco. Flechas normais, com efeito e espectrais usam os respectivos atlas nativos nas camadas de munição; esses sprites foram acrescentados ao atlas de itens.

O projétil forjado deixou de usar a textura fixa de flecha vanilla. `ForgedArrowRenderer` renderiza o ItemStack capturado pela entidade, selecionando o modelo e os efeitos pelo componente de material. Esse ItemStack é copiado com quantidade um e sincronizado por `SynchedEntityData/ITEM_STACK` para todos os clientes. Ao recarregar o mundo, a representação é recuperada do item de coleta persistido pela lógica nativa. O item recuperado ao recolher a flecha conserva os componentes originais.

A flecha segurada como item também tem a haste alinhada à mão, ícone centralizado e pose horizontal no chão. Foram conferidos 112 encaixes de mão para esses itens.

O datagen usa os pontos de encaixe gravados nos modelos dos arcos, preservando essa composição em futuras regenerações. As geometrias e pegadas dos 504 modelos de arco foram comparadas com a revisão aprovada. Os escudos V38 e as demais famílias foram conferidos por hashes.

## Verificações

- 56 malhas e atlas compartilhados entre item e flecha encaixada.
- 26.432 combinações de material do arco, munição e estágio, incluindo as três variantes vanilla.
- Mesmos vértices do corpo e mesmas poses de mão dos 504 modelos de arco.
- Referências, UVs, quadros mágicos, alpha de cristal e mapas PBR do arsenal inteiro.
- Checagem Java isolada de chaves de material, codecs, cópias de ItemStack e serialização dos dados rastreados. A fixture usa protótipos mínimos registrados, sem abrir cliente, mundo ou GameTests.
- Compilação e conferência byte a byte dos recursos empacotados no JAR.

As prévias usam os JSONs e atlas reais; não são capturas dentro do jogo. Lorenzo faz o teste final no Minecraft, conforme solicitado: usar o mesmo arco com duas flechas de minérios diferentes, conferir a puxada e disparar contra uma parede para comparar a flecha cravada e a flecha recolhida.

A habilidade elemental especial de carga longa continua seguindo o comportamento de combate existente. Esta revisão trata das flechas físicas consumidas como munição.

## Arquivos

`tools/arrow_v39.py`, `tools/validate_arrows_v39.py`, `ForgedBowAmmo`, `ArrowAppearance`, `ForgedArrowEntity`, `ForgedArrowRenderer` e `BowAmmunitionModels`. Registros e prévias em `work/arrow_v39`.
