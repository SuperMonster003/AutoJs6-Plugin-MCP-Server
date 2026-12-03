<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Exposes device automation to AI agents over the Model Context Protocol</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Languages

******

The current README.md supports the following languages:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- English [en] # current
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ar.md)

******

### Introduction

******

MCP Server turns an Android device running AutoJs6 into a [Model Context Protocol](https://modelcontextprotocol.io) server. AI agents on a PC, such as Claude Code, Cursor, or the MCP Inspector, connect to the phone over USB or Wi-Fi and use tools to run scripts, read logs, inspect the accessibility node tree, tap and type, take screenshots, and work with files and apps. With the matching AutoJs6 plugins installed, they can also read text and barcodes on the screen or in images, find images and colors, convert Chinese to pinyin, and read media information. Plugins can also describe their own tools (for example Simplified and Traditional Chinese conversion), which MCP Server offers in one group per plugin.

The server runs inside the plugin's own process and is reached through a single Streamable HTTP endpoint. AutoJs6 hands the plugin a capability broker over Binder, so every tool call is executed by the host with its existing permissions, engines, and accessibility service; the plugin never duplicates host functionality.

******

### Status

******

Version 1.4.0: 39 built-in tools (35 enabled by default) and 8 plugin capability tools, MCP resources and prompts, an AutoJs6 drawer switch and a plugin settings page. Requires AutoJs6 6.8.0 (build 5298) or later; the plugin capability tools appear only while the matching AutoJs6 plugin is installed and enabled, the plugin capability and registered-script tools stay hidden on hosts that do not support them, and the optional autojs6://docs/ resources also need the AutoJs6 Offline Docs plugin and a host with its relay methods. Tools that AutoJs6 plugins describe themselves (such as opencc_convert of 3-Hanzi CC) are listed in addition, in one group per plugin, with AutoJs6 6.8.0 or later. Progress and evidence are tracked in [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md).

******

### Features

******

The plugin provides the following capabilities:

- Phone settings for server status, USB forwarding, port and LAN access, token display/copy/rotation, pairing revocation, tool groups and root permission, developer mode, copyable Claude Code / Cursor / Codex / VS Code / generic HTTP configurations (also shown as QR codes), release history, and appearance following AutoJs6. Network settings apply by restarting an active listener; token and permission changes take effect immediately. Secret dialogs block screenshots. The "Connection" card at the top holds the "Allow local network connections" switch, the current local network addresses and "Copy client config"; the "Tool permissions" card offers "Allow all" and "Restore defaults".
- Script execution: run JavaScript from text or from a file inside AutoJs6, list and stop engines, and read recent console output.
- Accessibility UI: dump the node tree in a compact text format, find nodes with the AutoJs6 selector syntax, click, long-press, scroll, set text, and press global keys such as Back and Home.
- Screenshot group (P3.3): screen_capture returns MCP images with crop, scale or maxWidth, JPEG / PNG / WebP, and quality controls. Defaults are JPEG quality 70 and longest edge 1280 px. Images above 4 MiB of base64 are retried at lower quality or smaller dimensions, with metadata reporting adjustments. screen_state reports power, dimensions, orientation and density. MediaProjection fallback requires an AutoJs6 host built on 2026-09-13 or later and consent on the phone; the host session reuses that consent. With annotate: true the #n references of the latest ui_dump are drawn on the image (a box and a label per node), so they can be matched to what is on screen.
- Workspace tools (P3.4): files_list / stat / read / write / mkdir / rename / delete, editor_open with one-based line and column, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast, and shell_exec. Binary reads use base64, up to 1 MiB of raw data. Writes also obey the host request budget (normally 96 KiB including JSON escaping). File deletion and Shell are off by default; root additionally requires allowShellRoot and a shell.root host grant. These additions require the matching P3.4 host build.
- MCP resources (P3.5) expose read-only workspace files, browsable host samples, the offline documentation when the AutoJs6 Offline Docs plugin is installed, device information, and recent console output, respecting pairing and group switches. Text and binary reads report truncation. The write_autojs6_script, automate_task, and debug_selector prompts provide English and Chinese guidance, with English fallback for other phone languages.
- Plugin capability tools: OCR text recognition, barcode recognition, OpenCV image and color search, Pinyin and Pinyin4j conversion, and MediaInfo media metadata. Each tool appears only while the matching AutoJs6 plugin is installed and enabled, and clients are notified when a plugin is installed, removed or disabled. Recognition works on the screen (image "screen", sharing the limit of 30 screenshots per minute with screen_capture) or on images in the working directory, and images never leave the phone; with "Allow reading shared storage" on, files in places such as photos and downloads are readable too. device_info lists the state of each plugin family with an install hint.
- Registered scripts: script_catalog lists the scripts you registered for models with an @agent comment or project.json (description, parameters, risk, whether to ask first), and script_registered_run runs one with arguments checked against its registered parameters and returns the value the script reported. Risk and confirmation are passed to the client, which asks you before running such a script.
- Self-described plugin tools: tools that AutoJs6 plugins declare (name, description, parameter format and risk written by the plugin author, for example opencc_convert of 3-Hanzi CC) appear in the tool list in one group per plugin, and AutoJs6 checks the arguments against the declared format. Under "Plugin tools" in the settings, official plugins are on by default, third-party plugins must first be authorized in the AutoJs6 plugin center and then switched on; tools that write, delete or reach the network also need the second switch of their group. Image arguments take "screen" (sharing the screenshot limit with screen_capture) or a path; files a tool produces go under plugin-outputs in the working directory with the extension of their actual format, and their paths are returned (outputPaths chooses the place and never replaces an existing file), with a preview for images up to 1 MiB; the pluginTools field of device_info shows each plugin's status and switches.
- Connection paths: USB through `adb forward`, local network with an explicit opt-in, and a PC-side stdio bridge for clients without an HTTP transport.
- Security: a rotating bearer token, first-use pairing confirmation on the phone, and per-group tool switches; the server listens only on the loopback interface by default. Local network connections can optionally skip the token, in which case each computer is confirmed on the phone by client name and IP address; loopback connections always need the token.
- MCP device_start_remote_server tool starts AutoJs6 server mode on the phone (TCP 7347), reports listening status and connection count, and keeps existing connections on repeated calls; requires a supporting host and asks the user to grant local network access on the phone when missing.

******

### Tools

******

The table below is generated from the plugin's tool catalog snapshot (`app/src/test/resources/tool-catalog.snapshot.json`); descriptions are the English texts that clients receive, and each group can be switched off on the settings page:

| Tool | Group | Default | Description |
|---|---|---|---|
| `device_ping` | `device` | on | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | on | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | on | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | on | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | on | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | on | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | on | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | on | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | on | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | on | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | on | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | on | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | on | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | on | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | on | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | on | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | on | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | on | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | on | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | on | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | off | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | off | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | on | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | on | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | on | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | on | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | on | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | on | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | on | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | on | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | off | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | on | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | on | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | on | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | on | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | on | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | on | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | on | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | on | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | off | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | on | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | on | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | on | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | on | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | on | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | on | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | on | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | on | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### Usage

******

1. Install the plugin APK from [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) on a device with AutoJs6 build 5298 (6.8.0) or later.
2. Open the AutoJs6 plugin center, confirm that `MCP Server` is recognized, and enable it. Official release packages pass signature verification automatically.
3. Turn on MCP Server in the AutoJs6 drawer. Long-press its title to open settings, or use Settings in its Plugin Center entry. Copy the configuration for your PC client.
4. On the PC, run `adb forward tcp:9637 tcp:9637` and point the MCP client at `http://127.0.0.1:9637/mcp` with the token as a bearer credential.
5. Confirm the first pairing request on the phone. Stop the server from the drawer, settings, or the notification when finished.

> MCP Server drawer switch with installation, activation, enablement, authorization, and compatibility guidance; notification Stop synchronization; saved plugin settings retained on reconnect; permission-checked settings entry from the drawer and Plugin Center. Restores a previously enabled server when AutoJs6 opens, unless the user stopped it while the host was absent; no boot startup.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="AutoJs6 drawer with the MCP Server switch" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="MCP Server settings page" width="300" />
</p>

******

### Client Configuration

******

Claude Code registers the server with one command; other clients use the same URL and header in their MCP configuration:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

Turn on MCP Server in the AutoJs6 drawer. Long-press its title to open settings, or use Settings in its Plugin Center entry. Copy the configuration for your PC client. Confirm the first pairing request on the phone. Stop the server from the drawer, settings, or the notification when finished.

******

### Connection Paths

******

USB: `adb forward tcp:9637 tcp:9637` maps the phone port to the PC; with several devices add `-s <serial>` (find it with `adb devices`), and emulators work the same way. If the port is taken on either side, change it on the settings page and forward the new one. The Connection card offers the exact forward command for copying.

Local network: turn on Allow local network connections on the settings page. The page then lists the current addresses of the phone (they follow Wi-Fi changes) and reminds you that the client must join the same network; guest networks, AP isolation and the PC firewall are the usual blockers. Pairing requests from the local network are marked as such, and a daily notification reminds you while the server stays reachable from the network; the reminder can be turned off. On Android 17 or later, allow Nearby devices before enabling this plugin in the AutoJs6 plugin center. You can also manage this permission from the Settings page for this plugin. Without permission, the plugin stays disabled and automatic startup is skipped silently. The grant belongs to this plugin, independently of AutoJs6. The switch and the addresses are on the "Connection" card at the top of the settings page (the addresses are listed for the configured port even while the server is stopped, and a note says so when the phone is not on a local network). Tap "Copy client config" and pick a client and an address to copy a ready-made configuration; keep it safe when it contains the token.

Both paths keep the same token and the same phone-side pairing. Clients without an HTTP transport use the stdio bridge described under Clients. Exception: with "Require access token for local network connections" off, local network connections no longer need the token and configurations copied for a local network address leave it out, but every computer has to be confirmed on the phone first; USB connections always need the token.

******

### Clients

******

The settings page copies a ready configuration with the real token for each client below; the snippets here use `<token>` as a placeholder. Every client speaks Streamable HTTP with an Authorization header, and the first call of a new client is confirmed on the phone. Verified: Claude Code, Codex CLI, MCP Inspector, VS Code Copilot Chat, Cursor CLI and Claude Desktop (through the bridge); the other clients use the same URL and header but have not been tested by the maintainer yet.

Claude Code: run the command shown under Client Configuration (the settings page copies it with the token); `claude mcp list` then reports `autojs6` as Connected.

Cursor: add the entry below to `mcp.json` (the Cursor CLI `cursor-agent` reads the same `~/.cursor/mcp.json`):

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

VS Code (Copilot Chat): run the `MCP: Open User Configuration` command and merge the content below into the `mcp.json` it opens; the top-level key is `servers`, not `mcpServers`, so the generic JSON snippet does not fit as is. VS Code asks for the token when the server first starts and keeps it in its secret storage instead of the file (the Copy token button of the "VS Code mcp.json" dialog on the settings page copies it):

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

Codex CLI: put the token into the `AUTOJS6_MCP_TOKEN` environment variable (the settings page copies a PowerShell command for it) and add the server to `config.toml`, or run `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN`:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: the CLI mode needs no extra setup, and the web UI reaches the phone through its own Node proxy. Turn on Developer mode on the settings page only when a browser page connects to the endpoint directly:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline, Gemini CLI and similar clients: use the same URL and header in their MCP configuration; the settings page offers a generic JSON snippet with `"type": "http"` (top-level key `mcpServers`).

Claude Desktop and other stdio-only clients: install the bridge with `npm install -g autojs6-mcp-bridge` and register `autojs6-mcp-bridge --serial <serial>` as a stdio server with `AUTOJS6_MCP_TOKEN` in its environment block (see the [bridge README](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge) for the Claude Desktop and Claude Code snippets). Bridge 0.1.1 (Node.js 22 or newer) works with plugin 1.0.1 and later, passes the client's protocol version through and opens a new session by itself when the phone's listener restarts (0.1.0, for Node.js 18 or newer, needed the server restarted in the client then); it was verified with Claude Code 2.1.257 and Claude Desktop 2.9939 over stdio. On Windows, running the globally installed `autojs6-mcp-bridge/dist/cli.js` with `node` is more reliable than starting it through `npx`.

******

### FAQ

******

- 401 Unauthorized: the token is missing, mistyped or rotated. Copy the configuration again from the settings page; after Rotate token every client needs the new value.
- VS Code shows an OAuth or client registration prompt: with a wrong token VS Code first tries OAuth discovery and dynamic client registration, while the plugin only accepts its static token. Cancel the prompt, clear the input value VS Code saved, enter the token again and restart the server.
- Pairing timeout: the first call of a new client waits about a minute for Allow on the phone. Unlock the phone, accept the dialog or the notification action, then repeat the call. Deny starts a short cooldown, after which the next call asks again.
- PAIRING_REQUIRED or no tools on the local network without a token: while "Require access token for local network connections" is off, an unpaired computer is refused every request except opening the connection (listing the tools included), and the phone shows a pairing prompt at the same time. Tap Allow on the phone, then reconnect in the client. Pairings are told apart by client name and IP address, so a computer whose IP address changed, or one paired earlier only with the token, is asked again.
- HOST_UNAVAILABLE: AutoJs6 is not running or its plugin session is closed. Open AutoJs6, keep the drawer switch on, and check the connection state on the settings page.
- Plugin capability tools missing or PLUGIN_UNAVAILABLE: the matching AutoJs6 plugin is not installed, is disabled or is incompatible, or AutoJs6 is too old. Call `device_info` to see the state and hint of each plugin family; after you install or enable the plugin in the AutoJs6 plugin center, the tool list updates itself.
- Tools a plugin declares do not appear or answer TOOL_DISABLED: a third-party plugin must first be authorized in the AutoJs6 plugin center, then its group switched on under "Plugin tools" in the settings; tools that write, delete or reach the network also need the second switch of that group. Call `device_info` to see each plugin's status and hint under pluginTools.
- The working directory does not exist: an AutoJs6 that was just installed and never opened may not have created its working directory yet (/sdcard/Scripts by default), and the file tools and script_run say so. Create that folder on the phone, or choose an existing one in AutoJs6 Settings > File explorer > Working directory path.
- Connection refused (`ECONNREFUSED`): the drawer switch is off or the `adb forward` on the computer is gone. Restarting the adb server (replugging the device, or another tool restarting adb) clears every forward; run `adb -s <serial> forward tcp:9637 tcp:9637` again, or let the bridge create the forward with `--serial` (it removes the forward when it exits).
- Accessibility off: the `ui_*` tools and screen capture need the AutoJs6 accessibility service. Call `device_ensure_accessibility` or enable the service in the system accessibility settings.
- Screen capture consent: while the accessibility service is off (or on Android 10 and earlier), `screen_capture`, `ocr_recognize` and the barcode and OpenCV tools reading the screen fall back to MediaProjection, which shows the AutoJs6 screen capture consent dialog on the phone the first time. After you allow it the projection stays on (AutoJs6 shows its screen capture notification meanwhile) and later captures do not ask again, until you turn off the "MCP Server" switch in the drawer, the MCP Server process ends, or you tap "Stop" on the screen capture notification (AutoJs6 6.8.1 and later); disconnecting a client does not end it. After a denied consent, or one left unanswered for a minute, the same MCP session gets an error saying why at once for 60 s instead of another dialog: enable the AutoJs6 accessibility service and retry (screen capture then needs no consent on Android 11 and later), or retry after 60 s.
- Port in use: the drawer reports `port_in_use`. Change the port on the settings page and forward the new port with adb.
- Local network unreachable: turn on local network access, use an address listed on the settings page, keep the PC and the phone on the same network without guest isolation, and allow the port through the PC firewall. Wi-Fi power saving on the phone adds a few hundred milliseconds per call.
- Server gone after the screen turned off: phones that restrict the app's battery usage (HyperOS and MIUI do so for sideloaded apps by default) stop the foreground service about a minute after the screen turns off on battery. The settings page then shows a warning with a Battery settings button; choose Unrestricted for MCP Server there. The optional Stop automatically when idle setting (off by default) also stops the server after the chosen minutes without requests and leaves a notification saying so.
- Cannot connect on Meizu Flyme: the default "Smart background" mode of Flyme blocks the connection from AutoJs6 to MCP Server without any prompt, so turning on the drawer switch reports that the plugin cannot be connected or that the system blocked the connection, and the MCP Server switch in the AutoJs6 plugin center turns itself off. In Phone Manager (手机管家) > Permission management (权限管理) > Background management (后台管理), set MCP Server to "Allow background running" (允许后台运行); this is a setting of MCP Server, AutoJs6 can stay on "Smart background" (智能后台). Then check in the AutoJs6 plugin center that MCP Server is enabled and turn the drawer switch on again. The first time (if MCP Server has never been opened), enable it from the AutoJs6 plugin center. Tested on Flyme 8; menu names may differ in other versions.
- Cursor CLI rejects tool calls: `cursor-agent` only runs tools on its allow list, so in print mode (`-p`) an MCP tool that is not allowed is rejected locally; the request never reaches the phone and no pairing prompt appears. Add `Mcp(autojs6:<tool name>)` per tool to `permissions.allow` in `~/.cursor/cli-config.json`, for example `Mcp(autojs6:device_info)`.

******

### Permissions and Security

******

The plugin follows explicit boundaries:

- The Binder entry points and the settings page are protected by the `org.autojs.permission.PLUGIN` signature permission, so only AutoJs6 can reach them; the pairing dialog, its receiver and the release history page are not exported. Only the foreground service that hosts the listener accepts adb (`android.permission.DUMP`), which is the developer's start / stop switch.
- The INTERNET permission serves only the plugin's own HTTP listener; the plugin makes no outbound requests and collects no data. Cleartext HTTP is permitted only towards loopback addresses through the network security configuration.
- The server listens on 127.0.0.1 by default. Local network access stays off until you turn it on; the token, the pairing confirmation, the Host allow list and the rate limits still apply on the local network, and a daily notification reminds you while it is on. The exception is the "Require access token for local network connections" switch (on by default; turning it off asks for confirmation once more): while it is off, clients on the local network connect without the token (a token they send is no longer checked) and each computer is confirmed on the phone by client name and IP address instead; an unpaired computer is refused everything except initialize. Loopback connections (USB forwarding) and other apps on the phone always need the token. Risk: a device on the same network that takes over a paired computer's IP address and uses the same client name can reuse its pairing, and the traffic is plain HTTP, so turn it off only on a trusted network. The token is kept while the switch is off and is used again once it is back on, so clients set up with the token need no update.
- On Android 17 or later, allow Nearby devices before enabling this plugin in the AutoJs6 plugin center. You can also manage this permission from the Settings page for this plugin. Without permission, the plugin stays disabled and automatic startup is skipped silently. The grant belongs to this plugin, independently of AutoJs6.
- The access token comes from a secure random source, is wrapped with an AES-GCM key from the Android Keystore and lives in the plugin's private, never-backed-up storage; backups and device transfers are disabled. The settings page shows only its last 4 characters, the full-token dialogs block screenshots, and copies are marked sensitive for the clipboard.
- When the settings are exported together with AutoJs6's (AutoJs6 6.8.1 or later), the export holds the access token and the paired clients: AutoJs6 leaves the plugin unselected by default and encrypts its part of the archive once it is selected, so keep the exported file as safe as the token itself. Importing an archive replaces the token on the phone; clients that use another token must switch to the imported one.
- Logs never contain the token, request bodies, file contents or screenshots; the plugin logs tool names, client names and token fingerprints only. This was verified with logcat on two devices during real file and screenshot calls (docs/dev/p6-security-audit.md).
- Tool calls run through the AutoJs6 capability broker and never exceed what the host itself is allowed to do; shell commands, file deletion and gestures stay off until you enable their groups, and a root shell additionally needs its own switch and a host grant. Reading shared storage (photos, downloads and so on) is off by default as well: only with "Allow reading shared storage" switched on can the recognition, media and list / stat tools read absolute paths there, read-only and never under Android/data or Android/obb. "Allow all" on the "Tool permissions" card turns all of the above on at once (root Shell and reading shared storage included) after listing the risk of each item and asking for confirmation; cancelling changes nothing. "Restore defaults" returns the built-in groups and those two switches to their defaults and leaves the plugin tools alone.
- Pairings can be revoked one by one or all at once on the settings page; a revoked client must be confirmed on the phone again before its next tool call. Rotating the token keeps the pairings but cuts off every client that still uses the old token.

Only obtain the plugin from the official [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) page or the AutoJs6 plugin center. Packages from unknown sources may fail host verification or carry risks even when the version number looks identical.

******

### Plugin Interface

******

The following information targets AutoJs6 host and plugin developers; the host uses these identifiers to discover the plugin and negotiate compatibility:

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

`McpServerPluginService` implements the host mcp-server-api contract `org.autojs.plugin.mcp.server.api.IMcpServerPlugin` in the `:mcp_server` process and answers `org.autojs.plugin.MCP_SERVER` (category `mcp-server`). `McpServerPluginInfoService` answers `org.autojs.plugin.INFO` with PluginInfo. `WakeActivity` lets the host activate the plugin.

******

### Roadmap

******

The plugin's development phases are recorded as a checkable list in ROADMAP.md, organized by phase with acceptance criteria and evidence levels. The capabilities above and the checked ROADMAP items reflect what is implemented; unchecked items such as P8 public tunnel and OAuth 2.1 were not implemented.

- [View ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### Release History

******

#### v1.4.0

_2026/12/03_

- `Hint` After you turn off "Require access token for local network connections", every computer that connects over the local network for the first time has to be confirmed with "Allow" on the phone (computers are told apart by client name and IP address, so one paired earlier with the token is asked once more); after confirming, reconnect in the client to see the tools. Connections over USB (adb forward) always need the token
- `Feature` The "Connection" card at the top of the settings page now holds the "Allow local network connections" switch and the phone's current local network addresses: every network interface is listed, the addresses show for the configured port even while the server is stopped, and a note says so when the phone is not on a local network. The new "Copy client config" copies a ready-made configuration for the client and address you pick; when it contains the access token, the page reminds you to keep it safe
- `Feature` The "Tool permissions" card adds "Allow all" and "Restore defaults". "Allow all" first lists the risk of each item (coordinate gestures, file deletion, shell commands, root Shell and reading shared storage) and turns them all on only after you confirm (root Shell still has to be granted in AutoJs6); "Restore defaults" returns the built-in tool groups and those two switches to their defaults and leaves the plugin tools as they are
- `Feature` New switch "Require access token for local network connections", on by default; turning it off asks for confirmation once more. While it is off, computers on the local network can connect without the token (a token they send is no longer checked), but each computer has to be confirmed on the phone first, and a computer that is not paired is refused everything except opening the connection; connections over USB (loopback) and other apps on the phone always need the token. Configurations copied for a local network address then leave the token out. The token is kept while the switch is off and is used again once it is back on, so clients set up with the token need no changes. The switch is exported and imported with the plugin settings
- `Fix` When the plugin appearance differs from the system (for example a light system with the plugin following a dark AutoJs6), the splash screen of a cold start was drawn in the system's night mode and then jumped to the plugin's. The plugin now tells the system its appearance, so on Android 12 and later, from the second start after installation, the splash screen uses it right away (on Android 11 and earlier the splash screen still follows the system)
- `Improvement` When the tool permission settings are read, a missing item now takes its own default value (a few items used to fall back to off); after the upgrade every group switch stays as it was
- `Improvement` Improved handling of a denied or unanswered screen capture consent: for 60 s after the consent is denied on the phone or left unanswered for a minute, the screenshot, OCR and screen-reading image search and barcode tools of the same client session no longer show the dialog again and return an error at once that says why and suggests enabling the AutoJs6 accessibility service or retrying after 60 s (previously every call showed the dialog again); enabling the accessibility service or getting consent another way ends the wait. The screen_capture tool description now says that after consent the projection stays on until the "MCP Server" switch in the drawer is turned off or "Stop" is tapped on the screen capture notification

#### v1.3.1

_2026/11/20_

- `Improvement` Removed the green background of the plugin icon and kept its original glyph, which now follows the light and dark themes
- `Improvement` The release history page expands and collapses by version: a collapsed version shows its date and the number of entries per category, an expanded one names each category once; all versions can be expanded or collapsed at once, the newest one opens expanded and the subtitle shows the plugin name
- `Improvement` Rewrote the instructions shown in Plugin center in four parts: getting started, main features, requirements and FAQ
- `Improvement` The menu at the top right of the settings page adds "Open general settings", which opens the general settings page of this plugin in AutoJs6 (requires AutoJs6 6.8.1 or later; earlier versions do not show the menu item)
- `Dependency` Add Jetpack Compose BOM version 2026.09.00 and androidx.activity:activity-compose version 1.12.2 (release history page)

#### v1.3.0

_2026/11/05_

- `Hint` Exporting and importing the settings together with AutoJs6 needs AutoJs6 6.8.1 or later (not released yet); with an earlier AutoJs6 this version works like 1.2.0
- `Feature` The plugin's settings can be exported and imported together with AutoJs6's settings, so a new phone or a reinstall does not need them set up again: the port, the listening scope (this device only / LAN), developer mode, the extra allowed host names, the LAN access reminder, the idle auto-stop, the switches of the tool groups and plugin tools, the root shell and shared storage reading switches, the access token and the paired clients. Because the token and the pairings are included, the plugin is not selected by default when exporting, and once it is selected AutoJs6 encrypts its part of the archive (set a password when exporting to import it on another phone). Imported settings apply at once and imported pairings join the existing list; when the server is running and the port, the listening scope, developer mode or the host names change, the plugin restarts its server process and AutoJs6 then opens the server again (if the pairing confirmation dialog is open at that moment, they apply the next time the server process starts)
- `Dependency` Upgrade the common-plugin-api local module to 1.1.0 (from AutoJs6 host build 8fe6d154f9, hash-locked) for the settings export and import
- `Dependency` Add org.json version 20231013 (JVM tests only)

##### For more release history

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-en.md)

******

### Build and Verification

******

This section targets developers who want to build the plugin from source; regular users can simply install the prebuilt APK from the Releases page.

Build a debug APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

Run JVM unit tests and build the instrumentation test APK:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

Build the release APK:

```powershell
.\gradlew.bat :app:assembleRelease
```

Collect the release artifact and append the version and CRC32 digest to its file name:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

Verify that the multilingual documentation sources and generated artifacts are in sync (also enforced by CI):

```powershell
py .python\generate_markdown.py --check
```

Building requires JDK 21 or later and Android SDK 37; Gradle and plugin versions are managed centrally by `version.properties` and `io.github.supermonster003.autojs6-platform-versions`.

******

### Localization and Docs Generation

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

The language JSON files under `.readme/` and `.changelog/` are the single source for the README, the plugin-center instructions, and the changelog. Always edit those JSON sources and rerun `py .python/generate_markdown.py`; generated README, `plugin_instruction.md`, and changelog artifacts are never edited by hand. Run `py .python/generate_markdown.py --check` to verify all generated artifacts.

******

### License

******

The project code is licensed under the [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE). Third-party components and their licenses are listed in [Third-Party Notices](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md).

******

### Links

******

- AutoJs6 project: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 documentation: https://supermonster003.github.io/AutoJs6-Documentation
- Model Context Protocol specification: https://modelcontextprotocol.io
- Third-party notices: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
