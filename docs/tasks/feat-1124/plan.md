# Implementation Plan

## Goal
- Add a condition-aware main-map search and collapsible results sheet linked to existing inspection.

## Scope
- Online main map, `/api/v1/map/scopeSearch` request, query lifecycle, result display and associated focused tests only.

## Affected Files
- `app/src/main/java/com/example/taoyuangutter/api/GutterApiService.kt`, `GutterRepository.kt`: indexed filter query serialization and API result handling.
- `app/src/main/java/com/example/taoyuangutter/map/ScopeViewportLoader.kt`, `ScopeMapCoordinator.kt`, `MapWorkspaceFragment.kt`: active filter, viewport reload and retained result lifecycle.
- `app/src/main/java/com/example/taoyuangutter/map/ScopeGutterPolylineController.kt`: identify, locate and highlight result geometry without bypassing existing inspection permissions.
- `app/src/main/java/com/example/taoyuangutter/main/MainBlockingUiController.kt`, `app/src/main/res/layout/activity_main.xml`: filter button and count badge integration with existing button state policies.
- New scoped filter model/sheet/adapter, layouts, strings, colors/drawables and focused tests in `app/src/main` and `app/src/test`/`app/src/androidTest`.
- `docs/tasks/feat-1124/filter-options.md`: reviewable source-order code tables and result style decisions.

## Implementation Steps
- 1. Use `codex/feat/feat-1124` at `developer` revision `160da761`; keep the preexisting Gradle and `app/release/` changes untouched, review `git status`/`git diff --cached`, and stage only approved source, test and task-document paths with explicit `git add -- <paths>` before a task commit.
- 2. Introduce a typed filter model from `filter-options.md` with independent draft/applied state, Taiwan-date normalization and UTC query serialization, including select-all/empty behavior.
- 3. Extend the existing scope API and repository to append selected indexed filters to viewport bounds, with focused request-contract tests covering all fields and one-sided/reversed dates.
- 4. Build one sheet with collapsible conditions/results, multi-select label overflow, state-specific result chips, scrollable virtualized rows, loading guard, clear, and accessible controls.
- 5. Add the online-only map entry and result count badge to the existing main-button visibility/enabled policy; scope stored state to the current token.
- 6. Route explicit and automatic viewport queries through one applied-filter snapshot; reject stale responses and commit nonempty map/list/count together, while retaining previous display for empty/error and restoring it when clear fails.
- 7. Key result rows and rendered scope polylines by SPI_NUM; extend `ScopeGutterPolylineController` with an SPI_NUM lookup for the actual GoogleMap `Polyline` used by `openInspectBottomSheet`, with a testable availability abstraction for renderer fixtures. Disable Inspect only when no drawable line handle exists. On Inspect, snapshot the user's layer visibility, close the results sheet, temporarily show/highlight the target even if its layer was hidden, focus the camera on its points, and pass that same Polyline through `openInspectBottomSheet`/`InspectFlowCoordinator.prepareStart` so group-based edit authorization stays unchanged. Restore the prior layer visibility and remove transient highlight on Inspect failure or return to the map, while retaining criteria/results. Keep identifiable nondrawable rows counted with disabled Inspect and an explanation.
- 8. Add focused JVM and device tests, then capture backend request/response evidence for filter keys, one-sided dates and inclusive end date before Plan/Verification gates claim integration PASS.

## Test Plan
- JVM: serialize all filter fields and source-order options, indexed multi-values, omitted empty fields, Taiwan UTC date boundaries, single-ended and reversed dates; retain-vs-commit state, stale response, clear failure and token change. Test SPI_NUM row-to-line mapping for absent geometry, malformed coordinates, missing/unknown state and duplicate/absent SPI_NUM. Assert a valid line remains Inspect-enabled when its layer is hidden, its temporary highlight does not mutate the saved visibility preference, and failure/return restores the hidden state. Keep existing group permission behavior.
- UI/device: collapse/expand, overflow `+x`, select all/deselect, loading guard, result rows/status styles, map count badge, enabled Inspect/return (including a hidden-layer target), disabled Inspect with visible reason for nondrawable rows, empty/error/401 and offline hidden entry.
- Run focused `:app:testDebugUnitTest`, affected-module build and relevant connected UI tests; record exact commands/results in execution report.

### Physical Device Test Scope
- Requires physical device: Yes
- Device/environment: Android 9+ physical device with test backend and a valid session; use an isolated committed revision in Verification.
- In-scope Acceptance Criteria: AC-001 through AC-008
- Regression risk: viewport refresh, existing map line inspection, layer visibility, login expiration, main map button modes.
- Full regression required: No
- Full regression trigger: Plan Review or Release Risk escalation, or concrete failure evidence affecting shared map/inspection behavior.
- Stop condition: All specified cases completed or sufficient failure evidence captured.

| AC | Environment | Steps | Expected | Evidence |
|---|---|---|---|---|
| AC-001/003 | Device | Open sheet, select multi-values/dates, reverse dates, close/reopen | Required UI and preserved draft; corrected date display | UI record/screenshot |
| AC-002/004 | Device + backend trace | Search with combined filters, pan/zoom | Exact query keys; synchronized map/list/count | Redacted request and UI evidence |
| AC-005/008 | Device | Scroll results, Inspect a line, return and reopen | Focus/highlight/inspect; retained list/badge | UI record |
| AC-005/008 | Device + fixture | Return SPI_NUM with missing/invalid geometry or unsupported state | Row and count retained; Inspect disabled with explanation; no navigation | UI record + fixture |
| AC-005 | Device | Hide gutter layer, open a drawable result's Inspect, return to map | Temporary focus/highlight and existing Inspect succeed; gutter layer remains hidden afterward | UI record and layer state |
| AC-006/007 | Device + controlled backend | Trigger empty/error/401 and failed clear | Previous display retained, correct Toast/Dialog/login | UI and response status |
| AC-001 | Offline device mode | Open main map | Filter entry hidden and disabled | UI screenshot |

## Regression Plan
- Check unfiltered viewport requests, layer toggle, map panning/zoom and line-tap inspection when no filter is active; verify a hidden layer remains hidden after result Inspect and after an Inspect error.
- Check main-button visibility through measure, no-ditch, edit and inspect modes; confirm auth expiration still returns to login.

## Risks
- Corrected search code semantics differ from the original Markdown; backend evidence is mandatory.
- Rows without SPI_NUM are omitted; identifiable rows without rendered lines remain counted, with disabled Inspect and an explanation. Renderer and list mapping must agree after each viewport refresh.
- Existing dirty worktree requires isolated implementation setup; no production edits on the current checkout during Planning.

## Rollback Plan
- Revert the task implementation commit(s) on its isolated branch; no persistent data migration is planned.

## Current Behavior 
- Map scope query carries bounds only, renders lines, and supports tap-to-inspect; no main-map filter/results UI exists.

## Expected Behavior
- Applied conditions follow viewport queries, and retained map/list/count and badge reflect the last successful nonempty result until cleared or token expires.

## Acceptance Criteria Traceability
| AC | Implementation Step | Validation |
|---|---|---|
| AC-001 | 4, 5 | Device online/offline and sheet UI |
| AC-002 | 2, 3 | Query serialization JVM + backend trace |
| AC-003 | 2, 4 | Date unit + device |
| AC-004 | 6 | Coordinator tests + pan/zoom device |
| AC-005 | 4, 7 | Drawable/nondrawable row mapping tests + inspect device |
| AC-006 | 6 | State tests + empty/error/401 device |
| AC-007 | 2, 5, 6 | Clear/token lifecycle tests + device |
| AC-008 | 4, 5, 6 | Badge, expansion, scrolling and loading device |

## Failure Behavior
- Empty success retains prior map/list/count and shows `本次搜尋無條件內資料`; errors retain content and show a reason Dialog; 401 uses existing login handling. Clear failure retains previously visible content and reports error.

## Security and Privacy
- Reuse Bearer token handling; avoid logging full query text, coordinates or identifying IDs in evidence. Clear search state when token changes/expires.

## Open Questions
- None requiring product decision; backend confirmation of corrected `IS_SILT`/`IS_BROKEN` choice semantics and inclusive UTC end-date interpretation remains a validation gate.
