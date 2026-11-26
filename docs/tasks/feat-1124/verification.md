# Independent Verification — feat-1124 Rerun (Iteration 9)

Date: 2026-11-25

## Revision and Worktree

- Exact revision under test: `f9bd13d17d6ea98972217ca8f31b28d2ecef4b8e` (`docs(feat-1124): record sheet height fix`), requested HEAD of `codex/feat/feat-1124`.
- Fresh verification worktree: `/Users/a10362/.codex/worktrees/feat1124-verify-f9bd13d1/TaoYuanGutter`, detached HEAD. Initial status was clean and HEAD matched the target SHA.
- This report supersedes the Iteration 8 result for current task status. The previous verification worktrees were not reused.
- No source, test, requirement, or plan files were changed. After validation, the only worktree changes are this report and `state.yaml`.
- The manifest requires `MAPS_API_KEY`; a temporary ignored `local.properties` contained only `MAPS_API_KEY=verification-placeholder` during compilation and was removed afterward. No real key was read or copied; the app was not launched and no network call was made.

## ISS-1124-07 and AC-008 Review

- Reviewed the approved AC-008 wording, issue ISS-1124-07, plan/fix notes, implementation diff in `6cd47fce`, and `GutterSearchBottomSheetCrashUiTest`.
- In the Search handler, after normalizing/publishing the draft, collapsing conditions, expanding results, and calling `host.onSearchRequested(draft)`, there is no longer a `STATE_HALF_EXPANDED` assignment. The private helper that performed that transition was removed.
- `onStart()` still configures `STATE_HALF_EXPANDED` when `host().isSearchActive()` is true and `STATE_EXPANDED` otherwise. This retains the requested partial-height default when reopening active results.
- The two new instrumentation cases assert that an expanded sheet stays expanded after search activation/result rendering, and that reopening active search starts half-expanded. Both compile in this revision. They could not run because ADB failed to start, so AC-008 remains NOT VERIFIED at runtime.

## Evidence Collected

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| JVM tests, Debug APK, Android test compilation | `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 45s`; 67 actionable tasks executed. This includes the new AC-008 instrumentation cases compiling. Existing AGP/Kotlin deprecation warnings remain. |
| AC-008 implementation/test review | `GutterSearchBottomSheet.kt`, diff `6cd47fce`, `GutterSearchBottomSheetCrashUiTest` | PASS for static/code evidence | Search does not move the sheet to half-expanded; `onStart()` retains the active-search partial default; focused tests encode both expected cases. Runtime behavior was not observed. |
| Physical device discovery | `adb devices -l` | NOT VERIFIED | ADB output: `ADB server didn't ACK`; `could not install *smartsocket* listener: Operation not permitted`; `adb: failed to check server version: cannot connect to daemon`. Focused instrumentation was not attempted after discovery failed. |
| Backend integration | No redacted request/response trace | NOT VERIFIED | Corrected filter codes, filter-only request acceptance, and server response paths have no backend evidence. |
| CI | GitHub PR search for `codex/feat/feat-1124`; workflow lookup for target SHA | NOT VERIFIED | PR search returned no issues/PRs; workflow lookup returned `workflow_runs: []`. |

## Acceptance Criteria

| AC | Result | Evidence and reason |
|---|---|---|
| AC-001 | NOT VERIFIED | Source declares the online filter entry/offline guard and the filter sheet fix compiles. Opening the sheet and visual field/button dimensions are not demonstrated on a device. |
| AC-002 | PASS | JVM tests verify query serialization, corrected `filters[IS_SILT][0]`/`filters[IS_BROKEN][0]` mappings, empty omission, date keys, and filtered requests without viewport bounds; source preserves viewport bounds for unfiltered loading. Server interpretation remains a separate unverified integration gate. |
| AC-003 | NOT VERIFIED | JVM tests cover date normalization, one-sided endpoints, Taiwan-to-UTC conversion, and inclusive end day. Date picker interaction, stable displayed formatting, and sheet anchoring need device evidence. |
| AC-004 | PASS | Coordinator/query-loader tests and source review cover filter retention on viewport reload, filtered requests without bounds, stale-response handling, and synchronized successful feature/result mapping in API order. No live server response was available. |
| AC-005 | NOT VERIFIED | Source/layout and result mapping support the requested columns/styles, but centering, 16sp sizing, dimensions, and the end-to-end Inspect-return flow need device observation. |
| AC-006 | NOT VERIFIED | Coordinator tests cover empty, error, and auth-expiry decision paths. User-visible Toast/Dialog/login behavior was not exercised on a device with a backend. |
| AC-007 | NOT VERIFIED | Source review shows Clear reloads the unfiltered scope and retains prior state on failure, but clear-failure behavior has no focused test and was not exercised with device/backend access. |
| AC-008 | NOT VERIFIED | Code review confirms Search no longer sets half-expanded and `onStart()` still makes reopened active results half-expanded. New instrumentation assertions compile, but the focused runtime case could not run because ADB failed. |
| AC-009 | NOT VERIFIED | Source retains compact square white fields and stable date state; date serialization/formatter has JVM coverage. Actual field appearance, date selection anchoring, and bottom-control visibility need device evidence. |
| AC-010 | NOT VERIFIED | JVM tests cover retention/order for 5,000 identifiable rows and viewport/offscreen Inspect logic. On-device memory stability, RecyclerView scrolling, map rendering, and temporary-line lifecycle remain unverified. |

## Regression Review and Classification

- No implementation failure was observed in the target diff, source review, JVM suite, Debug build, or Android test compilation.
- The AC-008 implementation diff matches the requested behavior. The only missing evidence for ISS-1124-07 is runtime interaction, unavailable due to the ADB environment failure.
- Blocking category: `environment`. Preserve the existing ADB/device, backend trace, and CI blockers.
- Route to `infrastructure`; once device access works, run the focused `GutterSearchBottomSheetCrashUiTest` cases for AC-008 and the remaining planned device/backend checks. Do not advance to Release while required evidence is NOT VERIFIED.

## Final Result

**NOT VERIFIED** — JVM tests, Debug build, and Android test compilation pass on exact revision `f9bd13d17d6ea98972217ca8f31b28d2ecef4b8e`. The AC-008 behavior is confirmed by code review and test compilation, but not runtime execution. Device, backend, and CI evidence remain unavailable.

## Focused Verification Rerun — Iteration 10

Date: 2026-11-25

### Revision and Worktree

- Exact revision under test: `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`.
- A clean source snapshot was extracted from this commit to `/private/tmp/feat1124-verify.DMHd38`; it used the committed AGP `9.5.1`. The developer worktree's pre-existing `gradle/libs.versions.toml` change (`9.5.2`) was preserved and excluded from the test snapshot.
- The source/test tree is unchanged from the earlier verified implementation revision `f9bd13d1`; commits between them only update task verification artifacts.
- A temporary ignored `local.properties` in the snapshot contained `MAPS_API_KEY=verification-placeholder`; no real key was read or copied. Build outputs and Gradle's writable user home stayed under `/private/tmp`.

### Focused Unit Tests

| Check | Command | Result | Evidence |
|---|---|---|---|
| Search-related JVM tests | `./gradlew :app:testDebugUnitTest --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest' --tests 'com.example.taoyuangutter.map.ScopeMapCoordinatorTest' --tests 'com.example.taoyuangutter.map.ScopeViewportLoaderQueryTest' --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' --tests 'com.example.taoyuangutter.map.ScopeViewportBoundsPolicyTest' --tests 'com.example.taoyuangutter.map.GutterSearchResultTest' --tests 'com.example.taoyuangutter.map.GutterSearchDateLabelFormatterTest' --offline --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 1m`; 24 tests, 0 failures, 0 errors, 0 skipped, across 7 classes. XML results are in `/private/tmp/feat1124-verify.DMHd38/app/build/test-results/testDebugUnitTest/`. |

The first sandboxed launch could not create a Gradle lock under the user's existing cache (`Operation not permitted`). The isolated retry initially used an invalid read-only dependency-cache root; correcting it to `/Users/a10362/.gradle/caches` allowed the offline run to complete. No repository source or test files changed during the run.

### Acceptance Criteria and Remaining Evidence

- AC-002 and AC-004 remain PASS for local serialization/coordinator evidence; this rerun passed their focused serializer, viewport-loader, and coordinator tests. Backend interpretation and filter-only request acceptance remain unverified.
- AC-003 date-label/serialization unit coverage passed; date picker interaction and panel anchoring remain NOT VERIFIED.
- AC-001, AC-005, AC-006, AC-007, AC-008, AC-009, and AC-010 remain NOT VERIFIED for the outstanding visual, device, backend, or high-volume runtime evidence described above. The instrumentation runtime was not run in this focused unit-test pass.
- CI remains NOT VERIFIED; no target-revision workflow result is available.

### Final Result

**NOT VERIFIED** — 24 focused JVM tests pass on the clean source snapshot for `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`. Required device/backend evidence and CI remain unavailable, so this result cannot advance to Release. `next_action: infrastructure`.

## Infrastructure Recovery and Instrumentation Rerun — Iteration 11

Date: 2026-11-25

### Revision and Device

- Exact revision under test: `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`, from the clean snapshot documented in Iteration 10.
- Device: serial `emulator-5554`; model `sdk_gphone16k_arm64`; Android 16 / API 36.
- Sandboxed `adb devices -l` still fails because it cannot install its smartsocket listener (`Operation not permitted`). The same read-only discovery succeeded with elevated execution, so ADB access is available for this verification when run in that scope.

### Focused Instrumentation Result

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| Filter-sheet instrumentation class | `:app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest --offline --no-daemon --console=plain` | FAIL — test fixture | App/test APKs compiled and installed. `openingSheetBuildsConditionTextFields` aborts during `MainShellActivity.onCreate()` because `TestSearchSheetHostFragment` is a private nested class; FragmentManager requires a public static fragment class. The sheet was never opened. The two height cases did not execute. |

Evidence: `/private/tmp/feat1124-verify.DMHd38/app/build/reports/androidTests/connected/debug/com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest.html` and the bounded case logcat under `/private/tmp/feat1124-verify.DMHd38/app/build/outputs/androidTest-results/connected/debug/`. The test source declares the fixture at `app/src/androidTest/java/com/example/taoyuangutter/map/GutterSearchBottomSheetCrashUiTest.kt:116`.

Classification: `implementation` test-fixture failure, recorded as `ISS-1124-08` (P2). This is not evidence that the product behavior violates AC-001 or AC-008; both remain NOT VERIFIED because the test did not reach the search sheet. Verification did not modify the fixture or production code.

### CI and Backend Checks

- GitHub PR search for `GTYang99/TaoYuanGutter` and `head:GTYang99:codex/feat/feat-1124`: no PR found.
- GitHub Actions workflow runs for this revision: `workflow_runs: []`; combined commit statuses: `statuses: []`. CI remains NOT VERIFIED.
- No local Postman collection or authenticated backend trace was available. Postman CLI collection listing returned `SecItemCopyMatching failed -50`; no backend request was sent. Filter-only request acceptance and server interpretation remain NOT VERIFIED.

### Routing and Final Result

The ADB sandbox restriction is documented and can be bypassed for test execution with elevated scope. The rerun exposed a repository test-fixture defect, so the verification failure is classified as `implementation` and routes to Debug. AC-001 and AC-008 remain NOT VERIFIED; no product behavior failure was observed. Backend integration and CI evidence are also still unavailable.

**FAIL (test-fixture implementation failure)** — the focused instrumentation run aborts before exercising the sheet. Fix `ISS-1124-08` through Debug, then rerun the focused instrumentation cases. Do not advance to Release.

## Independent Verification Rerun — Iteration 12

Date: 2026-11-26

### Revision and Test Environment

- Exact revision under test: `e52be14a04b086118a5aa6d30ae61b9a213ed2ae` on `codex/feat/feat-1124`.
- A clean source snapshot was extracted from that commit at `/private/tmp/feat1124-verify-current.2XdItH`. The task worktree was not used for builds or device testing. The snapshot used committed AGP `9.5.1` and a temporary `MAPS_API_KEY=verification-placeholder`; no real key was read or copied.
- JVM command: `./gradlew :app:testDebugUnitTest --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest' --tests 'com.example.taoyuangutter.map.ScopeMapCoordinatorTest' --tests 'com.example.taoyuangutter.map.ScopeViewportLoaderQueryTest' --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' --tests 'com.example.taoyuangutter.map.ScopeViewportBoundsPolicyTest' --tests 'com.example.taoyuangutter.map.GutterSearchResultTest' --tests 'com.example.taoyuangutter.map.GutterSearchDateLabelFormatterTest' --offline --no-daemon --console=plain`.
- JVM result: **PASS**, 24 tests across 7 classes, 0 failures/errors/skips; `BUILD SUCCESSFUL in 1m 38s`. XML results are under `/private/tmp/feat1124-verify-current.2XdItH/app/build/test-results/testDebugUnitTest/`.

### Focused Instrumentation

- Device: isolated `Medium_Phone` AVD, serial `emulator-5554`, model `sdk_gphone16k_arm64`, Android 16 / API 36. App package: `com.example.taoyuangutter`.
- Test scope: `openingSheetBuildsConditionTextFields` (AC-001 crash boundary), `submittingAndCompletingSearchKeepsExpandedSheetHeight`, and `reopeningActiveSearchStartsHalfExpanded` (AC-008 height behavior). Preconditions: booted AVD and test host with local filters; no account or backend request.
- Procedure: install the debug and Android-test APKs from the clean snapshot to `emulator-5554`, then run `adb -s emulator-5554 shell am instrument -w -e class com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest com.example.taoyuangutter.test/androidx.test.runner.AndroidJUnitRunner`.
- Result: **PASS — `OK (3 tests)`**. The host constructed the condition fields, the expanded sheet stayed expanded after search submission/result rendering, and reopening active search started half-expanded.
- ADB is sandbox-blocked for local sockets, so the AVD and explicit-serial ADB commands ran with elevated execution. A separate connected-Gradle attempt selected the attached physical Xperia `XQ-AU52` instead of the expected emulator; it was interrupted immediately after device selection and returned no test results. It may have begun APK installation. No further ADB commands were sent to that physical device. The successful run targeted only `emulator-5554`.

### Acceptance Criteria

| AC | Result | Evidence and remaining limit |
|---|---|---|
| AC-001 | NOT VERIFIED | The focused construction case passes and covers the reported field-construction crash. Main-map button/offline behavior and the required visual field/button checks were not exercised. |
| AC-002 | PASS | Serializer/options/viewport JVM tests pass for selected keys, codes, indexing, and bounds omission. Backend acceptance of filter-only requests and corrected semantics remains unverified. |
| AC-003 | NOT VERIFIED | Date serialization/label unit coverage passes; picker interaction, Taiwan display, sheet anchoring, and on-device controls were not checked. |
| AC-004 | PASS | Coordinator and viewport-loader tests pass for retained filters and synchronized local result handling. No live backend response was available. |
| AC-005 | NOT VERIFIED | Result mapping tests pass, but row typography, dimensions, styling, and end-to-end Inspect return were not visually tested. |
| AC-006 | NOT VERIFIED | Local coordinator paths are covered by tests; backend error/401 and user-visible Toast/Dialog/login behavior were not exercised. |
| AC-007 | NOT VERIFIED | Source and local tests cover clear/query state; failed-clear behavior and token-lifetime flow were not tested against a backend/device. |
| AC-008 | NOT VERIFIED | The two focused sheet-height cases pass on the AVD. The complete criterion also includes section collapse/icons, badge, loading/duplicate submission, scrolling, and upward swipe, which were not exercised in this run. |
| AC-009 | NOT VERIFIED | Formatter and serialization tests pass; visible field geometry and date picker anchoring were not checked on a device. |
| AC-010 | NOT VERIFIED | Result retention/mapping unit tests pass; on-device large-list scrolling, map overlay lifecycle, and memory stability remain unverified. |

### CI, Backend, and Regression

- GitHub PR search for the task branch returned no PR. Workflow runs for `e52be14a04b086118a5aa6d30ae61b9a213ed2ae` returned `workflow_runs: []`; combined commit statuses returned `statuses: []`. CI remains NOT VERIFIED.
- No authenticated test account or redacted backend request/response trace was available. Backend semantics remain NOT VERIFIED.
- The previous instrumentation-fixture issue `ISS-1124-08` is now independently verified by all three focused cases. No product-behavior failure was observed in this run.

### Final Result

**NOT VERIFIED** — 24 focused JVM tests and all 3 targeted AVD instrumentation cases pass on the clean snapshot for `e52be14a04b086118a5aa6d30ae61b9a213ed2ae`. Full visual/device acceptance, backend integration, and CI evidence remain missing. Keep `next_action: infrastructure`; do not advance to Release.
