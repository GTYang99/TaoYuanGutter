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
