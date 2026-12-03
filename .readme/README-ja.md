<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Model Context Protocol を通じて AI エージェントにデバイス自動化機能を公開</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 言語

******

現在の README.md は以下の言語に対応しています:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-es.md)
- 日本語 [ja] # 現在
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ar.md)

******

### はじめに

******

MCP Server は, AutoJs6 を実行している Android デバイスを [Model Context Protocol](https://modelcontextprotocol.io) サーバーにします. Claude Code, Cursor, MCP Inspector などの PC 上の AI エージェントは USB または Wi-Fi でスマートフォンに接続し, ツールを使ってスクリプトの実行, ログの読み取り, アクセシビリティノードツリーの確認, タップと入力, スクリーンショットの取得, ファイルとアプリの操作を行います. 対応する AutoJs6 プラグインをインストールすると, 画面や画像の文字とバーコードの認識, 画像と色の検索, ピンインへの変換, メディア情報の読み取りも行えます. プラグインは自らツールを記述することもでき (簡体字と繁体字の変換など), MCP Server がプラグインごとのグループで提供します.

サーバーはプラグイン自身のプロセス内で動作し, 単一の Streamable HTTP エンドポイントから利用できます. AutoJs6 は Binder 経由でプラグインに機能ブローカーを渡すため, すべてのツール呼び出しはホストが既存の権限, エンジン, アクセシビリティサービスを使って実行します. プラグインがホストの機能を複製することはありません.

******

### 現在の状態

******

バージョン 1.4.0: 組み込みツール 39 個 (既定で 35 個が有効) とプラグイン機能ツール 8 個, MCP リソースとプロンプト, AutoJs6 のドロワースイッチとプラグイン設定画面. AutoJs6 6.8.0 (ビルド 5298) 以降が必要です. プラグイン機能ツールは対応する AutoJs6 プラグインがインストールされ有効なときだけ表示され, プラグイン機能ツールと登録済みスクリプトのツールはそれらに対応しないホストでは自動的に隠れます. オプションの autojs6://docs/ リソースには AutoJs6 オフラインドキュメントプラグインと中継メソッドを持つホストも必要です. AutoJs6 プラグインが自ら記述するツール (3-Hanzi CC の opencc_convert など) は, AutoJs6 6.8.0 以降でプラグインごとのグループとして追加で一覧に出ます. 進捗と証跡は [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md) に記録しています.

******

### 機能

******

プラグインは以下の機能を提供します:

- サーバー状態, USB 転送, ポートと LAN, トークンの表示/コピー/更新, ペアリング解除, ツールグループと root, 開発者モード, Claude Code / Cursor / Codex / VS Code / 汎用 HTTP 設定のコピー (QR コード表示も可), リリース履歴を提供し AutoJs6 の外観に追従します. ネットワーク変更はリスナーを再起動し, トークンと権限は即時反映します. 秘密情報の画面は撮影を防止します. 最上部の "接続" カードに "LAN 接続を許可" スイッチ, 現在の LAN アドレス, "クライアント設定をコピー" をまとめ, "ツールの権限" カードには "すべて許可" と "既定値に戻す" があります.
- スクリプト実行: AutoJs6 内でテキストまたはファイルから JavaScript を実行し, エンジンの一覧表示と停止, 最近のコンソール出力の読み取りを行います.
- アクセシビリティ UI: ノードツリーをコンパクトなテキスト形式で出力し, AutoJs6 のセレクター構文でノードを検索し, クリック, 長押し, スクロール, テキスト設定, 戻るやホームなどのグローバルキー操作を行います.
- スクリーンショットグループ (P3.3): screen_capture は切り抜き, scale または maxWidth, JPEG / PNG / WebP, 品質指定に対応した MCP 画像を返します. 既定値は JPEG 品質 70, 長辺 1280 px です. base64 が 4 MiB を超える場合は品質やサイズを下げて再試行し, 変更をメタデータに記録します. screen_state は画面の点灯状態, サイズ, 向き, 密度を返します. MediaProjection のフォールバックには 2026-09-13 以降にビルドされた AutoJs6 と端末での許可が必要で, 許可はホストセッションで再利用されます. annotate: true を指定すると, 直近の ui_dump の #n 参照を画像に描画し (ノードごとに枠とラベル), 画面上の要素と対応付けられます.
- 作業ディレクトリのツール (P3.4): files_list / stat / read / write / mkdir / rename / delete, 1 から始まる行と列を指定する editor_open, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast, shell_exec. バイナリ読み取りは base64 で元データ最大 1 MiB. 書き込みはホストの要求上限にも従います (通常は JSON エスケープ込みで 96 KiB). 削除と Shell は初期状態で無効. root には allowShellRoot とホストの shell.root 許可が必要です. 対応する P3.4 ホストビルドが必要です.
- MCP リソース (P3.5) は読み取り専用の作業ファイル, ホストのサンプル参照, AutoJs6 オフラインドキュメントプラグインをインストールした場合のオフラインドキュメント, デバイス情報, 最近のコンソール出力を提供し, ペアリングとグループ設定に従います. テキストとバイナリの読み取りには切り詰め情報が含まれます. write_autojs6_script, automate_task, debug_selector は英語と中国語に対応し, その他の端末言語では英語を使用します.
- プラグイン機能ツール: OCR 文字認識, バーコード認識, OpenCV の画像検索と色検索, Pinyin と Pinyin4j のピンイン変換, MediaInfo のメディア情報. 各ツールは対応する AutoJs6 プラグインがインストールされ有効なときだけ表示され, プラグインのインストール, 削除, 無効化の後はクライアントにツール一覧の変更が通知されます. 認識は画面 (image に "screen", screen_capture と同じ毎分 30 回のスクリーンショット上限を共有) または作業ディレクトリ内の画像に使え, 画像はスマートフォンから出ません. "共有ストレージの読み取りを許可" をオンにすると写真やダウンロードなどにあるファイルも読み取れます. device_info は各プラグインファミリーの状態とインストールのヒントを示します.
- 登録済みスクリプト: script_catalog は @agent コメントまたは project.json でモデル向けに登録したスクリプト (説明, パラメーター, リスク, 事前確認の要否) を一覧表示し, script_registered_run は登録されたパラメーターで引数を検査して実行し, スクリプトが報告した結果を返します. リスクと確認の要否はそのままクライアントに渡され, クライアントが実行前にあなたの同意を求めます.
- プラグインが自ら記述するツール: AutoJs6 プラグインが宣言したツール (名前, 説明, 引数の形式, リスクはプラグイン作者が記述. 例: 3-Hanzi CC の opencc_convert) がプラグインごとのグループでツール一覧に表示され, 引数は宣言された形式に従って AutoJs6 が検証します. 設定の "プラグインのツール" では, 公式プラグインは既定でオン, サードパーティ製プラグインは AutoJs6 のプラグインセンターで許可してから手動でオンにします. 書き込み, 削除, ネットワーク接続を行うツールにはグループの 2 つ目のスイッチも必要です. 画像引数は "screen" (screen_capture とスクリーンショット上限を共有) またはパスを受け付け, ツールが生成したファイルは実際の形式に合った拡張子で作業ディレクトリの plugin-outputs に書き込まれてパスが返されます (outputPaths で場所を指定でき, 既存のファイルは上書きしません). 1 MiB 以下の画像にはプレビューが付き, device_info の pluginTools フィールドに各プラグインの状態とスイッチが表示されます.
- 接続経路: `adb forward` による USB 接続, 明示的に有効化するローカルネットワーク接続, および HTTP トランスポートを持たないクライアント向けの PC 側 stdio ブリッジ.
- セキュリティ: ローテーション可能な Bearer トークン, スマートフォン上での初回ペアリング確認, グループ単位のツールスイッチ. サーバーはデフォルトでループバックインターフェースのみを待ち受けます. LAN 接続ではトークンを省略することもでき, その場合はパソコンごとにクライアント名と IP アドレスでスマートフォン上のペアリング確認を行います. ループバック接続には常にトークンが必要です.
- MCP device_start_remote_server ツールで端末の AutoJs6 サーバーモード (TCP 7347) を開始し, 待ち受け状態と接続数を返す. 繰り返し呼び出しても既存の接続を維持する. 対応ホストが必要で, ローカルネットワーク権限がない場合は端末での許可を案内する.

******

### ツール一覧

******

以下の表はプラグインのツールカタログスナップショット (`app/src/test/resources/tool-catalog.snapshot.json`) から生成しています. 説明はクライアントが受け取る英語の原文で, 各グループは設定画面で無効化できます:

| ツール | グループ | 既定 | 説明 |
|---|---|---|---|
| `device_ping` | `device` | 有効 | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | 有効 | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | 有効 | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | 有効 | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | 有効 | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | 有効 | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | 有効 | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | 有効 | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | 有効 | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | 有効 | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | 有効 | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | 有効 | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | 有効 | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | 有効 | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | 有効 | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | 有効 | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | 有効 | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | 有効 | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | 有効 | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | 有効 | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | 無効 | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | 無効 | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | 有効 | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | 有効 | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | 有効 | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | 有効 | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | 有効 | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | 有効 | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | 有効 | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | 有効 | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | 無効 | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | 有効 | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | 有効 | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | 有効 | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | 有効 | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | 有効 | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | 有効 | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | 有効 | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | 有効 | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | 無効 | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | 有効 | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | 有効 | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | 有効 | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | 有効 | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | 有効 | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | 有効 | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | 有効 | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | 有効 | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### 使い方

******

1. AutoJs6 ビルド 5298 (6.8.0) 以降を搭載したデバイスに, [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) からプラグインの APK をインストールします.
2. AutoJs6 のプラグインセンターを開き, `MCP Server` が認識されていることを確認して有効にします. 公式リリースパッケージは署名検証を自動的に通過します.
3. AutoJs6 のドロワーで MCP サーバーを有効にします. タイトルを長押しするかプラグインセンターの設定を開き, PC クライアント用の設定をコピーしてください.
4. PC で `adb forward tcp:9637 tcp:9637` を実行し, MCP クライアントを `http://127.0.0.1:9637/mcp` に向け, トークンを Bearer 資格情報として指定します.
5. 端末で最初のペアリング要求を承認します. 終了時はドロワー, 設定, 通知から停止できます.

> MCP サーバースイッチにインストール, 有効化, 承認, 互換性の案内を追加. 通知の停止と同期し, 再接続時も設定を保持. ドロワーとプラグインセンターから権限確認済みの同じ設定画面を開きます. AutoJs6 起動時は以前の有効状態を復元し, ホスト不在中の停止を尊重. 端末起動時の自動開始は行いません.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="AutoJs6 ドロワーの MCP Server スイッチ" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="MCP Server 設定画面" width="300" />
</p>

******

### クライアント設定

******

Claude Code はコマンド 1 つでサーバーを登録できます. 他のクライアントは MCP 設定で同じ URL とヘッダーを使用します:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

AutoJs6 のドロワーで MCP サーバーを有効にします. タイトルを長押しするかプラグインセンターの設定を開き, PC クライアント用の設定をコピーしてください. 端末で最初のペアリング要求を承認します. 終了時はドロワー, 設定, 通知から停止できます.

******

### 接続経路

******

USB: `adb forward tcp:9637 tcp:9637` で端末のポートを PC に対応付けます. 複数台の場合は `-s <serial>` を付け (`adb devices` で確認), エミュレーターでも同様です. どちらかの側でポートが使用中なら, 設定ページでポートを変更して新しいポートを転送してください. 接続カードにはコピーできる転送コマンドがあります.

ローカルネットワーク: 設定ページで "ローカルネットワーク接続を許可" を有効にします. 設定ページに端末の現在のアドレス (Wi-Fi の変化に追従) と, クライアントが同じネットワークに参加する必要があることが表示されます. ゲストネットワーク, AP 分離, PC のファイアウォールがよくある障害です. ローカルネットワークからのペアリング要求は明示され, サーバーがネットワークから到達可能な間は毎日通知で知らせます. 通知はオフにできます. Android 17 以降では, AutoJs6 プラグインセンターで有効にする前に, このプラグインに付近のデバイスへのアクセスを許可してください. プラグインの設定ページでもローカルネットワーク権限を管理できます. 未許可の場合は無効のままとなり, 自動起動は通知せずにスキップされます. この権限はプラグインに属し, AutoJs6 の権限とは独立しています. スイッチとアドレスは設定ページ最上部の "接続" カードにあります (サーバーが停止中でも設定済みのポートでアドレスを表示し, LAN につながっていないときはその旨を表示します). "クライアント設定をコピー" をタップしてクライアントとアドレスを選ぶと, そのまま使える設定をコピーできます. トークンを含む設定は大切に保管してください.

どちらの経路も同じトークンと同じ端末側ペアリングを使います. HTTP トランスポートのないクライアントは, クライアント接続の節で説明する stdio ブリッジを使います. 例外: "LAN 接続にアクセストークンを要求" をオフにすると, LAN 接続にはトークンが不要になり, LAN アドレス用にコピーした設定にもトークンが含まれませんが, パソコンごとにまずスマートフォンでペアリングを確認する必要があります. USB 接続には常にトークンが必要です.

******

### クライアント接続

******

設定ページは以下の各クライアント向けに実際のトークン入りの設定をコピーします. ここの断片では `<token>` をプレースホルダーにしています. どのクライアントも Authorization ヘッダー付きの Streamable HTTP で通信し, 新しいクライアントの最初の呼び出しは端末で確認します. 検証済み: Claude Code, Codex CLI, MCP Inspector, VS Code Copilot Chat, Cursor CLI, Claude Desktop (ブリッジ経由). その他のクライアントも同じ URL とヘッダーを使いますが, メンテナーによる検証はまだです.

Claude Code: "クライアント設定" に示したコマンドを実行します (設定ページはトークン入りでコピーします). その後 `claude mcp list` で `autojs6` が Connected と表示されます.

Cursor: 以下のエントリーを `mcp.json` に追加します (Cursor CLI の `cursor-agent` も同じ `~/.cursor/mcp.json` を読みます):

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

VS Code (Copilot Chat): `MCP: Open User Configuration` コマンドを実行し, 開いた `mcp.json` に以下の内容を統合します. 最上位キーは `mcpServers` ではなく `servers` なので, 汎用 JSON 断片はそのままでは使えません. サーバーの初回起動時に VS Code がトークンの入力を求め, ファイルではなくシークレットストレージに保存します (設定ページの "VS Code mcp.json" ダイアログの "トークンをコピー" ボタンでコピーできます):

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

Codex CLI: トークンを環境変数 `AUTOJS6_MCP_TOKEN` に入れ (設定ページは対応する PowerShell コマンドをコピーします), サーバーを `config.toml` に追加するか, `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN` を実行します:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: CLI モードは追加設定なしで使え, Web UI は自身の Node プロキシ経由で端末に到達します. ブラウザーページがエンドポイントへ直接接続する場合だけ, 設定ページで開発者モードを有効にしてください:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline, Gemini CLI などのクライアント: それぞれの MCP 設定で同じ URL とヘッダーを使います. 設定ページには `"type": "http"` 付きの汎用 JSON 断片があります (最上位キーは `mcpServers`).

Claude Desktop などの stdio 専用クライアント: `npm install -g autojs6-mcp-bridge` でブリッジをインストールし, `autojs6-mcp-bridge --serial <serial>` を stdio サーバーとして登録して, その環境変数ブロックに `AUTOJS6_MCP_TOKEN` を入れます (Claude Desktop と Claude Code の断片は[ブリッジの README](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge) を参照). ブリッジ 0.1.1 (Node.js 22 以降が必要) はプラグイン 1.0.1 以降で動作し, クライアントのプロトコルバージョンをそのまま渡し, 端末のリスナーが再起動すると自動で新しいセッションを開きます (Node.js 18 以降向けの 0.1.0 では, その場合クライアントでサーバーを再起動する必要がありました). Claude Code 2.1.257 と Claude Desktop 2.9939 の stdio 接続で検証済みです. Windows では `npx` 経由より, グローバルにインストールした `autojs6-mcp-bridge/dist/cli.js` を `node` で直接実行する方が安定します.

******

### よくある質問

******

- 401 Unauthorized: トークンが未設定, 誤入力, またはローテーション済みです. 設定ページから設定をコピーし直してください. トークンをローテーションした後は全クライアントに新しい値が必要です.
- VS Code に OAuth やクライアント登録の画面が出る: トークンが誤っていると VS Code はまず OAuth の検出と動的クライアント登録を試みますが, プラグインは静的トークンのみを受け付けます. 画面を閉じ, VS Code が保存した入力値を消去してからトークンを入力し直し, サーバーを再起動してください.
- ペアリングのタイムアウト: 新しいクライアントの最初の呼び出しは, 端末で許可されるまで約 1 分待ちます. 端末のロックを解除し, ダイアログまたは通知のアクションで許可してから, 呼び出しを繰り返してください. 拒否すると短いクールダウンに入り, その後の呼び出しで再度確認されます.
- LAN でトークンを省略したときの PAIRING_REQUIRED やツールが表示されない問題: "LAN 接続にアクセストークンを要求" がオフのとき, ペアリングしていないパソコンからの要求は接続の開始を除いて (ツール一覧の取得も含めて) すぐに拒否され, 同時にスマートフォンにペアリングの確認が表示されます. スマートフォンで "許可" をタップしてから, クライアントで接続し直してください. ペアリングはクライアント名と IP アドレスで区別するため, IP アドレスが変わったパソコンや, 以前トークンだけでペアリングしたパソコンも改めて確認が必要です.
- HOST_UNAVAILABLE: AutoJs6 が起動していないか, プラグインセッションが閉じています. AutoJs6 を開き, ドロワーのスイッチをオンのままにし, 設定ページで接続状態を確認してください.
- プラグイン機能ツールが表示されない, または PLUGIN_UNAVAILABLE になる: 対応する AutoJs6 プラグインが未インストール, 無効, 非互換であるか, AutoJs6 が古いバージョンです. `device_info` で各プラグインファミリーの状態とヒントを確認してください. AutoJs6 のプラグインセンターでプラグインをインストールまたは有効にすると, ツール一覧は自動的に更新されます.
- プラグインが宣言したツールが表示されない, または TOOL_DISABLED が返る: サードパーティ製プラグインは AutoJs6 のプラグインセンターで許可したうえで, 設定の "プラグインのツール" でグループをオンにしてください. 書き込み, 削除, ネットワーク接続を行うツールにはグループの 2 つ目のスイッチも必要です. `device_info` の pluginTools で各プラグインの状態とヒントを確認できます.
- 作業ディレクトリが存在しないと表示される: インストールしたばかりで一度も開いていない AutoJs6 は作業ディレクトリ (既定は /sdcard/Scripts) をまだ作成していないことがあり, ファイルツールと script_run がその旨を伝えます. スマートフォンでそのフォルダーを作成するか, AutoJs6 の 設定 > ファイルエクスプローラー > 作業ディレクトリのパス で既存のフォルダーを選んでください.
- 接続拒否 (`ECONNREFUSED`): ドロワーのスイッチがオフか, コンピューター側の `adb forward` が失われています. adb サーバーが再起動すると (端末の再接続や他のツールによる adb の再起動) すべての転送が消えます. `adb -s <serial> forward tcp:9637 tcp:9637` を再実行するか, ブリッジに `--serial` を付けて転送を作成させてください (ブリッジは終了時に転送を削除します).
- アクセシビリティが無効: `ui_*` ツールと画面キャプチャには AutoJs6 のアクセシビリティサービスが必要です. `device_ensure_accessibility` を呼ぶか, システムのアクセシビリティ設定でサービスを有効にしてください.
- 画面キャプチャの許可: アクセシビリティサービスが無効な間 (または Android 10 以前) は, `screen_capture`, `ocr_recognize`, 画面を入力とするバーコードと OpenCV のツールが MediaProjection を使い, 初回は端末に AutoJs6 の画面キャプチャ許可ダイアログが表示されます. 許可するとプロジェクションは維持され (その間 AutoJs6 の画面キャプチャ通知が表示されます), 以降のキャプチャでは確認されません. 終了するのは, ドロワーの "MCP サーバー" スイッチをオフにしたとき, MCP Server のプロセスが終了したとき, または画面キャプチャ通知の "停止" をタップしたとき (AutoJs6 6.8.1 以降) で, クライアントを切断するだけでは終了しません. 拒否した場合や 1 分以内に応答しなかった場合, 同じ MCP セッションでは 60 秒間ダイアログを再表示せず, 理由を示すエラーをすぐに返します. AutoJs6 のアクセシビリティサービスを有効にして再試行するか (Android 11 以降ではキャプチャに許可が不要になります), 60 秒後に再試行してください.
- ポート使用中: ドロワーに `port_in_use` と表示されます. 設定ページでポートを変更し, 新しいポートを adb で転送してください.
- ローカルネットワークに到達できない: ローカルネットワークアクセスを有効にし, 設定ページに表示されたアドレスを使い, PC と端末をゲスト分離のない同じネットワークに置き, PC のファイアウォールでポートを許可してください. 端末の Wi-Fi 省電力により呼び出しごとに数百ミリ秒が加わります.
- 画面が消えるとサーバーが消える: アプリのバッテリー使用を制限する端末 (HyperOS と MIUI はサイドロードしたアプリにデフォルトでそうします) は, バッテリー駆動で画面が消えてから約 1 分後にフォアグラウンドサービスを停止します. その場合は設定ページに警告と "バッテリー設定" ボタンが表示されるので, そこで MCP Server を "制限なし" にしてください. 任意の "アイドル時に自動停止" (デフォルトはオフ) も, 選んだ分数リクエストがないとサーバーを停止し, その旨の通知を残します.
- Meizu Flyme で接続できない: Flyme の既定の "スマートバックグラウンド" は AutoJs6 から MCP Server への接続を何の表示もなく遮断するため, ドロワーのスイッチをオンにするとプラグインに接続できない, またはシステムが接続を遮断したと表示され, AutoJs6 のプラグインセンターの MCP Server スイッチが自動的にオフになります. "スマホ管理 (手机管家) > 権限管理 (权限管理) > バックグラウンド管理 (后台管理)" で MCP Server を "バックグラウンド実行を許可" (允许后台运行) に変更してください (MCP Server の設定です. AutoJs6 は "スマートバックグラウンド" (智能后台) のままで構いません). その後 AutoJs6 のプラグインセンターで MCP Server が有効になっていることを確認し, ドロワーのスイッチを再びオンにします. 初めて使うとき (MCP Server を一度も開いたことがない場合) は, AutoJs6 のプラグインセンターから有効にしてください. Flyme 8 で確認済みで, ほかのバージョンではメニュー名が異なる場合があります.
- Cursor CLI がツール呼び出しを拒否する: `cursor-agent` は許可リストにあるツールだけを実行するため, プリントモード (`-p`) では許可されていない MCP ツールがローカルで拒否され, リクエストは端末に届かず, ペアリングの確認も表示されません. `~/.cursor/cli-config.json` の `permissions.allow` にツールごとに `Mcp(autojs6:<ツール名>)` (例: `Mcp(autojs6:device_info)`) を追加してください.

******

### 権限とセキュリティ

******

プラグインは明確な境界に従います:

- Binder のエントリポイントと設定ページは署名権限 `org.autojs.permission.PLUGIN` で保護されており, AutoJs6 だけが到達できます. ペアリングダイアログ, そのレシーバー, リリース履歴ページはエクスポートされていません. リスナーを持つフォアグラウンドサービスだけが adb (`android.permission.DUMP`) を受け付け, 開発者の起動 / 停止スイッチになります.
- INTERNET 権限はプラグイン自身の HTTP リスナーにのみ使用されます. プラグインは外向きのリクエストを行わず, データを収集しません. 平文 HTTP はネットワークセキュリティ構成によりループバックアドレス宛てにのみ許可されます.
- サーバーはデフォルトで 127.0.0.1 のみを待ち受けます. ローカルネットワークアクセスは有効にするまでオフのままで, 有効にしてもトークン, ペアリング確認, Host 許可リスト, レート制限はローカルネットワーク上でも適用され, オンの間は毎日通知で知らせます. 例外は "LAN 接続にアクセストークンを要求" スイッチです (既定ではオン, オフにするときはもう一度確認します). オフの間, LAN 上のクライアントはトークンなしで接続でき (送られたトークンは検証しません), 代わりにパソコンごとにクライアント名と IP アドレスでスマートフォン上のペアリング確認を行い, ペアリングしていないパソコンからの要求は initialize を除いてすべて拒否します. ループバック接続 (USB 転送) とスマートフォン上のほかのアプリには常にトークンが必要です. リスク: 同じネットワーク上の機器がペアリング済みのパソコンの IP アドレスを使い, 同じクライアント名を名乗ると, そのペアリングを流用できます. また通信は平文の HTTP なので, オフにするのは信頼できるネットワークに限ってください. オフの間もトークンは保持され, オンに戻すと元のトークンをそのまま使うため, トークンを設定済みのクライアントは更新不要です.
- Android 17 以降では, AutoJs6 プラグインセンターで有効にする前に, このプラグインに付近のデバイスへのアクセスを許可してください. プラグインの設定ページでもローカルネットワーク権限を管理できます. 未許可の場合は無効のままとなり, 自動起動は通知せずにスキップされます. この権限はプラグインに属し, AutoJs6 の権限とは独立しています.
- アクセストークンは安全な乱数源から生成され, Android Keystore の AES-GCM 鍵で包んでプラグインのプライベートでバックアップされないストレージに保存されます. バックアップと端末間転送は無効です. 設定ページは末尾 4 文字だけを表示し, 完全なトークンのダイアログはスクリーンショットを遮断し, コピーはクリップボードで機密として扱われます.
- AutoJs6 の設定と一緒にエクスポートする場合 (AutoJs6 6.8.1 以降), エクスポートにはアクセストークンとペアリング済みのクライアントが含まれます. AutoJs6 はこのプラグインを既定で選択せず, 選択するとこの部分を暗号化して保存します. エクスポートしたファイルはトークンそのものと同じように保管してください. アーカイブをインポートすると端末のトークンが置き換わるため, 別のトークンを使っているクライアントはインポートしたトークンに切り替える必要があります.
- ログにはトークン, リクエスト本文, ファイル内容, スクリーンショットが決して含まれません. プラグインが記録するのはツール名, クライアント名, トークンのフィンガープリントだけです. 実際のファイルとスクリーンショットの呼び出し中に 2 台の端末で logcat により検証しました (docs/dev/p6-security-audit.md).
- ツール呼び出しは AutoJs6 の機能ブローカーを経由し, ホスト自身に許可された範囲を決して超えません. シェルコマンド, ファイル削除, ジェスチャーは各グループを有効にするまでオフのままで, root シェルにはさらに専用のスイッチとホストの許可が必要です. 共有ストレージ (写真, ダウンロードなど) の読み取りも既定でオフ: "共有ストレージの読み取りを許可" をオンにしたときだけ, 認識, メディア情報, 一覧 / 属性ツールがその絶対パスを読み取り専用で扱え, Android/data と Android/obb は常に除外される. 設定ページの "ツールの権限" カードにある "すべて許可" は, 項目ごとのリスクを示して確認を求めたうえで, 上記をすべて (root Shell と共有ストレージの読み取りを含む) 一度にオンにします. キャンセルすると何も変わりません. "既定値に戻す" は組み込みのグループとこの 2 つのスイッチを既定値に戻し, プラグインが提供するツールには触れません.
- ペアリングは設定ページで 1 件ずつ, または一括で取り消せます. 取り消されたクライアントは次のツール呼び出しの前にスマートフォンで再度確認が必要です. トークンをローテーションしてもペアリングは保持されますが, 古いトークンを使い続けるクライアントは遮断されます.

プラグインは公式の [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) ページまたは AutoJs6 のプラグインセンターからのみ入手してください. 出所不明のパッケージは, バージョン番号が同じに見えてもホストの検証に失敗したり, リスクを伴う可能性があります.

******

### プラグインインターフェース

******

以下の情報は AutoJs6 ホストおよびプラグインの開発者向けです. ホストはこれらの識別子を使ってプラグインを検出し, 互換性を交渉します:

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

`McpServerPluginService` は `:mcp_server` プロセスでホストの mcp-server-api 契約 `org.autojs.plugin.mcp.server.api.IMcpServerPlugin` を実装し, `org.autojs.plugin.MCP_SERVER` (category `mcp-server`) に応答します. `McpServerPluginInfoService` は `org.autojs.plugin.INFO` に PluginInfo を返します. ホストは `WakeActivity` でプラグインを有効化できます.

******

### ロードマップ

******

プラグインの開発段階は ROADMAP.md にチェック可能なリストとして記録され, 段階ごとに受け入れ基準と証拠レベルが付いています. 実装済みの機能は上記と ROADMAP のチェック済み項目のとおりです. P8 公開トンネルと OAuth 2.1 などの未チェック項目は実装されていません.

- [ROADMAP.md を見る](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### リリース履歴

******

#### v1.4.0

_2026/11/26_

- `ヒント` "LAN 接続にアクセストークンを要求" をオフにすると, LAN 経由で初めて接続するパソコンはそれぞれスマートフォンで "許可" をタップしてペアリングを確認する必要があります (クライアント名と IP アドレスで区別するため, 以前トークンでペアリングしたパソコンも改めて確認します). 確認したらクライアントで接続し直すとツールが表示されます. USB (adb forward) 経由の接続には常にトークンが必要です
- `機能` 設定ページ最上部の "接続" カードに "LAN 接続を許可" スイッチとスマートフォンの現在の LAN アドレスを置きました: ネットワークインターフェースが複数あればすべて表示し, サーバーが停止中でも設定済みのポートで表示し, LAN につながっていないときはその旨を表示します. 新しい "クライアント設定をコピー" では, クライアントとアドレスを選ぶとそのまま使える設定をコピーできます. 設定にアクセストークンが含まれるときは, 大切に保管するよう画面で注意を促します
- `機能` "ツールの権限" カードに "すべて許可" と "既定値に戻す" を追加しました. "すべて許可" は座標ジェスチャー, ファイル削除, Shell コマンド, root Shell, 共有ストレージの読み取りのリスクを 1 項目ずつ示し, 確認したあとで初めてまとめてオンにします (root Shell には引き続き AutoJs6 での許可が必要です). "既定値に戻す" は組み込みのツールグループとこの 2 つのスイッチを既定値に戻し, プラグインが提供するツールはそのままにします
- `機能` "LAN 接続にアクセストークンを要求" スイッチを追加しました. 既定ではオンで, オフにするときはもう一度確認します. オフの間, LAN 上のパソコンはトークンなしで接続でき (送られたトークンは検証しません), ただし各パソコンはまずスマートフォンでペアリングを確認する必要があり, ペアリングしていないパソコンからの要求は接続の開始を除いてすべて拒否されます. USB (ループバック) 接続とスマートフォン上のほかのアプリには常にトークンが必要です. このとき LAN アドレス用にコピーした設定にはトークンが含まれません. オフの間もトークンは保持され, オンに戻すと元のトークンをそのまま使うため, トークンを設定済みのクライアントは変更不要です. このスイッチはプラグインの設定と一緒にエクスポート, インポートされます
- `修正` プラグインの外観とシステムの明暗が異なる場合 (例: システムはライト, プラグインは AutoJs6 に従ってダーク), コールドスタートの起動画面がまずシステムの明暗で表示され, 開いた後にプラグインの外観へ切り替わっていました. 現在は外観をシステムにも伝えるため, Android 12 以降ではインストール後 2 回目の起動から起動画面が最初からプラグインの外観になります (Android 11 以前の起動画面は引き続きシステムの明暗に従います)
- `改善` ツールの権限の設定を読み込むとき, 欠けている項目はそれぞれの既定値として扱うようにしました (以前は一部の項目がオフに固定されていました). アップグレード後も各グループのスイッチは以前のままです
- `改善` 端末で画面キャプチャの許可を拒否した場合や 1 分以内に応答しなかった場合, スクリーンショット, OCR, 画面を入力とする画像検索とバーコードのツールは, 同じクライアントセッションで 60 秒間許可ダイアログを再表示せず, 理由を示し AutoJs6 のアクセシビリティサービスを有効にするか 60 秒後に再試行するよう促すエラーをすぐに返します (以前は呼び出すたびにダイアログが再表示されました). その間にアクセシビリティサービスを有効にするか, 別の経路で許可を得ると待機は終わります. screen_capture のツール説明に, 許可後のプロジェクションはドロワーの "MCP サーバー" スイッチをオフにするか画面キャプチャ通知の "停止" をタップするまで維持されることを明記しました

#### v1.3.1

_2026/11/20_

- `改善` プラグインのアイコンから緑色の背景を取り除き, 元の図案はそのままに, 図案の色がライトテーマとダークテーマに合わせて変わるように
- `改善` リリース履歴のページをバージョンごとに展開, 折りたたみできる: 折りたたむと日付と分類ごとの項目数を表示し, 展開すると分類名を一度だけ示してその下に項目を並べる; すべてまとめて展開, 折りたたみもでき, 開いたときは最新バージョンが展開され, サブタイトルにプラグイン名を表示する
- `改善` プラグインセンターの使い方の説明を, はじめに, 主な機能, 動作要件, よくある質問の 4 部構成に書き直しました
- `改善` 設定ページ右上のメニューに "共通設定ページを開く" を追加し, AutoJs6 にある本プラグインの共通設定ページを開けるようにしました (AutoJs6 6.8.1 以降が必要, それより前のバージョンではこのメニュー項目は表示されません)
- `依存関係` Jetpack Compose BOM バージョン 2026.09.00 と androidx.activity:activity-compose バージョン 1.12.2 を追加 (リリース履歴のページ)

#### v1.3.0

_2026/11/05_

- `ヒント` AutoJs6 と一緒に設定をエクスポート, インポートするには AutoJs6 6.8.1 以降 (未公開) が必要です. それより前の AutoJs6 では, このバージョンは 1.2.0 と同じように使えます
- `機能` プラグインの設定を AutoJs6 の設定と一緒にエクスポート, インポートできるようになり, 機種変更や再インストールのあとに設定し直す必要がなくなりました: ポート, 待ち受け範囲 (この端末のみ / LAN), 開発者モード, 追加で許可するホスト名, LAN アクセスの通知, アイドル時の自動停止, 各ツールグループとプラグインツールのスイッチ, root Shell と共有ストレージ読み取りのスイッチ, アクセストークンとペアリング済みのクライアントが含まれます. トークンとペアリングの記録を含むため, エクスポート時にこのプラグインは既定で選択されず, 選択すると AutoJs6 がこの部分を暗号化して保存します (別の端末でインポートするには, エクスポート時にパスワードを設定してください). インポートした設定はすぐに反映され, インポートしたペアリングは既存の一覧に追加されます. サーバーの実行中にポート, 待ち受け範囲, 開発者モード, ホスト名が変わったときは, プラグインがサーバープロセスを自ら再起動し, AutoJs6 がサーバーを開き直します (そのときペアリング確認ダイアログが開いていれば, 次にサーバープロセスが起動したときに反映されます)
- `依存関係` common-plugin-api ローカルモジュールを 1.1.0 に更新 (出典: AutoJs6 ホストビルド 8fe6d154f9, ハッシュ固定), 設定のエクスポートとインポート用
- `依存関係` org.json バージョン 20231013 を追加 (JVM テストのみ)

##### さらに詳しいリリース履歴

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-ja.md)

******

### ビルドと検証

******

このセクションはソースからプラグインをビルドしたい開発者向けです. 通常のユーザーは Releases ページのビルド済み APK をインストールするだけで済みます.

デバッグ APK をビルドする:

```powershell
.\gradlew.bat :app:assembleDebug
```

JVM ユニットテストを実行し, インストルメンテーションテスト APK をビルドする:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

リリース APK をビルドする:

```powershell
.\gradlew.bat :app:assembleRelease
```

リリース成果物を収集し, ファイル名にバージョンと CRC32 ダイジェストを追加する:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

多言語ドキュメントのソースと生成物が同期していることを検証する (CI でも実施):

```powershell
py .python\generate_markdown.py --check
```

ビルドには JDK 21 以降と Android SDK 37 が必要です. Gradle とプラグインのバージョンは `version.properties` と `io.github.supermonster003.autojs6-platform-versions` で一元管理されます.

******

### ローカライズとドキュメント生成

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

`.readme/` と `.changelog/` の言語 JSON ファイルが README, プラグインセンターの説明, 変更履歴の唯一のソースです. 常にこれらの JSON ソースを編集して `py .python/generate_markdown.py` を再実行してください. 生成された README, `plugin_instruction.md`, 変更履歴は手で編集しません. `py .python/generate_markdown.py --check` を実行するとすべての生成物を検証できます.

******

### ライセンス

******

プロジェクトのコードは [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE) の下で提供されます. サードパーティのコンポーネントとそのライセンスは [サードパーティ通知](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md) に記載しています.

******

### リンク

******

- AutoJs6 プロジェクト: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 ドキュメント: https://supermonster003.github.io/AutoJs6-Documentation
- Model Context Protocol 仕様: https://modelcontextprotocol.io
- サードパーティ通知: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
