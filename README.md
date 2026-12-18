# VAL STUDIO TV

<p align="center">
  <img src="docs/cover.webp" alt="VAL STUDIO TV — лаунчер для Android TV" width="100%">
</p>

<p align="center">
  <a href="https://github.com/rawiqa/VALStudioTV/releases/latest/download/VALStudioTV.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20%D0%A1%D0%9A%D0%90%D0%A7%D0%90%D0%A2%D0%AC%20APK-%D0%BF%D0%BE%D1%81%D0%BB%D0%B5%D0%B4%D0%BD%D1%8F%D1%8F%20%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F-E50914?style=for-the-badge&logo=android&logoColor=white&labelColor=1a1a1a" alt="Скачать APK" height="64">
  </a>
</p>

<p align="center"><sub>Android 6.0+ · 1.4 МБ · <a href="https://github.com/rawiqa/VALStudioTV/releases/latest">все релизы</a></sub></p>

[![Build APK](https://github.com/rawiqa/VALStudioTV/actions/workflows/build.yml/badge.svg)](https://github.com/rawiqa/VALStudioTV/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-3DDC84)

Нативный лаунчер для **Android TV / Google TV** на Kotlin + Jetpack Compose + Material 3.
Сделан под Xiaomi A50 Pro, работает на любых Android TV с API 23+ (Android 6.0 и новее).

## Скачать

Готовый APK — на странице [**Releases**](https://github.com/rawiqa/VALStudioTV/releases/latest).
Каждая сборка из ветки `main` также доступна как artifact в [Actions](https://github.com/rawiqa/VALStudioTV/actions).

### Установка на телевизор
1. Скачайте `VALStudioTV-<версия>.apk` (с телевизора через браузер/Downloader либо на флешку с компьютера).
2. Разрешите установку из неизвестных источников для приложения, которым открываете файл.
3. Установите APK. Либо по ADB: `adb connect <IP-ТВ>:5555 && adb install -r VALStudioTV-<версия>.apk`.
4. Запустите **VAL STUDIO TV** и в диалоге выберите его домашним экраном (либо позже: Настройки → Настройки телевизора → Home).

APK подписан постоянным ключом, поэтому новые версии ставятся поверх старых без удаления.

## Возможности

- Главный экран: большие часы с датой, виджет погоды, индикаторы Wi-Fi и VPN
- Нижняя панель избранных приложений + экран «Все приложения» (поддержка TV-баннеров)
- Погода через [Open-Meteo](https://open-meteo.com/) (без ключей), офлайн-кэш последнего ответа, выбор города или определение по местоположению
- Настройки: размер, шрифт, формат и положение часов; прозрачность панели; встроенные обои и свои обои с устройства; Дед Мороз на экране (можно отключить)
- Быстрый доступ к системным настройкам ТВ, Wi-Fi, списку приложений и «Об устройстве»
- Полностью управляется пультом (D-pad), кнопка Home возвращает на главный экран, Back лаунчер не закрывает
- Настройки хранятся в DataStore, сброс одной кнопкой

## Обновление приложения

Лаунчер обновляется сам, переустанавливать вручную не нужно. Через несколько секунд после запуска он проверяет последний релиз на GitHub и, если есть новая версия, предлагает обновиться. Проверить вручную можно в Настройки → «Обновление приложения». Приложение скачивает APK, проверяет контрольную сумму и запускает установку поверх текущей версии, настройки сохраняются.

Android не позволяет обычному приложению ставить обновления полностью молча: в конце появится системное окно, в нём нужно нажать «Установить». При первом обновлении система может один раз попросить разрешить установку из VAL STUDIO TV.

## Сборка из исходников

Требуется JDK 17 и Android SDK (compileSdk 35).

```bash
# Android Studio: открыть папку проекта, дождаться Gradle Sync, Build → Build APK(s)
gradle :app:assembleDebug        # или ./gradlew, если wrapper создан Android Studio
```

Подпись релиза настраивается переменными окружения (или `gradle.properties`):
`VALSTUDIO_KEYSTORE_PATH`, `VALSTUDIO_KEYSTORE_PASSWORD`, `VALSTUDIO_KEY_ALIAS`, `VALSTUDIO_KEY_PASSWORD`.
Без них релизный APK собирается неподписанным.

### CI
Workflow [`build.yml`](.github/workflows/build.yml) собирает APK на каждый push/PR, а при теге `v*` публикует GitHub Release с APK.
Секреты репозитория: `VALSTUDIO_KEYSTORE_B64`, `VALSTUDIO_KEYSTORE_PASSWORD`, `VALSTUDIO_KEY_ALIAS`, `VALSTUDIO_KEY_PASSWORD`.

## Структура проекта

```
app/src/main/java/com/valstudio/tv/
├── MainActivity.kt            # точка входа, навигация, Home/Back
├── data/model                 # модели и настройки
├── data/repository            # DataStore, список приложений, погода
├── data/system                # сеть/VPN, системные настройки, обои
└── ui/{components,screens,theme}
```

## Разрешения

| Разрешение | Зачем |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | погода, индикаторы сети |
| `ACCESS_COARSE_LOCATION` | необязательно: город по местоположению |
| `QUERY_ALL_PACKAGES` | показать все установленные приложения в лаунчере |

## Известные ограничения

- Порядок приложений в панели пока нельзя менять.
- Выбор цвета часов есть в модели, но ещё не выведен в настройки.
- Встроенные обои — градиенты, без фотографий.
- На телевизорах без сервиса геолокации «по местоположению» может не сработать — выберите город из списка.

Планы и история изменений: [CHANGELOG.md](CHANGELOG.md).

## Автор и контакты

**Автор и разработчик — Александр Митин.**

- <img src="https://cdn.simpleicons.org/github/ffffff" width="16" height="16" alt="GitHub"> GitHub: [rawiqa/VALStudioTV](https://github.com/rawiqa/VALStudioTV)
- ✉️ Почта: [rawiqa@gmail.com](mailto:rawiqa@gmail.com)
- ✈️ Telegram: [@rawiqa](https://t.me/rawiqa)

Эти же контакты есть в самом приложении: Настройки → «О приложении».

## Лицензия

[MIT](LICENSE)
