# Repository Analysis

## Re-Verification Failure Analysis — 2026-12-01

Verification on `c6ce41ad` confirms the Clear sheet-state issue is fixed at its tested scope, but finds ISS-1126-008 in the district dialog dismissal path. Each ordinary row tap publishes a live district selection and records host revision r1. If another source changes the canonical selection to B at r2 before the old dialog closes, the host rejects rollback to the dialog's opening set A because r1 is stale. The dialog then ignores that result and locally resets its `draft.townCodes` to A before rebuilding the fields. The host/layer/persisted selection remains B, but the search sheet shows A. This violates AC-001 and plan step 5's rule that a later external revision wins.

The minimum correction is to restore the opening selection through the existing guarded host call, then derive the sheet's local town-code draft from `currentDistrictNames()` after the call. When rollback is accepted, the host reports A and ordinary Cancel behavior is preserved; when rollback is rejected, the host reports B and the stale dialog cannot overwrite the visible sheet. Add a revision-aware UI host fixture and a case that makes a newer external selection while an old dialog is open, then dismisses the dialog and checks canonical selection, summary, and next dialog checks.

ISS-1126-009 remains unclassified: the MainActivity map-host test times out waiting for camera-idle twice and stops before map-loaded/color assertions. The available logs do not distinguish app behavior, listener coordination, or emulator state. Keep that issue on the `investigation` route, separate from the evidence-backed implementation root cause for AC-001.

## Verification Failure Analysis — 2026-11-30

Independent Verification on `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb` passed 31 focused JVM tests but failed AC-006 by source review, creating ISS-1126-007. The failure is in production Clear UI state reconciliation, not in the bounded-query selection: the host sends an empty applied filter request as intended, but the sheet's local draft is not guaranteed to receive the final cleared host draft.

The Clear button rebuilds sheet fields immediately after clearing its local draft. The host then restores the canonical district set to all 13 and sets its own draft to EMPTY. Rendering is currently coupled to an actual district-set change and occurs before the host draft is finally emptied. This produces two distinct stale-state branches: with all districts already selected, no rebind occurs and the sheet can remain at zero selected districts; from a partial selection, the intermediate rebind can restore old non-district criteria before the host assigns EMPTY without rendering it. Both branches come from the same ordering/ownership flaw: final sheet rendering depends on an optional district-change callback rather than the completed Clear operation.

The correction is to let the Clear button callback finish establishing the final host state and starting the existing unfiltered bounded reload once, then have the sheet read `currentDraftFilters()` and render it through the non-publishing path. This works whether district selection changed or not and keeps selected districts projected from canonical state while other criteria are empty. Preserve the existing failure rollback/result-retention behavior. Add regression coverage for Clear from both already-all and partial district selection, including clearing a non-district criterion and verifying both visible controls.

The verification round did not run a Clear emulator reproduction. Follow-up implementation adds UI tests that exercise the production sheet Clear callback and re-render path with a host fixture reproducing both canonical-selection transitions; both pass on Android 16. This confirms the sheet handoff but does not replace combined MapWorkspace/backend integration evidence. Other AC entries and CI/backend evidence remain NOT VERIFIED independently.

## Follow-up Regression Analysis — 2026-11-26

The user reported three UI defects after feat-1126 implementation:

1. The administrative-district control can select all but does not reliably persist deselect-all.
2. Conditions and results must behave as paired accordion sections.
3. Opening the map search sheet must show the sheet fully expanded, regardless of whether search results are active.

Source review mapped these to the three implementation issues in `issue-log.md` and the evidence in `root-cause.md`. For deselect-all, the shared selection was emptied, but the multi-choice dialog's backing checked-state array remained all-true and restored the checkmarks during redraw. Section toggles were independent. The sheet explicitly selected half-expanded state for an active search.

The explicit deselect-all command persists through dismissal, while ordinary unconfirmed row edits still roll back. The UI implementation must synchronize the selected-code set, the host selection, the dialog's backing BooleanArray, and ListView checked state together. This is a user-approved behavioral correction; no API or persistence contract changes are needed.

Affected source: `GutterSearchBottomSheet.kt`; emulator regression asserts the shared selection is empty and the dialog's checked count is zero immediately after the all-toggle, then confirms persistence after Back. A separate case preserves ordinary Cancel rollback.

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
