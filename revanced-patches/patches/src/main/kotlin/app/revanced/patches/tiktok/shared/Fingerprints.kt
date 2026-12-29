package app.revanced.patches.tiktok.shared

import app.revanced.patcher.*
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val BytecodePatchContext.getEnterFromMethod by gettingFirstImmutableMethodDeclaratively {
    definingClass("/BaseListFragmentPanel;")
    returnType("Ljava/lang/String;")
    accessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("Z")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT,
    )
}

// 37.x and 45.x obfuscate the callback name. 47.x moved the preload marker to
// a different class but kept the public callback name on BaseListFragmentPanel.
internal val BytecodePatchContext.onRenderFirstFrameMethod by gettingFirstMethodDeclaratively {
    definingClass("/BaseListFragmentPanel;")
    returnType("V")
    parameterTypes("Ljava/lang/String;")
    custom {
        name == "onRenderFirstFrame" || implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == "method_enable_viewpager_preload_duration"
        } == true
    }
}
