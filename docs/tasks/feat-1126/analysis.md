# Repository Analysis

## Follow-up Regression Analysis — 2026-11-26

The user reported three UI defects after feat-1126 implementation:

1. The administrative-district control can select all but does not reliably persist deselect-all.
2. Conditions and results must behave as paired accordion sections.
3. Opening the map search sheet must show the sheet fully expanded, regardless of whether search results are active.

Source review mapped these to the three implementation issues in `issue-log.md` and the evidence in `root-cause.md`. Deselect-all is published immediately, but the dialog's unconfirmed-dismissal handler restores the opening selection. Section toggles are independent. The sheet explicitly selects half-expanded state for an active search.

The first item overrides the earlier planning assumption that every unconfirmed dismissal rolls back district changes: the user now expects the explicit deselect-all command to persist. The revised behavior should distinguish this explicit all-toggle from ordinary unconfirmed row edits, preserving the latter's rollback behavior. This is a user-approved behavioral correction; no API or persistence contract changes are needed.

Affected source: `GutterSearchBottomSheet.kt`; focused UI tests should cover all-toggle dismissal, mutual exclusion in both directions, and initial expanded sheet state with an active search. No code was changed during this diagnostic phase. Runtime reproduction is still unverified; the root causes above are supported by source paths.

## Current Behavior

- feat-1124 uses GutterSearchBottomSheet and ScopeSearchFilters.townCodes for search; MapWorkspaceFragment holds draft and applied filters. An empty town-code list means no district constraint, and Clear reloads the visible unfiltered viewport.
- The search multi-choice dialog changes only a local set on each checkbox tap or all-toggle; it calls the field's onSelected callback only on Confirm. Cancel, Back, and outside dismissal currently discard that local set. Generic field edits call publishDraft with the full ScopeSearchFilters object, including a possibly older townCodes list.
- feat-1118-2 uses LayersBottomSheet and MapOverlayController.OverlayState.selectedDistricts for the three polygon layers; MainViewModel stores the names in SharedPreferences. All 13 names select the complete GPKGs, a subset selects district sources, and zero shows no polygon data.
- LayersBottomSheet initializes district checkboxes from arguments and dispatches a full overlay callback after binding. Those arguments can be older than a selection changed elsewhere unless the host supplies/rebinds its current selection before listeners publish.
- The two branches diverge from 8d484d5a. Their production diffs both touch MapWorkspaceFragment.kt and strings.xml; no district state bridge exists.
- A read-only three-way merge-file check of those two files at the currently inspected commits (feat-1124 086ab542, feat-1118-2 906c4b5b) found no textual conflict hunks. This does not cover later source revisions or semantic interactions after the merge.

## Expected Behavior

- A single selection is reflected in both sheets. District names drive polygon sources and codes 3201–3213 drive scopeSearch parameters.
- Selector changes immediately update the two controls and polygon sources without sending a new search request. Search submits all 13 codes, a partial code set, or no town code for zero selection.
- Clear restores the 13 selected districts and sends an unfiltered bounded viewport request, while the search sheet still displays all districts selected.
- In the search district dialog, each checkbox or all-toggle is the live selection event: update the canonical district set, visible checkbox/summary and all/partial state, polygon sources, and persistence at that tap without scopeSearch. Confirm keeps the live selection; Cancel, Back, or outside dismissal restores the dialog-opening district set, preserving the current dialog's pre-existing discard behavior.

## Affected Modules

- MapWorkspaceFragment.kt: bridge selection updates from both sheet hosts, maintain draft/applied search state, and guard query/result ordering.
- LayersBottomSheet.kt and MapOverlayController.kt from feat-1118-2: supply selection callback, full/partial/empty source behavior, and persisted state.
- GutterSearchBottomSheet.kt, GutterSearchOptions.kt, ScopeSearchFilters.kt from feat-1124: render current selection and serialize stable ordered codes.
- MainViewModel.kt from feat-1118-2: persist district names; retain feat-1124 token-scoped applied search behavior.
- Search district dialog callbacks and layer-sheet binding: add a district-specific host path, a no-callback render path, and a guarded Cancel restoration path.
- Related JVM and Android UI tests for selection mapping, request query parameters, state restoration, and cross-sheet interactions.

## Dependencies

- By user decision, Planning proceeds now while Implementation waits for feat-1118-2 to finish independent Verification. The branch advanced beyond the originally inspected 906c4b5b during Planning; no earlier report proves the eventual integration revision. Once a passing baseline is pinned, merge that source branch into feat-1126, resolve any textual or semantic conflicts, and validate the combined revision.
- Use the fixed 13-name/13-code table in GutterSearchOptions; prevent duplicated district mappings drifting between UI and API.
- Existing scopeSearch filter-only request support remains an unverified backend integration dependency from feat-1124.

## Risks

- Immediate layer selection changes can race an in-flight search and leave a prior result visible; define when queries run and guard stale responses.
- An older full-draft callback from a text/date/other-option edit can overwrite a newer district selection if townCodes is accepted as authoritative. A recreated layer sheet can similarly publish stale argument state. Keep MapOverlayController.OverlayState.selectedDistricts as the active map host's canonical selection, derive ordered codes for every search draft render/submission, and ignore incoming townCodes on generic draft callbacks.
- Live dialog updates change polygon sources before Confirm. Cancel, Back, and outside dismissal must restore only that dialog's district changes; a later external selection must win rather than being rolled back by an old dialog dismissal. Suppress reciprocal listeners during programmatic rebinds.
- Zero selected districts intentionally mean no polygon data but no town_code API restriction; collapsing both meanings into a single empty-filter flag would break one side.
- Clear must distinguish the all-selected draft UI from empty applied filters so it can preserve feat-1124's bounded viewport behavior.
- Polygon district preferences persist across restart, while applied search filters are token-scoped. Initial sheet state must come from the current polygon selection without treating an unsubmitted draft as an applied search.
- feat-1118-2 remains in Verification; the eventual passing integration revision is not yet pinned. The two source branches' prior reports do not prove the combined revision.
- The source-branch merge may auto-resolve text yet still lose search or layer behavior in shared host callbacks, resource strings, or state restoration; compare the merged diff with both parent revisions and run focused regression tests.

## Unknowns

- Backend acceptance of filter-only requests and end-to-end device/CI outcomes remains unverified in the source features; these are implementation verification gates, not open product decisions.
