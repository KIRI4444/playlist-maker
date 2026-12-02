# Playlist Maker

**Музыка, любимые треки и собственные плейлисты — в одном Android-приложении.**

Учебный проект курса «Андроид-разработчик» Яндекс Практикума. Приложение ищет музыку в каталоге iTunes, воспроизводит доступные отрывки и хранит библиотеку на устройстве.

`Kotlin` · `Jetpack Compose` · `Room` · `Retrofit` · `Android 7.0+`

## Приложение

<p align="center">
  <img src="docs/screenshots/home.png" width="240" alt="Главный экран Playlist Maker в светлой теме" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/settings-dark.png" width="240" alt="Экран настроек Playlist Maker в тёмной теме" />
</p>

<p align="center"><sub>Главный экран и настройки в обновлённом интерфейсе</sub></p>

> Скриншоты показывают обновлённый интерфейс из ветки [`codex/figma-ui`](https://github.com/KIRI4444/playlist-maker/tree/codex/figma-ui). Изменения проходят проверку в [PR №10](https://github.com/KIRI4444/playlist-maker/pull/10) и пока не объединены с основной веткой.

## Возможности

- **Поиск музыки:** запросы к iTunes, обложки, история последних поисков и повтор запроса при ошибке.
- **Плеер:** сведения о треке, воспроизведение доступного отрывка и изменение скорости.
- **Избранное:** добавление и удаление треков с сохранением на устройстве.
- **Плейлисты:** создание, добавление и удаление треков, удаление и объединение плейлистов с подтверждением.
- **Настройки:** системный диалог «Поделиться», письмо разработчикам и пользовательское соглашение.
- **Темы:** светлая и тёмная тема с сохранением выбора в ветке обновлённого интерфейса.

Для поиска, загрузки обложек и воспроизведения отрывков требуется интернет. Содержимое локальной библиотеки хранится на устройстве.

## Требования

| Компонент | Версия |
| --- | --- |
| Android на устройстве или эмуляторе | 7.0 / API 24 или новее |
| JDK для запуска Gradle | 21 |
| Android SDK Platform | API 37 |
| Gradle | 9.6.0 через Gradle Wrapper |
| Android Gradle Plugin | 9.4.1 |
| Kotlin | 2.2.10 |

Установите актуальную версию Android Studio с поддержкой используемого Android Gradle Plugin, а через SDK Manager — Android SDK Platform 37 и Android SDK Platform-Tools. Для первого запуска Gradle необходимо подключение к интернету: wrapper загрузит Gradle и зависимости проекта.

## Запуск в Android Studio

1. Клонируйте репозиторий и перейдите в каталог проекта:

   ```bash
   git clone https://github.com/KIRI4444/playlist-maker.git
   cd playlist-maker
   ```

2. Чтобы запустить версию интерфейса со скриншотов, переключитесь на её ветку:

   ```bash
   git switch codex/figma-ui
   ```

3. Откройте каталог проекта в Android Studio и дождитесь синхронизации Gradle. В настройках Gradle выберите JDK 21, если она не выбрана автоматически.
4. Запустите эмулятор с Android 7.0 или новее либо подключите устройство с включённой отладкой по USB. Выберите конфигурацию `app` и нажмите **Run**.

## Сборка из командной строки

Настройте JDK 21 и путь к Android SDK через Android Studio или переменную `ANDROID_HOME`. В корне проекта выполните:

```bash
./gradlew assembleDebug
```

Готовый APK находится в `app/build/outputs/apk/debug/app-debug.apk`. Установить его на подключённое устройство можно командой:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

В Windows вместо `./gradlew` используйте `gradlew.bat`.

## Тесты

```bash
# Модульные тесты
./gradlew testDebugUnitTest

# Инструментальные тесты на подключённом устройстве или эмуляторе
./gradlew connectedDebugAndroidTest

# Сборка и все перечисленные проверки
./gradlew assembleDebug testDebugUnitTest connectedDebugAndroidTest
```

В ветке обновлённого интерфейса настроен GitHub Actions: он собирает приложение, запускает модульные и инструментальные тесты на эмуляторе и сохраняет отчёты. Локальные отчёты находятся в `app/build/reports/tests/` и `app/build/reports/androidTests/`.

## Технологии и устройство проекта

- **UI:** Jetpack Compose, Material 3, Navigation Compose и ViewModel.
- **Сеть:** Retrofit и iTunes Search API.
- **Хранение:** Room для треков и плейлистов, DataStore для истории поиска и настроек темы.
- **Зависимости и асинхронность:** Koin, Kotlin Coroutines и Flow.
- **Тестирование:** JUnit, AndroidX Test, Espresso и Compose UI Test.

Основной код приложения находится в `app/src/main/`, модульные тесты — в `app/src/test/`, инструментальные — в `app/src/androidTest/`. Слои `data`, `domain` и UI отвечают за получение данных, модели и поведение экранов.
