# Debug Fix Execution Report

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
