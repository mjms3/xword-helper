---
status: resolved
phase: 05-drag-and-drop
source: [05-VERIFICATION.md]
started: 2026-06-08T21:00:00Z
updated: 2026-06-08T22:00:00Z
---

## Tests

### 1. Same-word swap
expected: Long-press tile in 7-row, drag to another tile in same row — letters swap without loss
result: PASS (device verified 2026-06-08)

### 2. Cross-word swap
expected: Long-press tile in 7-row, drag to 3-row tile — letters swap across rows
result: PASS (device verified 2026-06-08)

### 3. Ghost + source placeholder
expected: Ghost follows finger during drag; source slot shows empty placeholder
result: PASS (device verified 2026-06-08)

### 4. Hover border
expected: Secondary-color border appears on target tile while ghost is over it
result: PASS (device verified 2026-06-08)

### 5. Cancel
expected: Releasing over empty space returns tile unchanged
result: PASS (device verified 2026-06-08)

### 6. Tap unchanged
expected: Single tap still moves cursor and shows keyboard
result: PASS (device verified 2026-06-08)

## Summary

total: 6
passed: 6
issues: 0
pending: 0
skipped: 0
blocked: 0

## Gaps
