<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap-night/ic_plugin_center.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/res/mipmap/ic_plugin_center.png?raw=true" alt="autojs6-plugin-mcp-server-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>يتيح أتمتة الجهاز لوكلاء الذكاء الاصطناعي عبر Model Context Protocol</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-MCP-Server?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-MCP-Server?color=534BAE&label=License"/></a>
  </p>
</div>

******

### اللغات

******

يدعم README.md الحالي اللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالي

******

### مقدمة

******

يحول MCP Server جهاز Android الذي يعمل عليه AutoJs6 إلى خادم [Model Context Protocol](https://modelcontextprotocol.io). يتصل وكلاء الذكاء الاصطناعي على الحاسوب, مثل Claude Code أو Cursor أو MCP Inspector, بالهاتف عبر USB أو Wi-Fi ويستخدمون الأدوات لتشغيل البرامج النصية, وقراءة السجلات, وفحص شجرة عقد إمكانية الوصول, والنقر والكتابة, والتقاط لقطات الشاشة, والتعامل مع الملفات والتطبيقات. وعند تثبيت إضافات AutoJs6 المطابقة يمكنها أيضا قراءة النصوص والرموز الشريطية على الشاشة أو في الصور, والبحث عن الصور والألوان, وتحويل الصينية إلى بينيين, وقراءة معلومات الوسائط. يمكن للإضافات أيضا أن تصف أدواتها بنفسها (مثل التحويل بين الصينية المبسطة والتقليدية), ويقدمها MCP Server في مجموعة لكل إضافة.

يعمل الخادم داخل عملية المكون الإضافي الخاصة ويتم الوصول إليه عبر نقطة نهاية Streamable HTTP واحدة. يسلم AutoJs6 المكون الإضافي وسيط قدرات عبر Binder, لذا ينفذ المضيف كل استدعاء أداة بصلاحياته ومحركاته وخدمة إمكانية الوصول الحالية; ولا يكرر المكون الإضافي وظائف المضيف أبدا.

******

### الحالة

******

الإصدار 1.4.0: 39 أداة مدمجة (35 مفعلة افتراضيا) و 8 أدوات لقدرات الإضافات, موارد وقوالب MCP, مفتاح في قائمة AutoJs6 وصفحة إعدادات للإضافة. يتطلب AutoJs6 6.8.0 (البناء 5298) أو أحدث; تظهر أدوات قدرات الإضافات فقط عند تثبيت إضافة AutoJs6 المطابقة وتفعيلها, وتبقى أدوات قدرات الإضافات والسكربتات المسجلة مخفية على المضيفات التي لا تدعمها, كما تحتاج موارد autojs6://docs/ الاختيارية إلى إضافة AutoJs6 Offline Docs ومضيف يملك طرق التمرير. تدرج الأدوات التي تصفها إضافات AutoJs6 بنفسها (مثل opencc_convert من 3-Hanzi CC) إضافة إلى ذلك, في مجموعة لكل إضافة, مع AutoJs6 6.8.0 أو أحدث. يسجل التقدم والأدلة في [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md).

******

### الميزات

******

توفر الإضافة القدرات التالية:

- إعدادات الهاتف لحالة الخادم وUSB والمنفذ والشبكة المحلية وعرض الرمز ونسخه وتغييره وإلغاء الاقتران ومجموعات الأدوات وصلاحيات root ووضع المطور وإعدادات Claude Code / Cursor / Codex / VS Code / HTTP القابلة للنسخ (وكرمز QR أيضا) وسجل الإصدارات مع مظهر AutoJs6. تغييرات الشبكة تعيد تشغيل المستمع, وتطبق الرموز والأذونات فورا. نوافذ الأسرار تمنع لقطات الشاشة. تجمع بطاقة "الاتصال" في الأعلى مفتاح "السماح باتصالات الشبكة المحلية" وعناوين الشبكة المحلية الحالية و"نسخ إعدادات العميل", وتوفر بطاقة "أذونات الأدوات" "السماح بالكل" و"استعادة الافتراضيات".
- تنفيذ البرامج النصية: تشغيل JavaScript من نص أو من ملف داخل AutoJs6, وعرض المحركات وإيقافها, وقراءة مخرجات وحدة التحكم الأخيرة.
- واجهة إمكانية الوصول: تفريغ شجرة العقد بتنسيق نصي مضغوط, والعثور على العقد بصيغة محددات AutoJs6, والنقر, والضغط المطول, والتمرير, وتعيين النص, والضغط على المفاتيح العامة مثل رجوع والشاشة الرئيسية.
- مجموعة لقطات الشاشة (P3.3): تعيد screen_capture صور MCP مع القص وscale أو maxWidth وتنسيقات JPEG / PNG / WebP والتحكم في الجودة. الإعداد الافتراضي JPEG بجودة 70 وضلع أطول 1280 px. عند تجاوز base64 حجم 4 MiB تنخفض الجودة أو الأبعاد مع بيان التعديلات في البيانات الوصفية. تعرض screen_state حالة الشاشة والأبعاد والاتجاه والكثافة. يتطلب البديل MediaProjection إصدار AutoJs6 مبنيا في 2026-09-13 أو بعده وموافقة على الهاتف تعيد جلسة المضيف استخدامها. مع annotate: true ترسم مراجع #n الخاصة بآخر ui_dump على الصورة (إطار وتسمية لكل عقدة) لمطابقتها مع ما يظهر على الشاشة.
- أدوات مجلد العمل (P3.4): files_list / stat / read / write / mkdir / rename / delete, و editor_open بسطر وعمود يبدأ ترقيمهما من 1, و app_launch / list, و clipboard_get / set, و device_ensure_accessibility, و toast, و shell_exec. القراءة الثنائية تعيد base64 بحد أقصى 1 MiB للبيانات الأصلية. تخضع الكتابة أيضا لميزانية طلب المضيف (عادة 96 KiB بما فيها ترميز JSON). الحذف و Shell معطلان افتراضيا; يتطلب root أيضا allowShellRoot ومنح shell.root من المضيف. يلزم بناء المضيف المطابق لـ P3.4.
- توفر موارد MCP (P3.5) ملفات العمل للقراءة فقط, وتصفح أمثلة المضيف, والتوثيق دون اتصال عند تثبيت مكون AutoJs6 Offline Docs الإضافي, ومعلومات الجهاز, ومخرجات وحدة التحكم الأخيرة, مع احترام الاقتران وإعدادات المجموعات. تتضمن قراءة النص والبيانات الثنائية معلومات الاقتطاع. توفر القوالب write_autojs6_script و automate_task و debug_selector إرشادات بالإنجليزية والصينية, مع استخدام الإنجليزية للغات الهاتف الأخرى.
- أدوات قدرات الإضافات: التعرف على النصوص OCR, والتعرف على الرموز الشريطية, والبحث عن الصور والألوان OpenCV, والتحويل إلى بينيين Pinyin و Pinyin4j, ومعلومات الوسائط MediaInfo. تظهر كل أداة فقط عند تثبيت إضافة AutoJs6 المطابقة وتفعيلها, ويتلقى العملاء إشعارا بتغير قائمة الأدوات بعد تثبيت إضافة أو إزالتها أو تعطيلها. يعمل التعرف على الشاشة (image هي "screen", ويتشارك مع screen_capture حد 30 لقطة في الدقيقة) أو على الصور في دليل العمل, ولا تغادر الصور الهاتف; وعند تفعيل "السماح بقراءة التخزين المشترك" يمكن أيضا قراءة الملفات في أماكن مثل الصور والتنزيلات. يعرض device_info حالة كل عائلة إضافات مع تلميح للتثبيت.
- السكربتات المسجلة: يعرض script_catalog السكربتات التي سجلتها للنماذج بتعليق @agent أو في project.json (الوصف والمعاملات ومستوى الخطورة وما إذا كان يلزم السؤال أولا), ويشغل script_registered_run سكربتا بوسائط يتحقق منها وفق معاملاته المسجلة ويعيد القيمة التي أبلغ عنها السكربت. تمرر الخطورة ومتطلبات التأكيد إلى العميل, الذي يطلب موافقتك قبل تشغيل مثل هذا السكربت.
- أدوات تصفها الإضافات بنفسها: تظهر الأدوات التي تعلنها إضافات AutoJs6 (الاسم والوصف وصيغة الوسائط ومستوى الخطورة يكتبها مؤلف الإضافة, مثل opencc_convert من 3-Hanzi CC) في قائمة الأدوات في مجموعة لكل إضافة, ويتحقق AutoJs6 من الوسائط وفق الصيغة المعلنة. في "أدوات الإضافات" ضمن الإعدادات تكون الإضافات الرسمية مفعلة افتراضيا, أما إضافات الطرف الثالث فتمنح الإذن أولا في مركز إضافات AutoJs6 ثم تفعل يدويا; والأدوات التي تكتب أو تحذف أو تتصل بالشبكة تحتاج أيضا إلى المفتاح الثاني لمجموعتها. وسائط الصور تقبل "screen" (تتشارك حد لقطات الشاشة مع screen_capture) أو مسارا, والملفات التي تنتجها الأداة تكتب في plugin-outputs داخل مجلد العمل بامتداد يطابق صيغتها الفعلية وتعاد مساراتها (يحدد outputPaths المكان ولا يستبدل ملفا موجودا), مع معاينة للصور حتى 1 MiB; ويعرض الحقل pluginTools في device_info حالة كل إضافة ومفاتيحها.
- مسارات الاتصال: USB عبر `adb forward`, والشبكة المحلية بتفعيل صريح, وجسر stdio على جانب الحاسوب للعملاء الذين لا يملكون نقل HTTP.
- الأمان: رمز bearer قابل للتدوير, وتأكيد الاقتران على الهاتف عند أول استخدام, ومفاتيح تبديل للأدوات حسب المجموعة; ولا يستمع الخادم افتراضيا إلا على واجهة الاسترجاع المحلي. يمكن لاتصالات الشبكة المحلية الاستغناء عن الرمز, وعندها يؤكد كل حاسوب على الهاتف حسب اسم العميل وعنوان IP; أما اتصالات الاسترجاع المحلي فتحتاج إلى الرمز دائما.
- أداة MCP device_start_remote_server لتشغيل وضع خادم AutoJs6 على الهاتف (TCP 7347), مع إرجاع حالة الاستماع وعدد الاتصالات والحفاظ على الاتصالات الحالية عند تكرار الاستدعاء; تتطلب مضيفا يدعم هذه الميزة وتطلب منح إذن الشبكة المحلية على الهاتف عند غيابه.

******

### الأدوات

******

الجدول أدناه مولد من لقطة كتالوج أدوات الإضافة (`app/src/test/resources/tool-catalog.snapshot.json`); الأوصاف هي النصوص الإنجليزية التي يتلقاها العملاء, ويمكن إيقاف كل مجموعة من صفحة الإعدادات:

| الأداة | المجموعة | الافتراضي | الوصف |
|---|---|---|---|
| `device_ping` | `device` | مفعل | Confirms that the AutoJs6 MCP Server plugin is reachable and returns its version, the device model, the Android API level, and the device time. |
| `device_info` | `device` | مفعل | Returns the device build, screen, battery, memory, AutoJs6 host version and process, accessibility service state, screen state, locale, and time zone as AutoJs6 reports them (schema autojs6-bridge-device-info-v1). No hardware identifiers. With AutoJs6 6.8.0 or later, plugins lists the plugin families (OCR, barcode, OpenCV, Pinyin, Pinyin4j, MediaInfo, offline docs) as available, not_installed, disabled or incompatible, the tools each brings and what to do in the AutoJs6 plugin center, so you can tell the user which plugin to install. |
| `script_run` | `script` | مفعل | Runs JavaScript source in AutoJs6 (its Rhino engine with the full AutoJs6 API) and by default waits for it to finish. Use it for automation steps: toasts, UI actions, file work, app launches. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_run_file` | `script` | مفعل | Runs a script file that already exists on the device (AutoJs6 picks the engine from the suffix) and by default waits for it to finish. The result carries executionId, status (finished, error, running), durationMs, the exception with its line when the script threw, and the newest console lines. A script still running after the wait keeps running: script_stop stops it, script_list shows it, console_tail follows its output. |
| `script_stop` | `script` | مفعل | Stops one running AutoJs6 script by the executionId that script_run, script_run_file, or script_list reported. |
| `script_stop_all` | `script` | مفعل | Stops every script AutoJs6 is running, including ones started on the phone, and returns how many were stopped. |
| `script_list` | `script` | مفعل | Lists the scripts AutoJs6 is running or starting, with executionId, name, path, working directory, state, and uptime. |
| `console_tail` | `script` | مفعل | Returns the newest lines of the AutoJs6 console, which every script shares; optionally only entries after sinceId or at least a level. nextSinceId in the result continues from where this call ended. |
| `script_catalog` | `script` | مفعل | Lists the scripts the user registered for models in the AutoJs6 working directory (a script with an @agent JSDoc header, or a project with an agent object in project.json): id, path, description, parameter schema, the result it reports, risk (readonly, normal, sensitive), confirm (never, before-run) and timeout. query filters by id, description, tags and examples. Run one with script_registered_run; before running a script whose confirm is before-run or whose risk is sensitive, ask the user. Needs AutoJs6 6.8.0 or later. |
| `script_registered_run` | `script` | مفعل | Runs a script from script_catalog with arguments that AutoJs6 checks against the script's registered parameters (defaults filled in, unknown names refused), waits for it and stops it after its registered timeout (timeoutMs may only shorten it). Give id, or path when several scripts share an id. Returns the status (finished, error, stopped, timeout), the value the script reported with ai.agent.result, and the newest console lines. A registered script can act on the phone like script_run; ask the user first when its catalog entry says confirm before-run or risk sensitive. Needs AutoJs6 6.8.0 or later. |
| `ui_dump` | `ui` | مفعل | Dumps the accessibility node tree of the active window as compact text: one node per line with a #n reference, an indent per depth, the short class name, the state markers that apply (clickable, long_clickable, checkable, checked, scrollable, editable, focused, selected, !enabled, hidden), the text in quotes, desc=, id= (the full resource id), and the position (bounds [l,t][r,b] for a node with children, c=(x,y) for a leaf). Pass a #n reference as nodeRef to ui_click, ui_long_click, ui_set_text, or ui_scroll: AutoJs6 keeps the newest 8 dumps (snapshotId) and finds the node again when acting, so a reference works until the window changes or the node moves or changes. Call it before acting and again after the screen changed. format json returns the nodes as objects with every flag and format xml the uiautomator-style export; neither has references. |
| `ui_find` | `ui` | مفعل | Finds the nodes of the active window that match every condition of the selector, optionally waiting up to timeoutMs for the first match, and returns up to limit of them with bounds, center, and a selector that pins each node (pass it as selector to the action tools). An empty count is not an error; ui_explain_selector tells which condition fails. |
| `ui_current_window` | `ui` | مفعل | Returns the package and activity in the foreground, whether the AutoJs6 accessibility service is available, and the accessibility windows with their type, title, bounds, and focus. |
| `ui_explain_selector` | `ui` | مفعل | Explains why a selector matches or not: evaluates its conditions one by one over the active window and reports how many nodes pass each step cumulatively, the first failing condition, the matches, and the near misses. Use it when ui_find returns nothing. |
| `ui_wait_for` | `ui` | مفعل | Waits until a node matching the selector appears (default) or disappears, polling the active window every 0.5 s for up to timeoutMs, and answers TIMEOUT when the state is not reached; an appeared node comes with a selector that pins it. Use it after an action that opens a screen or dismisses a dialog. |
| `ui_click` | `ui` | مفعل | Clicks a node given by nodeRef (a #n reference from the last ui_dump), by selector (the first match in pre-order), or by x and y (a coordinate tap, allowed only while the ui_gesture group is enabled). The accessibility click climbs to the nearest clickable ancestor when the node itself is not clickable. Returns the node it acted on. Give nodeRef or selector, not both. |
| `ui_long_click` | `ui` | مفعل | Long-presses a node given by nodeRef or selector (the accessibility long click climbs to the nearest node that accepts it), or by x and y as a 700 ms press at that point (allowed only while the ui_gesture group is enabled). Give nodeRef or selector, not both. |
| `ui_set_text` | `ui` | مفعل | Sets the text of an editable node (an EditText, marked editable by ui_dump) given by nodeRef or selector; append adds to the current text instead of replacing it and needs a selector. Works without focus or the keyboard; ACTION_FAILED means the node is not editable or not enabled. Give nodeRef or selector, not both. |
| `ui_scroll` | `ui` | مفعل | Scrolls a node given by nodeRef or selector, or the first scrollable node of the window when neither is given: forward, down, and right move towards the end, backward, up, and left towards the start; times repeats the step. performed counts the steps the node accepted, fewer than requested means it reached the end. Give nodeRef or selector, not both. |
| `ui_press_key` | `ui` | مفعل | Presses a global key through the accessibility service: back, home, recents, notifications (opens the notification shade), quick_settings, power_dialog, or lock_screen (Android 9 or later). |
| `ui_swipe` | `ui_gesture` | معطل | Swipes one finger from (x1, y1) to (x2, y2) in device pixels over durationMs; take the coordinates from ui_dump bounds or a screenshot. Part of the ui_gesture group, which is off by default. |
| `ui_gesture` | `ui_gesture` | معطل | Performs a free-path one-finger gesture through the given points over durationMs (at most 10 s): the first point is the touch down, the last the lift. Part of the ui_gesture group, which is off by default. |
| `screen_capture` | `screen` | مفعل | Capture the phone screen as an MCP image with dimensions, size, duration and capture source. Uses accessibility on Android 11+ and falls back to MediaProjection, which requires consent on the phone the first time; the projection then stays on without further prompts until the MCP Server switch in the AutoJs6 drawer is turned off or Stop is tapped on the screen capture notification (AutoJs6 6.8.1+), so disconnecting does not end it. After a denied or unanswered consent this MCP session gets an error at once for 60 s instead of another dialog. Defaults to JPEG quality 70 and a longest edge of 1280 pixels. Choose scale or maxWidth to override the size. Images above the 4 MiB base64 limit are retried at lower quality or smaller dimensions; metadata reports adjustments. With annotate the #n references of the newest ui_dump are drawn on the image. At most 30 captures per minute per client; a RATE_LIMITED result names the wait in retryAfterMs. |
| `screen_state` | `screen` | مفعل | Read whether the screen is on, its current width and height, orientation, rotation, and density. Does not request screen capture consent. |
| `files_list` | `files` | مفعل | Lists workspace files with metadata. Results are bounded and report truncation. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. A shared storage listing answers absolute paths and its root. |
| `files_stat` | `files` | مفعل | Returns existence, type, size, and modification time of a workspace path. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |
| `files_read` | `files` | مفعل | Reads up to 1 MiB. Use encoding base64 for binary data; encoding, bytes, totalBytes, and truncated identify the representation and limit. |
| `files_write` | `files` | مفعل | Writes UTF-8 text and refreshes the host explorer. Content is limited to 1 MiB and the negotiated Binder request budget (normally 96 KiB including JSON escaping); oversized calls fail before writing. |
| `files_mkdir` | `files` | مفعل | Creates a workspace directory and missing parents, then refreshes the host explorer. |
| `files_rename` | `files` | مفعل | Moves a workspace file or directory to another workspace path and refreshes the host explorer. |
| `files_delete` | `files_delete` | معطل | Deletes a workspace entry. The separate files_delete group is off by default. The workspace root cannot be deleted. |
| `editor_open` | `files` | مفعل | Opens a workspace file in the AutoJs6 editor at a one-based line and column. Lines outside the file are ignored by the editor. |
| `app_launch` | `device` | مفعل | Opens an installed Android application. Provide exactly one of packageName or appName. |
| `app_list` | `device` | مفعل | Lists up to 1000 Android applications visible to AutoJs6, optionally matching a package name or label. Android package visibility restrictions apply. |
| `clipboard_get` | `device` | مفعل | Reads clipboard text (up to 64 KiB). Android may restrict clipboard access while AutoJs6 is in the background. |
| `clipboard_set` | `device` | مفعل | Replaces clipboard text, including an empty string to clear it. |
| `device_ensure_accessibility` | `device` | مفعل | Asks AutoJs6 to enable its accessibility service using its configured secure-settings, root, or Shizuku strategy. Waits up to 10 s for an operational service; failure includes manual activation guidance. |
| `device_start_remote_server` | `device` | مفعل | Starts AutoJs6 server mode on the phone (TCP port 7347) for the AutoJs6 VS Code extension to connect over LAN or adb forward. This opens the remote script and file-control listener, separate from the MCP endpoint. Returns only after the listening socket opens; an already running server and its clients are kept. No accessibility or root permission is needed. On Android 17+ grant local network / nearby devices access to AutoJs6 on the phone first; the MCP plugin's permission is separate. The server stays on after this call or MCP disconnects; stop it with AutoJs6's Server mode drawer switch. Available only with a host that grants app.startRemoteServer. |
| `toast` | `device` | مفعل | Shows a short Android toast on the phone. |
| `shell_exec` | `shell` | معطل | Runs an Android shell command in the host workspace. The shell group is off by default; root also requires the separate allow root switch and a shell.root host grant. Reports exit code, timeout, stdout, stderr, and truncation. maxOutputBytes bounds stdout and stderr together. |
| `ocr_recognize` | `ocr` | مفعل | Recognize text on the phone screen or in an image file on the phone with an installed AutoJs6 OCR plugin (ML Kit, Paddle OCR or Rapid OCR). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. region crops before recognition, in screen pixels or file pixels. engine picks the OCR plugin; auto takes the first enabled one in ML Kit, Paddle, Rapid order. Returns the recognized lines as text and, as structured content, items with text, confidence and bounds (file bounds are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot is taken and recognized inside AutoJs6; no image leaves the phone. A first Paddle call loads its model and can take tens of seconds; timeoutMs defaults to 60 s. This tool exists only while an OCR plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `barcode_detect` | `barcode` | مفعل | Detect barcodes and QR codes on the phone screen or in an image file on the phone with the AutoJs6 ML Kit Barcode plugin. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory for an image file. formats limits the symbologies (all by default); region crops before detection, in screen pixels or file pixels. Returns one line per code (format and raw value) and, as structured content, items with rawValue, displayValue, format, valueType, bounds and cornerPoints (file coordinates are in the file's own pixels even when AutoJs6 downscaled the image to read it). The screenshot stays inside AutoJs6; no image leaves the phone. This tool exists only while the barcode plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_image` | `opencv` | مفعل | Find where a smaller template image appears on the phone screen or in an image file on the phone (OpenCV template matching through the AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory; template is the path of the image to look for, at the same pixel scale as image (for the screen, cut from a full-resolution screenshot). threshold is the lowest similarity accepted (0..1); region limits the search, in screen pixels or file pixels; maxResults caps the matches, best first and without overlaps. Returns bounds, center and score of each match; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_color` | `opencv` | مفعل | Find the first pixel of a color on the phone screen or in an image file on the phone (AutoJs6 OpenCV plugin). image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is #RRGGBB or #RGB; threshold is the difference allowed in each of the red, green and blue channels; region limits the search, in screen pixels or file pixels. Pixels are searched row by row from the top left. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `opencv_find_multi_colors` | `opencv` | مفعل | Find the first point whose color matches and whose neighbors at given offsets match their colors too (multi-point color search, AutoJs6 OpenCV plugin), on the phone screen or in an image file on the phone. image is "screen" for the current screen, or a POSIX path relative to the AutoJs6 working directory. color is the color of the point itself (#RRGGBB or #RGB); points lists the neighbors as {x, y, color}, with x and y relative to that point in the pixels of image. threshold is the difference allowed in each RGB channel for color and the average difference allowed for the neighbors; region limits where the point may lie. Returns found and the point; screen coordinates are device pixels. This tool exists only while the OpenCV plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. Reading the screen counts against the limit of 30 screenshots per minute per client that screen_capture also uses. |
| `pinyin_convert` | `pinyin` | مفعل | Convert Chinese text to Hanyu Pinyin with the AutoJs6 Pinyin plugin, which reads whole words from a phrase dictionary, so a character with several readings usually gets the one its word needs ("银行" -> yín háng); segment (on by default) splits longer text into words before the lookup. Readings come from the dictionary, so names and rare words can differ from usage. style picks the output (tone marks by default, tone2 / to3ne with digits, normal without tones, initials, first_letter); mode surname or place_name uses the readings of names; heteronym lists every reading of each character. Returns the pinyin as text, readings joined by spaces and alternatives by \|, and the rows as structured content. For other romanizations (Wade-Giles, Yale, ...) or the readings of single characters use pinyin4j_convert. This tool exists only while the Pinyin plugin is installed and enabled in AutoJs6. |
| `pinyin4j_convert` | `pinyin4j` | مفعل | Romanize Chinese text character by character with the AutoJs6 Pinyin4j plugin. Unlike pinyin_convert it looks at each character alone, without word context, so a character with several readings gets its first dictionary reading; in return it offers other romanizations (romanization: hanyu, tongyong, wade_giles, mps2, yale, gwoyeu) and, with allReadings, every reading of each character. For hanyu, tone chooses tone marks (default), tone numbers or none, and case lower or upper; other romanizations do not take tone or case. Returns the readings joined by separator (a space by default) as text, and one row per character as structured content. This tool exists only while the Pinyin4j plugin is installed and enabled in AutoJs6. |
| `mediainfo_read` | `mediainfo` | مفعل | Read the technical details and tags of an audio, video or image file on the phone with the AutoJs6 MediaInfo plugin: container format, duration, bit rates, codecs, resolution, frame rate, channels, sampling rate, title, artist and more. path is a POSIX path relative to the AutoJs6 working directory. Returns one summary line per track as text and every field of every track (general, video, audio, text, image, menu, other) as structured content; report adds the full MediaInfo text report. Values are MediaInfo's display strings ("5 min 3 s", "1 920 pixels"). This tool exists only while the MediaInfo plugin is installed and enabled in AutoJs6. While "Allow reading shared storage" is switched on in the MCP Server settings on the phone, absolute paths in shared storage (such as /storage/emulated/0/DCIM/...) are accepted too, read-only; Android/data and Android/obb never are. |

******

### الاستخدام

******

1. ثبت ملف APK للمكون الإضافي من [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) على جهاز يحتوي على AutoJs6 بالبنية 5298 (6.8.0) أو أحدث.
2. افتح مركز المكونات الإضافية في AutoJs6, وتأكد من التعرف على `MCP Server`, ثم فعله. تجتاز حزم الإصدار الرسمية التحقق من التوقيع تلقائيا.
3. شغل MCP Server من قائمة AutoJs6. اضغط مطولا على عنوانه لفتح الإعدادات, أو استخدم إعداداته في مركز الإضافات. انسخ إعداد عميل الكمبيوتر.
4. على الحاسوب, نفذ `adb forward tcp:9637 tcp:9637` ووجه عميل MCP إلى `http://127.0.0.1:9637/mcp` مع استخدام الرمز كبيانات اعتماد bearer.
5. أكد طلب الاقتران الأول على الهاتف. أوقف الخادم من القائمة أو الإعدادات أو الإشعار عند الانتهاء.

> مفتاح MCP Server مع إرشادات التثبيت والتنشيط والتفويض والتوافق, ومزامنة الإيقاف من الإشعار وحفظ الإعدادات عند إعادة الاتصال, وفتح الإعدادات بعد فحص الإذن من القائمة ومركز الإضافات. يستعيد الخادم المفعّل عند فتح AutoJs6 إلا إذا أوقفه المستخدم أثناء غياب المضيف, دون بدء عند إقلاع الجهاز.

<p align="center">
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/drawer-en.png?raw=true" alt="مفتاح MCP Server في قائمة AutoJs6" width="300" />
  <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/images/readme/settings-en.png?raw=true" alt="صفحة إعدادات MCP Server" width="300" />
</p>

******

### إعداد العميل

******

يسجل Claude Code الخادم بأمر واحد; وتستخدم العملاء الأخرى نفس عنوان URL والترويسة في إعدادات MCP الخاصة بها:

```shell
adb forward tcp:9637 tcp:9637
claude mcp add --transport http autojs6 http://127.0.0.1:9637/mcp --header "Authorization: Bearer <token>"
```

شغل MCP Server من قائمة AutoJs6. اضغط مطولا على عنوانه لفتح الإعدادات, أو استخدم إعداداته في مركز الإضافات. انسخ إعداد عميل الكمبيوتر. أكد طلب الاقتران الأول على الهاتف. أوقف الخادم من القائمة أو الإعدادات أو الإشعار عند الانتهاء.

******

### مسارات الاتصال

******

USB: يربط الأمر `adb forward tcp:9637 tcp:9637` منفذ الهاتف بالكمبيوتر; مع عدة أجهزة أضف `-s <serial>` (اعرفه عبر `adb devices`), وتعمل المحاكيات بنفس الطريقة. إذا كان المنفذ مشغولا في أي جهة, غيره في صفحة الإعدادات ثم اربط المنفذ الجديد. تقدم بطاقة الاتصال أمر الربط الجاهز للنسخ.

الشبكة المحلية: فعل "السماح باتصالات الشبكة المحلية" في صفحة الإعدادات. تعرض الصفحة بعدها عناوين الهاتف الحالية (تتبع تغيرات Wi-Fi) وتذكرك بأن العميل يجب أن يكون على نفس الشبكة; شبكات الضيوف وعزل نقطة الوصول وجدار حماية الكمبيوتر هي العوائق المعتادة. تُميز طلبات الاقتران القادمة من الشبكة المحلية, ويذكرك إشعار يومي ما دام الخادم متاحا من الشبكة; يمكن إيقاف التذكير. على Android 17 أو أحدث, اسمح بالأجهزة القريبة قبل تفعيل هذا الملحق في مركز ملحقات AutoJs6. يمكنك أيضا إدارة إذن الشبكة المحلية من صفحة إعدادات الملحق. دون الإذن يبقى الملحق معطلا ويتم تخطي التشغيل التلقائي بصمت. يخص الإذن هذا الملحق وهو مستقل عن إذن AutoJs6. يوجد المفتاح والعناوين في بطاقة "الاتصال" أعلى صفحة الإعدادات (تظهر العناوين بالمنفذ المضبوط حتى والخادم متوقف, وتوضح ملاحظة ذلك عندما لا يكون الهاتف متصلا بشبكة محلية). اضغط "نسخ إعدادات العميل" واختر عميلا وعنوانا لنسخ إعداد جاهز; واحفظه في مكان آمن عندما يتضمن الرمز.

يستخدم المساران نفس الرمز ونفس الاقتران على الهاتف. العملاء الذين لا يملكون نقل HTTP يستخدمون جسر stdio الموصوف في قسم العملاء. استثناء: عند إيقاف "طلب رمز الوصول لاتصالات الشبكة المحلية" لا تحتاج اتصالات الشبكة المحلية إلى الرمز وتخلو منه الإعدادات المنسوخة لعنوان في الشبكة المحلية, لكن يجب تأكيد كل حاسوب على الهاتف أولا; أما اتصالات USB فتحتاج إلى الرمز دائما.

******

### العملاء

******

تنسخ صفحة الإعدادات تكوينا جاهزا مع الرمز الحقيقي لكل عميل أدناه; المقاطع هنا تستخدم `<token>` كعنصر نائب. يتواصل كل عميل عبر Streamable HTTP مع ترويسة Authorization, ويُؤكد أول استدعاء من عميل جديد على الهاتف. تم التحقق: Claude Code و Codex CLI و MCP Inspector و VS Code Copilot Chat و Cursor CLI و Claude Desktop (عبر الجسر); يستخدم بقية العملاء نفس العنوان والترويسة لكن المشرف لم يختبرهم بعد.

Claude Code: نفذ الأمر الموضح في "تكوين العميل" (تنسخه صفحة الإعدادات مع الرمز); بعدها يعرض `claude mcp list` الخادم `autojs6` بحالة Connected.

Cursor: أضف الإدخال أدناه إلى `mcp.json` (تقرأ واجهة سطر الأوامر `cursor-agent` الملف نفسه `~/.cursor/mcp.json`):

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

VS Code (Copilot Chat): نفذ الأمر `MCP: Open User Configuration` وادمج المحتوى أدناه في ملف `mcp.json` الذي يفتحه; المفتاح الأعلى هو `servers` وليس `mcpServers`, لذلك لا يصلح مقطع JSON العام كما هو. يطلب VS Code الرمز عند أول تشغيل للخادم ويحفظه في مخزن الأسرار بدلا من الملف (ينسخه زر "نسخ الرمز" في حوار "VS Code mcp.json" بصفحة الإعدادات):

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

Codex CLI: ضع الرمز في متغير البيئة `AUTOJS6_MCP_TOKEN` (تنسخ صفحة الإعدادات أمر PowerShell لذلك) وأضف الخادم إلى `config.toml`, أو نفذ `codex mcp add autojs6 --url <url> --bearer-token-env-var AUTOJS6_MCP_TOKEN`:

```toml
[mcp_servers.autojs6]
url = "http://127.0.0.1:9637/mcp"
bearer_token_env_var = "AUTOJS6_MCP_TOKEN"
```

MCP Inspector: وضع CLI لا يحتاج إعدادا إضافيا, وواجهة الويب تصل إلى الهاتف عبر وكيل Node الخاص بها. فعل وضع المطور في صفحة الإعدادات فقط عندما تتصل صفحة متصفح بنقطة النهاية مباشرة:

```shell
npx @modelcontextprotocol/inspector --cli http://127.0.0.1:9637/mcp --transport http --header "Authorization: Bearer <token>" --method tools/list
```

Cline و Gemini CLI والعملاء المشابهون: استخدم نفس العنوان والترويسة في تكوين MCP الخاص بها; تقدم صفحة الإعدادات مقطع JSON عاما مع `"type": "http"` (المفتاح الأعلى `mcpServers`).

Claude Desktop وغيره من عملاء stdio فقط: ثبت الجسر بالأمر `npm install -g autojs6-mcp-bridge`, وسجل `autojs6-mcp-bridge --serial <serial>` كخادم stdio مع وضع `AUTOJS6_MCP_TOKEN` في كتلة متغيرات البيئة (انظر [README الجسر](https://github.com/SuperMonster003/AutoJs6-MCP-Bridge) لمقاطع Claude Desktop و Claude Code). الجسر 0.1.1 (يتطلب Node.js 22 أو أحدث) يعمل مع الإضافة 1.0.1 وما بعدها ويمرر إصدار بروتوكول العميل كما هو ويفتح جلسة جديدة بنفسه عندما يعاد تشغيل المستمع على الهاتف (مع 0.1.0 لـ Node.js 18 أو أحدث كان يلزم حينها إعادة تشغيل الخادم في العميل); تم التحقق منه مع Claude Code 2.1.257 و Claude Desktop 2.9939 عبر stdio. على Windows يكون تشغيل `autojs6-mcp-bridge/dist/cli.js` المثبت عموميا عبر `node` أكثر موثوقية من تشغيله عبر `npx`.

******

### الأسئلة الشائعة

******

- 401 Unauthorized: الرمز مفقود أو مكتوب خطأ أو تم تدويره. انسخ التكوين مجددا من صفحة الإعدادات; بعد تدوير الرمز يحتاج كل عميل إلى القيمة الجديدة.
- يعرض VS Code طلب OAuth أو تسجيل عميل: عند خطأ الرمز يجرب VS Code أولا اكتشاف OAuth والتسجيل الديناميكي للعميل, بينما لا تقبل الإضافة إلا رمزها الثابت. ألغ الطلب, وامسح قيمة الإدخال التي حفظها VS Code, ثم أدخل الرمز مجددا وأعد تشغيل الخادم.
- انتهاء مهلة الاقتران: ينتظر أول استدعاء من عميل جديد نحو دقيقة حتى الضغط على السماح في الهاتف. افتح قفل الهاتف, واقبل مربع الحوار أو إجراء الإشعار, ثم كرر الاستدعاء. الرفض يبدأ فترة تهدئة قصيرة يسأل بعدها الاستدعاء التالي مجددا.
- ظهور PAIRING_REQUIRED أو غياب الأدوات على الشبكة المحلية بلا رمز: ما دام "طلب رمز الوصول لاتصالات الشبكة المحلية" متوقفا يرفض فورا كل طلب من حاسوب غير مقترن ما عدا فتح الاتصال (بما في ذلك سرد الأدوات), ويعرض الهاتف في الوقت نفسه طلب اقتران. اضغط السماح على الهاتف, ثم أعد الاتصال من العميل. تميز الاقترانات باسم العميل وعنوان IP, لذا يسأل مجددا عن الحاسوب الذي تغير عنوان IP الخاص به أو الذي اقترن سابقا بالرمز فقط.
- HOST_UNAVAILABLE: AutoJs6 غير مشغل أو جلسة الإضافة مغلقة. افتح AutoJs6, وأبق مفتاح الدرج مفعلا, وتحقق من حالة الاتصال في صفحة الإعدادات.
- أدوات قدرات الإضافات غير ظاهرة أو تعيد PLUGIN_UNAVAILABLE: إضافة AutoJs6 المطابقة غير مثبتة أو معطلة أو غير متوافقة, أو أن إصدار AutoJs6 قديم. استدع `device_info` لرؤية حالة كل عائلة إضافات وتلميحها; بعد تثبيت الإضافة أو تفعيلها في مركز المكونات الإضافية في AutoJs6 تتحدث قائمة الأدوات تلقائيا.
- لا تظهر أدوات الإضافة أو ترد بـ TOOL_DISABLED: يجب أولا منح إضافة الطرف الثالث الإذن في مركز إضافات AutoJs6, ثم تفعيل مجموعتها من "أدوات الإضافات" في الإعدادات; والأدوات التي تكتب أو تحذف أو تتصل بالشبكة تحتاج أيضا إلى المفتاح الثاني لتلك المجموعة. استدع `device_info` لرؤية حالة كل إضافة وتلميحها ضمن pluginTools.
- دليل العمل غير موجود: قد لا يكون AutoJs6 المثبت حديثا والذي لم يفتح قط قد أنشأ دليل عمله بعد (/sdcard/Scripts افتراضيا), وتشير أدوات الملفات و script_run إلى ذلك. أنشئ ذلك المجلد على الهاتف, أو اختر مجلدا موجودا في AutoJs6 من إعدادات > مستكشف الملفات > مسار دليل العمل.
- رفض الاتصال (`ECONNREFUSED`): مفتاح الدرج مغلق أو أن `adb forward` على الحاسوب لم يعد موجودا. إعادة تشغيل خادم adb (عند إعادة توصيل الجهاز أو عندما تعيد أداة أخرى تشغيل adb) تمسح كل التحويلات; نفذ `adb -s <serial> forward tcp:9637 tcp:9637` مجددا, أو دع الجسر ينشئ التحويل عبر `--serial` (يزيله عند الخروج).
- إمكانية الوصول معطلة: تحتاج أدوات `ui_*` والتقاط الشاشة إلى خدمة إمكانية الوصول في AutoJs6. استدع `device_ensure_accessibility` أو فعل الخدمة من إعدادات إمكانية الوصول في النظام.
- إذن التقاط الشاشة: ما دامت خدمة إمكانية الوصول معطلة (أو على Android 10 وما قبله), تستخدم `screen_capture` و `ocr_recognize` وأدوات الرموز الشريطية و OpenCV التي تقرأ الشاشة MediaProjection, فيظهر في المرة الأولى على الهاتف مربع حوار إذن التقاط الشاشة من AutoJs6. بعد السماح يبقى الإسقاط قائما (ويعرض AutoJs6 خلال ذلك إشعار التقاط الشاشة) ولا تسأل اللقطات التالية مجددا, إلى أن توقف مفتاح "خادم MCP" في الدرج, أو تنتهي عملية MCP Server, أو تضغط "إيقاف" في إشعار التقاط الشاشة (AutoJs6 6.8.1 وما بعده); قطع اتصال العميل وحده لا ينهيه. بعد الرفض, أو عدم الرد خلال دقيقة, تتلقى جلسة MCP نفسها لمدة 60 ثانية خطأ فوريا يوضح السبب بدلا من مربع حوار جديد: فعل خدمة إمكانية الوصول في AutoJs6 ثم أعد المحاولة (لا يحتاج التقاط الشاشة عندها إلى إذن على Android 11 وما بعده), أو أعد المحاولة بعد 60 ثانية.
- المنفذ مشغول: يبلغ الدرج عن `port_in_use`. غير المنفذ في صفحة الإعدادات واربط المنفذ الجديد عبر adb.
- تعذر الوصول عبر الشبكة المحلية: فعل الوصول من الشبكة المحلية, واستخدم عنوانا مدرجا في صفحة الإعدادات, وأبق الكمبيوتر والهاتف على نفس الشبكة دون عزل الضيوف, واسمح بالمنفذ في جدار حماية الكمبيوتر. توفير طاقة Wi-Fi في الهاتف يضيف بضع مئات من المللي ثانية لكل استدعاء.
- اختفى الخادم بعد إطفاء الشاشة: الهواتف التي تقيد استخدام البطارية للتطبيق (HyperOS و MIUI يفعلان ذلك افتراضيا للتطبيقات المثبتة يدويا) توقف الخدمة الأمامية بعد نحو دقيقة من إطفاء الشاشة على البطارية. عندها تعرض صفحة الإعدادات تحذيرا مع زر "إعدادات البطارية", فاختر هناك "بدون قيود" لـ MCP Server. كما أن خيار "الإيقاف التلقائي عند الخمول" (معطل افتراضيا) يوقف الخادم بعد الدقائق المختارة بدون طلبات ويترك إشعارا يوضح ذلك.
- تعذر الاتصال على Meizu Flyme: يحظر وضع "الخلفية الذكية" الافتراضي في Flyme اتصال AutoJs6 بـ MCP Server دون أي تنبيه, فعند تشغيل المفتاح في الدرج تظهر رسالة بتعذر الاتصال بالإضافة أو بأن النظام حظر الاتصال, ويتوقف مفتاح MCP Server في مركز المكونات الإضافية في AutoJs6 من تلقاء نفسه. في "مدير الهاتف (手机管家) > إدارة الأذونات (权限管理) > إدارة الخلفية (后台管理)" غير MCP Server إلى "السماح بالتشغيل في الخلفية" (允许后台运行); هذا إعداد خاص بـ MCP Server, ويمكن أن يبقى AutoJs6 على "الخلفية الذكية" (智能后台). ثم تحقق في مركز المكونات الإضافية في AutoJs6 من أن MCP Server مفعل وأعد تشغيل المفتاح في الدرج. في المرة الأولى (إذا لم يفتح MCP Server من قبل) فعله من مركز المكونات الإضافية في AutoJs6. تم الاختبار على Flyme 8; قد تختلف أسماء القوائم في الإصدارات الأخرى.
- ترفض Cursor CLI استدعاءات الأدوات: لا يشغل `cursor-agent` إلا الأدوات الموجودة في قائمة السماح, لذا في وضع الطباعة (`-p`) تُرفض أداة MCP غير المسموح بها محليا; لا يصل الطلب إلى الهاتف ولا يظهر طلب الاقتران. أضف `Mcp(autojs6:<اسم الأداة>)` لكل أداة إلى `permissions.allow` في `~/.cursor/cli-config.json`, مثل `Mcp(autojs6:device_info)`.

******

### الصلاحيات والأمان

******

يلتزم المكون الإضافي بحدود صريحة:

- نقاط دخول Binder وصفحة الإعدادات محمية بصلاحية التوقيع `org.autojs.permission.PLUGIN`, لذا لا يمكن إلا لـ AutoJs6 الوصول إليها; ومربع حوار الاقتران ومستقبله وصفحة سجل الإصدارات غير مصدرة. الخدمة الأمامية التي تستضيف المستمع هي الوحيدة التي تقبل adb (`android.permission.DUMP`), وهي مفتاح التشغيل / الإيقاف الخاص بالمطور.
- تستخدم صلاحية INTERNET فقط لمستمع HTTP الخاص بالمكون الإضافي; ولا يرسل المكون الإضافي أي طلبات صادرة ولا يجمع أي بيانات. لا يسمح بـ HTTP غير المشفر إلا نحو عناوين الحلقة المحلية عبر تكوين أمان الشبكة.
- يستمع الخادم افتراضيا إلى 127.0.0.1 فقط. يبقى الوصول من الشبكة المحلية معطلا حتى تفعله; وبعد التفعيل يبقى الرمز وتأكيد الاقتران وقائمة Host المسموح بها وحدود المعدل سارية على الشبكة المحلية, ويذكرك إشعار يومي ما دام مفعلا. والاستثناء هو مفتاح "طلب رمز الوصول لاتصالات الشبكة المحلية" (مفعل افتراضيا, ويطلب إيقافه تأكيدا ثانيا): ما دام متوقفا يتصل عملاء الشبكة المحلية بلا رمز (ولم يعد الرمز المرسل يفحص), ويؤكد كل حاسوب على الهاتف حسب اسم العميل وعنوان IP بدلا من ذلك, ويرفض كل طلب من حاسوب غير مقترن ما عدا initialize. أما اتصالات الاسترجاع المحلي (إعادة توجيه USB) والتطبيقات الأخرى في الهاتف فتحتاج إلى الرمز دائما. الخطر: يستطيع جهاز على الشبكة نفسها يستولي على عنوان IP لحاسوب مقترن ويستخدم اسم العميل نفسه أن ينتحل اقترانه, كما أن الاتصال يجري عبر HTTP غير مشفر, لذا لا توقفه إلا على شبكة موثوقة. ويحتفظ بالرمز أثناء ذلك ويستخدم من جديد بعد إعادة التفعيل, فلا يحتاج العملاء المضبوطون بالرمز إلى أي تحديث.
- على Android 17 أو أحدث, اسمح بالأجهزة القريبة قبل تفعيل هذا الملحق في مركز ملحقات AutoJs6. يمكنك أيضا إدارة إذن الشبكة المحلية من صفحة إعدادات الملحق. دون الإذن يبقى الملحق معطلا ويتم تخطي التشغيل التلقائي بصمت. يخص الإذن هذا الملحق وهو مستقل عن إذن AutoJs6.
- يأتي رمز الوصول من مصدر عشوائي آمن, ويغلف بمفتاح AES-GCM من Android Keystore ويحفظ في التخزين الخاص بالمكون الإضافي الذي لا ينسخ احتياطيا أبدا; والنسخ الاحتياطي ونقل الجهاز معطلان. تعرض صفحة الإعدادات آخر 4 أحرف فقط, وتمنع مربعات حوار الرمز الكامل لقطات الشاشة, وتوسم النسخ كحساسة في الحافظة.
- عند تصدير الإعدادات مع إعدادات AutoJs6 (AutoJs6 6.8.1 أو أحدث) يتضمن التصدير رمز الوصول والعملاء المقترنين: يترك AutoJs6 الإضافة غير محددة افتراضيا, وعند تحديدها يشفر جزءها من الأرشيف; احفظ الملف المصدَّر بعناية الرمز نفسه. يستبدل استيراد الأرشيف الرمز على الهاتف; وعلى العملاء الذين يستخدمون رمزا آخر الانتقال إلى الرمز المستورد.
- لا تحتوي السجلات أبدا على الرمز أو نصوص الطلبات أو محتويات الملفات أو لقطات الشاشة; يسجل المكون الإضافي أسماء الأدوات وأسماء العملاء وبصمات الرمز فقط. تم التحقق من ذلك عبر logcat على جهازين أثناء استدعاءات فعلية للملفات ولقطات الشاشة (docs/dev/p6-security-audit.md).
- تمر استدعاءات الأدوات عبر وسيط قدرات AutoJs6 ولا تتجاوز أبدا ما يسمح به للمضيف نفسه; وتبقى أوامر shell وحذف الملفات والإيماءات معطلة حتى تفعل مجموعاتها, ويحتاج shell بصلاحيات root إضافة إلى ذلك إلى مفتاح خاص وإذن من المضيف. قراءة التخزين المشترك (الصور والتنزيلات وغيرها) معطلة افتراضيا أيضا: لا تقرأ أدوات التعرف والوسائط والقائمة / الخصائص المسارات المطلقة فيه إلا عند تفعيل "السماح بقراءة التخزين المشترك", للقراءة فقط ودون Android/data أو Android/obb أبدا. يشغل "السماح بالكل" في بطاقة "أذونات الأدوات" كل ما سبق دفعة واحدة (بما في ذلك Shell بصلاحيات root وقراءة التخزين المشترك) بعد عرض خطر كل بند وطلب التأكيد, والإلغاء لا يغير شيئا. ويعيد "استعادة الافتراضيات" المجموعات المدمجة وهذين المفتاحين إلى قيمها الافتراضية دون المساس بأدوات الإضافات.
- يمكن إلغاء الاقترانات واحدا واحدا أو دفعة واحدة من صفحة الإعدادات; ويجب تأكيد العميل الملغى اقترانه على الهاتف مجددا قبل استدعاء الأداة التالي. تدوير الرمز يحتفظ بالاقترانات لكنه يقطع كل عميل ما زال يستخدم الرمز القديم.

احصل على المكون الإضافي فقط من صفحة [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/releases) الرسمية أو من مركز المكونات الإضافية في AutoJs6. قد تفشل الحزم من مصادر غير معروفة في التحقق من المضيف أو تحمل مخاطر حتى لو بدا رقم الإصدار متطابقا.

******

### واجهة المكون الإضافي

******

المعلومات التالية موجهة لمطوري مضيف AutoJs6 والمكونات الإضافية; يستخدم المضيف هذه المعرفات لاكتشاف المكون الإضافي والتفاوض على التوافق:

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

ينفذ `McpServerPluginService` عقد mcp-server-api للمضيف `org.autojs.plugin.mcp.server.api.IMcpServerPlugin` في العملية `:mcp_server` ويستجيب إلى `org.autojs.plugin.MCP_SERVER` (category `mcp-server`). يستجيب `McpServerPluginInfoService` إلى `org.autojs.plugin.INFO` باستخدام PluginInfo. يسمح `WakeActivity` للمضيف بتنشيط الإضافة.

******

### خارطة الطريق

******

تُسجَّل مراحل تطوير المكون الإضافي كقائمة قابلة للتحقق في ROADMAP.md, منظمة حسب المرحلة مع معايير القبول ومستويات الأدلة. القدرات المنفذة هي ما ورد أعلاه والبنود المؤشرة في ROADMAP; أما البنود غير المؤشرة مثل P8 (النفق العام و OAuth 2.1) فلم تُنفذ.

- [عرض ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/ROADMAP.md)

******

### سجل الإصدارات

******

#### v1.4.0

_2026/12/05_

- `تلميح` بعد إيقاف "طلب رمز الوصول لاتصالات الشبكة المحلية" يجب تأكيد كل حاسوب يتصل لأول مرة عبر الشبكة المحلية بالضغط على "سماح" في الهاتف (يُميَّز الحاسوب باسم العميل وعنوان IP, لذا يُسأل مرة أخرى عن الحاسوب الذي اقترن سابقًا بالرمز); وبعد التأكيد أعد الاتصال من العميل لتظهر الأدوات. أما الاتصال عبر USB (adb forward) فيحتاج إلى الرمز دائمًا
- `ميزة` تضم بطاقة "الاتصال" في أعلى صفحة الإعدادات الآن مفتاح "السماح باتصالات الشبكة المحلية" وعناوين الهاتف الحالية في الشبكة المحلية: تُعرض كل واجهات الشبكة, وتظهر العناوين بالمنفذ المضبوط حتى والخادم متوقف, وتوضح ملاحظة ذلك عندما لا يكون الهاتف متصلًا بشبكة محلية. ويتيح الزر الجديد "نسخ إعدادات العميل" نسخ إعداد جاهز للعميل والعنوان اللذين تختارهما; وعندما يتضمن الإعداد رمز الوصول تذكّرك الصفحة بحفظه في مكان آمن
- `ميزة` تضيف بطاقة "أذونات الأدوات" الزرين "السماح بالكل" و"استعادة الافتراضيات". يعرض "السماح بالكل" أولًا خطر كل بند (إيماءات الإحداثيات, وحذف الملفات, وأوامر Shell, وShell بصلاحيات root, وقراءة التخزين المشترك) ولا يشغّلها كلها إلا بعد التأكيد (ما زال Shell بصلاحيات root يحتاج إلى منح الإذن في AutoJs6); ويعيد "استعادة الافتراضيات" مجموعات الأدوات المدمجة وهذين المفتاحين إلى قيمها الافتراضية ويترك أدوات الإضافات كما هي
- `ميزة` مفتاح جديد "طلب رمز الوصول لاتصالات الشبكة المحلية", مفعّل افتراضيًا, ويطلب إيقافه تأكيدًا ثانيًا. وما دام متوقفًا تستطيع حواسيب الشبكة المحلية الاتصال بلا رمز (ولم يعد الرمز المرسل يُفحص), لكن يجب تأكيد كل حاسوب في الهاتف أولًا, ويُرفض كل طلب من حاسوب غير مقترن ما عدا فتح الاتصال; أما اتصالات USB (الاسترجاع المحلي) والتطبيقات الأخرى في الهاتف فتحتاج إلى الرمز دائمًا. وتخلو الإعدادات المنسوخة لعنوان في الشبكة المحلية حينئذ من الرمز. ويُحتفظ بالرمز أثناء ذلك ويُستخدم من جديد بعد إعادة تفعيل المفتاح, فلا يحتاج العملاء المضبوطون بالرمز إلى أي تغيير. ويُصدَّر المفتاح ويُستورد مع إعدادات الإضافة
- `إصلاح` عندما يختلف مظهر الإضافة عن مظهر النظام (مثل نظام فاتح والإضافة تتبع AutoJs6 الداكن) كانت شاشة البدء عند التشغيل البارد تظهر أولا بوضع النظام ثم تنتقل إلى مظهر الإضافة. الآن تخبر الإضافة النظام بمظهرها, لذا تستخدمه شاشة البدء مباشرة في Android 12 والإصدارات الأحدث بدءا من التشغيل الثاني بعد التثبيت (في Android 11 والإصدارات الأقدم تبقى شاشة البدء تتبع النظام)
- `تحسين` عند قراءة إعدادات أذونات الأدوات يأخذ البند المفقود الآن قيمته الافتراضية الخاصة (كانت بعض البنود تُعد متوقفة من قبل); وبعد الترقية تبقى مفاتيح المجموعات كلها كما كانت
- `تحسين` بعد رفض إذن التقاط الشاشة على الهاتف أو عدم الرد عليه خلال دقيقة, لم تعد أدوات لقطة الشاشة و OCR والبحث عن الصور والرموز الشريطية التي تقرأ الشاشة تعرض مربع حوار الإذن مجددا لمدة 60 ثانية في جلسة العميل نفسها, بل تعيد فورا خطأ يوضح السبب ويقترح تفعيل خدمة إمكانية الوصول في AutoJs6 أو إعادة المحاولة بعد 60 ثانية (سابقا كان كل استدعاء يعرض مربع الحوار مجددا). تفعيل خدمة إمكانية الوصول أو الحصول على الإذن بطريقة أخرى خلال ذلك ينهي الانتظار. يذكر وصف أداة screen_capture الآن أن الإسقاط يبقى قائما بعد الإذن إلى أن يوقف مفتاح "خادم MCP" في الدرج أو يضغط "إيقاف" في إشعار التقاط الشاشة

#### v1.3.1

_2026/11/20_

- `تحسين` أُزيلت الخلفية الخضراء من أيقونة الملحق مع الإبقاء على الرسم الأصلي, وأصبح لونه يتبع السمتين الفاتحة والداكنة
- `تحسين` تُطوى صفحة سجل الإصدارات وتُوسَّع حسب الإصدار: يعرض الإصدار المطوي تاريخه وعدد العناصر في كل فئة, ويذكر الإصدار الموسَّع كل فئة مرة واحدة; يمكن توسيع جميع الإصدارات أو طيها دفعة واحدة, ويُفتح أحدث إصدار موسَّعا, ويعرض العنوان الفرعي اسم الإضافة
- `تحسين` إعادة كتابة تعليمات الاستخدام في مركز الإضافات في أربعة أقسام: البدء, والميزات الرئيسية, والمتطلبات, والأسئلة الشائعة
- `تحسين` تضيف القائمة في أعلى يمين صفحة الإعدادات العنصر "فتح صفحة الإعدادات العامة", الذي يفتح صفحة الإعدادات العامة لهذه الإضافة في AutoJs6 (يتطلب AutoJs6 6.8.1 أو أحدث, ولا تعرض الإصدارات الأقدم هذا العنصر)
- `تبعية` إضافة Jetpack Compose BOM الإصدار 2026.09.00 وandroidx.activity:activity-compose الإصدار 1.12.2 (صفحة سجل الإصدارات)

#### v1.3.0

_2026/11/05_

- `تلميح` يتطلب تصدير الإعدادات واستيرادها مع AutoJs6 الإصدار AutoJs6 6.8.1 أو أحدث (لم يُنشر بعد); ومع إصدار أقدم من AutoJs6 يعمل هذا الإصدار مثل 1.2.0
- `ميزة` صار بالإمكان تصدير إعدادات الإضافة واستيرادها مع إعدادات AutoJs6, فلا حاجة إلى ضبطها من جديد بعد تغيير الهاتف أو إعادة التثبيت: المنفذ, ونطاق الاستماع (هذا الجهاز فقط / الشبكة المحلية), ووضع المطور, وأسماء المضيفين الإضافية المسموح بها, وتذكير الوصول عبر الشبكة المحلية, والإيقاف التلقائي عند الخمول, ومفاتيح مجموعات الأدوات وأدوات الإضافات, ومفتاحا root Shell وقراءة التخزين المشترك, ورمز الوصول والعملاء المقترنون. ولأنها تتضمن الرمز وسجلات الاقتران, لا تكون الإضافة محددة افتراضيا عند التصدير, وعند تحديدها يشفر AutoJs6 جزءها من الأرشيف (لاستيرادها على هاتف آخر, عيّن كلمة مرور عند التصدير). تسري الإعدادات المستوردة فورا وتنضم الاقترانات المستوردة إلى القائمة الحالية; وإذا كان الخادم يعمل وتغير المنفذ أو نطاق الاستماع أو وضع المطور أو أسماء المضيفين, تعيد الإضافة تشغيل عملية الخادم بنفسها ثم يعيد AutoJs6 فتح الخادم (وإذا كان مربع حوار تأكيد الاقتران مفتوحا في تلك اللحظة, تسري عند بدء عملية الخادم في المرة التالية)
- `تبعية` ترقية الوحدة المحلية common-plugin-api إلى 1.1.0 (من بناء المضيف AutoJs6 8fe6d154f9, مع تثبيت التجزئة) لتصدير الإعدادات واستيرادها
- `تبعية` إضافة org.json الإصدار 20231013 (لاختبارات JVM فقط)

##### لمزيد من سجل الإصدارات

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

******

### البناء والتحقق

******

يستهدف هذا القسم المطورين الراغبين في بناء المكون الإضافي من المصدر; ويمكن للمستخدمين العاديين ببساطة تثبيت ملف APK الجاهز من صفحة Releases.

بناء APK للتصحيح:

```powershell
.\gradlew.bat :app:assembleDebug
```

تشغيل اختبارات وحدة JVM وبناء APK اختبارات الأجهزة:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

بناء APK الإصدار:

```powershell
.\gradlew.bat :app:assembleRelease
```

جمع ناتج الإصدار وإلحاق الإصدار وملخص CRC32 باسم الملف:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

التحقق من تزامن مصادر التوثيق متعدد اللغات مع النواتج المولدة (يفرض ذلك CI أيضا):

```powershell
py .python\generate_markdown.py --check
```

يتطلب البناء JDK 21 أو أحدث و Android SDK 37; وتدار إصدارات Gradle والمكونات الإضافية مركزيا عبر `version.properties` و `io.github.supermonster003.autojs6-platform-versions`.

******

### التعريب وتوليد التوثيق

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

ملفات JSON اللغوية في `.readme/` و `.changelog/` هي المصدر الوحيد لملف README وتعليمات مركز المكونات الإضافية وسجل التغييرات. عدل دائما مصادر JSON هذه وأعد تشغيل `py .python/generate_markdown.py`; ولا تحرر يدويا نواتج README و `plugin_instruction.md` وسجل التغييرات المولدة أبدا. شغل `py .python/generate_markdown.py --check` للتحقق من جميع النواتج المولدة.

******

### الترخيص

******

كود المشروع مرخص بموجب [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/LICENSE). المكونات الخارجية وتراخيصها مدرجة في [إشعارات الجهات الخارجية](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md).

******

### روابط

******

- مشروع AutoJs6: https://github.com/SuperMonster003/AutoJs6
- توثيق AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation
- مواصفة Model Context Protocol: https://modelcontextprotocol.io
- إشعارات الجهات الخارجية: https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/THIRD_PARTY_NOTICES.md


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-MCP-Server/blob/master/docs/16kb.md)
