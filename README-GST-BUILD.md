# Game Screen Translate — Morphe patch

- Repository: https://github.com/k00byme/Hitboxx
- Build branch: `gst-morphe-build`
- Target app: `com.niven.game`, version `2.1.4`
- Workflow: **Build Game Screen Translate Morphe Patch**

The workflow compiles the Morphe bundle and uploads the resulting `.mpp` as a GitHub Actions artifact.

Included patch behavior:
1. Skip the original position reset after the translation box is released.
2. Sample the most frequent color from the cropped screenshot.
3. Apply the sampled color to the translation box.
4. Cycle opacity through 100%, 80%, 60%, and 40% on long-press, saving the preference.

The binary patch has not yet been runtime-tested against an installed copy of the app.
