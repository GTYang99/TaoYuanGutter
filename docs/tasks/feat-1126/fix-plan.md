# Fix Plan — Search Sheet Selection and Expansion

## Scope

- Resolve ISS-1126-004, ISS-1126-005, and ISS-1126-006 only.
- Preserve immediate district synchronization, ordinary search-field behavior, applied result state, and result rendering.

## Steps

1. Treat the explicit district deselect-all action as a committed selection event. Track that action separately from the dialog's generic Confirm state so a later Back/outside close does not restore all districts. Keep rollback for ordinary unconfirmed row edits as required by current behavior.
2. Make the two section header handlers mutually exclusive: opening conditions closes results; opening results closes conditions. Closing the currently open section remains allowed, so both can be collapsed.
3. Always set the search bottom sheet to `STATE_EXPANDED` in `onStart()`, regardless of applied-search state. Keep result content's own accordion state behavior intact.
4. Add focused regression coverage for deselect-all followed by Confirm, Back and outside dismissal; ordinary row edit rollback; both accordion directions; and opening with an active search.
5. Run targeted JVM tests, Debug build, Android test compilation, and focused emulator interaction coverage. Record missing device/backend/CI evidence as `NOT VERIFIED`.

## Execution Result

- Implemented all-toggle persistence, paired accordion expansion, and expanded sheet opening.
- Focused emulator suite: 6/6 PASS, including all-toggle followed by Back and ordinary row edit followed by Cancel.
- Debug APK build, focused JVM tests, and Android test compilation: PASS.

## Validation Mapping

| Issue | Required evidence |
|---|---|
| ISS-1126-004 | UI state remains empty after explicit deselect-all closes the dialog; ordinary unconfirmed edits retain rollback behavior. |
| ISS-1126-005 | Opening either section collapses the other; both cannot be expanded together. |
| ISS-1126-006 | Opening the search sheet with an applied search yields `STATE_EXPANDED`. |

## Rollback

- Revert only the fix commit if these changes break district synchronization or search-sheet navigation.
