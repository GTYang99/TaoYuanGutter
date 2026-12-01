# Focused Verification Evidence — 2026-12-01

- Revision: `5cc03f932bebdc011d78a75a3640333a957f4c7f`; fixed snapshot created with `git archive` under `/private/tmp/feat1126-verify-5cc03f93-cxh32skp`.
- Snapshot integrity: 1,049 committed files checked against Git blob hashes after testing; zero mismatches.
- Gradle used offline dependencies and a snapshot-only ignored `local.properties` with `MAPS_API_KEY=ci-placeholder` and the local SDK path. That file was removed after testing; no user secret was read.
- Command: `./gradlew --offline --no-daemon :app:testDebugUnitTest --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest' :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest#staleDistrictDialogDismissalKeepsNewerExternalSelectionVisible` (with the Android Studio JBR).
- Result: `BUILD SUCCESSFUL in 1m 16s`. `GutterSearchOptionsTest` 3/3 and `ScopeSearchFiltersTest` 5/5; zero failures, errors or skips. The Android runner executed only `staleDistrictDialogDismissalKeepsNewerExternalSelectionVisible`, 1/1 PASS.
- UI precondition: open the district dialog with all districts; make an ordinary live row edit; apply a newer external single-district selection; cancel the old dialog.
- Expected and observed: the newer selection remains canonical, appears in the sheet summary, and is the sole checked row when the next district dialog opens.
- This test verifies the stale-dismissal fix. It does not establish every AC-001 cross-sheet state or API-call behavior. Other outstanding criteria and ISS-1126-009 are summarized in the current section of `verification.md`.
- JUnit XML reports and snapshot integrity are preserved in this directory. No production or test source was edited during Verification.
