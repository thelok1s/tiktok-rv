package app.revanced.patches.tiktok.interaction.downloads

import app.revanced.patcher.extensions.*
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.tiktok.misc.extension.sharedExtensionPatch

import app.revanced.patches.tiktok.misc.settings.settingsStatusLoadMethod
import app.revanced.util.findInstructionIndicesReversedOrThrow
import app.revanced.util.getReference
import app.revanced.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/revanced/extension/tiktok/download/DownloadsPatch;"

@Suppress("unused")
val downloadsPatch = bytecodePatch(
    name = "Downloads",
    description = "Removes download restrictions and changes the default path to download to.",
) {
    dependsOn(
        sharedExtensionPatch,

    )

    compatibleWith(
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically",
    )

    apply {
        aclCommonShareMethod.returnEarly(0)
        aclCommonShare2Method.returnEarly(2)

        // Download videos without watermark.
        aclCommonShare3Method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->shouldRemoveWatermark()Z
                move-result v0
                if-eqz v0, :noremovewatermark
                const/4 v0, 0x1
                return v0
                :noremovewatermark
                nop
            """,
        )

        // Replace the final logo blit only. Static dispatch consumes the same five
        // registers, including the original canvas, coordinates and nullable paint.
        val logo = commentPhotoLogoMethod
        val draw = logo?.instructions?.lastOrNull { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                insn is FiveRegisterInstruction && insn.registerCount == 5 &&
                insn.getReference<MethodReference>()?.let { call ->
                    call.definingClass == "Landroid/graphics/Canvas;" && call.name == "drawBitmap" &&
                        call.returnType == "V" && call.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/graphics/Bitmap;", "F", "F", "Landroid/graphics/Paint;")
                } == true
        }
        if (logo != null && draw != null) {
            val r = draw as FiveRegisterInstruction
            val args = listOf(r.registerC, r.registerD, r.registerE, r.registerF, r.registerG)
                .joinToString(", ") { "v$it" }
            logo.replaceInstruction(
                draw.location.index,
                "invoke-static { $args }, $EXTENSION_CLASS_DESCRIPTOR->drawCommentLogo(" +
                    "Landroid/graphics/Canvas;Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V",
            )
        } else {
            println("Downloads: no compatible comment photo logo draw found, leaving photos unchanged")
        }

        // Change the download path patch.
        downloadUriMethod.apply {
            findInstructionIndicesReversedOrThrow {
                getReference<FieldReference>().let {
                    it?.definingClass == "Landroid/os/Environment;" && it.name.startsWith("DIRECTORY_")
                }
            }.forEach { fieldIndex ->
                val pathRegister = getInstruction<OneRegisterInstruction>(fieldIndex).registerA
                val builderRegister = getInstruction<FiveRegisterInstruction>(fieldIndex + 1).registerC

                // Remove 'field load → append → "/Camera/" → append' block.
                removeInstructions(fieldIndex, 4)

                addInstructions(
                    fieldIndex,
                    """
                        invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->getDownloadPath()Ljava/lang/String;
                        move-result-object v$pathRegister
                        invoke-virtual { v$builderRegister, v$pathRegister }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                    """,
                )
            }
        }

        settingsStatusLoadMethod.addInstruction(
            0,
            "invoke-static {}, Lapp/revanced/extension/tiktok/settings/SettingsStatus;->enableDownload()V",
        )
    }
}
