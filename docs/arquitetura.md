# Arquitetura da versão libGDX

```mermaid
flowchart TB
    subgraph plataformas
      L[lwjgl3: Lwjgl3Launcher] --> C
      A[android: AndroidLauncher] --> C
      K[console: Main] --> D
    end
    C["core<br/>gdx: telas, recursos, entrada<br/>apresentacao: layout, comandos, sessão (sem libGDX)"] --> D
    D["domain<br/>model · service (PartidaService) · repository"]
```

`domain` não sabe que existe libGDX, Android ou terminal. Dois testes vigiam isso lendo os `import`s:
`DominioIndependenteDeFrameworkTest` (domain) e `ApresentacaoSemLibgdxTest` (core).

## Ciclo de vida libGDX e onde cada coisa acontece

| Callback | Quando | O que o jogo faz |
|---|---|---|
| `create()` | uma vez, com o contexto OpenGL pronto | `MissaoMarteGame` carrega recursos (`Recursos.carregar`), cria `SpriteBatch`/`ShapeRenderer`, abre `MenuScreen` |
| `render()` → `Screen.render(delta)` | todo quadro (~60/s) | a tela atual anima, desenha e (nunca) decide regra |
| `resize(w,h)` | janela muda / celular gira | `FitViewport` 1280×720 reajusta, com barras nas sobras |
| `pause()` / `resume()` | app vai/volta ao segundo plano (Android) | nada a salvar: o ranking já é gravado ao vencer; o `AssetManager` recarrega texturas se o contexto GL se perder |
| `hide()` | tela deixa de ser a atual | remove o `InputProcessor` |
| `dispose()` | app fecha | `MissaoMarteGame.dispose` libera `ShapeRenderer`, `SpriteBatch` e `Recursos` (→ `AssetManager.dispose`: texturas, fonte, sons) |

**Posse dos recursos:** quem cria, libera. As telas só pegam emprestado (`Recursos.imagem(...)`, `fonte()`, `tocar(...)`) e não
têm nada para liberar; por isso trocar de tela não vaza memória. Texturas, fonte e sons carregam uma vez só.

## Separação regra × apresentação × plataforma

| Camada | Pacote | Exemplo | Testável sem janela? |
|---|---|---|---|
| Regra | `domain` | `PartidaService.jogarTurno` | sim (`PartidaServiceTest`) |
| Lógica de tela | `core/.../apresentacao` | `LayoutDoJogo` (grade ↔ pixels, toque → comando), `SessaoDeJogo` (comando → regra → mensagem/efeito), `AnimadorDePosicao`, `ConfiguracaoDePartida` | sim (36 testes) |
| Desenho e entrada | `core/.../gdx` | `JogoScreen`, `MenuScreen`, `Recursos`, `GdxRankingRepository` | não (precisa de OpenGL) |
| Plataforma | `lwjgl3`, `android` | `Lwjgl3Launcher`, `AndroidLauncher` | não |

Fluxo de um passo: tecla/toque → `JogoScreen` → `Comando` → `SessaoDeJogo.executar` → `PartidaService.jogarTurno` →
`ResultadoTurno` → `ApresentadorDeTurno` (mensagem + `Efeito`) → a tela toca o som, dispara o clarão e anima os sprites.
A regra anda na hora; só o desenho desliza (`AnimadorDePosicao`).

## Como desktop e Android reutilizam código

Os módulos `lwjgl3` e `android` têm cada um uma classe (~20 linhas) que cria `MissaoMarteGame` com o repositório de ranking certo.
Todo o resto (telas, regras, recursos) está em `core` e `domain`. O que muda por plataforma:

| Aspecto | Desktop | Android |
|---|---|---|
| Entrada | teclado, mouse | toque (D-pad na tela, toque no mapa), tecla Voltar |
| Nome do piloto | digitado no teclado | caixa de texto do sistema (`Gdx.input.getTextInput`) |
| Ranking | `ranking.json` no diretório de trabalho | `ranking.json` no armazenamento privado do app (`Gdx.files.local`) |
| Tela | janela redimensionável | paisagem, tela cheia imersiva |

## Padrões e princípios (nas classes novas)

| Onde | Princípio/padrão | Por quê |
|---|---|---|
| `RankingRepository` ← `ArquivoRankingRepository`, `GdxRankingRepository` | DIP / Repository | `PartidaService` não sabe se o ranking está em arquivo comum ou no armazenamento do Android |
| `SessaoDeJogo` | GRASP Controller + Low Coupling | a tela chama um objeto e não conhece `Missao.moverNave` etc. |
| `LayoutDoJogo`, `ApresentadorDeTurno` | Pure Fabrication / SRP | contas de tela e textos fora das classes que desenham |
| `Recursos` | dono único dos recursos | evita carregar duas vezes e facilita o `dispose` |
| `MissaoMarteGame` recebe o repositório pelo construtor | Injeção de dependência | cada plataforma entrega o seu |

## Limitações conhecidas

1. `Recursos.imagemDoPassageiro` usa `instanceof` por tipo: um passageiro novo sem sprite cai no do professor. Melhor: um método
   `getSprite()` na hierarquia, mas isso mistura apresentação ao modelo.
2. `Missao` expõe listas mutáveis (herdado) — os testes e `SessaoDeJogo` dependem disso para montar cenários.
3. O servidor confia na pontuação enviada pelo cliente (ver `docs/servidor.md`, seção Limitações).
4. `Missao.getDuracaoSegundos` usa o relógio do sistema; um `Clock` injetável facilitaria testar o tempo.
5. Não há música de fundo, nem toque de deslizar (só tocar), nem teste automatizado das telas (dependem de OpenGL).
