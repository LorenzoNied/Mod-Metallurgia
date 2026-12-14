# Katanas V8 — guardas individuais

Última revisão concentrada nas guardas dos materiais mágicos, metais de fantasia,
gemas e cristais. São 34 desenhos distintos; as 22 katanas de metais e ligas
convencionais mantêm seus arquivos anteriores.

`tools/katana_guards_v8.py` contém um projeto explícito para cada material.
As máscaras desenham o contorno e os vazados, além de distinguir metal, guarnição,
pedra e inscrição luminosa. São formas quadradas em uma placa perpendicular à
lâmina, com pequeno relevo nas incrustações. O orifício da espiga fica livre
e nenhuma saliência desce para a área onde a mão fecha no cabo.

Exemplos: chama partida do brasânio, crescente do umbrálio, rosa dos astros do
astrálio, penas de mithril, crateras de ignita, raio de fulgurita, ramos de
esperita, astrolábio de aurorita, duas metades quente/fria da vaporita, disco bi
de jade, geodo de ametista, asas do cristal etéreo e portal do cristal espiritual.
Os 34 contornos/vazados são distintos, incluindo depois da conversão em cubos.

As comparações com a versão V7 verificam que a geometria das lâminas, dos cabos,
das ferragens centrais e a âncora da mão não mudaram nas 56 katanas. A revisão
também confere os hashes dos arquivos das outras armas e das katanas comuns.
Transparência, emissão, símbolos vazados e animações das lâminas são preservados.

Comandos a partir da raiz do projeto:

1. `python tools/generate_weapons.py --kinds katana` para regenerar as katanas.
2. `python tools/validate_katana_guards.py` para contornos, cubos, encaixe e escopo.
3. `python tools/validate_weapons.py` e `python tools/validate_katana_materials.py`.
4. `gradlew.bat --offline build runWeaponGallery -PfocusKatana` para a conferência
   no cliente real, incluindo as duas mãos e os materiais com shaders.

As pranchas de comparação são renderizações dos modelos e atlas reais.
