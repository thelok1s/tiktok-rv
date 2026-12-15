package app.revanced.patches.tiktok.interaction.holdspeed

import app.revanced.patcher.classDef
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.util.returnEarly

@Suppress("unused")
val holdToSpeedUpPatch = bytecodePatch(
    name = "Hold to speed up",
    description = "Enables playing a video at 2x speed while holding its left or right side.",
) {
    compatibleWith(
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically",
    )

    apply {
        // The gesture is off unless TikTok's servers enable it. Override the check instead of the
        // flag, because on tablets the check reads a different flag.
        holdToSpeedUpFlagMethod.classDef.methods.single { it.returnType == "Z" }.returnEarly(true)
    }
}
