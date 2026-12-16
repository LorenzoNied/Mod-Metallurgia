# Metallurgia

Mod de **metalurgia realista** para Minecraft **26.4 (Fabric)**. Fazer ferramentas, armas e armaduras vira um trabalho de ferreiro de verdade: minerar, britar, derreter na forja, fundir em moldes de argila, martelar na bigorna, temperar, afiar e montar.

## Download

O jar pronto para jogar está em [`releases/metallurgia-0.1.0+mc26.4.jar`](releases/metallurgia-0.1.0+mc26.4.jar). Ele tem cerca de 190 MB e fica guardado com Git LFS. Para baixar pelo navegador, abra o arquivo no GitHub e clique em **Download raw file**.

Coloque o jar na pasta `mods` do Minecraft, junto com o Fabric API.

## Requisitos

| | Versão |
|---|---|
| Minecraft | 26.4 |
| Fabric Loader | 0.20.1 ou mais novo |
| Fabric API | 0.169.4+26.4 ou mais novo |
| Java | 25 |

O mod precisa estar **no cliente e no servidor**.

## O que o mod adiciona

### Metais e minérios
- **82 materiais**: metais comuns (estanho, chumbo, zinco, prata, níquel…), ligas (bronze, latão, aço, aço damasco, carboneto de tungstênio…), metais de fantasia (mithril, oricalco, adamantita…), gemas e cristais.
- **Metais lendários**, cada um ligado a um elemento (fogo, gelo, raio, sombra, luz, vento, sangue, arcano, vontade…), com poderes próprios.
- **10 metais exclusivos do Nether**, da Cinzarita à Tartarita, cada um melhor que o anterior. Só derretem numa forja montada no Nether, onde o calor é maior.
- **Metais do End.**
- Minérios gerados por bioma e altura, além de amostras minerais, blocos decorativos, tapeçarias e minério britado.

### A forja
- **Lareira de forja** com leito de carvão, **grelha** com até 4 cadinhos, **fole** e **manivela com corrente** para baixar a grelha.
- **Temperatura de verdade**: cada metal tem o seu ponto de fusão e cada forja tem o seu teto de calor.
- Metal derretido como **fluido** (com balde), que corre como lava.
- **Moldes de argila** feitos na mesa de modelar, para fundir lingotes e peças.

### Forjamento e acabamento
- **Bigorna de forja** com minijogo de marteladas, **banco de armas** para montar, **pedra de afiar** e **mesa de lapidação** para gemas.
- **42 tipos de peça**:
  - ferramentas: picareta, machado, pá, enxada, martelo e tenaz;
  - armas de lâmina: espada longa, katana, rapieira, montante, adaga, estilete, cutelo, foice, lâmina dupla;
  - armas de haste e de impacto: pique, alabarda, glaive, maça flangeada, martelo de guerra, machado de guerra, lança, tridente;
  - a distância e defesa: arco, besta e escudo;
  - armaduras de placa, de malha e samurai, além de armadura de cavalo;
  - coroas, auréolas, chifres e cetros.
- **Qualidade da peça** conforme o trabalho e o nível de **habilidade de ferreiro**.

### Combate
- Módulo de combate incluído no jar: golpes por arma, **habilidades de arma** (segurar e soltar), esquiva, defesa e posturas.
- Poderes ao acertar, bônus de conjunto completo de armadura e flechas elementais.

### Outros
- **Livro-guia** in-game que vai liberando capítulos conforme você avança.
- Acessórios cosméticos: cabelos, capas e asas.
- Expositores para mostrar suas peças.

## Para desenvolver

O projeto usa Gradle com Fabric Loom. No Windows use `gradlew.bat` no lugar de `./gradlew`.

| Comando | O que faz |
|---|---|
| `./gradlew build` | Compila e gera o jar em `build/libs/` |
| `./gradlew runClient` | Abre o jogo com o mod |
| `./gradlew runServer` | Sobe um servidor dedicado com o mod |
| `./gradlew runDatagen` | Gera os JSONs (modelos, receitas, tags, worldgen) em `src/generated/` |
| `./gradlew runGametest` | Roda os testes automáticos de servidor (GameTests) |

Para clonar o repositório já com o jar, instale o [Git LFS](https://git-lfs.com) antes do clone.

## Mudanças na versão 26.4

- O mod foi portado da 26.3 para a 26.4: Fabric API 0.169.4, Loom 1.20.2 e Gradle 9.9.
- **Atenção com mundos da 26.3:** na 26.4 cada líquido passou a ser um fluido só. As poças de metal derretido que estiverem *correndo* num mundo antigo podem sumir ao abrir na 26.4. Os blocos-fonte continuam.
- Na 26.4 o zumbi não pode mais ser congelado, então a flecha de gelo nele só deixa lento.

## Licença

MIT. Veja [LICENSE](LICENSE).
