# Backup: acessórios removidos

Removidos do mod em 06/11/2026. Ficaram só os visuais: **cabelos, capas e asas** (3 slots no inventário).
Esta pasta fica fora do `src`, então não entra no jogo nem é compilada.

## O que foi removido (56 itens)

**30 acessórios de poder** (funcionavam com a armadura lendária completa):
Espadas Orbitais, Escudos Orbitais, Anjo Guardião, Cometas, Círculo Mágico, Esferas Elementais,
Asas de Luz, Auréola de Runas, Grimório Flutuante, Cristais Flutuantes, Correntes Espectrais,
Lanterna Espírito, Pegadas Elementais, Sombra Espelhada, Coroa de Chamas, Penas Caindo, Familiar,
Anéis Planetários, Pilar de Luz, Pedras Gravitacionais, Espírito Dracônico, Manto Seráfico,
Fenda do Vazio, Coro Cristalino, Diadema da Tempestade, Lâminas Arcanas, Trono Celestial,
Fênix Ascendente, Soberano Abissal, Monólitos Ancestrais.

**19 guardiões elementais**: Guardião de Ignita, Glaciar, Umbrita, Solarita, Fulgurita, Abissita,
Vontadita, Coragita, Furorita, Esperita, Vaporita, Eclipsita, Tempestita e dos 6 cristais
(Etéreo, Sangue, Vazio, Solar, Glacial, Espiritual).

**7 enfeites**: Dragão e Disco de Jade, Auréola Seráfica de Cristal, Relicário de Cristal de Sangue,
Constelação do Vazio, Mandala Imperial Solar, Leque Real Glacial, Roda de Talismãs Espirituais.

Também saíram: o molde **Núcleo de Acessório**, os 4 slots de poder, o slot de enfeite, o bônus de
atributo dos acessórios e o capítulo "Acessórios" do manual.

## O que tem aqui

| Pasta | Conteúdo |
|---|---|
| `codigo/` | Os arquivos Java como eram antes da remoção (classes dos efeitos, telas, testes, receitas, textos do manual) |
| `assets/textures/item/` | Ícones dos 56 itens, do molde e da peça do núcleo |
| `assets/effect_designs/` | Os modelos 3D dos efeitos (espadas, anjo, cometas...) |
| `assets/armor_adornments/` | Os modelos dos 7 enfeites |
| `assets/textures/gui/sprites/container/slot/` | Os ícones dos slots de poder e de enfeite |
| `gerados/` | Modelos, receitas de montagem e o molde gerados pelo datagen |

## Como restaurar

O jeito mais fácil é pela branch do git que aponta para o commit de antes da remoção:

```bash
git checkout backup-acessorios -- src/main/java/com/metallurgia/accessory src/main/java/com/metallurgia/client/AccessoryVisuals.java
```

(liste os arquivos que quiser de volta). Os modelos 3D dos efeitos (`effect_designs`) e o ícone do
slot de enfeite não estavam no git: estão só nesta pasta, copie para `src/main/resources/assets/metallurgia/`.
