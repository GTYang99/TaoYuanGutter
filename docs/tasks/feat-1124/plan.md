# Implementation Plan

## Goal
- Correct the feat-1124 filter sheet affordances and make filtered requests independent of visible-map bounds while preserving the approved search and Inspect behavior.

## Scope
- Online main-map filter sheet sizing/labels/drag behavior, `/api/v1/map/scopeSearch` bound selection for filtered versus unfiltered requests, and associated focused tests only.

## Affected Files
- `app/src/main/java/com/example/taoyuangutter/api/GutterApiService.kt`, `GutterRepository.kt`: make scope bounds optional and pass null bounds for filtered queries.
- `app/src/main/java/com/example/taoyuangutter/map/ScopeViewportLoader.kt`: require visible bounds only for unfiltered viewport searches.
- `app/src/main/java/com/example/taoyuangutter/map/GutterSearchBottomSheet.kt`, `app/src/main/res/layout/sheet_gutter_search.xml`: match button dimensions, separate text labels from text fields, and allow active result sheets to expand by swipe.
- Focused tests in `app/src/test` for bound selection and existing query/date behavior; no new dependency.

## Implementation Steps
- 1. Use `codex/feat/feat-1124` at current committed revision `6324ea5e`; preserve the unrelated `gradle/libs.versions.toml` modification and any release artifacts, inspect the staged diff, and stage only the approved task paths.
- 2. Make Clear and Search share explicit equal width/height, minimum height, and insets while preserving the outlined Clear treatment.
- 3. Render SPI_NUM and XY_NUM labels as separate labels above their outlined text fields; remove the competing TextInputLayout floating hint.
- 4. For any nonempty applied filter, bypass visible-bounds lookup and call the scope repository with null bounds; for an empty filter, keep the existing visible-bounds request. Retrofit null `@Query` parameters must be omitted.
- 5. Start the active-results bottom sheet in a partially expanded state with dragging enabled and a valid expanded state; retain nested scrolling in the result list and current conditions/results expansion rules.
- 6. Add focused unit tests for query-bound selection and the retained unfiltered viewport behavior; then run the app unit suite and Debug build.
- 7. Record backend filter-only request evidence and device evidence for button geometry, label placement, sheet swipe-to-full and result-list scrolling before Verification claims PASS.

## Test Plan
- JVM: keep existing serializer/date/result/coordinator tests passing; add bounds-policy tests proving filtered calls omit all four bounds and unfiltered calls still require/send them. Verify null Retrofit query values are omitted or add a request-construction contract test if the existing test harness supports it without new dependencies.
- UI/device: verify equal outer button dimensions, labels above and apart from text fields, active results sheet can swipe from partial to full-screen, and result-list scroll gestures remain usable.
- Run `:app:testDebugUnitTest`, `:app:assembleDebug`, and any focused available UI test; record exact commands/results in execution report.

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
| AC-001/003 | Device | Open sheet, compare Clear/Search bounds, inspect the two text-field labels, select dates and reopen | Equal button geometry; labels above fields; preserved draft and corrected dates | UI record/screenshot |
| AC-002/004 | Device + backend trace | Search with combined filters, then pan/zoom while filters stay active; clear and reload | Filtered requests omit all four bounds; unfiltered request retains bounds; map/list/count stay synchronized | Redacted request and UI evidence |
| AC-008 | Device | Open active results sheet, swipe it to full-screen, scroll the results list | Sheet expands to full-screen and the list still scrolls | UI record |
| AC-005/008 | Device | Scroll results, Inspect a line, return and reopen | Focus/highlight/inspect; retained list/badge | UI record |
| AC-005/008 | Device + fixture | Return SPI_NUM with missing/invalid geometry or unsupported state | Row and count retained; Inspect disabled with explanation; no navigation | UI record + fixture |
| AC-005 | Device | Hide gutter layer, open a drawable result's Inspect, return to map | Temporary focus/highlight and existing Inspect succeed; gutter layer remains hidden afterward | UI record and layer state |
| AC-006/007 | Device + controlled backend | Trigger empty/error/401 and failed clear | Previous display retained, correct Toast/Dialog/login | UI and response status |
| AC-001 | Offline device mode | Open main map | Filter entry hidden and disabled | UI screenshot |

## Regression Plan
- Check unfiltered viewport queries still contain all four bounds; filtered search and every active-filter viewport reload omit all four bounds.
- Check active sheet swipe-to-full does not interfere with result-list scroll, section collapse/expand, or Clear/Search actions.
- Check layer toggle, map panning/zoom and line-tap inspection when no filter is active; verify a hidden layer remains hidden after result Inspect and after an Inspect error.
- Check main-button visibility through measure, no-ditch, edit and inspect modes; confirm auth expiration still returns to login.

## Risks
- The backend may reject filter-only requests that omit bounds; verify server behavior before integration PASS.
- The partially expanded sheet may compete with nested result scrolling; verify on a physical device.
- Rows without SPI_NUM are omitted; identifiable rows without rendered lines remain counted, with disabled Inspect and an explanation. Renderer and list mapping must agree after each viewport refresh.
- Existing dirty worktree requires isolated implementation setup; no production edits on the current checkout during Planning.

## Rollback Plan
- Revert the task implementation commit(s) on its isolated branch; no persistent data migration is planned.

## Current Behavior 
- The first feat-1124 implementation has filter/results UI, but every scope request still carries visible bounds, the active sheet starts fully expanded, and text-field labels are rendered as floating hints.

## Expected Behavior
- Unfiltered viewport queries carry bounds; filtered queries carry conditions without bounds, including active-filter viewport refreshes. The UI corrections are visible and the active result sheet can be swiped to full-screen.

## Acceptance Criteria Traceability
| AC | Implementation Step | Validation |
|---|---|---|
| AC-001 | 2, 3, 5 | Device online/offline and sheet geometry |
| AC-002 | 4 | Bounds policy unit test + backend trace |
| AC-003 | 2, 4 | Date unit + device |
| AC-004 | 4, 6 | Bounds policy and coordinator tests + pan/zoom backend trace |
| AC-005 | 4, 7 | Drawable/nondrawable row mapping tests + inspect device |
| AC-006 | 6 | State tests + empty/error/401 device |
| AC-007 | 2, 5, 6 | Clear/token lifecycle tests + device |
| AC-008 | 5 | Badge, half/full expansion, scrolling and loading device |

## Failure Behavior
- Empty success retains prior map/list/count and shows `本次搜尋無條件內資料`; errors retain content and show a reason Dialog; 401 uses existing login handling. Clear failure retains previously visible content and reports error.

## Security and Privacy
- Reuse Bearer token handling; avoid logging full query text, coordinates or identifying IDs in evidence. Clear search state when token changes/expires.

## Open Questions
- None requiring product decision. Backend confirmation of filter-only requests without bounds, corrected `IS_SILT`/`IS_BROKEN` semantics, and inclusive UTC end-date interpretation remains a validation gate.
