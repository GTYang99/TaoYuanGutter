# Investigation — ISS-1126-009

## Result

- The historical timeout's root cause remains `unknown`; its original failed process has no contemporaneous SDK/network diagnostic.
- Follow-up manual testing was reported clean, and the exact map-host case passed on revision `b8f129dc75b4b458a7b36c45ef0a079a383dfb0d` with Wi-Fi/DNS working. The symptom is not reproduced and no longer blocks the current Verification round.
- Continue Verification for the remaining acceptance criteria. No production or test source was changed.

## Evidence reviewed

- On revision `c6ce41ad9989b36d81b3ab37028ab448717f95c6`, the MainActivity instrumented case timed out at `cameraIdle.await(30s)` on the populated LEGACY extent in both the original run and its one permitted retry. It had already moved the camera synchronously to the requested target, but the listener did not count down. The failure is before map-loaded and pixel assertions. See `evidence/verification-20261201-c6ce41ad/map-host-instrumentation.log` and `map-host-single-retry.log`.
- The failing snapshot used the existing local Maps configuration; the key was not recorded, and that run has no contemporaneous authorization or DNS diagnostic. Its scoped 200-line Maps/runtime log query returned no lines.
- The test helper installs the idle listener immediately before `moveCamera`; source review shows no change to `MainActivity`, `MapCameraController`, or this test file between `215e59fe` and `c6ce41ad`. This narrows the source comparison but does not prove correct SDK callback behavior.
- A prior occurrence of this same case in `feat-1118-2` was traced to an unavailable placeholder Maps key: the scoped log contained `INVALID_ARGUMENT` and SDK authorization failure, and the case passed after a valid local key was configured. This is a demonstrated competing environment cause, not proof for this run because the current run used local configuration and has no matching SDK log.
- A later read-only emulator sample reported Wi-Fi on and a connected/validated network, while resolving `maps.google.com` failed with `No address associated with hostname`. This sample was not synchronized with the failed test and cannot establish the network state at failure time.
- A fresh ADB diagnostic attempt during this investigation could not start the local ADB daemon (`Operation not permitted` when binding its socket). No additional device evidence was collected. The exact test is not rerun because its one retry was already used.

## Competing explanations

1. Maps SDK authorization or name-resolution failure prevented renderer callbacks; historically observed for this same test with a placeholder key.
2. Maps renderer/device behavior prevented camera-idle delivery despite the synchronous camera target update.
3. Test listener timing or interaction with MainActivity's camera-idle listener caused the missed event.

The logs and run-time observations do not distinguish these explanations. Do not change production code, weaken the timeout, or call this an environment issue on the present evidence.

## Evidence needed to identify the historical cause

- For the failed process, Maps SDK authorization/error lines and DNS/network state captured during the run, with credentials redacted; and
- Either evidence that callback delivery succeeds with a verified authorized configuration and working DNS, or a controlled reproduction showing the callback remains absent under those conditions.

The historical cause cannot be established without these contemporaneous diagnostics. The focused case now passes; collect this evidence only if the timeout recurs or causal classification becomes necessary.

## Routing

- Issue `ISS-1126-009` retains an unknown historical cause; the current rendering case passes and task routing returns to `verification`.
- Verification stays `NOT VERIFIED` for rendering-dependent AC-003/AC-008.
- The existing JVM evidence at revision `5cc03f932bebdc011d78a75a3640333a957f4c7f` passed 8/8 tests, but JVM tests do not exercise Google Maps renderer camera callbacks and cannot classify this failure.
