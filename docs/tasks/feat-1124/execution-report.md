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
| Whitespace review | `git diff --cached --check` | REVIEW NOTE | Reports trailing spaces in the approved `plan.md` and `plan-review.md` artifacts copied from Planning. Production source files have no reported whitespace issues; approved planning evidence was left unchanged. |

The first sandboxed Gradle attempt could not create the external Gradle wrapper cache lock (`Operation not permitted`). The same validation command was rerun with controlled cache-write permission and passed. No source files were affected by the failed attempt.

## Acceptance Criteria Traceability

| AC | Implementation/evidence | Developer result |
|---|---|---|
| AC-001 | Online-only entry and filter sheet in `MapWorkspaceFragment`, `MainBlockingUiController`, and layouts. | NOT VERIFIED on device; implementation compiled. |
| AC-002 | `ScopeSearchFiltersTest` verifies selected query keys, values, and zero-based indexes. | Local PASS. Backend request compatibility NOT VERIFIED. |
| AC-003 | Date unit tests verify Taiwan-to-UTC conversion, one-sided endpoints, reversal, and end-of-day boundary. | Local PASS. Backend parsing/inclusive-date behavior NOT VERIFIED. |
| AC-004 | `ScopeMapCoordinatorTest` covers latest response and empty-result map handling; viewport loads use applied filters. | Local PASS; pan/zoom flow NOT VERIFIED on device. |
| AC-005 | Result mapper and polyline controller tests cover missing identifiers, nondrawable rows, unknown state, and hidden drawable lines. | Local PASS; end-to-end Inspect and return NOT VERIFIED on device. |
| AC-006 | Coordinator tests cover first-empty clearing, retained-empty behavior, query failures, and stale sessions; existing auth-expiry route is reused. | Local PASS for coordinator behavior; Toast/Dialog/401 UI NOT VERIFIED on device. |
| AC-007 | Token-scoped state reset and failed-clear restoration are implemented. | NOT VERIFIED end-to-end; no backend/device clear-failure run. |
| AC-008 | Count is derived from retained result rows; sheet controls loading and independent section expansion. | Count/model behavior locally covered; sheet interaction NOT VERIFIED on device. |

## Verification Handoff

- Implementation commit: `2422b154` (`feat(feat-1124): add main-map filtered search`).
- Branch: `codex/feat/feat-1124`.
- APK: `app/build/outputs/apk/debug/app-debug.apk` (debug; package `com.example.taoyuangutter`).
- Preconditions: Android 9+ device, test backend selected, valid test session, and data covering drawable and nondrawable result rows. Use the team's approved test account; credentials are not recorded here.
- Physical device evidence: NOT VERIFIED. Record device serial, model, and Android version in Independent Verification.
- Backend trace: NOT VERIFIED. Before claiming integration PASS, capture redacted requests/responses for the corrected `IS_SILT`/`IS_BROKEN` codes, one-sided dates, and inclusive UTC end date.
- CI: NOT RUN in this developer checkout; CI build/test remain pending.
- Merge/deployment: not performed.

The final developer worktree was committed with no unrelated paths staged. The task is ready for Independent Verification, but backend, device, and CI evidence remain required before Release.
