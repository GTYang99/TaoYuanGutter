# feat-1124 Developer Execution Report

Date: 2026-11-24

## Implementation

- Added a typed condition model and deterministic query serialization for the approved text fields, dates, and indexed multi-select filters.
- Added the online map filter entry, collapsible conditions/results sheet, option selectors, result list, status chips, loading guard, and active-result count badge. The legacy offline map keeps the entry hidden.
- Routed viewport and explicit searches through the existing scope loader/coordinator. Current filters follow viewport reloads; stale requests and responses from a previous token session cannot replace current map state.
- Kept map lines, rows, and count synchronized on successful responses. Empty filtered responses retain the prior result snapshot; the first empty filtered response clears the map. Clear failures restore the previous filter state and content.
- Connected drawable result rows to the existing Polyline-based Inspect flow, including camera focus, temporary highlight, hidden-layer visibility restoration, and disabled Inspect explanations for identifiable rows without drawable lines.
- Added focused JVM tests for query serialization/date boundaries, option source order, result mapping, hidden-line availability, coordinator empty/error/stale-response behavior.

## Developer Validation

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit tests and Debug APK | `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain` | PASS | Gradle reported `BUILD SUCCESSFUL`; process exit code 0. Existing Gradle/Android plugin deprecation warnings remain. |
| APK | `:app:assembleDebug` | PASS | `app/build/outputs/apk/debug/app-debug.apk` |
| Package | Gradle `applicationId` | `com.example.taoyuangutter` | Build variant: `debug`. |
| Git staging review | `git diff --cached --name-only` | PASS | Only feat-1124 source, tests, resources, and task artifacts were staged. |
| Whitespace review | `git diff --cached --check` | PASS | The staged feat-1124 changes contain no whitespace errors. |

The first sandboxed Gradle attempt could not create the external Gradle wrapper cache lock (`Operation not permitted`). The same validation command was rerun with controlled cache-write permission and passed. No source files were affected by the failed attempt.

## User Correction Implementation

- Matched Clear and Search button height, weight, minimum size, insets, and corner radius.
- Added persistent labels above condition text fields to prevent SPI_NUM and XY_NUM titles from overlapping their inputs.
- Added a visible drag handle and configured the active search results sheet to start at a draggable partial height, with an expanded full-page state.
- Changed scope queries so any active filter omits all four viewport bounds. Unfiltered viewport queries still require and send visible bounds.
- Added focused tests for bounds policy and for filtered queries running without map bounds.

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit tests and Debug APK after corrections | `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain` | PASS | Gradle reported `BUILD SUCCESSFUL`; process exit code 0. |
| Scoped whitespace review | `git show --check --oneline HEAD` | PASS | Correction commit contains no whitespace errors. |
| Correction commit | `git log -1 --oneline` | PASS | `8db8068a` (`fix(feat-1124): refine search sheet and filter queries`). |

Backend acceptance of filter-only requests and physical-device interaction remain NOT VERIFIED. CI remains NOT RUN.

## Follow-up Bugfix — 2026-11-24

- Kept the search sheet anchored after date selection, constrained date values to a fixed-height single line, and retained the approved Taiwan-to-UTC query behavior. The user clarified that the date issue was panel displacement/clipping rather than a result-day shift.
- Search now collapses conditions and expands results. SPI_NUM and XY_NUM boxes have white fill. Result status outlines hug their labels, and the operation is a black outlined white `檢視` button.
- Filtered responses retain all result rows, order, and count, but only render line geometries intersecting the current map viewport. An offscreen drawable row remains Inspect-enabled from source geometry; its line is drawn temporarily for Inspect and removed/restored on return or failure.
- Added tests for stable date formatting, viewport-crossing geometry, offscreen row Inspect availability, temporary polyline cleanup, and preserving 5,000 mapped rows.

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit tests and Debug APK | `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 33s`; 51 actionable tasks, 24 executed. Existing Android Gradle deprecation warnings remain. |
| APK | `:app:assembleDebug` | PASS | `app/build/outputs/apk/debug/app-debug.apk` (debug, 47 MB). |
| Staged whitespace review | `git diff --cached --check` | PASS | Clean before the fix commit. |
| Physical-device availability | `adb devices -l` | NOT VERIFIED | ADB could not start: `could not install *smartsocket* listener: Operation not permitted`. Date-panel geometry, row styling, and high-volume runtime stability need device verification. |
| CI | CI build/test | NOT RUN | Not available from this developer checkout. |

The initial sandboxed Gradle attempt could not acquire the external wrapper lock (`Operation not permitted`). The same command was rerun with controlled cache-write permission and passed. No project files were changed by the failed attempt.

## Acceptance Criteria Traceability

| AC | Implementation/evidence | Developer result |
|---|---|---|
| AC-001 | Online-only entry and filter sheet in `MapWorkspaceFragment`, `MainBlockingUiController`, and layouts; matching button dimensions, labels above SPI_NUM/XY_NUM, and white text field fill. | Implementation compiled; button/field rendering NOT VERIFIED on device. |
| AC-002 | `ScopeSearchFiltersTest` verifies selected query keys, values, and zero-based indexes; `ScopeViewportLoaderQueryTest` verifies filtered requests omit bounds while unfiltered requests still require visible bounds. | Local PASS. Backend acceptance of filter-only request compatibility NOT VERIFIED. |
| AC-003 | Date unit tests verify Taiwan-to-UTC conversion, one-sided endpoints, reversal, and end-of-day boundary; date label formatter fixes Gregorian one-line values. | Local PASS; sheet anchoring after selection NOT VERIFIED on device. Backend parsing/inclusive-date behavior NOT VERIFIED. |
| AC-004 | `ScopeMapCoordinatorTest`, `ScopeViewportBoundsPolicyTest`, and `ScopeViewportLoaderQueryTest` cover latest response, empty results, active-filter omission of bounds, and unfiltered bounds requirements. | Local PASS; pan/zoom flow and backend acceptance of filter-only requests NOT VERIFIED. |
| AC-005 | Result mapping/controller tests cover missing identifiers, nondrawable rows, unknown state, hidden drawable lines, offscreen geometry Inspect availability, and temporary line cleanup. | Local PASS; row styling and end-to-end Inspect NOT VERIFIED on device. |
| AC-006 | Coordinator tests cover first-empty clearing, retained-empty behavior, query failures, and stale sessions; existing auth-expiry route is reused. | Local PASS for coordinator behavior; Toast/Dialog/401 UI NOT VERIFIED on device. |
| AC-007 | Token-scoped state reset and failed-clear restoration are implemented. | NOT VERIFIED end-to-end; no backend/device clear-failure run. |
| AC-008 | Count derives from retained rows; Search collapses conditions and expands results; active results retain the prior draggable half/full sheet behavior. | Code compiled; section and drag interaction NOT VERIFIED on device. |
| AC-009 | White text-field fill and stable date label format are implemented; date selection restores the prior sheet state after field rebuild. | Formatter unit test PASS; bottom-control clipping behavior NOT VERIFIED on device. |
| AC-010 | Viewport selector, offscreen Inspect mapping/cleanup tests, and 5,000-row mapping test cover full list/count with viewport-limited overlays. | JVM PASS; high-volume crash prevention NOT VERIFIED on device; full response parsing can still exhaust memory. |

## Verification Handoff

- Feature implementation commit: `2422b154` (`feat(feat-1124): add main-map filtered search`).
- User correction commit: `8db8068a` (`fix(feat-1124): refine search sheet and filter queries`).
- Follow-up bugfix commit: `1f3e65ff` (`fix(feat-1124): stabilize search sheet and large results`).
- Branch: `codex/feat/feat-1124`.
- APK: `app/build/outputs/apk/debug/app-debug.apk` (debug; package `com.example.taoyuangutter`).
- Preconditions: Android 9+ device, test backend selected, valid test session, and data covering drawable and nondrawable result rows. Use the team's approved test account; credentials are not recorded here.
- Physical device evidence: NOT VERIFIED. Record device serial, model, and Android version in Independent Verification.
- Backend trace: NOT VERIFIED. Before claiming integration PASS, capture redacted requests/responses for the corrected `IS_SILT`/`IS_BROKEN` codes, one-sided dates, and inclusive UTC end date.
- CI: NOT RUN in this developer checkout; CI build/test remain pending.
- Merge/deployment: not performed.

Only feat-1124 paths were committed. The pre-existing user change in `gradle/libs.versions.toml` remains unstaged and untouched. The follow-up fix is ready for Independent Verification; backend compatibility, physical-device UI/high-volume behavior, and CI evidence remain required before Release.

## Follow-up Bugfix — Iteration 7

- Replaced the ambiguous section chevrons with circular plus/minus vector icons; collapsing conditions now hides the fields and Clear/Search row as one unit.
- Made the SPI_NUM/XY_NUM field boxes 40dp tall, white, and square-cornered while retaining a 48dp interactive touch target.
- Centered the status header and status label; both the status chip and `檢視` control now use 16sp text and a 36dp matching height. The Inspect button is white with black text/border and a 0.5dp corner radius. Clear/Search labels use 16sp text.
- Updated silt choices to 0=無, 1=輕度, 2=嚴重 and structural-damage choices to 0=否, 1=是. Both filters are single-choice and serialize only to their `[0]` query key. Production form mappings were not changed.

| Check | Command | Result | Notes |
|---|---|---|---|
| Debug build | `./gradlew :app:assembleDebug --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 52s`; debug APK at `app/build/outputs/apk/debug/app-debug.apk` (47 MB), package `com.example.taoyuangutter`. |
| Unit tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 16s`; includes updated option and exact query-map assertions. |
| Whitespace/source-reference review | `git diff --check` and search for removed option/icon bindings | PASS | No whitespace errors or stale `brokenLevels`/chevron resource references in app source/tests. |
| Physical-device availability | `adb devices -l` | NOT VERIFIED | ADB server failed to start: `could not install *smartsocket* listener: Operation not permitted`; visual spacing, touch target, and collapse interaction need device verification. |
| Backend request trace | Search requests for corrected option codes | NOT VERIFIED | No test-backend request/response trace was available. |
| CI | CI build/test | NOT RUN | Not available from this developer checkout. |

The first sandboxed Gradle attempts were blocked before compilation by the external wrapper-lock permission. Retrying the build and unit-test tasks with controlled Gradle cache permission succeeded. The existing unrelated `gradle/libs.versions.toml` change remains untouched and unstaged.

### Iteration 7 Acceptance Criteria Evidence

| AC | Implementation/evidence | Developer result |
|---|---|---|
| AC-001 | Equal 48dp Clear/Search controls with 16sp labels; 40dp square white entry boxes and a 48dp touch target. Debug resources compiled. | Build PASS; visual layout NOT VERIFIED on device. |
| AC-002 | Updated options and `ScopeSearchFiltersTest` exact-map expectation confirm `IS_SILT`/`IS_BROKEN` each use index 0 only. | Unit tests PASS; backend interpretation NOT VERIFIED. |
| AC-005 | Centered status header/pill, matching 16sp labels and 36dp heights, 0.5dp Inspect outline. | Build PASS; device appearance NOT VERIFIED. |
| AC-008 | Circular plus/minus icons and one conditions content container holding fields and Clear/Search. | Build PASS; interaction NOT VERIFIED on device. |
| AC-009 | Prior date-panel fix remains unchanged; compact field dimensions adjusted. | Prior date tests/build PASS; current sheet geometry NOT VERIFIED on device. |

Implementation fix commit: `e3fc4b7d` (`fix(feat-1124): refine search filters and result controls`). Independent Verification must target this fixed revision; physical device appearance, corrected backend filter interpretation, and CI remain pending.

## Follow-up Crash Fix — 2026-11-25

- Root cause: `TextInputLayout.addView()` requires `LinearLayout.LayoutParams`; `addTextField()` supplied the base `ViewGroup.LayoutParams`, matching the user's `ClassCastException` stack trace.
- Fix: changed only the parameter subclass while keeping both dimensions `MATCH_PARENT`.
- Regression coverage: added `GutterSearchBottomSheetCrashUiTest`, which opens the sheet under a minimal host fragment and waits for `onViewCreated()` to build its condition fields. This exercises the failure boundary and would crash with the previous parameter type.

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| Debug APK build | `./gradlew :app:assembleDebug --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 17s`; debug APK at `app/build/outputs/apk/debug/app-debug.apk`, package `com.example.taoyuangutter`. |
| Android instrumentation test and APK compilation | `./gradlew :app:compileDebugAndroidTestKotlin :app:assembleDebug --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 24s`; the new crash regression test compiles. |
| Instrumentation runtime | `GutterSearchBottomSheetCrashUiTest.openingSheetBuildsConditionTextFields` | NOT VERIFIED | ADB failed to start its smartsocket listener (`Operation not permitted`), so no Android device/emulator was available to execute the test. |
| Diff whitespace check | `git diff --check` | PASS | No whitespace errors in the scoped source and task changes. |

The first sandboxed Gradle launch could not create a lock under the existing external Gradle wrapper cache (`Operation not permitted`). Both successful builds were rerun with controlled cache access. Each build used a temporary `MAPS_API_KEY=verification-placeholder` in ignored `local.properties`; the file was removed automatically after the command. No real key was read or copied.

| AC | Evidence | Developer result |
|---|---|---|
| AC-001 | User's stack trace pinpoints the filter-sheet field construction crash; source now uses `LinearLayout.LayoutParams`; focused instrumentation regression test compiles. | Build PASS; runtime recovery NOT VERIFIED without ADB/device access. |

The fix is ready for independent Verification on the new committed revision. Do not reuse the previous revision's verification result. Backend evidence, device interaction, and CI remain outstanding.

- Implementation fix commit: `f590154e` (`fix(feat-1124): prevent filter sheet crash`).
- Branch: `codex/feat/feat-1124`.
- Post-commit worktree review: only the pre-existing user modification in `gradle/libs.versions.toml` remains unstaged; no feat-1124 source or task changes are uncommitted.


## Follow-up Search Sheet Height Fix — 2026-11-25

- Requirement correction: submitting/completing a search preserves the current height of the open sheet. Reopening an active search still starts partially expanded and remains draggable.
- Root cause: the Search click handler called `setSheetState(STATE_HALF_EXPANDED)` immediately after `onSearchRequested()` when filters became active. The callback marks filters active synchronously before starting the asynchronous query, so a full-height sheet moved down on Search. The separate `onStart()` half-expanded default applies only when opening an already-active sheet and remains unchanged.
- Fix: removed the Search-handler transition and its now-unused private helper.
- Regression coverage: `GutterSearchBottomSheetCrashUiTest` now checks that Search followed by completed-result rendering leaves an expanded sheet expanded, and that reopening active search still starts half-expanded.

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| JVM tests, Debug APK, instrumentation compilation | `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 25s`; 67 actionable tasks, 33 executed. Existing AGP/Kotlin deprecation warnings remain. |
| Instrumentation runtime | `GutterSearchBottomSheetCrashUiTest.submittingAndCompletingSearchKeepsExpandedSheetHeight` and `reopeningActiveSearchStartsHalfExpanded` | NOT VERIFIED | `adb devices -l` failed: `could not install *smartsocket* listener: Operation not permitted`; no emulator/device was available. |
| Diff whitespace check | `git diff --check` | PASS | No whitespace errors in task files. |

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`; variant `debug`; package `com.example.taoyuangutter`. The existing ignored `local.properties` was used without reading or changing its contents. No backend request or network call was made by these checks.

| AC | Evidence | Developer result |
|---|---|---|
| AC-008 | The Search-handler half-expanded assignment is removed; `onStart()` still initializes reopened active search as half-expanded; focused instrumentation cases compile. | Build/JVM/instrumentation compilation PASS; runtime interaction NOT VERIFIED because ADB is unavailable. |

The change is ready for independent Verification on the new committed revision. Prior verification evidence for commit `5f544a4c` is not reused. Backend integration and CI remain outstanding.


- Implementation commit: `6cd47fce` (`fix(feat-1124): keep search sheet height`).
- Branch: `codex/feat/feat-1124`.
- Post-commit worktree review: only the pre-existing user change in `gradle/libs.versions.toml` remains unstaged.

## Debug Fix — ISS-1124-08 Instrumentation Host Visibility

- Root cause: `TestSearchSheetHostFragment` was private, so FragmentManager rejected it before opening the search sheet. The only code change for this fix is to make the nested fixture public; it remains a static nested Kotlin class with an implicit public no-argument constructor.
- AC mapping: the focused sheet-construction case exercises the AC-001 setup boundary; two height cases exercise AC-008 behavior. These cases passed below. They do not by themselves provide full visual, collapse/drag, backend, or end-to-end acceptance evidence for either AC.

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| Android app and instrumentation compilation | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest --offline --no-daemon --console=plain` (using temporary `debug.properties` with `MAPS_API_KEY=verification-placeholder`) | PASS | `:app:compileDebugKotlin`, `:app:compileDebugAndroidTestKotlin`, and both APK packaging tasks completed. The Gradle task later returned failure on the attached physical device, documented next. The placeholder file was removed automatically; no real key was read or changed. |
| Connected physical-device run | Same Gradle command; device XQ-AU52, Android 12 | ENVIRONMENT FAILURE | All three cases stopped at `DialogFragment.show()` with `IllegalStateException: Can not perform this action after onSaveInstanceState`. Read-only device inspection showed `mWakefulness=Asleep` and focus on Xperia Launcher. This run is not product behavior evidence; the sleeping device was not woken or changed. |
| Focused instrumentation runtime | `adb -s emulator-5554 install -r -d app/build/outputs/apk/debug/app-debug.apk && adb -s emulator-5554 install -r -d app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk && adb -s emulator-5554 shell am instrument -w -e class com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest com.example.taoyuangutter.test/androidx.test.runner.AndroidJUnitRunner` | PASS | Medium_Phone AVD, model `sdk_gphone16k_arm64`, Android 16 / API 36. Output: `OK (3 tests)`; sheet construction, search-height preservation, and reopening active search all executed. APK install used `-d` to allow the debug build's version code without uninstalling existing emulator data. |
| Scoped whitespace review | `git diff --check` | PASS | No whitespace errors in the fixture and task artifact changes. |

The first attempt without a temporary debug placeholder stopped at manifest processing because this worktree has no `MAPS_API_KEY`. A temporary, non-secret `debug.properties` placeholder enabled compilation and was removed after the command. The attached physical Xperia is asleep, so runtime evidence is from the isolated AVD only. Backend evidence, complete device UI acceptance, and CI remain NOT VERIFIED.

- Implementation result: public test-host fixture and focused instrumentation suite ready for Independent Verification on the committed revision.
- Implementation commit: `48b42526836e1c9d51577dbaea59f499f87144f3` (`fix(feat-1124): expose search sheet test host`) on `codex/feat/feat-1124`.
