<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Expone la automatización del dispositivo a agentes de IA mediante el Model Context Protocol</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Idiomas

******

El README.md actual admite los siguientes idiomas:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- Español [es] # actual
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ar.md)

******

### Introducción

******

MCP Server convierte un dispositivo Android con AutoJs6 en un servidor [Model Context Protocol](https://modelcontextprotocol.io). Los agentes de IA del PC, como Claude Code, Cursor o MCP Inspector, se conectan al teléfono por USB o Wi-Fi y usan herramientas para ejecutar scripts, leer registros, inspeccionar el árbol de nodos de accesibilidad, tocar y escribir, tomar capturas de pantalla y trabajar con archivos y aplicaciones. Con los plugins de AutoJs6 correspondientes instalados, también pueden leer texto y códigos de barras en la pantalla o en imágenes, buscar imágenes y colores, convertir chino a pinyin y leer información multimedia. Los plugins también pueden describir sus propias herramientas (por ejemplo la conversión entre chino simplificado y tradicional), que MCP Server ofrece en un grupo por plugin.

El servidor se ejecuta dentro del propio proceso del plugin y se alcanza mediante un único punto de conexión Streamable HTTP. AutoJs6 entrega al plugin un intermediario de capacidades a través de Binder, de modo que cada llamada a una herramienta la ejecuta el anfitrión con sus permisos, motores y servicio de accesibilidad existentes; el plugin nunca duplica la funcionalidad del anfitrión.

******

### Estado

******

Versión 1.4.0: 39 herramientas integradas (35 activadas por defecto) y 8 herramientas de capacidades de plugins, recursos y plantillas MCP, un interruptor en el panel de AutoJs6 y una página de ajustes del complemento. Requiere AutoJs6 6.8.0 (compilación 5298) o posterior; las herramientas de capacidades de plugins solo aparecen mientras el plugin de AutoJs6 correspondiente está instalado y activado, estas y las herramientas de scripts registrados permanecen ocultas en anfitriones que no las admiten, y los recursos opcionales autojs6://docs/ necesitan además el plugin AutoJs6 Offline Docs y un anfitrión con sus métodos de retransmisión. Las herramientas que describen los propios plugins de AutoJs6 (como opencc_convert de 3-Hanzi CC) se listan además, en un grupo por plugin, con AutoJs6 6.8.0 o posterior. El progreso y las evidencias se registran en [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md).

******

### Funciones

******

El complemento ofrece las siguientes capacidades:

- Ajustes del teléfono para estado del servidor, USB, puerto y red local, token, revocación de vínculos, grupos y root, modo de desarrollador, configuraciones copiables (también como código QR) de Claude Code / Cursor / Codex / VS Code / HTTP e historial de versiones, siguiendo el aspecto de AutoJs6. Los cambios de red reinician el servidor activo; tokens y permisos se aplican inmediatamente. Los diálogos secretos bloquean capturas. La tarjeta "Conexión" de arriba reúne el interruptor "Permitir conexiones de red local", las direcciones actuales en la red local y "Copiar configuración del cliente"; la tarjeta "Permisos de herramientas" ofrece "Permitir todo" y "Restaurar valores por defecto".
- Ejecución de scripts: ejecutar JavaScript desde texto o desde un archivo dentro de AutoJs6, listar y detener motores, y leer la salida reciente de la consola.
- Interfaz de accesibilidad: volcar el árbol de nodos en un formato de texto compacto, buscar nodos con la sintaxis de selectores de AutoJs6, hacer clic, mantener pulsado, desplazar, establecer texto y pulsar teclas globales como Atrás e Inicio.
- Grupo de capturas (P3.3): screen_capture devuelve imágenes MCP con recorte, scale o maxWidth, JPEG / PNG / WebP y control de calidad. Valores predeterminados: JPEG, calidad 70 y lado mayor de 1280 px. Si base64 supera 4 MiB, se reintenta con menor calidad o tamaño y los metadatos indican el ajuste. screen_state informa del estado, tamaño, orientación y densidad. La alternativa MediaProjection requiere AutoJs6 compilado el 2026-09-13 o después y autorización en el teléfono, reutilizada por la sesión del host. Con annotate: true se dibujan en la imagen las referencias #n del último ui_dump (un recuadro y una etiqueta por nodo), para relacionarlas con lo que hay en pantalla.
- Herramientas del directorio de trabajo (P3.4): files_list / stat / read / write / mkdir / rename / delete, editor_open con fila y columna desde 1, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast y shell_exec. Lectura binaria en base64, hasta 1 MiB de datos originales. La escritura respeta además el límite del host (normalmente 96 KiB con escapes JSON). El borrado y Shell están desactivados inicialmente; root requiere allowShellRoot y el permiso shell.root del host. Se necesita el host P3.4 correspondiente.
- Los recursos MCP (P3.5) ofrecen archivos de trabajo de solo lectura, ejemplos del anfitrión, la documentación sin conexión cuando el plugin AutoJs6 Offline Docs está instalado, información del dispositivo y salida reciente de consola, respetando el emparejamiento y los grupos activos. Las lecturas de texto y datos binarios indican el truncamiento. Las plantillas write_autojs6_script, automate_task y debug_selector están disponibles en inglés y chino, con inglés para los demás idiomas del teléfono.
- Herramientas de capacidades de plugins: reconocimiento de texto OCR, reconocimiento de códigos de barras, búsqueda de imágenes y colores con OpenCV, conversión a pinyin con Pinyin y Pinyin4j, y metadatos multimedia con MediaInfo. Cada herramienta solo aparece mientras el plugin de AutoJs6 correspondiente está instalado y activado, y los clientes reciben un aviso cuando se instala, elimina o desactiva un plugin. El reconocimiento funciona sobre la pantalla (image "screen", que comparte con screen_capture el límite de 30 capturas por minuto) o sobre imágenes del directorio de trabajo, y las imágenes nunca salen del teléfono; con "Permitir leer el almacenamiento compartido" activado también se leen archivos de fotos, descargas y otros lugares. device_info muestra el estado de cada familia de plugins con una sugerencia de instalación.
- Scripts registrados: script_catalog lista los scripts que registró para los modelos con un comentario @agent o en project.json (descripción, parámetros, nivel de riesgo, si hay que preguntar antes), y script_registered_run ejecuta uno con argumentos comprobados según sus parámetros registrados y devuelve el valor que informó el script. El riesgo y la confirmación se pasan al cliente, que le pide su consentimiento antes de ejecutar un script así.
- Herramientas descritas por los plugins: las herramientas que declaran los plugins de AutoJs6 (nombre, descripción, formato de argumentos y nivel de riesgo escritos por el autor del plugin, por ejemplo opencc_convert de 3-Hanzi CC) aparecen en la lista de herramientas en un grupo por plugin, y AutoJs6 comprueba los argumentos según el formato declarado. En "Herramientas de plugins" de los ajustes, los plugins oficiales están activados por defecto y los de terceros deben autorizarse primero en el centro de plugins de AutoJs6 y luego activarse a mano; las herramientas que escriben, eliminan o acceden a la red también necesitan el segundo interruptor de su grupo. Los argumentos de imagen aceptan "screen" (comparte el límite de capturas con screen_capture) o una ruta; los archivos que genera una herramienta se escriben en plugin-outputs del directorio de trabajo con la extensión de su formato real y se devuelven sus rutas (outputPaths elige el lugar y nunca reemplaza un archivo existente), con vista previa para imágenes de hasta 1 MiB; el campo pluginTools de device_info muestra el estado y los interruptores de cada plugin.
- Rutas de conexión: USB mediante `adb forward`, red local con activación explícita y un puente stdio en el PC para clientes sin transporte HTTP.
- Seguridad: un token bearer rotatorio, confirmación de emparejamiento en el teléfono en el primer uso e interruptores de herramientas por grupo; el servidor solo escucha en la interfaz de bucle local de forma predeterminada. Las conexiones de red local pueden prescindir del token; en ese caso cada ordenador se confirma en el teléfono por nombre de cliente y dirección IP. Las conexiones de bucle local siempre requieren el token.
- La herramienta MCP device_start_remote_server inicia el modo servidor de AutoJs6 en el teléfono (TCP 7347), informa del estado de escucha y del número de conexiones, y conserva las conexiones existentes al repetir la llamada; requiere un anfitrión compatible y solicita conceder acceso a la red local en el teléfono si falta.

******

### Herramientas

******

La tabla siguiente se genera a partir de la instantánea del catálogo de herramientas del complemento (`app/src/test/resources/tool-catalog.snapshot.json`); las descripciones son los textos en inglés que reciben los clientes y cada grupo puede desactivarse en la página de ajustes:

| Herramienta | Grupo | Predeterminado | Descripción |
|---|---|---|---|
| `device_ping` | `device` | activado | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | activado | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | activado | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | activado | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | activado | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | activado | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | activado | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | activado | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | activado | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | activado | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | activado | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | activado | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | activado | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | activado | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | activado | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | activado | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | activado | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | activado | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | activado | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | activado | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | desactivado | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | desactivado | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | activado | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | activado | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | activado | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | activado | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | activado | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | activado | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | activado | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | activado | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | desactivado | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | activado | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | activado | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | activado | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | activado | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | activado | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | activado | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | activado | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | activado | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | desactivado | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | activado | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | activado | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | activado | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | activado | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | activado | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | activado | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | activado | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | activado | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### Uso

******

1. Instale el APK del plugin desde [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) en un dispositivo con AutoJs6 build 5298 (6.8.0) o posterior.
2. Abra el centro de plugins de AutoJs6, confirme que `MCP Server` se reconoce y actívelo. Los paquetes oficiales superan la verificación de firma automáticamente.
3. Activa MCP Server en el panel de AutoJs6. Mantén pulsado su título o abre Ajustes desde el Centro de complementos. Copia la configuración del cliente de PC.
4. En el PC, ejecute `adb forward tcp:9637 tcp:9637` y apunte el cliente MCP a `http://127.0.0.1:9637/mcp` con el token como credencial bearer.
5. Confirma la primera solicitud de vinculación en el teléfono. Al terminar, detén el servidor desde el panel, los ajustes o la notificación.

> Interruptor MCP Server con guías de instalación, activación, autorización y compatibilidad; sincronización con Detener en la notificación; ajustes conservados al reconectar; acceso verificado a la misma página desde el panel y el Centro de complementos. Restaura el servidor al abrir AutoJs6 salvo que el usuario lo detuviera sin el anfitrión; no arranca con el dispositivo.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="Interruptor de MCP Server en el panel de AutoJs6" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="Página de ajustes de MCP Server" width="300" />
</p>

******

### Configuración del cliente

******

Claude Code registra el servidor con un solo comando; los demás clientes usan la misma URL y cabecera en su configuración MCP:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

Activa MCP Server en el panel de AutoJs6. Mantén pulsado su título o abre Ajustes desde el Centro de complementos. Copia la configuración del cliente de PC. Confirma la primera solicitud de vinculación en el teléfono. Al terminar, detén el servidor desde el panel, los ajustes o la notificación.

******

### Rutas de conexión

******

USB: `adb forward tcp:9637 tcp:9637` asigna el puerto del teléfono al PC; con varios dispositivos añade `-s <serial>` (consúltalo con `adb devices`), y los emuladores funcionan igual. Si el puerto está ocupado en cualquiera de los lados, cámbialo en la página de ajustes y reenvía el nuevo. La tarjeta de conexión ofrece el comando de reenvío listo para copiar.

Red local: activa "Permitir conexiones de red local" en la página de ajustes. La página muestra entonces las direcciones actuales del teléfono (siguen los cambios de Wi-Fi) y recuerda que el cliente debe estar en la misma red; las redes de invitados, el aislamiento del punto de acceso y el cortafuegos del PC son los bloqueos habituales. Las solicitudes de emparejamiento desde la red local se marcan como tales y una notificación diaria lo recuerda mientras el servidor siga accesible desde la red; el recordatorio puede desactivarse. En Android 17 o posterior, permita Dispositivos cercanos antes de activar este plugin en el centro de plugins de AutoJs6. También puede gestionar el permiso de red local en los ajustes del plugin. Sin permiso, el plugin permanece desactivado y el inicio automático se omite sin avisos. El permiso pertenece al plugin y es independiente del permiso de AutoJs6. El interruptor y las direcciones están en la tarjeta "Conexión" al principio de la página de ajustes (las direcciones se muestran con el puerto configurado aunque el servidor esté detenido, y una nota lo indica cuando el teléfono no está en ninguna red local). Pulsa "Copiar configuración del cliente" y elige un cliente y una dirección para copiar una configuración lista para usar; guárdala bien cuando incluya el token.

Ambas rutas usan el mismo token y el mismo emparejamiento en el teléfono. Los clientes sin transporte HTTP usan el puente stdio descrito en Clientes. Excepción: con "Exigir token de acceso en las conexiones de red local" desactivado, las conexiones de red local ya no necesitan el token y las configuraciones copiadas para una dirección de la red local lo omiten, pero cada ordenador debe confirmarse antes en el teléfono; las conexiones USB siempre requieren el token.

******

### Clientes

******

La página de ajustes copia una configuración lista con el token real para cada cliente de abajo; los fragmentos de aquí usan `<token>` como marcador. Todos los clientes hablan Streamable HTTP con una cabecera Authorization, y la primera llamada de un cliente nuevo se confirma en el teléfono. Verificados: Claude Code, Codex CLI, MCP Inspector, VS Code Copilot Chat, Cursor CLI y Claude Desktop (a través del puente); los demás clientes usan la misma URL y cabecera, pero el mantenedor aún no los ha probado.

Claude Code: ejecuta el comando mostrado en "Configuración del cliente" (la página de ajustes lo copia con el token); después `claude mcp list` muestra `autojs6` como Connected.

Cursor: añade la entrada de abajo a `mcp.json` (la CLI de Cursor, `cursor-agent`, lee el mismo `~/.cursor/mcp.json`):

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

VS Code (Copilot Chat): ejecuta el comando `MCP: Open User Configuration` e integra el contenido de abajo en el `mcp.json` que se abre; la clave superior es `servers`, no `mcpServers`, por lo que el fragmento JSON genérico no sirve tal cual. VS Code pide el token al iniciar el servidor por primera vez y lo guarda en su almacén de secretos en lugar del archivo (el botón Copiar token del diálogo "VS Code mcp.json" de la página de ajustes lo copia):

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

Codex CLI: pon el token en la variable de entorno `AUTOJS6_MCP_TOKEN` (la página de ajustes copia un comando de PowerShell para ello) y añade el servidor a `config.toml`, o ejecuta `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN`:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: el modo CLI no necesita configuración adicional, y la interfaz web llega al teléfono a través de su propio proxy de Node. Activa el modo de desarrollador en la página de ajustes solo cuando una página del navegador se conecte directamente al endpoint:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline, Gemini CLI y clientes similares: usa la misma URL y cabecera en su configuración MCP; la página de ajustes ofrece un fragmento JSON genérico con `"type": "http"` (clave superior `mcpServers`).

Claude Desktop y otros clientes solo stdio: instala el puente con `npm install -g autojs6-mcp-bridge`, registra `autojs6-mcp-bridge --serial <serial>` como servidor stdio y pon `AUTOJS6_MCP_TOKEN` en su bloque de entorno (los fragmentos para Claude Desktop y Claude Code están en el [README del puente](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge)). El puente 0.1.1 (Node.js 22 o posterior) funciona con el plugin 1.0.1 y posteriores, transmite la versión de protocolo del cliente sin cambios y abre una sesión nueva por sí mismo cuando el servidor del teléfono se reinicia (con 0.1.0, para Node.js 18 o posterior, había que reiniciar el servidor en el cliente); se verificó con Claude Code 2.1.257 y Claude Desktop 2.9939 por stdio. En Windows es más fiable ejecutar con `node` el `autojs6-mcp-bridge/dist/cli.js` instalado globalmente que iniciarlo con `npx`.

******

### Preguntas frecuentes

******

- 401 Unauthorized: el token falta, está mal escrito o fue rotado. Copia de nuevo la configuración desde la página de ajustes; tras Rotar token, cada cliente necesita el valor nuevo.
- VS Code muestra un aviso de OAuth o de registro de cliente: con un token incorrecto, VS Code intenta primero el descubrimiento OAuth y el registro dinámico de clientes, mientras que el plugin solo acepta su token estático. Cancela el aviso, borra el valor de entrada que VS Code guardó, vuelve a introducir el token y reinicia el servidor.
- Tiempo de emparejamiento agotado: la primera llamada de un cliente nuevo espera alrededor de un minuto a que pulses Permitir en el teléfono. Desbloquea el teléfono, acepta el diálogo o la acción de la notificación y repite la llamada. Denegar inicia un breve periodo de espera, tras el cual la siguiente llamada vuelve a preguntar.
- PAIRING_REQUIRED o ninguna herramienta en la red local sin token: mientras "Exigir token de acceso en las conexiones de red local" está desactivado, a un ordenador sin emparejar se le rechaza al instante toda petición salvo abrir la conexión (incluida la lista de herramientas), y el teléfono muestra a la vez una solicitud de emparejamiento. Pulsa Permitir en el teléfono y vuelve a conectar el cliente. Los emparejamientos se distinguen por nombre de cliente y dirección IP, así que un ordenador cuya dirección IP cambió, o uno emparejado antes solo con el token, se vuelve a preguntar.
- HOST_UNAVAILABLE: AutoJs6 no está en ejecución o su sesión de plugin está cerrada. Abre AutoJs6, mantén el interruptor del cajón activado y revisa el estado de conexión en la página de ajustes.
- Herramientas de capacidades de plugins ausentes o PLUGIN_UNAVAILABLE: el plugin de AutoJs6 correspondiente no está instalado, está desactivado o es incompatible, o AutoJs6 es demasiado antiguo. Llame a `device_info` para ver el estado y la sugerencia de cada familia de plugins; tras instalar o activar el plugin en el centro de plugins de AutoJs6, la lista de herramientas se actualiza sola.
- Las herramientas de un plugin no aparecen o responden TOOL_DISABLED: un plugin de terceros debe autorizarse primero en el centro de plugins de AutoJs6 y luego activar su grupo en "Herramientas de plugins" de los ajustes; las herramientas que escriben, eliminan o acceden a la red también necesitan el segundo interruptor de ese grupo. Llame a `device_info` para ver el estado y la indicación de cada plugin en pluginTools.
- El directorio de trabajo no existe: un AutoJs6 recién instalado y nunca abierto puede no haber creado aún su directorio de trabajo (/sdcard/Scripts por defecto), y las herramientas de archivos y script_run lo indican. Cree esa carpeta en el teléfono o elija una existente en AutoJs6, Configuración > Explorador de archivos > Ruta del directorio de trabajo.
- Conexión rechazada (`ECONNREFUSED`): el interruptor del cajón está apagado o el `adb forward` del ordenador ya no existe. Reiniciar el servidor adb (al reconectar el dispositivo o cuando otra herramienta reinicia adb) borra todos los reenvíos; ejecuta de nuevo `adb -s <serial> forward tcp:9637 tcp:9637`, o deja que el puente cree el reenvío con `--serial` (lo elimina al salir).
- Accesibilidad desactivada: las herramientas `ui_*` y la captura de pantalla necesitan el servicio de accesibilidad de AutoJs6. Llama a `device_ensure_accessibility` o activa el servicio en los ajustes de accesibilidad del sistema.
- Autorización de captura de pantalla: mientras el servicio de accesibilidad está desactivado (o en Android 10 y anteriores), `screen_capture`, `ocr_recognize` y las herramientas de códigos de barras y OpenCV que leen la pantalla recurren a MediaProjection, que la primera vez muestra en el teléfono el diálogo de autorización de captura de pantalla de AutoJs6. Una vez permitida, la proyección se mantiene (AutoJs6 muestra mientras tanto su notificación de captura de pantalla) y las capturas siguientes no vuelven a preguntar, hasta que desactive el interruptor "Servidor MCP" del cajón, termine el proceso de MCP Server o pulse "Detener" en la notificación de captura de pantalla (AutoJs6 6.8.1 y posteriores); desconectar un cliente no la detiene. Tras una autorización denegada, o sin respuesta durante un minuto, la misma sesión MCP recibe durante 60 s un error inmediato que explica el motivo en lugar de otro diálogo: active el servicio de accesibilidad de AutoJs6 y vuelva a intentarlo (en Android 11 y posteriores la captura de pantalla ya no necesita autorización), o vuelva a intentarlo pasados 60 s.
- Puerto en uso: el cajón informa `port_in_use`. Cambia el puerto en la página de ajustes y reenvía el nuevo puerto con adb.
- Red local inaccesible: activa el acceso desde la red local, usa una dirección de las listadas en la página de ajustes, mantén el PC y el teléfono en la misma red sin aislamiento de invitados y permite el puerto en el cortafuegos del PC. El ahorro de energía Wi-Fi del teléfono añade unos cientos de milisegundos por llamada.
- El servidor desaparece al apagarse la pantalla: los teléfonos que restringen el uso de batería de la aplicación (HyperOS y MIUI lo hacen por defecto con aplicaciones instaladas manualmente) detienen el servicio en primer plano alrededor de un minuto después de apagarse la pantalla con batería. La página de ajustes muestra entonces un aviso con el botón "Ajustes de batería"; elija allí "Sin restricciones" para MCP Server. El ajuste opcional "Detener automáticamente en reposo" (desactivado por defecto) también detiene el servidor tras los minutos elegidos sin peticiones y deja una notificación que lo indica.
- No se puede conectar en Meizu Flyme: el modo "Segundo plano inteligente" predeterminado de Flyme bloquea sin ningún aviso la conexión de AutoJs6 con MCP Server, de modo que al activar el interruptor del cajón se indica que no se puede conectar con el plugin o que el sistema bloqueó la conexión, y el interruptor de MCP Server en el centro de plugins de AutoJs6 se desactiva solo. En Administrador del teléfono (手机管家) > Gestión de permisos (权限管理) > Gestión en segundo plano (后台管理), cambie MCP Server a "Permitir ejecución en segundo plano" (允许后台运行); es un ajuste de MCP Server, AutoJs6 puede quedarse en "Segundo plano inteligente" (智能后台). Después compruebe en el centro de plugins de AutoJs6 que MCP Server está activado y vuelva a activar el interruptor del cajón. La primera vez (si MCP Server nunca se ha abierto), actívelo desde el centro de plugins de AutoJs6. Probado en Flyme 8; los nombres de los menús pueden variar en otras versiones.
- La CLI de Cursor rechaza las llamadas a herramientas: `cursor-agent` solo ejecuta las herramientas de su lista de permitidos, así que en modo de impresión (`-p`) una herramienta MCP no permitida se rechaza localmente; la solicitud no llega al teléfono y no aparece ningún aviso de emparejamiento. Añade `Mcp(autojs6:<nombre de herramienta>)` por herramienta a `permissions.allow` en `~/.cursor/cli-config.json`, por ejemplo `Mcp(autojs6:device_info)`.

******

### Permisos y seguridad

******

El plugin sigue límites explícitos:

- Los puntos de entrada Binder y la página de ajustes están protegidos por el permiso de firma `org.autojs.permission.PLUGIN`, por lo que solo AutoJs6 puede alcanzarlos; el diálogo de emparejamiento, su receptor y la página de historial de versiones no están exportados. Solo el servicio en primer plano que aloja el receptor acepta adb (`android.permission.DUMP`), que es el interruptor de inicio / parada del desarrollador.
- El permiso INTERNET se usa solo para el propio receptor HTTP del plugin; el plugin no realiza solicitudes salientes ni recopila datos. El HTTP en claro solo se permite hacia direcciones de bucle local mediante la configuración de seguridad de red.
- El servidor escucha en 127.0.0.1 por defecto. El acceso desde la red local permanece desactivado hasta que lo active; el token, la confirmación de emparejamiento, la lista de Host permitidos y los límites de frecuencia siguen aplicándose en la red local, y una notificación diaria le recuerda que está activo. La excepción es el interruptor "Exigir token de acceso en las conexiones de red local" (activado por defecto; desactivarlo pide una segunda confirmación): mientras está desactivado, los clientes de la red local se conectan sin el token (un token enviado ya no se comprueba) y cada ordenador se confirma en el teléfono por nombre de cliente y dirección IP; a un ordenador sin emparejar se le rechaza todo salvo initialize. Las conexiones de bucle local (reenvío USB) y las demás aplicaciones del teléfono siempre requieren el token. Riesgo: un dispositivo de la misma red que ocupe la dirección IP de un ordenador emparejado y use el mismo nombre de cliente puede aprovechar su emparejamiento, y el tráfico va en HTTP sin cifrar, así que desactívalo solo en una red de confianza. El token se conserva mientras tanto y se vuelve a usar al reactivarlo, así que los clientes configurados con el token no necesitan actualizarse.
- En Android 17 o posterior, permita Dispositivos cercanos antes de activar este plugin en el centro de plugins de AutoJs6. También puede gestionar el permiso de red local en los ajustes del plugin. Sin permiso, el plugin permanece desactivado y el inicio automático se omite sin avisos. El permiso pertenece al plugin y es independiente del permiso de AutoJs6.
- El token de acceso procede de una fuente aleatoria segura, se envuelve con una clave AES-GCM del Android Keystore y vive en el almacenamiento privado del plugin, que nunca se respalda; las copias de seguridad y las transferencias entre dispositivos están desactivadas. La página de ajustes muestra solo sus últimos 4 caracteres, los diálogos con el token completo bloquean las capturas de pantalla y las copias se marcan como sensibles en el portapapeles.
- Al exportar los ajustes junto con los de AutoJs6 (AutoJs6 6.8.1 o posterior), la exportación contiene el token de acceso y los clientes emparejados: AutoJs6 deja el plugin sin seleccionar por defecto y, una vez seleccionado, cifra su parte del archivo; guarde el archivo exportado con el mismo cuidado que el propio token. Importar un archivo sustituye el token del teléfono; los clientes que usen otro token deben pasar al importado.
- Los registros nunca contienen el token, los cuerpos de las solicitudes, el contenido de archivos ni las capturas de pantalla; el plugin registra solo nombres de herramientas, nombres de clientes y huellas del token. Se verificó con logcat en dos dispositivos durante llamadas reales de archivos y capturas (docs/dev/p6-security-audit.md).
- Las llamadas a herramientas pasan por el intermediario de capacidades de AutoJs6 y nunca exceden lo que el propio anfitrión tiene permitido; los comandos de shell, la eliminación de archivos y los gestos permanecen desactivados hasta que active sus grupos, y un shell con root necesita además su propio interruptor y una concesión del anfitrión. La lectura del almacenamiento compartido (fotos, descargas, etc.) también está desactivada por defecto: solo con "Permitir leer el almacenamiento compartido" activado las herramientas de reconocimiento, multimedia y lista / propiedades leen allí rutas absolutas, solo en lectura y nunca bajo Android/data o Android/obb. "Permitir todo" en la tarjeta "Permisos de herramientas" activa todo lo anterior de una vez (Shell con root y lectura del almacenamiento compartido incluidos) tras mostrar el riesgo de cada elemento y pedir confirmación; cancelar no cambia nada. "Restaurar valores por defecto" devuelve los grupos integrados y esos dos interruptores a sus valores por defecto y no toca las herramientas de los plugins.
- Los emparejamientos se pueden revocar uno a uno o todos a la vez en la página de ajustes; un cliente revocado debe confirmarse de nuevo en el teléfono antes de su siguiente llamada a herramienta. Rotar el token conserva los emparejamientos pero corta a todo cliente que siga usando el token antiguo.

Obtenga el plugin únicamente desde la página oficial de [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) o el centro de plugins de AutoJs6. Los paquetes de origen desconocido pueden fallar la verificación del anfitrión o conllevar riesgos aunque el número de versión parezca idéntico.

******

### Interfaz del plugin

******

La siguiente información está dirigida a desarrolladores del anfitrión AutoJs6 y de plugins; el anfitrión usa estos identificadores para descubrir el plugin y negociar la compatibilidad:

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

`McpServerPluginService` implementa el contrato mcp-server-api del host `org.autojs.plugin.mcp.server.api.IMcpServerPlugin` en el proceso `:mcp_server` y responde a `org.autojs.plugin.MCP_SERVER` (category `mcp-server`). `McpServerPluginInfoService` responde a `org.autojs.plugin.INFO` con PluginInfo. `WakeActivity` permite al host activar el plugin.

******

### Hoja de ruta

******

Las fases de desarrollo del plugin se registran como una lista verificable en ROADMAP.md, organizada por fases con criterios de aceptación y niveles de evidencia. Las capacidades anteriores y los elementos marcados de ROADMAP reflejan lo implementado; los elementos sin marcar, como P8 túnel público y OAuth 2.1, no se implementaron.

- [Ver ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### Historial de versiones

******

#### v1.4.0

_2026/12/05_

- `Aviso` Tras desactivar "Exigir token de acceso en las conexiones de red local", cada ordenador que se conecte por primera vez por la red local debe confirmarse en el teléfono con "Permitir" (los ordenadores se distinguen por nombre de cliente y dirección IP, así que uno emparejado antes con el token se vuelve a preguntar una vez); tras confirmar, vuelve a conectar el cliente para ver las herramientas. Las conexiones por USB (adb forward) siempre requieren el token
- `Función` La tarjeta "Conexión" al principio de la página de ajustes reúne ahora el interruptor "Permitir conexiones de red local" y las direcciones actuales del teléfono en la red local: se listan todas las interfaces de red, las direcciones se muestran con el puerto configurado aunque el servidor esté detenido, y una nota lo indica cuando el teléfono no está en ninguna red local. El nuevo botón "Copiar configuración del cliente" copia una configuración lista para usar para el cliente y la dirección que elijas; cuando incluye el token de acceso, la página recuerda guardarlo bien
- `Función` La tarjeta "Permisos de herramientas" añade "Permitir todo" y "Restaurar valores por defecto". "Permitir todo" muestra primero el riesgo de cada elemento (gestos por coordenadas, eliminación de archivos, comandos Shell, Shell con root y lectura del almacenamiento compartido) y solo los activa todos tras confirmar (Shell con root sigue necesitando el permiso en AutoJs6); "Restaurar valores por defecto" devuelve los grupos de herramientas integrados y esos dos interruptores a sus valores por defecto y deja como están las herramientas de los plugins
- `Función` Nuevo interruptor "Exigir token de acceso en las conexiones de red local", activado por defecto; desactivarlo pide una segunda confirmación. Mientras está desactivado, los ordenadores de la red local pueden conectarse sin el token (un token enviado ya no se comprueba), pero cada ordenador debe confirmarse antes en el teléfono, y a un ordenador sin emparejar se le rechaza todo salvo abrir la conexión; las conexiones por USB (bucle local) y las demás aplicaciones del teléfono siempre requieren el token. Las configuraciones copiadas para una dirección de la red local omiten entonces el token. El token se conserva mientras tanto y se vuelve a usar al reactivar el interruptor, así que los clientes configurados con el token no necesitan cambios. El interruptor se exporta e importa con los ajustes del plugin
- `Corrección` Cuando la apariencia del complemento no coincidía con la del sistema (por ejemplo, un sistema claro con el complemento siguiendo un AutoJs6 oscuro), la pantalla de inicio de un arranque en frío se mostraba primero con el modo del sistema y luego saltaba a la apariencia del complemento. Ahora el complemento comunica su apariencia al sistema, así que en Android 12 y posteriores, desde el segundo inicio después de instalarlo, la pantalla de inicio la usa desde el principio (en Android 11 y anteriores la pantalla de inicio sigue al sistema)
- `Mejora` Al leer los ajustes de permisos de herramientas, un elemento que falte toma ahora su propio valor por defecto (antes algunos elementos quedaban fijos en desactivado); tras la actualización, cada interruptor de grupo sigue como estaba
- `Mejora` Tras denegar la autorización de captura de pantalla en el teléfono, o dejarla sin respuesta durante un minuto, las herramientas de captura de pantalla, OCR, búsqueda de imágenes y códigos de barras que leen la pantalla ya no vuelven a mostrar el diálogo de autorización durante 60 s en la misma sesión de cliente; devuelven al instante un error que explica el motivo y sugiere activar el servicio de accesibilidad de AutoJs6 o volver a intentarlo pasados 60 s (antes cada llamada volvía a mostrar el diálogo). Activar el servicio de accesibilidad u obtener la autorización por otra vía mientras tanto pone fin a la espera. La descripción de la herramienta screen_capture indica ahora que, tras la autorización, la proyección se mantiene hasta que se desactiva el interruptor "Servidor MCP" del cajón o se pulsa "Detener" en la notificación de captura de pantalla

#### v1.3.1

_2026/11/20_

- `Mejora` Fondo verde del icono del plugin eliminado, se conserva la figura original y su color sigue ahora los temas claro y oscuro
- `Mejora` La página Historial de versiones se expande y contrae por versión: una versión contraída muestra su fecha y el número de entradas por categoría, una expandida nombra cada categoría una sola vez; todas las versiones se pueden expandir o contraer a la vez, la más reciente se abre expandida y el subtítulo muestra el nombre del plugin
- `Mejora` Se reescribieron las instrucciones del Centro de plugins en cuatro partes: primeros pasos, funciones principales, requisitos y preguntas frecuentes
- `Mejora` El menú de la esquina superior derecha de la página de ajustes añade "Abrir la configuración general", que abre la página de configuración general de este plugin en AutoJs6 (requiere AutoJs6 6.8.1 o posterior; las versiones anteriores no muestran este elemento del menú)
- `Dependencia` Agregar Jetpack Compose BOM versión 2026.09.00 y androidx.activity:activity-compose versión 1.12.2 (página Historial de versiones)

#### v1.3.0

_2026/11/05_

- `Aviso` Exportar e importar los ajustes junto con AutoJs6 requiere AutoJs6 6.8.1 o posterior (aún no publicada); con una versión anterior de AutoJs6, esta versión funciona igual que la 1.2.0
- `Función` Los ajustes del plugin se pueden exportar e importar junto con los de AutoJs6, así que un teléfono nuevo o una reinstalación ya no obliga a configurarlo de nuevo: el puerto, el ámbito de escucha (solo este dispositivo / red local), el modo de desarrollador, los nombres de host adicionales permitidos, el recordatorio de acceso por red local, la parada automática por inactividad, los interruptores de los grupos de herramientas y de las herramientas de plugins, los interruptores de shell root y de lectura del almacenamiento compartido, el token de acceso y los clientes emparejados. Como incluyen el token y los emparejamientos, el plugin no está seleccionado por defecto al exportar y, una vez seleccionado, AutoJs6 cifra su parte del archivo (para importarla en otro teléfono, establezca una contraseña al exportar). Los ajustes importados se aplican al instante y los emparejamientos importados se suman a la lista actual; si el servidor está en marcha y cambian el puerto, el ámbito de escucha, el modo de desarrollador o los nombres de host, el plugin reinicia por sí mismo su proceso de servidor y AutoJs6 vuelve a abrir el servidor (si en ese momento está abierto el diálogo de confirmación de emparejamiento, se aplican la próxima vez que se inicie el proceso de servidor)
- `Dependencia` Actualizar el módulo local common-plugin-api a 1.1.0 (de la compilación del anfitrión AutoJs6 8fe6d154f9, con el hash fijado) para exportar e importar los ajustes
- `Dependencia` Agregar org.json versión 20231013 (solo pruebas en JVM)

##### Para más historial de versiones

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-es.md)

******

### Compilación y verificación

******

Esta sección está dirigida a desarrolladores que quieran compilar el plugin desde el código fuente; los usuarios normales pueden instalar simplemente el APK precompilado de la página Releases.

Compilar un APK de depuración:

```powershell
.\gradlew.bat :app:assembleDebug
```

Ejecutar las pruebas unitarias JVM y compilar el APK de pruebas de instrumentación:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

Compilar el APK de release:

```powershell
.\gradlew.bat :app:assembleRelease
```

Recopilar el artefacto de release y añadir la versión y el resumen CRC32 a su nombre de archivo:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

Verificar que las fuentes de documentación multilingüe y los artefactos generados están sincronizados (también lo exige la CI):

```powershell
py .python\generate_markdown.py --check
```

La compilación requiere JDK 21 o posterior y Android SDK 37; las versiones de Gradle y de los plugins se gestionan de forma centralizada mediante `version.properties` e `io.github.supermonster003.autojs6-platform-versions`.

******

### Localización y generación de documentación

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

Los archivos JSON de idioma en `.readme/` y `.changelog/` son la única fuente del README, las instrucciones del centro de plugins y el registro de cambios. Edite siempre esas fuentes JSON y vuelva a ejecutar `py .python/generate_markdown.py`; los artefactos generados de README, `plugin_instruction.md` y registro de cambios nunca se editan a mano. Ejecute `py .python/generate_markdown.py --check` para verificar todos los artefactos generados.

******

### Licencia

******

El código del proyecto se distribuye bajo la [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE). Los componentes de terceros y sus licencias se listan en los [Avisos de terceros](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md).

******

### Enlaces

******

- Proyecto AutoJs6: https://github.com/SuperMonster003/AutoJs6
- Documentación de AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation
- Especificación del Model Context Protocol: https://modelcontextprotocol.io
- Avisos de terceros: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
