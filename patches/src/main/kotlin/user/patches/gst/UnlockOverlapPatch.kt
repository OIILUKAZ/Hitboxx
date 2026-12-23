package user.patches.gst

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
    description = "Mantém a posição em que a caixa foi solta, preservando o redimensionamento interno.",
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

            check(positionUpdates.isNotEmpty()) {
                "Não foi encontrada chamada updateFinalPosition(I) em resetPositionOnDrop"
            }

            // Não anula resetPositionOnDrop inteiro: resizeAfterDrop e as outras verificações
            // continuam executando. Só são removidas as chamadas que movem a janela.
            positionUpdates.asReversed().forEach { index ->
                replaceInstruction(index, "nop")
            }
        }
    }
}
