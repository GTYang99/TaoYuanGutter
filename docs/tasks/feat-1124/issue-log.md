# Issue Log — feat-1124 Follow-up

## ISS-1124-01 — Date selection shifts and clips the search sheet

- Task: feat-1124
- Phase: planning
- Category: implementation_regression
- Priority: P2
- Status: open
- Impact: After selecting a date, the filter sheet moves down and its bottom controls become hidden.
- Expected: The sheet remains anchored and date controls retain a fixed-height single-line value.
- Evidence: User report; no device recording available yet.
- Next action: planning / implement fixed date control geometry and verify on device.

## ISS-1124-02 — Large filtered response may crash the app

- Task: feat-1124
- Phase: planning
- Category: unknown
- Priority: P2
- Status: open
- Impact: User reports a possible crash when search results are numerous.
- Evidence: Static path draws every response feature as a Google Maps polyline; no stack trace or reproducible result count provided.
- Next action: planning / keep all rows and count while limiting map rendering to features intersecting visible map bounds; verify on device.

## ISS-1124-03 — Search sheet sections and result row styling differ from request

- Task: feat-1124
- Phase: planning
- Category: implementation_regression
- Priority: P2
- Status: open
- Impact: Search leaves conditions expanded; result status outlines stretch to the full column; operation label/style is incorrect.
- Expected: Search collapses conditions and expands results; status capsule hugs its text; operation is a white rounded outlined `檢視` action with black text/border.
- Evidence: User report and current source/layout.
- Next action: planning / implement scoped UI fixes and verify.
