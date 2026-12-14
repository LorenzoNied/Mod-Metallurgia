# Capas relaxadas, bloqueio do escudo e lança — V62

## Capas das sete fusões

O envelope das proteções das pernas podia exigir uma grande rotação do manto inteiro, mesmo parado. O limite em repouso agora é 0,02 radiano de inclinação adicional, cerca de 1,15 grau. O tecido mantém seu caimento suave original. O movimento das dobradiças não tem mais a abertura constante que acrescentava inclinação em repouso; a brisa é discreta.

Ao caminhar, agachar ou voar, a capa pode se abrir mais. O limite de repouso é aplicado depois da consulta ao cache, para não reaproveitar indevidamente uma inclinação de movimento. A faixa superior continua presa e as camadas de tecido, bordados e brilho conservam a referência comum da V61.

## Escudo em primeira pessoa

O renderizador nativo dá uma rotação de bloqueio de espada aos itens com bloqueio que não são uma instância de `ShieldItem`. Os escudos forjados são `ForgedItem`; por isso, essa transformação adicional os tirava do enquadramento quando usados.

`FirstPersonShieldMixin` adapta somente essa verificação visual no método de primeira pessoa. O teste de tipo passa a reconhecer o escudo forjado como escudo padrão. O item, os componentes, o bloqueio de dano e o comportamento do servidor não são modificados.

O enquadramento dos escudos dos 63 materiais tem limites maiores que na V61, preservando a escala dos pequenos broquéis que já estavam no tamanho nativo. Os sete escudos de fusão ficam maiores. Em repouso aparecem no canto inferior esquerdo. Ao defender, ficam maiores e avançam para perto do centro. O enquadramento é calculado com todos os relevos e funciona nas duas mãos; terceira pessoa e modelos de exposição mantêm as poses anteriores.

## Lança de cavaleiro

A lança já usava os componentes e as animações nativas de lança do Minecraft. O problema estava na orientação do modelo antes dessa animação: a antiga pose quase horizontal ficava apontada para baixo ao ser preparada.

A base de primeira pessoa agora corresponde ao modelo nativo `spear_in_hand`, com a correção entre o eixo diagonal da textura vanilla e o eixo vertical da malha 3D. O movimento de preparar, sustentar, recolher e atacar continua sendo calculado por `SpearAnimations`. A mão fica no mesmo ponto do cabo. Os 63 materiais e os estados de cristal que possuem transformações próprias recebem o ajuste.

Não foram alterados dano, alcance, velocidade, receitas, texturas, transparência ou reflexos. A correção anterior do tridente também foi preservada.

## Reproduzir e verificar

```powershell
python tools/equipment_fit_v62.py
python tools/validate_equipment_fit_v62.py
python tools/equipment_fit_v62.py --install
python tools/validate_equipment_fit_v62.py --installed
```

Os geradores de escudo e lança também incorporam as novas poses. As cópias anteriores e os hashes desta revisão ficam em `work/equipment_v62`.

Os testes nativos conferem a faixa superior e o afastamento da barra das capas paradas, inclusive com armadura completa; as três camadas de renderização; o ponto exato de interceptação do escudo no renderizador; a preservação do item original; a visibilidade no bloqueio; e os movimentos reais de uso e ataque da lança nas duas mãos.

As prévias são renderizações externas de geometria nativa, não capturas no jogo. Nenhum cliente, servidor ou mundo é aberto pelos testes. As adaptações descartáveis usadas fora do Fabric não entram no JAR.

## Instalação e teste manual

Substitua o JAR V61 pelo V62 e reinicie o Minecraft. Recarregar apenas as texturas não carrega o novo código de renderização.

Confira o personagem parado com o manto e a armadura, o escudo em repouso e segurando o botão configurado para **Usar item**, e a lança de cavaleiro ao preparar e soltar essa mesma ação. O botão de ataque continua com o funcionamento nativo.
