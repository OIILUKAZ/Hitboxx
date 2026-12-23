# Game Screen Translate 2.1.4 — Morphe patch v4

Target: `com.niven.game`, version `2.1.4`.

## Changes

- Adaptive color samples the exact `Bitmap.createBitmap(Bitmap, x, y, width, height)` result in `ScreenCapture.capture`, not the full-screen `cropAndResize` output.
- The color sampler uses a fixed 4096-bin histogram and at most 32 × 32 pixel positions. It catches bitmap runtime failures so the optional color effect cannot abort a capture.
- The long-press callback also guards view/preference operations against runtime exceptions.
- The overlap patch no longer returns early from `resetPositionOnDrop`, and no longer removes `updateFinalPosition` calls. The four calls now receive the current `WindowManager.LayoutParams.y`, so the app still executes `WindowManager.updateViewLayout` and preserves the dropped Y position.

## Crash investigation

APK 2.1.4 bytecode shows that `resetPositionOnDrop` has four branches. The former no-op patch removed all four calls to `updateFinalPosition`. That method does more than change Y: it also calls `WindowManager.updateViewLayout`. Skipping it left the window update out of the drop path. The new patch preserves that update while keeping the existing Y value.

This is a concrete patch-side risk found by static analysis. It is not proof that it was the only crash cause. If the app still crashes, a device stack trace is needed to identify the remaining fault. No runtime crash was reproduced in this environment.

## Build

GitHub Actions: **Build Game Screen Translate Morphe Patch**.
Artifact: `game-screen-translate-morphe-mpp`.
