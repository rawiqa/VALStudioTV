# VAL STUDIO TV

<p align="center">
  <img src="docs/cover.webp" alt="VAL STUDIO TV — лаунчер для Android TV" width="100%">
</p>

<p align="center">
  <a href="https://github.com/rawiqa/VALStudioTV/releases/latest/download/VALStudioTV.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20%D0%A1%D0%9A%D0%90%D0%A7%D0%90%D0%A2%D0%AC%20APK-%D0%BF%D0%BE%D1%81%D0%BB%D0%B5%D0%B4%D0%BD%D1%8F%D1%8F%20%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F-E50914?style=for-the-badge&logo=android&logoColor=white&labelColor=1a1a1a" alt="Скачать APK" height="64">
  </a>
</p>

<p align="center"><sub>Android 6.0+ · около 3,6 МБ · <a href="https://github.com/rawiqa/VALStudioTV/releases/latest">все релизы</a></sub></p>

<p align="center">
  <a href="https://github.com/rawiqa/VALStudioTV/actions/workflows/build.yml"><img src="https://github.com/rawiqa/VALStudioTV/actions/workflows/build.yml/badge.svg" alt="Build APK"></a>
  <a href="https://github.com/rawiqa/VALStudioTV/releases/latest"><img src="https://img.shields.io/github/v/release/rawiqa/VALStudioTV?label=%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F" alt="Последняя версия"></a>
  <a href="https://github.com/rawiqa/VALStudioTV/releases"><img src="https://img.shields.io/github/downloads/rawiqa/VALStudioTV/total?label=%D1%81%D0%BA%D0%B0%D1%87%D0%B0%D0%BD%D0%BE&color=E50914" alt="Всего скачиваний"></a>
  <a href="https://github.com/rawiqa/VALStudioTV/releases/latest"><img src="https://img.shields.io/github/downloads/rawiqa/VALStudioTV/latest/total?label=%D0%BF%D0%BE%D1%81%D0%BB%D0%B5%D0%B4%D0%BD%D1%8F%D1%8F%20%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F&color=3DDC84" alt="Скачиваний последней версии"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84" alt="Android 6.0+">
</p>

**VAL STUDIO TV** — красивый лаунчер для **Android TV / Google TV** в стиле объёмного стекла. Нативный, на Kotlin + Jetpack Compose + Material 3, без рекламы, без магазина приложений и без лишнего. Управляется целиком с обычного пульта.

Сделан под Xiaomi A50 Pro. Проверен на телевизорах Xiaomi с Android 11 и Android 14, работает на любых Android TV с API 23 и выше (Android 6.0+).

## Скриншоты

<p align="center">
  <img src="docs/screenshots/01-home.webp" alt="Главный экран: часы, календарь, погода, Wi-Fi, нижняя панель" width="100%">
  <br><sub>Главный экран</sub>
</p>

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/04-quick-settings.webp" alt="Окно быстрых настроек"><br><sub>Окно быстрых настроек (шестерёнка): настройки лаунчера и ТВ, входы, ТВ-каналы</sub></td>
    <td width="50%"><img src="docs/screenshots/02-all-apps.webp" alt="Все приложения"><br><sub>Все приложения: добавление в нижнюю панель</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/05-app-menu.webp" alt="Меню приложения"><br><sub>Меню приложения по удержанию OK: переместить, убрать, удалить</sub></td>
    <td width="50%"><img src="docs/screenshots/03-year-calendar.webp" alt="Календарь на год"><br><sub>Календарь на год, суббота и воскресенье красные</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/06-settings.webp" alt="Настройки лаунчера"><br><sub>Настройки лаунчера: обои по временам года</sub></td>
    <td width="50%"><img src="docs/screenshots/07-about.webp" alt="О приложении"><br><sub>О приложении: автор, контакты и QR-коды</sub></td>
  </tr>
  <tr>
    <td colspan="2" align="center"><img src="docs/screenshots/08-update.webp" alt="Окно обновления" width="50%"><br><sub>Автообновление: окно со списком изменений</sub></td>
  </tr>
</table>

### Времена года

Обои меняются сами по календарным сезонам, раз в три месяца: **зима** — с 1 декабря по конец февраля, **весна** — март, апрель, май, **лето** — июнь, июль, август, **осень** — сентябрь, октябрь, ноябрь. Можно закрепить любой сезон вручную или поставить свои обои.

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/09-season-winter.webp" alt="Зима"><br><sub>Зима (декабрь — февраль)</sub></td>
    <td width="50%"><img src="docs/screenshots/09-season-spring.webp" alt="Весна"><br><sub>Весна (март — май)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/09-season-summer.webp" alt="Лето"><br><sub>Лето (июнь — август)</sub></td>
    <td width="50%"><img src="docs/screenshots/09-season-autumn.webp" alt="Осень"><br><sub>Осень (сентябрь — ноябрь)</sub></td>
  </tr>
</table>

Правила для скриншотов — в [`docs/screenshots`](docs/screenshots/README.md).

## Возможности

### Главный экран
- **Стеклянное оформление.** Нижняя панель сделана в виде объёмной стеклянной капсулы, виджеты и окна лаунчера выдержаны в том же стиле (блики, мягкие тени, светлая кромка). Степень затемнения плашек регулируется от 0 до 100%.
- **Обои по временам года.** Четыре встроенных HD-пейзажа (зима, весна, лето, осень). Меняются автоматически по календарным сезонам, раз в три месяца, плавно, без резких переходов. Можно закрепить любой сезон или поставить свои обои с устройства.
- **Большие часы** с датой. Размер, формат и положение настраиваются.
- **Таймер «До Нового года»** под часами: ёлочка и живой обратный отсчёт в днях, часах, минутах и секундах. Включён по умолчанию, отключается в настройках.
- **Календарь текущего месяца** посередине левого края экрана. Сегодняшний день зелёный, суббота и воскресенье красные. По OK открывается календарь на весь год (стрелки влево и вправо листают годы).
- **Погода** по центру сверху: температура, состояние, город. Данные берутся из [Open-Meteo](https://open-meteo.com/) без ключей и регистрации, с офлайн-кэшем. По OK открываются настройки города.
- **Wi-Fi и VPN** в правом верхнем углу, зелёным цветом, когда сеть подключена. По OK открываются системные настройки сети.
- **Кнопка-шестерёнка** в левом верхнем углу (зеркально Wi-Fi) открывает стеклянное окно быстрых настроек (см. ниже).

### Нижняя панель приложений
- Только те приложения, которые вы добавили сами. Иконки строго квадратные, без растяжения.
- Кнопка **«Приложения»** открывает экран со всеми установленными приложениями (поддерживаются TV-баннеры), где можно добавить приложение в панель или убрать его оттуда.
- **Удержание OK** на приложении открывает меню: переместить (стрелками влево и вправо), убрать из панели, удалить с устройства.
- Панель компактная и прижата к низу экрана, чтобы не закрывать обои.

### Быстрые настройки (шестерёнка)
Стеклянное окно с четырьмя плитками:
1. **Главный экран** — настройки лаунчера.
2. **Настройки ТВ** — системные параметры телевизора.
3. **Входы ТВ** — список входов телевизора: антенна (тюнер), HDMI 1/2/3, AV. Выбираете вход, и телевизор переключается на него.
4. **ТВ-каналы** — эфирное телевидение от антенны (системное приложение Live TV).

### Настройки лаунчера
Разделы: оформление (обои, затемнение плашек), часы и календарь, погода и город, нижняя панель, индикаторы, системные настройки ТВ, обновление, о приложении. В «О приложении» есть контакты автора и QR-код на [Lazybones](https://github.com/rawiqa/Lazybones): наведите камеру телефона на экран ТВ, и пульт для телевизора можно сразу скачать на телефон. Всё оформлено в том же стеклянном стиле, управляется пультом, сброс настроек одной кнопкой.

### Обновление
Лаунчер **обновляется сам**. При запуске, при возврате на главный экран и примерно раз в полчаса он проверяет последний релиз на GitHub. Если вышла новая версия, показывает стеклянное окно со списком изменений и кнопками «Обновить» и «Позже». Приложение скачивает APK, проверяет размер и контрольную сумму SHA-256 и запускает установку поверх текущей версии. После установки лаунчер сам возвращается на главный экран. Настройки сохраняются.

Android не позволяет обычному приложению ставить обновления полностью молча: в конце появится системное окно, в нём нужно подтвердить установку. При первом обновлении система может один раз попросить разрешить установку из VAL STUDIO TV.

### Управление
- Полностью с пульта (D-pad): стрелки, OK, Назад.
- Кнопка Home возвращает на главный экран, Назад лаунчер не закрывает.
- Из нижней панели стрелкой вверх можно дойти до календаря, погоды, Wi-Fi и шестерёнки.

## Скачать и установить

Готовый APK — на странице [**Releases**](https://github.com/rawiqa/VALStudioTV/releases/latest). Прямая ссылка на последнюю версию: [`VALStudioTV.apk`](https://github.com/rawiqa/VALStudioTV/releases/latest/download/VALStudioTV.apk).

### Установка на телевизор
1. Скачайте `VALStudioTV.apk` (с телевизора через браузер или Downloader либо на флешку с компьютера).
2. Разрешите установку из неизвестных источников для приложения, которым открываете файл.
3. Установите APK. Либо по ADB: `adb connect <IP-ТВ>:5555 && adb install -r VALStudioTV.apk`.
4. Запустите **VAL STUDIO TV** и в диалоге выберите его домашним экраном (либо позже: Настройки ТВ → Приложения → Приложения по умолчанию → Главный экран).
   Если на вашей приставке система не позволяет выбрать главный экран из приложения, нажмите Home на пульте и выберите VAL STUDIO TV с пунктом «Всегда» либо выполните с компьютера `adb shell cmd package set-home-activity com.valstudio.tv/.MainActivity`.

APK подписан постоянным ключом, поэтому новые версии ставятся поверх старых без удаления.

## Совместимость

| | |
|---|---|
| Android | 6.0 и новее (API 23+), целевая версия Android 15 (API 35) |
| Проверено | Xiaomi A50 Pro (Android 14), Xiaomi TV (Android 11), TCL P7K 55″, приставка Xiaomi Mi Box S (3-го поколения, UHD) |
| Пульт | обычный D-pad: стрелки, OK, Назад, Home |

Некоторые функции зависят от прошивки производителя: переключение на эфирное ТВ и список входов используют системные сервисы телевизора. Если на вашей модели что-то работает иначе, создайте [Issue](https://github.com/rawiqa/VALStudioTV/issues) и приложите скриншот.

## Сборка из исходников

Требуется JDK 17 и Android SDK (compileSdk 35).

```bash
# Android Studio: открыть папку проекта, дождаться Gradle Sync, Build → Build APK(s)
gradle :app:assembleDebug        # или ./gradlew, если wrapper создан Android Studio
```

Подпись релиза настраивается переменными окружения (или `gradle.properties`):
`VALSTUDIO_KEYSTORE_PATH`, `VALSTUDIO_KEYSTORE_PASSWORD`, `VALSTUDIO_KEY_ALIAS`, `VALSTUDIO_KEY_PASSWORD`.
Без них релизный APK собирается неподписанным. Файлы ключей (`*.jks`, `*.keystore`) в репозиторий не добавляются.

### CI и релизы
Workflow [`build.yml`](.github/workflows/build.yml) собирает APK на каждый push и PR, а при теге `v*` публикует GitHub Release с файлами `VALStudioTV-<версия>.apk` и `VALStudioTV.apk`. Текст релиза показывается в окне обновления внутри приложения, поэтому его пишут коротким списком.
Секреты репозитория: `VALSTUDIO_KEYSTORE_B64`, `VALSTUDIO_KEYSTORE_PASSWORD`, `VALSTUDIO_KEY_ALIAS`, `VALSTUDIO_KEY_PASSWORD`.

## Структура проекта

```
app/src/main/java/com/valstudio/tv/
├── MainActivity.kt            # точка входа, навигация, Home/Back, диалоги обновления
├── data/model                 # модели и настройки
├── data/repository            # DataStore, список приложений, погода
├── data/system                # сеть/VPN, системные настройки, входы ТВ, обои
├── data/update                # самообновление: загрузка, установка, возврат на главный экран
└── ui/{components,screens,theme}   # стеклянные виджеты, панель, диалоги, экраны
```

## Разрешения

| Разрешение | Зачем |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | погода, индикаторы сети, проверка обновлений |
| `ACCESS_COARSE_LOCATION` | необязательно: город по местоположению |
| `QUERY_ALL_PACKAGES` | показать все установленные приложения |
| `REQUEST_INSTALL_PACKAGES` | установка обновлений лаунчера |
| `REQUEST_DELETE_PACKAGES` | удаление приложения из меню удержания OK |

Лаунчер не собирает и не отправляет личные данные. Единственные внешние запросы: погода (Open-Meteo) и проверка релизов на GitHub.

## Известные ограничения

- На телевизорах без сервиса геолокации «по местоположению» может не сработать: выберите город через поиск.
- Приложение ТВ-каналов ищется среди известных системных названий и по тюнеру, которые отдаёт система. На некоторых прошивках может понадобиться добавить его вручную (создайте Issue).
- Android требует подтверждения установки обновления в системном окне, полностью тихого обновления нет.

Планы и история изменений: [CHANGELOG.md](CHANGELOG.md).

## Автор и контакты

**Автор и разработчик — Александр Митин.**

- <img src="https://cdn.simpleicons.org/github/ffffff" width="16" height="16" alt="GitHub"> GitHub: [rawiqa/VALStudioTV](https://github.com/rawiqa/VALStudioTV)
- ✉️ Почта: [rawiqa@gmail.com](mailto:rawiqa@gmail.com)
- ✈️ Telegram: [@rawiqa](https://t.me/rawiqa)

Эти же контакты есть в самом приложении: Настройки → «О приложении».

## Лицензия

[MIT](LICENSE)
