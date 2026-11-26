# Infrastructure Evidence — feat-1124

Date: 2026-11-25

## Originating Check

- Task revision: `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997`.
- Blocked checks: ADB device discovery and focused filter-sheet instrumentation; backend request/response evidence; CI evidence.
- No production source or test files were changed during Infrastructure.

## ADB and Emulator

| Check | Command | Result | Evidence |
|---|---|---|---|
| Sandboxed ADB discovery | `adb devices -l` | BLOCKED in sandbox | ADB could not install its local smartsocket listener: `Operation not permitted`. |
| Elevated ADB discovery | `adb devices -l` | PASS | Device `emulator-5554`, model `sdk_gphone16k_arm64`, Android 16 / API 36 was discovered. |
| Focused instrumentation | `:app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest --offline --no-daemon --console=plain` | FAIL in test fixture | App and test APKs compiled and installed. The first case, `openingSheetBuildsConditionTextFields`, aborts before opening the search sheet because the nested `TestSearchSheetHostFragment` is declared `private`; FragmentManager requires a public static fragment class. The other two cases did not execute. See `ISS-1124-08`. |

The test used a clean snapshot of the exact task revision at `/private/tmp/feat1124-verify.DMHd38`, committed AGP `9.5.1`, and an ignored placeholder Maps key. The pre-existing AGP `9.5.2` edit in the developer worktree was not included or changed. ADB works when the test command runs with approved elevated execution; the default sandbox still blocks its local listener.

The instrumentation failure is classified as a repository test-fixture implementation defect, not an emulator or ADB failure. It provides no runtime evidence about the product sheet behavior. The minimal report and bounded logcat are in `/private/tmp/feat1124-verify.DMHd38/app/build/reports/androidTests/connected/debug/com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest.html` and `/private/tmp/feat1124-verify.DMHd38/app/build/outputs/androidTest-results/connected/debug/Medium_Phone(AVD) - 16/logcat-com.example.taoyuangutter.map.GutterSearchBottomSheetCrashUiTest-openingSheetBuildsConditionTextFields.txt`.

## CI

- Read-only GitHub PR search for `GTYang99/TaoYuanGutter` and `head:GTYang99:codex/feat/feat-1124` returned no pull request.
- GitHub workflow-run lookup for `bc6ccaad6e65e722bb7f7cac57c8eed09e3e1997` returned `workflow_runs: []`; combined commit status returned `statuses: []`.
- CI remains NOT VERIFIED. No PR or check run was created or modified.

## Backend Evidence

- No redacted `scopeSearch` request/response trace or test account is present in the task artifacts.
- Postman CLI 1.73.0 is installed, but there is no local Postman collection in the repository; `postman collection list` failed while accessing Keychain (`SecItemCopyMatching failed -50`). No backend request was sent and no credential was read.
- Corrected filter-code semantics and filter-only request acceptance remain NOT VERIFIED pending an authenticated test environment and redacted response evidence.

## Routing

- ADB discovery was remediated for verification by running the command in the approved elevated execution scope.
- The rerun uncovered `ISS-1124-08`, an implementation defect in the instrumentation fixture. Return to Verification and route the failed test harness to Debug before changing test code. Backend integration and CI evidence remain outstanding.

## Verification Follow-up — 2026-11-26

- Sandboxed ADB remains unable to bind its smartsocket. Elevated discovery found the physical Xperia `XQ-AU52` and no running emulator. A connected-Gradle test attempt selected that physical device; it was interrupted immediately after device selection and produced no test result. The command may have begun APK installation. No further ADB commands were sent to the Xperia.
- Started the existing `Medium_Phone` AVD without snapshot load/save, waited for boot, and ran the three focused instrumentation cases using explicit serial `emulator-5554`. All three passed (`OK (3 tests)`) on Android 16 / API 36. The physical-device visual test scope remains unverified.
- The focused JVM set also passed 24/24 on clean revision `e52be14a04b086118a5aa6d30ae61b9a213ed2ae`.
- GitHub checks for this revision still returned no PR, workflow run, or combined commit status. Backend evidence remains unavailable; no request was sent because no authenticated test account or redacted trace/collection was present.
- `ISS-1124-08` is independently verified by the successful AVD run. The task remains in Verification with `next_action: infrastructure` for incomplete physical-device visual, backend, and CI evidence.
