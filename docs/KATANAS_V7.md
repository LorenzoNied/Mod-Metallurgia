# Katanas V7 — ponta, espessura e materiais

Revisão limitada às katanas, seguindo a captura enviada pelo usuário.

- A ponta agora preserva a borda superior até a extremidade. O gume inferior
  sobe até ela numa curva curta feita de degraus, sem a ponta caída da versão V6.
- Katanas menores receberam lâminas de 1,5 a 2 unidades de largura, conforme
  o material, e espessura de 0,65 unidade. As versões longas mantêm presença.
- Dezessete materiais têm dois glifos vazados perto do habaki, totalizando
  34 aberturas geométricas. São traços abstratos inspirados em escrita japonesa,
  sem tradução atribuída. A margem de metal e a continuidade da lâmina são verificadas.
- As seis famílias de cristal têm alpha 212/255 na lâmina. As sete gemas têm
  alpha 228/255. Os cabos e ferragens permanecem opacos. As faces da lâmina
  usam o slot translúcido real do motor; a transparência não depende só do PNG.
- Vinte e quatro materiais mágicos usam emissão LabPBR nos mapas `_s`, com
  brilho de base e inscrições mais intensas. O alpha desses mapas codifica
  emissão, separado do alpha de opacidade da textura colorida. Há também
  emissão por face para leitura da lâmina no escuro.

O brilho segue o [padrão LabPBR 1.3](https://shaderlabs.org/wiki/LabPBR_Material_Standard).
No Complementary, o modo de materiais deve estar em LabPBR. O ambiente de teste
do projeto usa Complementary Reimagined r5.9.3 com `RP_MODE=3`; os ajustes da
instância normal do usuário não são modificados.

A pegada vanilla, os cabos longos das nodachis e as animações de textura foram
preservados. O hash dos 12.879 arquivos das demais armas continua sendo conferido.

## Conferência

- `python tools/generate_weapons.py --kinds katana`
- `python tools/validate_weapons.py`
- `python tools/validate_katanas.py`
- `python tools/validate_katana_materials.py`
- `gradlew.bat --offline build runWeaponGallery -PfocusKatana`

O teste visual compara a espada vanilla e nove materiais nas duas mãos e
câmeras. Há ainda capturas noturnas de brasânio, astrálio, cristal glacial e
cristal espiritual, além de fundo quadriculado para conferir translucidez.
