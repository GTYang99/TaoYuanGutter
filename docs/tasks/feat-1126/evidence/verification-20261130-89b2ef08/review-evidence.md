# Verification Evidence — 2026-11-30

## Revision and integrity

- Commit: `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb`.
- Branch: `codex/feat/feat-1126`; clean working tree before intake.
- Snapshot: `/private/tmp/feat1126-verification-89b2ef08-qvu_gezx`, populated with `git archive` of the exact commit.
- Snapshot configuration: new ignored `local.properties` with a public CI Maps placeholder and `/Users/a10362/Library/Android/sdk`. Existing local secret configuration was not copied/read.
- Post-execution integrity check: enumerate `git ls-tree -r` blobs, compute Git blob SHA-1 for each snapshot file, compare to the committed blob. Result: 1,021 tracked files, zero mismatches. Generated build/configuration files are outside that committed file set.
- Physical/emulated devices: none used.

## Executed command

Run in the snapshot:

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
  --tests 'com.example.taoyuangutter.main.MainViewModelTest'
```

Expected: all selected tests execute without failures/errors/skips.

Actual: exit 0, `BUILD SUCCESSFUL in 51s`, `33 actionable tasks: 33 executed`. The first sandboxed invocation stopped before Gradle execution because the wrapper could not write `/Users/a10362/.gradle/...zip.lck`; the permission-enabled retry above completed. Offline mode remained enabled.

| Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ScopeSearchFiltersTest | 5 | 0 | 0 | 0 |
| MainViewModelTest | 3 | 0 | 0 | 0 |
| DistrictSelectionStateTest | 1 | 0 | 0 | 0 |
| GutterSearchOptionsTest | 3 | 0 | 0 | 0 |
| MapOverlayControllerStateTest | 4 | 0 | 0 | 0 |
| OfflinePolygonSourceTest | 2 | 0 | 0 | 0 |
| ScopeMapCoordinatorTest | 9 | 0 | 0 | 0 |
| ScopeViewportBoundsPolicyTest | 2 | 0 | 0 | 0 |
| ScopeViewportLoaderQueryTest | 2 | 0 | 0 | 0 |
| Total | 31 | 0 | 0 | 0 |

The nine `TEST-*.xml` files beside this document are unmodified copies of this execution's JUnit XML reports. No existing tests or historical evidence were changed. Debug APK assembly, Android test compilation/runtime and backend integration were not executed in this round.

## CI evidence

Read-only GitHub connector queries, repository `GTYang99/TaoYuanGutter`, exact SHA above:

```json
{
  "get_commit_combined_status": {"statuses": []},
  "fetch_commit_workflow_runs": {"workflow_runs": []}
}
```

Both calls completed without connector errors. The workflow query only returns PR-triggered runs and its first page, so these empty results are absence of verified evidence, not proof that no push run exists. CI build/test: NOT VERIFIED. `.github/workflows/android-ci.yml:43-49` lists five unrelated JVM suites; none is one of the nine selected feat-1126 suites.

## ISS-1126-007: Clear control-flow evidence

Evidence type: source review of the exact committed production paths. UI rendering was not executed for this finding; this is not an emulator test result.

### Already-all case

1. Precondition: canonical `selectedDistricts` contains all 13 names and the search sheet is open.
2. `GutterSearchBottomSheet.kt:84-87` assigns `draft = ScopeSearchFilters.EMPTY`, rebuilds the fields, then calls the host's Clear callback.
3. District field creation at `:171-173` uses `draft.townCodes`; `:306-314` captures those codes in the button/dialog callback. Empty codes produce summary `不限` (`GutterSearchOptions.summary`) and a later dialog initializes every row unchecked (`:364-370`).
4. `MapWorkspaceFragment.kt:803-806` calls `onDistrictNamesChanged(all)`. The equality guard at `:763` is false, so it does not invoke the search sheet's `renderDraftFilters` at `:773`.
5. The host resets its draft to EMPTY and launches the unfiltered query without rebinding the sheet.
6. Loading completion at `:2404-2407` and result commit at `:2439-2452` call `renderFilterSearchState`; that method at `:914-925` updates the badge/results via `renderSearchState`, not the condition draft.
7. Result: the layer's canonical selection is all 13, but the existing search district control retains the empty captured selection after successful reload. This contradicts AC-006's all-selected visible controls requirement.

### Partial selection with another criterion

1. Precondition: canonical selection is a subset; the sheet/host draft contains an SPI_NUM.
2. The same Clear listener first clears and renders the sheet locally. Text-field creation sets text before attaching its watcher (`GutterSearchBottomSheet.kt:218-235`), so rebuilding the empty fields does not publish an empty host draft.
3. This time the host's district equality guard is true. It changes the canonical set to all, copies only `townCodes` into the old host draft (`MapWorkspaceFragment.kt:772`) and immediately rebinds that draft (`:773`). The old SPI_NUM is rendered into the sheet again.
4. Only after that callback returns does `onClearRequested` reset the host draft to EMPTY (`:805`). Neither that assignment nor the successful query callbacks rebinds the condition fields.
5. Result: the cleared criterion remains visible, and pressing Search publishes that sheet draft (`GutterSearchBottomSheet.kt:89-94`) and sends the stale SPI_NUM again. This contradicts AC-006's cleared-other-criteria requirement.

### Classification and missing regression coverage

- Priority P2, `implementation_regression`, verification category `implementation`, failed criterion AC-006; next action `debug`.
- Existing test-host Clear callback is a no-op (`GutterSearchBottomSheetCrashUiTest.kt:253`). The 31 JVM tests cover underlying components but never invoke these production Clear/rebind paths.
- Existing focused UI evidence is retained historically; it is not evidence that the two production paths above pass.
- Stop at classification. No production patch, test-source edit, new UI exploration or Debug phase was performed.
- Re-verification should execute both initial states, assert all 13 dialog checkmarks and cleared non-district fields after Clear success, check the bounded empty query, and retain the approved failure/result-preservation cases.

## Merge review evidence

```text
git show --format='%H %P' --no-patch 3a322af1
3a322af141c8a2fc2564875f1cd553efcd6dd03c 6a6c0e7392a63e06af9fac138c144f73c6d98789 d92f9f90fa098889ea128171dea8ef13577ea5e1

git diff d92f9f90 3a322af1 -- app/src/main/assets
(empty)
```

`docs/tasks/feat-1118-2/verification.md` records source PASS on `215e59fe51cba50bb458ad2ecfd60e749a028911`. These source/provenance checks and the passing combined JVM suites do not substitute for the remaining combined runtime and CI gates.
