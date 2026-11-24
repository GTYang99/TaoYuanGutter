# Repository Analysis — Follow-up Bugfix (Iteration 7)

Baseline: branch `codex/feat/feat-1124`, HEAD `7144f046`. Preserve the unrelated pre-existing `gradle/libs.versions.toml` edit.

## Root Cause
- The conditions section toggles only `scrollConditions`; the sibling Clear/Search row stays visible when conditions collapse. Section affordances are Unicode chevrons (`⌄`/`⌃`) and do not clearly show the expanded/collapsed action.
- Dynamic `TextInputLayout` fields use their default padded height and outline corner treatment, making SPI_NUM/XY_NUM look too tall and rounded.
- The result status header has no centered gravity. The status pill is 11sp with content-driven height while Inspect is 12sp, 36dp high, and has 18dp corners.
- Search option and serialization code has the prior meanings: `IS_SILT` is 0/1 (否/是); `IS_BROKEN` is 0/1/2 and multi-indexed. This contradicts the latest user-specified API meanings.

## Affected Modules
- `map/GutterSearchBottomSheet.kt`, `res/layout/sheet_gutter_search.xml`, and two new vector drawables: conditions-content visibility, icon state, compact text field geometry, and button typography.
- `map/GutterSearchResultAdapter.kt`, `res/layout/item_gutter_search_result.xml`, and `sheet_gutter_search.xml`: status alignment/size and action button size/corner treatment.
- `map/GutterSearchOptions.kt`, `api/ScopeSearchFilters.kt`, and the bottom-sheet choice wiring: corrected labels/codes, a single choice for both criteria, and index-0 query serialization.
- Existing focused unit-test source files: align the current serializer/options assertions with the corrected requirement.
- feat-1124 requirement, source table, analysis, plan, issue log, execution report, and state artifacts.

## Expected Behavior
- Conditions collapse together with Clear/Search. Circular plus/minus vector icons clearly represent the next section action. SPI_NUM/XY_NUM fields remain white and have a 40dp square visible box.
- Status heading, status label, and Inspect label are centered where appropriate and use 16sp text; the status pill and 36dp Inspect control appear similarly tall. Inspect is white/black outlined with 0.5dp corners.
- `IS_SILT` offers 無/輕度/嚴重 (0/1/2) and `IS_BROKEN` offers 否/是 (0/1); each is single-choice and serializes only as its corresponding `[0]` query key.

## Dependencies
- Existing Material `TextInputLayout`/`MaterialButton`, view binding, and scope-search query model; no new dependency.
- The latest user direction supersedes earlier option decisions in task history. Server interpretation remains an existing integration gate.

## Regression Risk
- Wrapping the buttons and input scroll in one visibility container can affect condition-section sizing and bottom-sheet drag/scroll behavior.
- Raising status/action/button text to 16sp may require width tuning for long labels and small screens.
- Replacing `brokenLevels` with one `isBroken` selection changes the in-app model contract; update only feat-1124 search usage and its focused existing assertions, not production form mappings.
- API query serialization must emit no `filters[IS_BROKEN][1]` or `[2]` key, while existing multi-select fields retain their zero-based indexing.

## Assumptions and Unknowns
- The user did not specify a target field height; use a 40dp visible field box as a compact implementation choice and retain the existing labels, white fill, and rectangular corners.
- Physical-device appearance and touch/scroll behavior still require device evidence. Prior ADB startup was unavailable in this environment.
- Backend support for corrected option semantics has no request/response trace and remains NOT VERIFIED.
