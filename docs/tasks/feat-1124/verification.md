# Independent Verification — feat-1124 Rerun (Iteration 8)

Date: 2026-11-25

## Revision and Worktree

- Exact revision under test: `5f544a4c23bb584139293837326e7278acfd6d6e` (`docs(feat-1124): record filter crash fix validation`), the requested HEAD of `codex/feat/feat-1124`.
- Verification worktree: `/Users/a10362/.codex/worktrees/feat1124-verify-5f544a4c/TaoYuanGutter`, detached HEAD.
- Initial status was clean and HEAD matched the target SHA. The previous verification worktree was not reused.
- Production source, tests, requirements, and plan were not edited. After checks, `local.properties` was absent and the only intended worktree changes are this report and `state.yaml`.
- Gradle required the manifest placeholder. A temporary ignored `local.properties` contained only `MAPS_API_KEY=verification-placeholder`, used for build/test compilation only. It was removed by a shell exit trap. No real key was read or copied; the app was not launched and no network request was made.

## Crash Fix Review

- Reviewed `ISS-1124-06`, `root-cause.md`, `fix-plan.md`, and commit `f590154e`.
- The reported stack trace identifies `TextInputLayout.updateInputLayoutMargins()` casting the child parameters to `LinearLayout.LayoutParams`. The fix changes the parameters passed by `GutterSearchBottomSheet.addTextField()` from generic `ViewGroup.LayoutParams` to `LinearLayout.LayoutParams`, retaining MATCH_PARENT dimensions.
- Reviewed the new `GutterSearchBottomSheetCrashUiTest.openingSheetBuildsConditionTextFields`: it launches the host activity, opens the sheet from a minimal Host fragment, waits for idle, and asserts the sheet view was created. The test compiles in this revision. Its runtime result remains unverified because ADB could not start.

## Evidence Collected

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| Unit tests, Debug APK, Android test compilation | `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 55s`; 67 actionable tasks executed. Includes compilation of the new crash UI test and the full JVM test suite. Existing AGP/Kotlin deprecation warnings remain. |
| Query and result regression tests | `ScopeSearchFiltersTest`, `ScopeViewportLoaderQueryTest`, `ScopeMapCoordinatorTest`, `GutterSearchResultTest`, viewport/polyline tests | PASS for covered logic | Exact selected query map covers corrected `IS_SILT` and `IS_BROKEN` index-0 keys; filtered loader uses null bounds; coordinator covers response/error/empty/stale paths; result mapper covers 5,000 identifiable rows and drawable/unavailable Inspect states. These tests do not establish server acceptance or on-device rendering/stability. |
| Crash regression test compilation | `GutterSearchBottomSheetCrashUiTest` via `:app:compileDebugAndroidTestKotlin` | PASS | Test source compiles against the committed revision; it was not run on an emulator/device. |
| Physical device discovery | `adb devices -l` | NOT VERIFIED | ADB output: `ADB server didn't ACK`; `could not install *smartsocket* listener: Operation not permitted`; `adb: failed to check server version: cannot connect to daemon`. No focused instrumentation runtime or visual check was attempted after this failure. |
| Backend integration | No redacted request/response trace available | NOT VERIFIED | Corrected option meanings, filter-only server acceptance, and real empty/error/auth responses were not observed against a backend. |
| CI | GitHub PR search for `codex/feat/feat-1124`; workflow lookup for target SHA | NOT VERIFIED | PR search returned no issues/PRs; workflow lookup returned `workflow_runs: []`. No CI evidence exists for this revision. |

## Acceptance Criteria

| AC | Result | Evidence and reason |
|---|---|---|
| AC-001 | NOT VERIFIED | Source declares the online filter entry and offline guard; the fix now uses the required LayoutParams type, and the focused open-sheet regression test compiles. The test could not run because ADB failed, so opening the sheet and the visual field/button requirements are not demonstrated on this revision. |
| AC-002 | PASS | JVM tests verify selected filter serialization, exact `filters[IS_SILT][0]` and `filters[IS_BROKEN][0]` mappings, empty-value omission, date keys, and filter requests without viewport bounds; source preserves bounds for unfiltered scope loading. Backend interpretation remains a separate NOT VERIFIED integration gate. |
| AC-003 | NOT VERIFIED | JVM tests cover date normalization, one-sided endpoints, Taiwan-to-UTC conversion, and inclusive end day. Date picker interaction, stable visible formatting, and sheet anchoring need device evidence. |
| AC-004 | PASS | Coordinator/query-loader tests and source review cover filter retention on viewport reload, filtered requests without bounds, stale response handling, and successful synchronized feature/result mapping in API order. This is local evidence; no live server response was available. |
| AC-005 | NOT VERIFIED | Source/layout and JVM result mapping support the requested status/action content, but centering, 16sp sizing, capsule/button dimensions, and the end-to-end Inspect-return flow require device observation. |
| AC-006 | NOT VERIFIED | Coordinator tests cover empty, error, and auth-expiry decision paths. Toast/Dialog/login behavior and preservation through actual network responses were not exercised on a device with a backend. |
| AC-007 | NOT VERIFIED | Source review shows Clear reloads unfiltered scope and draft state is retained, but the clear-failure preservation path has no focused test and the user-visible behavior was not exercised with a device/backend. |
| AC-008 | NOT VERIFIED | Source groups fields and Clear/Search in the collapsible condition container and switches section icons/state on Search. Auto-collapse, reopen defaults, partial-to-full drag, list scrolling, badge, loading, and duplicate-submit behavior need device interaction. |
| AC-009 | NOT VERIFIED | Source retains compact square white fields and stable date state; the date serialization/formatter logic has JVM coverage. Actual 40dp field appearance, date selection panel position, and bottom-control visibility need device evidence. |
| AC-010 | NOT VERIFIED | JVM tests demonstrate retention/order for 5,000 identifiable rows and cover viewport selection/offscreen Inspect logic. Actual memory stability, RecyclerView scrolling, map rendering, and temporary-line lifecycle under a large response remain unverified on device. |

## Regression Review and Classification

- No implementation failure was observed in the committed source review, JVM suite, Debug build, or Android test compilation.
- The latest fix directly addresses the user-provided crash cause, and the regression test reaches the intended sheet-open boundary when run. Since runtime could not execute, `ISS-1124-06` must remain open pending that device test; this is an environment evidence gap, not a newly observed implementation failure.
- No changes to source or tests were made during Verification.
- Blocking category: `environment` (ADB/device unavailable; backend trace unavailable; no PR/workflow run).
- Route: `infrastructure`, then rerun the focused instrumentation and affected device/backend checks on this same or a newly fixed committed revision. Do not advance to Release while any required evidence is NOT VERIFIED.

## Final Result

**NOT VERIFIED** — local JVM tests, Debug APK build, and Android test compilation pass on exact revision `5f544a4c23bb584139293837326e7278acfd6d6e`. Runtime/device, backend integration, and CI evidence remain unavailable.
