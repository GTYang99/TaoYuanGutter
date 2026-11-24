# Knowledge Resolution

## Sources reviewed
- User supplied `/Users/a10362/Desktop/markdown file/TY/ty_feat_1124.md`, nearby 篩選條件／搜尋結果 reference images, and this conversation's OQ 1–45 decisions and later geometry decision. The complete option tables and reviewable style decisions are transcribed in `filter-options.md`.
- `AGENTS.md`, `ai/knowledge-resolution-rules.md`, `ai/planning-rules.md`, architecture and canonical templates.
- Current `GutterApiService`, `GutterRepository`, `ScopeViewportLoader`, `ScopeMapCoordinator`, `ScopeGutterPolylineController`, `MapWorkspaceFragment`, `MainBlockingUiController`, dashboard filter sheet and nearby tests.
- `docs/product/`, `docs/design/`, `docs/api/`, `docs/assets/` contain templates rather than an approved task-specific contract.

## Resolved decisions
| Source | Decision or constraint | Confidence | AC |
|---|---|---|---|
| User OQ 1, 26–38 | Markdown determines fields; images guide visual style. Conditions and results are independently collapsible sections of one sheet. | High | AC-001, AC-005 |
| Earlier user decision for OQ 13 | Filter fields use indexed query keys. 淤積程度 uses `filters[IS_SILT][0]` (0 否, 1 是); 溝體結構受損 uses `filters[IS_BROKEN][0]` (0 無, 1 輕度, 2 嚴重). | Superseded by the user's explicit 2026-11-24 correction below | AC-002 |
| User correction on 2026-11-24 | Filter criteria and visible-map bounds are separate. Any query with at least one applied condition omits all four bounds (`minLat`, `maxLat`, `minLng`, `maxLng`); an unfiltered viewport query continues to send bounds. | High as current explicit user decision; server acceptance remains unverified | AC-002, AC-004, AC-007 |
| User visual corrections on 2026-11-24 | Clear and Search buttons share the same outer dimensions; SPI_NUM/XY_NUM titles sit above their text fields; active result sheets can be swiped from a partial state to full-screen. | High as current explicit user decision | AC-001, AC-008 |
| User correction on 2026-11-24 | `IS_SILT` is a single-choice silt-level filter with 0=無, 1=輕度, 2=嚴重; `IS_BROKEN` is a single-choice damage filter with 0=否, 1=是. Each serializes only at index 0. Filter sections use distinct plus/minus icons, collapsing conditions also hides Clear/Search, numeric text boxes are compact square white fields, and result status/action controls use centered matching typography and height. | High as current explicit user direction; 40dp visible field height is an implementation assumption for “too tall” | AC-001, AC-002, AC-005, AC-008, AC-009 |
| User OQ 4–5, 14–15 | Taiwan calendar dates serialize as UTC; either bound may be sent; reverse selections swap visually. End date includes the full day. | High | AC-003 |
| User OQ 8–10, 16, 19–23, 39–45 | Successful nonempty queries replace map/list/count; empty/error responses preserve previous map/list/count, with specified Toast/Dialog. Active filters follow viewport reloads and survive for token lifetime. Clear immediately reloads unfiltered viewport. | High | AC-004, AC-006, AC-007 |
| User OQ 27–34, 37–38 | API order, local feature count, list row fields and existing inspect flow; missing SPI_NUM skipped, missing state gets fallback text. | High | AC-005, AC-008 |
| User decision after Plan Review iteration 1 | Keep an identifiable result row without drawable geometry, count it, disable Inspect and explain why. | High | AC-005, AC-008 |

## Conflicts and missing evidence
- Source form editing agrees with the corrected key-to-field names, but the supplied choice labels/codes differ from the original Markdown. The latest user correction controls search. Verify actual backend interpretation before API integration PASS; no production form mapping change is authorized.
- The Markdown calls its sample GeoJSON a `request`; its structure is a response. Existing `ScopeSearchResponse` matches it, so no response model change is planned.
- The Markdown's status order and image-only fields conflict with later user decisions; later decisions control.
- No backend response trace confirms the new filter keys, one-sided date query, or full-day inclusive end boundary. These require integration evidence.
- No backend contract confirms that `/api/v1/map/scopeSearch` accepts filter-only requests without viewport bounds. The latest user decision requires omission; server acceptance must be verified before integration PASS.

## Safe planning assumptions
- A row without SPI_NUM cannot be inspected and is omitted; a row with SPI_NUM but absent/unknown state shows a fallback label. A row without a drawable line remains listed, with disabled Inspect and a reason.
- Count/tag use the retained, usable list count after invalid rows are skipped, since the API exposes no separate total field or pagination.
- No active criteria means an unfiltered viewport query with visible bounds; editing unsent draft choices does not change the applied query.
- Any nonempty applied criteria means a filter-only request without visible bounds, including viewport-triggered refreshes while those criteria remain active.

## Questions requiring approval
- None for drafting a reviewable plan. Backend filter semantics remain a verification gate.
