# Independent Verification Evidence — 2026-12-01

## Fixed revision and environments

- Revision: `c6ce41ad9989b36d81b3ab37028ab448717f95c6`.
- Fix reviewed: `1f5b1d9f8b9d8e978654ea53654da435296e49bf`; later source handoff is documentation only.
- Intake: branch `codex/feat/feat-1126`, clean worktree. Snapshots created with `git archive` of the exact SHA; task-state edits occurred in the working checkout, outside the tested snapshots.
- JVM/sheet/data snapshot: `/private/tmp/feat1126-verification-c6ce41ad-lj84gilh`. New ignored configuration used the CI Maps placeholder and the existing local Android SDK path.
- Map snapshot: `/private/tmp/feat1126-map-verification-c6ce41ad-snhwihil`. Only the existing local Maps property was copied into a mode-0600 ignored configuration; no account/signing properties were copied and the key value was not emitted. Both temporary configuration files were removed after testing. No APK/generated key-bearing source is included in this evidence directory.
- Both snapshots: 1,031 committed blob hashes checked after execution, zero mismatches; see the two integrity JSON files. Production/test-source content was not changed.
- Toolchain: Android Studio bundled JBR, Gradle 9.6.0, offline Gradle dependency resolution, Debug variant.
- Device: serial `emulator-5554`, AVD `Medium_Phone`, model `sdk_gphone16k_arm64`, Android 16 / SDK 36. Package `com.example.taoyuangutter`, instrumentation package `com.example.taoyuangutter.test`, runner `androidx.test.runner.AndroidJUnitRunner`.
- Device discovery initially hit the sandbox's ADB socket restriction. The permission-enabled discovery succeeded. No matching temporary reservation file or active instrumentation entry was found before use. Every install/test command selected the emulator explicitly; no physical-device installation occurred.

## JVM and builds

In the JVM/sheet/data snapshot:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' \
./gradlew --offline --no-daemon :app:testDebugUnitTest \
  --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' \
  --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest' \
  --tests 'com.example.taoyuangutter.map.ScopeViewportLoaderQueryTest' \
  --tests 'com.example.taoyuangutter.map.ScopeViewportBoundsPolicyTest' \
  --tests 'com.example.taoyuangutter.map.ScopeMapCoordinatorTest' \
  --tests 'com.example.taoyuangutter.map.MapOverlayControllerStateTest' \
  --tests 'com.example.taoyuangutter.map.DistrictSelectionStateTest' \
  --tests 'com.example.taoyuangutter.map.OfflinePolygonSourceTest' \
  --tests 'com.example.taoyuangutter.main.MainViewModelTest' \
  :app:assembleDebug :app:assembleDebugAndroidTest
```

Expected: all selected tests and both APK builds succeed.

Actual: exit 0, `BUILD SUCCESSFUL in 1m 21s`, 85 executed tasks. Nine JUnit suites: 31 tests, 0 failures, 0 errors, 0 skipped. Original XML files are copied unchanged beside this document; per-suite counts are also in `test-summary.json`.

For the map profile, the same fixed revision was built with:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' \
./gradlew --offline --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest
```

Actual: exit 0, `BUILD SUCCESSFUL in 1m 18s`, 77 executed tasks. Build profiles differ only in ignored local configuration, not committed source.

## Sheet and offline data instrumentation

Installed the two APKs from the first snapshot with explicit-serial `adb -s emulator-5554 install -r`, then ran:

```sh
adb -s emulator-5554 shell am instrument -w -r \
  -e class com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest,com.example.taoyuangutter.map.OfflinePolygonDataStoreInstrumentedTest \
  com.example.taoyuangutter.test/androidx.test.runner.AndroidJUnitRunner
```

Expected: 8 search-sheet cases and 9 offline data cases succeed.

Actual: `OK (17 tests)`, `18.093s`. `sheet-and-data-instrumentation.log` is the original runner output; all 17 final case status codes are 0 in `test-summary.json`.

- Clear preconditions: host fixture initialized with all districts or one district and SPI_NUM `TEST-1124`.
- Steps: open the production search sheet, press Clear, check the fixture's final districts/criteria and request count, then open the district dialog.
- Expected/actual in both cases: all 13 selected, text inputs empty, one Clear callback with EMPTY filters, 13 visible checked rows. Both cases PASS.
- Limits: the host fixture models the synchronous production Clear transition but does not execute the real bounded request or asynchronous success/failure callbacks. Its result list is always empty; it cannot prove retention of prior map/list/count.
- Adjacent UI: checked-row deselect-all and Back persistence, ordinary Cancel, paired accordion, initial/reopened expansion all PASS. The fixture's `restoreDistrictNames` ignores `expectedRevision`; newer external revision behavior is not covered.
- DataStore: packaged source metadata/tiles, all/partial/empty geometry, two-district OR behavior, fallback without blocking another district, release and labels all PASS.

## Map-host initial run and one retry

Updated only the specified emulator with the map-profile APKs, then invoked the runner with these comma-separated class selectors:

```text
com.example.taoyuangutter.map.OfflinePolygonMapHostInstrumentedTest#mainActivityOfflineMapShowsAndTogglesBothGeoPackageLayers
com.example.taoyuangutter.map.OfflinePolygonMapHostInstrumentedTest#mapWorkspaceFragmentShowsAndTogglesBothGeoPackageLayers
com.example.taoyuangutter.map.OfflinePolygonMapHostInstrumentedTest#layerSheetSynchronizesDistrictAllAndIndividualSelections
com.example.taoyuangutter.map.OfflinePolygonMapHostInstrumentedTest#newestGenerationWinsWhenOlderSourcesFinishLast
```

Actual: 4 tests, 3 PASS, 1 FAIL, `54.472s`; original output in `map-host-instrumentation.log`.

- PASS: production Workspace map readiness, all three layer switches/provider tiles and release checks.
- PASS: layer district all/none/one/all checkbox interaction.
- PASS: deferred older generation cannot replace a newer overlay; release assertions pass.
- FAIL: MainActivity visual case stops at the prerequisite `cameraIdle.await(30, TimeUnit.SECONDS)`, before map-loaded and color snapshot assertions:

```text
java.lang.AssertionError: LEGACY camera should settle on the populated extent
  at OfflinePolygonMapHostInstrumentedTest.assertMapShowsLayerInteriorColor(...:596)
  at OfflinePolygonMapHostInstrumentedTest.mainActivityOfflineMapShowsAndTogglesBothGeoPackageLayers(...:111)
```

The failed selector alone was retried once on the same APKs and emulator with the same runner arguments. Actual: 1 test, 1 FAIL, `37.376s`, same assertion/lines. See `map-host-single-retry.log`. No third attempt and no repeat of passed selectors occurred.

The initial runner's shell exit code is 0 and `INSTRUMENTATION_CODE: -1` appears on both successful and failed runs; neither is used as a PASS signal. Classification uses per-case final status codes and the JUnit summary, retaining the original failed output.

The assertion occurs before snapshot generation, and the scenario closes in `finally`; no relevant current failure screenshot was produced. A scoped `logcat -d -t 200 -s 'Google Maps Android API:E' 'AndroidRuntime:E' 'FEAT1118_VERIFY:I'` query yielded zero lines. Key/Bearer redaction was applied in memory before writing any diagnostic output. The empty query does not establish that earlier errors were absent.

ISS-1126-009 is **unknown**, next action `investigation`. This evidence does not distinguish a production defect from test listener coordination or environment. Rendering-dependent AC-003/AC-008 conclusions remain NOT VERIFIED, rather than assuming a product color failure or an environment cause.

## ISS-1126-008 source trace

Evidence type: source/control-flow review of the committed implementation, not a claimed runtime reproduction.

1. Open the district selector with opening selection A (`GutterSearchBottomSheet.kt:367`). An ordinary row event publishes its live selection and remembers revision r1 (`:378-380`). No Confirm/all-toggle is used.
2. A newer external district event B goes through `MapWorkspaceFragment.onDistrictNamesChanged` (`:759-777`), increments the canonical revision to r2, persists B, and renders B into the sheet/layer controls.
3. Dismiss the old dialog using Cancel/Back/outside. `restoreDistrictNames(A, r1)` checks current revision r2 and correctly declines rollback (`MapWorkspaceFragment.kt:780-781`).
4. The caller does not use that outcome. It unconditionally assigns codes for A to its own draft (`GutterSearchBottomSheet.kt:421`) and calls `rebuildChoiceFields()` (`:422`). Field creation uses that local `draft.townCodes` (`:172-174`), including its captured next-dialog selection.
5. Result: canonical layer/persisted state is B while the search sheet's displayed summary and next dialog show A. This violates AC-001 and approved plan step 5's external-revision priority. It is not a claim that this dismissal corrupts submitted request parameters; the production Search callback still snapshots canonical codes.

Classification: ISS-1126-008, P2, `implementation_regression` / `implementation`; next action `debug`. No production code, tests, requirement, plan or historical test evidence was modified. The existing ordinary Cancel fixture restores unconditionally and cannot catch this rejection path.

## Assets and source merge

Executed from the first snapshot:

```sh
python3 docs/tasks/feat-1118-2/evidence/validate_gpkg_sources.py \
  --manifest /private/tmp/feat1126-verification-c6ce41ad-lj84gilh/gpkg-validation.json
```

Actual: exit 0; metadata PASS, partition consistency FAIL, union consistency PASS. The approved source-authority decision at `docs/tasks/feat-1118-2/knowledge-resolution.md:36-46` accepts the supplied district files and gates validation on metadata/geometry union; exact partitions remain diagnostic. No requirement or gate was lowered in this round. Full current manifest is retained as `gpkg-validation.json`.

APK readback used Python `zipfile` to compare all 29 source GPKGs with packaged asset bytes, sizes and SHA-256; 29/29 match. ZIP entries with unset Unicode flags required decoding the stored name through CP437 back to UTF-8 before matching the source filenames; this name-decoding correction changed no APK/source file. See `apk-asset-readback.json`.

Existing provenance remains: source merge `3a322af1` has search parent `6a6c0e73` and layer parent `d92f9f90`; its assets match the layer parent. No assets or polygon implementation changed in the new Clear fix.

## CI and remaining gates

Read-only GitHub connector queries, repository `GTYang99/TaoYuanGutter`, exact revision above:

```json
{
  "get_commit_combined_status": {"statuses": []},
  "fetch_commit_workflow_runs": {"workflow_runs": []}
}
```

Both calls completed without connector errors. The workflow-run tool returns PR-triggered runs only and the first page; no absence-of-push-run claim is made. Hosted CI remains NOT VERIFIED. No branch publication/CI trigger/merge was performed.

Stop rule: after identifying the implementation defect and collecting/classifying the map-host failure with its one retry, no additional exploration or process-restart tests were started. Full cross-sheet/newer-revision/recreation, production Clear reload failure retention, real authenticated scopeSearch traces and hosted CI remain incomplete. Main task route is `debug` for ISS-1126-008; the separate map prerequisite requires `investigation` for ISS-1126-009. Release is blocked.
