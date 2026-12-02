# Rodando no Android

## Pré-requisitos
1. **Android Studio** (recomendado) ou apenas o **Android SDK** com *Platform 34* e *Build-Tools*.
2. JDK 17 (o Android Studio já traz um).
3. Dispositivo com Android 8.0+ (API 26+) com *Depuração USB* ligada, ou um emulador (AVD) criado no Android Studio.

## Pelo Android Studio
1. *File → Open* e escolha a pasta raiz do repositório. Aguarde o *Gradle sync*.
2. O módulo `android` só aparece se o SDK for encontrado: o Android Studio cria o `local.properties` sozinho; pela linha de comando
   defina `ANDROID_HOME` ou crie `local.properties` com `sdk.dir=/caminho/do/sdk`.
3. Escolha a configuração `android`, o dispositivo e clique em *Run*.

## Pela linha de comando
```bash
export ANDROID_HOME=$HOME/Android/Sdk      # ajuste o caminho
./gradlew :android:assembleDebug           # gera android/build/outputs/apk/debug/android-debug.apk
./gradlew :android:installDebug            # instala no dispositivo/emulador conectado
adb shell am start -n br.edu.unifor.missaomarte/br.edu.unifor.missaomarte.android.AndroidLauncher
```

## Como o jogo se adapta ao celular
- **Paisagem** fixa (`sensorLandscape`) e tela cheia imersiva; o mundo virtual 1280×720 se ajusta a qualquer proporção (barras escuras).
- **Controles por toque:** D-pad translúcido à esquerda do mapa (botões de 96×96 unidades, mais o central para esperar) e, alternativamente, tocar no mapa
  para a nave andar na direção do ponto.
- Botão **Voltar** do Android volta ao menu (`setCatchKey(Input.Keys.BACK, true)`).
- **Ranking** no armazenamento privado do app; apagar os dados do app apaga o ranking.

## Evidência para a avaliação
Anexe ao relatório: print do jogo no celular/emulador, o caminho do APK gerado e a versão do Android usada. Se não houver SDK
disponível, registre isso e use a execução desktop como evidência alternativa (o enunciado permite).

## Problemas comuns
| Sintoma | Causa provável |
|---|---|
| Módulo `android` não aparece | falta `ANDROID_HOME`/`local.properties` (veja acima) |
| `UnsatisfiedLinkError` ao abrir | as bibliotecas nativas não foram copiadas: rode `./gradlew :android:copyAndroidNatives` e confira `android/libs/<abi>/*.so` |
| `Unsupported class file major version` | Gradle rodando com JDK diferente de 17 |
| Sem som | ligue o "Som" no menu (a preferência fica salva) |
