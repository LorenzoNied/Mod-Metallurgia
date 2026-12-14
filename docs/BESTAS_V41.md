# Bestas V41 — pegada nativa

As 56 bestas mantêm os modelos e texturas V40. Os quatro contextos de mão seguem os transforms da besta padrão do Minecraft 26.3, compensando o eixo reto da coronha e a posição da empunhadura. A flecha carregada recebe exatamente os mesmos transforms.

Três mixins apenas no cliente ampliam as verificações visuais de Items.CROSSBOW para ForgedCrossbowItem: pose carregada com ambas as mãos, seleção da mão em primeira pessoa e animação nativa de carregar/mirar. As demais verificações de item e as regras de disparo, dano, munição e servidor permanecem nas implementações existentes.

Validação: alinhamento da pegada e dos eixos ao modelo nativo nas duas mãos/visões, preservação de geometria/texturas/UVs, seletores de munição e destinos dos mixins no bytecode real 26.3. Cliente e GameTests não foram abertos; teste no jogo pelo usuário em repouso, carregando e carregada, nas duas mãos.
