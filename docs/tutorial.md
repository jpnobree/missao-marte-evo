# Tutorial — do zero até jogar (e demonstrar) o Missão Marte

Passo a passo para quem acabou de clonar o repositório. No Windows, troque `./gradlew` por `.\gradlew.bat`.

## 1. Preparar a máquina
1. Instale o **JDK 17** ou mais novo ([Adoptium Temurin](https://adoptium.net)) e confira com `java -version`.
2. Clone o repositório:
   ```bash
   git clone https://github.com/jpnobree/missao-marte-evo.git
   cd missao-marte-evo
   ```
3. Não é preciso instalar o Gradle: o Wrapper baixa a versão certa (8.7) na primeira execução.

## 2. Rodar os testes
```bash
./gradlew test
```
Devem passar 103 testes (`domain`, `core`, `console` e `server`). Sem o Android SDK, o módulo `android` é ignorado e o
resto funciona normalmente (aparece um aviso no início do build).

## 3. Jogar
| Versão | Comando |
|---|---|
| Console (versão de texto) | `./gradlew :console:run --console=plain` |
| Gráfica no desktop | `./gradlew :lwjgl3:run` |
| JAR para levar a outro PC | `./gradlew :lwjgl3:dist`, depois `java -jar lwjgl3/build/libs/MissaoMarte.jar` (ou `MissaoMarte.bat` na mesma pasta) |

**No jogo:**
1. No menu, digite o nome do piloto e escolha **modo**, **dificuldade** e **tamanho do setor** no cartão da direita.
2. **Iniciar missão.**
3. **Fase 1:** passe pelos 5 tripulantes. Andar não gasta combustível.
4. **Fase 2:** com todos a bordo, volte à estação **L**. Cada passo gasta 1 de combustível.
5. Asteroides e inimigos tiram 1 das 3 vidas e empurram a nave de volta à casa anterior.

**Controles:** setas/WASD ou D-pad da tela; Espaço (ou centro do D-pad) espera um turno; M liga o som; Esc volta ao menu.

## 4. Conta e ranking global
O jogo já aponta para o servidor publicado no Render; não há nada a configurar.
1. **Menu → Entrar / Cadastrar**: crie uma conta (usuário de 3 a 12 caracteres: letras, números, `_` ou `-`; senha de 4 a 64 caracteres).
2. Jogue uma partida que pontue. Ela vai para o ranking local e para o servidor.
3. **Menu → Ranking**: escolha a aba (*Local*, *Global*, *Meu histórico*) e o **modo + dificuldade**.

A primeira chamada depois de o servidor ficar parado pode levar cerca de 1 minuto ("Carregando servidor...").

### Usando o servidor local em vez do Render
```bash
./gradlew :server:bootRun                 # sobe em http://localhost:8080
curl http://localhost:8080/api/health     # {"status":"ok"}
```
Crie `assets/servidor.txt` contendo `http://localhost:8080` (no emulador Android, `http://10.0.2.2:8080`) e abra o jogo de
novo. Apague o arquivo para voltar ao Render. Detalhes da API em [`servidor.md`](servidor.md).

## 5. Android
- **Só instalar:** copie [`apk/MissaoMarte.apk`](../apk/MissaoMarte.apk) para o celular (Android 8.0+), permita
  "fontes desconhecidas" e instale.
- **Compilar:** com o Android SDK instalado, `./gradlew :android:assembleDebug` gera
  `android/build/outputs/apk/debug/android-debug.apk`. Passo a passo e problemas comuns em [`android.md`](android.md).

## 6. Roteiro sugerido para a demonstração (≈ 5 min)
1. Minutos antes: abra o jogo e entre em **Ranking → Global** para acordar o servidor.
2. `./gradlew test`, mostrando os testes passando, incluindo os do servidor.
3. Console: uma jogada rápida com `:console:run` (mesmas regras do domínio).
4. Desktop: uma partida no **Clássico** até pousar, mostrando o HUD, a fase 2 e o combustível.
5. Melhoria: o modo **Infinito**, que abre o setor seguinte e sobe de nível a cada 2 setores.
6. Online: login, partida enviada e ranking **Global** filtrado por modo e dificuldade.
7. Android: o mesmo jogo no celular com o D-pad de toque.
