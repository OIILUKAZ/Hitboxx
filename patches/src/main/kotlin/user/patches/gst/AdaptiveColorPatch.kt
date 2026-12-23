package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Luser/extension/BoxColor;"

private object CaptureFingerprint : Fingerprint(
    definingClass = "Lcom/niven/game/core/capture/ScreenCapture;",
    name = "capture",
)

private object UpdateContentFingerprint : Fingerprint(
    definingClass = "Lcom/niven/game/widget/floating/FloatAutoResultFree;",
    name = "updateContent",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

@Suppress("unused")
val adaptiveColorPatch = patch(
    name = "Cor adaptável na tradução",
    description = "Usa a cor do bitmap recortado, com fallback seguro para o bitmap inteiro.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    execute {
        CaptureFingerprint.method.apply {
            fun methodAt(index: Int): MethodReference? =
                (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference

            val cropIndex = instructions.indices.singleOrNull { methodAt(it)?.name == "createBitmap" }
                ?: error("Não foi encontrada uma chamada única a Bitmap.createBitmap")

            // A leitura fica depois de Intrinsics.checkNotNull, no ponto de junção dos dois
            // caminhos: bitmap recortado ou bitmap original quando não há recorte.
            val checkIndex = (cropIndex + 1 until instructions.size).firstOrNull { index ->
                val ref = methodAt(index)
                ref?.definingClass == "Lkotlin/jvm/internal/Intrinsics;" &&
                    ref.name == "checkNotNull" &&
                    ref.returnType == "V"
            } ?: error("Não foi encontrado Intrinsics.checkNotNull após o recorte")

            val bitmapRegister = getInstruction<FiveRegisterInstruction>(checkIndex).registerC
            addInstructions(
                checkIndex + 1,
                "invoke-static/range { v$bitmapRegister .. v$bitmapRegister }, $EXT->sample(Landroid/graphics/Bitmap;)V",
            )
        }

        UpdateContentFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXT->apply(Landroid/view/View;)V",
        )
    }
}
