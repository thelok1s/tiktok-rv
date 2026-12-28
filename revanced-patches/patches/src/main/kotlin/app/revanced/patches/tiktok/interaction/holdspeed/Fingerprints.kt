package app.revanced.patches.tiktok.interaction.holdspeed

import app.revanced.patcher.gettingFirstMethodDeclaratively
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext

internal val BytecodePatchContext.holdToSpeedUpFlagMethod by gettingFirstMethodDeclaratively(
    "long_press_speed_up_enable",
) {
    name("<clinit>")
}
