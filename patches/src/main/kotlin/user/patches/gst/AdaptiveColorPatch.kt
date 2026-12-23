package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
    description = "Usa a cor do recorte real da caixa. Toque longo alterna a opacidade.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    execute {
        CaptureFingerprint.method.apply {
            // cropAndResize é o bitmap da tela inteira. O recorte selecionado é o retorno
            // de Bitmap.createBitmap(Bitmap, x, y, width, height).
            val cropCalls = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroid/graphics/Bitmap;" &&
                    reference.name == "createBitmap" &&
                    reference.returnType == "Landroid/graphics/Bitmap;" &&
                    reference.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/graphics/Bitmap;", "I", "I", "I", "I")
            }

            check(cropCalls.size == 1) {
                "Esperada uma chamada Bitmap.createBitmap(Bitmap, int, int, int, int), encontradas: ${cropCalls.size}"
            }

            val moveResultIndex = cropCalls.single().index + 1
            check(
                moveResultIndex < instructions.size &&
                    instructions[moveResultIndex].opcode == Opcode.MOVE_RESULT_OBJECT
            ) {
                "Bitmap.createBitmap não é seguido por move-result-object"
            }

            // Amostra exatamente o bitmap retornado pelo createBitmap (o recorte), não a tela inteira.
            val bitmapRegister = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            addInstructions(
                moveResultIndex + 1,
                "invoke-static/range { v$bitmapRegister .. v$bitmapRegister }, $EXT->sample(Landroid/graphics/Bitmap;)V",
            )
        }

        UpdateContentFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXT->apply(Landroid/view/View;)V",
        )
    }
}
