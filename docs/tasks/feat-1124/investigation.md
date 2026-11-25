# Investigation — Main-map filter crash

Date: 2026-11-25

## Initial Report

- User reported that tapping the main-map filter button closed the app before the search sheet became usable.
- The initial report did not include a crash trace, device details, or installed revision.
- Source tracing found the click in `MapWorkspaceFragment.setupButtons()` opens `GutterSearchBottomSheet` through the child FragmentManager.

## Follow-up Evidence and Classification

The user later supplied the AndroidRuntime stack trace. It identifies a `ClassCastException` in `TextInputLayout.updateInputLayoutMargins()` while `GutterSearchBottomSheet.addTextField()` adds a child using generic `ViewGroup.LayoutParams`. This confirmed an `implementation_regression`, so the issue moved from Investigation to Debug. See `root-cause.md` and issue `ISS-1124-06`.

ADB remains unable to start its server (`could not install *smartsocket* listener: Operation not permitted`), so the sheet cannot be rerun on a device from this environment.
