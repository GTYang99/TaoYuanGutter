# Requirement

## Background

- feat-1118-2 adds a persistent 13-district selector for three offline polygon layers.
- feat-1124 adds a separate district selector to the main-map search sheet and serializes district codes to scopeSearch. The branches are not merged.

## Goal

- Synchronize the administrative district selection shown in the layer and search controls and use the chosen districts for layer display and search requests.

## Functional Requirements

- Show the same 13 selected districts and all-select state in both controls, including selections made in either control.
- When all 13 districts are selected, display the complete Taoyuan polygon layers using feat-1118-2 full-source mode. When a subset is selected, display the selected polygon districts using that feature's partial-source mode.
- When Search is submitted with selected districts, send their corresponding feat-1124 town codes through its indexed scopeSearch filter mapping. The example with 中壢區 plus other districts must include all selected codes.
- Selecting districts in either control immediately updates both controls and the polygon layer selection. The API is called only after Search is pressed, apart from existing viewport refreshes for the previously applied search.
- Clear restores all 13 selected districts in both controls and immediately reloads the unfiltered bounded viewport. The visible selection remains all 13 even though the applied search filters are empty.
- With zero districts selected, the three polygon layers show no district data. Search still calls the API without a town_code parameter; other selected search filters and the existing bounded/unbounded request rule still apply.
- Preserve the existing non-district search filters, layer visibility switches, district persistence, map result handling, and API error behavior unless an explicitly approved decision below changes one of them.
- After feat-1118-2 completes Verification, merge its verified branch revision into the feat-1124-based feat-1126 task branch, resolve any conflicts, and retain both features' approved behavior.

## Non-functional Requirements

- Avoid duplicate API calls and stale UI updates when selection changes rapidly; preserve the offline polygon layer's latest-generation and resource-release behavior.

## Acceptance Criteria

- AC-001: Selecting all, one, multiple, or zero districts in either control immediately updates the shared district selection and the other control's selected names and all-select/partial state when opened or currently visible, without submitting a new API request.
- AC-002: Search submitted with all 13 selected districts includes their 13 unique town codes; a partial selection such as 中壢區 plus another district includes exactly those districts in fixed order using indexed filters[town_code][i].
- AC-003: All 13 selected districts display the complete three polygon sources; a subset displays only selected districts; zero selection displays no district data in those layers. Existing layer switches still govern which sources are visible.
- AC-004: Search request serialization continues to omit viewport bounds when any applied filter exists and to include bounds for a truly unfiltered viewport query. Other search fields remain unchanged.
- AC-005: District selections remain synchronized after closing/reopening either sheet and after app restart, subject to feat-1124's token-scoped applied-search state.
- AC-006: Clear restores all 13 selected districts, clears other search criteria, and reloads the unfiltered visible viewport with bounds. On reload failure, previous map/list/count remain visible and both controls still show all 13 selected districts.
- AC-007: With zero selected districts, Search still sends a request but omits town_code; with no other criteria it uses visible bounds, and with other criteria it follows the existing filter-only request rule. An in-flight or failed request cannot overwrite a newer draft district selection.
- AC-008: The feat-1126 task branch includes the verified feat-1118-2 layer implementation and the feat-1124 search implementation after a source-branch merge; any merge conflicts are resolved, and focused regression checks confirm that neither feature was lost.

## Constraints

- Plan from feat-1124 commit 086ab542 on branch codex/feat/feat-1126; merge feat-1118-2 into this task branch only after its Verification PASS and an exact revision is pinned. This source-branch merge is authorized by the user's current request; release-branch merge remains a separate gate.
- Do not alter backend API contracts, search option codes, existing full or district GPKG assets, or unrelated map behavior.
- Preserve the original feat-1118-2 checkout's uncommitted Gradle change.

## Open Questions

- None. OQ-001–OQ-003 were answered by the user on 2026-11-26.
