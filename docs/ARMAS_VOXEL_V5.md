# Arsenal voxel V5

Revisão de todas as 27 famílias de armas: 1.475 aparências nos 56 materiais,
mais os 56 escudos existentes. Seleção por material, receitas e combate
continuam usando os registros do projeto.

## Construção

`tools/weapon_fantasy_v5.py` cria cabos retangulares de 1,25 × 1 unidade,
com variações proporcionais por minério. Pomo e virola são pequenos blocos;
o revestimento fica na textura, sem cilindros nem camadas sobrepostas na mão.

Espadas longas, montantes e katanas têm lâminas longas; adagas usam 18 unidades
de lâmina como base. Cada perfil altera proporções e contorno. Foices têm
haste fina, encaixe, crescente de dorso alto e ponta descendo para dentro.

As silhuetas são rasterizadas em células antes da extrusão. Frente, verso,
gume e paredes dos furos são faces ortogonais, sem bisel nem suavização.
Os glifos vazam completamente a lâmina. Certos perfis de gelo, cometa e vazio
recebem duas fendas centrais com pontes sólidas. Uma verificação de conectividade
impede que um recorte solte parte da lâmina.

As texturas usam tons discretos e densidade física de um texel por unidade,
com um pixel claro na borda e áreas grandes de metal. As paletas dos materiais
vêm das armaduras do próprio mod. Não há imagem de IA na textura do jogo.

Arcos mantêm oito estágios de puxada. Bestas mantêm três estágios, virote
carregado e foguete carregado, com representações distintas. Os cristais mantêm
os estados visuais existentes. O martelo do trovão tem uma janela atravessando
a cabeça e um núcleo dentro dela; o mangual tem corrente quadrada e cabeça
afastada do cabo.

## Referências locais examinadas

- **Hazen N Stuff 1.4.0.14**: estrutura por cubos, contraste entre lâmina e guarda
  de `divine_greatsword`.
- **Soulscraft Tarnished Legacy 1.2.2**: guardas e lâminas com ombros distintos
  de `blaidd_royal_greatsword`, `crucible_greatsword` e `maliketh_black_blade`.
- **Project Babylon Weapons 1.5.0**: família de foices, incluindo
  `ice_battlescythe`, e proporção de cabeças de armas de impacto.
- **TDM Weapons Reforged 1.2**: construção em blocos, cabos compridos de
  `fanged_katana` e contraste das cabeças de martelos e machados.
- **Crystal Chronicles 0.1.4 alpha**: crescente e encaixe de `blood_scythe`,
  lâminas duplas e separação visual de cristal/metal.
- **Gears of Valor 1.3.1**: modelos `furys_call`, `harbringer`, `heavens_fall`
  e `shadow_stalker`; distribuição de massa e contraste das texturas.
- **p1nero_ec 20.14.0.9**: principalmente animações de combate e trilhas;
  não fornece uma biblioteca de modelos de armas para esta revisão.

Os anexos foram lidos como dados de referência. As formas e os atlas finais
são produzidos pelo gerador do projeto, sem redistribuir arquivos dos anexos.

## Gerar e verificar

1. `python tools/generate_weapons.py`
2. `python tools/validate_voxel_weapons.py` — espessura dos cabos, faces
   ortogonais e conectividade após os recortes nas 1.475 aparências.
3. `python tools/validate_weapons.py` — referências, UVs, estados, atlas e
   distinção geométrica dos materiais nos arquivos exportados.
4. `gradlew.bat --offline build runGametest`
5. `gradlew.bat --offline runWeaponGallery` — cliente real e capturas de
   primeira/terceira pessoa em ambas as mãos.

Para conferir rapidamente os cabos das espadas, adaga, foice, lança, lâmina
dupla e arco, use `gradlew.bat --offline runWeaponGallery -PfocusGrip`.

Os relatórios ficam em `art/weapons/voxel_validation.json` e `validation.json`.

O Mixar foi consultado para conferência em 3D, mas a integração exigiu atualizar
o aplicativo antes de aceitar comandos MCP. Nenhum modelo foi atribuído a ele.
