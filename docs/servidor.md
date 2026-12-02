# Servidor (Spring Boot): contas, histórico e ranking global

Módulo `server`, independente do jogo (não importa `core` nem `domain`). API REST com Spring Boot 3, JPA e H2.

## Rodar localmente

```bash
./gradlew :server:bootRun          # sobe em http://localhost:8080
curl http://localhost:8080/api/health
```

No jogo: **menu → Entrar / Cadastrar**. O jogo já sabe o endereço do servidor publicado e **nunca o mostra** ao
jogador: enquanto espera uma resposta, só aparece "Carregando servidor...".

Para apontar para outro servidor (ex.: testar com o local), crie `assets/servidor.txt` com a URL, sem mudar código:

| Onde o jogo roda | Conteúdo de `assets/servidor.txt` |
|---|---|
| Desktop | `http://localhost:8080` |
| Emulador Android | `http://10.0.2.2:8080` (`10.0.2.2` é o `localhost` do PC visto de dentro do emulador) |
| Celular real | `http://<IP-do-PC-na-rede>:8080` (mesma rede; libere a porta no firewall) |

Sem esse arquivo, vale `https://missao-marte-server.onrender.com`. O app não carrega nenhum segredo: só a URL e o
token da sessão de quem fez login.

O APK de **debug** aceita HTTP sem TLS (`android/src/debug/AndroidManifest.xml`) para funcionar com o servidor local. O APK de
**release** só aceita HTTPS. Para usar o release, publique o servidor atrás de HTTPS.

## Endpoints

| Método e rota | Autenticação | O que faz |
|---|---|---|
| `GET /api/health` | não | verificação de saúde: `{"status":"ok"}` |
| `POST /api/auth/cadastro` | não | `{"usuario","senha"}` → `201 {"usuario","token"}`; `409` se o nome já existe |
| `POST /api/auth/login` | não | `{"usuario","senha"}` → `200 {"usuario","token"}`; `401` se usuário/senha não conferem |
| `POST /api/partidas` | `Authorization: Bearer <token>` | registra uma partida e devolve a partida salva (`201`) |
| `GET /api/partidas/minhas?modo=&dificuldade=` | `Bearer` | as 10 últimas partidas de quem está logado (filtradas por modo e dificuldade, se informados) |
| `GET /api/ranking?modo=&dificuldade=` | não | Top 10 global daquele modo e dificuldade (pontos desc., depois menor tempo e menos movimentos); sem os parâmetros, de todos |

Erros sempre vêm no mesmo formato: `{"status":400,"erro":"mensagem","timestamp":"..."}`.

Validação (`PartidaRequest`, `AuthRequest`):
- **Usuário:** 3 a 12 caracteres, só letras, números, `_` e `-`.
- **Senha:** 4 a 64 caracteres.
- **Pontos:** de 1 a 10000.
- **Dificuldade:** `FACIL`, `MEDIO` ou `DIFICIL`.
- **Modo:** `CLASSICO`, `CACADA` ou `INFINITO`. `RELAMPAGO` também é aceito, para manter válidas as partidas salvas antes da troca do modo.
- **Corpo:** JSON malformado também recebe `400` no formato acima.

## Segurança

- A senha é guardada só como hash **BCrypt** (`AuthService`). Nenhuma resposta devolve a senha nem o hash; o teste
  `ApiTest.senhaFicaSoComoHashENuncaVoltaNaResposta` confere isso.
- O token é aleatório (32 bytes de `SecureRandom`, Base64 URL). Cada login gera um token novo e invalida o anterior.
- As respostas usam DTOs (`PartidaResponse`, `AuthResponse`), nunca as entidades JPA.

## Publicação no Render

O repositório já vem pronto: `Dockerfile` (na raiz, compila o servidor dentro da imagem), `server/entrypoint.sh` e o
blueprint `render.yaml`, que cria o servidor e um **PostgreSQL gratuito** para os dados não sumirem a cada deploy.

1. Envie o projeto para o GitHub (com `Dockerfile`, `render.yaml`, `.dockerignore` e `server/entrypoint.sh`).
2. No [Render](https://render.com): **New → Blueprint**, escolha o repositório e confirme. Ele cria
   `missao-marte-server` (web, Docker) e `missao-marte-db` (Postgres) e liga um ao outro sozinho.
3. Quando o deploy ficar verde, abra `https://<seu-servico>.onrender.com/api/health` → `{"status":"ok"}`.
4. Se o nome do serviço for outro, ponha a URL em `assets/servidor.txt` (ou em `URL_PADRAO`, em `ClienteServidor`).

| Variável de ambiente | Padrão | Para que serve |
|---|---|---|
| `PORT` | `8080` | porta HTTP (o Render injeta sozinho) |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | — | vêm do Postgres pelo `render.yaml`; o `entrypoint.sh` monta `DB_URL` com eles |
| `DB_URL` | H2 em arquivo | usado quando não há `DB_HOST` (rodar local ou sem Postgres) |
| `DB_USER` / `DB_PASSWORD` | `sa` / vazio | credenciais do banco; no Render vêm do Postgres, nunca ficam no código |

- **Verificação de saúde:** `GET /api/health` (já configurado no `render.yaml`).
- **Plano gratuito:** o serviço "dorme" após ~15 min sem uso e leva cerca de 1 min para acordar; por isso o jogo
  espera até 75 s por resposta. O Postgres gratuito do Render expira depois de um período (veja o painel); para uma
  entrega longa, renove ou use um plano pago.
- **Sem Postgres** (só o serviço web): funciona com H2, mas o disco do plano gratuito é efêmero e o banco some a cada
  deploy ou reinício.
- **Docker local:** `docker build -t missao-marte-server .` e `docker run -p 8080:8080 missao-marte-server`.
- **Sem Docker:** `./gradlew :server:bootJar` e `java -jar server/build/libs/server-1.0.0.jar` (Java 17+).

## Testes

`./gradlew :server:test` roda `ApiTest` (MockMvc, H2 em memória). Os testes cobrem:
- health;
- cadastro com hash;
- login e token novo;
- senha errada → `401`;
- nome repetido → `409`;
- validação → `400`;
- JSON malformado → `400`;
- token obrigatório;
- histórico só do próprio jogador;
- ranking ordenado e sem dados de login.

## Limitações (registre no relatório)

1. **O servidor não executa a lógica do jogo.** Ele aceita a pontuação que o cliente envia, dentro dos limites da
   validação. Um cliente modificado, ou um `curl` com um token válido, pode registrar qualquer pontuação de 1 a 10000. Para
   evitar isso, o cliente precisaria mandar a semente e a sequência de comandos da partida, e o servidor reproduziria a
   partida com o `domain` antes de aceitar.
2. **O token não expira.** Ele só é trocado no próximo login, e não há logout no servidor: "Sair da conta" apaga o token só no aparelho.
3. **O token fica nas preferências do aparelho em texto puro** (`Preferences` do libGDX). Isso é aceitável para o trabalho,
   mas não para produção.
4. **Sem limite de tentativas de login** (rate limiting) e sem HTTPS próprio: em produção, o HTTPS fica a cargo do serviço de hospedagem.
5. **H2 em arquivo**, com um processo só: não escala para várias instâncias, e veja acima a questão do disco efêmero.
6. **Partida feita offline não é reenviada.** O ranking local sempre grava; o envio ao servidor acontece uma vez, no fim
   da partida, e não há fila para tentar de novo.
