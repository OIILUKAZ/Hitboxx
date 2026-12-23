package user.patches.gst

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY = Compatibility(
    name = "Game Screen Translate",
    packageName = "com.niven.game",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x000000,
    targets = listOf(AppTarget(version = "2.1.4")),
)
