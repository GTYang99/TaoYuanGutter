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

## Acceptance Criteria Traceability

| AC | Implementation/evidence | Developer result |
|---|---|---|
| AC-001 | Online-only entry and filter sheet in `MapWorkspaceFragment`, `MainBlockingUiController`, and layouts; matching button dimensions and labels above SPI_NUM/XY_NUM fields. | Implementation compiled; button/label rendering NOT VERIFIED on device. |
| AC-002 | `ScopeSearchFiltersTest` verifies selected query keys, values, and zero-based indexes; `ScopeViewportLoaderQueryTest` verifies filtered requests omit bounds while unfiltered requests still require visible bounds. | Local PASS. Backend acceptance of filter-only request compatibility NOT VERIFIED. |
| AC-003 | Date unit tests verify Taiwan-to-UTC conversion, one-sided endpoints, reversal, and end-of-day boundary. | Local PASS. Backend parsing/inclusive-date behavior NOT VERIFIED. |
| AC-004 | `ScopeMapCoordinatorTest`, `ScopeViewportBoundsPolicyTest`, and `ScopeViewportLoaderQueryTest` cover latest response, empty results, active-filter omission of bounds, and unfiltered bounds requirements. | Local PASS; pan/zoom flow and backend acceptance of filter-only requests NOT VERIFIED. |
| AC-005 | Result mapper and polyline controller tests cover missing identifiers, nondrawable rows, unknown state, and hidden drawable lines. | Local PASS; end-to-end Inspect and return NOT VERIFIED on device. |
| AC-006 | Coordinator tests cover first-empty clearing, retained-empty behavior, query failures, and stale sessions; existing auth-expiry route is reused. | Local PASS for coordinator behavior; Toast/Dialog/401 UI NOT VERIFIED on device. |
| AC-007 | Token-scoped state reset and failed-clear restoration are implemented. | NOT VERIFIED end-to-end; no backend/device clear-failure run. |
| AC-008 | Count is derived from retained result rows; sheet controls loading and independent section expansion. Active results start partially expanded and can be dragged to expanded state. | Count/model behavior locally covered; partial-to-full drag interaction NOT VERIFIED on device. |

## Verification Handoff

- Feature implementation commit: `2422b154` (`feat(feat-1124): add main-map filtered search`).
- User correction commit: `8db8068a` (`fix(feat-1124): refine search sheet and filter queries`).
- Branch: `codex/feat/feat-1124`.
- APK: `app/build/outputs/apk/debug/app-debug.apk` (debug; package `com.example.taoyuangutter`).
- Preconditions: Android 9+ device, test backend selected, valid test session, and data covering drawable and nondrawable result rows. Use the team's approved test account; credentials are not recorded here.
- Physical device evidence: NOT VERIFIED. Record device serial, model, and Android version in Independent Verification.
- Backend trace: NOT VERIFIED. Before claiming integration PASS, capture redacted requests/responses for the corrected `IS_SILT`/`IS_BROKEN` codes, one-sided dates, and inclusive UTC end date.
- CI: NOT RUN in this developer checkout; CI build/test remain pending.
- Merge/deployment: not performed.

Only feat-1124 paths were committed. The pre-existing user change in `gradle/libs.versions.toml` remains unstaged and untouched. The task is ready for Independent Verification, but backend, device, and CI evidence remain required before Release.
