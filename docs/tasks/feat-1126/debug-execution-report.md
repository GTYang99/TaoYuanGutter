# Debug Fix Execution Report

## Implementation and Validation Follow-up — ISS-1126-008

- Implemented and committed as `50e78f1b`: after the revision-guarded rollback attempt, the sheet reads the canonical host district set before rebuilding its controls.
- Added revision tracking and rejection behavior to the UI host fixture; stale dialog dismissal now verifies that a later external district set remains visible and seeds the next dialog.
- Validation: focused search-sheet Android UI suite PASS, 9/9 on Android 16; `:app:testDebugUnitTest` PASS; connected task rebuilt Debug APK and compiled Android test Kotlin sources; `git diff --check` PASS.
- Handoff: implementation complete, `next_action: verification`. ISS-1126-009 remains separately unclassified and still requires Investigation.

## Re-Verification Failure Diagnosis — ISS-1126-008 (2026-12-01)

- Reviewed latest Verification report, AC-001, approved plan step 5, `GutterSearchBottomSheet` dialog dismissal, `MapWorkspaceFragment.restoreDistrictNames`, and the focused UI fixture.
- Root cause identified by source/control-flow review: the host revision guard can reject a stale rollback, but the dialog dismiss listener then unconditionally writes the captured opening selection into its local draft and rebuilds the sheet.
- No runtime reproduction or production/test-source change was performed in this diagnosis round.
- Minimum fix is documented in `fix-plan.md`; Debug is complete for ISS-1126-008 and ready for `implementation_debug`.
- ISS-1126-009 remains unknown and requires separate Investigation; the camera-idle failure stopped before the visual assertion and must not be conflated with ISS-1126-008.

## Current Debug Round — ISS-1126-007 (2026-11-30)

- Reviewed Verification report and evidence, AC-006, Clear callbacks in `GutterSearchBottomSheet.kt` and `MapWorkspaceFragment.kt`, and the existing render/reload state paths.
- Root cause identified: final host Clear state is not unconditionally rendered into the open sheet. The existing render is conditional on a district change and precedes the host's final EMPTY draft assignment.
- Source/control-flow evidence only. No production Clear emulator repro or new test was run in this debug-analysis round; runtime confirmation is NOT VERIFIED and belongs to the implementation and Developer Validation step.
- No production or test code was changed. The minimum correction and regression cases are in `fix-plan.md`.
- Debug handoff: `phase: debug`, `status: debug_complete`, `next_action: implementation_debug`.

### Implementation and Validation Follow-up

- Implemented the fix in commit `1f5b1d9f8b9d8e978654ea53654da435296e49bf`: after `onClearRequested()` returns, the search sheet renders the host's final `currentDraftFilters()` snapshot.
- Added emulator regression coverage for already-all and partial-selection Clear flows. The complete focused UI class passed 8/8, and `:app:testDebugUnitTest` passed. The connected task also built the Debug APK and compiled Android test Kotlin sources.
- Independent Verification is required on the committed fix revision.

## Revision

- Branch: `codex/feat/feat-1126`.
- Latest checked-state fix: `2b1adde2b46282c76ab402c9558d896c34dfc2ab`.
- Earlier accordion and sheet-height fixes remain in `d4db5c1e4b854633e252acc2505601a84c44d227`.

## Changes

- A district all/deselect-all toggle is treated as an intentional selection event and is retained when the dialog closes without Confirm. Ordinary row edits still roll back on Cancel/Back/outside dismissal.
- The checked-state backing array and `ListView` are updated together. Regression testing found the canonical host state empty while the dialog still reported all 13 rows checked; the new assertion exposed this defect.
- Expanding either conditions or results collapses the other section.
- The search sheet always opens in `STATE_EXPANDED`, including when a search is active.
- Added Android UI regression cases for toggle persistence on Back, ordinary edit rollback on Cancel, paired accordion behavior, and active-search opening height.

## Validation

| Check | Result |
|---|---|
| Focused JVM tests: `GutterSearchOptionsTest`, `ScopeSearchFiltersTest` | PASS |
| `:app:assembleDebug` | PASS |
| `:app:compileDebugAndroidTestKotlin` | PASS |
| `:app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest` | PASS, 6/6 on Android 16 `Medium_Phone(AVD)`, including an immediate checked-count assertion |
| `git diff --check` | PASS |
| Remote CI | NOT VERIFIED; no hosted run was started for this local revision |

Gradle used a temporary ignored `local.properties` containing `MAPS_API_KEY=ci-placeholder`; shell cleanup removed it. No real key was accessed.

## Handoff

- Issues ISS-1126-004 through ISS-1126-006 are resolved by the implementation and focused UI evidence.
- Independent Verification should run against the committed revision. Backend integration evidence is outside these UI fixes and remains subject to the feat-1126 verification plan.
