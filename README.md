# Metallurgia

Mod para Minecraft 26.3 (NeoForge) que transforma a fabricação de ferramentas, armas e armaduras de metal num processo real de ferreiro: minerar, derreter num forno multibloco, fundir em moldes de argila, martelar na bigorna e temperar na água.

## Requisitos

- Minecraft 26.3 + NeoForge 26.3.0.95 ou mais novo
- Para desenvolver: Java 25 (o Gradle baixa sozinho) e IntelliJ IDEA

## Comandos

| Comando | O que faz |
|---|---|
| `./gradlew build` | Compila e gera o `.jar` em `build/libs/` |
| `./gradlew runClient` | Abre o jogo com o mod |
| `./gradlew runServer` | Sobe um servidor dedicado com o mod |
| `./gradlew runGameTestServer` | Roda os testes automáticos (GameTests) |
| `./gradlew runData` | Gera JSONs (modelos, receitas, tags) em `src/generated/` |
| `java tools/GenerateTextures.java` | Regera as texturas provisórias 16x16 |

No Windows (PowerShell/cmd) use `gradlew.bat` no lugar de `./gradlew`.

## Licença

MIT — veja [LICENSE](LICENSE).
