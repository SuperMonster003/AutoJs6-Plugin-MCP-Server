<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Model Context Protocol을 통해 AI 에이전트에 기기 자동화 기능을 제공</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 언어

******

현재 README.md는 다음 언어를 지원합니다:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ja.md)
- 한국어 [ko] # 현재
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ar.md)

******

### 소개

******

MCP Server는 AutoJs6가 실행되는 Android 기기를 [Model Context Protocol](https://modelcontextprotocol.io) 서버로 만듭니다. Claude Code, Cursor, MCP Inspector 같은 PC의 AI 에이전트가 USB 또는 Wi-Fi로 휴대폰에 연결하고, 도구를 사용해 스크립트 실행, 로그 읽기, 접근성 노드 트리 확인, 탭과 입력, 스크린샷 촬영, 파일과 앱 작업을 수행합니다. 해당 AutoJs6 플러그인을 설치하면 화면이나 이미지의 텍스트와 바코드 인식, 이미지와 색상 찾기, 병음 변환, 미디어 정보 읽기도 할 수 있습니다. 플러그인은 스스로 도구를 설명할 수도 있으며 (예: 중국어 간체와 번체 변환), MCP Server 가 플러그인별 그룹으로 제공합니다.

서버는 플러그인 자체 프로세스 안에서 실행되며 단일 Streamable HTTP 엔드포인트로 접근합니다. AutoJs6는 Binder를 통해 플러그인에 기능 브로커를 전달하므로 모든 도구 호출은 호스트가 기존 권한, 엔진, 접근성 서비스로 실행합니다. 플러그인은 호스트 기능을 복제하지 않습니다.

******

### 현재 상태

******

버전 1.4.0: 내장 도구 39개 (기본 활성화 35개)와 플러그인 기능 도구 8개, MCP 리소스와 프롬프트, AutoJs6 서랍 스위치와 플러그인 설정 페이지. AutoJs6 6.8.0 (빌드 5298) 이상이 필요합니다. 플러그인 기능 도구는 해당 AutoJs6 플러그인이 설치되고 활성화된 경우에만 나타나며, 플러그인 기능 도구와 등록된 스크립트 도구는 이를 지원하지 않는 호스트에서 자동으로 숨겨집니다. 선택적 autojs6://docs/ 리소스에는 AutoJs6 오프라인 문서 플러그인과 중계 메서드를 갖춘 호스트도 필요합니다. AutoJs6 플러그인이 스스로 설명하는 도구 (3-Hanzi CC 의 opencc_convert 등) 는 AutoJs6 6.8.0 이상에서 플러그인별 그룹으로 추가 표시됩니다. 진행 상황과 증거는 [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md) 에 기록합니다.

******

### 기능

******

플러그인은 다음 기능을 제공합니다:

- 서버 상태, USB 전달, 포트와 LAN, 토큰 표시/복사/교체, 페어링 해제, 도구 그룹과 root 권한, 개발자 모드, Claude Code / Cursor / Codex / VS Code / 일반 HTTP 설정 복사 (QR 코드 표시 가능), 출시 기록을 제공하며 AutoJs6 테마를 따릅니다. 네트워크 변경은 리스너를 재시작하고 토큰과 권한은 즉시 적용됩니다. 비밀 정보 창은 스크린샷을 차단합니다. 맨 위의 "연결" 카드에 "로컬 네트워크 연결 허용" 스위치, 현재 로컬 네트워크 주소, "클라이언트 설정 복사"가 모여 있고, "도구 권한" 카드에는 "모두 허용"과 "기본값 복원"이 있습니다.
- 스크립트 실행: AutoJs6 안에서 텍스트 또는 파일의 JavaScript를 실행하고, 엔진을 나열하거나 중지하며, 최근 콘솔 출력을 읽습니다.
- 접근성 UI: 노드 트리를 간결한 텍스트 형식으로 덤프하고, AutoJs6 선택자 문법으로 노드를 찾고, 클릭, 길게 누르기, 스크롤, 텍스트 설정, 뒤로와 홈 같은 전역 키를 누릅니다.
- 스크린샷 그룹 (P3.3): screen_capture는 자르기, scale 또는 maxWidth, JPEG / PNG / WebP, 품질 설정을 지원하는 MCP 이미지를 반환합니다. 기본값은 JPEG 품질 70, 긴 변 1280 px입니다. base64가 4 MiB를 초과하면 품질이나 크기를 낮춰 재시도하고 메타데이터에 변경을 표시합니다. screen_state는 화면 켜짐 상태, 크기, 방향, 밀도를 반환합니다. MediaProjection 대체 경로에는 2026-09-13 이후 빌드한 AutoJs6와 휴대전화의 승인이 필요하며 호스트 세션에서 승인을 재사용합니다. annotate: true 를 지정하면 최근 ui_dump 의 #n 참조를 이미지에 그려 (노드마다 테두리와 라벨) 화면의 요소와 대응시킬 수 있습니다.
- 작업 디렉터리 도구 (P3.4): files_list / stat / read / write / mkdir / rename / delete, 1부터 시작하는 행과 열을 받는 editor_open, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast, shell_exec. 바이너리 읽기는 base64이며 원본 데이터 최대 1 MiB입니다. 쓰기는 호스트 요청 한도도 따릅니다 (보통 JSON 이스케이프 포함 96 KiB). 삭제와 Shell은 기본 비활성화이며 root에는 allowShellRoot와 호스트 shell.root 권한이 추가로 필요합니다. 일치하는 P3.4 호스트 빌드가 필요합니다.
- MCP 리소스 (P3.5)는 페어링 및 그룹 설정에 따라 읽기 전용 작업 파일, 호스트 예제 탐색, AutoJs6 오프라인 문서 플러그인이 설치된 경우의 오프라인 문서, 기기 정보, 최근 콘솔 출력을 제공합니다. 텍스트 및 바이너리 읽기는 잘림 상태를 보고합니다. write_autojs6_script, automate_task, debug_selector는 영어와 중국어를 지원하며, 다른 기기 언어에서는 영어를 사용합니다.
- 플러그인 기능 도구: OCR 텍스트 인식, 바코드 인식, OpenCV 이미지 및 색상 찾기, Pinyin 과 Pinyin4j 병음 변환, MediaInfo 미디어 정보. 각 도구는 해당 AutoJs6 플러그인이 설치되고 활성화된 경우에만 나타나며, 플러그인을 설치, 제거, 비활성화하면 클라이언트에 도구 목록 변경 알림이 전달됩니다. 인식은 화면 (image 가 "screen", screen_capture 와 분당 30회 스크린샷 한도 공유) 또는 작업 디렉터리의 이미지에 사용할 수 있으며 이미지는 휴대폰을 떠나지 않습니다. "공유 저장소 읽기 허용" 을 켜면 사진, 다운로드 등의 파일도 읽을 수 있습니다. device_info 는 각 플러그인 계열의 상태와 설치 안내를 보여 줍니다.
- 등록된 스크립트: script_catalog 는 @agent 주석이나 project.json 으로 모델용으로 등록한 스크립트 (설명, 매개변수, 위험 등급, 사전 확인 필요 여부) 를 나열하고, script_registered_run 은 등록된 매개변수로 인수를 검사해 실행한 뒤 스크립트가 보고한 결과를 반환합니다. 위험 등급과 확인 요구는 그대로 클라이언트에 전달되며, 클라이언트가 실행 전에 동의를 구합니다.
- 플러그인 자체 설명 도구: AutoJs6 플러그인이 선언한 도구 (이름, 설명, 인수 형식, 위험 수준은 플러그인 작성자가 작성, 예: 3-Hanzi CC 의 opencc_convert) 가 플러그인별 그룹으로 도구 목록에 나타나며, 인수는 선언된 형식에 따라 AutoJs6 가 검증합니다. 설정의 "플러그인 도구" 에서 공식 플러그인은 기본으로 켜지고, 서드파티 플러그인은 AutoJs6 플러그인 센터에서 먼저 승인한 뒤 직접 켜야 합니다. 쓰기, 삭제 또는 네트워크 접속을 하는 도구는 그룹의 두 번째 스위치도 켜야 합니다. 이미지 인수는 "screen" (screen_capture 와 스크린샷 한도 공유) 또는 경로를 받고, 도구가 만든 파일은 실제 형식에 맞는 확장자로 작업 디렉터리의 plugin-outputs 에 저장되어 경로가 반환됩니다 (outputPaths 로 위치 지정 가능, 기존 파일은 덮어쓰지 않음). 1 MiB 이하 이미지는 미리보기가 첨부되며, device_info 의 pluginTools 필드에 각 플러그인의 상태와 스위치가 표시됩니다.
- 연결 경로: `adb forward`를 통한 USB, 명시적으로 켜야 하는 로컬 네트워크, 그리고 HTTP 전송이 없는 클라이언트를 위한 PC 측 stdio 브리지.
- 보안: 교체 가능한 Bearer 토큰, 휴대폰에서의 최초 페어링 확인, 그룹별 도구 스위치. 서버는 기본적으로 루프백 인터페이스에서만 수신합니다. 로컬 네트워크 연결은 토큰 없이 쓰도록 선택할 수 있으며, 이때는 컴퓨터마다 클라이언트 이름과 IP 주소로 휴대폰에서 페어링을 확인합니다. 루프백 연결에는 항상 토큰이 필요합니다.
- MCP device_start_remote_server 도구로 휴대폰의 AutoJs6 서버 모드 (TCP 7347)를 시작하고 수신 대기 상태와 연결 수를 반환하며, 반복 호출 시 기존 연결을 유지. 지원 호스트가 필요하며 로컬 네트워크 권한이 없으면 휴대폰에서 권한을 부여하도록 안내.

******

### 도구 목록

******

아래 표는 플러그인의 도구 카탈로그 스냅샷 (`app/src/test/resources/tool-catalog.snapshot.json`) 에서 생성됩니다. 설명은 클라이언트가 받는 영어 원문이며, 각 그룹은 설정 페이지에서 끌 수 있습니다:

| 도구 | 그룹 | 기본값 | 설명 |
|---|---|---|---|
| `device_ping` | `device` | 켜짐 | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | 켜짐 | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | 켜짐 | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | 켜짐 | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | 켜짐 | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | 켜짐 | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | 켜짐 | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | 켜짐 | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | 켜짐 | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | 켜짐 | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | 켜짐 | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | 켜짐 | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | 켜짐 | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | 켜짐 | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | 켜짐 | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | 켜짐 | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | 켜짐 | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | 켜짐 | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | 켜짐 | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | 켜짐 | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | 꺼짐 | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | 꺼짐 | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | 켜짐 | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | 켜짐 | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | 켜짐 | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | 켜짐 | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | 켜짐 | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | 켜짐 | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | 켜짐 | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | 켜짐 | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | 꺼짐 | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | 켜짐 | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | 켜짐 | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | 켜짐 | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | 켜짐 | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | 켜짐 | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | 켜짐 | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | 켜짐 | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | 켜짐 | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | 꺼짐 | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | 켜짐 | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | 켜짐 | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | 켜짐 | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | 켜짐 | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | 켜짐 | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | 켜짐 | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | 켜짐 | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | 켜짐 | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### 사용 방법

******

1. AutoJs6 빌드 5298 (6.8.0) 이상이 설치된 기기에 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases)에서 플러그인 APK를 설치합니다.
2. AutoJs6 플러그인 센터를 열어 `MCP Server`가 인식되었는지 확인하고 활성화합니다. 공식 릴리스 패키지는 서명 검증을 자동으로 통과합니다.
3. AutoJs6 서랍에서 MCP 서버를 켜세요. 제목을 길게 누르거나 플러그인 센터의 설정을 열어 PC 클라이언트 설정을 복사하세요.
4. PC에서 `adb forward tcp:9637 tcp:9637`를 실행하고, MCP 클라이언트가 토큰을 Bearer 자격 증명으로 사용해 `http://127.0.0.1:9637/mcp`에 연결하도록 설정합니다.
5. 휴대전화에서 첫 페어링 요청을 승인하세요. 사용 후 서랍, 설정 또는 알림에서 서버를 중지하세요.

> 설치, 활성화, 승인, 호환성 안내를 갖춘 MCP 서버 스위치, 알림 중지 동기화, 재연결 시 설정 유지, 서랍과 플러그인 센터에서 권한 확인 후 동일한 설정 페이지 열기를 제공합니다. AutoJs6를 열면 이전 활성 상태를 복원하되 호스트 부재 중 사용자가 중지했다면 유지합니다. 기기 부팅 시 자동 시작하지 않습니다.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="AutoJs6 서랍의 MCP Server 스위치" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="MCP Server 설정 페이지" width="300" />
</p>

******

### 클라이언트 설정

******

Claude Code는 명령 하나로 서버를 등록합니다. 다른 클라이언트는 MCP 설정에서 같은 URL과 헤더를 사용합니다:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

AutoJs6 서랍에서 MCP 서버를 켜세요. 제목을 길게 누르거나 플러그인 센터의 설정을 열어 PC 클라이언트 설정을 복사하세요. 휴대전화에서 첫 페어링 요청을 승인하세요. 사용 후 서랍, 설정 또는 알림에서 서버를 중지하세요.

******

### 연결 경로

******

USB: `adb forward tcp:9637 tcp:9637` 로 휴대전화 포트를 PC에 매핑합니다. 기기가 여러 대이면 `-s <serial>` 을 붙이고 (`adb devices` 로 확인), 에뮬레이터도 같은 방식입니다. 어느 쪽이든 포트가 사용 중이면 설정 페이지에서 포트를 바꾸고 새 포트를 포워딩하세요. 연결 카드에서 포워딩 명령을 바로 복사할 수 있습니다.

로컬 네트워크: 설정 페이지에서 "로컬 네트워크 연결 허용" 을 켭니다. 그러면 설정 페이지에 휴대전화의 현재 주소 (Wi-Fi 변경을 따라감) 와 클라이언트가 같은 네트워크에 있어야 한다는 안내가 표시됩니다. 게스트 네트워크, AP 격리, PC 방화벽이 흔한 장애 요인입니다. 로컬 네트워크에서 온 페어링 요청은 표시되며, 서버가 네트워크에서 접근 가능한 동안 매일 알림으로 상기시킵니다. 알림은 끌 수 있습니다. Android 17 이상에서는 AutoJs6 플러그인 센터에서 이 플러그인을 켜기 전에 주변 기기 권한을 허용하세요. 이 플러그인의 설정 페이지에서도 로컬 네트워크 권한을 관리할 수 있습니다. 권한이 없으면 플러그인이 꺼진 상태로 유지되고 자동 시작은 알림 없이 건너뜁니다. 이 권한은 플러그인에 속하며 AutoJs6 권한과 별개입니다. 스위치와 주소는 설정 페이지 맨 위의 "연결" 카드에 있습니다 (서버가 멈춰 있어도 설정한 포트로 주소를 표시하고, 로컬 네트워크에 연결되어 있지 않으면 그렇게 알려 줍니다). "클라이언트 설정 복사"를 누르고 클라이언트와 주소를 고르면 바로 쓸 수 있는 설정을 복사할 수 있습니다. 토큰이 들어 있는 설정은 잘 보관하세요.

두 경로 모두 같은 토큰과 같은 휴대전화 측 페어링을 사용합니다. HTTP 전송이 없는 클라이언트는 클라이언트 연결 절에서 설명하는 stdio 브리지를 사용합니다. 예외: "로컬 네트워크 연결에 액세스 토큰 필요"를 끄면 로컬 네트워크 연결에는 토큰이 필요 없고 로컬 네트워크 주소용으로 복사한 설정에도 토큰이 들어가지 않지만, 컴퓨터마다 먼저 휴대폰에서 페어링을 확인해야 합니다. USB 연결에는 항상 토큰이 필요합니다.

******

### 클라이언트 연결

******

설정 페이지는 아래 각 클라이언트용으로 실제 토큰이 들어간 설정을 복사합니다. 여기의 조각은 `<token>` 을 자리 표시자로 사용합니다. 모든 클라이언트는 Authorization 헤더가 있는 Streamable HTTP로 통신하며, 새 클라이언트의 첫 호출은 휴대전화에서 확인합니다. 검증됨: Claude Code, Codex CLI, MCP Inspector, VS Code Copilot Chat, Cursor CLI, Claude Desktop (브리지 경유). 나머지 클라이언트는 같은 URL과 헤더를 사용하지만 관리자가 아직 테스트하지 않았습니다.

Claude Code: "클라이언트 설정" 에 있는 명령을 실행합니다 (설정 페이지는 토큰이 포함된 명령을 복사합니다). 이후 `claude mcp list` 가 `autojs6` 를 Connected로 표시합니다.

Cursor: 아래 항목을 `mcp.json` 에 추가합니다 (Cursor CLI `cursor-agent` 도 같은 `~/.cursor/mcp.json` 을 읽습니다):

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

VS Code (Copilot Chat): `MCP: Open User Configuration` 명령을 실행하고 열린 `mcp.json` 에 아래 내용을 병합합니다. 최상위 키가 `mcpServers` 가 아닌 `servers` 이므로 범용 JSON 조각은 그대로 쓸 수 없습니다. 서버를 처음 시작할 때 VS Code 가 토큰 입력을 요청하며, 토큰은 파일이 아닌 비밀 저장소에 보관됩니다 (설정 페이지 "VS Code mcp.json" 대화 상자의 "토큰 복사" 버튼으로 복사할 수 있습니다):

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

Codex CLI: 토큰을 환경 변수 `AUTOJS6_MCP_TOKEN` 에 넣고 (설정 페이지에서 해당 PowerShell 명령을 복사할 수 있음) 서버를 `config.toml` 에 추가하거나, `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN` 을 실행합니다:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: CLI 모드는 추가 설정이 필요 없고, 웹 UI는 자체 Node 프록시를 통해 휴대전화에 접근합니다. 브라우저 페이지가 엔드포인트에 직접 연결할 때만 설정 페이지에서 개발자 모드를 켜세요:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline, Gemini CLI 등의 클라이언트: 각자의 MCP 설정에서 같은 URL과 헤더를 사용합니다. 설정 페이지는 `"type": "http"` 가 포함된 범용 JSON 조각을 제공합니다 (최상위 키 `mcpServers`).

Claude Desktop 등 stdio 전용 클라이언트: `npm install -g autojs6-mcp-bridge` 로 브리지를 설치하고 `autojs6-mcp-bridge --serial <serial>` 을 stdio 서버로 등록하며 환경 변수 블록에 `AUTOJS6_MCP_TOKEN` 을 넣습니다 (Claude Desktop 과 Claude Code 조각은 [브리지 README](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge) 참조). 브리지 0.1.1 (Node.js 22 이상 필요) 은 플러그인 1.0.1 이상에서 동작하고 클라이언트의 프로토콜 버전을 그대로 전달하며, 휴대전화의 리스너가 다시 시작되면 스스로 새 세션을 엽니다 (Node.js 18 이상용 0.1.0 은 이때 클라이언트에서 서버를 다시 시작해야 했습니다). Claude Code 2.1.257 과 Claude Desktop 2.9939 의 stdio 연결로 검증했습니다. Windows 에서는 `npx` 를 거치기보다 전역 설치된 `autojs6-mcp-bridge/dist/cli.js` 를 `node` 로 직접 실행하는 편이 안정적입니다.

******

### 자주 묻는 질문

******

- 401 Unauthorized: 토큰이 없거나 잘못 입력되었거나 교체되었습니다. 설정 페이지에서 설정을 다시 복사하세요. 토큰을 교체한 뒤에는 모든 클라이언트에 새 값이 필요합니다.
- VS Code 에 OAuth 또는 클라이언트 등록 창이 뜸: 토큰이 틀리면 VS Code 는 먼저 OAuth 검색과 동적 클라이언트 등록을 시도하지만, 플러그인은 정적 토큰만 받습니다. 창을 취소하고 VS Code 가 저장한 입력값을 지운 뒤 토큰을 다시 입력하고 서버를 재시작하세요.
- 페어링 시간 초과: 새 클라이언트의 첫 호출은 휴대전화에서 허용할 때까지 약 1분을 기다립니다. 휴대전화 잠금을 해제하고 대화상자나 알림 동작을 수락한 뒤 호출을 반복하세요. 거부하면 짧은 대기 시간이 시작되고, 그 뒤의 호출에서 다시 묻습니다.
- 로컬 네트워크에서 토큰 없이 연결할 때 PAIRING_REQUIRED가 나오거나 도구가 보이지 않음: "로컬 네트워크 연결에 액세스 토큰 필요"가 꺼져 있으면 페어링하지 않은 컴퓨터의 요청은 연결 시작을 빼고 (도구 목록 조회 포함) 바로 거부되고, 동시에 휴대폰에 페어링 확인이 나타납니다. 휴대폰에서 "허용"을 누른 뒤 클라이언트에서 다시 연결하세요. 페어링은 클라이언트 이름과 IP 주소로 구분하므로, IP 주소가 바뀐 컴퓨터나 전에 토큰으로만 페어링한 컴퓨터도 다시 확인해야 합니다.
- HOST_UNAVAILABLE: AutoJs6가 실행 중이 아니거나 플러그인 세션이 닫혔습니다. AutoJs6를 열고 서랍 스위치를 켠 상태로 두며 설정 페이지에서 연결 상태를 확인하세요.
- 플러그인 기능 도구가 보이지 않거나 PLUGIN_UNAVAILABLE 이 반환됨: 해당 AutoJs6 플러그인이 설치되지 않았거나 비활성화되었거나 호환되지 않는 경우, 또는 AutoJs6 버전이 오래된 경우입니다. `device_info` 로 각 플러그인 계열의 상태와 안내를 확인하세요. AutoJs6 플러그인 센터에서 플러그인을 설치하거나 활성화하면 도구 목록이 자동으로 갱신됩니다.
- 플러그인이 선언한 도구가 나타나지 않거나 TOOL_DISABLED 를 반환함: 서드파티 플러그인은 AutoJs6 플러그인 센터에서 먼저 승인한 뒤 설정의 "플러그인 도구" 에서 그룹을 켜야 합니다. 쓰기, 삭제 또는 네트워크 접속을 하는 도구는 그룹의 두 번째 스위치도 켜야 합니다. `device_info` 의 pluginTools 에서 각 플러그인의 상태와 안내를 확인하세요.
- 작업 디렉터리가 없다는 안내: 방금 설치하고 한 번도 열지 않은 AutoJs6 는 아직 작업 디렉터리 (기본값 /sdcard/Scripts) 를 만들지 않았을 수 있으며, 파일 도구와 script_run 이 이를 알려 줍니다. 휴대폰에서 해당 폴더를 만들거나 AutoJs6 설정 > 파일 탐색기 > 작업 디렉토리 경로 에서 기존 폴더를 선택하세요.
- 연결 거부 (`ECONNREFUSED`): 드로어 스위치가 꺼져 있거나 컴퓨터의 `adb forward` 가 사라졌습니다. adb 서버가 다시 시작되면 (기기를 다시 연결하거나 다른 도구가 adb 를 재시작한 경우) 모든 포워딩이 지워집니다. `adb -s <serial> forward tcp:9637 tcp:9637` 을 다시 실행하거나, 브리지가 `--serial` 로 포워딩을 만들게 하세요 (브리지는 종료할 때 포워딩을 제거합니다).
- 접근성 꺼짐: `ui_*` 도구와 화면 캡처에는 AutoJs6 접근성 서비스가 필요합니다. `device_ensure_accessibility` 를 호출하거나 시스템 접근성 설정에서 서비스를 켜세요.
- 화면 캡처 허용: 접근성 서비스가 꺼져 있는 동안 (또는 Android 10 이하) `screen_capture`, `ocr_recognize` 와 화면을 입력으로 쓰는 바코드 및 OpenCV 도구는 MediaProjection 을 사용하며, 처음에는 휴대전화에 AutoJs6 화면 캡처 허용 대화상자가 표시됩니다. 허용하면 프로젝션이 유지되고 (그동안 AutoJs6 화면 캡처 알림이 표시됨) 이후 캡처에서는 다시 묻지 않으며, 서랍의 "MCP 서버" 스위치를 끄거나, MCP Server 프로세스가 종료되거나, 화면 캡처 알림의 "중지" 를 누를 때 (AutoJs6 6.8.1 이상) 끝납니다. 클라이언트 연결만 끊어서는 끝나지 않습니다. 거부했거나 1분 안에 응답하지 않으면 같은 MCP 세션에서는 60초 동안 대화상자를 다시 띄우지 않고 이유를 알리는 오류를 바로 반환합니다. AutoJs6 접근성 서비스를 켜고 다시 시도하거나 (Android 11 이상에서는 캡처에 허용이 필요 없음), 60초 뒤에 다시 시도하세요.
- 포트 사용 중: 서랍에 `port_in_use` 가 표시됩니다. 설정 페이지에서 포트를 바꾸고 새 포트를 adb로 포워딩하세요.
- 로컬 네트워크에 접근 불가: 로컬 네트워크 접근을 켜고, 설정 페이지에 표시된 주소를 사용하며, PC와 휴대전화를 게스트 격리가 없는 같은 네트워크에 두고, PC 방화벽에서 포트를 허용하세요. 휴대전화의 Wi-Fi 절전은 호출마다 수백 밀리초를 더합니다.
- 화면이 꺼진 뒤 서버가 사라짐: 앱의 배터리 사용을 제한하는 기기 (HyperOS 와 MIUI 는 사이드로드한 앱에 기본적으로 그렇게 합니다) 는 배터리 사용 중 화면이 꺼지고 약 1 분 뒤 포그라운드 서비스를 중지합니다. 그러면 설정 페이지에 경고와 "배터리 설정" 버튼이 표시되니 거기서 MCP Server 를 "제한 없음" 으로 선택하세요. 선택 사항인 "유휴 시 자동 중지" (기본값 끄기) 도 선택한 분 동안 요청이 없으면 서버를 중지하고 그 사실을 알리는 알림을 남깁니다.
- Meizu Flyme 에서 연결되지 않음: Flyme 의 기본값 "스마트 백그라운드" 는 AutoJs6 에서 MCP Server 로의 연결을 아무 안내 없이 차단하므로, 서랍의 스위치를 켜면 플러그인에 연결할 수 없다거나 시스템이 연결을 차단했다고 표시되고 AutoJs6 플러그인 센터의 MCP Server 스위치가 저절로 꺼집니다. "휴대폰 관리자 (手机管家) > 권한 관리 (权限管理) > 백그라운드 관리 (后台管理)" 에서 MCP Server 를 "백그라운드 실행 허용" (允许后台运行) 으로 바꾸세요 (MCP Server 의 설정이며, AutoJs6 는 "스마트 백그라운드" (智能后台) 그대로 두어도 됩니다). 그런 다음 AutoJs6 플러그인 센터에서 MCP Server 가 활성화되어 있는지 확인하고 서랍의 스위치를 다시 켜세요. 처음 사용할 때 (MCP Server 를 한 번도 연 적이 없을 때) 는 AutoJs6 플러그인 센터에서 활성화하세요. Flyme 8 에서 확인했으며, 다른 버전에서는 메뉴 이름이 다를 수 있습니다.
- Cursor CLI 가 도구 호출을 거부함: `cursor-agent` 는 허용 목록에 있는 도구만 실행하므로 출력 모드 (`-p`) 에서는 허용되지 않은 MCP 도구가 로컬에서 거부되며, 요청이 휴대전화에 도달하지 않고 페어링 확인도 나타나지 않습니다. `~/.cursor/cli-config.json` 의 `permissions.allow` 에 도구별로 `Mcp(autojs6:<도구 이름>)` (예: `Mcp(autojs6:device_info)`) 을 추가하세요.

******

### 권한과 보안

******

플러그인은 명확한 경계를 따릅니다:

- Binder 진입점과 설정 페이지는 `org.autojs.permission.PLUGIN` 서명 권한으로 보호되므로 AutoJs6 만 접근할 수 있습니다. 페어링 대화상자, 그 리시버, 릴리스 기록 페이지는 내보내지 않습니다. 리스너를 담은 포그라운드 서비스만 adb (`android.permission.DUMP`) 를 받아들이며, 이것이 개발자의 시작 / 중지 스위치입니다.
- INTERNET 권한은 플러그인 자체 HTTP 리스너에만 사용됩니다. 플러그인은 외부 요청을 보내지 않으며 데이터를 수집하지 않습니다. 평문 HTTP 는 네트워크 보안 구성에 따라 루프백 주소로만 허용됩니다.
- 서버는 기본적으로 127.0.0.1 에서만 수신합니다. 로컬 네트워크 접근은 켜기 전까지 꺼져 있으며, 켠 뒤에도 토큰, 페어링 확인, Host 허용 목록, 속도 제한이 로컬 네트워크에서 그대로 적용되고, 켜져 있는 동안 매일 알림으로 알려 줍니다. 예외는 "로컬 네트워크 연결에 액세스 토큰 필요" 스위치입니다 (기본으로 켜져 있고, 끌 때는 한 번 더 확인합니다). 꺼져 있는 동안 로컬 네트워크의 클라이언트는 토큰 없이 연결할 수 있고 (보낸 토큰은 검사하지 않음), 대신 컴퓨터마다 클라이언트 이름과 IP 주소로 휴대폰에서 페어링을 확인하며, 페어링하지 않은 컴퓨터의 요청은 initialize를 빼고 모두 거부합니다. 루프백 연결 (USB 포워딩)과 휴대폰의 다른 앱에는 항상 토큰이 필요합니다. 위험: 같은 네트워크의 기기가 페어링된 컴퓨터의 IP 주소를 차지하고 같은 클라이언트 이름을 쓰면 그 페어링을 도용할 수 있고, 통신은 평문 HTTP이므로 신뢰할 수 있는 네트워크에서만 끄세요. 꺼져 있는 동안에도 토큰은 유지되고 다시 켜면 원래 토큰을 그대로 쓰므로, 토큰을 설정한 클라이언트는 바꿀 필요가 없습니다.
- Android 17 이상에서는 AutoJs6 플러그인 센터에서 이 플러그인을 켜기 전에 주변 기기 권한을 허용하세요. 이 플러그인의 설정 페이지에서도 로컬 네트워크 권한을 관리할 수 있습니다. 권한이 없으면 플러그인이 꺼진 상태로 유지되고 자동 시작은 알림 없이 건너뜁니다. 이 권한은 플러그인에 속하며 AutoJs6 권한과 별개입니다.
- 액세스 토큰은 안전한 난수원에서 생성되어 Android Keystore 의 AES-GCM 키로 감싼 뒤 플러그인의 비공개이며 백업되지 않는 저장소에 보관됩니다. 백업과 기기 간 전송은 비활성화되어 있습니다. 설정 페이지는 마지막 4 자만 표시하고, 전체 토큰 대화상자는 스크린샷을 차단하며, 복사본은 클립보드에서 민감 정보로 표시됩니다.
- AutoJs6 설정과 함께 내보낼 때 (AutoJs6 6.8.1 이상) 내보낸 내용에는 액세스 토큰과 페어링된 클라이언트가 들어 있습니다. AutoJs6는 이 플러그인을 기본으로 선택하지 않으며, 선택하면 이 부분을 암호화해 저장합니다. 내보낸 파일은 토큰 자체처럼 안전하게 보관하세요. 아카이브를 가져오면 휴대폰의 토큰이 바뀌므로, 다른 토큰을 쓰는 클라이언트는 가져온 토큰으로 바꿔야 합니다.
- 로그에는 토큰, 요청 본문, 파일 내용, 스크린샷이 절대 포함되지 않습니다. 플러그인은 도구 이름, 클라이언트 이름, 토큰 지문만 기록합니다. 실제 파일과 스크린샷 호출 중에 두 기기에서 logcat 으로 검증했습니다 (docs/dev/p6-security-audit.md).
- 도구 호출은 AutoJs6 기능 브로커를 거치며 호스트 자체에 허용된 범위를 절대 넘지 않습니다. 셸 명령, 파일 삭제, 제스처는 해당 그룹을 켜기 전까지 꺼져 있고, root 셸은 추가로 전용 스위치와 호스트 승인이 필요합니다. 공유 저장소 (사진, 다운로드 등) 읽기도 기본적으로 꺼져 있음: "공유 저장소 읽기 허용" 을 켠 경우에만 인식, 미디어 정보, 목록 / 속성 도구가 그 절대 경로를 읽기 전용으로 사용할 수 있으며, Android/data 와 Android/obb 는 항상 제외됨. 설정 페이지 "도구 권한" 카드의 "모두 허용"은 항목별 위험을 보여 주고 확인을 받은 뒤 위의 모든 항목 (root Shell과 공유 저장소 읽기 포함)을 한꺼번에 켭니다. 취소하면 아무것도 바뀌지 않습니다. "기본값 복원"은 내장 그룹과 이 두 스위치를 기본값으로 되돌리고, 플러그인이 제공하는 도구는 건드리지 않습니다.
- 페어링은 설정 페이지에서 하나씩 또는 한꺼번에 취소할 수 있습니다. 취소된 클라이언트는 다음 도구 호출 전에 휴대폰에서 다시 확인해야 합니다. 토큰을 교체해도 페어링은 유지되지만 이전 토큰을 계속 쓰는 클라이언트는 차단됩니다.

플러그인은 공식 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) 페이지 또는 AutoJs6 플러그인 센터에서만 받으세요. 출처를 알 수 없는 패키지는 버전 번호가 같아 보여도 호스트 검증에 실패하거나 위험을 동반할 수 있습니다.

******

### 플러그인 인터페이스

******

다음 정보는 AutoJs6 호스트와 플러그인 개발자를 위한 것입니다. 호스트는 이 식별자로 플러그인을 발견하고 호환성을 협상합니다:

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

`McpServerPluginService`는 `:mcp_server` 프로세스에서 호스트 mcp-server-api 계약 `org.autojs.plugin.mcp.server.api.IMcpServerPlugin`를 구현하고 `org.autojs.plugin.MCP_SERVER` (category `mcp-server`)에 응답합니다. `McpServerPluginInfoService`는 `org.autojs.plugin.INFO`에 PluginInfo를 반환합니다. 호스트는 `WakeActivity`로 플러그인을 활성화합니다.

******

### 로드맵

******

플러그인의 개발 단계는 ROADMAP.md에 체크 가능한 목록으로 기록되어 있으며, 단계별로 수락 기준과 증거 수준이 함께 기록됩니다. 구현된 기능은 위 내용과 ROADMAP의 체크된 항목이 기준입니다. P8 공개 터널과 OAuth 2.1 등 체크되지 않은 항목은 구현되지 않았습니다.

- [ROADMAP.md 보기](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### 릴리스 기록

******

#### v1.4.0

_2026/12/03_

- `힌트` "로컬 네트워크 연결에 액세스 토큰 필요"를 끄면, 로컬 네트워크로 처음 연결하는 컴퓨터마다 휴대폰에서 "허용"을 눌러 페어링을 확인해야 합니다 (클라이언트 이름과 IP 주소로 구분하므로, 전에 토큰으로 페어링한 컴퓨터도 한 번 더 확인합니다). 확인한 뒤 클라이언트에서 다시 연결하면 도구가 보입니다. USB (adb forward) 연결에는 항상 토큰이 필요합니다
- `기능` 설정 페이지 맨 위의 "연결" 카드에 "로컬 네트워크 연결 허용" 스위치와 휴대폰의 현재 로컬 네트워크 주소를 넣었습니다: 네트워크 인터페이스가 여럿이면 모두 표시하고, 서버가 멈춰 있어도 설정한 포트로 표시하며, 로컬 네트워크에 연결되어 있지 않으면 그렇게 알려 줍니다. 새로운 "클라이언트 설정 복사"로 클라이언트와 주소를 고르면 바로 쓸 수 있는 설정을 복사할 수 있고, 설정에 액세스 토큰이 들어 있으면 잘 보관하라고 화면에서 알려 줍니다
- `기능` "도구 권한" 카드에 "모두 허용"과 "기본값 복원"을 추가했습니다. "모두 허용"은 좌표 제스처, 파일 삭제, Shell 명령, root Shell, 공유 저장소 읽기의 위험을 하나씩 보여 주고 확인한 뒤에야 한꺼번에 켭니다 (root Shell은 여전히 AutoJs6에서 권한을 줘야 합니다). "기본값 복원"은 내장 도구 그룹과 이 두 스위치를 기본값으로 되돌리고, 플러그인이 제공하는 도구는 그대로 둡니다
- `기능` "로컬 네트워크 연결에 액세스 토큰 필요" 스위치를 추가했습니다. 기본으로 켜져 있고, 끌 때는 한 번 더 확인합니다. 꺼져 있는 동안 로컬 네트워크의 컴퓨터는 토큰 없이 연결할 수 있지만 (보낸 토큰은 더 이상 검사하지 않음), 컴퓨터마다 먼저 휴대폰에서 페어링을 확인해야 하며, 페어링하지 않은 컴퓨터의 요청은 연결 시작을 빼고 모두 거부됩니다. USB (루프백) 연결과 휴대폰의 다른 앱에는 항상 토큰이 필요합니다. 이때 로컬 네트워크 주소용으로 복사한 설정에는 토큰이 들어가지 않습니다. 꺼져 있는 동안에도 토큰은 유지되고 다시 켜면 원래 토큰을 그대로 쓰므로, 토큰을 설정한 클라이언트는 바꿀 필요가 없습니다. 이 스위치는 플러그인 설정과 함께 내보내고 가져옵니다
- `수정` 플러그인 외관과 시스템의 밝기 모드가 다를 때 (예: 시스템은 라이트, 플러그인은 AutoJs6를 따라 다크) 콜드 스타트의 시작 화면이 먼저 시스템의 밝기 모드로 표시된 뒤 플러그인 외관으로 바뀌던 문제; 이제 플러그인이 외관을 시스템에도 알리므로 Android 12 이상에서는 설치 후 두 번째 실행부터 시작 화면이 처음부터 플러그인 외관으로 표시됩니다 (Android 11 이하의 시작 화면은 여전히 시스템 모드를 따릅니다)
- `개선` 도구 권한 설정을 읽을 때 빠진 항목은 각각의 기본값으로 처리합니다 (전에는 일부 항목이 꺼짐으로 고정되어 있었음). 업그레이드한 뒤에도 각 그룹의 스위치는 그대로입니다
- `개선` 휴대전화에서 화면 캡처 허용을 거부했거나 1분 안에 응답하지 않으면, 스크린샷, OCR, 화면을 입력으로 쓰는 이미지 찾기 및 바코드 도구가 같은 클라이언트 세션에서 60초 동안 허용 대화상자를 다시 띄우지 않고, 이유를 알리며 AutoJs6 접근성 서비스를 켜거나 60초 뒤에 다시 시도하라는 오류를 바로 반환합니다 (이전에는 호출할 때마다 대화상자가 다시 떴습니다). 그동안 접근성 서비스를 켜거나 다른 경로로 허용을 받으면 대기가 끝납니다. screen_capture 도구 설명에 허용 뒤 프로젝션은 서랍의 "MCP 서버" 스위치를 끄거나 화면 캡처 알림의 "중지" 를 누를 때까지 유지된다고 적었습니다

#### v1.3.1

_2026/11/20_

- `개선` 플러그인 아이콘에서 녹색 배경을 없애고 기존 그림은 그대로 두었으며 그림 색상이 밝은 테마와 어두운 테마를 따르도록 함
- `개선` 릴리스 기록 페이지에서 버전별로 펼치거나 접을 수 있음: 접으면 날짜와 분류별 항목 수를 보여 주고, 펼치면 분류 이름을 한 번만 표시하고 그 아래에 항목을 나열함; 모두 한꺼번에 펼치거나 접을 수 있으며 열 때는 최신 버전이 펼쳐지고 부제목에 플러그인 이름이 표시됨
- `개선` 플러그인 센터의 사용 설명을 시작하기, 주요 기능, 요구 사항, 자주 묻는 질문의 네 부분으로 다시 작성했습니다
- `개선` 설정 페이지 오른쪽 위 메뉴에 "일반 설정 페이지 열기"를 추가해 AutoJs6에 있는 이 플러그인의 일반 설정 페이지를 열 수 있음 (AutoJs6 6.8.1 이상 필요, 이전 버전에서는 이 메뉴 항목이 표시되지 않음)
- `의존성` Jetpack Compose BOM 버전 2026.09.00 및 androidx.activity:activity-compose 버전 1.12.2 추가 (릴리스 기록 페이지)

#### v1.3.0

_2026/11/05_

- `힌트` AutoJs6와 함께 설정을 내보내고 가져오려면 AutoJs6 6.8.1 이상 (아직 공개되지 않음) 이 필요합니다. 그보다 이전의 AutoJs6에서는 이 버전을 1.2.0과 똑같이 쓸 수 있습니다
- `기능` 플러그인 설정을 AutoJs6 설정과 함께 내보내고 가져올 수 있어, 휴대폰을 바꾸거나 다시 설치한 뒤 다시 설정하지 않아도 됩니다: 포트, 수신 범위 (이 기기만 / LAN), 개발자 모드, 추가로 허용한 호스트 이름, LAN 접근 알림, 유휴 시 자동 중지, 각 도구 그룹과 플러그인 도구의 스위치, root Shell 과 공유 저장소 읽기 스위치, 액세스 토큰과 페어링된 클라이언트가 포함됩니다. 토큰과 페어링 기록이 들어 있으므로 내보낼 때 이 플러그인은 기본으로 선택되지 않으며, 선택하면 AutoJs6가 이 부분을 암호화해 저장합니다 (다른 휴대폰에서 가져오려면 내보낼 때 비밀번호를 설정하세요). 가져온 설정은 바로 적용되고, 가져온 페어링은 기존 목록에 합쳐집니다. 서버가 실행 중일 때 포트, 수신 범위, 개발자 모드 또는 호스트 이름이 바뀌면 플러그인이 서버 프로세스를 스스로 다시 시작하고 AutoJs6가 서버를 다시 엽니다 (이때 페어링 확인 대화상자가 열려 있으면 다음에 서버 프로세스가 시작될 때 적용됩니다)
- `의존성` common-plugin-api 로컬 모듈을 1.1.0으로 업그레이드 (출처: AutoJs6 호스트 빌드 8fe6d154f9, 해시 고정), 설정 내보내기와 가져오기용
- `의존성` org.json 버전 20231013 추가 (JVM 테스트 전용)

##### 더 많은 릴리스 기록

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-ko.md)

******

### 빌드와 검증

******

이 섹션은 소스에서 플러그인을 빌드하려는 개발자를 위한 것입니다. 일반 사용자는 Releases 페이지의 미리 빌드된 APK를 설치하면 됩니다.

디버그 APK 빌드:

```powershell
.\gradlew.bat :app:assembleDebug
```

JVM 단위 테스트 실행 및 계측 테스트 APK 빌드:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

릴리스 APK 빌드:

```powershell
.\gradlew.bat :app:assembleRelease
```

릴리스 산출물을 수집하고 파일 이름에 버전과 CRC32 다이제스트를 추가:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

다국어 문서 소스와 생성된 산출물이 동기화되어 있는지 검증 (CI에서도 적용):

```powershell
py .python\generate_markdown.py --check
```

빌드에는 JDK 21 이상과 Android SDK 37이 필요합니다. Gradle과 플러그인 버전은 `version.properties`와 `io.github.supermonster003.autojs6-platform-versions`로 중앙에서 관리됩니다.

******

### 현지화와 문서 생성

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

`.readme/`와 `.changelog/`의 언어 JSON 파일이 README, 플러그인 센터 안내, 변경 기록의 유일한 소스입니다. 항상 이 JSON 소스를 편집하고 `py .python/generate_markdown.py`를 다시 실행하세요. 생성된 README, `plugin_instruction.md`, 변경 기록 산출물은 절대 손으로 편집하지 않습니다. `py .python/generate_markdown.py --check`를 실행하면 모든 생성 산출물을 검증할 수 있습니다.

******

### 라이선스

******

프로젝트 코드는 [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE)에 따라 제공됩니다. 서드파티 구성 요소와 라이선스는 [서드파티 고지](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md)에 나열되어 있습니다.

******

### 링크

******

- AutoJs6 프로젝트: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 문서: https://supermonster003.github.io/AutoJs6-Documentation
- Model Context Protocol 사양: https://modelcontextprotocol.io
- 서드파티 고지: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
