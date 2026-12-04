# Instalação

## Pré-requisitos

- JDK 17. `java -version` deve informar a versão 17.
- Android SDK platform 37.1 (`platforms;android-37.1`) e build-tools 37.0.0.
- Um arquivo `local.properties` na raiz do repositório apontando para o SDK, por exemplo `sdk.dir=/home/<usuario>/Android/Sdk`.
- Um aparelho ou emulador Android 8.0 (API 26) ou superior, apenas para executar o app.

## Compilação

`make build` gera o APK debug em `app/build/outputs/apk/debug/app-debug.apk`.

## Testes

`make verify` executa a verificação de formato, o Android Lint, os testes unitários e o build debug. Os testes unitários rodam na JVM com Robolectric, então `make verify` não precisa de aparelho nem emulador.

Para rodar uma parte isolada, use `make lint`, `make test` ou `make build`. `make format` reescreve os fontes Kotlin com ktlint.

## Instalação no aparelho

1. Ative as opções de desenvolvedor e a depuração USB no aparelho.
2. Conecte-o e confirme que `adb devices` o lista.
3. Instale o APK com `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
4. Abra o Fit.me pela gaveta de aplicativos.

Android 8.0 (API 26) é a versão mínima suportada.
