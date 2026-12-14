# Armaduras de fusão V54 — placas dominantes e detalhes integrados

Revisão de 5 de novembro de 2026. Substitui a V53 a pedido de Lorenzo: mais detalhes, formatos bastante distintos e duas cores harmonizadas. **As placas têm uma cor principal; a segunda pertence às bordas, inscrições, relevos e tecido selecionado.** Não alternar braços, metades de capacete ou grandes placas entre duas cores saturadas.

São sete conjuntos e 28 peças (capacete, peitoral, calças e botas). IDs, receitas, qualidade, defesa, efeitos e componentes salvos continuam iguais. As 56 armaduras dos materiais de origem, armas, blocos e armaduras de cavalo são preservados.

| Fusão | Placa principal | Material secundário nos detalhes | Construção |
|---|---|---|---|
| Cristal Astral — Etéreo + Vazio | Prata fria/marfim | Violeta mineral | Casco espectral com coroa curva, peito de pinhões, ombro seráfico e ombro de lâminas, tassets articulados |
| Cristal Anímico — Sangue + Espírito | Vinho escuro | Verde espiritual dessaturado | Kabuto e menpo com olhos reais livres, chifres rituais, lâminas lamelares no peito, ombreira dracônica e saia ritual longa |
| Cristal Prismático — Solar + Glacial | Aço azul de gelo | Ouro antigo | Capacete facetado, coroa de prismas, peitoral convexo com nervuras, ombro solar e ombro de cristal, grevas altas |
| Ascendita — Resolvita + Esperita | Verde mineral | Prata envelhecida | Capacete alado com galhadas, peito esculpido em folhas, ombreiras de paladino, faulds externos e inscrições de árvore |
| Valorita — Coragita + Furorita | Ouro velho | Bordô profundo | Casco de guerra com cristas e chifres, leão em relevo no peito, ombro de leão, garras e saia pesada de placas |
| Cataclismita — Vaporita + Tempestita | Azul de tempestade | Violeta de ametista | Casco cinzelado, ganchos em crescente, ombreiras escalonadas, nervuras de raio e tabard dividido |
| Infernita — Eclipsita + Ignita | Metal de obsidiana | Cobre/vermelho de brasa | Viseira em grade, grandes chifres curvos, escamas convexas, ombro dracônico, aletas dorsais e detalhes incandescentes contidos |

## Análise do mod e referências

Foram lidos os designs ativos dos **14 materiais de origem**, examinadas suas construções de casco, peito, ombros, saia, manoplas e botas, e exportadas suas malhas pelo parser e baker do renderer real. A prancha de comparação atual está em `work/armor_v54/original-armors-native.png`. Imagens históricas também foram consultadas, mas a malha atual foi usada como referência final.

As fusões combinam componentes ajustados do próprio Metallurgia (capacetes, ombreiras, manoplas e peças articuladas) com **peitorais e estruturas de fusão originais**, novas coroas curvas, nervuras, talismãs, galhadas, faulds, caneleiras e gravações. Não são cópias completas de um dos pais com outra paleta. A origem de cada componente reaproveitado fica no campo `source_component` do JSON.

Pesquisa visual na internet:

- [Happy Fox Studios / Evgeny Lavrentiev — Dark fantasy armor](https://happyfoxstudios.artstation.com/projects/xDAdL4): referência de direção de fantasia sombria e distinção entre conjuntos.
- [Ming Yi — Armor Design Warm-Ups](https://lagunis.artstation.com/projects/rR49BG): referências de armadura fantasy e cavaleiro sombrio.
- [Francis Goeltner — The Siege: Knight Armor Design](https://francisgoeltner.artstation.com/projects/2xJP2Y): construção de cavaleiro de fantasia medieval.
- [Metropolitan Museum — Armor with Matching Shaffron and Saddle Plates](https://www.metmuseum.org/art/collection/search/35372): placas escuras com gravação e aplicação de ouro/prata; referência para a segunda cor acompanhar a superfície.

Essas referências orientam proporções, contraste e colocação dos relevos. Nenhuma malha, atlas ou armadura completa de terceiros foi importada.

## Regras visuais e técnicas

- Uma cor de placa e uma de guarnição por conjunto. Luz, sombra e tecido são variações dessas famílias. Brilho é uma variação clara do material secundário, sem adicionar gemas de várias cores.
- Densidade de um texel por unidade, UVs explícitos e pixels nítidos. Atlas maiores acomodam ilhas sem aumentar a densidade.
- Peito superior esculpido e avançado; barriga recuada, cinto e saia legíveis. Formatos próprios de pinhões, lamelas, folhas, leão, raios e escamas.
- Peitorais opacos; vidro selecionado somente em detalhes externos dos três cristais. Manoplas e grevas maiores que na V53.
- Capacetes e coroas acompanham a cabeça sem giro automático; ombros e punhos seguem braços; saias seguem as pernas ou o pivô de pelve já aprovado.
- Capas, cabelos e asas continuam como cosméticos independentes. Não são acrescentados automaticamente.
- LabPBR normal/especular e 16 quadros emissivos a quatro ticks por quadro. Reflexo depende do shader; as prévias são sem shader.

## Arquivos e validação

`tools/fusion_armor_v54.py` gera em stage. `tools/generate_fusion_armor.py` encaminha para essa revisão. Os helpers de UV, ajuste e cobertura continuam compartilhados com `fusion_armor_v53.py`; executar o gerador V54 para reconstruir a arte atual.

Pipeline: gerar stage → carregar/exportar malhas nativas → renderizar ícones e prévias reais → validar recursos → instalar somente o manifesto → compilar e conferir o JAR. As ferramentas descartáveis de auditoria ficam em `work/armor_v54`; backup e hashes são da V53 anterior.

O fixture usa o parser/baker de produção e as poses de adulto/bebê, caminhada, agachamento, giro da cabeça e arco. A densidade é medida nas arestas nativas, além dos limites de UV e das ilhas emissivas. As consultas de visibilidade de cosméticos que exigem um mundo ativo são desativadas **somente nas listas de consulta do fixture descartável**, conservando a visibilidade padrão sem acessórios e sem alterar geometria ou runtime. Essa integração com acessórios deve ser conferida no jogo.

A validação também compara as 28 geometrias, verifica o predomínio da placa sobre o detalhe, preserva os demais perfis e seletores, e confere os hashes dos arquivos fora do escopo. Não se iniciou cliente, servidor, mundo ou GameTest. O teste no jogo permanece manual: vestir os sete conjuntos, misturar peças, girar a cabeça, andar, agachar, levantar arco e verificar os cosméticos e shaders usados pelo jogador.
