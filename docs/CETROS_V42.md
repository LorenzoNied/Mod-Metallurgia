# Cetros V42 — Metallurgia

Revisão visual dos 19 materiais lendários que já aceitam cetros. Modelos aplicados ao projeto; nenhum novo item, material, poder ou alteração de combate. As demais famílias preservam seus recursos, incluindo a pegada nativa das bestas V41.

## Direção visual

Cabos retos com seção quadrada e empunhadura estreita de 1,28 × 1,15 unidades. Cada material tem uma arquitetura própria de cabeça, núcleo, inscrições, engastes e pingente. As alturas totais variam de 45,2 a 61,22 unidades de modelo. As guarnições têm espessura, relevos nos dois lados e facetas planas; não há tubos arredondados ou superfícies suavizadas.

Texturas com pixels nítidos e a densidade física existente do projeto. Atlas individuais, mapas normais e LabPBR 1.3, oito quadros com oito ticks por quadro e sem interpolação. Runas autoiluminadas; núcleos com emissão própria no modelo. Nas faces de cristal apropriadas, alpha 228 e `force_translucent`. A emissão de superfície funciona no renderizador existente; a resposta dos mapas PBR depende do shader instalado.

Os seis cristais lendários possuem quatro fases de levitação. O cristal e seus relevos se movem juntos em até 0,4 unidade; cabo, suporte e pegada permanecem estáticos. A animação usa o relógio visual já registrado no cliente.

## Identidades

| Material | Tema |
|---|---|
| `ignite` | Coroa da fornalha |
| `glacite` | Agulhas do inverno |
| `umbrite` | Lua da penumbra |
| `solarite` | Astrolábio do sol |
| `fulgurite` | Condutor das centelhas |
| `abyssite` | Pérola das profundezas |
| `resolvite` | Selo da vontade |
| `couragite` | Asas do coração valente |
| `furorite` | Mandíbula da fúria |
| `esperite` | Árvore da esperança |
| `vaporite` | Relicário de fogo e geada |
| `eclipsite` | Olho do eclipse |
| `tempestite` | Espiral da tempestade |
| `ethereal_crystal` | Relicário do serafim |
| `blood_crystal` | Coração do dragão |
| `void_crystal` | Constelação do vazio |
| `solar_crystal` | Coroa da estrela solar |
| `glacial_crystal` | Prisma do inverno eterno |
| `spirit_crystal` | Santuário das almas |

## Pegada

A região de mão está centrada em `[8, 8, 8]`. As quatro poses mapeiam esse ponto ao centro da empunhadura da espada padrão, usando os transforms reais de `assets/minecraft/models/item/handheld.json` do cliente Minecraft 26.3. O solver leva em conta o espelhamento nativo da mão esquerda e orienta a haste para cima.

## Arquivos e manutenção

- `tools/scepter_v42.py`: perfis explícitos, geometria, pintura, poses e referência nativa.
- `tools/scepter_native_v42.json`: transforms extraídos do cliente 26.3.
- `tools/weapon_fantasy_v5.py`: encaminha a família ao autor V42.
- `tools/generate_weapons.py`: pintura V42, pegada, seletor por material e levitação de meshes dos cetros.
- `tools/validate_scepters_v42.py`: cobertura, formas distintas, animações, transparência, UVs, pegada e preservação.
- `src/main/resources/assets/metallurgia/models/item/weapons/<material>/scepter*.json`: 19 modelos e 24 fases.
- `src/main/resources/assets/metallurgia/textures/item/weapons/<material>/scepter*.png`: albedo e mapas PBR animados.
- `src/generated/resources/assets/metallurgia/items/forged_scepter.json`: seleção das aparências e fases.

Gerar apenas esta família: `python tools/generate_weapons.py --kinds scepter`. O gerador mantém as UVs e os efeitos para a ferramenta de texturização do projeto.

## Referências

Referências autorais consultadas para direção de silhueta e combinação de relicários, cristais e motivos naturais: [Ryan McCarthy — Some staff concepts](https://ryan-mccarthy.artstation.com/projects/3o1ODg), [Apu Dutta — Enchanted Forest Staff](https://apdutta.artstation.com/projects/28kzVx), [Vanessa Melicher — Stylized Magic Staff](https://vame.artstation.com/projects/lVO0mV). Não foram importadas imagens ou malhas dessas páginas.

## Verificação e entrega

A validação numérica confere 19 formas distintas, 76 pontos de palma nativa, 24 fases de cristal, animação de oito quadros, referências e preservação das outras famílias. A checagem Java independente lê os 43 modelos pelo parser real `WeaponMesh` e os 19 seletores pelo codec nativo do jogo. A compilação Gradle e a conferência do conteúdo/CRC do JAR completam a entrega.

As prévias PNG e GIF são renderizações dos modelos e texturas reais por software, não capturas no jogo. Mixar e ImageGen não foram usados. O usuário fará o teste visual no Minecraft; cliente, galeria e GameTests não foram abertos.

Backups e relatórios da revisão ficam em `work/scepter_v42`. A entrega no chat contém o JAR, a comparação dos 19 materiais, uma prévia com nove modelos e uma animação dos cristais.
