# Implementation Plan

## Goal
- 修正 feat-1124 搜尋面板的收折提示、欄位與結果列尺寸、搜尋選項 API 映射，並在搜尋開始/完成時保留目前面板高度。

## Scope
- 僅調整搜尋面板 UI、搜尋條件模型/序列化和對應既有測試；保留上一輪已完成的大量結果、日期、地圖及 Inspect 行為。
- 將 SPI_NUM/XY_NUM 可見輸入框設為 40dp 方角框；此高度是將「太高」具體化的 UI 實作假設。
- 不改動後端契約或生產表單的 IS_SILT/IS_BROKEN 欄位映射。
- 本次僅移除送出搜尋時強制切到半展開的狀態轉換；保留重新開啟已有篩選時的半展開預設與手動拖曳能力。

## Affected Files
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchBottomSheet.kt`: 收折容器/圖示狀態、40dp 文字輸入框、淤積及受損單選欄位。
- `app/src/main/res/layout/sheet_gutter_search.xml`、`app/src/main/res/drawable/ic_section_expand.xml`、`app/src/main/res/drawable/ic_section_collapse.xml`: 將條件欄位與按鈕列放入同一收折容器，顯示清楚的圓形加號/減號圖示，調整搜尋/清除文字大小及狀態欄標題對齊。
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchResultAdapter.kt`、`app/src/main/res/layout/item_gutter_search_result.xml`: 狀態膠囊與檢視按鈕使用置中 16sp 字樣和相近高度，按鈕 0.5dp 圓角。
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchOptions.kt`、`app/src/main/java/com/example/taoyuangutter/api/ScopeSearchFilters.kt`: 設定正確的單選選項及 `filters[IS_SILT][0]`、`filters[IS_BROKEN][0]` 序列化。
- `app/src/test/java/com/example/taoyuangutter/map/GutterSearchOptionsTest.kt`、`app/src/test/java/com/example/taoyuangutter/api/ScopeSearchFiltersTest.kt`: 更新現有選項與 query-map 期望值，保留其他日期/多選行為斷言。
- `app/src/androidTest/java/com/example/taoyuangutter/map/GutterSearchBottomSheetCrashUiTest.kt`: 加入搜尋後維持目前面板高度、重新開啟既有結果仍半展開的 UI 回歸案例。
- `docs/tasks/feat-1124/requirement.md`、`filter-options.md`、`knowledge-resolution.md`、`analysis.md`、`issue-log.md`、`execution-report.md`、`state.yaml`: 保持修正決策與執行證據一致。

## Implementation Steps
- 1. 為兩個可收折區段加入圓形加號/減號圖示；把 ScrollView 與 Clear/Search 列包在 `conditionsContent`，讓區段收折同時隱藏兩者。
- 2. 將 SPI_NUM/XY_NUM 輸入框外框控制在 40dp 可見高度、白底與 0dp 圓角，並以 48dp 外層觸控範圍維持容易點選；Clear/Search 使用 16sp 標籤並維持相同外框尺寸。
- 3. 將狀態欄標題置中；狀態文字及檢視文字設為 16sp 並置中，狀態膠囊至少 36dp 高；檢視鈕設白底黑字黑框、36dp 高與 0.5dp 圓角。
- 4. 更新 silt/damage 選項與 draft model：`IS_SILT` 為 0 無、1 輕度、2 嚴重，`IS_BROKEN` 為 0 否、1 是，兩者均單選並只序列化索引 0；維持其他多選 query 不變。
- 5. 更新既有選項及 query-map 測試斷言；檢查所有 feat-1124 搜尋呼叫點與 layout/view-binding 資源引用，更新執行記錄和狀態。
- 6. 移除搜尋送出後自動指定 `STATE_HALF_EXPANDED` 的轉換及其唯一使用的私有 helper，保留 `onStart()` 對重新開啟的 active search 設定半展開。
- 7. 擴充 bottom-sheet 儀器測試：送出會啟用條件的搜尋後維持全展開；重新開啟已有搜尋時仍從半展開開始。

## Test Plan
- 既有 JVM 測試：`:app:testDebugUnitTest`，重點為兩組選項碼、單選 query key/index、無多餘 damage 索引，以及原有多選和日期序列化不變。
- Debug 組建：`:app:assembleDebug`，檢查 XML/vector 資源及 view binding 編譯。
- 儀器測試：`:app:compileDebugAndroidTestKotlin`；若 ADB 可用，執行新增的面板高度回歸案例。
- 實機：檢查兩個區段加減號與收折按鈕列、日期後欄位固定、40dp 方角白框、長狀態列及 16sp 操作控制、查詢選項標籤與送出的 key/value。
- Device/ADB 若不可用，將對應結果標記 `NOT VERIFIED` 並保留為驗證阻擋項。

### Physical Device Test Scope
- Requires physical device: Yes
- Device/environment: Android 9+ 實機、可登入測試帳號及後端；目前 ADB 啟動受限，尚無可用裝置證據。
- In-scope Acceptance Criteria: AC-001, AC-002, AC-005, AC-008, AC-009
- Regression risk: 收折後內容量測、短螢幕欄位可操作性、查詢參數索引及結果列可讀性。
- Full regression required: No
- Full regression trigger: 本計畫範圍的底部面板或搜尋序列化失敗；其餘既有地圖/Inspect 行為無需全量回歸。
- Stop condition: 所列案例完成，或取得足夠失敗證據；裝置不可用時記錄 `NOT VERIFIED`。

| AC | Environment | Steps | Expected | Evidence |
|---|---|---|---|---|
| AC-001/008/009 | Physical device | 展開面板並啟動搜尋，等待結果；重開 active search；再選日期並檢查面板 | 啟動/完成搜尋不向下縮；重開 active search 仍半展開且可上滑；收折與日期欄位維持既有要求 | 裝置結果；失敗時截圖 |
| AC-002 | JVM + test backend | 序列化 3 種 silt 值及 2 種 broken 值，再送出各單選條件 | 各自只產生對應 `[0]` key；沒有 `[1]`/`[2]` damage key，其他多選索引保持原狀 | JVM 結果及遮蔽敏感資料的請求紀錄；後端不可用時標記 `NOT VERIFIED` |
| AC-005 | Physical device | 查看狀態欄標頭、每種狀態標籤及檢視鈕 | 標頭/狀態置中；狀態與檢視文字均 16sp、框高相近；檢視鈕白底黑框且近直角 | 裝置結果；失敗時截圖 |

## Regression Plan
- 保留 `SPI_STATE`、`SPI_TYP`、`town_code`、`urban_planning_code`、`MAT_TYP` 的多選索引順序、全選/取消及摘要顯示。
- 保留搜尋前後條件/結果預設展開狀態、搜尋中 loading/防重複、列表滑動及 active results 的半展開拖曳行為；開始/完成搜尋時不強制把已展開的面板移至半展開。
- 保留日期單行顯示、日期選擇不移動面板、台灣日期 UTC 邊界，以及成功/空資料/錯誤結果留存行為。
- 保留上一輪已驗證的完整搜尋清單/計數、視窗內 map 線段及視窗外 Inspect 清理行為；不改 production form 欄位映射。

## Risks
- 40dp 欄位可能讓輸入觸控區較小；裝置上確認操作仍容易，若必要則保留外層 48dp 觸控區並讓可見框維持 40dp。
- 16sp 長狀態及按鈕標籤可能在窄螢幕遭截斷；使用置中單行及適度內距，實機觀察。
- 後端是否接受最新篩選碼尚未有 trace；只可先以序列化單元檢查驗收，整合結果需後端證據。
- 不可 staging 或覆蓋既有 `gradle/libs.versions.toml` 修改；提交時僅選 feat-1124 本次檔案。
- 移除送出時的狀態轉換不能意外影響重新開啟已有搜尋時的半展開預設；以程式碼檢查與 UI 回歸案例保護。

## Rollback Plan
- 若回歸，僅還原本次 UI/API 修正 commit，保留先前 feat-1124 修正及工作樹中非本任務修改。

## Current Behavior
- 搜尋按鈕在 `onSearchRequested()` 回呼後檢查篩選是否 active，若 active 就呼叫 `setSheetState(STATE_HALF_EXPANDED)`。`MapWorkspaceFragment.requestFilterSearch()` 會在啟動非同步查詢前同步更新 applied filters，因此全展開面板送出搜尋時會立即往下縮；快速回應時使用者可能感覺是搜尋完成才縮小。重新開啟 active search 時，`onStart()` 也設定半展開，這是既有需求，應保留。

## Expected Behavior
- 已開啟的搜尋面板在搜尋啟動及結果完成時維持目前高度，不自動由全展開切到半展開；使用者仍可手動拖曳。重新開啟已有 active search 的面板仍由半展開開始，並可上滑至全展開。

## Acceptance Criteria Traceability
| AC | Implementation Step | Validation |
|---|---|---|
| AC-001 | 1, 2 | Layout/resource inspection, Debug build, device check of button dimensions/text and field appearance |
| AC-002 | 4, 5 | Existing query-map assertions for single index-0 values plus backend request trace when available |
| AC-005 | 3 | Layout/adapter inspection, Debug build, device check of centering, font size, height and outline |
| AC-008 | 1, 6, 7 | Search click preserves current expanded height; reopening active results remains half-expanded; device interaction when available |
| AC-009 | 2 | Existing date behavior retained; device check of panel anchoring and compact field geometry |

## Failure Behavior
- Empty criteria remain omitted; invalid/empty single-choice values do not create query keys. Existing search error, empty response, loading and token-expiry handling remains unchanged.

## Security and Privacy
- Reuse the existing authenticated query path. Do not log tokens, full features, or identifying search contents in execution evidence.

## Open Questions
- No product decision remains. Existing backend and device-verification limitations remain documented; ADB previously could not start in this environment.
