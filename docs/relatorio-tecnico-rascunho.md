# Relatório técnico — Missão Marte (rascunho)

> Rascunho com o que já é verdade no repositório. **Troque os trechos entre `[[ ]]`** por informação real da equipe e
> acrescente os resultados de quando vocês rodarem os comandos. Mantenha em 2–4 páginas.

**Equipe:** [[nomes]] · **Repositório:** [[link]] · **GitHub Project:** [[link]]

## 1. Arquitetura e decisões
O jogo foi dividido em módulos Gradle: `domain` (regras em Java puro), `console`, `core` (libGDX compartilhado),
`lwjgl3` (desktop) e `android`. As regras do jogo (`PartidaService`, `Missao`, `Nave`…) não importam libGDX nem Android — um teste
(`DominioIndependenteDeFrameworkTest`) lê os `import`s e falha se isso mudar. A tela só traduz entrada em `Comando`, chama
`SessaoDeJogo` e desenha o resultado.

Decisão: manter as classes da versão SOLID e corrigir três defeitos medidos (missões impossíveis em 19–48 % das partidas de mapa 3–5,
passageiros fora de mapas pequenos e nave saindo do mapa). Detalhes e números em `docs/diferencas-em-relacao-a-versao-solid.md`.

Exemplo de código: [[trecho de `SessaoDeJogo.executar` ou de `PartidaService.novaMissao`, 8–12 linhas]].

## 2. Princípios e padrões aplicados
- **DIP / Repository:** `RankingRepository` com `ArquivoRankingRepository` (console) e `GdxRankingRepository` (desktop/Android).
- **GRASP Controller:** `SessaoDeJogo`. **Information Expert:** `Missao.dentroDoMapa`, `Nave.embarcar`. **Pure Fabrication:** `LayoutDoJogo`, `ApresentadorDeTurno`.
- **Injeção de dependência:** os lançadores entregam o repositório a `MissaoMarteGame`.
- Onde ficam as regras e por que isso ajudou: a mesma `PartidaService` roda no console, no desktop e no Android.

## 3. Testes
| Módulo | Quantidade | O que cobre |
|---|---|---|
| `domain` | 39 | turnos, resgate, combustível, colisão, bordas, ranking, formato JSON, "toda missão gerada é vencível" |
| `core` | 31 | layout, toque→comando, animação, sessão de jogo, configuração do menu |
| `console` | 7 | partida completa com entrada roteirizada |

Resultado de `./gradlew test` na máquina da equipe: [[colar o resumo]]. O que **não** tem teste automatizado: as telas
(`gdx`) e os lançadores, porque dependem de OpenGL/Android; foram validados manualmente em [[dispositivos/SO]].

## 4. Dificuldades, limitações e melhorias futuras
- [[dificuldades reais que vocês tiveram]]
- Limitações: ver `docs/arquitetura.md` (seção "Limitações conhecidas"); servidor e ranking global: [[situação]].
- Melhorias: [[o que fariam com mais tempo]]

## 5. Participação dos integrantes
| Integrante | Issues / PRs | Commits |
|---|---|---|
| [[nome]] | [[ ]] | [[ ]] |
