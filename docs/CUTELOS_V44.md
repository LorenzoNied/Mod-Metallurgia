# Cutelos V44 — versões longas como espadas

Ajuste de 20 dos 56 cutelos para proporções de espada de lâmina larga. Os outros 36 mantêm exatamente os modelos e texturas da V43. As lâminas selecionadas passam a medir de 48 a 74 unidades, com cabos de 10,5 a 17,5 unidades.

Quinze versões recebem uma ponta diagonal comprida voltada para o lado de corte; cinco preservam a terminação de cutelo, criando variantes grandes e pesadas. A largura, a espessura fina do fio, os recortes, a guarda, o pomo e os motivos de cada material seguem a identidade aprovada. Cabos continuam estreitos e retangulares, com a palma ancorada à posição da espada padrão em ambas as mãos e visões.

Os modelos grandes usam meshes para as guarnições e o cabo, preservando as dimensões físicas sem depender do limite de coordenadas dos cubos nativos. A textura ganha área de atlas quando necessário; seus pixels continuam na densidade física original. Animações, mapas PBR e transparência discreta nos cristais foram reaplicados pelo motor de texturas, com validação das UVs e backup.

## Proporções

| Material | Lâmina antes → depois | Cabo antes → depois | Ponta diagonal |
|---|---:|---:|---|
| Prata | 28 → 48 | 8 → 10.5 | Sim |
| Cobalto | 32 → 54 | 8.5 → 12 | Sim |
| Titânio | 30 → 56 | 8 → 12 | Sim |
| Brasânio | 36 → 60 | 10 → 14 | Mantém o perfil de cutelo |
| Tungstênio | 34 → 58 | 10 → 14 | Mantém o perfil de cutelo |
| Astrálio | 43 → 68 | 12 → 16 | Sim |
| Mithril | 35 → 62 | 9.5 → 14 | Sim |
| Adamantita | 37 → 61 | 10.5 → 14 | Sim |
| Ignita | 39 → 66 | 11 → 15.5 | Mantém o perfil de cutelo |
| Fulgurita | 36 → 57 | 10 → 13 | Sim |
| Aço | 30 → 48 | 8.5 → 11 | Sim |
| Aço Damasco | 33 → 55 | 9 → 12.5 | Sim |
| Carbeto de Tungstênio | 42 → 67 | 12 → 16 | Mantém o perfil de cutelo |
| Aurorita | 45 → 70 | 12.5 → 17 | Sim |
| Tempestita | 44 → 69 | 12 → 16 | Sim |
| Cristal Etéreo | 46 → 72 | 13 → 17 | Sim |
| Cristal de Sangue | 43 → 68 | 12 → 16 | Sim |
| Cristal do Vazio | 45 → 71 | 12.5 → 16.5 | Mantém o perfil de cutelo |
| Cristal Glacial | 47 → 74 | 13 → 17.5 | Sim |
| Cristal Espiritual | 44 → 69 | 12 → 16 | Sim |

## Arquivos

- `tools/cleaver_v43.py`: mantém o caminho de integração existente; perfis V44, seleção `LONG_SWORDS` e pontas `SWORD_POINTS`.
- `tools/validate_cleavers_v44.py`: comprimento, largura preservada, pegada nativa, fio fino, conectividade, ponta, UVs, efeitos e preservação dos demais modelos.
- `work/cleaver_v44/profiles.json`: proporções anteriores/atuais e seleção exata dos materiais.
- `work/cleaver_v44/textures-final/manifest.json`: exportação aplicada pelo plugin de texturas.
- `work/cleaver_v44/before`: backup dos modelos, texturas e configurações alterados.

Para gerar novamente, use `tools/generate_weapons.py --kinds cleaver --only <lista-dos-20-materiais>` e depois exporte/aplique as texturas pelo motor do projeto. A lista completa está em `profiles.json`. Regenerar apenas os selecionados mantém os outros cutelos e todas as demais famílias intactos.

## Conferência e prévias

O validador verifica as 56 aparências, as 224 posições de palma, a conectividade de cada lâmina e o estreitamento das pontas diagonais. Também compara os hashes dos recursos preservados e das texturas aplicadas. O teste independente Java usa o codec nativo, o parser real `WeaponMesh` e a seleção do datagen para os 56 modelos e 24 fases. O JAR é conferido por CRC e comparação com os recursos e classes compiladas.

As prévias usam os modelos e texturas reais, renderizados por software. Tanto o antes/depois como as pranchas novas usam a mesma escala física; o alongamento não é um zoom da câmera. Mixar e ImageGen não foram usados. O teste visual no Minecraft fica com o usuário; cliente, galeria e GameTests não foram abertos.
