package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

internal val COMPATIBILITY = Compatibility(
    name = "Game Screen Translate",
    packageName = "com.niven.game",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x000000,
    targets = listOf(AppTarget(version = "2.1.4")),
)

private object ResetPositionOnDropFingerprint : Fingerprint(
    definingClass = "Lcom/niven/game/widget/floating/FloatAutoResultFree;",
    name = "resetPositionOnDrop",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val unlockOverlapPatch = patch(
    name = "Permitir sobrepor as caixas",
    description = "Mantém a caixa de tradução na posição em que for solta.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    execute {
        ResetPositionOnDropFingerprint.method.addInstructions(0, "return-void")
    }
}
