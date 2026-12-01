# Fix Plan — Search Sheet Selection and Expansion

## Re-Verification Follow-up — ISS-1126-008 / AC-001

### Minimum Scope

- In the unconfirmed district-dialog dismissal branch, call the existing revision-guarded `restoreDistrictNames(openingDistricts, districtRevision)` as today.
- After that call, read the host's current district names and project those names into the sheet's local `draft.townCodes` before rebuilding condition fields. If the host accepted rollback, this is the opening selection; if a newer external revision caused rejection, this is the newer canonical selection.
- Preserve ordinary row-edit Cancel/Back/outside rollback when no later update exists. Keep explicit all-toggle persistence and Confirm behavior unchanged.

### Regression Coverage

1. Make the test host implement the same revision guard as `MapWorkspaceFragment`.
2. Open the dialog with A, make an ordinary live edit at r1, publish a later external selection B at r2, then dismiss the old dialog. Assert host state, visible district summary, and the next dialog's checked rows all show B.
3. Retain the ordinary unconfirmed edit rollback case and assert it restores A when no newer revision exists.
4. Run the focused Android UI class and Debug unit/build checks; record camera-idle investigation separately.

### Guardrails

- Fix only local stale-state reconciliation after a guarded rollback.
- Do not modify the host revision policy or approved selection semantics.
- Keep ISS-1126-009 in Investigation; its two camera-idle timeouts do not establish this issue's cause.

## Verification Failure Follow-up — ISS-1126-007 / AC-006

### Minimum Scope

- Establish one final Clear draft in `MapWorkspaceFragment` after restoring all 13 canonical districts and clearing every non-district criterion. After the callback returns, make `GutterSearchBottomSheet` read `currentDraftFilters()` and render that final state through its existing render-only method.
- Do not rely on `onDistrictNamesChanged()` to render, since that method intentionally does nothing when selection is unchanged. The sheet's final render must follow the callback for both unchanged and changed district sets.
- Keep the single existing `requestFilterSearch(ScopeSearchFilters.EMPTY, isClear = true)` bounded reload. Do not publish the rendered draft back as a new search or duplicate the request.
- Preserve existing failed-reload behavior: both controls retain all 13 selected districts and cleared criteria while previous map/list/count remain visible.

### Regression Coverage

1. Clear while all 13 districts are already selected; verify the sheet selector still shows all 13 after the clear action and after request completion.
2. Apply/select a partial district set and a non-district criterion such as SPI_NUM, then Clear; verify all 13 districts are selected, every non-district field is empty, and exactly one bounded unfiltered request is made.
3. Exercise reload failure and assert the final cleared controls remain visible while previous results/count are retained.
4. Run focused UI/host coverage plus the relevant JVM tests and Debug build; record backend and hosted CI limitations separately.

### Guardrails

- Change only the Clear state handoff and its focused tests.
- Do not change the approved Clear request semantics, API contract, or applied-filter behavior.
- Do not claim AC-006 fixed until production-path behavior is exercised; then commit the implementation and evidence before independent Verification.

### Execution Result — 2026-11-30

- Implemented post-callback final draft rendering in `GutterSearchBottomSheet`; the host Clear callback and single bounded reload semantics remain unchanged.
- Added emulator coverage for Clear from already-all and partial district selections, checking selected count, cleared text fields, empty request filters, and one reload callback.
- Focused UI class: PASS, 8/8 on Medium_Phone (AVD), Android 16 / API 36. Full Debug JVM unit tests: PASS. Connected task built the Debug APK and compiled Android test Kotlin sources.
- Fix commit: `1f5b1d9f8b9d8e978654ea53654da435296e49bf`. Ready for independent Verification; combined backend and hosted CI evidence remain open.

## Scope

- Resolve ISS-1126-004, ISS-1126-005, and ISS-1126-006 only.
- Preserve immediate district synchronization, ordinary search-field behavior, applied result state, and result rendering.

## Steps

1. Treat the explicit district deselect-all action as a committed selection event. Track that action separately from the dialog's generic Confirm state so a later Back/outside close does not restore all districts. Keep rollback for ordinary unconfirmed row edits as required by current behavior.
2. Make the two section header handlers mutually exclusive: opening conditions closes results; opening results closes conditions. Closing the currently open section remains allowed, so both can be collapsed.
3. Always set the search bottom sheet to `STATE_EXPANDED` in `onStart()`, regardless of applied-search state. Keep result content's own accordion state behavior intact.
4. Add focused regression coverage for deselect-all followed by Confirm, Back and outside dismissal; ordinary row edit rollback; both accordion directions; and opening with an active search.
5. Run targeted JVM tests, Debug build, Android test compilation, and focused emulator interaction coverage. Record missing device/backend/CI evidence as `NOT VERIFIED`.

## Execution Result

- Implemented all-toggle persistence, paired accordion expansion, and expanded sheet opening.
- Focused emulator suite: 6/6 PASS, including all-toggle followed by Back and ordinary row edit followed by Cancel.
- Debug APK build, focused JVM tests, and Android test compilation: PASS.

## Validation Mapping

| Issue | Required evidence |
|---|---|
| ISS-1126-004 | UI state remains empty after explicit deselect-all closes the dialog; ordinary unconfirmed edits retain rollback behavior. |
| ISS-1126-005 | Opening either section collapses the other; both cannot be expanded together. |
| ISS-1126-006 | Opening the search sheet with an applied search yields `STATE_EXPANDED`. |

## Rollback

- Revert only the fix commit if these changes break district synchronization or search-sheet navigation.
