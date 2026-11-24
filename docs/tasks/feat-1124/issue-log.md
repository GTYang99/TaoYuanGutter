# Issue Log — feat-1124 Follow-up

## ISS-1124-01 — Date selection shifts and clips the search sheet

- Task: feat-1124
- Phase: verification
- Category: implementation_regression
- Priority: P2
- Status: open
- Impact: After selecting a date, the filter sheet moves down and its bottom controls become hidden.
- Expected: The sheet remains anchored and date controls retain a fixed-height single-line value.
- Evidence: User report; no device recording available yet.
- Implementation: fixed-height single-line date values and restoration of the prior sheet state after the fields rebuild.
- Next action: verification / confirm panel position and bottom controls on device.

## ISS-1124-02 — Large filtered response may crash the app

- Task: feat-1124
- Phase: verification
- Category: unknown
- Priority: P2
- Status: open
- Impact: User reports a possible crash when search results are numerous.
- Evidence: Static path draws every response feature as a Google Maps polyline; no stack trace or reproducible result count provided.
- Implementation: all rows/count are retained; map draws viewport-intersecting features; offscreen Inspect draws and removes a temporary line.
- Next action: verification / validate high-volume stability and offscreen Inspect on device. Full response parsing remains an unverified memory risk.

## ISS-1124-03 — Search sheet sections and result row styling differ from request

- Task: feat-1124
- Phase: verification
- Category: implementation_regression
- Priority: P2
- Status: open
- Impact: Search leaves conditions expanded; result status outlines stretch to the full column; operation label/style is incorrect.
- Expected: Search collapses conditions and expands results; status capsule hugs its text; operation is a white rounded outlined `檢視` action with black text/border.
- Evidence: User report and current source/layout.
- Implementation: Search collapses conditions and expands results; status pill hugs text; operation reads 檢視 in an outlined button.
- Next action: verification / confirm the sheet and row styling on device.
