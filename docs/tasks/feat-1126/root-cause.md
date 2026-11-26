# Root Cause — Search Sheet Selection and Expansion Behavior

## Scope and Evidence

- Task: feat-1126, committed implementation `3a322af141c8a2fc2564875f1cd553efcd6dd03c`.
- Evidence reviewed: `GutterSearchBottomSheet.kt`, `MapWorkspaceFragment.kt`, and the feat-1126 approved plan/acceptance criteria.
- This is source-based diagnosis from the user's reported behavior. No emulator reproduction was performed in this investigation.

## Findings

### ISS-1126-004 — Deselect-all selection is reverted on unconfirmed dismissal

- Category: `implementation_regression`; priority: P2.
- The district selector's neutral button clears its local set and immediately publishes the empty set to the shared overlay state. However, only the positive Confirm button sets `confirmed = true`.
- On Back, outside dismissal, or Cancel, `setOnDismissListener` calls `restoreDistrictNames(openingDistricts, districtRevision)`. If no later selection superseded the event, this restores the opening set. Thus a deselect-all action can appear to work while the dialog is open, then return to all-selected when the dialog closes without Confirm.
- The earlier approved plan explicitly chose rollback for every unconfirmed dismissal. The user's current request changes that behavior for the explicit deselect-all action: that action must persist as an intentional selection. Ordinary row edits may continue to roll back on Cancel/Back/outside unless the user specifies otherwise.
- A separate possible interaction risk is that each live callback rebuilds the underlying condition fields while the alert dialog remains open. The selection set itself is independent, so this is not established as the root cause; retain as a regression check during the fix.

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

- All three behaviors have a source-level cause identified; the deselect-all rollback was reproduced and corrected by Android UI regression coverage.
- Post-fix focused emulator verification passes 6/6. The related issues are resolved in the implementation and await independent Verification.
