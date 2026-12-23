# Game Screen Translate 2.1.4 — Morphe patches

Target: `com.niven.game`, version `2.1.4`.

## Corrections in this build

- The adaptive color hook samples the bitmap returned by
  `Bitmap.createBitmap(Bitmap, x, y, width, height)` in
  `ScreenCapture.capture`. It does not sample the full-screen bitmap returned by
  `BitmapExtKt.cropAndResize`.
- The sampling helper limits sampling to a 40 × 40 grid and catches runtime
  sampling failures so an optional color effect cannot abort the capture coroutine.
- The floating-box appearance hook also catches runtime view errors.
- The overlap patch no longer returns from `resetPositionOnDrop` immediately.
  It preserves `resizeAfterDrop` and the remaining checks, replacing only the
  `updateFinalPosition` calls that move the window after release.

## Capture stop / apparent crash investigation

The APK's `Shooter` implementation registers `MediaProjection.Callback.onStop()`.
That callback logs `Shooter onStop: MediaProjection invalidated, clearing intentHolder`,
then clears the stored projection intent and the ready flag. Its `shot()` coroutine
also has an image-available timeout. `FloatService.captureScreen` handles an invalid
projection by returning to its permission-request flow; the bytecode does not show
that the color or overlap hooks stop MediaProjection.

Android may stop a projection when the system status-bar projection chip is used,
the screen is locked, another projection session starts, or the process is killed.
This is not by itself proof of an app crash. A real crash still requires the device's
runtime exception/stack trace (for example, the FATAL EXCEPTION section from logcat).

## Build

GitHub Actions workflow: **Build Game Screen Translate Morphe Patch**.
The `.mpp` is uploaded as the workflow artifact.
