<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Открывает автоматизацию устройства для ИИ-агентов по протоколу Model Context Protocol</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Языки

******

Текущий README.md поддерживает следующие языки:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ko.md)
- Русский [ru] # текущий
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ar.md)

******

### Введение

******

MCP Server превращает Android-устройство с AutoJs6 в сервер [Model Context Protocol](https://modelcontextprotocol.io). ИИ-агенты на ПК, такие как Claude Code, Cursor или MCP Inspector, подключаются к телефону по USB или Wi-Fi и с помощью инструментов запускают скрипты, читают журналы, изучают дерево узлов специальных возможностей, нажимают и вводят текст, делают снимки экрана и работают с файлами и приложениями. С установленными плагинами AutoJs6 они также распознают текст и штрихкоды на экране или в изображениях, ищут изображения и цвета, переводят китайский текст в пиньинь и читают сведения о медиафайлах. Плагины могут и сами описывать свои инструменты (например преобразование между упрощёнными и традиционными иероглифами), а MCP Server предоставляет их группами по плагинам.

Сервер работает в собственном процессе плагина и доступен через единственную конечную точку Streamable HTTP. AutoJs6 передает плагину брокер возможностей через Binder, поэтому каждый вызов инструмента выполняется хостом с его существующими разрешениями, движками и службой специальных возможностей; плагин никогда не дублирует функциональность хоста.

******

### Состояние

******

Версия 1.4.0: 39 встроенных инструментов (35 включены по умолчанию) и 8 инструментов возможностей плагинов, ресурсы и подсказки MCP, переключатель в панели AutoJs6 и страница настроек плагина. Требуется AutoJs6 6.8.0 (сборка 5298) или новее; инструменты возможностей плагинов появляются, только пока соответствующий плагин AutoJs6 установлен и включен, они и инструменты зарегистрированных скриптов скрыты на хостах без их поддержки, а необязательным ресурсам autojs6://docs/ также нужны плагин AutoJs6 Offline Docs и хост с методами ретрансляции. Инструменты, которые описывают сами плагины AutoJs6 (например opencc_convert из 3-Hanzi CC), перечисляются дополнительно, группами по плагинам, в AutoJs6 6.8.0 и новее. Ход работ и свидетельства записаны в [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md).

******

### Возможности

******

Плагин предоставляет следующие возможности:

- Настройки телефона для состояния сервера, USB, порта и LAN, просмотра/копирования/замены токена, отзыва сопряжений, групп инструментов и root, режима разработчика, копирования конфигураций Claude Code / Cursor / Codex / VS Code / HTTP (также в виде QR-кода) и истории выпусков с оформлением AutoJs6. Сеть применяется перезапуском сервера; токены и разрешения действуют сразу. Секретные окна блокируют снимки экрана. Карточка "Подключение" вверху объединяет переключатель "Разрешить подключения из локальной сети", текущие адреса в локальной сети и "Копировать настройки клиента"; в карточке "Разрешения инструментов" есть "Разрешить все" и "Восстановить по умолчанию".
- Выполнение скриптов: запуск JavaScript из текста или файла внутри AutoJs6, просмотр и остановка движков, чтение последнего вывода консоли.
- Интерфейс специальных возможностей: выгрузка дерева узлов в компактном текстовом формате, поиск узлов с помощью синтаксиса селекторов AutoJs6, нажатие, долгое нажатие, прокрутка, ввод текста и глобальные клавиши, такие как Назад и Домой.
- Группа снимков экрана (P3.3): screen_capture возвращает изображения MCP с обрезкой, scale или maxWidth, JPEG / PNG / WebP и выбором качества. По умолчанию JPEG, качество 70, длинная сторона 1280 px. При превышении 4 MiB base64 качество или размер уменьшаются, изменения отражаются в метаданных. screen_state сообщает состояние экрана, размеры, ориентацию и плотность. Резервный путь MediaProjection требует AutoJs6, собранный 2026-09-13 или позже, и согласие на телефоне, повторно используемое сеансом хоста. С annotate: true на изображении рисуются ссылки #n последнего ui_dump (рамка и подпись для каждого узла), чтобы сопоставить их с тем, что видно на экране.
- Инструменты рабочего каталога (P3.4): files_list / stat / read / write / mkdir / rename / delete, editor_open с нумерацией строк и столбцов от 1, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast и shell_exec. Двоичное чтение возвращает base64, до 1 MiB исходных данных. Запись также ограничена бюджетом запроса хоста (обычно 96 KiB с экранированием JSON). Удаление и Shell выключены по умолчанию; root требует allowShellRoot и разрешение shell.root хоста. Нужна соответствующая сборка хоста P3.4.
- Ресурсы MCP (P3.5) предоставляют доступ только для чтения к рабочим файлам, встроенным примерам, офлайн-документации при установленном плагине AutoJs6 Offline Docs, сведениям об устройстве и последним сообщениям консоли с учетом сопряжения и групп. Чтение текста и двоичных данных сообщает об усечении. Шаблоны write_autojs6_script, automate_task и debug_selector доступны на английском и китайском, для остальных языков телефона используется английский.
- Инструменты возможностей плагинов: распознавание текста OCR, распознавание штрихкодов, поиск изображений и цветов OpenCV, преобразование в пиньинь Pinyin и Pinyin4j, медиаданные MediaInfo. Каждый инструмент появляется, только пока соответствующий плагин AutoJs6 установлен и включен, а после установки, удаления или отключения плагина клиенты получают уведомление об изменении списка инструментов. Распознавание работает с экраном (image "screen", общий с screen_capture лимит 30 снимков в минуту) или с изображениями в рабочем каталоге, и изображения не покидают телефон; при включенном "Разрешить чтение общего хранилища" доступны и файлы, например фото и загрузки. device_info показывает состояние каждого семейства плагинов с подсказкой по установке.
- Зарегистрированные скрипты: script_catalog показывает скрипты, которые вы зарегистрировали для моделей комментарием @agent или в project.json (описание, параметры, уровень риска, нужно ли спрашивать перед запуском), а script_registered_run запускает скрипт с аргументами, проверенными по зарегистрированным параметрам, и возвращает значение, о котором сообщил скрипт. Риск и требование подтверждения передаются клиенту, который спрашивает вас перед запуском такого скрипта.
- Инструменты, которые описывают сами плагины: инструменты, объявленные плагинами AutoJs6 (название, описание, формат аргументов и уровень риска пишет автор плагина, например opencc_convert из 3-Hanzi CC), появляются в списке инструментов группами по плагинам, а AutoJs6 проверяет аргументы по объявленному формату. В разделе настроек "Инструменты плагинов" официальные плагины включены по умолчанию, сторонние плагины сначала разрешаются в центре плагинов AutoJs6, а затем включаются вручную; инструментам, которые записывают, удаляют или выходят в сеть, нужен также второй переключатель группы. Аргументы-изображения принимают "screen" (общий лимит снимков с screen_capture) или путь; созданные инструментом файлы записываются в plugin-outputs рабочего каталога с расширением, соответствующим их фактическому формату, и возвращаются их пути (outputPaths задаёт место и никогда не заменяет существующий файл), для изображений до 1 MiB прилагается превью; поле pluginTools в device_info показывает состояние и переключатели каждого плагина.
- Способы подключения: USB через `adb forward`, локальная сеть с явным включением и stdio-мост на стороне ПК для клиентов без HTTP-транспорта.
- Безопасность: сменяемый bearer-токен, подтверждение сопряжения на телефоне при первом использовании и переключатели инструментов по группам; по умолчанию сервер слушает только интерфейс обратной петли. Подключения из локальной сети могут обходиться без токена; тогда каждый компьютер подтверждается на телефоне по имени клиента и IP-адресу. Подключения через интерфейс обратной петли всегда требуют токен.
- Инструмент MCP device_start_remote_server запускает режим сервера AutoJs6 на телефоне (TCP 7347), возвращает состояние прослушивания и число подключений, сохраняя существующие подключения при повторных вызовах; требуется совместимый хост, при отсутствии доступа к локальной сети предлагается разрешить его на телефоне.

******

### Инструменты

******

Таблица ниже сгенерирована из снимка каталога инструментов плагина (`app/src/test/resources/tool-catalog.snapshot.json`); описания приведены на английском в том виде, в каком их получают клиенты, а каждую группу можно отключить на странице настроек:

| Инструмент | Группа | По умолчанию | Описание |
|---|---|---|---|
| `device_ping` | `device` | вкл | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | вкл | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | вкл | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | вкл | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | вкл | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | вкл | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | вкл | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | вкл | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | вкл | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | вкл | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | вкл | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | вкл | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | вкл | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | вкл | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | вкл | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | вкл | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | вкл | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | вкл | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | вкл | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | вкл | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | выкл | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | выкл | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | вкл | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | вкл | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | вкл | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | вкл | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | вкл | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | вкл | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | вкл | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | вкл | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | выкл | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | вкл | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | вкл | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | вкл | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | вкл | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | вкл | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | вкл | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | вкл | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | вкл | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | выкл | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | вкл | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | вкл | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | вкл | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | вкл | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | вкл | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | вкл | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | вкл | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | вкл | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### Использование

******

1. Установите APK плагина из [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) на устройство с AutoJs6 сборки 5298 (6.8.0) или новее.
2. Откройте центр плагинов AutoJs6, убедитесь, что `MCP Server` распознан, и включите его. Официальные выпуски проходят проверку подписи автоматически.
3. Включите MCP Server в боковой панели AutoJs6. Удерживайте заголовок или откройте настройки из Центра плагинов. Скопируйте конфигурацию клиента ПК.
4. На ПК выполните `adb forward tcp:9637 tcp:9637` и укажите клиенту MCP адрес `http://127.0.0.1:9637/mcp`, используя токен как bearer-учетные данные.
5. Подтвердите первый запрос сопряжения на телефоне. По окончании остановите сервер из панели, настроек или уведомления.

> Переключатель MCP Server с подсказками установки, активации, разрешений и совместимости; синхронизация остановки из уведомления; сохранение настроек при переподключении; проверенный вход в общие настройки из панели и Центра плагинов. Восстанавливает сервер при открытии AutoJs6, кроме остановки пользователем при отсутствии хоста; без запуска при загрузке устройства.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="Переключатель MCP Server в панели AutoJs6" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="Страница настроек MCP Server" width="300" />
</p>

******

### Настройка клиента

******

Claude Code регистрирует сервер одной командой; другие клиенты используют тот же URL и заголовок в своей конфигурации MCP:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

Включите MCP Server в боковой панели AutoJs6. Удерживайте заголовок или откройте настройки из Центра плагинов. Скопируйте конфигурацию клиента ПК. Подтвердите первый запрос сопряжения на телефоне. По окончании остановите сервер из панели, настроек или уведомления.

******

### Пути подключения

******

USB: `adb forward tcp:9637 tcp:9637` пробрасывает порт телефона на ПК; при нескольких устройствах добавьте `-s <serial>` (узнайте его через `adb devices`), эмуляторы работают так же. Если порт занят с любой стороны, измените его на странице настроек и пробросьте новый. Карточка подключения предлагает готовую команду проброса для копирования.

Локальная сеть: включите "Разрешить подключения из локальной сети" на странице настроек. Страница покажет текущие адреса телефона (они следуют за изменениями Wi-Fi) и напомнит, что клиент должен быть в той же сети; гостевые сети, изоляция точки доступа и брандмауэр ПК мешают чаще всего. Запросы сопряжения из локальной сети помечаются, а пока сервер доступен из сети, ежедневное уведомление напоминает об этом; напоминание можно отключить. На Android 17 и новее разрешите доступ к устройствам поблизости перед включением этого плагина в центре плагинов AutoJs6. Разрешением локальной сети также можно управлять на странице настроек плагина. Без разрешения плагин остается выключенным, а автозапуск пропускается без уведомления. Разрешение принадлежит плагину и не зависит от разрешения AutoJs6. Переключатель и адреса находятся в карточке "Подключение" в начале страницы настроек (адреса с настроенным портом видны даже при остановленном сервере, а если телефон не подключен к локальной сети, об этом сообщается). Нажмите "Копировать настройки клиента" и выберите клиент и адрес, чтобы скопировать готовую конфигурацию; если в ней есть токен, храните ее в надежном месте.

Оба пути используют один и тот же токен и одно и то же сопряжение на телефоне. Клиенты без транспорта HTTP используют мост stdio, описанный в разделе Клиенты. Исключение: если "Требовать токен доступа для подключений из локальной сети" выключено, подключениям из локальной сети токен не нужен и конфигурации, скопированные для адреса в локальной сети, его не содержат, но каждый компьютер сначала нужно подтвердить на телефоне; подключения по USB всегда требуют токен.

******

### Клиенты

******

Страница настроек копирует готовую конфигурацию с настоящим токеном для каждого клиента ниже; здесь во фрагментах вместо него стоит `<token>`. Все клиенты используют Streamable HTTP с заголовком Authorization, а первый вызов нового клиента подтверждается на телефоне. Проверены: Claude Code, Codex CLI, MCP Inspector, VS Code Copilot Chat, Cursor CLI и Claude Desktop (через мост); остальные клиенты используют тот же URL и заголовок, но сопровождающий их еще не тестировал.

Claude Code: выполните команду из раздела "Настройка клиента" (страница настроек копирует ее вместе с токеном); затем `claude mcp list` покажет `autojs6` как Connected.

Cursor: добавьте запись ниже в `mcp.json` (CLI Cursor `cursor-agent` читает тот же `~/.cursor/mcp.json`):

```json
{
  "mcpServers": {
    "autojs6": {
      "url": "http://127.0.0.1:9637/mcp",
      "headers": {
        "Authorization": "Bearer <token>"
      }
    }
  }
}
```

VS Code (Copilot Chat): выполните команду `MCP: Open User Configuration` и добавьте содержимое ниже в открывшийся `mcp.json`; ключ верхнего уровня `servers`, а не `mcpServers`, поэтому универсальный фрагмент JSON не подходит как есть. При первом запуске сервера VS Code запрашивает токен и хранит его в своем хранилище секретов, а не в файле (кнопка "Копировать токен" в диалоге "VS Code mcp.json" на странице настроек копирует его):

```json
{
  "inputs": [
    {
      "type": "promptString",
      "id": "autojs6-token",
      "description": "AutoJs6 MCP Server token",
      "password": true
    }
  ],
  "servers": {
    "autojs6": {
      "type": "http",
      "url": "http://127.0.0.1:9637/mcp",
      "headers": {
        "Authorization": "Bearer ${input:autojs6-token}"
      }
    }
  }
}
```

Codex CLI: поместите токен в переменную окружения `AUTOJS6_MCP_TOKEN` (страница настроек копирует для этого команду PowerShell) и добавьте сервер в `config.toml` либо выполните `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN`:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: режим CLI не требует дополнительной настройки, а веб-интерфейс обращается к телефону через собственный прокси на Node. Включайте режим разработчика на странице настроек только если страница браузера подключается к конечной точке напрямую:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline, Gemini CLI и похожие клиенты: используйте тот же URL и заголовок в их конфигурации MCP; страница настроек предлагает универсальный фрагмент JSON с `"type": "http"` (ключ верхнего уровня `mcpServers`).

Claude Desktop и другие клиенты только со stdio: установите мост командой `npm install -g autojs6-mcp-bridge`, зарегистрируйте `autojs6-mcp-bridge --serial <serial>` как stdio-сервер и поместите `AUTOJS6_MCP_TOKEN` в блок переменных окружения (фрагменты для Claude Desktop и Claude Code есть в [README моста](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge)). Мост 0.1.1 (Node.js 22 или новее) работает с плагином 1.0.1 и новее, передает версию протокола клиента без изменений и сам открывает новый сеанс, когда слушатель на телефоне перезапускается (с 0.1.0 для Node.js 18 и новее сервер в клиенте тогда приходилось перезапускать); проверен с Claude Code 2.1.257 и Claude Desktop 2.9939 по stdio. В Windows надежнее запускать глобально установленный `autojs6-mcp-bridge/dist/cli.js` через `node`, чем через `npx`.

******

### Частые вопросы

******

- 401 Unauthorized: токен отсутствует, введен с ошибкой или был заменен. Скопируйте конфигурацию со страницы настроек заново; после смены токена новое значение нужно каждому клиенту.
- VS Code показывает запрос OAuth или регистрации клиента: при неверном токене VS Code сначала пробует обнаружение OAuth и динамическую регистрацию клиента, а плагин принимает только статический токен. Отмените запрос, удалите сохраненное VS Code значение ввода, введите токен заново и перезапустите сервер.
- Таймаут сопряжения: первый вызов нового клиента около минуты ждет нажатия Разрешить на телефоне. Разблокируйте телефон, примите диалог или действие в уведомлении и повторите вызов. Отказ включает короткую паузу, после которой следующий вызов спросит снова.
- PAIRING_REQUIRED или нет инструментов в локальной сети без токена: пока "Требовать токен доступа для подключений из локальной сети" выключено, несопряженному компьютеру сразу отказывают во всех запросах, кроме открытия подключения (включая список инструментов), а на телефоне одновременно появляется запрос сопряжения. Нажмите Разрешить на телефоне, затем переподключите клиент. Сопряжения различаются по имени клиента и IP-адресу, поэтому компьютер, у которого сменился IP-адрес, или компьютер, ранее сопряженный только с токеном, спросят снова.
- HOST_UNAVAILABLE: AutoJs6 не запущен или сессия плагина закрыта. Откройте AutoJs6, оставьте переключатель в боковом меню включенным и проверьте состояние подключения на странице настроек.
- Инструменты возможностей плагинов не видны или возвращают PLUGIN_UNAVAILABLE: соответствующий плагин AutoJs6 не установлен, отключен или несовместим, либо версия AutoJs6 слишком старая. Вызовите `device_info`, чтобы увидеть состояние и подсказку для каждого семейства плагинов; после установки или включения плагина в центре плагинов AutoJs6 список инструментов обновится сам.
- Инструменты плагина не появляются или отвечают TOOL_DISABLED: сторонний плагин сначала нужно разрешить в центре плагинов AutoJs6, затем включить его группу в разделе "Инструменты плагинов" настроек; инструментам, которые записывают, удаляют или выходят в сеть, нужен также второй переключатель группы. Вызовите `device_info`, чтобы увидеть состояние и подсказку каждого плагина в pluginTools.
- Сообщение об отсутствии рабочего каталога: только что установленный и ни разу не открытый AutoJs6 мог еще не создать рабочий каталог (по умолчанию /sdcard/Scripts), и файловые инструменты и script_run сообщают об этом. Создайте эту папку на телефоне или выберите существующую в AutoJs6: Настройки > Проводник файлов > Путь к рабочему каталогу.
- Соединение отклонено (`ECONNREFUSED`): переключатель в боковом меню выключен или `adb forward` на компьютере пропал. Перезапуск сервера adb (переподключение устройства или перезапуск adb другим инструментом) удаляет все перенаправления; снова выполните `adb -s <serial> forward tcp:9637 tcp:9637` или позвольте мосту создать перенаправление с `--serial` (при выходе он его удаляет).
- Специальные возможности выключены: инструментам `ui_*` и захвату экрана нужна служба специальных возможностей AutoJs6. Вызовите `device_ensure_accessibility` или включите службу в системных настройках специальных возможностей.
- Разрешение на захват экрана: пока служба специальных возможностей выключена (или на Android 10 и ниже), `screen_capture`, `ocr_recognize` и инструменты штрихкодов и OpenCV, читающие экран, используют MediaProjection, и в первый раз на телефоне появляется диалог разрешения захвата экрана AutoJs6. После разрешения проекция сохраняется (в это время AutoJs6 показывает уведомление о захвате экрана), и следующие снимки больше не запрашивают разрешение, пока вы не выключите переключатель "Сервер MCP" в боковом меню, процесс MCP Server не завершится или вы не нажмете "Остановить" в уведомлении о захвате экрана (AutoJs6 6.8.1 и новее); отключение клиента ее не завершает. После отказа или если в течение минуты не было ответа, та же сессия MCP в течение 60 с сразу получает ошибку с объяснением вместо нового диалога: включите службу специальных возможностей AutoJs6 и повторите (на Android 11 и новее захвату экрана тогда не нужно разрешение) или повторите через 60 с.
- Порт занят: боковое меню сообщает `port_in_use`. Измените порт на странице настроек и пробросьте новый порт через adb.
- Локальная сеть недоступна: включите доступ из локальной сети, используйте адрес со страницы настроек, держите ПК и телефон в одной сети без гостевой изоляции и разрешите порт в брандмауэре ПК. Энергосбережение Wi-Fi на телефоне добавляет несколько сотен миллисекунд к каждому вызову.
- Сервер пропал после выключения экрана: телефоны, ограничивающие использование батареи приложением (HyperOS и MIUI делают это для сторонних приложений по умолчанию), останавливают foreground-сервис примерно через минуту после выключения экрана на батарее. Страница настроек тогда показывает предупреждение с кнопкой "Настройки батареи"; выберите там "Без ограничений" для MCP Server. Необязательный параметр "Останавливать при простое" (по умолчанию выключен) тоже останавливает сервер после выбранных минут без запросов и оставляет уведомление об этом.
- Нет подключения на Meizu Flyme: режим Flyme по умолчанию "Умная фоновая работа" без каких-либо сообщений блокирует подключение AutoJs6 к MCP Server, поэтому после включения переключателя в боковом меню появляется сообщение, что к плагину не удается подключиться или что система заблокировала подключение, а переключатель MCP Server в центре плагинов AutoJs6 сам выключается. В "Диспетчер телефона (手机管家) > Управление разрешениями (权限管理) > Управление фоновой работой (后台管理)" переключите MCP Server на "Разрешить работу в фоне" (允许后台运行); это настройка MCP Server, AutoJs6 может оставаться в режиме "Умная фоновая работа" (智能后台). Затем убедитесь в центре плагинов AutoJs6, что MCP Server включен, и снова включите переключатель в боковом меню. В первый раз (если MCP Server еще ни разу не открывался) включите его из центра плагинов AutoJs6. Проверено на Flyme 8; в других версиях названия пунктов меню могут отличаться.
- Cursor CLI отклоняет вызовы инструментов: `cursor-agent` запускает только инструменты из списка разрешенных, поэтому в режиме печати (`-p`) неразрешенный инструмент MCP отклоняется локально; запрос не доходит до телефона, и запрос на сопряжение не появляется. Добавьте `Mcp(autojs6:<имя инструмента>)` для каждого инструмента в `permissions.allow` файла `~/.cursor/cli-config.json`, например `Mcp(autojs6:device_info)`.

******

### Разрешения и безопасность

******

Плагин соблюдает явные границы:

- Точки входа Binder и страница настроек защищены разрешением подписи `org.autojs.permission.PLUGIN`, поэтому добраться до них может только AutoJs6; диалог сопряжения, его приемник и страница истории выпусков не экспортируются. Только foreground-сервис, в котором работает слушатель, принимает adb (`android.permission.DUMP`), и это переключатель запуска / остановки для разработчика.
- Разрешение INTERNET используется только для собственного HTTP-слушателя плагина; плагин не выполняет исходящих запросов и не собирает данные. Открытый HTTP разрешен конфигурацией сетевой безопасности только к loopback-адресам.
- Сервер по умолчанию слушает только 127.0.0.1. Доступ из локальной сети выключен, пока вы его не включите; после включения токен, подтверждение сопряжения, список разрешенных Host и ограничения частоты продолжают действовать в локальной сети, а ежедневное уведомление напоминает, что доступ включен. Исключение составляет переключатель "Требовать токен доступа для подключений из локальной сети" (по умолчанию включен; при выключении запрашивается повторное подтверждение): пока он выключен, клиенты из локальной сети подключаются без токена (присланный токен больше не проверяется), а каждый компьютер подтверждается на телефоне по имени клиента и IP-адресу; несопряженному компьютеру отказывается во всем, кроме initialize. Подключения через обратную петлю (проброс по USB) и другие приложения на телефоне всегда требуют токен. Риск: устройство в той же сети, занявшее IP-адрес сопряженного компьютера и назвавшееся тем же именем клиента, может воспользоваться его сопряжением, а трафик идет по незашифрованному HTTP, поэтому выключайте переключатель только в доверенной сети. Токен при этом сохраняется и снова используется после включения, так что клиентам, настроенным с токеном, обновляться не нужно.
- На Android 17 и новее разрешите доступ к устройствам поблизости перед включением этого плагина в центре плагинов AutoJs6. Разрешением локальной сети также можно управлять на странице настроек плагина. Без разрешения плагин остается выключенным, а автозапуск пропускается без уведомления. Разрешение принадлежит плагину и не зависит от разрешения AutoJs6.
- Токен доступа создается из безопасного источника случайных чисел, оборачивается ключом AES-GCM из Android Keystore и хранится в приватном хранилище плагина, которое никогда не попадает в резервные копии; резервное копирование и перенос между устройствами отключены. Страница настроек показывает только последние 4 символа, диалоги с полным токеном блокируют снимки экрана, а копии помечаются как конфиденциальные для буфера обмена.
- При экспорте вместе с настройками AutoJs6 (AutoJs6 6.8.1 или новее) в экспорт попадают токен доступа и сопряжённые клиенты: AutoJs6 по умолчанию не выбирает этот плагин, а после выбора шифрует его часть архива; храните экспортированный файл так же бережно, как сам токен. Импорт архива заменяет токен на телефоне; клиентам с другим токеном нужно перейти на импортированный.
- В журналах никогда нет токена, тел запросов, содержимого файлов или снимков экрана; плагин записывает только имена инструментов, имена клиентов и отпечатки токена. Это проверено через logcat на двух устройствах во время реальных вызовов работы с файлами и снимков экрана (docs/dev/p6-security-audit.md).
- Вызовы инструментов проходят через брокер возможностей AutoJs6 и никогда не выходят за пределы того, что разрешено самому хосту; команды оболочки, удаление файлов и жесты остаются выключенными, пока вы не включите их группы, а root-оболочке дополнительно нужны собственный переключатель и разрешение хоста. Чтение общего хранилища (фото, загрузки и т. п.) тоже выключено по умолчанию: только при включенном переключателе "Разрешить чтение общего хранилища" инструменты распознавания, медиаданных и списка / свойств читают там абсолютные пути, только для чтения и никогда в Android/data или Android/obb. "Разрешить все" в карточке "Разрешения инструментов" включает все перечисленное сразу (включая Shell с root и чтение общего хранилища), предварительно показав риск каждого пункта и запросив подтверждение; отмена ничего не меняет. "Восстановить по умолчанию" возвращает встроенные группы и эти два переключателя к значениям по умолчанию, не трогая инструменты плагинов.
- Сопряжения можно отозвать по одному или все сразу на странице настроек; отозванный клиент должен снова получить подтверждение на телефоне перед следующим вызовом инструмента. Ротация токена сохраняет сопряжения, но отключает каждого клиента, который еще использует старый токен.

Получайте плагин только со страницы официальных [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) или из центра плагинов AutoJs6. Пакеты из неизвестных источников могут не пройти проверку хоста или нести риски, даже если номер версии выглядит одинаково.

******

### Интерфейс плагина

******

Следующая информация предназначена разработчикам хоста AutoJs6 и плагинов; хост использует эти идентификаторы для обнаружения плагина и согласования совместимости:

```text
application id: io.github.supermonster003.autojs6.plugin.mcp.server
plugin id: mcp-server
engine: mcp-server
variant: default
service action: org.autojs.plugin.MCP_SERVER
service category: mcp-server
info action: org.autojs.plugin.INFO
aidl interface: org.autojs.plugin.mcp.server.api.IMcpServerPlugin
minimum host build: 5298 (6.8.0)
default endpoint: http://127.0.0.1:9637/mcp
```

`McpServerPluginService` реализует контракт mcp-server-api хоста `org.autojs.plugin.mcp.server.api.IMcpServerPlugin` в процессе `:mcp_server` и отвечает на `org.autojs.plugin.MCP_SERVER` (category `mcp-server`). `McpServerPluginInfoService` отвечает на `org.autojs.plugin.INFO` объектом PluginInfo. `WakeActivity` позволяет хосту активировать плагин.

******

### Дорожная карта

******

Этапы разработки плагина записаны в виде списка с отметками в ROADMAP.md, организованного по этапам с критериями приемки и уровнями доказательств. Реализованные возможности - это описанное выше и отмеченные пункты ROADMAP; неотмеченные пункты, включая P8 (публичный туннель и OAuth 2.1), не были реализованы.

- [Открыть ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### История выпусков

******

#### v1.4.0

_2026/12/03_

- `Подсказка` Если выключить "Требовать токен доступа для подключений из локальной сети", каждый компьютер, впервые подключающийся по локальной сети, нужно подтвердить на телефоне кнопкой "Разрешить" (компьютеры различаются по имени клиента и IP-адресу, поэтому компьютер, ранее сопряжённый с токеном, спросят ещё раз); после подтверждения переподключите клиент, чтобы увидеть инструменты. Подключения по USB (adb forward) всегда требуют токен
- `Функция` Карточка "Подключение" в начале страницы настроек теперь содержит переключатель "Разрешить подключения из локальной сети" и текущие адреса телефона в локальной сети: перечисляются все сетевые интерфейсы, адреса с настроенным портом видны даже при остановленном сервере, а если телефон не подключён к локальной сети, об этом сообщается. Новая кнопка "Копировать настройки клиента" копирует готовую конфигурацию для выбранных клиента и адреса; если в ней есть токен доступа, страница напоминает хранить его в надёжном месте
- `Функция` В карточке "Разрешения инструментов" появились "Разрешить все" и "Восстановить по умолчанию". "Разрешить все" сначала перечисляет риск каждого пункта (жесты по координатам, удаление файлов, команды Shell, Shell с root и чтение общего хранилища) и включает их все только после подтверждения (Shell с root по-прежнему нужно разрешить в AutoJs6); "Восстановить по умолчанию" возвращает встроенные группы инструментов и эти два переключателя к значениям по умолчанию, не трогая инструменты плагинов
- `Функция` Новый переключатель "Требовать токен доступа для подключений из локальной сети", по умолчанию включён; при выключении запрашивается повторное подтверждение. Пока он выключен, компьютеры локальной сети подключаются без токена (присланный токен больше не проверяется), но каждый компьютер сначала нужно подтвердить на телефоне, а несопряжённому компьютеру отказывается во всём, кроме открытия подключения; подключения по USB (петлевой интерфейс) и другие приложения на телефоне всегда требуют токен. Конфигурации, скопированные для адреса в локальной сети, в это время не содержат токена. Токен сохраняется и снова используется после включения переключателя, поэтому клиентам, настроенным с токеном, ничего менять не нужно. Переключатель экспортируется и импортируется вместе с настройками плагина
- `Исправление` Если оформление плагина отличалось от системного (например, светлая система и плагин, который следует тёмному AutoJs6), заставка при холодном запуске сначала показывалась в теме системы, а затем всё переключалось на оформление плагина. Теперь плагин сообщает системе своё оформление, поэтому на Android 12 и новее начиная со второго запуска после установки заставка сразу использует его (на Android 11 и более ранних версиях заставка по-прежнему следует системе)
- `Улучшение` При чтении настроек разрешений инструментов отсутствующий пункт теперь получает своё значение по умолчанию (раньше некоторые пункты считались выключенными); после обновления все переключатели групп остаются прежними
- `Улучшение` После отказа в разрешении на захват экрана на телефоне или если в течение минуты не было ответа, инструменты снимка экрана, OCR, поиска изображений и штрихкодов, читающие экран, больше не показывают диалог разрешения в течение 60 с в той же сессии клиента, а сразу возвращают ошибку с объяснением причины и советом включить службу специальных возможностей AutoJs6 или повторить через 60 с (раньше каждый вызов снова показывал диалог). Включение службы специальных возможностей или получение разрешения другим путем за это время прекращает ожидание. В описании инструмента screen_capture теперь сказано, что после разрешения проекция сохраняется, пока не выключен переключатель "Сервер MCP" в боковом меню или не нажата кнопка "Остановить" в уведомлении о захвате экрана

#### v1.3.1

_2026/11/20_

- `Улучшение` У значка плагина убран зелёный фон, прежнее изображение сохранено, а его цвет теперь зависит от светлой или тёмной темы
- `Улучшение` Страница "История выпусков" разворачивается и сворачивается по версиям: свёрнутая версия показывает дату и число записей в каждой категории, развёрнутая называет каждую категорию один раз; все версии можно развернуть или свернуть сразу, при открытии развёрнута новейшая, а подзаголовок показывает название плагина
- `Улучшение` Инструкция в центре плагинов переписана и разделена на четыре части: начало работы, основные возможности, требования и частые вопросы
- `Улучшение` В меню в правом верхнем углу страницы настроек добавлен пункт "Открыть общие настройки", который открывает страницу общих настроек этого плагина в AutoJs6 (нужен AutoJs6 6.8.1 или новее; в более ранних версиях этот пункт меню не показывается)
- `Зависимость` Добавлены Jetpack Compose BOM версии 2026.09.00 и androidx.activity:activity-compose версии 1.12.2 (страница истории выпусков)

#### v1.3.0

_2026/11/05_

- `Подсказка` Для экспорта и импорта настроек вместе с AutoJs6 нужна AutoJs6 6.8.1 или новее (ещё не выпущена); с более ранней AutoJs6 эта версия работает так же, как 1.2.0
- `Функция` Настройки плагина можно экспортировать и импортировать вместе с настройками AutoJs6, поэтому после смены телефона или переустановки не нужно настраивать его заново: порт, область прослушивания (только это устройство / локальная сеть), режим разработчика, дополнительные разрешённые имена хостов, напоминание о доступе по локальной сети, автоостановка при простое, переключатели групп инструментов и инструментов плагинов, переключатели root Shell и чтения общего хранилища, токен доступа и сопряжённые клиенты. Поскольку в них есть токен и записи о сопряжении, при экспорте плагин по умолчанию не выбран, а после выбора AutoJs6 шифрует его часть архива (чтобы импортировать её на другом телефоне, задайте пароль при экспорте). Импортированные настройки действуют сразу, а импортированные сопряжения добавляются к текущему списку; если сервер запущен и меняются порт, область прослушивания, режим разработчика или имена хостов, плагин сам перезапускает процесс сервера, и AutoJs6 снова открывает сервер (если в этот момент открыт диалог подтверждения сопряжения, настройки начнут действовать при следующем запуске процесса сервера)
- `Зависимость` Обновление локального модуля common-plugin-api до 1.1.0 (из сборки хоста AutoJs6 8fe6d154f9, хеш закреплён) для экспорта и импорта настроек
- `Зависимость` Добавлен org.json версии 20231013 (только для JVM-тестов)

##### Полная история выпусков

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-ru.md)

******

### Сборка и проверка

******

Этот раздел предназначен разработчикам, желающим собрать плагин из исходного кода; обычные пользователи могут просто установить готовый APK со страницы Releases.

Собрать отладочный APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

Запустить модульные тесты JVM и собрать APK инструментальных тестов:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

Собрать выпускной APK:

```powershell
.\gradlew.bat :app:assembleRelease
```

Собрать выпускной артефакт и добавить версию и контрольную сумму CRC32 к имени файла:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

Проверить, что источники многоязычной документации и сгенерированные артефакты синхронизированы (также проверяется в CI):

```powershell
py .python\generate_markdown.py --check
```

Для сборки требуются JDK 21 или новее и Android SDK 37; версии Gradle и плагинов централизованно управляются через `version.properties` и `io.github.supermonster003.autojs6-platform-versions`.

******

### Локализация и генерация документации

******

```text
.readme/common.json
.readme/lang_*.json
.readme/template_readme.md
.readme/template_plugin_instruction.md
.changelog/lang_*.json
.changelog/template_changelog.md
.python/generate_markdown.py
app/src/main/assets/doc/CHANGELOG-*.md
app/src/main/res/raw-*/plugin_instruction.md
```

Языковые JSON-файлы в `.readme/` и `.changelog/` являются единственным источником README, инструкций центра плагинов и журнала изменений. Всегда редактируйте эти JSON-источники и перезапускайте `py .python/generate_markdown.py`; сгенерированные README, `plugin_instruction.md` и журнал изменений никогда не правятся вручную. Запустите `py .python/generate_markdown.py --check`, чтобы проверить все сгенерированные артефакты.

******

### Лицензия

******

Код проекта распространяется по лицензии [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE). Сторонние компоненты и их лицензии перечислены в [уведомлениях о сторонних компонентах](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md).

******

### Ссылки

******

- Проект AutoJs6: https://github.com/SuperMonster003/AutoJs6
- Документация AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation
- Спецификация Model Context Protocol: https://modelcontextprotocol.io
- Уведомления о сторонних компонентах: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
