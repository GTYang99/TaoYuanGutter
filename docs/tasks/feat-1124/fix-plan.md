# Fix Plan — Main-map filter crash

Date: 2026-11-25

## Issue and Acceptance Criteria

- Issue: `ISS-1124-06`
- Failed AC: AC-001, specifically opening the filter sheet and building its text fields.

## Minimum Change

In `GutterSearchBottomSheet.addTextField()`, replace the generic `ViewGroup.LayoutParams` passed to `TextInputLayout.addView()` with `LinearLayout.LayoutParams`, preserving `MATCH_PARENT` width and height. `TextInputLayout` is a `LinearLayout` subclass and its implementation requires this parameter type.

No other UI, query, result, or login changes are in scope. Add a focused instrumentation regression test that opens `GutterSearchBottomSheet` under a minimal host fragment; the test must reach `onViewCreated()` and build the condition fields so it would fail on the reported cast.

## Validation

- Run `:app:assembleDebug` to compile the changed Android source and resources.
- Compile the focused Android instrumentation test with `:app:compileDebugAndroidTestKotlin`.
- Review the diff and verify the child dimensions and parameter subclass.
- Run the focused instrumentation test and reopen the filter sheet on an Android device to check for the reported exception. These runtime checks are `NOT VERIFIED` if ADB/device access remains unavailable.
- Do not claim independent Verification PASS until the corrected change is committed and retested against that fixed revision.

## Issue ISS-1124-08 — Instrumentation fixture visibility

### Acceptance Criteria Mapping

- AC-001: the focused case must instantiate its host and reach search-sheet field construction. Iteration 11 stopped before the sheet opened; AC-001 remains NOT VERIFIED.
- AC-008: the two focused cases must exercise search-height preservation and reopening behavior. They did not execute; AC-008 remains NOT VERIFIED.

### Minimum Change

In `GutterSearchBottomSheetCrashUiTest.kt`, remove `private` from the nested `TestSearchSheetHostFragment` declaration. Keep it a nested class without `inner` so Kotlin emits a public static Fragment class, and retain its implicit public no-argument constructor. No production source or product behavior changes are in scope.

### Validation

- Compile the Android instrumentation test and Debug app.
- Run the complete focused `GutterSearchBottomSheetCrashUiTest` class on the available emulator, covering sheet field construction and both AC-008 height cases.
- Record the exact command, device, result, and any limitation in `execution-report.md`; do not promote unrelated backend, CI, or remaining device criteria from NOT VERIFIED.
