# O que mudou em relação a `src/solidexercicio10` (e por quê)

As classes de `model`, `service` e `repository` foram trazidas como estavam (só mudou o pacote para
`br.edu.unifor.missaomarte`). Três regras foram corrigidas porque, na versão gráfica, deixavam o jogo injogável.
Os números abaixo vêm de uma execução do `PartidaService` original com 5000 sementes por célula da tabela.

## 1. Missões impossíveis (asteroide em cima de passageiro)

`novaMissao` sorteava os asteroides em qualquer célula, inclusive sobre um passageiro. Como colidir devolve a nave à base
**antes** do resgate, o passageiro sob o asteroide nunca podia ser resgatado.

| Dificuldade | mapa 3 | mapa 5 | mapa 8 |
|---|---|---|---|
| Fácil | 42,4 % | 19,6 % | 8,9 % |
| Médio | 28,0 % | 12,1 % | 5,4 % |
| Difícil | 48,2 % | 23,2 % | 10,4 % |

(parcela das partidas em que ao menos um passageiro ficava sob um asteroide). **Correção:** os asteroides são sorteados
entre as células livres (sem a plataforma, os passageiros, o inimigo inicial e sem repetir célula).
Teste: `PartidaServiceTest.asteroidesNuncaCobremPassage...` (1000 sementes × 6 tamanhos × 3 dificuldades) e
`todaMissaoGeradaPodeSerVencidaSemInimigos` (um caminho mínimo — BFS — resgata todos e volta, em 2700 missões).

## 2. Passageiros fora do mapa

Os passageiros e o inimigo nascem em posições fixas (até ±3). Com tamanho de mapa 1, **100 % dos passageiros ficavam fora do
mapa**. **Correção:** `novaMissao` exige tamanho entre 3 e 50 (`IllegalArgumentException` fora disso); o console pergunta de
novo até receber um valor válido e o menu gráfico oferece 3 a 8.

## 3. A nave saía do mapa

Só o inimigo era limitado pelas bordas; `Nave.mover` não. No console a nave sumia do desenho; na tela gráfica ela sairia da
área do mapa. **Correção:** andar contra a borda vira um turno sem movimento (não conta movimento nem combustível; os
inimigos ainda andam).

## Outras mudanças pequenas

- `JogoConsole` não lança mais `NoSuchElementException` se a entrada acabar no meio de uma pergunta (encerra com mensagem).
- `RankingJson` (novo) concentra o formato do `ranking.json`: escapa aspas/barras no nome (antes as aspas eram apagadas) e
  continua lendo o arquivo antigo do repositório, inclusive a linha com dois objetos colados.
- `ArquivoRankingRepository` (console) e `GdxRankingRepository` (desktop/Android) usam o mesmo `RankingJson`.

## Mantido como estava (de propósito)

Combustível só na fase de pouso; inimigo se move em qualquer das 8 direções (ou fica parado); pontuação por tipo;
`ranking.json` em linhas.

## Mudado depois

Passageiros e inimigo nascem em lugares sorteados (antes eram fixos). Colisão empurra a nave de volta à casa de onde veio, em
vez de levá-la à base: na fase de pouso, voltar à base sem pousar deixava a nave parada no centro.

**Caçada vencível.** Medido com um robô que joga 1.000 partidas por combinação: 0 % de vitórias em todas as
dificuldades e tamanhos (Clássico: ~99 %). O perseguidor andava na diagonal a cada turno e sempre alcançava a nave, e
depois de bater voltava para a casa de onde veio, muitas vezes a de um tripulante, que ficava impossível de resgatar.
Agora ele anda 1 casa a cada 2 turnos, sem diagonal (`Missao.PASSO_DO_CACADOR`), e quem bate na nave é repelido para o
canto do mapa mais longe dela. Resultado: 96 % a 99,8 % de vitórias do robô, conforme o tamanho do mapa.
