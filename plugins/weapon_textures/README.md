# Ateliê de Texturas de Armas — Metallurgia

Ferramenta de autoria integrada ao projeto. Roda em uma janela própria e gera
texturas para os modelos existentes do mod, preservando geometria, UVs,
simetria, pegadas e comportamento das armas.

## Abrir

Na raiz do Metallurgia, dê dois cliques em **Gerador de Texturas.bat**.
O ZIP do plugin deve ser extraído na raiz do projeto, preservando a pasta
`plugins/weapon_textures`. O lançador instala a pequena integração opcional
no gerador, com backup do script, caso ela ainda não esteja presente.
O lançador usa o Python do ambiente Codex quando disponível; em outros PCs,
usa `py -3`. É necessário Python 3.11 ou posterior com Tkinter e as dependências:

```powershell
py -3 -m pip install -r plugins/weapon_textures/requirements.txt
```

O projeto já contém a dependência de autoria Shapely em `work/v3deps`; o
gerador existente a encontra automaticamente. A ferramenta não exige API,
conta, internet ou um modelo de IA durante o uso.

## Usar

1. Escolha a arma e um ou vários dos 56 minérios. Ctrl/Shift permite selecionar
   materiais; o botão seleciona todos. Apenas combinações existentes são geradas.
2. Escolha Minecraft clássico, RPG fantasy, élfico, antigo, abissal ou cristal.
3. Ajuste animação, ticks por quadro, cor de destaque, opacidade e mapas PBR.
4. **Gerar prévias e pacote** cria um lote em `work/weapon_textures/exports`.
   Os modelos e atlas atuais são comparados antes da exportação. Uma divergência
   de UVs interrompe a geração, em vez de aplicar uma textura desalinhada.
5. Confira as abas de arma 3D, atlas e animação. A prévia 3D é técnica, sem abrir
   o cliente Minecraft. Os modelos de arcos e bestas incluem seus estados de uso.
6. Use `metallurgia-texturas.zip` como pacote de recursos no Minecraft 26.3,
   acima dos demais pacotes que alterem as mesmas armas. Metallurgia deve estar
   instalado. O pacote substitui texturas; não contém modelos nem código.
7. Para incorporar o resultado ao mod, use **Aplicar no projeto**. Isso salva
   um backup antes de escrever os PNGs e metadados em `src/main/resources`.
   Recompile o mod para distribuir esse resultado incorporado.

**Restaurar backup** pede o arquivo `backup.json` gerado em
`work/weapon_textures/backups`. A restauração verifica se os arquivos não foram
editados desde a aplicação. Falhas de escrita durante uma aplicação acionam
rollback dos arquivos já escritos.

## Efeitos

- Animação automática segue o material. Ligar ou desligar muda apenas os atlas,
  sem modificar dano, propriedades do minério ou geometria.
- Os três atlas (cor, normal e especular) usam o mesmo tamanho e número de quadros.
- Opacidade afeta as faces de vidro/cristal já compatíveis com transparência no
  modelo. Não converte faces opacas em uma nova camada de renderização.
- Brilho PBR usa as regiões de inscrições e cristais do atlas. Sua apresentação
  depende do shader; a autoiluminação das faces continua definida no modelo.
- Desligar PBR exporta mapas neutros, para não reutilizar os mapas antigos do mod.
- Ticks por quadro controla a velocidade, inclusive na prévia animada. O padrão
  do projeto é 8 ticks. Mais quadros rápidos aumentam o trabalho do atlas do jogo.
- É geração procedural em pixels. Os acabamentos reinterpretam as paletas e
  superfícies existentes; não geram uma nova forma de arma por descrição livre.

## Comandos

Execute a partir da raiz do projeto:

```powershell
py -3 plugins/weapon_textures/install.py
py -3 plugins/weapon_textures/engine.py list
py -3 plugins/weapon_textures/engine.py generate --material iron,silver --weapon katana --preset fantasy
py -3 plugins/weapon_textures/engine.py generate --material astralium --weapon bow --animation on --frametime 8
py -3 plugins/weapon_textures/engine.py generate --material all --weapon scythe --preset abyssal
py -3 plugins/weapon_textures/engine.py apply --manifest work/weapon_textures/exports/LOTE/manifest.json
py -3 plugins/weapon_textures/engine.py restore --backup work/weapon_textures/backups/BACKUP/backup.json
```

`--output` escolhe uma pasta vazia. `--weapon all` e `--material all` geram lotes;
armas não disponíveis para determinado material são omitidas. `--accent #RRGGBB`
substitui a cor de destaque. `--animation off` exporta atlas estático com metadados
de um único quadro, substituindo a animação original quando o pacote é ativado.

## Integração e testes

`engine.py` usa o pintor canônico em `tools/generate_weapons.py`, com escrita
desligada. O gerador recebeu parâmetros opcionais para devolver mapas auxiliares
e escolher o número de quadros. As chamadas antigas mantêm o mesmo retorno e
comportamento. Perfis editáveis ficam em `presets.json`.

```powershell
py -3 -m unittest discover -s plugins/weapon_textures -p "test_*.py" -v
py -3 plugins/weapon_textures/studio.py --smoke-test
```

Teste no jogo: ative o ZIP como pacote de recursos e confira os itens, a animação
e o shader. O aplicativo não instala pacotes no perfil do Minecraft automaticamente.
