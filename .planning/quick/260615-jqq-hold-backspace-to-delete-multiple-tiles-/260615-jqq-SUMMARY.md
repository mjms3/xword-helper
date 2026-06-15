---
quick_id: 260615-jqq
title: Hold backspace to delete multiple tiles
date: 2026-06-15
status: complete
commit: 098244f
files_modified:
  - app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt
  - app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt
---

# Quick Task 260615-jqq: Hold Backspace to Delete Multiple Tiles

## What Was Built

Soft-keyboard hold-to-delete now dispatches a `onBackspace()` call for every character GBoard removes,
allowing the user to hold backspace and delete tiles one by one continuously.

**Key mechanism — draining sentinel:** `BasicTextField` holds a 28-character sentinel string
(`"0".repeat(28)`). GBoard's `deleteSurroundingText(1, 0)` fires repeatedly via `InputConnection`
each time the repeat-delete timer fires. Each call reduces the buffer by 1 character.
`handleBufferChange` counts `(previous.length - next.length)`, dispatches that many backspaces, and
returns the drained buffer. When the buffer drains to 1 or 0 characters, it is reset to the full
28-char sentinel so GBoard always has room for the next delete event.

## Why the Initial Approach Was Changed

**Task 1 approach (pre-commit):** `onPreviewKeyEvent` intercepted `KeyDown` events for the backspace
key and consumed them (returning `true`). This worked for physical keyboards but not soft keyboards.

**Root cause of failure:** GBoard's hold-to-delete does not send repeated `KeyDown` events. It fires
`InputConnection.deleteSurroundingText(1, 0)` after its own internal delay. The original 1-char
sentinel meant `onValueChange` received `next = ""` → `handleBufferChange` dispatched one backspace
→ reset sentinel to `"0"`. GBoard observed the field jump from `""` back to `"0"`, interpreted it as
"text appeared, stop deleting", and stopped. Result: exactly 1 deletion with a noticeable delay.

**Fix:** Remove `onPreviewKeyEvent` entirely. Expand SENTINEL to 28 characters. Each
`deleteSurroundingText` call drains one character, and `handleBufferChange` dispatches the
corresponding backspace count. The buffer does not jump to a longer string mid-drain, so GBoard
continues firing deletes for the full hold duration.

## Tests

New tests in `TileGridInputTest.kt`:

| Test | Scenario |
|------|----------|
| `singleDeletionDispatchesOneBackspaceAndReturnsDrainedBuffer` | GBoard removes 1 char → 1 `onBackspace`, drained buffer returned |
| `tripleDeletionDispatchesThreeBackspacesAndReturnsDrainedBuffer` | GBoard word-delete removes 3 chars → 3 `onBackspace` calls |
| `drainToOneChatResetsToFullSentinel` | Buffer reaches length 1 → reset to full SENTINEL |
| `drainToEmptyResetsToFullSentinel` | Buffer reaches length 0 → reset to full SENTINEL |
| `drainAboveOneCharReturnsDrainedBufferWithoutReset` | Buffer at 2+ chars → drained buffer returned, no reset |
| `consecutive backspace events both dispatch` | Two independent backspace events each dispatch correctly |

Existing letter-dispatch tests updated to use the 28-char `FULL_SENTINEL` constant.

## Self-Check: PASSED

- `/app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt` — modified
- `/app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt` — modified
- Commit `098244f` exists and contains both files
- `./gradlew testDebugUnitTest` — BUILD SUCCESSFUL
