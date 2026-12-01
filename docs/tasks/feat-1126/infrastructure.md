# Infrastructure Evidence — feat-1126

Date: 2026-12-01

## Latest Outcome — Target Access Resolved

- The user explicitly directed Taipei testing. On fixed revision `2a510a20886b01916592d27630a2eae958b2d4b2`, production UI and read-only `scopeSearch` GET cases were exercised against `taipei.srgeo.com.tw`; redacted request summaries and outcomes are in [Taipei UI/API evidence](evidence/reverification-20261201-2a510a20/taipei-production-ui-api.json).
- Success cases returned HTTP 200. A single Clear failure was induced by temporarily disabling emulator Wi-Fi; both controls retained all 13 districts and the displayed count stayed 10221. Wi-Fi was restored and confirmed enabled.
- No credentials, authorization headers, response bodies, or coordinates were recorded. No application or test source changed.
- Environment issue ISS-1126-010 is resolved. Verification resumed; AC-001, AC-003, AC-005, and AC-007 remain NOT VERIFIED for evidence coverage, not because the Taipei target is unavailable.
- Current state: `phase: verification`, `status: verification_not_verified`, `next_action: verification`.

## Initial Blocker Snapshot (historical)

- Fixed code revision: `2a510a20886b01916592d27630a2eae958b2d4b2`.
- Emulator `emulator-5554` is available (Android 16 / API 36). On this revision, 26 focused JVM tests pass; 27 focused Android instrumentation executions pass across the prior integration round and this re-verification. The current local build/test environment is not the blocker.
- Hosted Android CI #38 passes on source-identical commit `ad316d15545dda0fea87e0fb0f29ffcadfcd29e9`; its workflow does not run feat-1126-specific test suites.

## Backend Access

- The approved plan requires accessible backend integration and a redacted request capture for production scopeSearch query assertions and controlled success/failure behavior.
- The related [feat-1124 infrastructure record](../feat-1124/infrastructure.md) reports no authenticated test account, local Postman collection, or redacted scopeSearch request/response trace. Postman CLI collection listing failed at Keychain access (`SecItemCopyMatching failed -50`); no credential was read and no backend request was sent.
- The user reported the emulator session ready. The foreground app was `MainShellActivity`; the retained, filtered OkHttp log contained two `scopeSearch` requests to `taipei.srgeo.com.tw` with HTTP 200 and unfiltered viewport bounds. Those lines could not be correlated to the current process/session (a subsequent timestamped snapshot had no retained `scopeSearch` lines), so this does **not** prove the current session's target. The repository maps `TAIPEI` to `taipei.srgeo.com.tw` and `DEMO` to `demo.srgeo.com.tw`.
- After the user reported login complete, the latest retained log entries from the active app process showed unfiltered viewport requests to `taipei.srgeo.com.tw` (HTTP 200). No town filters were submitted. The app target was therefore not confirmed as non-production; further test requests were halted.
- To avoid logout/network calls, LoginActivity was opened directly and its API environment selector changed from `API：台北` to `API：DEMO`. No request was issued by this UI change. The LoginActivity is currently foreground and must receive matching DEMO credentials before testing. Since the app target is process-local and a prior token may remain saved, do not leave this login screen or reuse the Taipei session before DEMO login succeeds.

## Affected Evidence

- AC-001: combined production cross-sheet synchronization and no-request behavior.
- AC-002 / AC-004 / AC-007: authenticated Search request parameters, bounds behavior, and production zero-district behavior.
- AC-005: search-draft state and both production sheets across recreation/process stop (overlay district/layer preferences alone passed).
- AC-006: actual Clear bounded reload and retained map/list/count on controlled failure.
- AC-008: complete combined feature regression.

## Initial Remediation and Routing (superseded above)

- Required environment: finish signing into the selected `DEMO` backend with a matching non-production test account, and provide a controllable success/failure response path; alternatively provide equivalent redacted request/response traces and device evidence. Do not provide passwords, bearer tokens, or authorization headers.
- Once available, resume Verification on the same fixed code revision and run only the affected focused acceptance cases; update the verification matrix without weakening any criterion.
- No application or test source was changed during this Infrastructure work.
- Current state: `phase: infrastructure`, `status: blocked`, `next_action: infrastructure`.
