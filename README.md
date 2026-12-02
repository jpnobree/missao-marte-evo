# Missão Marte — versão gráfica (libGDX) para desktop e Android

**Baixar para Android:** [`apk/MissaoMarte.apk`](apk/MissaoMarte.apk) (v1.2). Copie para o celular e instale (permita
"fontes desconhecidas"). É um APK de debug: o Android pode mostrar um aviso de segurança, e ele não serve para a Play Store.

Evolução do jogo **Missão Marte Unifor**, de uma aplicação Java de console até um jogo gráfico com **libGDX** que roda
no **desktop** e no **Android** com o mesmo código, com servidor de ranking em Spring Boot.
O [projeto-base](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/main/missaoMarteUnifor/projetoExtensaoFinal)
foi usado como referência de estudo. A versão de console continua jogável no módulo `console`
(`./gradlew :console:run`), com as mesmas regras do domínio usado pela versão gráfica.

## Módulos

| Módulo | O que é | Depende de |
|---|---|---|
| `domain` | Regras do jogo em Java puro: `model`, `service` (`PartidaService`), `repository` (ranking). Suas classes, com 3 correções (ver `docs/diferencas-em-relacao-a-versao-solid.md`) | — |
| `console` | Versão de terminal (`JogoConsole`, `MapaRenderer`) | `domain` |
| `core` | Versão gráfica compartilhada: telas libGDX (`gdx`) e lógica de tela testável sem janela (`apresentacao`) | `domain`, libGDX |
| `lwjgl3` | Lançador desktop (janela) | `core` |
| `android` | Lançador Android (APK) | `core` |
| `server` | API REST Spring Boot: cadastro/login, partidas, histórico e ranking global (JPA + H2) — [`docs/servidor.md`](docs/servidor.md) | — (independente do jogo) |
| `assets/` | Imagens, fonte bitmap e sons (usados pelo desktop e pelo Android) | — |
| `tools/gerar_assets.py` | Gera tudo que está em `assets/` (pode ser trocado por arte própria) | — |

Passo a passo para rodar tudo (jogo, servidor, Android): [`docs/tutorial.md`](docs/tutorial.md).

## Requisitos

- **JDK 17 ou mais novo** (o Gradle Wrapper baixa o Gradle 8.7). Todos os módulos compilam para Java 17.
- Para o Android: **Android Studio** (ou só o Android SDK com plataforma 34) — veja [`docs/android.md`](docs/android.md).

## Comandos (na raiz do repositório)

| Objetivo | Comando |
|---|---|
| Testes de tudo | `./gradlew test` |
| Jogar **gráfico** no desktop | `./gradlew :lwjgl3:run` |
| Jogar no **terminal** | `./gradlew :console:run --console=plain` |
| JAR do desktop | `./gradlew :lwjgl3:dist` → `lwjgl3/build/libs/MissaoMarte.jar` (`java -jar`; no macOS: `java -XstartOnFirstThread -jar`) |
| APK de debug (Android) | `./gradlew :android:assembleDebug` → `android/build/outputs/apk/debug/android-debug.apk` |
| Instalar no celular/emulador | `./gradlew :android:installDebug` |
| Subir o **servidor** (ranking global) | `./gradlew :server:bootRun` → `http://localhost:8080/api/health` |
| JAR do servidor | `./gradlew :server:bootJar` → `server/build/libs/server-1.0.0.jar` |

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

Fase 1: resgate os 5 passageiros pisando na célula deles (Professor +10, Engenheiro +15, Astronauta +20); eles e o inimigo
nascem em lugares sorteados a cada partida. Fase 2: com todos a bordo, volte à plataforma `L` em (0,0); **cada passo agora
gasta 1 de combustível** (os pontos). Colidir com asteroide ou inimigo custa 1 das 3 vidas e empurra a nave de volta à casa
de onde ela veio. Vitória: pousar com combustível > 0.

Modos: **Clássico** (inimigo em patrulha aleatória), **Caçada** (inimigo persegue a nave, 1 casa a cada 2 turnos; ao bater, é repelido para longe) e **Infinito**: cada pouso abre
um novo setor, com as vidas que sobraram e combustível novo; a cada 2 setores o nível sobe (+2 asteroides por nível e +1
inimigo a cada 2 níveis). A campanha acaba ao perder a última vida ou o combustível, e vai para o ranking a soma dos
pontos dos setores concluídos. Detalhes da melhoria em [`docs/melhoria.md`](docs/melhoria.md).

## Online: conta e ranking global (opcional)

Sem conta, o jogo funciona como **convidado**, como na versão-base: o Top 5 fica em `ranking.json`, só neste aparelho.
O servidor está publicado no Render em `https://missao-marte-server.onrender.com` (no plano gratuito, a primeira
chamada depois de um tempo parado pode levar ~1 min):
1. **Menu → Entrar / Cadastrar**: cadastre-se ou faça login. O endereço do servidor não aparece no jogo; para usar
   outro (ex.: `http://localhost:8080` com `./gradlew :server:bootRun`), ponha a URL em `assets/servidor.txt`.
2. Toda partida que pontua continua indo para o ranking local e, além disso, é enviada ao servidor.
3. **Ranking**: abas *Local*, *Global* e *Meu histórico*, sempre de um **modo + dificuldade** escolhidos na tela (cada combinação tem o seu Top 5).

Todas as chamadas são assíncronas (`Gdx.net`): o jogo não trava esperando o servidor, e servidor fora do ar só mostra
um aviso. Endpoints, publicação e limitações estão em [`docs/servidor.md`](docs/servidor.md).

## Estado da verificação

| Item | Situação |
|---|---|
| `./gradlew test` | 105 testes passando: `domain` 54, `core` 36 (lógica de tela sem libGDX), `console` 7, `server` 8 (API com MockMvc + H2) |
| Desktop (`:lwjgl3:run`) | jogado de ponta a ponta no Windows |
| APK de debug | `./gradlew :android:assembleDebug` gera `android-debug.apk` |
| Login, envio de partida e abas do ranking online | testados contra o servidor local e o publicado no Render |
| JAR do desktop | `./gradlew :lwjgl3:dist` gera `MissaoMarte.jar`, testado fora da pasta do projeto |
