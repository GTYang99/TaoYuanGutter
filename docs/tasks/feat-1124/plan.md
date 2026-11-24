# Implementation Plan

## Goal
- 修正日期選擇後面板下移、條件欄位與結果列樣式及搜尋區段狀態，並降低大量篩選結果造成的地圖線段渲染壓力。

## Scope
- 保留完整搜尋清單、API 順序、筆數及現有台灣日期轉 UTC 查詢規則。
- 條件搜尋時僅繪製與目前地圖可視範圍相交的線段；點選清單中的可繪製線段時才暫時繪製該線段供檢視。
- 保留既有其他工作樹修改，不做 API 契約、後端、資料庫或無關地圖行為變更。

## Affected Files
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchBottomSheet.kt`: 搜尋時收折條件、展開結果；固定日期控制列高度與單行日期格式；文字輸入框白底。
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchResultAdapter.kt`、`app/src/main/res/layout/item_gutter_search_result.xml`、`app/src/main/res/values/strings.xml`: 狀態膠囊依文字包覆、操作改為白底黑框圓角「檢視」。
- `app/src/main/java/com/example/taoyuangutter/map/MapWorkspaceFragment.kt`、`ScopeGutterPolylineController.kt`、`GutterSearchResult.kt`: 保留全量結果，依可視範圍繪製線段；從回應幾何判斷可檢視性，並支援清單外線段的暫存檢視與清理。
- 新增純 Kotlin 幾何可繪製性／可視範圍選取 helper 與單元測試；更新結果映射及 polyline controller 測試。
- `docs/tasks/feat-1124/requirement.md`、`analysis.md`、`plan-review.md`、`execution-report.md`、`state.yaml`：記錄核准修正與驗證證據。

## Implementation Steps
- 1. 搜尋按鈕觸發時先收折條件並展開結果；日期選取後重建欄位時維持面板位置、滾動位置及固定單行日期文字，並為 SPI_NUM/XY_NUM 設定白色 TextInputLayout box fill。
- 2. 將結果列狀態文字放入有權重的置中容器，讓描邊膠囊依文字寬度包覆；操作按鈕改成白底、黑字黑框圓角長按鈕，標籤改為「檢視」。
- 3. 新增純 Kotlin 幾何 helper，以有效幾何和支援狀態判斷項目是否可檢視，並以 geometry bounding box 與地圖可視範圍相交條件選取 map overlays。
- 4. 篩選結果仍完整映射到清單及筆數；清單選取未顯示於目前地圖的可繪製線段時，從已載入回應暫時建立該線段，沿用既有檢視路徑，並在返回或啟動失敗時移除暫存線且還原圖層可見狀態。
- 5. 移除結果清單不必要的明確複製，新增交集／視窗外端點測試、視窗外可繪製項目仍啟用檢視的映射測試、暫存線段建立／清理測試及完整清單測試，執行單元測試與 Debug 組建。

## Test Plan
- JVM: 驗證日期控制標籤單行格式 helper（如抽出）、狀態映射、可視範圍包圍盒選取器、視窗外端點但包圍盒相交的線段、有效但未渲染的視窗外列仍可檢視、暫存線段清理、全量結果列數及既有日期 UTC 序列化測試。
- Build: `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain`。
- Physical device: 檢查選日期後底部按鈕仍可見、搜尋後條件收折／結果展開、結果列膠囊與檢視按鈕樣式、長清單滑動，以及視窗外列的檢視及返回復原。

### Physical Device Test Scope
- Requires physical device: Yes
- Device/environment: Android 9+ physical device, test backend, valid test session and a fixture with many filtered rows; ADB is unavailable in current environment.
- In-scope Acceptance Criteria: AC-001, AC-003, AC-005, AC-008, AC-009, AC-010
- Regression risk: active filter viewport reload, map layer visibility restoration, result Inspect and list scrolling.
- Full regression required: No
- Full regression trigger: Plan Review, Release Risk, or concrete failure evidence in shared map/Inspect behavior.
- Stop condition: All listed scenarios are completed or sufficient failure evidence is captured.

| AC | Environment | Steps | Expected | Evidence |
|---|---|---|---|---|
| AC-001/009 | Device | Open conditions; select a start/end date; inspect the panel bottom | Sheet stays anchored; date value remains one line; white text fields and bottom controls remain visible | Device result; screenshot on failure |
| AC-008 | Device | Run a search and reopen the sheet | Conditions collapse and results expand; existing draggable sheet behavior remains available | Device result |
| AC-005/010 | Device + fixture | Load many matches, scroll to an offscreen row, inspect it, and return | All rows/count remain; only visible map geometry is rendered until selected; selected line is focused and temporary state is cleaned up | Device result and focused log on failure |
| AC-005 | Device | Inspect status and action cells across known state labels | Capsule fits its text; action reads 檢視 with white fill, black border/text and rounded long shape | Device result; screenshot on failure |

## Regression Plan
- Keep Taiwan date-to-UTC full-day serialization, reversed date normalization, one-sided dates, and filter-only query bounds behavior unchanged.
- Confirm result order/count and nondrawable-row handling remain the same; do not cap or paginate the response.
- Confirm viewport reloads replace visible map polylines, and temporary offscreen Inspect restores the original layer visibility and removes only its temporary line.
- Confirm search loading, empty/error retention, token scoping and result list scrolling remain unchanged.

## Risks
- Bounding-box filtering may retain extra lines, which is acceptable, but must not omit lines crossing the viewport with all vertices outside it.
- Complete response parsing and retention still use memory; viewport rendering reduces Google Maps overlay pressure but cannot prevent memory exhaustion before the response is decoded.
- Temporary offscreen Inspect must not leave an overlay behind or change the user's layer toggle after return/error.
- Device-specific panel anchoring and button appearance cannot be verified until ADB/device access is available.

## Rollback Plan
- Revert only the follow-up fix commit; the earlier feat-1124 implementation and unrelated user changes remain untouched.

## Current Behavior
- Search expands the result section but leaves conditions expanded. Date controls can affect panel geometry. Text boxes are transparent; status outline stretches to the full column; action is a text button labeled 巡查. Every filtered feature is rendered as a map polyline.

## Expected Behavior
- Date selection does not move or clip the sheet; search collapses conditions and expands results. Text fields and result controls match the requested styling. Full rows/count remain available while map overlays are restricted to the current viewport, with on-demand Inspect for offscreen rows.

## Acceptance Criteria Traceability
| AC | Implementation Step | Validation |
|---|---|---|
| AC-001 | 1, 2 | Existing layout plus targeted field/button device check and Debug build |
| AC-003 | 1 | Existing Taiwan-to-UTC tests plus date-control device check |
| AC-005 | 2, 4 | Result mapper/controller tests plus on-demand Inspect device check |
| AC-008 | 1 | Section state review and device interaction |
| AC-009 | 1 | Date label/layout test where available and device check |
| AC-010 | 3, 4, 5 | Selector/mapping tests proving valid offscreen rows remain Inspect-enabled, controller temporary-line cleanup, large-list JVM fixture, and device scroll/Inspect check |

## Failure Behavior
- If visible map bounds are unavailable, keep the complete result list/count and draw no filtered map overlays until the next valid viewport load. If temporary line creation or Inspect launch fails, remove the temporary line and restore the prior layer visibility.

## Security and Privacy
- Reuse the existing authenticated scope data and Inspect path; do not log complete result features or identifiers.

## Open Questions
- None. Date query serialization remains the already approved Taiwan-to-UTC full-day contract. Backend compatibility for filter-only queries remains an integration gate.
