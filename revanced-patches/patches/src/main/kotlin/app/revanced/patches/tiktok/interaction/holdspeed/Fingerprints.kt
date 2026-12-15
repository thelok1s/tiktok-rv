package app.revanced.patches.tiktok.interaction.holdspeed

import app.revanced.patcher.gettingFirstMethodDeclaratively
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext

// Static initializer of the obfuscated class that reads the flag and holds the check for it.
internal val BytecodePatchContext.holdToSpeedUpFlagMethod by gettingFirstMethodDeclaratively(
    "long_press_speed_up_enable",
) {
    name("<clinit>")
}
