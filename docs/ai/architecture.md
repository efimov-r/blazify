# Архитектура

Как устроен проект. Описано по коду на коммите `80d00054` (2026-12-20, готовится 9.22.0); приложение не собиралось и не запускалось. Почему что-то решено так — [decisions.md](decisions.md), на чём легко ошибиться — [gotchas.md](gotchas.md).

## Общая схема

```
UI (Compose, ui/)  ──►  ViewModels  ──►  Room (db/)  и  innertube (YouTube)
      │                                        ▲
      ▼                                        │
PlayerConnection  ──►  MusicService (Media3)  ─┴─►  YTPlayerUtils ─► адрес потока
                              │
                              ├─ playback/queues — откуда берутся песни
                              ├─ eq, playback/audio — обработка звука
                              ├─ listentogether, discord, lastfm — интеграции
                              └─ MediaLibrarySessionCallback — Android Auto
```

Одна Activity (`MainActivity`), навигация — Navigation Compose. Зависимости — Hilt, настройки — DataStore, библиотека — Room, воспроизведение — foreground-сервис Media3.

## Модули Gradle

| Модуль | Пакет | Назначение |
|---|---|---|
| `app` | `com.blazify.music` | само приложение |
| `innertube` | `com.blazify.innertube` | внутренний API YouTube Music |
| `betterlyrics` | `com.blazify.music.betterlyrics` | тексты Better Lyrics, разбор TTML |
| `kugou` | `com.blazify.kugou` | тексты KuGou |
| `lrclib` | `com.blazify.lrclib` | тексты LRCLIB |
| `paxsenix` | `com.blazify.paxsenix` | тексты Paxsenix (Apple Music) |
| `lastfm` | `com.blazify.lastfm` | скробблинг Last.fm |
| `shazamkit` | `com.blazify.shazamkit` | распознавание песен |

### `innertube`

- `InnerTube.kt` — низкий уровень: HTTP-клиент, заголовки, запросы.
- `YouTube.kt` — фасад для приложения: поиск, страницы, плейлисты, лайки, плеер. Методы возвращают `Result`.
- `NetworkRoute.kt`, `NetworkConfig.kt` — proxy и Secure DNS (DNS поверх HTTPS) для всех соединений.
- `models/` — ответы API (`response/`), тела запросов (`body/`), renderers; `YouTubeClient.kt` — какими клиентами YouTube можно представляться.
- `pages/` — разбор ответов в страницы: альбом, артист, главная, поиск, подкасты.
- `videoart/` — поиск видео к песне.
- `pages/NewPipe.kt` — мост к библиотеке `com.github.rajendra7169:BlazifyExtractor` (JitPack; цепочка происхождения: Metrolist ← PipePipe Extractor ← NewPipe Extractor).

## Пакеты `app`

Код — в `app/src/main/kotlin/com/blazify/music`.

| Пакет | Что внутри |
|---|---|
| `App.kt` | старт процесса: обработчик падений, снимок настроек, proxy, подготовка cipher и PO token, Coil |
| `MainActivity.kt` | каркас UI: нижняя панель, плеер, диалоги, проверка обновлений, ссылки |
| `api` | перевод текстов: DeepL, Mistral, OpenRouter |
| `constants` | ключи настроек (`PreferenceKeys.kt`), размеры, фильтры |
| `db` | Room: `MusicDatabase`, `DatabaseDao`, `daos`, `entities` |
| `di` | модули Hilt и qualifiers |
| `discord` | статус в Discord: вход, gateway, шаблоны |
| `eq` | эквалайзер, AutoEQ, 3D-звук |
| `extensions` | функции-расширения |
| `festival` | праздничные оформления |
| `listentogether` | Blaze Together: клиент, менеджер, кодек сообщений, часы сервера, список серверов |
| `lyrics` | источники текстов и их порядок, разбор, романизация |
| `models` | модели уровня приложения (`MediaMetadata` и другие) |
| `playback` | сервис плеера, очереди, загрузки, Android Auto, таймер сна, будильник |
| `quicksettings` | плитка распознавания |
| `recognition` | распознавание песни по микрофону |
| `ui` | экраны, компоненты, меню, плеер, тема |
| `utils` | получение потоков, синхронизация, обновления, импорт, отчёты о проблемах |
| `viewmodels` | ViewModel экранов |
| `whatsnew` | карточки «What's new» и правило их показа |
| `widget` | виджеты |

Отдельно `com/dpi` — масштаб плотности экрана.

### Самые большие файлы

| Файл | Размер | О чём |
|---|---|---|
| `playback/MusicService.kt` | ~7100 строк, 328 КБ | почти вся логика воспроизведения |
| `ui/player/Player.kt` | 205 КБ | экран плеера |
| `ui/screens/HomeScreen.kt` | 167 КБ | главная |
| `MainActivity.kt` | 109 КБ | каркас |
| `db/DatabaseDao.kt` | 89 КБ | все запросы |
| `utils/SyncUtils.kt` | 84 КБ | синхронизация библиотеки |
| `utils/YTPlayerUtils.kt` | 82 КБ | получение потока |

Читать их частями, поиском по имени функции.

### `ui`

- `screens/NavigationBuilder.kt` — все маршруты, строками: `artist/{artistId}`, `settings/connection` и т. д.
- `screens/` — главная, поиск, библиотека, артист, плейлисты, подкасты, эквалайзер, `settings/`, `wrapped/`, `whatsnew/`.
- `player/` — варианты плеера, мини-плеер, очередь, ошибки воспроизведения.
- `component/`, `menu/` — общие элементы и нижние меню; `lyricvideo/` — видео из текста песни; `theme/`, `utils/`.
- Общие объекты передаются через CompositionLocal, например `LocalPlayerAwareWindowInsets`.

## Воспроизведение

1. UI создаёт очередь — реализацию `playback/queues/Queue` (`getInitialStatus`, `hasNextPage`, `nextPage`) и отдаёт её через `PlayerConnection`.
2. `MusicService` ставит песни в ExoPlayer. Скрытые песни, артисты, explicit и видео отсеиваются фильтрами в `Queue.kt`; песня, на которую нажали, не отсеивается фильтрами видео, артистов и скрытых. Списки, выбранные человеком, отличает `Queue.isChosenList()`.
3. Адрес потока ищет `MusicService.createDataSourceFactory()` по порядку: прямой `http`-адрес (сегменты эфира) → файл на телефоне → загруженное → кэш плеера → адрес, полученный ранее → `YTPlayerUtils.playerResponseForPlayback()` с ограничением по времени.
4. `YTPlayerUtils` спрашивает YouTube как `WEB_REMIX` (cipher + PO token), затем запасными клиентами: `VISIONOS` → `WEB_CREATOR` (при входе) → `TVHTML5_SIMPLY` → `IOS_PRODUCER` (360p, последний вариант). После отказа `WEB_REMIX` не спрашивают 5 минут, после обрыва потока — 30 минут.
5. Формат песни (itag, длина, громкость) сохраняется в таблицу `format`: по нему выравнивается громкость и проверяется кэш.

Рядом:

- `utils/cipher` — расшифровка подписи и параметра `n`: код плеера YouTube выполняется в WebView, имена функций берутся из таблицы плееров.
- `PlayerConfigStore` — таблица плееров. Источники: файл в assets, затем GitLab автора → jsDelivr (ветка `player-configs`) → `MetrolistGroup/faraday`. Обновляется раз в 6 часов.
- `utils/potoken` — PO token через WebView.
- `RadioPicks`, `RadioSession`, `SkipLog` — чем продолжать очередь.
- `BufferAhead` — загрузка следующей песни заранее; `DownloadUtil`, `ExoDownloadService` — загрузки.

### Кэши

| Кэш | Папка | Правило |
|---|---|---|
| `@PlayerCache` | `filesDir/exoplayer` | LRU, по умолчанию 1024 МБ, −1 — без предела |
| `@DownloadCache` | `filesDir/download` | без вытеснения |

## База данных

Room, файл `song.db`, `InternalDatabase` версии 40; схемы — `app/schemas`.

- **Таблицы (19):** Song, Artist, Album, Playlist; связи SongArtistMap, SongAlbumMap, AlbumArtistMap, PlaylistSongMap, RelatedSongMap; Format, Lyrics, Event, PlayCount, SearchHistory, SetVideoId, RecognitionHistory, SpeedDialItem, Podcast, LocalTagOverride.
- **Views (3):** SortedSongArtistMap, SortedSongAlbumMap, PlaylistSongMapPreview.
- **Обёртка `MusicDatabase`** делегирует методы DAO. `query { }` и `transaction { }` выполняются асинхронно, ошибку пишут в лог и дальше не передают. Нужен результат или ошибка — `withTransaction`.
- **Миграции:** в основном AutoMigration, ручные — `MIGRATION_1_2`, `21_24`, `22_24`, `24_25`. Перед обновлением схемы файл базы копируется в `filesDir/database_backups`.
- Включён `fallbackToDestructiveMigration()` — см. [gotchas.md](gotchas.md).

## Настройки

- DataStore `settings`; ключи `XxxKey` — в `constants/PreferenceKeys.kt`.
- В Compose — `rememberPreference(Key, defaultValue)` и `rememberEnumPreference`. Первый кадр берётся из `settingsSnapshot`, а не из значений по умолчанию.
- Запись вне Compose — `safeDataStoreEdit { }`: создаёт папку и ловит `IOException`.
- `dataStore.get(key, default)` блокирует поток (`runBlocking`).

## Тексты песен

`LyricsProviderRegistry` хранит источники и порядок. По умолчанию: Paxsenix → LrcLib → BetterLyrics → YouTubeSubtitle → YouTube → KuGou → LyricsPlus. Порядок обоснован комментарием в файле; пользователь может его менять.

## Blaze Together (совместное прослушивание)

WebSocket и protobuf (`proto/listentogether.proto`; Java-код создаёт задача `generateProto` в `app/src/main/java`, он в `.gitignore`). Серверы — в `ListenTogetherServers.kt`: свой сервер автора (по умолчанию) и общий сервер сообщества Metrolist, где создавать комнаты могут только разрешённые клиенты.

## Внешние сервисы

| Для чего | Что |
|---|---|
| музыка | YouTube / InnerTube, Return YouTube Dislike, SponsorBlock |
| тексты | LRCLIB, KuGou, Better Lyrics, LyricsPlus, Paxsenix |
| перевод текстов | DeepL, OpenRouter, Mistral |
| импорт плейлистов | Spotify, Deezer, JioSaavn, Gaana и другие (`utils/PlaylistSources`, `Spotify*`) |
| история и статус | Last.fm, ListenBrainz, Discord |
| звук | AutoEQ (данные с GitHub) |
| распознавание | Shazam |
| обновления | GitHub Releases upstream, запасной адрес — сайт автора |

## Сборка

### Flavors

| Flavor | Cast | Апдейтер | Для чего |
|---|---|---|---|
| `foss` (по умолчанию) | нет | есть | `Blazify.apk` на GitHub |
| `gms` | есть | есть | `Blazify-gms.apk` |
| `izzy` | нет | нет | F-Droid, IzzyOnDroid; воспроизводимая, без ключей Last.fm |

Различия — в `app/src/{foss,gms,izzy}`: `CastOptionsProvider`, `CastConnectionHandler`, `CastButton`. Меняется интерфейс одного — менять во всех трёх.

### Параметры

| Что | Где |
|---|---|
| подпись release | `app/keystore/release.keystore` + `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` из переменных окружения или `local.properties`; без них — debug-ключ |
| Last.fm | `LASTFM_API_KEY`, `LASTFM_SECRET` — там же |
| имя и id сборки | `BLAZIFY_APPLICATION_ID`, `BLAZIFY_APP_NAME` |
| debug-ключ | `BLAZIFY_DEBUG_KEYSTORE_PATH`, `…_PASSWORD`, `BLAZIFY_DEBUG_KEY_ALIAS`, `…_PASSWORD` |
| проверка окон | `-PforceFestival=diwali`, `-PforceStarPrompt=true`, `-PforceUpdatePrompt=true` |
| отчёты Compose | `-PenableComposeCompilerReports=true` |

Gradle: heap 4 ГБ, параллельная сборка, configuration cache; build cache выключен.

## Строки и переводы

- `res/values/strings.xml` — унаследованные строки, `res/values/blazify_strings.xml` — новые. Новую строку добавлять в `blazify_strings.xml`.
- Переводы — `res/values-*` с теми же двумя файлами, часть языков только с `blazify_strings.xml`. Ведутся через Weblate; отсутствие перевода lint не считает ошибкой (`app/lint.xml`).
- Changelog в приложении — `app/src/main/assets/changelog.json`, собирает `scripts/bundle_changelog.py`.
- Карточки «What's new» — новый `WhatsNewRelease` сверху списка в `WhatsNewCatalog.kt` и строки к нему; версия должна совпасть с `versionName`.

## Сайт и скрипты

`docs/` — сайт на 16 языках. Руками правятся английские страницы, остальные создаёт `scripts/site_i18n.py` из `website-i18n/*.json`.

| Скрипт | Что делает |
|---|---|
| `site_i18n.py` | `extract`, `build`, `missing` — переводы сайта и sitemap |
| `bundle_changelog.py` | обновляет `changelog.json` |
| `publish_backup.py` | копирует релиз на GitLab и Codeberg; рассчитан на машину и токены автора |
| `sync_player_configs.py` | сливает таблицу плееров из Metrolist; работает по расписанию на GitLab автора |

## Тесты

Unit-тесты — `app/src/test` (52 файла), `innertube/src/test`, `betterlyrics/src/test`. Инструментальных тестов и CI в репозитории нет. `VideoArtLiveCheck` в `innertube` предназначен для проверки на живом YouTube.
