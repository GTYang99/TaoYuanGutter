# Implementation and Developer Validation Report

## Baseline and Integration

- Task branch: `codex/feat/feat-1126`.
- feat-1124 base: `6a6c0e7392a63e06af9fac138c144f73c6d98789`.
- feat-1118-2 source merge: `d92f9f90fa098889ea128171dea8ef13577ea5e1`; its implementation revision `215e59fe51cba50bb458ad2ecfd60e749a028911` passed independent Verification. Commits after that tested revision through `d92f9f90` change task documentation only.
- Automatic merge of `d92f9f90` into the feat-1126 branch completed without textual conflicts. Reviewed the overlapping `MapWorkspaceFragment.kt` and `strings.xml` merge output; both source paths and all 26 district GPKGs are present.
- The requested replacement of the approved base SHA inside `requirement.md` was rejected by automatic review because it edits an approved requirement during Implementation. The repository rule allows requirement changes only in Planning or Knowledge Resolution. The actual base and source revisions are recorded here; no requirement behavior or acceptance criterion was changed.

## Implementation

- `GutterSearchOptions` now converts district names and town codes using the existing fixed 13-item order and filters unknown values.
- `MapWorkspaceFragment` uses persisted `MapOverlayController` district names as the canonical selection. District changes update polygon visibility, persist overlay state, project ordered codes into the search draft, and rebind the other visible selector. Search snapshots codes from current canonical state. Clear selects all districts and performs the existing empty-filter viewport reload.
- `LayersBottomSheet` initializes and re-renders from host state and routes district changes through the shared host event while preserving overlay-toggle behavior.
- `GutterSearchBottomSheet` publishes district checkbox and all-toggle changes immediately; unconfirmed dismissal restores the opening selection only if no later selection revision superseded it. Rendering uses the shared selection.
- Added a JVM mapping test for deterministic order and unknown district handling.

## Developer Validation

Command:

```text
./gradlew --offline --no-daemon :app:testDebugUnitTest --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest' --tests 'com.example.taoyuangutter.map.ScopeViewportLoaderQueryTest' --tests 'com.example.taoyuangutter.map.MapOverlayControllerStateTest' :app:assembleDebug :app:compileDebugAndroidTestKotlin
```

- Result: PASS. 14 targeted JVM tests passed, Debug APK built, Android test Kotlin sources compiled.
- The initial invocation failed before compilation because this isolated worktree lacked `MAPS_API_KEY`. The reruns used a temporary ignored `local.properties` with the repository's non-secret `ci-placeholder`; shell cleanup removed it. No real key was read or recorded.
- `git diff --check` on task changes: PASS. The imported feat-1118-2 plan-review artifact contains pre-existing trailing spaces; these are unchanged source-branch documentation and were not edited.
- Android emulator interaction tests for feat-1126 synchronization and authenticated backend request traces: NOT VERIFIED. No device interaction or backend request was run for this task.
- Remote CI for the combined feat-1126 revision: NOT VERIFIED; no task branch publish or CI run was requested/performed.

## Handoff

- Package: `com.example.taoyuangutter`.
- Build variant: Debug; artifact: `app/build/outputs/apk/debug/app-debug.apk`.
- Commit: `3a322af141c8a2fc2564875f1cd553efcd6dd03c` on `codex/feat/feat-1126`.
- Independent Verification must cover AC-001–AC-008 on the committed combined revision. In particular, verify live district synchronization, dismissal rollback, Clear failure state, zero-selection query behavior, and recreation/restart behavior.
