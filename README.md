# tiktok-rv [RU]

[![Build Status](https://img.shields.io/github/actions/workflow/status/thelok1s/tiktok-rv/tiktok-patcher.yml?branch=main&label=Build)](https://github.com/thelok1s/tiktok-rv/actions/workflows/tiktok-patcher.yml) [![Latest Release](https://img.shields.io/github/v/release/thelok1s/tiktok-rv)](https://github.com/thelok1s/tiktok-rv/releases/latest) [![Downloads](https://img.shields.io/github/downloads/thelok1s/tiktok-rv/total)](https://github.com/thelok1s/tiktok-rv/releases) [![VirusTotal Scan](https://img.shields.io/badge/VirusTotal-Scan_Result-blue?logo=virustotal)](https://github.com/thelok1s/tiktok-rv/releases/latest)

Этот репозиторий содержит автоматизированный GitHub Actions пайплайн для загрузки последней версии tiktok, патчинга, подписи и публикации мода каждые две недели.

## Что не так с другими модами?

Очень многое. Моддеры пиарят свои каналы и суют кучу рекламы, блокируя приложение баннерами и "обновлениями", делая загрузку новой версии длительным процессом с множеством лишних шагов, где по пути нужно подписаться на 1337 каналов и перейти по 999 скам сслыкам. Добавляют слишком много фич в достаточно хрупкое (из-за встроенных защит и обфускации) приложение, раздувая размер приложения.  

С другой стороны у нас есть мод от ReVanced (а точнее - сборная солянка из плагинов), где вы модифиуруете свое, официальное приложение, патчами с открытым кодом. Однако патчи давно не обновлялись, а последняя версия которая их поддерживала (36.1, типо того) безнадежно устарела. Этот репозиторий содержит базовый минимум из обновленных патчей и пайплайн для сборки мода.

<div style="display: flex; flex-wrap: wrap;">
  <img style="width: 33%;" width="710" height="357" alt="image" src="https://github.com/user-attachments/assets/effaaeac-7b47-48c3-9b45-2c9a5154ee5d" />
  <img style="width: 33%;" width="799" height="418" alt="image" src="https://github.com/user-attachments/assets/424c0a28-0e70-4417-9b7c-9811dcc8c9e5" />
  <img style="width: 30%;" width="801" height="459" alt="image" src="https://github.com/user-attachments/assets/80b21929-a4d8-45a8-aceb-3c6fc4af67de" />
   <p style="width: 100%;">
    2 популярных мода и плагин. PUP — это не вирус, а просто мусорный софт / bloatware (Potentially Unwanted Program)
  </p>
  <img style="width: 50%;" width="682" height="182" alt="image" src="https://github.com/user-attachments/assets/92a0610f-7f07-490a-a234-709da46d3505" />
  <p style="width: 100%;">
   Оригинальное приложение. И откуда только в модах взялась эта сигнатура? 
  </p>
</div>


## Обзор

### Применяемые патчи

Модифицированное TikTok-приложение включает следующие функции:

* **Меню настроек:** Добавляет пункт «ReVanced settings» в настройки TikTok (вверху экрана «Условия и политики»), где можно переключать функции мода — включая автопролистывание рекламы, параметры загрузок и фильтрацию контента.
* **Отключение требования входа:** Обходит обязательный экран входа/регистрации, позволяя сразу просматривать контент без аккаунта.
* **Фильтр ленты:** Удаляет рекламу из видеоленты. Реклама распознаётся по нескольким признакам объекта `Aweme` (`adAwemeSource`, `getAwemeRawAd`, `isAd`, а также собственный классификатор TikTok `isPseudoAd` для брендовых и фото-объявлений). Объявления, которые рекламный движок вставляет в ленту уже *после* её загрузки (рекламные «поды», обходящие фильтр списка), автоматически проматываются в момент появления.
* **Фильтр мини-драм.** Опция `Hide mini dramas` скрывает ролики, которые TikTok помечает как мини-драмы, в рекомендациях и подписках.
* **Загрузки:** Принудительно включает скачивание всех видео (вероятно, функция сломана со стороны сервера), сохраняет видео и фото из комментариев без водяного знака TikTok. Папка по умолчанию — `/sdcard/Pictures/TikTok`.
* **Скорость воспроизведения:** Добавляет управление скоростью воспроизведения. Метод `getCurrentAweme` определяется по сигнатуре (fingerprint), а не по жёстко заданному обфусцированному имени, поэтому патч переносится между версиями и ветками (global/asia) без правок.
* **Ускорение удержанием:** Принудительно включает встроенный жест TikTok: удержание левого или правого края видео, чтобы увеличить скорость до 2x.
* **Отображение seekbar:** Принудительно показывает seekbar видео, позволяя перематывать любые ролики.
* **Запоминание Clear Display:** Сохраняет выбранный режим «Clear Display» между видео.
* **Подмена SIM-региона:** Подменяет регион SIM-карты (по умолчанию — Латвия) для обхода региональных ограничений контента. Загрузка контента работает.

### Pipeline выполняет следующие шаги:

1. Автоматически получает последние split APK-файлы TikTok напрямую из Google Play Store с помощью [gplaydl](https://github.com/rehmatworks/gplaydl). По умолчанию собираются обе ветки: `original` (`com.zhiliaoapp.musically`) и `asia` (`com.ss.android.ugc.trill`).
2. Компилирует модифицированное дерево исходников revanced-patches, включённое в этот репозиторий.
3. Объединяет base APK со всеми split APK (config и dynamic feature) через [APKEditor](https://github.com/REAndroid/APKEditor) в Universal APK. Объединение выполняется *до* патчинга: часть версий TikTok хранит код в split-файлах `df_*`, и без этого шага патчи на них не применялись.
4. Использует [revanced-cli](https://github.com/revanced/revanced-cli) для внедрения патчей в байткод объединённого APK. Если не применился патч меню настроек, сборка останавливается; остальные непримененные патчи перечисляются в описании релиза.
5. Подписывает итоговые Universal APK с помощью PKCS12 keystore и загружает их в GitHub Releases. При ручном запуске Actions доступен выбор `both`, `original` или `asia`.

## Установка (Installation)

Так как приложение теперь собирается в единый Universal APK, установка стала максимально простой:

1. Скачайте файл `tiktok-rv-original.apk` или `tiktok-rv-asia.apk` из [Releases](../../releases).
2. Запустите скачанный файл и подтвердите установку. (Возможно, потребуется разрешить установку из неизвестных источников в настройках вашего устройства).

Вам больше не нужны SAI (Split APKs Installer) или ADB для установки нашего мода!

## Вход в аккаунт

> [!IMPORTANT]
> Из-за патча **«Отключение требования входа»** обычные кнопки входа могут не работать или приводить к ошибке. Чтобы войти в существующий аккаунт, используйте поток **восстановления аккаунта**.

Если при входе вы видите ошибку — войдите через кнопку **«Recover Your Account»** («Восстановить аккаунт»):

1. Нажмите **«Need help logging in?»** («Нужна помощь со входом?»).
2. Введите свою **почту**, **имя пользователя** или **номер телефона**.
3. Введите **код**, который придёт вам на почту или по **SMS**.
4. Когда приложение покажет сообщение об успешном входе — **перезапустите приложение**.

> [!TIP]
> После перезапуска вы будете авторизованы. Если вход всё ещё не подхватился, повторите шаги ещё раз и убедитесь, что код введён до истечения его срока действия.

## Меню настроек ReVanced

Пункт настроек мода встроен в интерфейс TikTok, но скрыт глубоко в подменю:

1. Перейдите во вкладку **«Профиль»** (Profile) в правом нижнем углу.
2. Нажмите на значок меню **☰** (три полоски) в правом верхнем углу.
3. Выберите **«Настройки и конфиденциальность»** (Settings and privacy).
4. Прокрутите список в самый низ до раздела **«Информация»** и нажмите **«Условия и политики»** (Terms and Policies).
5. На открывшейся странице в самом верху (первым пунктом) нажмите на **«ReVanced settings»**.

Внутри меню доступны параметры:
* **Feed filter:** выключение рекламы, пропуск рекламы при показе (`Skip ads at render`), скрытие прямых эфиров, историй и фото-постов. Фильтр `Hide mini dramas` по умолчанию выключен. После переключения нажмите `Restart`.
* **Downloads:** выбор папки для загрузок. Опция `Remove watermark` также отключает добавление логотипа при сохранении фото из комментариев. Встроенные в исходное изображение знаки остаются.
* **SIM spoof:** подмена региона SIM-карты (по умолчанию — `LV`, Латвия) для обхода ограничений ленты.
* **About / Extension:** версии мода и ссылка на репозиторий.

> [!NOTE]
> Если пункта «ReVanced settings» нет — проверьте описание релиза: в нём перечислены патчи, которые не удалось применить к данной версии TikTok.

## Частые вопросы

### Антивирус определяет APK как Riskware / Repack

Детекты вида `Android.Riskware.Repack.*` (Bitdefender и др.) — ожидаемы. Это эвристика «приложение было пересобрано и переподписано не оригинальным разработчиком», а мод именно так и устроен: это официальный APK TikTok с изменённым байткодом, подписанный ключом этого репозитория. Такие срабатывания не означают наличия вредоносного кода.

Как проверить сборку самостоятельно:
* В каждом релизе есть ссылка на отчёт VirusTotal.
* Все релизы собираются публично в [GitHub Actions](../../actions/workflows/tiktok-patcher.yml) из исходников этого репозитория — можно сверить лог сборки или собрать APK самому (fork + запуск workflow).

### Видео не грузятся без VPN / загрузки сохраняются пустыми файлами

Если первое видео играет, а следующие не загружаются или скачиваются пустыми файлами, — скорее всего, ваш провайдер блокирует или замедляет CDN-серверы TikTok (`*.tiktokcdn.com`). Это происходит на уровне сети, патч APK обойти это не может. Используйте VPN или средства обхода DPI.

## Лицензия

Исходный код патчей в директории revanced-patches распространяется по лицензии GNU General Public License v3.0 (GPLv3), унаследованной от оригинального проекта  ReVanced Patches. Подробнее см. в файле LICENSE.

## Благодарности
* [gplaydl](https://github.com/rehmatworks/gplaydl)
* [revanced-cli](https://github.com/revanced/revanced-cli) 
* [revanced-patcher](https://github.com/ReVanced/revanced-patcher)
* [revanced-patches](https://gitlab.com/ReVanced/revanced-patches)


---

# tiktok-rv [EN]

[![Build Status](https://img.shields.io/github/actions/workflow/status/thelok1s/tiktok-rv/tiktok-patcher.yml?branch=main&label=Build)](https://github.com/thelok1s/tiktok-rv/actions/workflows/tiktok-patcher.yml) [![Latest Release](https://img.shields.io/github/v/release/thelok1s/tiktok-rv)](https://github.com/thelok1s/tiktok-rv/releases/latest) [![Downloads](https://img.shields.io/github/downloads/thelok1s/tiktok-rv/total)](https://github.com/thelok1s/tiktok-rv/releases) [![VirusTotal Scan](https://img.shields.io/badge/VirusTotal-Scan_Result-blue?logo=virustotal)](https://github.com/thelok1s/tiktok-rv/releases/latest)

This repository contains an automated GitHub Actions pipeline for downloading the latest version of TikTok, patching it, signing it, and publishing the mod every two weeks.

## What's wrong with other mods?

A lot. Modders often promote their channels and inject a ton of ads, blocking the app with banners and "updates". They make downloading the new version a lengthy process with many unnecessary steps where you have to subscribe to multiple channels and click through scam links. They also add too many features to a fragile app (due to built-in protections and obfuscation), bloating the app size.

On the other hand, we have the ReVanced mod (or rather, a mix of plugins), where you modify your own official app with open-source patches. However, these patches haven't been updated in a long time, and the last version that supported them (around 36.1) is hopelessly outdated. This repository contains a basic minimum of updated patches and a pipeline to build the mod.

<div style="display: flex; flex-wrap: wrap;">
  <img style="width: 33%;" width="710" height="357" alt="image" src="https://github.com/user-attachments/assets/effaaeac-7b47-48c3-9b45-2c9a5154ee5d" />
  <img style="width: 33%;" width="799" height="418" alt="image" src="https://github.com/user-attachments/assets/424c0a28-0e70-4417-9b7c-9811dcc8c9e5" />
  <img style="width: 30%;" width="801" height="459" alt="image" src="https://github.com/user-attachments/assets/80b21929-a4d8-45a8-aceb-3c6fc4af67de" />
   <p style="width: 100%;">
    2 popular mods and plugin. PUP (Potentially Unwanted Program) — not necessarily a virus, just a bloatware
  </p>
  <img style="width: 50%;" width="682" height="182" alt="image" src="https://github.com/user-attachments/assets/92a0610f-7f07-490a-a234-709da46d3505" />
  <p style="width: 100%;">
   And original app. Where did these signatures came from?
  </p>
</div>

## Overview

### Applied Patches

The modified TikTok application provides the following features:

* **Settings menu:** Adds a "ReVanced settings" entry into TikTok's settings (at the very top of the "Terms and Policies" page), where mod features can be toggled — including ad auto-swiping, download settings, and content filters.
* **Disable login requirement:** Bypasses the mandatory login/sign-up screen, allowing you to view content immediately without an account.
* **Feed filter:** Removes advertisements from the video feed. Ads are detected via several `Aweme` signals (`adAwemeSource`, `getAwemeRawAd`, `isAd`, and TikTok's own `isPseudoAd` classifier for brand-takeover and photo ads). Ads that the ad engine injects into the feed *after* it loads (ad-pods that bypass the list filter) are automatically skipped the moment they appear.
* **Mini drama filter.** `Hide mini dramas` hides videos tagged by TikTok as mini dramas in For You and Following.
* **Downloads:** Force-enables downloading for all videos, skips the TikTok watermark on videos and comment photos, and sets the default download directory to `/sdcard/Pictures/TikTok`.
* **Playback speed:** Adds playback speed controls. The `getCurrentAweme` method is resolved by fingerprint rather than a hardcoded obfuscated name, so the patch carries across versions and branches (global/asia) without edits.
* **Hold to speed up:** Force-enables TikTok's built-in gesture: hold the left or right edge of a video to play it at 2x.
* **Show seekbar:** Forces the video seekbar to be visible, allowing you to scrub through any video.
* **Remember Clear Display:** Saves your chosen "Clear Display" mode across videos.
* **SIM spoof:** Spoofs the SIM card region (defaults to Latvia) to bypass regional content restrictions. Content loading works.

### The Pipeline executes the following steps:

1. Automatically fetches the latest split APKs for TikTok directly from the Google Play Store using [gplaydl](https://github.com/rehmatworks/gplaydl). By default, both branches are built: `original` (`com.zhiliaoapp.musically`) and `asia` (`com.ss.android.ugc.trill`).
2. Compiles the modified `revanced-patches` source tree included in this repository.
3. Merges the base APK with all split APKs (config and dynamic feature) through [APKEditor](https://github.com/REAndroid/APKEditor) into a Universal APK. Merging happens *before* patching: some TikTok versions keep code in `df_*` split files, and patches used to silently miss it.
4. Uses [revanced-cli](https://github.com/revanced/revanced-cli) to inject patches into the bytecode of the merged APK. The build stops if the settings-menu patch fails; any other patch that could not be applied is listed in the release notes.
5. Signs the final Universal APKs using a PKCS12 keystore and uploads them to GitHub Releases. When running the Action manually, you can choose `both`, `original`, or `asia`.

## Installation

Because the app is now built as a single Universal APK, the installation is very simple:

1. Download `tiktok-rv-original.apk` or `tiktok-rv-asia.apk` from [Releases](../../releases).
2. Open the downloaded file and confirm the installation. (You may need to allow installation from unknown sources in your device settings).

You no longer need SAI (Split APKs Installer) or ADB to install this mod!

## Logging in

> [!IMPORTANT]
> Because of the **Disable login requirement** patch, the normal login buttons may not work or may throw an error. To sign in to an existing account, use the **account recovery** flow instead.

If you hit an error while logging in, sign in through the **"Recover Your Account"** button:

1. Tap **"Need help logging in?"**.
2. Enter your **email**, **username**, or **phone number**.
3. Enter the **code** sent to your email or via **SMS**.
4. Once the app shows a **success message**, **restart the app**.

> [!TIP]
> After restarting, you'll be signed in. If the session still isn't picked up, repeat the steps and make sure you enter the code before it expires.

## ReVanced Settings Menu

The mod's settings menu is integrated directly into TikTok, but is tucked away inside the sub-menus:

1. Tap the **Profile** tab in the bottom right corner.
2. Tap the hamburger menu button **☰** in the top right corner.
3. Select **Settings and privacy**.
4. Scroll all the way down to the **About** section and tap **Terms and Policies** (or **Terms & policies**).
5. At the very top of that page, tap the first item: **"ReVanced settings"**.

Inside the menu you can configure:
* **Feed filter:** Ad removal toggles, render-time ad auto-skip (`Skip ads at render`), hiding live streams, stories, and photo posts. `Hide mini dramas` is off by default. Tap `Restart` after changing it.
* **Downloads:** Custom download directory and watermark removal. `Remove watermark` also skips the logo added when saving comment photos. It preserves marks already embedded in the image.
* **SIM spoof:** SIM country code spoofing (default is `LV` - Latvia).
* **About / Extension:** Version information and repository links.

> [!NOTE]
> If "ReVanced settings" is missing, check the release notes: they list any patches that could not be applied to that TikTok version.

## FAQ

### My antivirus flags the APK as Riskware / Repack

Detections such as `Android.Riskware.Repack.*` (Bitdefender and others) are expected. The heuristic means "this app was rebuilt and re-signed by someone other than the original developer". That is exactly what this mod is: the official TikTok APK with modified bytecode, signed with this repository's key. The detection does not indicate malicious code.

To verify a build yourself:
* Every release links to its VirusTotal report.
* All releases are built publicly in [GitHub Actions](../../actions/workflows/tiktok-patcher.yml) from the sources in this repository. You can check the build log or build the APK yourself (fork + run the workflow).

### Videos don't load without a VPN / downloads are saved as empty files

If the first video plays but the next ones don't load, or downloads come out as empty files, your ISP is most likely blocking or throttling TikTok's CDN servers (`*.tiktokcdn.com`). This happens at the network level and an APK patch cannot work around it. Use a VPN or a DPI-bypass tool.

## License

The patch source code in the `revanced-patches` directory is licensed under the GNU General Public License v3.0 (GPLv3), inherited from the original ReVanced Patches project. See the `LICENSE` file for more details.

## Credits
* [apkeep](https://github.com/efforg/apkeep)
* [gplaydl](https://github.com/rehmatworks/gplaydl)
* [revanced-cli](https://github.com/revanced/revanced-cli) 
* [revanced-patcher](https://github.com/ReVanced/revanced-patcher)
* [revanced-patches](https://gitlab.com/ReVanced/revanced-patches)
