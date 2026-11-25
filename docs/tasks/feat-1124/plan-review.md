# Plan Review — Iteration 8

Task: feat-1124 / ISS-1124-07
Reviewer: Plan Critic Agent
Review Date: 2026-11-25
**Result: APPROVED**

## Summary

The mini plan isolates the unwanted state change to the Search click handler: remove its post-submit `STATE_HALF_EXPANDED` assignment and the helper used only for that assignment. The explicit `onStart()` behavior remains: reopening an active search starts half-expanded. Conditions/results expansion, loading, and manual dragging stay in scope as preserved behavior.

AC-008 and the physical-device test row cover both requested states: an already-open expanded sheet remains expanded after results complete, and reopening an active search begins half-expanded. The focused instrumentation-test plan also covers Search submission after the host becomes active and reopening the active sheet. ADB/runtime testing is explicitly subject to the existing environment limitation.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | PASS | Preserve current height while the sheet remains open; retain half-expanded default only when reopening active results. |
| Acceptance Criteria complete | PASS | AC-008 distinguishes start/completion behavior from reopening behavior. |
| Repository analysis complete | PASS | Identifies the handler transition and the separate `onStart()` default. |
| Architecture impact reasonable | PASS | No data/query changes; uses existing BottomSheetBehavior and focused UI test. |
| Affected files identified | PASS | Search bottom sheet, existing instrumentation test, and task artifacts are listed. |
| Dependencies identified | PASS | Existing AndroidX/Material bottom sheet and test infrastructure; no new dependency. |
| Risks evaluated | PASS | Risk of removing/replacing the wrong transition is stated; reopen behavior is protected. |
| Test Plan complete | PASS | Instrumentation plan checks submitted-search state and active-sheet reopen; device row checks height after completion and reopen. |
| Regression Plan complete | PASS | Existing result/condition expansion, dragging, and query behavior remain protected. |
| Open Questions documented | PASS | No product decision remains; device runtime is marked subject to ADB availability. |
| Implementation steps actionable | PASS | Remove only the handler transition/helper and retain the `onStart()` assignment. |
| Scope appropriate | PASS | Narrow P2 correction for ISS-1124-07. |
| Task size appropriate | PASS | One state-transition regression. |
| Rollback strategy | PASS | Revert the follow-up fix while keeping earlier feat-1124 commits. |

## Findings

### Suggestion — Assert height after result rendering in the instrumentation case

Severity: **Suggestion**
Category: Test coverage
Description: The instrumentation plan checks the Search callback and active-sheet reopen, while the physical-device row explicitly waits for search completion. `renderSearchState()` currently does not change sheet state, but an assertion after simulated result rendering would guard that boundary too.
Recommendation: If practical, have the test host render a completed result state before asserting the original expanded state. This is non-blocking because AC-008 and the device test row already cover completion.

## Blocking Issues

None.

## Decision

**APPROVED** → Implementation.

## State Update

`phase: plan_review`; `status: approved`; `plan_review.result: APPROVED`; `iteration: 8`; `next_action: implementation`.

---

# Plan Review — Iteration 7

Task: feat-1124
Reviewer: Plan Critic Agent
Review Date: 2026-11-24
**Result: APPROVED**

## Summary

Iteration 7 addresses the latest search-option mapping and UI details. `IS_SILT` is specified as a single choice with 0=無, 1=輕度, 2=嚴重; `IS_BROKEN` is a single choice with 0=否, 1=是. Both serialize only at index 0, while other multi-select mappings remain indexed. The plan includes the option model, Retrofit query model, bottom-sheet wiring, existing focused tests, and the form-mapping boundary.

The conditions section now includes both the fields and Clear/Search row; section affordances use circular plus/minus icons. UI acceptance covers 16sp labels, equal Clear/Search outer dimensions, 40dp square white text fields, centered result labels, matching 16sp status/action text, and a 36dp outlined action button with 0.5dp corner radius.

The 40dp field height is explicitly recorded as a reversible implementation assumption because the user described the current fields as too tall without specifying an exact dimension. Device validation is included, and the plan notes preserving a 48dp touch target if needed.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirements understood | PASS | Latest search-only mappings supersede earlier option values; production form mappings remain out of scope. |
| Acceptance Criteria complete | PASS | AC-001/002/005/008/009 name the updated selection, query, collapse, and geometry behavior. |
| Repository analysis complete | PASS | Current single/multi-choice wiring, query model, section visibility, field sizing, and result-row styling are identified. |
| Architecture impact reasonable | PASS | Changes stay within existing search UI, option/model serialization, and focused test boundaries. |
| Affected files identified | PASS | UI layouts/drawables, search option/model classes, focused tests, and task artifacts are listed. |
| Dependencies identified | PASS | Existing Material Components and view binding are reused; no dependency or backend contract change is planned. |
| Risks evaluated | PASS | 40dp touch sizing, 16sp truncation, API interpretation, and regression scope are documented. |
| Test Plan complete | PASS | Existing JVM assertions cover single index-0 query values and unchanged other multi-select/date behavior; build and device cases are specified. |
| Regression Plan complete | PASS | Other filter indexes, date semantics, result list/map behavior, loading, and production form mappings are protected. |
| Open Questions documented | PASS | No planning decision remains; corrected backend semantics remain an explicit verification gate. |
| Implementation steps actionable | PASS | Steps cover section container, icons, field geometry, option wiring, serialization, and tests. |
| Scope appropriate | PASS | Changes are limited to the feat-1124 search workflow and do not modify production form mappings. |
| Task size appropriate | PASS | The UI and API mapping fixes are a coherent search-filter bugfix. |
| Rollback strategy | PASS | Revert the follow-up fix commit while preserving earlier feature changes and unrelated files. |

## Findings

### Suggestion — Touch target around compact fields

Severity: **Suggestion**
Category: Accessibility / UI validation
Description: The 40dp visible input box is a documented implementation assumption and may reduce the touch target if applied as the entire interactive height.
Recommendation: Keep the visible box at 40dp while ensuring the interactive wrapper can reach 48dp, then verify on a device. The plan already records this mitigation as a risk.

## Blocking Issues

None.

## Decision

**APPROVED** → Implementation.

## State Update

`phase: plan_review`; `status: approved`; `plan_review.result: APPROVED`; `iteration: 7`; `next_action: implementation`.

---

# Plan Review — Iteration 6

Task: feat-1124
Reviewer: Plan Critic Agent
Review Date: 2026-11-24
**Result: APPROVED**

## Review Summary

The iteration-5 blocking finding is resolved. `GutterSearchResult.kt` is in scope, Inspect availability is based on supported state and valid source geometry rather than current overlay presence, and tests cover an offscreen drawable row remaining Inspect-enabled plus temporary line cleanup. AC-005/010, geometry bounding-box behavior, retained API order/count, viewport rendering, layer visibility restoration, and failure cleanup map to plan steps and tests.

## Suggestions

- If device validation is unavailable, record high-volume runtime stability as `NOT VERIFIED`; full response decoding and retention can still exhaust memory before overlay filtering helps.
- Current `git status --short` has only the pre-existing `gradle/libs.versions.toml` modification; no untracked `app/release/` files are present.

## Decision

**APPROVED** → Implementation.

---

# Plan Review — Iteration 5

Task: feat-1124
Reviewer: Plan Critic Agent
Review Date: 2026-11-24
**Result: REQUEST_CHANGES**

## Finding

Severity: **Major**
Category: Acceptance Criteria / implementation plan
Description: AC-010 limits map overlays to visible features, while `GutterSearchResultMapper` currently enables Inspect based on an existing rendered line handle. Offscreen rows would be marked non-inspectable before the planned on-demand Inspect path can run.
Recommendation: Include result mapping and retained feature handling; decide Inspect availability from valid source geometry rather than overlay presence; test that an offscreen drawable row remains enabled and that its temporary line is cleaned up after Inspect.

## Planning Response

Added `GutterSearchResult.kt` and geometry validation to the affected scope. The plan now bases Inspect availability on supported state plus valid geometry, retains the complete response for on-demand line drawing, and includes mapper/controller cleanup tests for an offscreen drawable result. This resolved the blocking finding for iteration 6 re-review.

## Decision

**REQUEST_CHANGES** → Planning. No production code was changed during this review.

---


# Plan Review — Iteration 4

Task: feat-1124
Reviewer: Plan Critic Agent
Review Date: 2026-11-24
**Result: APPROVED**

## Summary

The revised plan addresses all four user corrections. It preserves viewport bounds for unfiltered requests, omits all four bounds whenever applied filters are nonempty, and covers the visual sizing, label placement, and swipe-to-full behavior. Filter-only backend compatibility is explicitly retained as a verification gate.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | PASS | The latest user corrections supersede the earlier bounds-plus-filters decision. |
| Acceptance Criteria complete | PASS | AC-001, AC-002, AC-004, and AC-008 trace the four corrections. |
| Repository analysis complete | PASS | Retrofit query parameters, scope loader, dynamic text fields, button layout, and sheet behavior are identified. |
| Architecture impact reasonable | PASS | Changes reuse the current repository/loader and BottomSheetBehavior. |
| Affected modules identified | PASS | API, scope loader, search sheet/layout, and focused tests are listed. |
| Dependencies identified | PASS | No new dependencies; backend support for filter-only requests remains unverified. |
| Risks evaluated | PASS | Backend bounds requirement and nested-scroll/drag interaction are called out. |
| Test Plan complete | PASS | JVM bounds policy, build, backend trace, and device interaction checks are mapped. |
| Regression Plan complete | PASS | Unfiltered bounds, filtered no-bounds requests, result scrolling, and existing map behavior are included. |
| Open Questions documented | PASS | No product decision remains; server compatibility is a verification gate. |
| Implementation steps actionable | PASS | The plan specifies the active-filter branch, equal button dimensions, labels above fields, and half-expanded sheet. |
| Task size appropriate | PASS | Corrections stay within the feat-1124 search flow. |
| Rollback strategy | PASS | Revert the correction commit; no data migration. |

## Findings

### Suggestion — AC-002 query groups

Severity: **Suggestion**
Category: Acceptance criteria clarity
Description: “Selected indexed filter keys” could be read as excluding the text, date, or single-choice groups.
Planning Response: AC-002 now names text, date, single-choice, and indexed multi-select keys explicitly.
Status: **Resolved**

## Blocking Issues

None.

## Decision

**APPROVED.** Implementation may proceed on `codex/feat/feat-1124` from committed base `6324ea5e`. Backend acceptance of filter-only requests remains a verification gate and is not claimed by this review.

## Next Action

Implementation.

## State Update

`phase: plan_review`; `status: approved`; `plan_review.result: APPROVED`; `iteration: 4`; `next_action: implementation`.

---

# Plan Review — Iteration 3

Task: feat-1124  
Reviewer: Plan Critic Agent  
Review Date: 2026-11-24  
**Result: APPROVED**

## Summary

The iteration-2 AC-005 issue is resolved. A result with an existing drawable line remains Inspect-enabled when the gutter layer is hidden. The plan now specifies temporary focus/highlight, reuse of the existing Polyline-based Inspect and authorization path, and restoration of the user's layer visibility on failure or return. Implementation may begin on the task branch.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | PASS | Approved requirement and source option/style decisions are documented. |
| Acceptance Criteria complete | PASS | AC-001 through AC-008 remain intact, including drawable and nondrawable result behavior. |
| Repository analysis complete | PASS | Existing Polyline handle, visibility, Inspect, and reload paths are identified. |
| Architecture impact reasonable | PASS | Planned changes stay in the scope API, map controllers, fragment, main UI, and focused tests. |
| Affected modules identified | PASS | Production and test scope is named. |
| Dependencies identified | PASS | Source option table, auth, renderer, backend semantics, and device environment are identified. |
| Risks evaluated | PASS | Stale responses, geometry, layer preference, token lifetime, and checkout isolation are addressed. |
| Test Plan complete | PASS | JVM and physical-device cases now include Inspect with a hidden layer, failure/return restoration, and nondrawable rows. |
| Regression Plan complete | PASS | Unfiltered viewport, layer toggle, line Inspect, button modes, and auth expiration are included. |
| Open Questions documented | PASS | Backend filter/date semantics remain explicit verification gates. |
| Implementation steps actionable | PASS | Step 7 gives the lookup, temporary visibility/highlight, Inspect call, and restoration sequence. |
| Task size appropriate | PASS | Scope is one coherent feature. |
| Rollback strategy | PASS | Task commits can be reverted; no migration is planned. |

## Findings

### Finding 4 — Hidden map layer Inspect

Severity: **Major**  
Category: Acceptance Criteria / implementation plan  
Description: Iteration 2 found that a hidden layer incorrectly disabled Inspect for a still-existing drawable line.  
Planning Response: Step 7 now bases availability on line-handle existence, snapshots layer visibility, temporarily shows/highlights/focuses the target, calls the same Polyline-based Inspect path, and restores visibility/highlight on failure or return. Unit, device, and regression cases were added.  
Review: The revised sequence matches AC-005 and preserves the existing group-based edit authorization. `setVisible(false)` retains handles, making the proposed lookup feasible.  
Status: **Resolved**

Iteration-1 Findings 1–3 remain resolved as documented in iteration 2.

## Blocking Issues

None.

## Improvement Suggestions

None.

## Decision

**APPROVED.** Implementation may begin in the isolated task checkout, following the plan's scoped staging procedure.

## Next Action

Implementation.

## State Update

`phase: plan_review`; `status: approved`; `next_action: implementation`.

## Review Notes

Reviewed the task artifacts from the preserved feat-1124 stash and restored only those documents to an isolated worktree on `codex/feat/feat-1124`. The unrelated main checkout and stash were left untouched. This review checked plan readiness only; no build, backend integration, physical-device test, or production-code change was performed. Those validations remain required in later phases.

---

# Historical Plan Review — Iteration 2


Task: feat-1124  
Reviewer: Plan Critic Agent  
Review Date: 2026-11-24  
**Result: REQUEST_CHANGES**

The three iteration-1 findings are resolved. One new AC-005 mismatch remains: step 7 disables Inspect for an existing drawable line whenever its map layer is hidden. Planning can resolve this without a new product decision.

## Iteration 2 Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | PASS | Original Markdown, reference images, approved requirement, and later decisions reviewed. |
| Acceptance Criteria complete | PASS | AC-001–008 cover the feature; plan must match AC-005. |
| Repository analysis complete | PASS | Polyline-based Inspect and nondrawable cases identified. |
| Architecture impact reasonable | PASS | API, coordinator, renderer, map fragment, and button owners match current code. |
| Affected modules identified | PASS | Production and test scope identified. |
| Dependencies identified | PASS | `filter-options.md` and backend integration gate identified. |
| Risks evaluated | PASS | Stale loads, geometry, token lifetime, and dirty checkout covered. |
| Test Plan complete | FAIL | No AC-005 case for result Inspect after the map layer is hidden. |
| Regression Plan complete | PASS | Nearby viewport, layer, line Inspect, button, and auth behavior covered. |
| Open Questions documented | PASS | No product question required for the current plan revision. |
| Implementation steps actionable | FAIL | Step 7 introduces a hidden-layer restriction outside the approved nondrawable exception. |
| Task size appropriate | PASS | One coherent map-search feature. |
| Rollback strategy | PASS | Revert task commits; no migration. |

## Iteration 2 Findings

1. **Resolved — Major, requirement source.** `filter-options.md` now records 13 district codes, 34 urban-planning codes, other options, and style decisions. I read the original `ty_feat_1124.md` and both reference images at the recorded Desktop path; the transcribed codes, labels, order, and status colors match, subject to documented later user corrections.
2. **Resolved — Major, nondrawable result.** The approved requirement and step 7 now retain/count identifiable nondrawable rows, disable Inspect with an explanation, and route drawable rows through the existing Polyline-based authorization path. JVM and device cases cover the exception.
3. **Resolved — Minor, checkout isolation.** Step 1 names revision `160da761`, preserves unrelated Gradle and `app/release/` changes, and specifies path-specific staging and staged-diff review. HEAD matches the named revision.
4. **Open — Major, AC-005 implementation.** AC-005 says a row with a drawable line can Inspect, focus/highlight, and launch the existing flow. Step 7 exposes Inspect only while the map layer is visible. `ScopeGutterPolylineController.setVisible(false)` retains the line handle but makes it invisible; this is not the approved nondrawable-row exception. Revise step 7 and add a focused test so Inspect still meets AC-005 for an existing drawable line when the layer is hidden, preserving the user's layer visibility choice on return. Specify the focus/highlight sequence and reuse of the Polyline-based permission path. A plan to disable Inspect instead requires an explicit requirement decision.

Planning Response (after iteration 2): Agreed. Step 7 now uses line-handle existence, independent of map-layer visibility, as the Inspect availability criterion. It snapshots layer visibility, temporarily shows/highlights and focuses the selected line, then sends that same Polyline through the existing permission-aware Inspect flow. On failure or return it removes transient highlight and restores the user's prior layer visibility. Added focused JVM and physical-device hidden-layer cases and a regression check. Ready for iteration 3 re-review; the reviewer decision above remains the iteration-2 record.

## Iteration 2 Blocking Issues

- Resolve the hidden-layer Inspect mismatch with AC-005 in step 7 and its validation plan.

## Iteration 2 Improvement Suggestions

None.

## Iteration 2 Decision and Next Action

**REQUEST_CHANGES** → Planning. Revise the plan and resubmit for iteration 3 before implementation.

State at iteration 2: `phase: plan_review`; `status: changes_requested`; `next_action: planning`.

This was a document/source review only. No build, device test, or production-code change was performed. Backend filter and date semantics remain integration verification gates.

---

# Historical Plan Review — Iteration 1

Task: feat-1124  
Reviewer: Plan Critic Agent  
Review Iteration: 1  
Review Date: 2026-11-24

## Summary

**Review Result: BLOCKED.** The plan covers the main query, UI, lifecycle, and validation flow, but the authoritative option table and image references are unavailable to this reviewer. The plan also needs a defined path for result rows that cannot be rendered as a map line.

## Review Checklist

| Item | Result | Notes |
|---|---|---|
| Requirement understood | FAIL | Referenced source Markdown and images are absent from the repository and visible task inputs. |
| Acceptance Criteria complete | FAIL | AC-001/002 depend on exact town and urban-planning options not recorded in task artifacts; AC-005 has an unresolved geometry case. |
| Repository analysis complete | FAIL | The existing Inspect flow requires a rendered `Polyline`; no feasible path is specified for a retained row without drawable geometry or state. |
| Architecture impact reasonable | PASS | Scope API, coordinator, renderer, map fragment, and main button controller are the relevant owners. |
| Affected modules identified | PASS | Primary affected files and tests are identified. |
| Dependencies identified | FAIL | The authoritative option table and style references are named but not available or copied into a reviewable artifact. |
| Risks evaluated | PASS | Backend semantics, stale loads, geometry, token lifetime, and dirty worktree are identified. |
| Test Plan complete | FAIL | Tests do not define expected Inspect behavior for identifiable but undrawable rows. |
| Regression Plan complete | PASS | Nearby map, layer, inspect, button, and auth behavior is covered. |
| Open Questions documented | FAIL | The missing source and geometry behavior need explicit resolution. |
| Implementation steps actionable | FAIL | Steps 2 and 7 rely on unavailable options or an undefined Inspect path. |
| Task size appropriate | PASS | One coherent map-search feature with focused validation. |
| Rollback strategy | PASS | Reverting task commits is reasonable; no migration is planned. |

## Findings

### Finding 1

Severity: **Major**  
Category: Requirement source / dependency  
Description: `requirement.md` requires exact `town_code` and `urban_planning_code` labels and codes from `ty_feat_1124.md`, and uses supplied images for styling. Those inputs are not under `docs/tasks/feat-1124/`, elsewhere in this repository, or in the visible conversation for this review. The task artifacts do not reproduce the option tables. Exact AC-001/002 behavior therefore cannot be checked or implemented from the reviewable material.  
Recommendation: Supply the original Markdown and reference images, or add their complete approved option tables and relevant style decisions to a task artifact with provenance. Recheck AC-001/002 mapping against that source.  
Planning Response: Added `filter-options.md` with provenance, all 13 district codes, all 34 urban planning codes, remaining option mappings and source-specified status chip colors. Updated requirement and plan to cite it. Source images remain at the user-provided Desktop paths and are style references, with reviewable style decisions transcribed. Ready for reviewer recheck.  
Status: **Addressed; pending re-review**

### Finding 2

Severity: **Major**  
Category: Result and Inspect behavior  
Description: The requirement retains every feature with `SPI_NUM` as a result row, including rows with missing state, while `ScopeGutterPolylineController.drawFeatures()` skips missing geometry, invalid coordinates, and unknown state. `InspectFlowCoordinator.prepareStart()` accepts only a rendered `Polyline`. Step 7 does not explain how Inspect will focus/highlight and launch for such a retained row; the existing path cannot do so.  
Recommendation: Resolve the expected behavior for an identifiable row without a drawable line, without weakening AC-005. Then specify the result-to-line identity strategy, authorization behavior, map-layer visibility behavior, and focused tests in the plan. If the required focus/highlight cannot be achieved with the available response, obtain the smallest product decision before implementation.  
Planning Response: User decided to retain and count identifiable nondrawable rows, disable Inspect and show a reason. AC-005/008 and steps/tests now distinguish a rendered-line identity from SPI_NUM-only rows. Drawable rows reuse the current Polyline-based Inspect path, including its group edit authorization. The earlier sentence treating a hidden layer as unavailable was corrected after iteration 2; a hidden but existing line remains Inspect-enabled.  
Status: **Addressed; pending re-review**

### Finding 3

Severity: **Minor**  
Category: Implementation isolation  
Description: The plan calls the current branch “isolated,” but this checkout already contains unrelated `gradle/libs.versions.toml` changes and untracked `app/release/`. The plan identifies the risk but does not state how implementation and commit scope will be kept separate.  
Recommendation: State the concrete checkout/commit procedure that preserves both unrelated changes and stages only approved task files.  
Planning Response: Plan step 1 now specifies the exact `developer` base revision, preserving both unrelated changes, path-specific staging and checking the staged diff before committing. Ready for reviewer recheck.  
Status: **Addressed; pending re-review**

## Blocking Issues

- Recover the authoritative town and urban-planning option table and style references so AC-001/002 can be reviewed.
- Resolve the AC-005 behavior for a result with `SPI_NUM` but no drawable map line, and update the Inspect implementation/test plan.

## Improvement Suggestions

- Make the dirty-worktree isolation and selective staging procedure explicit.

## Decision

**BLOCKED.** The missing authoritative source and unresolved Inspect behavior require source recovery or a product decision before implementation can safely begin.

## Next Action

Requirement clarification, followed by Planning revision and another Plan Review.

## State Update

`phase: plan_review`; `status: blocked`; `next_action: requirement_clarification`.

## Review Notes

Reviewed `AGENTS.md`, the Plan Critic and Planning rules, canonical templates, all current feat-1124 task artifacts, scope API/repository/loader/coordinator, renderer, Inspect flow, map entry, button controller, architecture, and nearby tests. This is a document and source review only; no build, device test, or production-code change was performed.
