# Independent Verification — feat-1124 Iteration 7

Date: 2026-11-25

## Revision and Worktree

- Exact revision under test: `e2606d1e596996f72c3c3c92fc323cbad40c826a` (`docs(feat-1124): start independent verification`). This revision includes implementation fix commit `e3fc4b7d` (`fix(feat-1124): refine search filters and result controls`).
- Managed worktree: `/Users/a10362/.codex/worktrees/feat1124-verification/TaoYuanGutter`, detached HEAD.
- Initial status before verification: clean; HEAD matched the exact target SHA.
- Final source/worktree check after validation: `git status --short --branch` showed detached HEAD only; `git diff` and `git diff --cached` were empty; HEAD remained the target SHA.
- A non-secret `MAPS_API_KEY=verification-placeholder` was temporarily written to ignored `local.properties` in this disposable worktree because the manifest requires a placeholder. It was used only for compile/unit-test execution, no app launch or network call occurred, and the file was removed after checks. No real key was read or copied.

## Evidence Collected

| Check | Command/source | Result | Evidence and limits |
|---|---|---|---|
| Unit tests + Debug APK | `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain` | PASS | `BUILD SUCCESSFUL in 58s`; 51 actionable tasks, 41 executed. This is an independent run on the clean committed revision using the dummy Maps placeholder above. Normal deprecation warnings remain. |
| Query option and mapping review | `ScopeSearchFiltersTest`, `GutterSearchOptionsTest`, `ScopeViewportLoaderQueryTest`, `ScopeViewportBoundsPolicyTest` | PASS | Tests assert the corrected labels/codes, exact index-0 query entries for `IS_SILT`/`IS_BROKEN`, no extra damage indexes through exact-map equality, and filtered requests without viewport bounds. |
| Search coordination/results regression review | `ScopeMapCoordinatorTest`, `GutterSearchResultTest`, `ScopeFeatureViewportSelectorTest`, `ScopeGutterPolylineControllerTest` | PASS for covered logic | Tests cover stale request handling, empty/error/auth-expired routes, offscreen drawable row inspection, viewport-intersecting geometry, temporary line cleanup, and retention/order of 5,000 identifiable mapped rows. They do not replace device testing of rendering, scrolling, or runtime memory use. |
| APK artifact | `app/build/outputs/apk/debug/app-debug.apk` | PASS | Debug APK exists (47 MB); package is `com.example.taoyuangutter`. |
| Physical device discovery | `adb devices -l` | NOT VERIFIED | ADB could not start its server: `could not install *smartsocket* listener: Operation not permitted`. No device interaction or screenshot evidence was available. |
| Backend integration | No test-backend request/response trace available | NOT VERIFIED | Corrected filter-code interpretation and filter-only API acceptance were not observed against a server. No account or backend evidence was supplied. |
| CI | GitHub search for a PR from `codex/feat/feat-1124`; workflow-run lookup for `e3fc4b7d` | NOT VERIFIED | No PR was found and the workflow-run query returned no runs. The task branch was not pushed and no CI result is available. |

The first independent Gradle attempt stopped at manifest processing because `local.properties` was absent and no value was supplied for `MAPS_API_KEY`; tests had not begun. The successful command above was rerun only after adding the dummy placeholder. This is an environment setup issue, not a product-code failure.

## Acceptance Criteria

| AC | Result | Evidence and reason |
|---|---|---|
| AC-001 | NOT VERIFIED | Source/layout review shows the online map filter entry, square white 40dp field boxes, equal 48dp Clear/Search controls, and 16sp labels. Build passes. Online/offline display, actual field dimensions, and touch/collapse behavior were not observed because ADB could not start. |
| AC-002 | PASS | JVM tests verify the corrected option labels/codes, `filters[IS_SILT][0]` and `filters[IS_BROKEN][0]`, exact selected-value serialization, and omission of all viewport bounds for active filters. Backend acceptance/interpretation remains NOT VERIFIED as a separate integration gate. |
| AC-003 | NOT VERIFIED | Unit tests cover Taiwan-to-UTC start/end values, one-sided dates, reverse-date normalization, and the stable Gregorian label formatter. The selected-date sheet anchoring and field rendering could not be checked on a device. |
| AC-004 | PASS | Coordinator and viewport-loader tests cover stale-response suppression, filtered requests without visible bounds, and successful feature commit paths. Source review confirms retained features are mapped to results and the badge/list are rendered from that result state. Real backend integration remains NOT VERIFIED. |
| AC-005 | NOT VERIFIED | Layout source declares centered status, 16sp status/Inspect text, 36dp controls, and the white/black 0.5dp Inspect outline. Mapper/controller tests cover drawable/offscreen Inspect availability and temporary-line cleanup. Actual visual dimensions and end-to-end Inspect could not be observed on a device. |
| AC-006 | NOT VERIFIED | Coordinator tests cover empty filtered responses, query errors, and the auth-expiry hook; source routes empty/error/auth outcomes to the specified Toast/Dialog/login handlers. The actual network and UI outcomes were not exercised against the backend/device. |
| AC-007 | NOT VERIFIED | Source review shows Clear requests an unfiltered reload and restores the pending filter state on clear failure. No focused clear-failure test exists, and the user-visible reload/retention behavior could not be exercised without backend/device access. |
| AC-008 | NOT VERIFIED | Layout/state source groups the fields and Clear/Search row in one collapsible container and switches the circular plus/minus icons; Search collapses conditions and expands results. Partial/full expansion, dragging, and list scrolling were not interacted with on a device. |
| AC-009 | NOT VERIFIED | Source retains the date selection state and declares the white square 40dp fields; the formatter test passes. The panel position, clipped controls, and actual date text line layout were not device-verified. |
| AC-010 | NOT VERIFIED | JVM tests verify 5,000 mapped rows remain ordered, viewport geometry selection, offscreen Inspect availability, and temporary polyline cleanup. Actual large-response stability, on-device scrolling, and offscreen Inspect lifecycle remain unverified without a device. |

## Regression Review and Findings

- No implementation failure was observed in the source review, full JVM suite, or Debug build.
- Existing multi-select indexes, date serialization, coordinator stale/empty/error behavior, viewport geometry selection, and temporary Inspect-line cleanup are covered by passing JVM tests.
- Missing evidence is classified as `environment`: ADB socket permission prevents physical-device verification; no backend request/response evidence is available; no pull request/workflow run exists for CI.
- Missing clear-failure test coverage is recorded under AC-007; static review did not show a contradictory implementation, so this is NOT VERIFIED rather than an implementation FAIL.
- Related task issues: ISS-1124-01 (date panel), ISS-1124-02 (high-volume runtime), ISS-1124-04 (UI styling/collapse), and ISS-1124-05 (backend option interpretation).

## Final Result

**NOT VERIFIED** — local tests and build pass, but device-visible ACs, backend integration, and CI evidence are unavailable. Do not advance to Release. Route the remaining evidence work to `infrastructure`; then repeat Verification against a fixed committed revision after device/backend/CI access is available.
