package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ResetPositionOnDropFingerprint : Fingerprint(
    definingClass = "Lcom/niven/game/widget/floating/FloatAutoResultFree;",
    name = "resetPositionOnDrop",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val unlockOverlapPatch = patch(
    name = "Permitir sobrepor as caixas",
    description = "Preserva a posição solta sem pular o redimensionamento nem a atualização do WindowManager.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    execute {
        ResetPositionOnDropFingerprint.method.apply {
            val positionUpdates = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lcom/niven/game/widget/floating/FloatAutoResultFree;" &&
                    reference.name == "updateFinalPosition" &&
                    reference.returnType == "V" &&
                    reference.parameterTypes.map { it.toString() } == listOf("I")
            }.map { it.index }

            // APK 2.1.4 has four drop paths that recalculate Y.
            // Keep updateFinalPosition: it also calls WindowManager.updateViewLayout.
            // Replace only its input with the current Y so it updates layout without resetting it.
            check(positionUpdates.size == 4) {
                "Esperadas 4 chamadas updateFinalPosition(I), encontradas: ${positionUpdates.size}"
            }

            positionUpdates.asReversed().forEach { index ->
                addInstructions(
                    index,
                    """
                        invoke-virtual {p0}, Lcom/niven/game/widget/floating/FloatAutoResultFree;->getLayoutParams()Landroid/view/WindowManager${'$'}LayoutParams;
                        move-result-object t0
                        iget t1, t0, Landroid/view/WindowManager${'$'}LayoutParams;->y:I
                        move p1, t1
                    """.trimIndent(),
                )
            }
        }
    }
}
