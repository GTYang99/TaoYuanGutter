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

## ISS-1124-04 — Search section controls and result typography need another correction

- Task: feat-1124
- Phase: implementation
- Category: implementation_regression
- Priority: P2
- Status: resolved
- Impact: Section arrows are unclear, condition action buttons remain visible when fields collapse, text boxes look too tall/rounded, and status/action alignment and size do not match the requested design.
- Expected: Clear plus/minus affordances; Clear/Search collapse with condition fields; compact square white fields; centered 16sp status/action with similar control heights and a 0.5dp Inspect corner radius.
- Evidence: User correction on 2026-11-24 and current layout/source inspection.
- Implementation: Added circular plus/minus vector icons, grouped the fields and Clear/Search row under one collapsible container, set the visible text box to 40dp with a 48dp touch target, centered and enlarged result controls, and set the Inspect corner radius to 0.5dp.
- Next action: Verification / confirm the visual controls and section interaction on an Android device.

## ISS-1124-05 — Silt and damage search options use outdated mappings

- Task: feat-1124
- Phase: implementation
- Category: implementation_regression
- Priority: P2
- Status: resolved
- Impact: Search currently maps silt to 0=否/1=是 and damage to multi-select 0=無/1=輕度/2=嚴重, contrary to the latest user correction.
- Expected: `IS_SILT` single choice 0=無/1=輕度/2=嚴重 and `IS_BROKEN` single choice 0=否/1=是, each sent only at index `[0]`.
- Evidence: User correction on 2026-11-24 and current option/serializer source inspection.
- Implementation: Replaced silt and damage option values/labels with the approved single-choice mappings and serialize both only at query index `[0]`; updated the existing query and option assertions.
- Next action: Verification / confirm backend interpretation using a redacted request/response trace.

## ISS-1124-06 — App crashes when opening main-map search

- Task: feat-1124
- Phase: verification
- Category: implementation_regression
- Priority: P1
- Status: verified
- Impact: User reports that tapping the main-map filter button closes the app before the search panel becomes usable.
- Expected: Tapping the filter button opens the search panel.
- Evidence: User-provided AndroidRuntime trace on 2026-11-25 shows `ClassCastException` in `TextInputLayout.updateInputLayoutMargins()` while `GutterSearchBottomSheet.addTextField()` adds the first input. The call is reached from `buildConditionFields()` during `onViewCreated()`. Production source at the cited line passes a generic `ViewGroup.LayoutParams`.
- Implementation: Replaced the generic child params with `LinearLayout.LayoutParams`. On revision `e52be14a04b086118a5aa6d30ae61b9a213ed2ae`, the focused `openingSheetBuildsConditionTextFields` case passed on the isolated Medium_Phone API 36 emulator, confirming that condition fields are constructed without the reported exception.
- Next action: None for the field-construction crash. Main-map entry wiring and AC-001 visual checks remain part of task verification.


## ISS-1124-07 — Search submission moves the open sheet downward

- Task: feat-1124
- Phase: verification
- Category: requirement_gap
- Priority: P2
- Status: verified
- Impact: Submitting a search from a full-height sheet caused it to move down to the partial height, reducing the visible result area.
- Expected: Starting/completing a search preserves the current height of the already open sheet; the user controls any drag. Reopening a sheet with active results still starts partially expanded.
- Evidence: User correction on 2026-11-25; source review found the Search-handler `STATE_HALF_EXPANDED` call after `onSearchRequested()`. `MapWorkspaceFragment.requestFilterSearch()` activates filters synchronously before launching the query.
- Implementation: Removed the Search-handler state transition and its now-unused helper. On revision `e52be14a04b086118a5aa6d30ae61b9a213ed2ae`, both focused height cases passed on the isolated Medium_Phone API 36 emulator.
- Next action: None for the sheet-height defect; the remaining AC-008 collapse, scroll, badge, and loading behaviors still need verification.

## ISS-1124-08 — Search-sheet instrumentation fixture cannot launch

- Task: feat-1124
- Phase: implementation
- Category: implementation_regression
- Priority: P2
- Status: verified
- Impact: The focused Android UI tests stop before opening the search sheet, leaving the filter-sheet launch and height behavior without runtime evidence.
- Expected: `GutterSearchBottomSheetCrashUiTest` launches its host fragment and executes the focused filter-sheet cases.
- Evidence: On revision `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`, the test runner rejected the private fixture before opening the sheet. After the Debug fix, all three cases passed independently on revision `e52be14a04b086118a5aa6d30ae61b9a213ed2ae` using the isolated Medium_Phone API 36 emulator (`OK (3 tests)`).
- Root cause: The fixture was a private nested Kotlin Fragment class. FragmentManager requires it to be public and static; the initial runner rejected the host before creating the sheet. After the fixture fix, the focused construction and height cases pass; the broader AC-001/AC-008 criteria remain NOT VERIFIED.
- Fix plan: Remove `private`, retain the nested non-`inner` class and public no-argument constructor, and rerun the focused instrumentation class on the emulator. No production code is in scope.
- Resolution: Made the nested host Fragment public and retained its static nested form/no-argument constructor. The focused instrumentation class passed all three cases on the Medium_Phone API 36 emulator.
- Next action: None for the test-fixture defect; full AC-001/AC-008 visual and interaction coverage remains subject to the Verification plan.

## ISS-1124-09 — CI cannot provide feat-1124 validation evidence

- Task: feat-1124
- Phase: infrastructure
- Category: environment
- Priority: P2
- Status: open
- Impact: The CI gate has no run/status for the committed task revision, and the available GitHub workflow does not select feat-1124 JVM tests.
- Evidence: GitHub branch and PR searches return no task branch or PR; workflow/status lookups return no runs or statuses. `.github/workflows/android-ci.yml` selects five unrelated photo-upload/version test classes. The local task branch has no upstream and is 861 commits ahead of cached `origin/main` (891 files in the diff), so publishing it there would expose unrelated history. The configured GitLab remote's read-only lookup cannot connect, and no `.gitlab-ci.yml` exists.
- Resolution: Not resolved. No remote branch was pushed or CI workflow changed; those actions would either publish a broad diff or alter CI selection beyond the approved task plan.
- Next action: Infrastructure / establish the authoritative reachable CI remote and a task-scoped branch/workflow, then run CI for the committed feat-1124 revision.
