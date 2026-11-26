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
- Phase: implementation
- Category: implementation_regression
- Priority: P1
- Status: open
- Impact: User reports that tapping the main-map filter button closes the app before the search panel becomes usable.
- Expected: Tapping the filter button opens the search panel.
- Evidence: User-provided AndroidRuntime trace on 2026-11-25 shows `ClassCastException` in `TextInputLayout.updateInputLayoutMargins()` while `GutterSearchBottomSheet.addTextField()` adds the first input. The call is reached from `buildConditionFields()` during `onViewCreated()`. Production source at the cited line passes a generic `ViewGroup.LayoutParams`.
- Implementation: Replaced the generic child params with `LinearLayout.LayoutParams` and added a focused instrumentation regression test that opens the sheet. The app and test compile successfully; runtime execution is still unavailable because ADB cannot start.
- Next action: Verification / run the focused instrumentation test and confirm the filter sheet opens on Android.


## ISS-1124-07 — Search submission moves the open sheet downward

- Task: feat-1124
- Phase: implementation
- Category: requirement_gap
- Priority: P2
- Status: open
- Impact: Submitting a search from a full-height sheet caused it to move down to the partial height, reducing the visible result area.
- Expected: Starting/completing a search preserves the current height of the already open sheet; the user controls any drag. Reopening a sheet with active results still starts partially expanded.
- Evidence: User correction on 2026-11-25; source review found the Search-handler `STATE_HALF_EXPANDED` call after `onSearchRequested()`. `MapWorkspaceFragment.requestFilterSearch()` activates filters synchronously before launching the query.
- Implementation: Removed the Search-handler state transition and its now-unused helper. Added instrumentation cases for retaining expanded state after a simulated completed search and reopening active results at half height. App/JVM/instrumentation compilation passes; runtime remains unverified because ADB cannot start.
- Next action: Verification / run the focused instrumentation cases on Android and confirm AC-008.

## ISS-1124-08 — Search-sheet instrumentation fixture cannot launch

- Task: feat-1124
- Phase: implementation
- Category: implementation_regression
- Priority: P2
- Status: resolved
- Impact: The focused Android UI tests stop before opening the search sheet, leaving the filter-sheet launch and height behavior without runtime evidence.
- Expected: `GutterSearchBottomSheetCrashUiTest` launches its host fragment and executes the focused filter-sheet cases.
- Evidence: On revision `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`, `:app:connectedDebugAndroidTest` on emulator `emulator-5554` failed at `openingSheetBuildsConditionTextFields`. The runner reports `TestSearchSheetHostFragment must be a public static class` while `MainShellActivity.onCreate()` adds the test fragment. The fixture is declared `private class` in `GutterSearchBottomSheetCrashUiTest.kt:116`; the report is under `/private/tmp/feat1124-verify.DMHd38/app/build/reports/androidTests/connected/debug/`.
- Root cause: The fixture is a private nested Kotlin Fragment class. FragmentManager requires it to be public and static; it rejects the host before creating the sheet. AC-001 and AC-008 remain NOT VERIFIED because no product behavior was reached.
- Fix plan: Remove `private`, retain the nested non-`inner` class and public no-argument constructor, and rerun the focused instrumentation class on the emulator. No production code is in scope.
- Resolution: Made the nested host Fragment public and retained its static nested form/no-argument constructor. The focused instrumentation class passed all three cases on the Medium_Phone API 36 emulator.
- Next action: Independent Verification / verify the new committed revision; full AC-001/AC-008 visual and interaction coverage remains subject to the Verification plan.
