# Plan Review

Task: feat-1126
Reviewer: Plan Critic Agent
Review Iteration: 2
Review Date: 2026-11-26

## Summary

**Review Result: APPROVED**

The Planning revision resolves both Round 1 blockers. It defines live district events, dismissal rollback, canonical state ownership, stale-draft handling, and focused tests. The plan is ready for implementation after feat-1118-2 has independent Verification PASS and an exact passing revision is pinned.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | PASS | The resolved immediate-sync, Search-only API, Clear, and zero-selection decisions are represented. |
| Acceptance Criteria complete | PASS | AC-001–AC-008 cover the requested behavior and integration. |
| Repository analysis complete | PASS | Analysis now covers deferred search-dialog commits, generic full-draft callbacks, and stale layer arguments. |
| Architecture impact reasonable | PASS | A shared selection in the existing map/overlay host is proportionate. |
| Affected modules identified | PASS | Both sheet hosts, overlay state, persistence, query mapping, and merge assets are listed. |
| Dependencies identified | PASS | feat-1118-2 Verification PASS and a pinned revision are explicit prerequisites. |
| Risks evaluated | PASS | Live-dialog rollback, external revisions, stale drafts, and sheet recreation are addressed. |
| Test Plan complete | PASS | JVM and emulator cases distinguish per-tap updates, Confirm, dismissal, stale drafts, and recreation. |
| Regression Plan complete | PASS | Existing search, layer, resource, and result behavior is covered. |
| Open Questions documented | PASS | Product decisions are resolved; backend and source verification remain evidence gates. |
| Implementation steps actionable | PASS | Steps 4–6 and 9 define the district event boundary, canonical owner, and rebind behavior. |
| Scope appropriate | PASS | Changes stay within the two features and their integration. |
| Task size appropriate | PASS | Source merge, synchronization, and focused regression fit one integration task. |
| Rollback strategy | PASS | Uncommitted abort and task-branch revert are defined. |

## Findings

### Finding 1

- **Severity:** Major
- **Category:** Selection event and UI synchronization
- **Description:** AC-001 requires a district selection in either control to update both controls and polygon layers immediately. The current search dialog changes only its local `selected` set on each checkbox tap; `onSelected` and `publishDraft()` run only when Confirm is pressed. Plan steps 4 and 7 say to synchronize and re-render, but do not say whether a checkbox tap or Confirm is the shared-selection event, how Cancel behaves after a live change, or how an already visible selector displays the new all/partial state. Following the current callback path would leave the polygon selection unchanged until Confirm.
- **Recommendation:** State the exact search-selector event boundary and Cancel behavior consistent with AC-001. Add an explicit step to update the shared selection, both visible controls, and polygon sources at that boundary without a scopeSearch call. Add an interaction assertion that distinguishes this from Confirm-only publication.
- **Planning Response:** Revised analysis.md Current/Expected Behavior and plan.md steps 4–6, 9–10. Each search district checkbox or all-toggle tap is now the live event; it updates the canonical selection, both visible controls, polygon sources, and persistence without scopeSearch. Confirm emits no second change. Cancel, Back, or outside dismissal restores the opening set through the same path, guarded against a later external revision. Focused JVM/emulator cases distinguish a pre-Confirm tap from Confirm-only publication and cover dismissal behavior.
- **Status:** Resolved in Review Iteration 2.

### Finding 2

- **Severity:** Major
- **Category:** State ownership and stale draft callbacks
- **Description:** `GutterSearchBottomSheet` publishes the entire `ScopeSearchFilters` draft after non-district edits, while `LayersBottomSheet` holds its own district snapshot from arguments. Plan step 7 guards older applied-search results, but does not specify how a later full-draft callback or a restored sheet snapshot is prevented from overwriting a newer shared district selection. That path can violate AC-001, AC-005, and AC-007 even without an API race.
- **Recommendation:** Define one canonical district owner and a district-specific update path. On generic draft updates, preserve the canonical town-code snapshot rather than accepting a possibly stale `townCodes` field; rebind visible/restored controls without emitting a reciprocal change. Test a layer selection followed by a non-district search edit, sheet recreation, and an in-flight response.
- **Planning Response:** Revised analysis.md and plan.md steps 4, 6–7, 9–10. MapOverlayController.OverlayState.selectedDistricts in the active map host is the canonical set; MainViewModel persists it. A district-specific callback is the only path that changes it. Generic full-draft callbacks replace incoming townCodes with a canonical projection, and Search snapshots the canonical set again. Layer/search sheets rebind from the host without emitting callbacks; tests cover a layer selection followed by a stale non-district draft, sheet recreation, and an in-flight response.
- **Status:** Resolved in Review Iteration 2.

### Finding 3

- **Severity:** Suggestion
- **Category:** Integration baseline freshness
- **Description:** The plan and analysis cite feat-1118-2 HEAD `906c4b5b`; the source branch is now at `d21a49a1` and its working state reports `NOT VERIFIED` in Infrastructure. The plan already correctly waits for independent Verification PASS and pins that exact revision before merging.
- **Recommendation:** Refresh the baseline SHA, source state, and overlapping-file review when the source Verification gate passes. Keep the unrelated source checkout edits out of integration evidence.
- **Planning Response:** The source revision is intentionally not pinned while feat-1118-2 remains in Verification. Analysis and plan now label 906c4b5b as a historical research snapshot and require a fresh passing SHA plus merge review at Implementation step 1.
- **Status:** Deferred until the source Verification gate; non-blocking suggestion.

## Blocking Issues

None.

## Improvement Suggestions

- Refresh the feat-1118-2 baseline and merge analysis after its Verification PASS (Finding 3).

## Decision

**APPROVED.** Both blocking findings are resolved in the revised analysis, plan, and test scope. Plan approval does not authorize starting the source merge or production-code changes before feat-1118-2 reaches independent Verification PASS and its exact passing revision is pinned. The combined revision still requires its own validation, CI, and independent Verification.

## Next Action

Implementation: first check the feat-1118-2 Verification gate and pin the passing revision. While it remains NOT VERIFIED, hold the merge and code changes.

## Review Notes

- Read-only review of feat-1126 requirements, knowledge resolution, analysis, plan, state, architecture, source branch interfaces, relevant tests, and source verification status.
- Review Iteration 1 requested changes; Review Iteration 2 checked each Planning response against the revised analysis, implementation steps, and test cases.
- No production code was changed and no build or runtime tests were executed during Plan Review.
- feat-1124 backend, device, and CI integration limitations remain validation gates; this decision does not convert them to PASS.

## Review History

- Iteration 1: REQUEST_CHANGES for ISS-1126-002 and ISS-1126-003.
- Iteration 2: APPROVED after both planning gaps were resolved; feat-1118-2 Verification PASS remains an implementation prerequisite.
