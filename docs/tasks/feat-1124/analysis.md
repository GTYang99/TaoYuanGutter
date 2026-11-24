# Repository Analysis

## Current Behavior
- The first feat-1124 implementation is committed at `2422b154`. The filter sheet currently gives Clear and Search equal weights but different Material styles/insets, uses `TextInputLayout` hints for SPI_NUM/XY_NUM while also placing an inner EditText hint, and always starts fully expanded.
- `ScopeViewportLoader.load()` always requires visible bounds, while Retrofit `getScopeSearch()` requires all four bounds. Filtered searches and viewport-triggered reloads therefore still send bounds.
- The initial implementation already covers map/results state, option selections, empty/error behavior, token scope, and the existing Polyline Inspect flow. This correction changes visual affordances and separates active filter requests from visible-map bounds.

## Expected Behavior
- Unfiltered viewport queries continue to send visible bounds. Any request with active filters omits all four bound parameters, including viewport-triggered reloads.
- Clear and Search have matching outer dimensions; SPI_NUM and XY_NUM labels sit above their fields; an active results sheet opens partially expanded and supports an upward drag to full-screen.
- The existing result and Inspect behavior remains intact; map/list/count commit together on nonempty success and retain previous display on empty/error.
- For a drawable result, Inspect locates/highlights its map line and enters the existing inspection flow. Identifiable nondrawable results stay in the list with disabled Inspect and an explanation.

## Affected Modules
- `api/GutterApiService.kt`, `api/GutterRepository.kt`: optional bound parameters and omission of null query values.
- `map/ScopeViewportLoader.kt`: require visible bounds only for unfiltered viewport requests.
- `map/GutterSearchBottomSheet.kt`, `res/layout/sheet_gutter_search.xml`: equal button dimensions, separate text-field labels, and a draggable half-expanded results sheet.
- Focused JVM/API tests for filtered requests without bounds, plus the existing viewport and sheet validation scope.

## Dependencies
- Existing Retrofit/Gson, auth-expiration handler, Google Maps polylines, `GeoFeature` model, map layer toggle and load indicator.
- User-supplied option code table and style decisions are transcribed with provenance in `filter-options.md`; no separate approved API/design contract exists under `docs/`.

## Risks
- Backend may require viewport bounds even though the latest user decision requires filter-only requests; server acceptance remains an integration gate.
- The partially expanded bottom sheet and nested result list must support both sheet dragging and result scrolling.
- Device inspection should confirm text-field labels no longer overlap hints and both buttons have identical outer dimensions.

## Unknowns
- Backend acceptance of filter-only requests without bounds, corrected search codes, one-sided dates, and inclusive UTC end dates is unverified; integration evidence is required.
- No independent total is present in response; displayed count is the retained list size after skipping rows without SPI_NUM, including identifiable nondrawable rows.
