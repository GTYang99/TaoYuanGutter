# Root Cause — Search Sheet Selection and Expansion Behavior

## Scope and Evidence

- Task: feat-1126, committed implementation `3a322af141c8a2fc2564875f1cd553efcd6dd03c`.
- Evidence reviewed: `GutterSearchBottomSheet.kt`, `MapWorkspaceFragment.kt`, and the feat-1126 approved plan/acceptance criteria.
- This is source-based diagnosis from the user's reported behavior. No emulator reproduction was performed in this investigation.

## Findings

### ISS-1126-004 — Deselect-all leaves the dialog rows checked

- Category: `implementation_regression`; priority: P2.
- The district selector's neutral button clears the local `selected` set and publishes the empty set to the host. The dialog is built with a separate `BooleanArray` of checked rows. The neutral action updated `ListView` check states but did not update that backing array.
- The Android multi-choice list redraws from the original BooleanArray, so the rows remained checked even though the host's canonical district set had become empty. The first regression test checked only host state after dismissing the dialog and therefore missed the visible checked rows.
- A second issue remains relevant to dismissal: only positive Confirm sets `confirmed = true`, and unconfirmed ordinary row edits roll back on dismissal. The neutral all-toggle is now tracked as an explicit selection action, so it remains committed on dismiss as required by the user's behavior request.
- The earlier approved plan explicitly chose rollback for every unconfirmed dismissal. The user's current request changes that behavior for the explicit deselect-all action: that action must persist as an intentional selection. Ordinary row edits may continue to roll back on Cancel/Back/outside unless the user specifies otherwise.
- Each district event also rebuilds the underlying condition fields while the alert dialog remains open. The focused reproduction now exercises this production-like callback and verifies the checked rows directly.

### ISS-1126-005 — Accordion sections are independent

- Category: `implementation_regression`; priority: P2.
- `conditionsHeader` calls only `setConditionsExpanded`, and `resultsHeader` calls only `setResultsExpanded`. Neither handler closes the other section. Both content containers can therefore remain visible at once.
- This violates the new mutual-exclusion behavior: expanding conditions must collapse results, and expanding results must collapse conditions.

### ISS-1126-006 — Search sheet starts half-expanded when a search is active

- Category: `implementation_regression`; priority: P2.
- `GutterSearchBottomSheet.onStart()` selects `STATE_HALF_EXPANDED` when `host().isSearchActive()` is true. A previously applied search therefore opens the sheet in a half-expanded state, contrary to the requested fully expanded initial view.

## Affected Acceptance Criteria

- feat-1126 AC-001: administrative district selection in the search control must remain synchronized with the shared selection.
- New UI expectations from the user's follow-up: deselect-all persistence; mutually exclusive accordion sections; search sheet opens fully expanded. These are added to the task's implementation/debug scope and do not change API or data contracts.

## Root-Cause Status

- All three behaviors have source-level causes identified. The deselect-all defect was reproduced as a checked-row cache mismatch and corrected by synchronizing both the ListView and its backing BooleanArray.
- The targeted case and full focused emulator class pass after the checked-state fix. Independent Verification remains pending for the combined task.
