# AI Test — локальный AI-чат для Android

Android-приложение с локальной историей чата и обработкой запросов на устройстве через MediaPipe LLM Inference. Сервер, IP-адрес и API-ключ не нужны. После установки модели приложение может работать без интернета.

## Requirements

- Android Studio with JDK 17
- Android 11 (API 30) or newer

## Установка локальной модели

1. Скачайте файл `gemma-3-1b-it-int4.task` с [Gemma 3 1B int4 на Hugging Face](https://huggingface.co/litert-community/gemma-3-1b-it) (около 555 МБ). Перед скачиванием может потребоваться принять условия лицензии Gemma.
2. В приложении нажмите **Выбрать файл .task** и укажите скачанный файл.
3. Дождитесь импорта. Модель будет сохранена во внутреннюю память приложения; исходный файл можно удалить.

Модель выполняется на телефоне и расходует его память, батарею и вычислительные ресурсы. Скорость зависит от устройства. Файл модели не входит в APK и загружается отдельно; для загрузки и копии во внутреннее хранилище нужно около 1,1 ГБ свободного места.

## Аргументы instrumentation runner

The app Gradle module forwards the explicitly configured `android.testInstrumentationRunnerArguments.*` project properties as Android instrumentation arguments. For example:

```bash
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.gold555a.aitest.ChatScreenInstrumentedTest \
  -Pandroid.testInstrumentationRunnerArguments.animationsScale=0
```

Поддерживаются ключи: `class`, `notClass`, `package`, `size`, `annotation`, `notAnnotation`, `debug`, `log`, `coverage`, `coverageFile`, `clearPackageData`, `numShards`, `shardIndex`, `listener`, `animationsScale`, `screenOrientation` и `timeout`.

Эти параметры настраивают instrumentation-тесты и не предоставляют приложению системный доступ.

## Функции

- Compose-интерфейс чата
- Сохранение истории чата локально через Room
- Локальная генерация ответов MediaPipe LLM Inference
- Импорт модели `.task` через системный выбор файлов

Сборка и instrumentation-тесты запускаются на машине или CI runner с Android SDK.
