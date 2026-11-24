# Requirement

## Background
- The main map currently retrieves gutter GeoJSON by visible bounds through `/api/v1/map/scopeSearch`, without condition filters.
- Source: user supplied `ty_feat_1124.md`; OQ 1–45 decisions in this conversation supersede conflicting examples. Images are style references only.

## Goal
- Add multi-condition gutter search on the main map with a collapsible filter/results sheet, synchronized map results, and access to existing gutter inspection.

## Functional Requirements
- Show a filter button on the online main map; hide and disable it offline. Show a red, white-text badge containing the retained search result count while filtering is active.
- Keep the Clear and Search buttons the same outer width and height. Show the SPI_NUM and XY_NUM labels above their text fields so neither label overlaps the field outline or hint; keep both text entry boxes white.
- Provide these fields from the Markdown: SPI_NUM and XY_NUM text; start/end dates; multi-select SPI_STATE, SPI_TYP, town_code, urban_planning_code, MAT_TYP, structural damage level, with select all/deselect all; single-choice silt presence and hanging pipeline. Use the exact labels/codes and state colors recorded in `filter-options.md`. Empty multi-select means no restriction; show selected labels and overflow `+x`.
- Query `/api/v1/map/scopeSearch` using either visible bounds or nonempty `filters[...]`: unfiltered viewport queries send `minLat/maxLat/minLng/maxLng`; whenever at least one applied filter is present, omit all four bounds and send only the selected filters. Indexed multi-select values start at zero. Mapping: `SPI_NUM`, `XY_NUM`; `date[start_date]`, `date[end_date]`; `SPI_STATE` 1 completed/2 correction/3 import coordinates/4 draw; `SPI_TYP` 1 clear U/2 covered U/3 combined L and covered/4 other; `town_code`; `urban_planning_code`; `MAT_TYP` 1 concrete/2 gravel/3 brick; corrected `IS_SILT` 0 否/1 是 for 淤積程度; corrected `IS_BROKEN` 0 無/1 輕度/2 嚴重 for 溝體結構受損; `IS_HANGING` 0 否/1 是. Text matching is delegated to backend.
- Date picker displays Taiwan dates, swaps reverse selected dates in UI, accepts either endpoint alone, converts to UTC, and includes the whole end day. After a date is selected, its displayed value remains in a stable single-line `yyyy/MM/dd` format.
- Filter and results are independently collapsible sections. Without an active search, open conditions expanded; with active search, open results expanded. When Search is started, automatically collapse conditions and expand results. Closing without Search retains draft choices. Search shows loading and prevents duplicate submissions.
- With an active search, the results sheet opens in a partially expanded state and supports an upward swipe to full-screen; the sheet remains draggable while its result list scrolls.
- Successful nonempty search replaces existing scope lines and list, in API order. Show count computed by frontend from retained features; results columns are SPI_NUM, status and action. State 1–4 displays the confirmed labels with distinct styling from `filter-options.md`; each status capsule fits its label instead of filling the whole column. Skip rows lacking SPI_NUM; show fallback status for missing state. A row with SPI_NUM but no drawable map line stays in the list and count; disable 檢視 and display a reason explaining why it cannot be inspected. The action is labeled `檢視` and uses a white, black-outlined, rounded pill button. Use a scrollable, virtualized list and retain all identifiable response rows. For filtered results, draw map lines whose geometry bounding box intersects the current visible map bounds; keep offscreen matching rows in the full list/count and draw their selected line on demand for 檢視.
- Inspect from a result focuses and highlights the gutter on the map and opens the existing inspect flow. Returning goes to map; filter choices and list remain available from the map button.
- While applied filters are active, all viewport-triggered reloads send those filters without visible-bound parameters and refresh map/list/count together. On empty success preserve prior map/list/count and Toast `本次搜尋無條件內資料`; if no prior result, map remains empty. On query error preserve prior content and show a reason Dialog; on token expiration follow existing login path.
- Clear removes all conditions and immediately reloads the unfiltered visible scope. If that reload fails, preserve the prior map/list and show error. Applied filters/results are scoped to the current valid token; no persistence across a new login is required.

## Non-functional Requirements
- Preserve current map layer visibility, authorization, inspect and load indicator behavior; keep long result lists responsive.

## Acceptance Criteria
- AC-001: Online map offers the filter button and two collapsible sections with the specified fields and selection display; offline map hides/disables the button. Clear and Search buttons have matching outer dimensions. SPI_NUM and XY_NUM labels are above and visually separate from their text fields.
- AC-002: Unfiltered viewport requests serialize visible bounds and no condition filters. Requests with one or more applied filters serialize the selected text keys, date keys, single-choice keys, and indexed multi-select keys with exact confirmed codes, and omit `minLat`, `maxLat`, `minLng`, and `maxLng`; empty selections are omitted.
- AC-003: Taiwan dates swap when reversed, support either endpoint, and serialize UTC with inclusive end day. After selection, both date controls continue to display the selected date as one line in `yyyy/MM/dd` format.
- AC-004: Nonempty success atomically updates map lines, result rows and feature-derived count; applied filters remain on subsequent viewport-triggered queries without bounds, with API order preserved.
- AC-005: List displays specified columns and distinct state styles, with each status capsule sized to its label. The action is a white rounded outlined `檢視` button with black text and border. Skip rows without SPI_NUM and label missing state. Rows with a drawable line can 檢視, focus/highlight and launch existing inspection; returning preserves search state. Rows with SPI_NUM but no drawable line remain listed and counted, with disabled 檢視 and a visible explanation.
- AC-006: Empty success preserves previous map/list/count and shows exact Toast; first empty result keeps empty map; API failure preserves content and shows reason Dialog; 401 follows existing login handling.
- AC-007: Clear immediately reloads unfiltered viewport, with prior visible results preserved on failure; draft choices persist across sheet close; active state persists only for current token.
- AC-008: Badge shows currently retained list count, including identifiable nondrawable rows, while filtering is active; starting Search collapses conditions and expands results; reopening sheet expands results with active search and conditions without it; active results open partially expanded and can be swiped to full-screen; result scrolling and loading/duplicate submission handling work.
- AC-009: SPI_NUM and XY_NUM entry boxes retain a white background. Selecting dates keeps the filter sheet anchored with its bottom controls visible; both date controls remain fixed-height single-line `yyyy/MM/dd` labels.
- AC-010: Large filtered result sets retain every identifiable row in API order and the displayed count matches those rows. The list remains virtualized/scrollable; the map draws only features whose geometry bounding boxes intersect the visible map bounds. Selecting an offscreen drawable row draws that line on demand for 檢視 and restores temporary map state afterward.

## Constraints
- Images provide style, not additional fields. No pagination or backend total field is assumed. No changes to production form field mappings.
- The current working tree has a pre-existing unrelated modification in `gradle/libs.versions.toml`; preserve it. No untracked `app/release/` files are currently present.

## Open Questions
- Backend must confirm that `/api/v1/map/scopeSearch` accepts filter-only requests without bounds, as well as the corrected search codes and date semantics, before verification can claim integration PASS.
