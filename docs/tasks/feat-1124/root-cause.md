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
