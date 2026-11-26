# Knowledge Resolution

## Sources reviewed

- User request for feat-1126 (2026-11-26): synchronize the administrative district selections in the layer and search controls, including all-select and multi-district examples.
- Committed feat-1124 revision 086ab542 and its requirement, filter options, knowledge resolution, code, tests, verification, and state.
- Committed feat-1118-2 revision 705017e8 for the layer implementation, plus the later 906c4b5b test/report commit visible on the branch on 2026-11-26. Its requirement, knowledge resolution, code, tests, execution report, verification, and state were reviewed. The main checkout's uncommitted Gradle edit was excluded.
- AGENTS.md, planning and knowledge-resolution rules, architecture, and canonical templates. Product, design, API, and asset folders contain templates only.

## Resolved decisions

| Source | Decision or constraint | Confidence | Affected AC |
|---|---|---|---|
| User request | Layer and search district controls represent the same selection; all-select means all 13 Taoyuan districts, and partial selection includes every selected district. | High | AC-001, AC-002 |
| feat-1118-2 requirement | Offline polygon layers use three complete GPKGs for all 13 districts, matching district sources for partial selection, and no data for zero selection. Selection and layer toggles persist across app restarts. | High | AC-001, AC-003 |
| feat-1124 requirement and filter-options.md | The search API uses district codes 3201–3213 as indexed filters[town_code][i]. Any applied filter omits viewport bounds; unfiltered viewport queries include bounds. | High | AC-002, AC-004 |
| Repository source | LayersBottomSheet emits selected district names through MapWorkspaceFragment to MapOverlayController; MainViewModel persists that overlay state. GutterSearchBottomSheet emits district codes through ScopeSearchFilters to MapWorkspaceFragment; the repository serializes the query. No shared district state exists. | High | AC-001–AC-004 |
| User answers on 2026-11-26 | District changes immediately synchronize the controls but do not themselves call the API; Search submits the selected codes. | High | AC-001, AC-002, AC-007 |
| User answers on 2026-11-26 | Clear selects all 13 districts and reloads the unfiltered bounded viewport. The selected UI state and applied query state are therefore distinct. | High | AC-005, AC-006 |
| User answers on 2026-11-26 | With zero selected districts, Search still calls the API without town_code restriction; polygon layers remain empty under feat-1118-2. | High | AC-003, AC-007 |
| User sequencing decision on 2026-11-26 | Finish feat-1126 Planning now; do not start feat-1126 Implementation until feat-1118-2 finishes independent Verification. | High | Implementation dependency for AC-001–AC-007 |
| User integration decision on 2026-11-26 | This development must merge the feat-1124 and feat-1118-2 feature branches and resolve any conflicts. The feat-1126 branch already starts from feat-1124 commit 086ab542, so merge the verified feat-1118-2 revision into feat-1126 after its Verification gate. | High | AC-008 |

## Unresolved conflicts and missing evidence

- The zero-selection meaning differs between polygons and API by explicit user decision: polygons show no data, while Search omits town_code and still executes. Keep this distinction in the model and tests.
- All-selected draft UI after Clear must coexist with empty applied search filters and an unfiltered bounded request. Do not infer active filtering solely from selected checkboxes.
- feat-1118-2 and feat-1124 are unmerged branches. Their production diffs overlap in MapWorkspaceFragment.kt and strings.xml. At the original source review, feat-1118-2 was at 906c4b5b without independent Verification PASS; it has continued advancing during Planning. Its exact passing integration revision must be fixed after Verification completes. The combined result also has no Verification or CI evidence.
- Read-only three-way merge-file checks at 086ab542 versus 906c4b5b found zero textual conflict hunks for the two overlapping files, but the feat-1118-2 revision may change before Verification completes; automatic textual merge does not prove the combined behavior.
- Backend acceptance of filter-only scopeSearch requests and corrected district codes remains unverified in feat-1124.

## Safe planning assumptions

- Use the 13-item mapping already defined by GutterSearchOptions, with names for polygon sources and codes for API filters. Preserve its fixed order.
- Keep unrelated search criteria, layer toggles, basemap state, and GPKG source selection behavior intact.
- Preserve the existing search multi-choice dialog's unconfirmed-dismissal behavior: live district taps are rolled back on Cancel, Back, or outside dismissal, without a scopeSearch call.
- The user directed Planning to proceed now and Implementation to wait until feat-1118-2 finishes Verification. Before merging that branch, confirm its outcome and pin the exact revision that passed. If it fails or changes again, update the integration baseline and test scope. Planning makes no production-code merge.

## Questions requiring approval

- None for Planning. The user answered the three behavior questions on 2026-11-26.

## Resolution status

- Resolved. Proceed to Planning.
