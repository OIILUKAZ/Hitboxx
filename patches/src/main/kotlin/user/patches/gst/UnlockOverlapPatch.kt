package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object UpdateFinalPositionFingerprint : Fingerprint(
    definingClass = "Lcom/niven/game/widget/floating/FloatAutoResultFree;",
    name = "updateFinalPosition",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val unlockOverlapPatch = patch(
    name = "Permitir sobrepor as caixas",
    description = "Preserva a coordenada Y atual sem remover a atualização do WindowManager.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    execute {
        UpdateFinalPositionFingerprint.method.apply {
            val yWrites = instructions.withIndex().filter { (_, instruction) ->
                if (instruction.opcode != Opcode.IPUT) return@filter false
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                field?.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                    field.name == "y" &&
                    field.type == "I"
            }.map { it.index }

            check(yWrites.size == 1) {
                "Esperada uma gravação de LayoutParams.y em updateFinalPosition, encontradas: ${yWrites.size}"
            }

            // Só impede a alteração da coordenada. getWindowManager() e updateViewLayout()
            // continuam sendo executados pelo método original.
            replaceInstruction(yWrites.single(), "nop")
        }
    }
}
