# Issues sugeridas (para o GitHub Project)

Cada issue precisa de **responsável**, milestone (Sprint), critérios de aceite e só vai para *Concluído* depois de revisada
por **outro** integrante. Marque o que já está pronto neste pacote como *Em revisão* (alguém da equipe precisa rodar e validar).

## Sprint 1 — Gradle e organização (03–08/11) — quase tudo coberto por este pacote
| Título | Critério de aceite | Estado |
|---|---|---|
| Migrar o console para Gradle multi-módulo | `./gradlew :console:run` e `./gradlew test` funcionam em outra máquina | em revisão |
| Testes JUnit 5 do domínio | `PartidaServiceTest`, `InimigoETipoTest`, `RankingTest` passando | em revisão |
| Registrar problemas do jogo atual | `docs/diferencas-em-relacao-a-versao-solid.md` | em revisão |

## Sprint 2 — libGDX desktop (09–15/11)
| Título | Critério de aceite | Estado |
|---|---|---|
| Módulos `core` e `lwjgl3`, ciclo de vida | `./gradlew :lwjgl3:run` abre o menu | em revisão (precisa rodar) |
| Mapa, sprites, animação e HUD | partida jogável de ponta a ponta no desktop | em revisão (precisa rodar) |
| Entrada por teclado e mouse | WASD/setas, espaço, M, Esc | em revisão (precisa rodar) |
| Áudio e liberação de recursos | sons tocam; `Recursos.dispose` chamado no `dispose` do jogo | em revisão (precisa rodar) |
| Lógica de tela sem libGDX + testes | `LayoutDoJogo`, `SessaoDeJogo` etc. com testes | em revisão |

## Sprint 3 — Servidor e ranking global (16–22/11) — **não feito neste pacote**
| Título | Critério de aceite |
|---|---|
| Módulo `server` Spring Boot (REST), independente do cliente | sobe com `./gradlew :server:bootRun`, não importa `core` |
| Cadastro e login (senha com hash BCrypt, token) | senha nunca em texto puro nem em log |
| Persistência JPA + H2 de usuários e partidas | testes de repositório |
| Endpoints de partida, histórico e ranking global com DTOs e validação | respostas de erro padronizadas; sem entidade JPA exposta |
| Cliente HTTP no `core` sem travar a thread gráfica | usar `Net.sendHttpRequest` do libGDX (assíncrono); servidor fora do ar não derruba o jogo |
| Preservar modo convidado e ranking local | `RankingRepository` composto: remoto quando logado, local caso contrário |
| Documentar limitação | o servidor não valida a pontuação enviada pelo cliente |

## Sprint 4 — Android e melhoria (23–29/11)
| Título | Critério de aceite | Estado |
|---|---|---|
| Módulo `android` reutilizando `core` | `./gradlew :android:assembleDebug` gera APK; desktop continua rodando | em revisão (precisa rodar) |
| Controles por toque | D-pad na tela + toque no mapa | em revisão (precisa rodar) |
| Endereço do servidor configurável | campo no menu, sem segredo no app | pendente (depende da Sprint 3) |
| Melhoria própria (escolher uma) | ideias baratas: novo tipo de passageiro (só `Passageiro` + sprite), inimigo perseguidor, campanha de 3 mapas, skin da nave. Com testes e sem quebrar o comportamento anterior | pendente |
| Servidor preparado para publicação | variáveis de ambiente, porta, health check, persistência | pendente (depende da Sprint 3) |

## Sprint 5 — Fechamento (30/11–03/12)
| Título | Critério de aceite |
|---|---|
| Congelar funcionalidades e estabilizar | só correções que impeçam a demonstração |
| Revisar README e comandos em outra máquina | alguém que não escreveu roda tudo a partir do README |
| Relatório técnico (2–4 páginas) | usar `docs/relatorio-tecnico-rascunho.md` |
| Ensaiar a apresentação (10–15 min) | jogo + servidor + melhoria; plano B com evidências se algo falhar |
| Retrospectiva e Kanban encerrado | itens não verificados documentados |
