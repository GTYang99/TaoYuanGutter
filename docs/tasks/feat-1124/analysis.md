# Repository Analysis — Follow-up Bugfix

Baseline: branch `codex/feat/feat-1124`, HEAD `f1057db3`. Preserve the pre-existing unstaged `gradle/libs.versions.toml` edit.

## Current Behavior
- The user clarified that selecting a date moves the filter sheet down and hides its bottom controls; this is a layout issue rather than a date-result shift. The user also approved keeping every list row/count while drawing only current-viewport map features for large results.
- `GutterSearchBottomSheet` expands results on Search but does not collapse conditions. Its two weighted sections can consume the available height at the same time.
- SPI_NUM and XY_NUM use outlined TextInputLayouts without a white box fill. Date controls have no single-line/ellipsis constraint; the formatter uses `Locale.TAIWAN`.
- `GutterSearchResultAdapter` gives the status TextView the whole weighted column width, stretching its outline beyond the text. The action is a text button labeled `巡查`.
- Every successful response currently becomes Google Maps polyline overlays. The sheet also copies the complete result list before passing it to ListAdapter. Large responses create rendering/memory pressure, but no crash trace or reproducer is available; the exact crash root cause remains unverified.
- ScopeSearchFilters converts Taiwan civil dates to UTC day boundaries and has unit coverage. Keep the approved query serialization unchanged; the reported date issue is the sheet shifting and clipping its bottom controls.

## Expected Behavior
- Search collapses conditions and expands results. Text entry boxes stay white; selecting a date keeps the sheet anchored and bottom controls visible, with fixed-height single-line date labels.
- Status capsules fit their labels. The action is `檢視` in a white rounded outline with black text and border.
- Large results remain fully represented in API order and count, while only geometry bounding boxes intersecting current map bounds are drawn. Inspect availability uses supported state and valid source geometry, not current overlay presence. Selecting an offscreen drawable row draws its line on demand and removes that temporary line on return or failure.

## Affected Modules
- `map/GutterSearchBottomSheet.kt`: section transition, white text-field fill, stable date label/scroll layout.
- `map/GutterSearchResultAdapter.kt`, `res/layout/item_gutter_search_result.xml`, and `res/values/strings.xml`: fitted status capsule and outlined `檢視` action.
- `MapWorkspaceFragment.kt`, `ScopeGutterPolylineController.kt`, `GutterSearchResult.kt`, and pure geometry helper/tests: viewport-limited map rendering, full result list/count, geometry-based Inspect availability, and temporary offscreen Inspect.
- Focused tests for visible geometry selection, full result mapping, offscreen Inspect availability/cleanup, and prior date serialization; run the existing feature test suite.

## Dependencies
- Existing Material Components, RecyclerView/ListAdapter, Taiwan date model/formatter, Google Maps projection and polyline controller.
- No crash log or physical-device reproduction is available. ADB cannot start in the current environment (`Operation not permitted`).

## Risks
- Viewport selection must include lines whose bounding box overlaps the viewport even when all vertices are outside it. Extra false positives are acceptable; false negatives are not.
- Offscreen Inspect availability must use valid source geometry rather than whether a line overlay currently exists. It must create and clean up a temporary line without changing the user's layer visibility.
- Full response parsing and retention still use memory; limiting overlays reduces map pressure but cannot prevent an oversized response from exhausting memory during decode.
- Panel anchoring and visual styling require device verification when device access is available.

## Unknowns
- The high-volume crash has no stack trace. Static code identifies all-feature overlay creation as a major rendering/memory risk, but runtime stability remains NOT VERIFIED until reproduced on device.
- Backend acceptance of filter-only requests without bounds, corrected search codes, one-sided dates, and inclusive UTC end dates remains an existing integration gate.
