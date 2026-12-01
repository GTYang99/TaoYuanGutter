# Verification Report

## Taipei-target UI/API Re-verification — 2026-12-01

**Overall result: NOT VERIFIED; do not advance to Release.** Executed on fixed code revision `2a510a20886b01916592d27630a2eae958b2d4b2`; source files are unchanged. The user explicitly directed testing against Taipei. Only read-only authenticated `scopeSearch` GET requests were made; no credentials or response bodies were retained. Redacted case evidence: [Taipei UI/API summary](evidence/reverification-20261201-2a510a20/taipei-production-ui-api.json).

| AC | Result | Evidence and remaining gap |
|---|---|---|
| AC-001 | NOT VERIFIED | Production cross-sheet partial selection sync passed in both directions and caused no request. The full all/one/multiple/zero selection matrix from either control is not complete. |
| AC-002 | PASS | Taipei returned HTTP 200 for all 13 unique ordered town codes and for the exact partial pair `3201, 3202`. |
| AC-003 | NOT VERIFIED | Existing MainActivity and offline-polygon tests pass, but production rendering for all, partial, and zero districts across the polygon layers was not observed together. |
| AC-004 | PASS | Live requests omitted bounds when town or other filters were applied; zero-filter and Clear requests included all four visible bounds. Taipei returned HTTP 200. |
| AC-005 | NOT VERIFIED | Same-process production sheet close/reopen sync passed; prior process-stop overlay preference test passed. Post-restart synchronized state in both production sheets with token-scoped applied-search state remains unverified. |
| AC-006 | PASS | Clear success returned HTTP 200 with bounds and reset criteria/all 13 districts. During a single controlled Wi-Fi-off failure, both sheets remained 13/13, the displayed count remained 10221, and the coordinator failure test confirms no replacement draw callback. Wi-Fi was restored. |
| AC-007 | NOT VERIFIED | Zero-district request behavior passed with and without another filter. Production draft preservation during a newer selection while a request is in flight or failing remains unverified. |
| AC-008 | PASS | Merge provenance/assets are recorded in `execution-report.md`; fixed revision retains both feature paths. Focused JVM/instrumentation evidence and hosted Android CI #38 pass. |

The map load indicator displayed a failure while the deliberate Clear network failure was active; this was the expected scopeSearch failure state, not evidence of polygon rendering failure. The test did not retry that failed case. Remaining gaps are AC-001, AC-003, AC-005, and AC-007. The earlier infrastructure blocker about an unconfirmed backend target is resolved by the user's Taipei direction and the successful/redacted request evidence; task-level verification remains incomplete.

## Earlier Re-verification Round — 2026-12-01 (superseded by the Taipei-target round above)

**Result: NOT VERIFIED for the complete task.** Rechecked fixed revision `2a510a20886b01916592d27630a2eae958b2d4b2` from the isolated snapshot. Application source is unchanged through current `HEAD` `0c60fbfd`.

- Seven focused JVM suites: **PASS, 26/26** (zero failures/errors/skips). Coverage includes district state, ordered town-code mapping, indexed serialization, bounds omission/retention, coordinator stale/error responses, and filtered-result retention. Forced execution completed in 28s. Three unrelated deprecation warnings remain in `StoreDitchResponseParsingTest` compilation.
- Emulator `emulator-5554`, model `sdk_gphone16k_arm64`, Android 16/API 36, package `com.example.taoyuangutter`: production `MainActivity` polygon display/layer-toggle test **PASS, 1/1**. Then persisted two districts and one disabled layer, ran `adb shell am force-stop com.example.taoyuangutter`, and relaunched for the verification case: **2/2 PASS** across save/read tests. This proves overlay preference persistence through an actual app-process stop; it does not cover search draft/token state or recreation of both production sheets.
- Earlier focused integration selection remains **24/24 PASS**, including the isolated 20-round stress case **1/1**. One SQLite teardown log was not reproduced and remains a diagnostic observation. Combined instrumentation evidence across those runs: **27/27 PASS**.
- Hosted Android CI #38 remains PASS on `ad316d15545dda0fea87e0fb0f29ffcadfcd29e9`; it runs unrelated JVM suites and Debug build, not feat-1126-specific tests. User-reported manual map check remains PASS.
- New JUnit XML, device logs, and summaries: [re-verification evidence](evidence/reverification-20261201-2a510a20/).

| AC | Result | Evidence gained this round; remaining gap |
|---|---|---|
| AC-001 | NOT VERIFIED | Fixture cases pass; production cross-sheet sync and no-request behavior across selection states remain untested together. |
| AC-002 | NOT VERIFIED | Mapping/serialization suites pass; production Search submission and authenticated request trace remain missing. |
| AC-003 | NOT VERIFIED | Production MainActivity displays and toggles polygon layers; full/partial/zero district rendering together in production host remains incomplete. |
| AC-004 | NOT VERIFIED | Bounds policy and loader query suites pass; production request/response trace remains missing. |
| AC-005 | NOT VERIFIED | Overlay district/layer preferences survive actual force-stop; search state and both production sheet recreation paths remain unverified. |
| AC-006 | NOT VERIFIED | Coordinator error/filtered-result retention tests pass; real Clear bounded reload and map/list/count retention after reload failure remain untested. |
| AC-007 | NOT VERIFIED | Coordinator stale/error cases and zero-filter component behavior pass; production zero-district request and draft preservation under failure remain untested. |
| AC-008 | NOT VERIFIED | Focused component and host regressions plus hosted CI pass; full combined feature regression remains incomplete. |

Verification remains **NOT VERIFIED**. Local JVM/emulator evidence is complete for the available test setup. Remaining authenticated production-host and backend scenarios require a non-production test session and controlled response evidence; these are recorded as environment blocker ISS-1126-010 in [infrastructure evidence](infrastructure.md). State routes to Infrastructure.

## Integration Evidence Round — 2026-12-01

**Interim result: focused integration PASS; complete task remains NOT VERIFIED.** Fixed revision `2a510a20886b01916592d27630a2eae958b2d4b2`, branch `codex/feat/feat-1126`, clean at intake. Tests ran from an immutable archive; all 1,064 tracked blobs matched after execution.

- Build plus two small JVM suites (`GutterSearchOptionsTest`, `ScopeSearchFiltersTest`): PASS; `BUILD SUCCESSFUL in 46s`, 8/8 tests.
- Emulator `emulator-5554`, `sdk_gphone16k_arm64`, Android 16/API 36; package `com.example.taoyuangutter`. Selected instrumentation: `GutterSearchBottomSheetCrashUiTest` (9), `OfflinePolygonRestartInstrumentedTest` (2), `OfflinePolygonDataStoreInstrumentedTest` (9), and four focused `OfflinePolygonMapHostInstrumentedTest` methods (map workspace/layer toggles, district all/individual selection, newest generation, 20-round churn): PASS, 24/24.
- The 20-round churn case was also run alone once: PASS, 1/1. The combined run logged one `OfflinePolygonTile` exception when a POSSIBLE tile query met a closed SQLite connection pool during teardown. It was not reproduced in the isolated rerun; no test assertion failed. Retain as a diagnostic observation, not a confirmed user-visible regression.
- Coverage limits: the search-sheet cases use a host fixture; the restart case closes/relaunches `ActivityScenario` but does not force-stop the Android process; the selected tests do not issue authenticated production `scopeSearch` requests or exercise real bounded-query failure retention. The previous MainActivity pixel test remains PASS on source-identical `b8f129dc` and was not repeated.
- Hosted CI: published the task branch and ran [Android CI #38](https://github.com/GTYang99/TaoYuanGutter/actions/runs/46571023543) on `ad316d15545dda0fea87e0fb0f29ffcadfcd29e9`. The unit-test and Debug APK steps both completed successfully. This commit differs from fixed test revision `2a510a20` only in task documentation/evidence; `app/` is unchanged.
- CI scope: `.github/workflows/android-ci.yml` runs five JVM suites that do not include the feat-1126 selector/rendering tests, plus a Debug build. The feat-1126 focused suites are separately covered by the local 8-unit/24-instrumentation results above.
- Evidence: [integration outputs, JUnit XML, and CI run summary](evidence/integration-20261201-2a510a20/).

| AC | Result | Current evidence gap |
|---|---|---|
| AC-001 | NOT VERIFIED | Fixture UI and layer-selection cases pass; production cross-sheet state synchronization/no-request behavior is not exercised together. |
| AC-002 | NOT VERIFIED | Mapping tests pass; production Search submission and backend trace are missing. |
| AC-003 | NOT VERIFIED | Local data, layer UI, and source-identical MainActivity pixel case pass; full host rendering for all/partial/zero district selections is incomplete. |
| AC-004 | NOT VERIFIED | No production bounded/filter-only request trace or backend response evidence. |
| AC-005 | NOT VERIFIED | Preferences survive Activity close/relaunch, but actual process-stop/restart and both sheet recreation paths are unverified. |
| AC-006 | NOT VERIFIED | Clear UI fixture passes; real bounded reload and failed-reload retention of map/list/count are unverified. |
| AC-007 | NOT VERIFIED | No authenticated zero-district request or concurrent stale/error response integration evidence. |
| AC-008 | NOT VERIFIED | Source merge and focused component tests are recorded; full combined feature regression and hosted CI are incomplete. |

Hosted CI is PASS. The overall task remains `verification_not_verified` because the acceptance-criteria gaps in the table remain.

## Focused Round — 2026-12-01, Current Revision

**Round result: NOT VERIFIED for feat-1126 as a whole; no new defect found in the reviewed change.** Fixed revision `c870659d763a18d05c332f6e9755898e515ca8cc`, branch `codex/feat/feat-1126`, worktree clean at intake. The commit since the prior map-host pass changes task documentation and evidence only; `git diff b8f129dc..HEAD -- app/` is empty. Tests ran from an immutable archive with 1,060 tracked blob hashes checked and zero mismatches.

- Focused JVM selection: `GutterSearchOptionsTest` and `ScopeSearchFiltersTest` — PASS, 8/8, zero failures/errors/skips (`BUILD SUCCESSFUL in 34s`). XML and integrity evidence: [current round](evidence/reverification-20261201-c870659d/).
- No emulator case was rerun in this compact round. The MainActivity camera/render case passed 1/1 on `b8f129dc`; the app source and Android test source are unchanged through `c870659d`, so that result remains applicable to the same executable code.
- User-reported manual map check remains PASS. Hosted CI has no PASS evidence in the current task record and remains NOT VERIFIED.
- No production or test source changed. No new implementation failure or regression was found in this round.

| Acceptance criterion | Result | Remaining evidence |
|---|---|---|
| AC-001 | NOT VERIFIED | Production cross-sheet all/partial/zero synchronization and no-request behavior are not covered by these two JVM suites. |
| AC-002 | NOT VERIFIED | Unit mapping tests exist, but production Search submission and backend trace remain missing. |
| AC-003 | NOT VERIFIED | MainActivity polygon snapshot passed on source-identical `b8f129dc`; end-to-end full/partial/zero district rendering is still incomplete. |
| AC-004 | NOT VERIFIED | These suites do not verify production request bounds behavior or backend requests. |
| AC-005 | NOT VERIFIED | Production sheet recreation and process-restart selection persistence were not tested. |
| AC-006 | NOT VERIFIED | Focused Clear sheet handoff passed previously; real bounded reload and failed-reload map/list/count retention remain untested. |
| AC-007 | NOT VERIFIED | Production zero-selection request and in-flight/error preservation remain untested. |
| AC-008 | NOT VERIFIED | Merge provenance and focused subcases are recorded, but the complete combined regression gate and hosted CI are not verified. |

Resulting state: `phase: verification`, `status: verification_not_verified`, `next_action: verification`.

## Focused Re-verification — 2026-12-01, ISS-1126-009

**Focused result: PASS; overall feat-1126 remains NOT VERIFIED.** The user reports the manual map check completed without errors. The original MainActivity map-host case also passed once on fixed revision `b8f129dc75b4b458a7b36c45ef0a079a383dfb0d`; the earlier timeout was not reproduced. Its historical cause remains unknown.

- Intake revision: `b8f129dc75b4b458a7b36c45ef0a079a383dfb0d`, branch `codex/feat/feat-1126`; worktree clean at intake. Tests ran from an immutable `/private/tmp` archive. All 1,056 committed blobs in the snapshot matched after execution.
- Environment: `emulator-5554`, `sdk_gphone16k_arm64`, Android 16/API 36; package `com.example.taoyuangutter`. A local Maps key was configured but never printed. Before the test, Wi-Fi was on, the default network was validated, and `maps.google.com` resolved and replied to ping.
- Build: `:app:assembleDebug :app:assembleDebugAndroidTest` — PASS (`BUILD SUCCESSFUL`, 45s).
- Small JVM tests: `GutterSearchOptionsTest` and `ScopeSearchFiltersTest` — PASS, 8/8.
- Focused instrumentation: `OfflinePolygonMapHostInstrumentedTest#mainActivityOfflineMapShowsAndTogglesBothGeoPackageLayers` — PASS, 1/1 in 14.729s. It passed the camera-idle wait, map-loaded wait, and both LEGACY/POSSIBLE map snapshot color assertions, after exercising host layer toggles.
- Scoped logcat captured after clearing the emulator log buffer contained no Maps authorization, `INVALID_ARGUMENT`, DNS, or runtime errors; only the normal AndroidRuntime exit. The runner summary is `OK (1 test)`; its `INSTRUMENTATION_CODE: -1` is not used as the result signal.
- User manual check: reported PASS, no visible error; retained as user-reported evidence, separate from the executed instrumentation result.
- Artifacts: [focused evidence](evidence/reverification-20261201-b8f129dc/).

This resolves the current camera-idle verification blocker by passing the same case on the new fixed revision. It does not prove the cause of the two earlier timeouts. AC-003's full all/partial/zero district rendering and AC-008's complete combined regression scope, as well as other previously listed acceptance criteria and hosted CI, still need their own evidence. No production or test source changed.

| Focused check | Result | Evidence |
|---|---|---|
| User manual map check | PASS (user reported) | User reported no visible error. |
| Debug and AndroidTest APK build | PASS | Fixed revision build completed in 45s. |
| Two targeted JVM suites | PASS | 8 tests, 0 failures/errors/skips. |
| MainActivity offline map-host camera/render case | PASS | Camera idle, map loaded, LEGACY and POSSIBLE snapshot color assertions passed. |
| Original timeout root cause | NOT VERIFIED | No contemporaneous SDK/network log exists for the original failed process; current run passing does not identify the historical cause. |

Resulting state: `phase: verification`, `status: verification_not_verified`, `next_action: verification`.

## Prior Round — 2026-12-01, ISS-1126-008 Re-Verification

**Result: NOT VERIFIED for feat-1126 as a whole.** The stale-dialog fix passes its focused emulator case and 8 related JVM tests pass. Full AC-001 cross-sheet behavior and other task gates remain unverified; ISS-1126-009 still routes to Investigation.

- Fixed commit: `5cc03f932bebdc011d78a75a3640333a957f4c7f` on `codex/feat/feat-1126`; clean worktree at intake. Tested from an immutable `git archive` snapshot. All 1,049 tracked blob hashes matched after testing.
- JVM: `:app:testDebugUnitTest --tests 'com.example.taoyuangutter.map.GutterSearchOptionsTest' --tests 'com.example.taoyuangutter.api.ScopeSearchFiltersTest'`; 8 tests, 0 failures/errors/skips.
- Emulator: `emulator-5554`, Medium_Phone, Android 16/API 36. The stale-dismissal test passed 1/1. It confirms an external selection survives an old dialog's Cancel, the sheet summary shows it, and the next dialog checks exactly that district. The command built Debug/test APKs; `BUILD SUCCESSFUL in 1m 16s`.
- Evidence: [test evidence](evidence/verification-20261201-5cc03f93/).

| AC | Result | Reason |
|---|---|---|
| AC-001 | NOT VERIFIED | ISS-1126-008's stale-dismissal case now passes. Combined layer/search synchronization and no-request behavior across all/partial/zero states were not executed. |
| AC-002 | NOT VERIFIED | Serialization component tests pass; combined Search submission and backend trace remain untested. |
| AC-003 | NOT VERIFIED | Current combined polygon rendering remains unverified; prior map-host camera-idle case is unresolved under ISS-1126-009. |
| AC-004 | NOT VERIFIED | Small unit selection did not include viewport policy or the backend integration check. |
| AC-005 | NOT VERIFIED | Production sheet recreation and process restart were not tested. |
| AC-006 | NOT VERIFIED | Prior round verified the focused Clear sheet handoff; real reload failure and retained map/list/count remain untested. |
| AC-007 | NOT VERIFIED | Zero-selection production request and in-flight draft behavior were not exercised in this round. |
| AC-008 | NOT VERIFIED | Merge/source evidence remains; combined regression, unresolved map-host investigation, and hosted CI are incomplete. |

- ISS-1126-008 is closed at its reported scope by focused UI evidence. No implementation failure was found in this subcase.
- ISS-1126-009 remains `unknown`; route to `investigation`. No CI query or other broader testing was done in this compact round.
- Resulting state: `phase: verification`, `status: verification_not_verified`, `next_action: investigation`.

---

## Historical Round — 2026-12-01, Before ISS-1126-008 Fix

**Final result: FAIL.** The original Clear sheet-state defect ISS-1126-007 passes independent focused verification. A new source-proven stale-dialog display defect, ISS-1126-008, fails AC-001. A separate map-host case fails its camera-idle prerequisite twice; its cause remains unknown (ISS-1126-009), so the affected rendering evidence is NOT VERIFIED.

### Inputs, Fixed Revision and Device

- Read AGENTS.md, Verification/Testing/Issue rules, requirement, analysis, plan, approved Plan Review, state, implementation/debug reports, fix plan/root cause, existing tests, new Git diff, and exact-SHA CI queries.
- Fixed revision: `c6ce41ad9989b36d81b3ab37028ab448717f95c6`; fix revision: `1f5b1d9f8b9d8e978654ea53654da435296e49bf`. The later handoff commit changes task documents only. Branch: `codex/feat/feat-1126`; intake worktree clean.
- Two `git archive` snapshots of the same SHA: JVM/sheet/data tests at `/private/tmp/feat1126-verification-c6ce41ad-lj84gilh`; map-host tests at `/private/tmp/feat1126-map-verification-c6ce41ad-snhwihil`. Both retained all 1,031 committed blob hashes unchanged after execution.
- Emulator only: serial `emulator-5554`, AVD `Medium_Phone`, model `sdk_gphone16k_arm64`, Android 16 / API 36. Package `com.example.taoyuangutter`, Debug, AndroidJUnitRunner. Installs and test invocations explicitly selected this serial; no physical-device install was performed.
- First build used the CI placeholder Maps key. A separate map snapshot used only the existing local Maps configuration, without outputting its value or copying signing/account properties. Temporary snapshot configuration files were removed after testing; generated APKs/configuration secrets are not included in task evidence.

### Validation and Regression Results

| Check | Result | Evidence / limits |
|---|---|---|
| Nine focused JVM suites | PASS | 31 tests, zero failures/errors/skips; same focused suite selection as the prior round. |
| Debug and Android test APK builds | PASS | Placeholder profile: `BUILD SUCCESSFUL in 1m 21s`; configured map profile: `BUILD SUCCESSFUL in 1m 18s`. Both production and instrumentation sources compiled. |
| Search-sheet UI class | PASS | 8/8, including both Clear initial states, checked-row/back persistence, ordinary Cancel, accordion and expanded opening. Production sheet with a host fixture; not a real scopeSearch request. |
| Offline polygon DataStore class | PASS | 9/9: packaged sources, rendered tiles, metadata, partial OR/zero geometry, fallback, release and labels. Combined sheet/data run: `OK (17 tests)`, `18.093s`. |
| Focused map-host cases | FAIL | Initial run: 3/4 pass. Workspace host/toggles, layer selection UI and latest-generation/release case pass. MainActivity camera-idle prerequisite fails; its one isolated retry also fails. Do not infer a color mismatch: the color snapshot assertion was never reached. |
| GPKG host validator | PASS for approved release gates | Metadata PASS; union consistency PASS; partition consistency FAIL remains the accepted source-authority diagnostic from feat-1118-2 knowledge resolution, not a new regression. |
| APK asset readback | PASS | All 29 packaged GPKGs match committed source sizes and SHA-256. |
| New implementation diff and review artifact whitespace | PASS | `git diff --check 72c28cad..c6ce41ad` and current artifact diff checks. |
| Hosted CI | NOT VERIFIED | Exact-SHA queries returned empty statuses and PR workflow-run results. The run tool is PR-only/first-page, so these results are not proof that no push run exists. No publish or CI trigger was performed. |

Commands, original JUnit XML, original instrumentation logs including the failed attempt/retry, integrity reports, asset readback and the GPKG manifest are in [current evidence](evidence/verification-20261201-c6ce41ad/review-evidence.md).

### Acceptance Criteria

| AC | Procedure / evidence | Result | Actual result / missing evidence | Retry count |
|---|---|---|---|---|
| AC-001 | Source-review district host/render/dismissal; sheet and layer UI cases | FAIL | ISS-1126-008: after a later external selection, the host rejects stale rollback but dismissal still renders the opening selection into the sheet. Existing fixture ignores the revision guard and cannot detect this path. Source evidence, not a claimed UI reproduction. | 0 |
| AC-002 | Mapping/indexed serializer JVM tests; production Search snapshot source review | NOT VERIFIED | Component tests pass; combined all/partial submission and required authenticated service trace remain missing. | 0 |
| AC-003 | DataStore full/partial/zero cases, Workspace/layer UI and map-host camera/color case | NOT VERIFIED | Data/source/toggle checks pass; MainActivity camera-idle setup fails before snapshot. Cause unknown; actual rendering conclusion cannot be established. | 1 for the failed map case |
| AC-004 | Serializer, bounds policy and loader forwarding JVM tests | NOT VERIFIED | Local policy passes; approved backend integration evidence remains missing. | 0 |
| AC-005 | Preference round-trip JVM cases and reviewed host rebinding | NOT VERIFIED | Persistence components pass; both production sheet recreations and a process-restart search synchronization check were not completed. | 0 |
| AC-006 | Post-Clear rebind source review and two independently executed Clear UI cases | NOT VERIFIED | Original sheet defect ISS-1126-007 is verified fixed. Actual bounded reload plus failed-reload map/list/count retention are not exercised by the fixture. | 0 |
| AC-007 | Empty filter, bounds policy and stale/error coordinator JVM tests | NOT VERIFIED | Component behavior passes; production zero-selection requests and in-flight draft preservation still lack complete integration evidence. | 0 |
| AC-008 | Existing source merge parents/assets, combined builds and focused search/layer regressions | NOT VERIFIED | Source provenance and many regressions pass, but ISS-1126-008, the unresolved map-host failure, backend and CI prevent full combined confirmation. | 1 for the failed map case |

### Issues, Classification and Next Action

- ISS-1126-007: verified at its original sheet-state scope; do not convert that scoped PASS into full AC-006 PASS.
- ISS-1126-008: P2, `implementation_regression` / `implementation`, AC-001; main task route `debug`. No production patch is made during Verification.
- ISS-1126-009: P2, `unknown`; separate route `investigation`. The first failure and the one permitted retry are both retained. No product, test, environment or authorization cause is asserted without evidence.
- Stopped further expansion after classifying the source defect and recording the failed test/retry. The planned process-restart cases were not started; no passed case was rerun. No production/test-source/requirement edits were made.
- Full production cross-sheet/recreation/Clear-failure checks, backend trace and hosted CI remain missing; Release is blocked. Follow the issue routes before independently verifying the next committed revision.
- Resulting state: `phase: verification`, `status: verification_failed`, `next_action: debug`.

---

## Historical Round — 2026-11-30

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
