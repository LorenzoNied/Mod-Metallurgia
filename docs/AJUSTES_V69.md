# Ajustes V69 — asas, gemas, vitrine e suporte de katanas

## Asas das sete fusões

As sete asas usam agora uma curvatura em arco ao longo da extensão: saem das costas e avançam nas pontas, envolvendo os lados do personagem. A curvatura é mais fechada em repouso e se abre no voo. Penas, membranas, ossos, ornamentos e emissão seguem a mesma transformação, sem separar as camadas. As normais acompanham a curvatura para manter o reflexo coerente.

O ajuste usa como referência a disposição em profundidade das asas antigas do mod. A batida suave e o recolhimento da V67 continuam ativos. A forma levantada em repouso continua evitando o arrasto no chão; a menor folga entre os sete modelos adultos medidos é de aproximadamente 2,13 unidades, ou 0,133 bloco, na Infernita. Este ajuste é visual e não acrescenta defesa ou dano.

## Gemas e vitrine no inventário

O usuário confirmou que rubi, jade, safira e topázio apareciam na mão, mas ficavam invisíveis no inventário. Agora o contexto GUI usa quatro PNGs facetados de 32 × 32, renderizados diretamente dos cortes e texturas reais das gemas. Os outros contextos continuam usando os mesmos modelos sólidos 3D da V63.

A vitrine usa o ícone próprio já criado na V68. O diretório de recursos da execução em desenvolvimento ainda continha a definição anterior, apontando ao modelo da vitrine. Os ícones V68 e as definições corrigidas são sincronizados também em `build/resources/main`, além dos fontes e do JAR final. O datagen mantém as novas rotas das gemas.

## Suporte de katanas

A posição antiga usava o mínimo da caixa envolvente da katana inteira. Quando esse ponto pertencia à guarda ou a uma decoração fora dos apoios, a lâmina ficava acima da madeira.

`KatanaRackContact` lê o contorno real dos 63 modelos, mede a superfície inferior da arma na largura de cada apoio e estende o berço até encostar. As extensões dos postes acompanham a nova altura. O tamanho, a orientação e a matriz de posicionamento de cada katana são preservados. O JSON `katana_contacts_v69.json` foi gerado a partir das faces e das caixas rotacionadas dos modelos atuais.

## Execução e verificação

- Java 25 compilou os arquivos alterados e os acompanhantes necessários ao renderizador.
- Modelos das asas: 14 construções adulto/bebê, 7 passes emissivos, 112 poses, 3.000 verificações de simetria e 1.417 contornos triangulados.
- 56 poses adultas verificadas sem vértices no interior das caixas da cabeça e do tronco sem armadura. Isso não substitui um teste completo de colisão com todas as armaduras.
- Gemas e vitrine: 5 seletores nativos, 50 verificações de contexto e preservação dos modelos 3D fora da GUI.
- Katanas: 63 materiais, 189 pares e 756 contatos reais de berços verificados; maior elevação adicional do apoio em torno de 0,258 bloco.
- Integridade CRC e ausência de duplicatas no JAR; recursos e classes não relacionados preservados.

As prévias são renderizações externas das malhas e PNGs reais, não capturas no Minecraft. Não foi aberto jogo, mundo, servidor ou GameTests. As pastas de execução do projeto são sincronizadas para o próximo início do cliente; classes já carregadas não são substituídas no processo aberto.

Feche e reabra o cliente de teste para carregar a revisão completa. Na instalação por JAR, substitua a versão anterior pelo V69. Confira as gemas e a vitrine no inventário, as duas katanas nos apoios e as asas vistas de frente, de lado e durante o voo.
