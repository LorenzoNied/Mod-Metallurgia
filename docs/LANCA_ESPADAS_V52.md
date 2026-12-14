# V52 — lança de cavaleiro nativa e guarda das espadas

## Lança de cavaleiro

A lança de cavaleiro conserva o item `metallurgia:forged_lance`, seus modelos,
texturas e dados de minério/qualidade. O construtor passa a chamar o método
real `Item.Properties.spear` do Minecraft 26.3, usando exatamente o perfil
da lança de ferro nativa como referência mecânica.

Assim, o próprio jogo controla a estocada ao atacar, a arma mantida em uso,
os contatos por velocidade relativa, os limites de tempo da investida,
repulsão e desmonte. Também controla os sons, as animações de primeira e
terceira pessoa, o alcance mínimo/máximo e a exigência de recarga do golpe.
Não foi criada uma simulação paralela dessas ações.

Os sete componentes mecânicos conferidos contra a lança nativa são
`KINETIC_WEAPON`, `PIERCING_WEAPON`, `ATTACK_RANGE`, `MINIMUM_ATTACK_CHARGE`,
`ATTACK_ANIMATION`, `USE_EFFECTS` e `DAMAGE_TYPE`. A animação de uso é `SPEAR`
e o uso contínuo tem a duração nativa de 72.000 ticks.

A lança deixa de executar a habilidade antiga do Metallurgia ao segurar o
ataque. O bônus antigo de velocidade da montaria também deixa de se somar
ao cálculo nativo. Não há penalidade própria por ocupar a mão secundária.
Ela entra na tag `minecraft:spears`, que também dá acesso ao encantamento
nativo de impulso (`lunge`). A entrada na tag de espadas é removida.

As novas peças forjadas conservam dano e durabilidade de minério/qualidade,
mas usam a cadência nativa da lança de ferro. O reparo continua no fluxo do
Metallurgia: materiais diferentes não passam a aceitar ferro na bigorna
vanilla simplesmente por usarem esse perfil mecânico.

Lanças antigas herdam os novos componentes do próprio item. Seus patches
salvos, incluindo minério, pureza, nome e durabilidade, continuam presentes.
Não é feita uma conversão destrutiva de inventário nem uma recunhagem de
atributos já gravados.

## Espadas

Todas as espadas longas, grandes, katanas e rapieiras sobem apenas 0,5 unidade
do modelo ao longo da lâmina em terceira pessoa. O movimento final é escalado
pelo transform de mão já aprovado, cerca de 0,425 unidade visual, mantendo a
mão dentro do cabo e dando uma pequena folga para a guarda.

O ajuste cobre 224 aparências de material e 320 modelos principais/fases de
cristal, nas duas mãos. Somente as translações de terceira pessoa mudam.
Rotação, escala, primeira pessoa, GUI, geometria, textura, UVs e animações
conservam os valores anteriores. `katana_v6.fit`, compartilhado pelas quatro
famílias, usa o ajuste somente para elas; adagas e outras armas não mudam.

## Verificação

```powershell
python tools/sword_grip_v52.py
gradlew.bat --offline --no-daemon --no-parallel --console=plain -I work/lance_v52/check.init.gradle checkLanceVisuals
python tools/validate_lance_sword_v52.py
gradlew.bat --offline --no-daemon --no-parallel --console=plain build -x sourcesJar
```

O aplicador de poses usa o backup da etapa e é idempotente: não acumula a
subida ao executar novamente. O gerador normal já incorpora o ajuste em
novas exportações.

O teste Java executa os inicializadores reais dos componentes de item.
Compara a lança do mod com `Items.IRON_SPEAR`, testa 189 patches de itens
antigos (63 materiais × 3 purezas) e seus round trips pelo protocolo nativo.
Esses casos validam herança e preservação dos dados salvos; não refazem
as fórmulas de forja nem os testes de registro de XP do Fabric.

Também aplica os transforms nativos dos 320 modelos, conferindo 1.280
combinações de mão/câmera. A validação dos arquivos protege todos os
demais assets e dados do projeto, incluindo minérios e estandartes V51.

Não foram abertos cliente, mundo, servidor ou GameTests. O teste de combate
fica com o usuário: estocar no alcance da lança nativa, mantê-la em uso em
movimento/a cavalo, testar a mão secundária e conferir a guarda nas duas
mãos em terceira pessoa.
