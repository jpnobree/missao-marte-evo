# Missão Marte — versão gráfica (libGDX) para desktop e Android

Evolução do jogo do repositório (`src/solidexercicio10`, versão SOLID em console) para um jogo gráfico com **libGDX**,
que roda no **desktop** e no **Android** com o mesmo código. A versão antiga continua intacta em `src/` e `test/`.

## Módulos

| Módulo | O que é | Depende de |
|---|---|---|
| `domain` | Regras do jogo em Java puro: `model`, `service` (`PartidaService`), `repository` (ranking). Suas classes, com 3 correções (ver `docs/diferencas-em-relacao-a-versao-solid.md`) | — |
| `console` | Versão de terminal (`JogoConsole`, `MapaRenderer`) | `domain` |
| `core` | Versão gráfica compartilhada: telas libGDX (`gdx`) e lógica de tela testável sem janela (`apresentacao`) | `domain`, libGDX |
| `lwjgl3` | Lançador desktop (janela) | `core` |
| `android` | Lançador Android (APK) | `core` |
| `assets/` | Imagens, fonte bitmap e sons (usados pelo desktop e pelo Android) | — |
| `tools/gerar_assets.py` | Gera tudo que está em `assets/` (pode ser trocado por arte própria) | — |

## Requisitos

- **JDK 17** (o Gradle Wrapper baixa o Gradle 8.7).
- Para o Android: **Android Studio** (ou só o Android SDK com plataforma 34) — veja [`docs/android.md`](docs/android.md).

## Comandos (na pasta `missao-marte/`)

| Objetivo | Comando |
|---|---|
| Testes de tudo | `./gradlew test` |
| Jogar **gráfico** no desktop | `./gradlew :lwjgl3:run` |
| Jogar no **terminal** | `./gradlew :console:run --console=plain` |
| JAR do desktop | `./gradlew :lwjgl3:dist` → `lwjgl3/build/libs/MissaoMarte.jar` (`java -jar`; no macOS: `java -XstartOnFirstThread -jar`) |
| APK de debug (Android) | `./gradlew :android:assembleDebug` → `android/build/outputs/apk/debug/android-debug.apk` |
| Instalar no celular/emulador | `./gradlew :android:installDebug` |

No Windows use `gradlew.bat` no lugar de `./gradlew`.

## Controles

| Ação | Teclado (desktop) | Toque / mouse |
|---|---|---|
| Mover | `W A S D` ou setas | botões de direção na tela, ou toque no mapa (a nave anda na direção do ponto) |
| Esperar um turno | `Espaço` | botão central / tocar na própria nave |
| Som | `M` | botão "Som" |
| Menu | `Esc` / Voltar do Android | botão "Menu" |
| Jogar de novo (fim da partida) | `Enter` ou `R` | botão "Jogar de novo" |

No menu inicial, no desktop digite o nome com o teclado; no Android toque no campo do nome.

## Regras (as do jogo do repositório)

Fase 1: resgate os 5 passageiros pisando na célula deles (Professor +10, Engenheiro +15, Astronauta +20). Fase 2: com todos a
bordo, volte à plataforma `L` em (0,0); **cada passo agora gasta 1 de combustível** (os pontos). Colidir com asteroide ou
inimigo custa 1 das 3 vidas e leva a nave de volta à base. Vitória: pousar com combustível > 0. O Top 5 é gravado em
`ranking.json`.

## Estado da verificação (leia antes de apresentar)

| Item | Situação |
|---|---|
| `domain`, `console` e a lógica de tela do `core` (pacote `apresentacao`) | **Compilados e testados** (77 testes passando, rodados com `javac` + JUnit Platform) |
| Scripts Gradle (`settings.gradle`, `build.gradle` de cada módulo) | `gradle projects` e `compileJava` de `:domain` e `:console` rodaram com o Gradle 8.7 real |
| Telas libGDX (pacote `gdx`), lançadores desktop e Android | **Não executados**: o ambiente em que isto foi escrito não alcança o Maven Central, então não havia as bibliotecas do libGDX. O código foi conferido só contra uma réplica da API |
| `./gradlew test` (JUnit via Gradle), `:lwjgl3:run`, APK | **Precisam ser rodados por vocês** |

Se o Gradle reclamar de alguma versão (libGDX `1.13.1`, plugin Android `8.3.2`), ajuste em `build.gradle` (raiz) e
`android/build.gradle`. Se o módulo Android não sincronizar, gere um projeto vazio em <https://github.com/libgdx/gdx-liftoff>
e copie por cima dele as pastas `core/src`, `domain` e `assets`.
