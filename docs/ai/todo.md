# Задачи

Что в работе и что дальше. Выполненное удаляется — история есть в git.

## В работе

Issues по замечаниям со скриншотов от 2026-12-22. Открыты 2026-12-23. На 2026-12-25 ответа автора нет, последняя его активность в репозитории — 2026-12-20. Делаем у себя, не дожидаясь ответа, каждую задачу в своей ветке ([decisions.md](decisions.md)). Разбор багов — в [bugs.md](bugs.md).

- [ ] [#87](https://github.com/rajendra7169/blazify/issues/87) — «Музыка на устройстве» после отказа в разрешении. Сделано и влито в `main` 2026-12-25, ветка `fix/audio-permission-denied`. Осталось: PR, когда автор ответит
- [ ] [#88](https://github.com/rajendra7169/blazify/issues/88) — высота рядов с карточками: один PR на все места
- [ ] [#89](https://github.com/rajendra7169/blazify/issues/89) — стёртый запрос возвращается в поиск после смены вкладки
- [ ] [#91](https://github.com/rajendra7169/blazify/issues/91) — раскрытые панели заходят под строку состояния, внизу щель: один PR на все панели
- [ ] [#90](https://github.com/rajendra7169/blazify/issues/90) — предложение: показать, что ряд кнопок в меню песни и плеера листается (`NewActionRow` в `NewMenuComponents.kt`; `PlayerMenu`, `SongMenu`, `YouTubeSongMenu`). Плитка 108 dp: на экране 384 dp третья обрезана всего на 8 dp и выглядит целой. Идея: ширина с расчётом, чтобы у края выглядывала половина плитки, как в `LyricEditor.kt` (`w = maxWidth / (floor(maxWidth / ITEM_W) - .5f)`). Бегущая строка в подписях — решение автора (`5ba33308`).

## Дальше

- [ ] Скачанные песни обычными файлами в «Музыке», на выбор в настройках. Делаем позже и сначала для себя, в форке; автору ([#25](https://github.com/rajendra7169/blazify/issues/25)) — возможно, потом. Решение — в [decisions.md](decisions.md).
  - Подход: качать как сейчас в `downloadCache`, по `STATE_COMPLETED` собрать файл (чтение — `DownloadUtil.songReader()`, запись — `MediaStore`, образец — `saveToPublicDocuments` в `PlaylistExporter.kt`), проверить его, затем `downloadCache.removeResource(id)`, но не `removeDownload`: тот снимет отметку «скачано». Без перекодирования: Opus из WebM в Ogg, AAC в обычный M4A.
  - Плеер: ветка по образцу `LocalMusic.isLocal` в `createDataSourceFactory` (`MusicService.kt`), id песни остаётся от YouTube; нет файла — играть из сети.
  - Научить видеть файл: `MusicService.kt` (офлайн-проверки и проверка целости загрузки), `OfflineSongs.kt`, `CachePlaylistViewModel.kt`, `YoursViewModel.kt`, `StorageSettings.kt`, `songReader()`; «Удалить из скачанных» должно удалять файл.
  - Учесть: теги и обложку `MediaMuxer` не пишет; Android 8–9 требует `WRITE_EXTERNAL_STORAGE`; файлы попадут в «Музыку на устройстве» (`LocalMusic.kt`) дублями; файл могут удалить снаружи; после переустановки приложение им не владелец.
  - Прежние попытки в Metrolist, все закрыты без слияния: PR #3122 (папка на выбор, теги), #4431 (сразу в папку), #4544 (копия в Downloads).
- [ ] Проверить оставшиеся команды из `AGENTS.md`: тесты `:innertube` и `:betterlyrics`

## Открытые вопросы

- Если форк будет раздаваться отдельно: свой `applicationId`, имя и адреса вместо авторских ([gotchas.md](gotchas.md), «Приложение из форка связано с автором»). Пока всё как в upstream.
