# Стиль

Стиль автора upstream. В этом репозитории следуем ему: форк должен читаться как один проект, а правки — годиться для PR. Он важнее общих привычек агента. Описано по коду и по всей истории коммитов на 2026-12-23.

## Коммиты

Язык — английский. Подписей (`Co-Authored-By`, `Signed-off-by`) в истории нет, и мы их не добавляем. Префиксов `feat:`, `fix:` автор не использует.

### Как пишет сейчас (ноябрь — декабрь 2026)

Так пишем и мы.

- **Одна строка, без тела.** Из 474 коммитов этого периода тело есть у 9.
- **Полное предложение о том, что теперь видит или слышит пользователь**, в настоящем времени. Не «Fix bug in X», а новое поведение.
- С заглавной буквы, **без точки в конце**. Длина не ограничена: часто 100–250 символов.
- Нередко сказано, как было раньше: «no longer …», «instead of …». После двоеточия — причина или подробности.
- Названия из интерфейса — как на экране: Quick picks, Liked, Hide video songs.
- Технические имена — только если без них непонятно.
- Issue — в скобках в конце: `(issue 72)` или `(#64)`.
- Один коммит — одно изменение, обычно 1–4 файла. Переводы, тесты и сайт — часто отдельными коммитами.

Примеры:

```
A pause pressed while a navigation voice or the Assistant is speaking holds: the music no longer comes back by itself when that voice ends
Songs still play from the other sources when YouTube Music turns the first request away, as with an expired sign-in (issue 72)
History shows the music videos you played with Hide video songs on: the setting is for search results, and History is your own listening, as Liked and your playlists are
Remove an editor tool's state files added by mistake, and keep them out
Connection page in every language, its title stays while scrolling, and the password field shows a key
```

Служебные изменения — тоже по-человечески, иногда с областью: `Website: …`, `Roadmap: …`, `What's new: …`, `Tests: …`, `French: …`, `Discord: …`. Релиз — `9.21.0 (166)`.

### Как писал раньше

| Период | Заголовок | Тело |
|---|---|---|
| июль — август | короткий, часто «Область: глагол …» — `NOTICE: credit InnerTune directly as the upstream origin` | почти всегда: 192 из 205 |
| сентябрь — октябрь | короткая фраза — `Thank the projects Blazify is built on` | примерно у половины: 288 из 525 |
| ноябрь — декабрь | длинное предложение | редко: 9 из 474 |

Тело, если оно есть, — обычный рассказ с переносом около 70–90 символов: что было не так, почему, что теперь. Добавлять его стоит, только когда большое изменение не помещается в предложение. Образцы: `ba74dbbd`, `836702d5`.

## Код

### Заголовок файла

```kotlin
/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */
```

В 306 файлах, пришедших из Metrolist, есть вторая строка ` * Metrolist Project (C) 2026`. Её не удалять. В новый файл её не ставить. Часть файлов без заголовка (Discord, `innertube` и другие) — отдельно не исправлять.

### Оформление

- Отступ 4 пробела, trailing comma, перед `package` пустая строка.
- Длинные выражения переносятся сразу после `=`:

```kotlin
val state =
    remember {
        …
    }
```

- Параметры и вызовы в цепочке — каждый на своей строке, если не помещаются; короткое остаётся в одну. Жёсткого предела длины нет, в Compose встречаются строки за 150 символов.
- Форматтер в сборку не подключён: чужой код попутно не переформатировать.
- Полное имя класса прямо в коде (`java.net.SocketTimeoutException`) вместо import встречается часто, это не ошибка.

### Приёмы

- Утилиты и хранилища состояния — `object`; то, чему нужны зависимости, — через Hilt.
- Константы — `private const val UPPER_SNAKE`, единица в имени: `STREAM_RESOLVE_TIMEOUT_MS`.
- Ошибки — `runCatching { }` с `getOrDefault`, `getOrElse`, `onFailure`; API возвращает `Result`.
- Состояние между потоками — `@Volatile`, блокировки — `synchronized`, фон — корутины на `Dispatchers.IO`.
- Варианты результата — `sealed interface` с `data class` и `data object`.
- Логи — `Timber.tag(TAG)`.
- Правило без Android выносится в чистую `internal`-функцию или `object`, чтобы его проверил тест: `parseProxyAddress`, `RadioPicks.isClip`, `WhatsNewGate.decide`. Для подмены в тестах есть функции с суффиксом `ForTest`.

### Compose

- Экран — функция `XxxSettings(navController)` или `XxxScreen(...)`; части экрана — `private` ниже в том же файле.
- Настройка: `val (value, onValueChange) = rememberPreference(XxxKey, defaultValue = …)`.
- Тексты — только `stringResource`, иконки — `painterResource(R.drawable.…)`, цвета — `MaterialTheme.colorScheme`.
- Содержимое — с отступом `LocalPlayerAwareWindowInsets`, иначе его закроет мини-плеер; на широких экранах — `widthIn(max = 600.dp)`.
- Анимации рассчитаны экономно: идут, пока видны, значения читаются при рисовании.

### Комментарии

Самая узнаваемая черта автора. Комментарии на английском, полными предложениями, простыми словами, и объясняют **почему**, а не что:

- какой была ошибка и что видел человек: «Dropping it played the next song in the list instead, so a tap on a music video in Liked started a different song»;
- при каких условиях она возникает: модель телефона, версия Android, числа замеров;
- что произойдёт, если код «упростить».

KDoc — у функций и классов с неочевидным правилом, без `@param` и `@return`; ссылки в квадратных скобках: `[mediaItemIndex]`. Очевидный код не комментируется.

## Тесты

- JUnit 4, файл `XxxTest.kt` в том же пакете. Нужен Android — `RobolectricTestRunner` и `@Config(sdk = [33], application = android.app.Application::class)`.
- Имя — предложение в обратных кавычках: `` `the tapped song stays even when it is a clip` ``.
- Проверки — `org.junit.Assert`, данные создаёт маленькая функция внутри класса (`song("a", seconds = 63)`), без библиотек mock-объектов.
- Пояснение к случаю — в конце строки: `// the seed is short itself`.

## Тексты для людей

- README, ROADMAP, changelog, строки интерфейса: простой английский, короткие предложения, что изменилось для слушателя, без внутренних терминов.
- Строки — в `blazify_strings.xml`, имя `snake_case` с областью впереди: `connection_test_ok`. Пояснение под переключателем — то же имя с `_desc`. Разделы файла отмечены XML-комментариями.
- «Blazify», «Blaze», «Blaze Together» не переводятся.
- Changelog для fastlane — меньше 500 символов.
- Память проекта (`AGENTS.md`, `docs/ai/`) — на русском, коротко.
