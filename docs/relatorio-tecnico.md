# Relatório técnico — Missão Marte

**Equipe:** João Pedro Nobre Sousa & Paulo Levi Pontes Furtado · 
**Repositório:** https://github.com/jpnobree/missao-marte-evo ·
**GitHub Project:** (https://github.com/users/jpnobree/projects/1) · 
**Servidor publicado:** https://missao-marte-server.onrender.com/api/health

## 1. Visão geral
O Missão Marte saiu de uma aplicação Java de console e virou um jogo gráfico com libGDX que roda no desktop e no
Android com o mesmo código, mais um servidor Spring Boot com contas, histórico e ranking global. O trabalho foi
incremental: as regras foram preservadas e testadas antes de cada mudança, e as alterações intencionais estão
documentadas em `docs/diferencas-em-relacao-a-versao-solid.md`.

| Módulo | Papel | Depende de |
|---|---|---|
| `domain` | regras em Java puro: `Missao`, `Nave`, `PartidaService`, ranking | — |
| `console` | versão de texto | `domain` |
| `core` | telas libGDX (`gdx`) e lógica de tela testável (`apresentacao`) | `domain`, libGDX |
| `lwjgl3` / `android` | lançadores desktop e Android (~20 linhas cada) | `core` |
| `server` | API REST Spring Boot, JPA, H2/PostgreSQL | — (independente do cliente) |

Tudo compila para **Java 17** com o Gradle Wrapper 8.7.

## 2. Arquitetura e decisões
- **Regras fora das telas.** A tela só traduz entrada em `Comando`, chama `SessaoDeJogo` e desenha o resultado:
  ```java
  public Apresentacao executar(Comando comando) {
      if (encerrada) return Apresentacao.NADA;
      ResultadoTurno resultado = servico.jogarTurno(missao, comando.dx(), comando.dy());
      if (resultado == ResultadoTurno.VITORIA && missao.getModo() == ModoDeJogo.INFINITO) {
          missao = servico.proximoSetor(missao);   // a tela só percebe que a missão mudou
          ...
  ```
  Dois testes (`DominioIndependenteDeFrameworkTest` e `ApresentacaoSemLibgdxTest`) leem os `import`s e falham se
  o domínio ou a lógica de tela passarem a depender de libGDX.
- **Ciclo de vida libGDX:** `create` carrega os recursos uma vez (`Recursos`/`AssetManager`); as telas só pegam
  emprestado e não liberam nada; `dispose` do jogo libera batch, formas e assets. Detalhes em `docs/arquitetura.md`.
- **Correções na versão-base**, medidas antes de mudar: missões impossíveis (até 48 % das partidas em mapa pequeno),
  passageiros fora do mapa e nave saindo do mapa.
- **Mudanças intencionais de regra, todas com teste:** passageiros e inimigos nascem em posições sorteadas por todo o
  mapa (sempre alcançáveis, verificado por busca em largura); colisão empurra a nave para a casa anterior em vez de
  mandá-la à base; o perseguidor da Caçada anda a cada 2 turnos e é repelido ao bater (antes 0 % de vitórias);
  o modo Relâmpago deu lugar ao Infinito.
- **Mobile first:** mundo virtual 1280×720 com `FitViewport`; na partida, o mapa ocupa quase toda a altura, com uma
  barra de status no topo e um D-pad translúcido à esquerda.

## 3. Princípios e padrões
| Onde | Princípio / padrão |
|---|---|
| `RankingRepository` ← `ArquivoRankingRepository`, `GdxRankingRepository` | DIP / Repository |
| `SessaoDeJogo` | GRASP Controller, Low Coupling |
| `LayoutDoJogo`, `ApresentadorDeTurno` | Pure Fabrication, SRP |
| `Missao.dentroDoMapa`, `Nave.embarcar` | Information Expert |
| Lançadores entregam o repositório a `MissaoMarteGame` | Injeção de dependência |
| `ModoDeJogo`, `PartidaService.povoar(nivel)` | Open/Closed: o Infinito entrou sem mudar Clássico e Caçada |

## 4. Servidor e integração (Sprint 3)
- `POST /api/auth/cadastro` e `/api/auth/login` devolvem um token aleatório (`SecureRandom`); a senha é guardada
  **só como hash BCrypt** e nunca volta na resposta.
- `POST /api/partidas` (token obrigatório), `GET /api/partidas/minhas` e `GET /api/ranking`, os dois últimos
  filtráveis por modo e dificuldade. Entrada validada com Bean Validation; erros sempre no formato
  `{"status","erro","timestamp"}`; a API usa DTOs, nunca as entidades.
- O cliente usa `Gdx.net` (assíncrono) e devolve as respostas à thread de desenho com `postRunnable`: o jogo não trava.
- O modo convidado e o ranking local continuam; o envio ao servidor é um extra para quem tem conta.
- **Publicação:** Docker no Render, com PostgreSQL gerenciado (`render.yaml`), `PORT`/`DB_*` por variável de ambiente
  e health check em `/api/health`. Sem segredos no código: o app só conhece a URL.

## 5. Android e melhoria (Sprint 4)
- Módulo `android` reaproveitando `core` e `domain`; desktop preservado. Toque: D-pad na tela ou tocar no mapa.
  APK de debug em `apk/MissaoMarte.apk` (Android 8.0+), também publicado nas releases v1.0 e v1.1.
- **Melhoria: modo Infinito.** Cada pouso abre um setor novo com as vidas que sobraram; a cada 2 setores o nível sobe
  (+2 asteroides por nível, +1 inimigo a cada 2 níveis). Usa os pontos de extensão `ModoDeJogo` e `PartidaService`.
  Documentação em `docs/melhoria.md`.
- **Ranking por modo e dificuldade:** cada combinação tem o seu Top 5 (local, global e histórico), e o jogador escolhe qual ver.

## 6. Testes
| Módulo | Testes | O que cobre |
|---|---|---|
| `domain` | 54 | turnos, resgate, combustível, colisão, bordas, sorteio vencível, Caçada, Infinito, ranking por modo, formato JSON |
| `core` | 36 | layout, toque → comando, animação, sessão de jogo, campo de texto, independência de libGDX |
| `console` | 7 | partidas completas com entrada roteirizada |
| `server` | 8 | cadastro/login, hash, token obrigatório, validação, histórico, ranking ordenado e filtrado (MockMvc + H2) |

`./gradlew test`: **105 testes, 0 falhas**. Sem teste automatizado: as telas `gdx` e os lançadores, porque dependem
de OpenGL/Android. Foram validados manualmente no Windows (desktop e JAR fora da pasta do projeto) e
[[modelo do celular / versão do Android]].

## 7. Limitações conhecidas
1. O servidor confia na pontuação enviada pelo cliente: não roda a lógica do jogo para verificar se ela é legítima.
2. O plano gratuito do Render hiberna sem uso (cerca de 1 min para acordar), e o PostgreSQL gratuito expira.
3. Partida feita offline não é reenviada depois; ela fica só no ranking local.
4. O APK é de debug (chave de debug da máquina que compilou); não serve para a Play Store.
5. Telas sem testes automatizados; não há música de fundo nem gesto de deslizar.

Lista completa em `docs/arquitetura.md` e `docs/servidor.md`.

## 8. Retrospectiva
**O que funcionou bem**
- Separar regra, lógica de tela e desenho desde o início: o mesmo `PartidaService` serviu ao console, ao desktop e ao
  Android, e as mudanças de regra foram feitas com teste antes de tocar nas telas.
- Medir os defeitos da versão-base antes de corrigir deu argumentos concretos para cada mudança.
- Publicar o servidor cedo revelou problemas reais: nome do `Dockerfile` com minúscula, banco que sumia a cada deploy
  e tempo de espera curto demais para o servidor acordar.

**O que poderia ter sido melhor**
- Commits grandes e concentrados no fim; o histórico não mostra bem a evolução por sprint.
- Issues e quadro Kanban atualizados depois do trabalho, e não durante.
- A interface foi redesenhada várias vezes (menu, conta, HUD); um protótipo para celular desde o começo teria evitado retrabalho.

**O que faríamos com mais tempo**
- Validar a partida no servidor (reenviar os comandos e recalcular a pontuação).
- Dar mais tensão à fase 2 (combustível mais curto) e um tutorial de primeira partida dentro do jogo.
- APK de release assinado e publicação contínua (CI rodando `./gradlew test` a cada push).

## 9. Participação dos integrantes
| Integrante | Principais entregas | Issues / PRs | Commits |
|---|---|---|---|
| [[nome]] | [[ ]] | [[ ]] | [[ ]] |
