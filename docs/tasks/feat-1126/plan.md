# Implementation Plan

## Goal

- Synchronize the 13 Taoyuan district selections in the layer and search sheets, while preserving each feature's approved query and polygon-source behavior.

## Scope

- Complete Planning and Plan Review now. By the user's sequencing decision, start no feat-1126 Implementation until feat-1118-2 finishes independent Verification; then pin its exact passing revision, merge that feature branch into this feat-1124-based task branch, resolve conflicts, and add the district synchronization behavior.

## Affected Files

- app/src/main/java/com/example/taoyuangutter/map/MapWorkspaceFragment.kt — own the canonical active-map district selection through MapOverlayController, accept district-specific callbacks, sanitize generic drafts, and distinguish selected/draft/applied query state.
- app/src/main/java/com/example/taoyuangutter/map/LayersBottomSheet.kt — bind current host districts before listeners, publish user changes only, and re-render checkbox/all/partial state without a reciprocal callback.
- app/src/main/java/com/example/taoyuangutter/map/GutterSearchBottomSheet.kt — publish district taps/all-toggle immediately, restore the dialog-opening selection on unconfirmed dismissal, and render current codes without publishing a full draft.
- app/src/main/java/com/example/taoyuangutter/map/GutterSearchOptions.kt — reuse its existing ordered name/code table as the single conversion source; no code or label changes.
- app/src/main/java/com/example/taoyuangutter/map/MapOverlayController.kt and main/MainViewModel.kt — incorporate feat-1118-2 selected-district state and persistence; keep polygon source loading behavior.
- app/src/main/java/com/example/taoyuangutter/MainActivity.kt, map/OfflinePolygonDataStore.kt, map/OfflinePolygonSource.kt, map/OfflinePolygonTileProvider.kt, and app/src/main/assets/ — incorporate the approved feat-1118-2 layer behavior and sources without unrelated edits.
- app/src/main/res/layout/sheet_layers.xml and values/strings.xml — incorporate the existing 13-district layer UI and resolve the strings overlap with feat-1124.
- app/src/test/java/com/example/taoyuangutter/api/ScopeSearchFiltersTest.kt, map/GutterSearchOptionsTest.kt, map/ScopeViewportLoaderQueryTest.kt, and focused new or existing map state tests — cover ordered mapping, all/partial/zero requests, Clear, and draft/applied separation.
- app/src/androidTest/java/com/example/taoyuangutter/map/GutterSearchBottomSheetCrashUiTest.kt and OfflinePolygonMapHostInstrumentedTest.kt — cover cross-sheet interaction and polygon display on emulator, after the source-feature test fixtures are usable.

## Implementation Steps

1. After feat-1118-2 finishes independent Verification, check its result and pin the exact passing commit before source integration; if the result is FAIL or NOT VERIFIED, hold Implementation and update the baseline when the source task is ready.
2. Merge the pinned feat-1118-2 revision into codex/feat/feat-1126 without an automatic commit; resolve any textual conflicts, review the combined MapWorkspaceFragment.kt and strings.xml against both parents for semantic conflicts, and confirm all 26 district GPKGs and both feature paths remain present before committing after validation. This is a source-branch merge, not a release-branch merge.
3. Reuse GutterSearchOptions.districts as the fixed ordered name/code mapping; normalize invalid or duplicate names/codes at the shared boundary and keep the 13-district order for indexed API parameters.
4. Use MapOverlayController.OverlayState.selectedDistricts in the active map host as the canonical set and MainViewModel as its persistence path. Add a district-specific host event for both sheets; generic onDraftFiltersChanged stores only non-district fields and replaces incoming townCodes with codes derived from the canonical set. On opening or recreating a sheet, read the current host set rather than treating sheet arguments or an old draft as authoritative; programmatic checkbox/summary rebinds must suppress outgoing callbacks.
5. In the search district dialog, treat each individual checkbox tap and the all/deselect-all control as an immediate district event: update the canonical set, ordered draft codes, visible dialog checkmarks/all-control text and sheet summary, the other visible sheet if present, polygon sources, and persisted selection, without scopeSearch. Confirm only closes the already-applied selection and must not emit another change. Cancel, Back, or outside dismissal restores the set captured when the dialog opened, through the same district-specific path and without an API call; guard the restoration with a selection revision so it cannot undo a later external change. Keep other multi-choice filters' existing Confirm/Cancel behavior.
6. In the layer sheet, publish each user district or all-select tap through that same host event; bind/rebind current host districts before listeners and do not dispatch a stale initial district snapshot. Keep unrelated layer-toggle callbacks intact. A change from either sheet updates the search draft's district projection but leaves previously applied search filters/results untouched until Search.
7. Keep the search draft and applied filter snapshots separate. On Search, replace only the submitted town-code field with a fresh snapshot of the canonical selection, preserving other draft filters; then use feat-1124's existing query path. All 13 codes produce a filter-only request; zero codes omit town_code, with bounds used only when no other criterion is applied.
8. On Clear, set the canonical selection to all 13 in both controls and polygon layers, clear the other draft criteria, and launch feat-1124's unfiltered bounded viewport reload using empty applied filters. Keep the selected UI state separate from the empty applied-query state; preserve prior map/list/count on reload failure.
9. Ensure sheet recreation, token reset, old full-draft callbacks, and in-flight result completion never copy an older district snapshot over the canonical set. Derive townCodes when rendering the search draft, when a generic draft callback arrives, and immediately before Search; preserve feat-1124 result ordering, empty/error handling, loading, and Inspect behavior.
10. Add focused mapping, per-tap state-transition, stale-callback, request-serialization, and emulator UI tests, then run the combined feature's relevant validation and record any backend, device, or CI limitations without claiming PASS for unavailable evidence.

## Test Plan

- JVM: verify the exact 13 name/code pairs and deterministic index order; all-selected Search emits 13 codes and no bounds; partial Search emits only chosen codes; zero-selected Search omits town_code and uses bounds only when no other filter exists.
- JVM: verify each search district checkbox/all-toggle event updates canonical selection, derived all/partial state, and polygon selection without a new API call before Confirm; Confirm adds no second event; Cancel/Back/outside restoration keeps the opening selection unless a later external revision has won.
- JVM: verify a layer selection followed by an old full-draft callback from SPI_NUM/date/another filter retains the canonical district set; host reconciliation ignores stale sheet arguments, Search snapshots the latest canonical set, Clear selects all while applying an empty bounded query, and a late response cannot overwrite a newer selected draft.
- JVM: run existing ScopeSearchFilters, ScopeViewportLoaderQuery, ScopeMapCoordinator, MainViewModel, DistrictSelectionState, and offline source/overlay tests after integration.
- Android emulator: tap one search district checkbox and all/deselect-all before Confirm; assert visible checkmarks, all-control text, sheet summary, layer selection, and map polygon mode change immediately with no scopeSearch request, Cancel/Back/outside restore, and Confirm preserves. Then exercise layer-to-search changes followed by a non-district field edit, both sheet recreations without reciprocal callback loops, all/partial/zero source display, app restart, Clear success/failure, and a quick change while Search is in flight. Use a controlled API response or redacted request capture for query assertions.
- Build and source checks: run Debug unit tests, Debug APK build, Android test compilation, the feat-1118-2 GPKG validator and APK asset readback, and git diff --check. Reuse the source features' focused instrumentation where viable.
- Merge review: record the verified feat-1118-2 commit and both merge parents; inspect conflict resolutions and compare the merged source with each parent, then compile and run focused search/layer regression tests before committing the merged task branch.
- Backend integration: confirm all/partial/zero town-code requests against the actual scopeSearch service with a redacted request/response trace. If credentials or endpoint access are unavailable, mark this NOT VERIFIED; local serialization tests do not prove server semantics.

### Physical Device Test Scope

- Requires physical device: No
- Device/environment: Android Emulator for UI and map rendering; host/CI for unit, build, GPKG, and package checks; accessible backend for integration.
- In-scope Acceptance Criteria: AC-001–AC-008.
- Regression risk: full/district polygon source switching, search draft/applied state, filter-only versus bounded requests, and retained result behavior.
- Full regression required: No
- Full regression trigger: an approved Plan or Release Risk decision, or failure evidence outside the focused district/search flow.
- Stop condition: all focused cases complete, or sufficient failure evidence identifies the failing criterion and route.

| AC | Environment | Steps | Expected | Evidence |
|---|---|---|---|---|
| AC-001, AC-005 | Emulator | Tap a search district before Confirm, toggle all, Cancel/Back/outside, then change a layer district, edit SPI_NUM, reopen/recreate both sheets, and restart app | Per-tap polygon and visible selector update; unconfirmed dismissal restores; later generic edit/recreation cannot replace selected districts; no district-triggered API call | UI assertions, request capture |
| AC-002, AC-004, AC-007 | JVM + backend | Search all, 中壢區 plus another district, and zero districts with/without another filter | Exact indexed town_code parameters and bounds rule | Serializer/query tests, redacted API trace |
| AC-003 | Emulator | Toggle all, partial, zero with three polygon layers enabled | Full, selected district, and empty polygon display respectively | Map-host assertions/screenshots |
| AC-006 | Emulator + JVM | Clear after partial filtered search; simulate reload success and failure | All 13 selected, bounded unfiltered request; prior results retained on failure | State/query assertions, UI result |
| AC-008 | Git review + JVM + Emulator | Merge verified feat-1118-2 revision, inspect resolved files against both parents, run focused suites | Both source features and assets survive; combined behavior passes focused regression | Merge parent SHAs, diff review, build/test output |

## Regression Plan

- Confirm feat-1124's non-district fields, API order, badge/count, result retention, Inspect, date handling, sheet collapse, and offline filter-button guard remain unchanged.
- Confirm feat-1118-2's polygon source choice, layer switches, persisted selection, latest-generation overlay switching, fallback, resource release, and MainActivity map path remain unchanged.
- Preserve the original feat-1118-2 checkout's unrelated uncommitted Gradle edit and exclude it from integration evidence.

## Risks

- The source branches are unmerged. A read-only three-way check at the currently inspected commits found no textual conflict hunks in MapWorkspaceFragment.kt or strings.xml, but the verified feat-1118-2 revision may change; a clean textual merge can still lose combined behavior.
- An all-selected UI state is not always an active search filter: after Clear it represents all selected polygons but an empty applied query. Treating it as active would remove viewport bounds and change badge behavior.
- Search district dialogs currently commit only on Confirm; adding live events must preserve Cancel/Back/outside rollback and avoid reciprocal callback loops. Generic full-draft callbacks and restored sheet arguments can carry old townCodes, so only the canonical overlay set may change districts.
- Zero selected districts intentionally have different effects on polygon rendering and API search; tests must keep those semantics separate.
- feat-1118-2 remains in Verification and its branch has advanced since the initial 906c4b5b research snapshot; no earlier report can validate the eventual integration baseline. The combined revision also needs its own evidence.

## Rollback Plan

- If the source merge is uncommitted, abort it and restore the feat-1124-based task branch; if committed after validation, revert the task-branch merge and district bridge together. Do not change a release branch or the source feature branches.

## Current Behavior

- feat-1124 holds district codes only in search draft/applied filters, while feat-1118-2 holds district names only in the polygon overlay state. Both controls are independent, and the source branches are not yet merged.

## Expected Behavior

- Both controls reflect one persisted selection; polygon sources update immediately, and the next Search request carries the selected codes. Clear restores all selected districts but sends an unfiltered bounded query; zero selection still permits a town-unrestricted API search.

## Acceptance Criteria Traceability

| AC | Implementation Step | Validation |
|---|---|---|
| AC-001 | 3–6, 9–10 | Per-checkbox and all-toggle UI before Confirm, Cancel rollback, cross-sheet visible state, no-request assertion |
| AC-002 | 3, 7 | Ordered mapping and serialized request tests; backend trace |
| AC-003 | 2, 5–6 | Offline source tests and map-host emulator cases |
| AC-004 | 7–8 | ScopeViewportLoaderQuery and API query tests |
| AC-005 | 4–6, 9 | Reopen, restart, token-reset, and stale-argument tests |
| AC-006 | 8–9 | Clear success/failure state and emulator cases |
| AC-007 | 7, 9 | Zero-selection requests, stale full-draft, and late-response tests |
| AC-008 | 1–2, 10 | Pinned verification revision, merge-parent/diff review, combined build and focused regression |

## Failure Behavior

- A scopeSearch error retains previous map/list/count and shows feat-1124's existing reason dialog; 401 follows the existing login path. Clear keeps both controls all-selected while retaining prior displayed results if reload fails.
- A missing/corrupt district GPKG must use feat-1118-2's per-district fallback, and its latest-generation handling must prevent outdated overlays from replacing current ones; verify both on the pinned integration revision.
- Zero selected districts leave the three polygon layers empty but do not suppress Search or send a town_code filter.

## Security and Privacy

- No new permissions, credentials, personal data, or backend endpoints. District preference remains app-local; existing auth token rules govern scopeSearch. Backend traces must redact authorization headers.

## Open Questions

- No product-behavior OQ. The user directed Implementation to wait for feat-1118-2 Verification and to merge the two feature branches; PASS and an exact source revision are prerequisites for step 2. Backend filter-only acceptance and combined runtime/CI status remain verification gates.
