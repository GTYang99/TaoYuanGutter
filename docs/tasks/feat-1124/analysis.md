# Repository Analysis

## Current Behavior
- `MapWorkspaceFragment` calls `ScopeMapCoordinator` and `ScopeViewportLoader`; Retrofit `getScopeSearch` currently sends only four viewport bounds and Bearer token.
- A successful scope response replaces map polylines; no main-map filter UI or search result list exists. Map line taps already launch inspection via `openInspectBottomSheet`.
- `DashboardFilterBottomSheet` has date picker and sheet styling, but its date/month query is a different workflow and cannot be reused as a complete filter.

## Expected Behavior
- Online map query accepts 11 condition fields alongside viewport bounds and keeps applied conditions across map moves during the token session.
- A combined collapsible sheet provides draft criteria and live result list; map/list/count commit together on nonempty success and retain previous display on empty/error.
- For a drawable result, Inspect locates/highlights its map line and enters the existing inspection flow. Identifiable nondrawable results stay in the list with disabled Inspect and an explanation.

## Affected Modules
- `api/GutterApiService.kt`, `api/GutterRepository.kt`: query serialization and response/error handling.
- `map/ScopeViewportLoader.kt`, `map/ScopeMapCoordinator.kt`, `map/MapWorkspaceFragment.kt`, `map/ScopeGutterPolylineController.kt`: condition-aware requests, atomic result state, selection and inspect.
- `main/MainBlockingUiController.kt`, `res/layout/activity_main.xml`, new map filter sheet/layout/adapter and resources: button visibility, filter form, list, badge, dialogs.
- Focused JVM and Android UI tests in `app/src/test` and `app/src/androidTest`.

## Dependencies
- Existing Retrofit/Gson, auth-expiration handler, Google Maps polylines, `GeoFeature` model, map layer toggle and load indicator.
- User-supplied option code table and style decisions are transcribed with provenance in `filter-options.md`; no separate approved API/design contract exists under `docs/`.

## Risks
- Latest correction aligns `IS_BROKEN`/`IS_SILT` keys with their form fields, but changes the search choice labels/codes from the original Markdown. Backend integration must confirm the explicitly approved mapping.
- Coordinator's latest-execution logic and many force/background reload entry points may otherwise replace filtered results or let stale requests overwrite newer display.
- Current `openInspectBottomSheet` takes an actual Polyline and clears scope lines. The result adapter must derive Inspect availability from the *existing* polyline keyed by SPI_NUM; `setVisible(false)` retains its handle, so hidden-layer rows remain Inspect-enabled. Missing geometry, invalid coordinates, unsupported state and absent render handles cannot offer Inspect. Existing group authorization remains in `InspectFlowCoordinator.prepareStart()`, and temporary highlight must restore the user's layer preference on return or failure.
- “End date includes entire day” needs explicit boundary serialization and server-side behavior check. Token changes and process recreation need scoped state ownership.
- The task branch now points to `developer` commit `160da761`, but this checkout retains unrelated Gradle and `app/release/` changes; implementation staging must be path-specific.

## Unknowns
- Backend acceptance of the corrected search codes and one-sided date filters is unverified; integration tests must establish evidence.
- No independent total is present in response; displayed count is the retained list size after skipping rows without SPI_NUM, including identifiable nondrawable rows.
