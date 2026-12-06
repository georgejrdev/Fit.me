# Instalação

## Pré-requisitos

- JDK 21. `java -version` deve informar a versão 21.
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

## Instalação de um APK de release

A [página de Releases](https://github.com/georgejrdev/Fit.me/releases) tem o APK instalável de cada
versão, sem Android Studio e sem etapa de compilação.

1. Baixe `fitme-X.Y.Z.apk` e `fitme-X.Y.Z.apk.sha256` da release.
2. Opcionalmente, confira o download. Na pasta com os dois arquivos:
   `sha256sum -c fitme-X.Y.Z.apk.sha256` deve imprimir `OK`.
3. Abra o APK no aparelho e permita que o navegador ou o gerenciador de arquivos instale apps
   desconhecidos quando o Android pedir.
4. Confirme a instalação. Se o Fit.me já estiver instalado, a nova versão substitui a anterior e
   mantém as refeições e as metas.

As releases são assinadas com a mesma chave e cada uma tem um `versionCode` maior, então a
atualização instala sobre o APK anterior. Voltar para uma release antiga não é uma atualização: o
Android recusa um `versionCode` menor, então o downgrade exige desinstalar, o que apaga os dados,
a menos que um backup do Android os restaure.

As instruções de compilação acima são para desenvolvimento; use um APK de release em um aparelho
que deve manter seus dados.
