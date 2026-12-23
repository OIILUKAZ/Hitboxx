# Game Screen Translate 2.1.4 — Morphe patch v5

Target: `com.niven.game`, version `2.1.4`.

## Crash-focused changes

- The v4 patch inserted four register-manipulating instruction blocks into `resetPositionOnDrop(I)`. v5 removes that injection entirely.
- v5 patches only the single `iput LayoutParams.y` instruction in `updateFinalPosition(I)` to `nop`. The original calls to `getWindowManager()` and `WindowManager.updateViewLayout()` remain intact.
- Adaptive sampling remains after the original `Intrinsics.checkNotNull` point, which receives the cropped bitmap when there is a selection and the full bitmap when there is not. This is the control-flow join used by the v3 patch.
- The color extension remains unchanged from v4; bounded sampling and guarded UI updates are retained.

## Verification boundary

The APK bytecode confirms that `updateFinalPosition(I)` has exactly one `iput WindowManager.LayoutParams.y`, followed by its original WindowManager update call. The patch changes only that field write. GitHub Actions compilation verifies that the bundle builds, but an Android crash can only be conclusively attributed using the device's runtime exception/stack trace. The v5 bundle has not been runtime-tested on the user's device.
