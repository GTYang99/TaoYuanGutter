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
