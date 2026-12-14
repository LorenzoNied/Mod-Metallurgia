# Arcos V36 — barra alinhada e detalhes fantasy

## Geometria

Os 31 arcos convencionais agora têm o corpo inteiro num único plano, sem torção lateral entre a pegada e as pontas. A barra conserva a curva suave aprovada, seção retangular e malha contínua fechada. O pedido explícito de barra dobrada substitui a antiga regra de cubos no corpo dos arcos.

Os 25 arcos de quatro braços conservam o formato em X, com os quatro quadrantes copiados da mesma fonte. Todos os modelos mantêm simetria superior/inferior exata, inclusive ornamentos e UVs. Os oito Yumi continuam grandes e simétricos.

A pegada dos arcos simples foi alinhada ao plano da barra. O centro de apoio fica na parte inferior do cabo reto, seguindo o encaixe já usado nos arcos de quatro braços, com compensação das poses para manter a mão na pegada. A flecha fica no centro entre os braços e acima da mão, sem atravessá-la.

## Detalhes e texturas

Cada material mantém sua silhueta e identidade. Aros finos acompanham a barra; novos selos, folhas, presas, cristais, ramificações e brasões complementam os ornamentos principais. Os dois lados dos arcos convencionais recebem entalhes. Os detalhes são espelhados junto com o corpo e não substituem a barra por aglomerados de cubos.

Texturas continuam pixeladas, com UVs seguindo o comprimento da barra. Materiais mágicos preservam animação e PBR; cristais mantêm transparência leve. Não há filtros suavizantes nas prévias.

## Animação e validação

Permanecem oito estágios de puxada, corda reta em repouso e flecha rígida centralizada. As poses usam os mesmos referenciais do arco vanilla. As verificações cobrem os 504 modelos, topologia das barras, simetrias, flecha, texturas e integridade das outras famílias de armas.

As prévias são renderizações dos JSONs e atlas reais. Trabalho realizado pelos geradores nativos do projeto, sem Mixar ou ImageGen. A compilação e a conferência do JAR fazem parte da entrega; o teste visual dentro do Minecraft fica com Lorenzo, conforme solicitado.

Arquivos principais: `tools/bow_v29.py`, `tools/bow_curve_v35.py`, `tools/validate_bows_v36.py` e `work/bow_v36`.
