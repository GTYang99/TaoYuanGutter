# Verification Report — Search Sheet UI Fixes

## Revision and Environment

- Commit under test: `d4db5c1e4b854633e252acc2505601a84c44d227` (`fix(feat-1126): correct search sheet controls`).
- Task branch: `codex/feat/feat-1126`.
- Worktree was clean before verification. The later state-document commit `ba8275cd` contains no production or test changes.
- Emulator: `emulator-5554`, Medium_Phone(AVD), Android 16 / API 36.
- Package: `com.example.taoyuangutter`; build variant: Debug.

### Follow-up Revision

- Deselect-all checked-row fix: `2b1adde2b46282c76ab402c9558d896c34dfc2ab`.
- On Android 16 emulator, the targeted deselect-all case passed after asserting both the canonical host selection was empty and the open dialog's checked count was zero immediately after the toggle. The full six-case `GutterSearchBottomSheetCrashUiTest` class also passed on this revision.
- Targeted JVM tests and Debug build outputs are unchanged by this follow-up; Kotlin production and Android test sources compiled during the connected instrumentation invocation.

## Result

**NOT VERIFIED for the complete feat-1126 task.** The three follow-up UI fixes pass focused emulator checks, but the complete task acceptance criteria, combined cross-sheet/API flows, and hosted CI were not reverified on this revision.

## Focused Checks

| Check | Result | Evidence |
|---|---|---|
| `GutterSearchOptionsTest` + `ScopeSearchFiltersTest` | PASS | 8 tests, 0 failures/errors. |
| `:app:assembleDebug` | PASS | Ran on the fixed revision with the repository CI placeholder Maps key. |
| `:app:compileDebugAndroidTestKotlin` | PASS | Android test source compilation passed. |
| Focused `GutterSearchBottomSheetCrashUiTest` | PASS | 6/6 on Android 16 emulator. |
| `git diff --check` | PASS | No whitespace errors in the task diff. |
| Remote CI | NOT VERIFIED | No hosted workflow was run for this local revision. |

The test command used a temporary ignored `local.properties` with `MAPS_API_KEY=ci-placeholder`; shell cleanup removed it. No real key was accessed.

## Follow-up Issue Results

| Issue | Result | Evidence |
|---|---|---|
| ISS-1126-004: explicit deselect-all clears visible rows and persists | PASS | Updated emulator case asserts canonical selection empty and `ListView.checkedItemCount == 0` immediately after tapping 取消全選, with production-like host re-render callback, then asserts empty state remains after Back. |
| ISS-1126-004 regression guard: ordinary unconfirmed edit rolls back | PASS | `ordinaryDistrictEditStillRollsBackWhenDialogIsCanceled`; opening all-district selection is restored after Cancel. |
| ISS-1126-005: paired accordion sections | PASS | `expandingOneSectionCollapsesTheOther` checks conditions→results and results→conditions. |
| ISS-1126-006: active search opens fully expanded | PASS | `reopeningActiveSearchStartsFullyExpanded` asserts `STATE_EXPANDED`. |

## Acceptance Criteria

The following reports address the full approved feat-1126 task and are not inferred from this focused UI suite. The follow-up fix on `codex/feat/feat-1126` synchronizes the `BooleanArray` backing the dialog with the ListView and has passed the updated targeted case and full six-case search-sheet suite. The complete feat-1126 acceptance criteria remain:

| AC | Result | Reason |
|---|---|---|
| AC-001 | NOT VERIFIED | The tests cover the search selector but not both production sheet hosts and polygon synchronization together on this revision. |
| AC-002 | NOT VERIFIED | Request serialization and mapping tests pass, but combined all/partial Search interaction and backend trace were not rerun here. |
| AC-003 | NOT VERIFIED | Polygon source rendering was not exercised by this fix verification. |
| AC-004 | NOT VERIFIED | Full viewport-bounds behavior was not rerun on this revision. |
| AC-005 | NOT VERIFIED | App restart and both production sheet recreation paths were not exercised here. |
| AC-006 | NOT VERIFIED | Clear success/failure and retained result behavior were not exercised here. |
| AC-007 | NOT VERIFIED | Zero-selection search serialization and in-flight stale response behavior were not exercised here. |
| AC-008 | NOT VERIFIED | Earlier merge/source verification remains evidence for the source branch only; combined full regression and hosted CI were not re-run on this revision. |

## Routing

- No implementation failure was observed in the three follow-up UI behaviors.
- Keep the task in Verification. Run the remaining plan-mapped integration/regression checks and obtain CI before Release; do not treat this focused PASS as full-task PASS.
