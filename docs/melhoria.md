# Melhoria da Sprint 4: modo Infinito (campanha)

## O que é
Novo modo de jogo, escolhido no menu ao lado de Clássico e Caçada. Ele substitui o antigo modo Relâmpago.
- Ao pousar, a nave não encerra a partida: começa um **novo setor**, com passageiros, asteroides e inimigos sorteados de novo.
- As **vidas passam** de um setor para o outro (não são repostas). O combustível recomeça.
- A cada **2 setores o nível sobe** (`PartidaService.SETORES_POR_NIVEL`):
  - +2 asteroides por nível;
  - +1 inimigo a cada 2 níveis.

  | Setores | Nível | Asteroides | Inimigos |
  |---|---|---|---|
  | 1–2 | 1 | o normal da dificuldade | 1 |
  | 3–4 | 2 | +2 | 1 |
  | 5–6 | 3 | +4 | 2 |
  | 7–8 | 4 | +6 | 2 |
- **Fim da campanha:** quando a nave perde a última vida ou fica sem combustível. Vai para o ranking (local e global) a soma
  dos pontos dos setores concluídos, com os movimentos e o tempo da campanha inteira.

## Pontos de extensão usados
- **`ModoDeJogo`**: o enum já existia para Clássico e Caçada; ganhou `INFINITO`.
- **`PartidaService`**:
  - `novaMissao` passou a montar o mapa num método comum, `povoar`, que recebe o nível;
  - `proximoSetor(Missao)` cria o setor seguinte;
  - `nivelDoSetor` diz o nível.
- **`Missao`**:
  - `continuarDe(anterior)` soma os totais da campanha;
  - `getPontuacaoFinal`, `getMovimentosTotais` e `getResgatadosTotais` alimentam o ranking;
  - a `Nave` ganhou um construtor que recebe as vidas.
- **`SessaoDeJogo`** (lógica de tela sem libGDX): ao vencer no Infinito, troca a missão pelo próximo setor. A
  `JogoScreen` só percebe que a missão mudou e refaz as animações.

## Testes
Em `PartidaServiceTest`:
- `proximoSetorContinuaACampanha`: vidas mantidas, combustível novo, pontos e movimentos somados;
- `aCadaDoisSetoresADificuldadeSobe`: asteroides e inimigos por nível;
- `setoresAvancadosNoMapaMinimoContinuamVenciveis`: 40 setores no mapa 7×7, e os passageiros continuam alcançáveis;
- `soOInfinitoTemSetorSeguinte`;
- `rankingDoInfinitoGuardaOTotalDaCampanha`.

Em `SessaoDeJogoTest`:
- `noInfinitoPousarAbreOProximoSetorEQuedaRegistraACampanha`.

## O comportamento anterior continua
Os testes antigos de Clássico e Caçada continuam passando sem mudança, e os dois modos montam o mapa como antes (nível 1).

**Alterações intencionais**, documentadas em `docs/diferencas-em-relacao-a-versao-solid.md`, todas com testes:
- o modo Relâmpago saiu;
- passageiros e inimigo nascem em lugares sorteados;
- colisão empurra a nave para a casa anterior, em vez de mandá-la para a base.

**Ranking:** cada modo + dificuldade tem o seu Top 5 (local, global e histórico); o jogador escolhe qual ver. Assim uma campanha longa do Infinito não empurra as partidas do Clássico para fora. Registros locais antigos, sem modo, contam como Clássico.
