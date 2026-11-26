# Issue Log

## ISS-1126-001

- Category: requirement_gap
- Priority: P1
- Status: closed
- Phase: knowledge_resolution
- Impact: Cross-sheet synchronization cannot be planned without defining query timing, Clear, and zero-selection semantics; these differ from existing feat-1124 and feat-1118-2 behavior.
- Evidence: feat-1124 requirement.md defines empty multi-select as no restriction and Clear as an unfiltered viewport reload; feat-1118-2 requirement.md defines zero selected districts as no polygon data. The current user request requires synchronization.
- Resolution: On 2026-11-26, the user chose immediate selector synchronization with API submission only on Search, Clear to all 13 plus unfiltered viewport reload, and zero-selection Search with no town_code restriction.
- Next action: plan_review.

## ISS-1126-002

- Category: planning_gap
- Priority: P1
- Status: closed
- Phase: plan_review
- Impact: AC-001 immediate cross-sheet and polygon synchronization is not executable from the current search-dialog event path.
- Evidence: `GutterSearchBottomSheet.showMultiChoiceDialog` updates its local selection on checkbox taps and calls `onSelected` only from Confirm; plan steps 4 and 7 do not resolve the event boundary, Cancel behavior, or visible all/partial state. See plan-review.md Finding 1.
- Resolution: analysis.md and plan.md now define per-tap live synchronization, no-API Confirm, and guarded rollback on Cancel/Back/outside; focused pre-Confirm UI and request assertions are specified. Confirmed by Critic Review Iteration 2; closed.
- Next action: plan_review.

## ISS-1126-003

- Category: planning_gap
- Priority: P1
- Status: closed
- Phase: plan_review
- Impact: A stale full-draft callback or restored sheet snapshot may replace a newer canonical district selection.
- Evidence: `GutterSearchBottomSheet.publishDraft` sends all `ScopeSearchFilters` fields and `LayersBottomSheet` holds a local argument snapshot; plan step 7 only covers older applied-search results. See plan-review.md Finding 2.
- Resolution: analysis.md and plan.md now define MapOverlayController district state as canonical, a district-only callback, sanitized generic drafts, host-first sheet rebinds, and stale-callback/recreation tests. Confirmed by Critic Review Iteration 2; closed.
- Next action: plan_review.

## ISS-1126-004

- Category: implementation_regression
- Priority: P2
- Status: resolved
- Phase: debug
- Impact: The host selection clears but all district rows remain visually checked in the open selector.
- Evidence: The neutral action cleared its Kotlin selection set and sent the empty names to the host, but the dialog's multi-choice BooleanArray remained at its initial all-selected values. The focused emulator case asserted host selection empty and observed `ListView.checkedItemCount == 13` before the fix.
- Acceptance criteria: feat-1126 AC-001 and the user's follow-up requiring deselect-all to persist.
- Resolution: All-toggle now updates the backing checked BooleanArray and ListView choice state as well as the host selection. Explicit all-toggle persists on dismissal; ordinary row edits still restore the opening selection. Emulator tests assert zero checked rows immediately and cover Back persistence plus ordinary Cancel rollback.
- Next action: verification.

## ISS-1126-005

- Category: implementation_regression
- Priority: P2
- Status: resolved
- Phase: debug
- Impact: Condition filters and results can both be expanded, contrary to the requested paired accordion behavior.
- Evidence: Each header callback toggles only its own section through `setConditionsExpanded` or `setResultsExpanded`.
- Acceptance criteria: User follow-up requiring mutually exclusive expansion.
- Resolution: Expanding either section collapses its sibling. Emulator test covers both directions.
- Next action: verification.

## ISS-1126-006

- Category: implementation_regression
- Priority: P2
- Status: resolved
- Phase: debug
- Impact: An active search opens the condition/result sheet half-expanded rather than fully expanded.
- Evidence: `GutterSearchBottomSheet.onStart()` assigns `STATE_HALF_EXPANDED` when `host().isSearchActive()` is true.
- Acceptance criteria: User follow-up requiring the search sheet to open fully expanded.
- Resolution: Search sheet now always starts `STATE_EXPANDED`; active-search emulator test passes.
- Next action: verification.
