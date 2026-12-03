******

### 發行歷史

******

# v1.4.0

###### 2026/12/03

* `提示` 關閉 "區域網路連線要求存取權杖" 後, 每台電腦第一次透過區域網路連線時都要在手機上點按 "允許" 確認配對 (依用戶端名稱和 IP 位址區分, 先前用權杖配對過的電腦也要再確認一次), 確認後在用戶端重新連線即可看到工具; 透過 USB (adb forward) 連線時一律需要權杖
* `新增` 設定頁首屏的 "連線" 卡片加入 "允許區域網路連線" 開關與手機目前的區域網路位址: 有多張網路卡時逐一列出, 伺服器未執行時也依連接埠列出, 未連上區域網路時會註明. 新增 "複製用戶端設定", 選好用戶端與位址即可複製現成的設定; 設定含存取權杖時介面會提醒妥善保管
* `新增` "工具權限" 卡片新增 "全部允許" 與 "恢復預設". "全部允許" 先逐項列出座標手勢, 檔案刪除, Shell 指令, root Shell 與讀取共用儲存空間各自的風險, 確認後才一次開啟 (root Shell 仍需在 AutoJs6 中授權); "恢復預設" 將內建工具群組與這兩項開關恢復為預設值, 外掛提供的工具維持原樣
* `新增` 新增 "區域網路連線要求存取權杖" 開關, 預設開啟, 關閉時需要再確認一次. 關閉後區域網路中的電腦不帶權杖也能連線 (帶了也不再驗證), 但每台電腦都要先在手機上確認配對, 未配對時除建立連線外的請求一律被拒; USB (回送) 連線與手機上的其他應用程式一律需要權杖. 此時為區域網路位址複製的設定不含權杖. 關閉期間權杖保留, 重新開啟後沿用原本的權杖, 已設定權杖的用戶端不必修改. 此開關隨外掛設定一起匯出和匯入
* `修復` 外掛外觀與系統深淺色不同時 (例如系統是淺色, 外掛跟隨 AutoJs6 使用深色), 冷啟動的啟動畫面會先按系統的深淺色顯示, 開啟後再跳成外掛的外觀. 現在外掛會把外觀告訴系統, 在 Android 12 以上從安裝後的第二次啟動起, 啟動畫面直接使用外掛的外觀 (Android 11 以下的啟動畫面仍按系統深淺色)
* `優化` 讀取工具權限設定時, 缺少的項目一律依各自的預設值處理 (先前個別項目寫死為關閉); 現有設定升級後各群組開關維持不變
* `優化` 截圖, OCR 與以螢幕為輸入的找圖 / 條碼工具在手機上拒絕螢幕捕獲授權或一分鐘內未回應後, 同一用戶端工作階段在 60 秒內不再跳出授權視窗, 而是立即傳回錯誤, 說明原因並建議啟用 AutoJs6 無障礙服務或 60 秒後重試 (先前每次呼叫都會再次跳出授權視窗); 期間啟用無障礙服務或經其他途徑取得授權即恢復. screen_capture 的工具說明寫明授權後投影保持到關閉抽屜中的 "MCP 伺服器" 開關或點選螢幕捕獲通知上的 "停止" 為止

# v1.3.1

###### 2026/11/20

* `優化` 外掛程式圖示移除綠色背景, 保留原有圖案, 圖案顏色會隨淺色與深色主題變化
* `優化` 發行歷史頁按版本展開或收起: 收起時顯示日期與各類別的項目數, 展開後每個類別只標示一次, 可一次展開或收起全部, 開啟時展開最新版本; 副標題為外掛名稱
* `優化` 外掛中心中的使用說明重新撰寫, 分為開始使用, 主要功能, 執行需求與常見問題四部分
* `優化` 設定頁右上角選單新增 "開啟通用設定頁", 用於開啟 AutoJs6 中本外掛的通用設定頁 (需要 AutoJs6 6.8.1 或以上版本, 較早的版本不顯示此選單項目)
* `相依性` 附加 Jetpack Compose BOM 版本 2026.09.00 與 androidx.activity:activity-compose 版本 1.12.2 (發行歷史頁)

# v1.3.0

###### 2026/11/05

* `提示` 設定隨 AutoJs6 一起匯出和匯入需要 AutoJs6 6.8.1 或更新版本 (尚未發布); 使用較早的 AutoJs6 時, 這一版的用法與 1.2.0 相同
* `新增` 外掛程式的設定可以隨 AutoJs6 的設定一起匯出和匯入, 換手機或重新安裝後不用再重新設定: 包括連接埠, 監聽範圍 (僅本機 / 區域網路), 開發者模式, 額外允許的主機名稱, 區域網路存取提醒, 閒置時自動停止, 各工具分組與外掛程式工具的開關, root Shell 與讀取共用儲存空間的開關, 存取權杖和已配對的用戶端. 由於含有權杖與配對記錄, 匯出時此外掛程式預設不勾選, 勾選後 AutoJs6 會加密保存這部分內容 (要在另一支手機上匯入, 請在匯出時設定密碼). 匯入後立即生效, 匯入的配對併入現有清單; 伺服器執行中而連接埠, 監聽範圍, 開發者模式或主機名稱有變化時, 外掛程式會自行重新啟動服務程序, AutoJs6 隨後重新開啟伺服器 (若此時配對確認對話框正開著, 則在服務程序下次啟動時生效)
* `相依性` 升級 common-plugin-api 本機模組至 1.1.0 (來源: AutoJs6 宿主建置 8fe6d154f9, 鎖定檔案雜湊), 用於設定匯出與匯入
* `相依性` 附加 org.json 版本 20231013 (僅用於 JVM 測試)

# v1.2.0

###### 2026/11/03

* `提示` 外掛程式工具與 script_catalog / script_registered_run 依賴 AutoJs6 6.8.0 正式版中的宿主支援, 宿主不支援或未安裝對應外掛程式時不會出現, 其餘工具照常可用 (最低宿主需求仍為建置 5298)
* `新增` 6 個外掛程式工具群組開關 (OCR 文字辨識, 條碼辨識, OpenCV 找圖找色, Pinyin 與 Pinyin4j 拼音轉換, MediaInfo 媒體資訊): 這些群組的工具只在對應的 AutoJs6 外掛程式已安裝並啟用時出現在用戶端的工具清單中, 安裝, 解除安裝或更新外掛程式後清單自動更新, 呼叫外掛程式缺失的工具會說明原因 (PLUGIN_UNAVAILABLE); 讀取螢幕的辨識呼叫 (image 為 "screen") 與 screen_capture 共用每個用戶端每分鐘 30 次的截圖上限, 辨識手機上的圖片檔案不計入
* `新增` ocr_recognize 工具, 用於辨識手機螢幕或手機上圖片檔案中的文字 (需要已安裝並啟用 ML Kit, Paddle OCR 或 Rapid OCR 外掛程式): image 為 "screen" 時在 AutoJs6 內截圖並辨識, 為工作目錄內的路徑時讀取檔案後辨識; 可選 region 裁切與 engine 指定引擎 (預設自動選擇); 結果附文字, 信心值與座標 (大圖按原圖像素回傳), 圖片不離開手機
* `新增` barcode_detect 工具, 用於辨識手機螢幕或手機上圖片檔案中的條碼與 QR Code (需要已安裝並啟用 ML Kit Barcode 外掛程式): image 為 "screen" 時在 AutoJs6 內截圖後辨識, 為工作目錄內的路徑時讀取檔案後辨識; 可選 formats 限定條碼類型, region 裁切與 maxResults 數量上限; 結果附內容, 條碼類型與座標 (大圖按原圖像素回傳), 圖片不離開手機
* `新增` opencv_find_image, opencv_find_color 與 opencv_find_multi_colors 工具, 用於在手機螢幕或手機上的圖片檔案中找圖, 找色與多點找色 (需要已安裝並啟用 OpenCV 外掛程式): 找圖的範本是工作目錄內的圖片, 結果附每處相符的範圍, 中心與相似度; 找色回傳第一個相符的像素座標; 皆可用 region 限定範圍, 圖片不離開手機
* `新增` pinyin_convert 與 pinyin4j_convert 工具, 用於把中文轉換為拼音 (分別需要已安裝並啟用 Pinyin 與 Pinyin4j 外掛程式): pinyin_convert 依詞典整詞取音, 破音字通常讀對, 可選聲調樣式, 首字母與姓名 / 地名模式; pinyin4j_convert 逐字轉換, 支援威妥瑪, 耶魯等其他拼寫方式, 聲調符號 / 數字與大寫, 並可列出每個字的全部讀音
* `新增` mediainfo_read 工具, 用於讀取手機上音訊, 影片或圖片檔案的格式, 長度, 位元率, 編碼, 解析度, 聲道, 取樣率與標籤等資訊 (需要已安裝並啟用 MediaInfo 外掛程式): 路徑為工作目錄內的檔案, 結果附每條軌道的摘要與全部欄位, 可選附上完整文字報告
* `新增` 設定頁 "允許讀取共用儲存空間" 開關 (預設關閉), 用於讓辨識, 媒體資訊與列出目錄 / 查看屬性工具唯讀存取共用儲存空間中的絕對路徑 (例如相簿與下載資料夾): 開啟前絕對路徑一律被拒絕, Android/data 與 Android/obb 始終無法讀取, 其他檔案工具仍只能存取工作目錄 (AutoJs6 需要所有檔案存取權限)
* `新增` script_catalog 與 script_registered_run 工具 (script 分組), 用於列出並執行使用者在 AutoJs6 工作目錄中為模型登記的指令碼 (帶 @agent 註解標頭的指令碼或 project.json 含 agent 的專案, 需要 AutoJs6 6.8.0 及以上): 目錄列出每個指令碼的說明, 參數, 風險等級與是否需要先確認; 執行時由 AutoJs6 依登記的參數檢查引數並補上預設值, 超過登記的時長自動停止, 回傳指令碼回報的結果與最新的主控台輸出; 只在 AutoJs6 授予對應能力時出現在工具清單中, 執行標記為敏感或需確認的指令碼前模型會先徵求使用者同意
* `新增` AutoJs6 外掛自行宣告的工具 (如 3-Hanzi CC 外掛的 opencc_convert 中文轉換, 需要 AutoJs6 6.8.0 及以上): 依外掛分組出現在工具清單中, 官方外掛預設開啟, 第三方外掛需在設定頁 "外掛提供的工具" 中手動開啟, 會寫入, 刪除或連網的工具另需開啟所在群組的第二個開關; 圖片參數接受 "screen" 或路徑, 目錄參數接受目錄路徑 (如模型目錄), 工具產生的檔案寫入工作目錄 plugin-outputs 下, 副檔名隨檔案的實際格式, 並傳回路徑 (可用 outputPaths 指定位置; 解壓縮等工具寫出的是資料夾, 資料夾可以已存在, 其中既有的檔案保留), 不超過 1 MiB 的圖片附預覽; 安裝, 解除安裝或更新外掛後清單自動更新
* `新增` MCP device_start_remote_server 工具, 用於開啟手機端 AutoJs6 伺服器模式 (TCP 7347), 傳回監聽狀態與連線數量, 重複呼叫保留現有連線; 需要支援此功能的主程式, 未授予區域網路權限時提示在手機上授權
* `修復` 設定頁切換工具分組開關後, 用戶端收到數十則重複的 tools/list_changed 通知 (每個工具一則) 的問題
* `修復` 實機取證指令碼在正式版旁留有偵錯測試套件時誤啟動測試並導致應用程式程序崩潰的問題
* `優化` device_info 工具與資源 autojs6://device/info 新增 plugins 欄位 (AutoJs6 6.8.0 及以上): 列出 OCR, 條碼, OpenCV, 拼音, Pinyin4j, MediaInfo 與離線文件等外掛程式家族的狀態 (可用 / 未安裝 / 已停用 / 版本不相容), 各自帶來的工具與安裝提示, 方便模型提示使用者到外掛程式中心安裝
* `優化` device_info 工具與資源 autojs6://device/info 新增 pluginTools 欄位 (AutoJs6 6.8.0 及以上): 列出宣告了工具的外掛, 其狀態, 信任等級, 群組開關, 各工具是否已列出, 以及工具缺少時的處理方式
* `優化` AutoJs6 6.8.0 建置 5333 以上時, 設定頁的通知關閉提示會說明配對請求在 AutoJs6 位於前景時同樣會出現
* `相依性` 升級 AutoJs6 建置平台與原生程式庫對齊檢查外掛程式版本 1.9.0 -> 1.9.7

# v1.1.0

###### 2026/10/11

* `提示` 需要 AutoJs6 6.8.0 建置 5298 以上 (先前為 5279), 因為節點編號改由 AutoJs6 維護
* `提示` ui 工具的行為變化: ui_find 與 ui_wait_for 為每個節點傳回選擇器而非 #n 編號, ui_dump 的 json 與 xml 格式不含編號, ui_set_text 的 append 需要使用選擇器, ui_dump 顯示完整的資源 id
* `修復` 設定頁與發行歷史頁的狀態列在 Android 15 以上版本未跟隨主題色 (僅標題列著色) 的問題
* `修復` Android 14 以上版本未允許通知時, 來自電腦的配對請求在手機上可能完全看不到的問題 (現在開啟設定頁會顯示待確認的請求並提示通知已關閉)
* `優化` AutoJs6 透過與其他外掛共用的能力介面連接本外掛 (MCP 契約版本 2)
* `優化` ui_dump 的 #n 編號改由 AutoJs6 保存, 操作時由 AutoJs6 重新定位節點: 只要視窗和節點未變, 編號就持續有效 (不再 60 秒過期), 可透過 snapshotId 使用最近 8 次 dump, 編號失效時會說明原因
* `相依性` 更新 AutoJs6 外掛介面檔案至主程式建置 6.8.0/5329, 並附加 host-capability-api 本機模組 (MPL 2.0, 鎖定檔案雜湊)

# v1.0.3

###### 2026/10/11

* `新增` 設定頁用戶端設定提供 VS Code mcp.json 片段, 權杖由 VS Code 在首次啟動伺服器時提示輸入, 不寫入設定檔 (對話方塊提供 "複製權杖" 按鈕)
* `新增` 設定頁的用戶端設定片段與權杖對話框可顯示 QR 碼, 內容與 "複製" 按鈕複製的文字相同 (含權杖時一併包含, 視窗禁止截圖)
* `新增` screen_capture 的 annotate 參數, 用於在螢幕截圖上標出最近一次 ui_dump / ui_find 的 #n 編號 (邊框與標籤), 結果的 annotation 欄位回報繪製數量
* `優化` 有狀態 MCP 端點的事件串流支援斷線續傳: 事件帶 id, 協定 2025-11-25 以上版本的用戶端先收到帶重連間隔的 priming 事件, 中斷的請求串流可憑 Last-Event-ID 經 GET 接回, 補發錯過的事件與最終結果 (每個工作階段有界保留)
* `優化` device_info, screen_state, script_run 與 script_run_file 宣告輸出 schema (outputSchema), 用戶端可據此驗證結構化結果; 這些工具的錯誤結果只以文字提供錯誤碼與說明
* `優化` 外掛程式中心圖示採用統一工作台調整後的尺寸, 位置, 明暗圖稿與圓形底色, 保留可重建原稿和參數
* `優化` Android 系統應用程式資訊圖示與圖示工作台共用圖稿及明暗底色, 保留外掛程式中心透明圖稿與現有啟動器選項
* `相依性` 附加 ZXing Core 版本 3.5.4, 用於設定頁 QR 碼的產生 (僅編碼器, Apache 2.0)

# v1.0.2

###### 2026/09/19

* `修復` 獨立設定頁的按鈕, 開關軌道與滑塊, 輸入框, 單選項和對話方塊按鈕完整跟隨宿主主題色, 並改善淺色與深色模式下的對比度
* `修復` AGP 9.1 建置時的 SDK XML v4 解析警告及 JVM 單元測試組裝工作誤觸發 APK 原生程式庫對齊檢查的問題 (共用建置外掛 1.8.3)
* `優化` Android 17 區域網路授權統一移至外掛程式中心啟用流程及外掛程式設定, 不再提供啟動器授權頁面; 未獲授權時保持關閉並靜默略過自動啟動
* `優化` 支援 Android 17 (SDK 37), 提供外掛獨立的本機網路權限控制及復原指引

# v1.0.1

###### 2026/09/16

* `新增` 可選的離線文件資源: 安裝 AutoJs6 離線文件外掛且宿主透過 app.listDocs / app.readDoc 轉讀時, resources/list 增加 autojs6://docs/ (帶子 URI 的索引) 與每個文件頁面對應的 autojs6://docs/{+path} 資源, resources/templates/list 增加 docs 範本; 未安裝外掛或宿主不含這兩個方法時不列出任何條目, 並由 _meta.docsCatalogStatus 說明原因
* `優化` 將 compileSdk 提升到 37 (Android 17), targetSdk 保持 36, 待依賴目標版本的行為驗證後再提升
* `優化` MCP 一致性 (P6): 在兩台裝置上以官方 @modelcontextprotocol/conformance 套件 0.1.16 測試有狀態的 /mcp 路徑. 32 個伺服器場景中 9 個通過 (initialize, ping, tools/list, 文字與錯誤工具結果, resources/list, prompts/list, 並行 SSE 串流, DNS rebinding 保護); 18 個呼叫套件自帶的參考夾具 (test_* 工具, 提示與 test:// 資源, 本伺服器以未知工具結果, -32602 或 isError 回應), 5 個依賴本伺服器未宣告的能力 (logging, completions, 資源訂閱). 回環 Origin 標頭現在在任何模式下都被接受 (套件如此要求); CORS 標頭與預檢回應仍僅限開發者模式. 2026-07-28 無狀態模型沒有路由 (Roadmap D9). 詳見 docs/dev/p6-conformance.md.
* `優化` 安全審計 (P6): 七項清單 (權杖儲存, 日誌脫敏, 匯出元件, 明文範圍, 區域網路預設關閉, 配對撤銷, 工具分組預設關閉) 已在程式碼與兩台裝置上逐項核對, 記錄於 docs/dev/p6-security-audit.md, README 安全章節改為說明這些邊界. 明文 HTTP 由網路安全設定限定為回送位址, 取代應用程式層級的 usesCleartextTraffic 旗標; 外掛不發起用戶端連線, 監聽器也不需要該旗標.
* `優化` 效能基準 (P6): 在 API 24 模擬器, Sony 手機 (API 33) 與小米平板 (API 35) 上量測 ui_dump 50 / 200 / 400 節點, screen_capture 三檔尺寸, script_run 往返與 4 路並行請求, 記錄於 docs/dev/p6-performance-baseline.md, 僅作參考不設門檻. 僅由外掛應答的呼叫在模擬器與手機上約 20 ms, ui_dump 每節點約增加 0.05 ms, 無障礙截圖路徑 100 ms 內應答而 API 24 的 MediaProjection 路徑每次約 1.35 s, 4 路並行請求在宿主 4 路並行上限內以單次往返的 1.0-1.8 倍完成.

# v1.0.0

###### 2026/09/16

* `提示` P4 開發預覽: 37 個工具, 預設啟用 33 個, 提供 AutoJs6 抽屜開關與外掛程式設定頁. 需要配套的 P4 AutoJs6 組建. ROADMAP.md.
* `新增` 手機設定頁提供服務狀態, USB 轉發, 連接埠與區域網路存取, 權杖顯示/複製/輪換, 配對撤銷, 工具群組與 root 權限, 開發者模式, 可複製的 Claude Code / Cursor / Codex / 通用 HTTP 設定及發行歷史, 並跟隨 AutoJs6 外觀. 網路設定會重新啟動執行中的監聽器, 權杖與權限變更立即生效. 敏感資訊視窗禁止截圖.
* `新增` MCP 資源 (P3.5) 提供唯讀工作目錄檔案, 可瀏覽的宿主範例, 裝置資訊和最近主控台輸出, 遵守配對與分組開關. 文字和二進位讀取報告截斷狀態. write_autojs6_script, automate_task 和 debug_selector 提示提供中英文指引, 其他手機語言回退英語.
* `新增` 工作目錄工具 (P3.4): files_list / stat / read / write / mkdir / rename / delete, 使用從 1 開始的行列號的 editor_open, app_launch / list, clipboard_get / set, device_ensure_accessibility, toast 和 shell_exec. 二進位讀取使用 base64, 原始資料最多 1 MiB. 寫入亦受宿主請求預算約束 (通常為包含 JSON 跳脫的 96 KiB). 檔案刪除和 Shell 預設關閉; root 另需 allowShellRoot 開關與宿主 shell.root 授權. 這些能力需要相符的 P3.4 宿主建置.
* `新增` 外掛識別碼 `mcp-server`, 含 INFO 服務, Wake Activity 以及供主程式探索的 `org.autojs.plugin.MCP_SERVER` 服務骨架
* `新增` 10 種語言的 README, 外掛中心說明與更新日誌
* `新增` 位於 `http://127.0.0.1:9637/mcp` 的 Streamable HTTP 端點及 `device_ping` 工具, 由可經 adb 或宿主啟停的前台服務承載 (開發預覽)
* `新增` `/mcp` 端點的傳輸加固: 綁定位址與連接埠來自伺服器設定存放區, 請求本體上限 1 MiB, 閒置連線 60 秒後關閉, 連接埠被佔用或綁定被拒絕時以 `port_in_use` / `bind_failed` 狀態附帶提示結束而非當機
* `新增` SDK 傳輸前置的 DNS rebinding 保護: 迴環模式只接受 `localhost` / `127.0.0.1` / `[::1]` 作為 `Host`, 區域網路模式加入裝置目前的 IPv4 位址與可選的額外主機名稱並在網路變化時重新整理; 瀏覽器來源一律拒絕, 僅 "開發者模式" 開關經 CORS 放行 Inspector 的迴環來源
* `新增` 伺服器識別 `autojs6-mcp-server` 攜帶外掛程式版本, 並宣告 tools (`listChanged`), resources 與 prompts 能力; `tools/list` 保持註冊順序以便用戶端快取
* `新增` 每個 `/mcp` 請求的 Bearer 權杖鑑權: 首次啟動時產生 32 位元組權杖, 以 Android Keystore 的 AES-GCM 金鑰包裹後存放在外掛程式私有且不參與備份的儲存空間; `Authorization` 標頭缺失或錯誤時經常數時間比較後以 `401` + `WWW-Authenticate: Bearer` 與 JSON-RPC `-32001` 錯誤拒絕; 權杖不寫入日誌
* `新增` 傳輸前置的首次配對: 未配對用戶端可以 `initialize` 並列出 tools, resources 與 prompts, 但首次 `tools/call`, `resources/read`, `resources/subscribe` 或 `prompts/get` 回傳 `PAIRING_REQUIRED` (`-32002`), 直到 60 秒內在手機上確認; 拒絕或逾時後 30 秒內回傳 `PAIRING_DENIED` (`-32003`); 用戶端按 `clientInfo` 名稱 (缺失時用 `User-Agent`) 加位址類別 (迴環 / 區域網路) 識別, 因此權杖輪換不影響既有配對, 最多可配對 32 個用戶端
* `新增` 手機上的配對確認走雙通道: 帶允許 / 拒絕動作的高優先級通知, 以及螢幕解鎖時彈出的對話框; 伺服器設定, 權杖與已配對用戶端保存在原子替換的檔案中, 伺服器程序與設定頁共享且不會讀到過期快取
* `新增` 帶分組開關的工具目錄 (決策 D6): `device_ping` (外掛本機), `device_info` (AutoJs6 `device.info`) 與 `script_run` (AutoJs6 `engines.execScript`: 執行 JavaScript, 最多等待 `timeoutMs` 直到指令碼結束, 回傳結果與最新的主控台行, 執行期間送出進度通知); 每個工具宣告封閉的 JSON Schema (`additionalProperties: false`), 參數在送達 AutoJs6 之前完成驗證; 分組開關 `script` / `ui` / `ui_gesture` / `screen` / `files` / `files_delete` / `device` / `shell` 存放於 `tool_groups.json`, 關閉的分組自下一次請求起從 `tools/list` 消失, 其工具回應 `TOOL_DISABLED`
* `新增` 宿主橋接: `org.autojs.plugin.MCP_SERVER` 服務實作真實的 `IMcpServerPlugin` Binder (`getInfo` / `getCapabilities` 回報契約版本 1, 工具分組, MCP 協定版本與 SDK 版本; `openServer` 只接受已安裝且同簽章的 AutoJs6, 回傳帶 `getStatus` / `updateConfig` / `stop` / `close` 的 `IMcpServerSession`); 工具呼叫經宿主能力代理傳遞, 帶單調遞增的請求 id, 每次呼叫的逾時, 4 路並行上限, 宿主錯誤類別映射為 `HOST_UNAVAILABLE` / `A11Y_SERVICE_NOT_RUNNING` / `CAPABILITY_DENIED` / `LIMIT_EXCEEDED` / `RATE_LIMITED` / `TIMEOUT` / `HOST_ERROR`; AutoJs6 結束時監聽器繼續執行, 依賴宿主的工具回應 `HOST_UNAVAILABLE` 直到宿主重新連線; 狀態與事件 (`pairing_requested`, `client_paired`, `tool_call`, `warning`) 經回呼送達宿主
* `新增` 前景服務通知顯示端點, AutoJs6 連線狀態與已配對用戶端數, 並提供停止動作; 通知被停用時以 toast 提示端點; `dumpsys activity service` 額外列印宿主工作階段, 工具分組開關與已註冊工具
* `新增` 補全指令碼分組: `script_run_file` 執行裝置上的指令碼檔案, `script_stop` / `script_stop_all` 停止一個或全部 AutoJs6 執行, `script_list` 列出執行中的執行, `console_tail` 回傳最新的主控台行並帶 `nextSinceId` 游標與層級篩選; `script_run` 與 `script_run_file` 現在回傳 `executionId`, `status` (`finished` / `error` / `running`), `durationMs`, 含行號的例外與最新的主控台行, 等待期間每 2 s 送出一則攜帶最新主控台行的進度通知
* `新增` MCP 端點的回應改為以伺服器傳送事件 (SSE) 串流回傳 (不再使用 SDK 的 JSON 回應模式), 屬於某個請求的通知 (如執行中指令碼的進度心跳) 會隨該請求自身的回應送達用戶端
* `新增` 新增 UI 分組 (roadmap P3.2): `ui_dump` 以帶 `#n` 參照的緊湊節點樹回傳目前視窗 (`format` 為 text / json / xml, `maxNodes` 最多 400, `maxDepth`, `visibleOnly`, `window`), `ui_find` / `ui_wait_for` 輪詢選擇器, `ui_current_window` 與 `ui_explain_selector` 回報視窗與選擇器失敗的原因, `ui_click` / `ui_long_click` / `ui_set_text` / `ui_scroll` 作用於 `nodeRef` (依指紋重新定位, 節點消失時回傳 `NODE_REF_STALE`) 或 `selector`, `ui_press_key` 按下 back / home / recents / notifications / quick_settings / power_dialog / lock_screen, 預設關閉的 `ui_gesture` 分組新增 `ui_swipe`, `ui_gesture` 與點擊工具的座標形式 (分組關閉時回傳 `TOOL_DISABLED`); 工具目錄快照增至 20 個工具; 座標手勢需要 2026-09-11 或之後建置的 AutoJs6 宿主 (更早的宿主會隨機以 "the system cancelled ..." 回應)
* `新增` 螢幕擷取群組 (P3.3): screen_capture 傳回 MCP 圖片, 支援裁切, scale 或 maxWidth, JPEG / PNG / WebP 與品質參數. 預設 JPEG 品質 70, 最長邊 1280 px. base64 超過 4 MiB 時降低品質或尺寸重試, 中繼資料說明調整情況. screen_state 傳回亮屏狀態, 尺寸, 方向和密度. 工具目錄現有 22 項. MediaProjection 備援需要 2026-09-13 或之後建置的 AutoJs6 主程式及手機端授權, 主程式工作階段重用該授權.
* `新增` 區域網路路徑 (P5.1): 開啟區域網路存取後, 設定頁列出手機目前位址 (Wi-Fi 變化時重新整理) 並提示同網段與防火牆; 來自區域網路的配對要求在對話方塊和通知中顯著標註; 每日提醒伺服器仍可從區域網路存取, 可關閉且不重啟監聽. README 記錄 USB 與區域網路路徑.
* `新增` 每用戶端速率限制 (P6): 每用戶端每秒最多 20 個請求, 每分鐘最多 30 次 screen_capture. 超限請求回傳 HTTP 429, 帶 Retry-After 標頭和含 retryAfterMs 的 JSON-RPC RATE_LIMITED 錯誤; 超限截圖以帶 retryAfterMs 的 RATE_LIMITED 工具結果回應, 便於模型等待. 宿主 grant 的無障礙查詢速率在此之上仍然生效.
* `新增` 閒置自動停止與電量 (P6): 設定頁新增 "閒置時自動停止" (預設關閉; 5 / 15 / 30 / 60 / 120 分鐘). 監聽器在所選時間內沒有用戶端請求時自行停止, 記錄外掛程式內部的 idle_timeout 原因, 留下一條可自動消失的通知, 且不算作使用者停止; 處理中的請求 (正在執行的工具呼叫) 不算閒置, 而僅保持連線卻不發請求的用戶端不會讓伺服器繼續執行. 當 Android 限制了本應用程式的電池用量 (HyperOS 與 MIUI 預設對側載應用程式如此, 熄屏並使用電池約一分鐘後會停止前景服務) 時, 設定頁顯示警告和 "電池設定" 按鈕, AutoJs6 收到一條 warning 事件. 閒置 CPU 時間與一小時閒置的 batterystats 估算記錄於 docs/dev/p6-battery-and-residency.md.
* `修復` IDE rebuild 不再為 JVM 單元測試尋找 APK. APK 驗證工作會自動組建所需產物, 可直接從 clean 後執行.
* `修復` 外掛程式中心明暗模式下圖示比例不一致及自適應圖示留白不足的問題; 夜間同樣使用自適應圖示, 調整圖層尺寸以保留 ic_launcher_round.png 的完整圖形和留白, 僅切換背景色
* `修復` 設定頁的鍵盤 Tab 導覽會略過工具列返回按鈕; 現在 Tab 循環涵蓋返回按鈕和全部控制項 (含 Android 7). 裝置測試檢查螢幕閱讀器標籤與鍵盤操作.
* `修復` script_run 與 script_run_file 的 arguments 對應以 JSON Schema 陣列宣告值型別, 部分 MCP 用戶端會拒絕或弱化; 現改為單型別 anyOf 分支. README 新增 "接入" 與 "常見問題" 章節及實測用戶端矩陣.
* `修復` 敵意請求體在任何解析器遞迴之前就被拒絕: 巢狀超過 64 層的 JSON, 重複請求 id 的請求體, 以及同一工作階段上仍在途的請求 id (原本會讓先到的請求得不到回應) 都回傳 400 與 JSON-RPC 錯誤; 沒有有效工作階段的 GET 串流回傳 400 / 404 而非空事件串流. JVM 測試與裝置測試 (API 28 / 31 / 33 / 35) 涵蓋超長, 超深, 非法 UTF-8, 未知方法, 標頭組合, 超大 base64 與 64 並行工作階段.
* `修復` 生命週期矩陣 (P6): 帶有上一個監聽處理程序工作階段 id 的請求 (監聽處理程序被終止, 或因權杖輪換而重新啟動之後) 交由傳輸層回 404, 讓用戶端重新 initialize, 而不再以請求的 User-Agent 為已配對的用戶端發起多餘的配對提示; 監聽處理程序死亡後殘留在通知列的配對通知在下一個監聽器啟動時清除. 宿主被終止, 監聽處理程序被終止, 兩者同時被終止, 在系統設定中強制停止, 活動工作階段中的權杖輪換, 以及跨越宿主被終止與監聽處理程序被終止的待確認配對, 各自的期望狀態與恢復路徑記錄於 docs/dev/lifecycle-matrix.md 並在實機上驗證.
* `優化` 建置階段阻止意外引入原生相依套件, 並輸出 JSON 校驗報告
* `相依性` MCP Kotlin SDK 0.15.0 (`kotlin-sdk-server`) 與 Ktor 3.5.1 CIO 引擎
* `相依性` 附加 Ktor 3.5.1 `ktor-server-test-host` 用於 JVM 傳輸測試 (僅測試範圍)
* `相依性` 附加 `mcp-server-api.aar` (AutoJs6 模組 `plugin-api/mcp-server-api`, 宿主建置 6.8.0 / 5279, MPL 2.0) 作為 AutoJs6 與外掛之間的 Binder 契約, 並在 `locks/host-api-aars.lock` 中鎖定雜湊
* `相依性` 更新來自 P4 宿主組建的 common-plugin-api 與 mcp-server-api 配套 AAR: 可選設定擴充 v1, AIDL transaction 順序不變, SHA-256 鎖定, 保留 SDK 36 消費相容性.
