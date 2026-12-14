# Bestas V40

56 modelos próprios por material, com braços retangulares curvos contínuos, lados espelhados, coronha com empunhadura reta e fina, trilho duplo, mira, proteção do gatilho e ornamentos de RPG fantasy. Algumas têm dois pares de braços. Atlas em pixels com densidade física de um texel por unidade, mapas PBR, emissão e animação nos materiais mágicos; transparência leve nos ornamentos de cristal.

Preserva repouso, três estágios de carregamento e estados carregados com flecha ou foguete. A corda é reta em repouso e recua para o trinco ao carregar. Flechas carregadas usam o próprio modelo/textura V39, incluindo materiais diferentes da besta. O seletor lê CHARGED_PROJECTILES, por isso não muda quando a munição do inventário é trocada. O renderizador de projéteis V39 mantém a aparência após disparar. O carregamento das bestas segue a ação nativa, com munição visível após ser travada.

Implementação: tools/crossbow_v40.py, ForgedCrossbowAmmo.java e CrossbowAmmunitionModels.java. Seletores Python e datagen Java equivalentes. Pegada calculada na palma para ambas as mãos. Outros tipos de arma, arcos e escudos preservados por hashes.

Verificação: generate_weapons.py --kinds crossbow; validate_crossbows_v40.py; validate_weapons.py; compilação Gradle e codec nativo dos seletores. Prévias renderizam os modelos e atlas reais, sem capturas do jogo. Teste de jogo a cargo do usuário: ambas as mãos/visões, besta vazia, carregamento normal/rápido, flechas de outro minério, disparo, multitiro e foguete.
