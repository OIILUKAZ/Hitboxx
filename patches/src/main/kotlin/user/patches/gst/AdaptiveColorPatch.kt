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
    description = "Adapta o fundo da caixa e alterna 100%, 80%, 60% e 40% de opacidade ao tocar e segurar o texto.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    execute {
        CaptureFingerprint.method.apply {
            val matches = instructions.withIndex().filter { (_, instruction) ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Lcom/niven/foundation/ext/BitmapExtKt;" &&
                    ref.name == "cropAndResize" &&
                    ref.returnType == "Landroid/graphics/Bitmap;"
            }
            check(matches.size == 1) {
                "Esperada uma chamada BitmapExtKt.cropAndResize(Bitmap), encontradas: ${matches.size}"
            }
            val callIndex = matches.single().index
            check(instructions[callIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                "cropAndResize não é seguida por move-result-object"
            }
            val register = getInstruction<OneRegisterInstruction>(callIndex + 1).registerA
            addInstructions(
                callIndex + 2,
                "invoke-static/range { v$register .. v$register }, $EXT->sample(Landroid/graphics/Bitmap;)V",
            )
        }
        UpdateContentFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXT->apply(Landroid/view/View;)V",
        )
    }
}
