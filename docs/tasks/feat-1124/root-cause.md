# Root Cause — Main-map filter crash

Date: 2026-11-25

## Issue

- Issue: `ISS-1124-06`
- Category: `implementation_regression`
- Priority: P1
- Failed acceptance criterion: AC-001 (opening the online map filter must display the search sheet).

## Evidence

The user supplied this AndroidRuntime trace:

```text
FATAL EXCEPTION: main
java.lang.ClassCastException: android.view.ViewGroup$LayoutParams cannot be cast to android.widget.LinearLayout$LayoutParams
    at com.google.android.material.textfield.TextInputLayout.updateInputLayoutMargins(TextInputLayout.java:1647)
    at com.google.android.material.textfield.TextInputLayout.addView(TextInputLayout.java:751)
    at android.view.ViewGroup.addView(ViewGroup.java:5090)
    at com.example.taoyuangutter.map.GutterSearchBottomSheet.addTextField(GutterSearchBottomSheet.kt:225)
    at com.example.taoyuangutter.map.GutterSearchBottomSheet.buildConditionFields(GutterSearchBottomSheet.kt:150)
    at com.example.taoyuangutter.map.GutterSearchBottomSheet.onViewCreated(GutterSearchBottomSheet.kt:90)
```

The production call at `GutterSearchBottomSheet.kt:225` adds a `TextInputEditText` to `TextInputLayout` using `ViewGroup.LayoutParams`. Material's `TextInputLayout.addView()` updates its input margins by casting the child's parameters to `LinearLayout.LayoutParams`. The supplied base type causes the observed `ClassCastException` while the sheet builds its condition fields, before the panel can be used.

## Impact and Risk

The online map filter sheet cannot open on this path. The minimum correction is local to the child view's layout-parameter type. It does not change search behavior, API requests, or persisted data. The main regression risk is an incorrect child height/width after changing the parameter subclass; the existing `MATCH_PARENT` dimensions can be retained.

## Classification

Confirmed implementation regression. ADB remains unavailable here, so the report's runtime stack is the only device evidence; the source line and exception type align exactly.

## Issue ISS-1124-08 — Search-sheet instrumentation fixture cannot launch

Date: 2026-11-26

### Evidence and Acceptance Criteria

- Issue: `ISS-1124-08`, a P2 instrumentation test-fixture regression.
- Verification Iteration 11 ran the focused `GutterSearchBottomSheetCrashUiTest` on `emulator-5554` (Android 16 / API 36). The test runner stopped in `MainShellActivity.onCreate()` before opening the search sheet and reported: `TestSearchSheetHostFragment must be a public static class`.
- The fixture is declared `private class TestSearchSheetHostFragment` at the end of `app/src/androidTest/java/com/example/taoyuangutter/map/GutterSearchBottomSheetCrashUiTest.kt`.
- AC-001 and AC-008 are the criteria whose planned focused cases need this host. Neither product behavior was exercised by this failed run, so they remain NOT VERIFIED rather than failed.

### Root Cause

The test host Fragment is a private nested Kotlin class. Kotlin nested classes are static by default, but this fixture is not public. AndroidX FragmentManager requires a Fragment class to be public and static so it can instantiate the host through its Fragment lifecycle/reflection path. It rejects the private fixture while the activity installs its test fragment, before `GutterSearchBottomSheet` is created. The failure is in test setup; it does not demonstrate a production search-sheet defect.

### Impact and Regression Risk

The fixture prevents all cases in this instrumentation class from running, leaving the sheet-open regression case for AC-001 and height-preservation/reopen cases for AC-008 without runtime evidence. The production implementation and public app behavior are unaffected by correcting the fixture's visibility. Regression risk is limited to the instrumentation class: keep the class nested without `inner`, and retain its public no-argument constructor so it remains a public static Fragment class.
