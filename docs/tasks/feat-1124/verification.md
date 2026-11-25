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
