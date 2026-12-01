# Issue Log

## ISS-1126-010

- Category: environment
- Verification category: environment
- Priority: P1
- Status: resolved
- Phase: verification
- Title: Authenticated scopeSearch access and response evidence were unavailable.
- Acceptance criteria: AC-001, AC-002, AC-004, AC-005, AC-006, AC-007, AC-008.
- Fixed code revision: `2a510a20886b01916592d27630a2eae958b2d4b2`.
- Evidence: The user explicitly directed `使用 taipei 測試`. On the fixed revision, redacted Taipei scopeSearch requests returned HTTP 200 for full, partial, zero-district, filter-only, and Clear success cases. One Clear failure was induced by temporarily disabling emulator Wi-Fi; the UI retained all 13 selections and the existing result count. No token, header, response body, or coordinates were retained. See `evidence/reverification-20261201-2a510a20/taipei-production-ui-api.json`.
- Impact: This infrastructure access blocker no longer prevents the focused request and Clear checks. AC-001, AC-003, AC-005, and AC-007 still lack complete acceptance evidence; this issue resolution does not convert them to PASS.
- Resolution: Taipei target access and successful/error request evidence were obtained under the user's direction. Wi-Fi was restored and the task returned to Verification.
- Next action: verification; complete the remaining acceptance evidence on the same fixed code revision.

## ISS-1126-008

- Category: implementation_regression
- Verification category: implementation
- Priority: P2
- Status: closed
- Phase: verification
- Title: Unconfirmed district-dialog dismissal overwrites the visible draft with a stale opening selection.
- Acceptance criteria: AC-001; approved plan step 5 requires a later external selection revision to win over dialog dismissal.
- Revision: `c6ce41ad9989b36d81b3ab37028ab448717f95c6`.
- Evidence type: deterministic source/control-flow review; no new runtime reproduction is claimed.
- Preconditions: Open the district dialog with set A; make an ordinary live row edit (revision r1); accept a later external district update B through the host (revision r2); dismiss the old dialog with Cancel/Back/outside without Confirm or an all-toggle.
- Expected: Host selection and the search sheet's displayed selection both remain B.
- Actual source path: `MapWorkspaceFragment.restoreDistrictNames()` at lines 780-781 correctly rejects rollback when r1 does not equal r2. However, `GutterSearchBottomSheet.kt:419-422` unconditionally copies `openingDistricts` into its own draft and rebuilds its visible choice fields. The canonical layer/persisted state remains B, while the sheet summary and its next district dialog use A.
- Impact: The two controls display different district selections after a stale dialog closes. The new external selection remains canonical; no claim is made that this dismissal changes submitted API parameters.
- Coverage gap: The focused UI fixture at `GutterSearchBottomSheetCrashUiTest.kt:318` ignores `expectedRevision`, so its ordinary Cancel case cannot verify rejection of stale rollback or the final rendered selection after rejection.
- Evidence: `evidence/verification-20261201-c6ce41ad/review-evidence.md`, source trace and committed line references.
- Resolution: After guarded host rollback, the sheet now re-reads `currentDistrictNames()` and updates its local town-code selection from that canonical state. Fix revision `50e78f1b65e034abf94b453fab1e12858e6abe80`.
- Independent Verification — 2026-12-01 on `5cc03f932bebdc011d78a75a3640333a957f4c7f`: the revision-aware stale-dismissal emulator case passed 1/1 and asserted canonical state, visible summary, and the next dialog's checked count. ISS-1126-008 is closed at this scope; full AC-001 remains NOT VERIFIED pending combined cross-sheet coverage.
- Root cause: host rejects stale rollback correctly, but the dismiss callback unconditionally restores the old opening district snapshot into its local draft and rebuilds fields. This leaves sheet state A while host/layer state remains newer B.
- Minimum fix: after the guarded restore call, re-read `currentDistrictNames()` and set local `townCodes` from the host's current selection before rebuilding. Add a revision-aware fixture and stale-dismissal regression test; preserve ordinary rollback when no newer update exists.
- Next action: investigation.

## ISS-1126-009

- Category: unknown
- Verification category: unknown
- Priority: P2
- Status: closed
- Phase: verification
- Title: MainActivity map-host test cannot observe camera-idle at the LEGACY populated extent.
- Affected evidence: AC-003 and AC-008 map rendering/regression; not yet evidence of a product requirement contradiction.
- Revision: `c6ce41ad9989b36d81b3ab37028ab448717f95c6`; emulator `emulator-5554`, Medium_Phone, Android 16 / API 36.
- Procedure: Run `OfflinePolygonMapHostInstrumentedTest#mainActivityOfflineMapShowsAndTogglesBothGeoPackageLayers`, then retry that failed case once on the same APKs/device.
- Expected: Camera-idle latch completes before the existing 30-second deadline, followed by the test's map-loaded/color snapshot assertions.
- Actual: Both attempts fail with `AssertionError: LEGACY camera should settle on the populated extent`, helper line 596 / test line 111. First four-case run: 3 PASS, 1 FAIL (`54.472s`); isolated retry: 0 PASS, 1 FAIL (`37.376s`).
- Evidence: Original and retry instrumentation logs in `evidence/verification-20261201-c6ce41ad/`. The failure precedes snapshot capture, so no current failing map snapshot was generated. A scoped query of the last 200 logcat lines limited to Maps/runtime/test tags yielded no lines; this cannot establish whether earlier errors existed.
- Classification: unknown. The latch failure alone does not distinguish production camera behavior, test listener coordination, or environment. Do not route it automatically to an implementation patch or lower the existing timeout/visual assertion.
- Original-round resolution: Pending Investigation; no third attempt, broader device exploration, or test-source modification was performed at that time.
- Evidence review: camera-idle wait timed out twice before map-loaded/color assertions; current logs do not distinguish product, listener coordination, or emulator cause. No root cause can be claimed yet.
- Investigation (2026-12-01): remains `unknown`. The failed run used existing local Maps configuration but lacks contemporaneous SDK authorization/DNS logs. A later emulator sample could not resolve `maps.google.com`, but was not synchronized with the test. A prior identical failure with a placeholder key is a competing hypothesis only. Fresh ADB diagnostics were unavailable because the local daemon could not bind its socket (`Operation not permitted`); the one test retry is already exhausted. Exact evidence blocker and hypotheses: `investigation.md`.
- Follow-up re-verification (2026-12-01): user reports the manual map check had no errors. On fixed revision `b8f129dc75b4b458a7b36c45ef0a079a383dfb0d`, the exact MainActivity map-host case passed 1/1, including camera-idle, map-loaded, and both polygon snapshot color assertions. Emulator Wi-Fi/default network were validated and `maps.google.com` resolved; scoped logs had no Maps authorization/DNS errors. The timeout is not reproduced; the cause of the original two failures remains unknown. Details: `verification.md` and `evidence/reverification-20261201-b8f129dc/`.
- Resolution: close ISS-1126-009 as no longer blocking the current verification after a successful repeat; retain `unknown` for the historical cause. No code change.
- Next action: verification.

## ISS-1126-007

- Category: implementation_regression
- Verification category: implementation
- Priority: P2
- Status: verified
- Phase: verification
- Title: Clear does not rebind the final cleared draft and canonical districts.
- Acceptance criteria: AC-006.
- Revision: `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb`.
- Initial evidence: deterministic source/control-flow review on `89b2ef08e577867bb859dc0cfb8a49bbf1e6bdbb`; no emulator reproduction in that Verification round.
- Reproduction A: Open the search sheet while all 13 districts are selected, press Clear, and complete the bounded reload successfully. Open the district dialog without closing/reopening the sheet.
- Expected A: All 13 rows remain selected and both controls show that same selection.
- Actual source path A: `GutterSearchBottomSheet.kt:84-87` replaces its draft with EMPTY and builds the choice field with zero town codes. `MapWorkspaceFragment.kt:763-776` skips the rebind when the canonical selection is already all districts. `onClearRequested` clears the host draft and starts the query without rendering that final draft. Successful result/loading callbacks update results only, so the district summary remains 不限 and the reopened district dialog starts unchecked while the layer state remains all-selected.
- Reproduction B: Select a subset of districts, enter SPI_NUM, press Clear, and complete the reload successfully.
- Expected B: All districts selected and SPI_NUM/other criteria visibly cleared.
- Actual source path B: The district change rebinds `draftSearchFilters` before `onClearRequested` resets it to EMPTY. This restores the previous SPI_NUM into the sheet, and the later EMPTY assignment has no rebind. A following Search publishes the old visible value again.
- Source references: `GutterSearchBottomSheet.kt:84-87,143-149,171-173,306-314,364-370`; `MapWorkspaceFragment.kt:759-776,803-806,914-925,2404-2407,2439-2452`.
- Impact: Clear can leave the visible search criteria inconsistent with canonical selection and the unfiltered query; a subsequent Search can reapply a criterion the user cleared.
- Coverage gap at failure: The focused UI test host implemented `onClearRequested()` as a no-op; the 31 selected JVM tests did not exercise the sheet/host Clear rebind.
- Resolution: After the host Clear callback returns, the sheet reads the final `currentDraftFilters()` snapshot and renders it without publishing a draft or issuing another request. Fix commit `1f5b1d9f8b9d8e978654ea53654da435296e49bf`; focused Clear cases and the full UI class passed in Developer Validation on Android 16. The subsequent independent result is recorded below.
- Independent Verification — 2026-12-01: Source review and an independent run on `c6ce41ad` confirm the post-callback rebind and both original already-all/partial Clear UI cases. The complete focused search-sheet class passes 8/8. This verifies the reported sheet-state defect; the host is still a fixture, so full AC-006 (actual bounded reload and failed-reload map/list/count retention) remains NOT VERIFIED.
- Debug finding: The Clear listener empties the sheet-local draft and rebuilds controls before calling the host. The host's final `draftSearchFilters = EMPTY` is not followed by a render. Rendering currently occurs only as a side effect of a changed district set, and occurs before that final assignment. If all districts were already selected, no rebind happens; from a partial selection, the intermediate render can contain stale non-district fields. Source review identified this ordering defect; the follow-up emulator UI cases now exercise both states through the production sheet and a host fixture.
- Minimum fix: after the host callback sets canonical districts to all 13 and the final host draft to EMPTY, have the sheet read `currentDraftFilters()` and render that final draft through its non-publishing path. Keep the existing single bounded unfiltered reload. Add already-all and partial selection coverage.
- Next action: verification.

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
