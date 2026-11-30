# Root Cause — Search Sheet Selection and Expansion Behavior

## Verification Failure — ISS-1126-007 (2026-11-30)

### Scope and Evidence

- Task: feat-1126, verification revision `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb`.
- Failed acceptance criterion: AC-006 (Clear behavior).
- Evidence: independent Verification source/control-flow review recorded in `verification.md` and `evidence/verification-20261130-89b2ef08/review-evidence.md`. No runtime Clear reproduction was performed, so the concrete visible outcome is a deterministic source-path diagnosis, not a claimed emulator observation.

### Root Cause

The Clear flow has two independently owned filter snapshots: the sheet's local `draft` and the map host's `draftSearchFilters`. `GutterSearchBottomSheet` first assigns `ScopeSearchFilters.EMPTY` to its local draft and rebuilds its condition fields, then calls `host.onClearRequested()`. The host updates the canonical district selection to all 13, sets its own draft to EMPTY, and starts the bounded unfiltered request, but it does not unconditionally render that final draft back into the sheet.

The apparent rebind is nested in `MapWorkspaceFragment.onDistrictNamesChanged()`, and runs only when the canonical district set changes. Therefore:

1. If all 13 districts were already selected, Clear's district update is a no-op. The sheet receives no host rebind, leaving its locally cleared town-code selection visible as zero districts even though the canonical layer selection remains all 13.
2. If a subset was selected, the district update runs and renders `draftSearchFilters` before `onClearRequested()` replaces the host draft with EMPTY. That intermediate host draft can still contain the previous non-district criteria (for example SPI_NUM), so it can repopulate the sheet with values that Clear should remove. The subsequent EMPTY assignment is not rendered back to the sheet.

The request path itself submits `ScopeSearchFilters.EMPTY` with `isClear = true`; the defect is the missing final sheet-state reconciliation after Clear, caused by making UI binding an incidental side effect of a district-change callback. It violates AC-006's requirement that both controls show all 13 districts and all other criteria are cleared.

### Affected Code and Risk

- `GutterSearchBottomSheet.kt`: Clear listener clears the local draft and rebuilds controls before notifying the host.
- `MapWorkspaceFragment.kt`: `onDistrictNamesChanged()` renders the draft only when districts actually change; `onClearRequested()` changes host draft after that callback and sends no final render.
- Regression risk: an indiscriminate rebind could trigger generic draft callbacks or alter current query/result state. The correction should read the host's final draft after the clear callback and use the existing render-only path, without publishing a draft or issuing another request.

### Classification

- Issue: ISS-1126-007.
- Category: `implementation_regression`; Verification category `implementation`.
- Priority: P2.
- Routing: `debug` then `implementation_debug`, followed by Developer Validation and independent Verification.
- The 31 selected JVM tests passing does not cover the production Clear host interaction. Hosted CI, backend integration, and combined AC evidence remain separate NOT VERIFIED items and are not root causes of this AC-006 failure.
- Follow-up: the production sheet now re-reads and renders the host snapshot after the Clear callback. Both already-all and partial-selection UI fixture cases pass on Android 16; the complete focused UI class passes 8/8. The fixture models the host's state transition, so full map/backend integration and independent Verification remain separate gates.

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
