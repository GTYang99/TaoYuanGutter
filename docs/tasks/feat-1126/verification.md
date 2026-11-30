# Verification Report

## Current Round — 2026-11-30

**Final result: FAIL.** Source review identifies ISS-1126-007, an implementation failure of AC-006. The 31 focused JVM tests pass, but they do not cover the failing production Clear interaction. Route to Debug before any production fix.

### Inputs and Revision

- Reviewed AGENTS.md, verification/testing/issue rules, requirement, knowledge resolution, analysis, approved plan and Plan Review, state, execution/debug reports, existing tests, Git diff, and CI evidence.
- Fixed revision: `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb`, branch `codex/feat/feat-1126`; working tree was clean at intake.
- Executed from `git archive` at `/private/tmp/feat1126-verification-89b2ef08-qvu_gezx`. All 1,021 tracked snapshot files matched their committed blob hashes after execution. Working checkout changes in this round are verification artifacts only.
- Environment: macOS arm64, bundled Android Studio JBR, Gradle 9.6.0, offline dependency resolution, Debug JVM tests. A new snapshot-only ignored `local.properties` used `MAPS_API_KEY=ci-placeholder` and the local SDK path; no existing secret file was read.
- Device: not used. Package: `com.example.taoyuangutter`. No APK install, backend query, emulator/physical-device interaction, merge, or deployment was performed.

### Executed Validation and Regression

- PASS: nine JVM suites, **31 tests, 0 failures, 0 errors, 0 skipped**, `BUILD SUCCESSFUL in 51s`; Debug production/test Kotlin compilation completed as part of the test task. This is not an APK assembly or Android test compilation result.
- Coverage: district ordering and invalid-value normalization; indexed search filter serialization and empty omission; filtered/unfiltered bounds policy and query forwarding; coordinator stale response, expired session, loading and failure/empty-result handling; overlay generation/defaults; district all/partial/none state; source/fallback mapping; persisted partial/empty selection.
- PASS: `git diff --check` for the current review artifact changes.
- CI: GitHub connector queries for the exact SHA returned `statuses: []` and `workflow_runs: []`. The workflow-run tool is restricted to PR-triggered runs, so this does not establish the absence of every possible push run. Hosted CI remains NOT VERIFIED. The checked-in workflow selects unrelated JVM suites and does not run the feat-1126 suites.
- Merge source review: `3a322af1` has parents `6a6c0e73` (search) and `d92f9f90` (layer); the merged assets are unchanged from the layer parent. Layer source verification records PASS on `215e59fe`. These facts do not prove the combined feature's runtime behavior.
- Supporting commands, XML reports, limitations and Clear control-flow evidence: [current-round evidence](evidence/verification-20261130-89b2ef08/review-evidence.md).

### Acceptance Criteria

| AC | Steps / evidence reviewed | Result | Actual result / limitation | Retry count |
|---|---|---|---|---|
| AC-001 | Inspect district-specific callback, generic-draft normalization, live dialog handling; district state/mapping JVM suites | NOT VERIFIED | Production cross-sheet visibility and polygon synchronization/no-request assertion were not executed. Clear-specific inconsistency is classified under AC-006. | 0 |
| AC-002 | Mapping and indexed serialization JVM tests; Search callback source review | NOT VERIFIED | Local tests pass; combined all/partial Search requests and required backend trace remain unexecuted. | 0 |
| AC-003 | Overlay/source/state JVM tests and imported layer verification | NOT VERIFIED | Local source mapping passes; combined full/partial/zero polygon rendering was not executed. | 0 |
| AC-004 | Bounds policy, loader forwarding, filter serializer JVM tests | NOT VERIFIED | Local request policy passes; plan-required real service evidence and complete combined field behavior remain unavailable in this round. | 0 |
| AC-005 | MainViewModel persistence JVM tests; sheet host/rebind source review | NOT VERIFIED | Partial and explicitly empty preference round trips pass; both sheet recreation paths and process restart with search state were not executed. | 0 |
| AC-006 | Trace Clear listener, canonical selection guard, final host draft assignment and successful result callbacks | FAIL | ISS-1126-007: already-all selection leaves the sheet with empty town codes; partial selection can restore old non-district criteria before the final EMPTY assignment. No subsequent success callback rebinds the draft. Evidence is source-based; no runtime Clear reproduction is claimed. | 0 |
| AC-007 | Empty serialization, bounds policy and coordinator stale/error JVM tests | NOT VERIFIED | Component tests pass; production zero-selection Search and newer draft preservation during in-flight/failed requests were not executed together. | 0 |
| AC-008 | Merge parents, source verification and asset diff; focused combined JVM suites | NOT VERIFIED | Merge provenance and local tests confirmed; combined runtime regression and hosted CI remain incomplete. | 0 |

### Issues, Limitations and Routing

- Blocking issue: ISS-1126-007, P2, `implementation_regression` / verification category `implementation`, AC-006. See issue-log.md and the evidence document for both Clear paths.
- Test coverage does not include production Clear or cross-sheet integration. `GutterSearchBottomSheetCrashUiTest.TestSearchSheetHostFragment.onClearRequested()` is a no-op and its rollback method ignores the production revision guard. Its historical six-case PASS cannot establish those host behaviors.
- The initial sandboxed Gradle attempt could not create the wrapper cache lock. The permission-enabled offline retry succeeded; this is not a remaining test blocker.
- Stopped additional runtime exploration after obtaining enough source evidence to classify the failure. No production/test changes, requirement edits, or new Debug work were performed.
- Next action: `debug`; the subsequent fix must be committed and independently reverified. Release is blocked by AC-006 FAIL and the remaining NOT VERIFIED evidence.
- Resulting state: `phase: verification`, `status: verification_failed`, `next_action: debug`.

---

## Historical Round — Search Sheet UI Fixes

The following evidence is preserved from the earlier focused UI review. It is not a new execution in the current round.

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
