[README](../../../README.md) | Português | [English](../en/README.md)

# Fit.me

O Fit.me é um aplicativo Android offline para registrar refeições e acompanhar o consumo diário em relação a metas pessoais de oito nutrientes. Tudo fica no aparelho: não há conta, sincronização, e o app não declara a permissão `INTERNET`.

## Guia

- [Instalação](installation.md)
- [Uso](usage.md)
- [Decisões de design](../../design/DESIGN.md)
- [Especificação](../../spec/SPEC.md)

## Stack

- Kotlin com Jetpack Compose (componentes Material 3) e um tema próprio do Figma (Source Serif 4, monocromático)
- MVVM com um `AppContainer` manual em um único módulo `:app`
- Room (SQLite) com KSP para persistência
- Gradle 9.8.1, AGP 9.4.1, JDK 21

## Requisitos

- JDK 21
- Android SDK platform 37.1 (`platforms;android-37.1`) e build-tools 37.0.0
- Um aparelho ou emulador Android 8.0 (API 26) ou superior para executar o app

## Compilação e instalação

```bash
make verify   # verificação de formato, lint, testes unitários e build debug
make build    # apenas o APK debug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Início rápido

1. Instale o JDK 21 e os pacotes do Android SDK listados acima.
2. Aponte o `local.properties` para o SDK, por exemplo `sdk.dir=/home/<usuario>/Android/Sdk`.
3. Execute `make verify` e instale o APK com o comando acima.

## Licença

Este projeto está licenciado sob a GNU Affero General Public License v3.0 ou posterior. Veja [LICENSE](../../../LICENSE).
