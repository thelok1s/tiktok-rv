package app.revanced.patches.tiktok.interaction.downloads

import app.revanced.patcher.*
import app.revanced.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.aclCommonShareMethod by gettingFirstMethodDeclaratively {
    name("getCode")
    definingClass("/ACLCommonShare;")
    accessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("I")
}
internal val BytecodePatchContext.aclCommonShare2Method by gettingFirstMethodDeclaratively {
    name("getShowType")
    definingClass("/ACLCommonShare;")
    accessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("I")
}
internal val BytecodePatchContext.aclCommonShare3Method by gettingFirstMethodDeclaratively {
    name("getTranscode")
    definingClass("/ACLCommonShare;")
    accessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("I")
}

// Older builds may not support saving photos from comments.
internal val BytecodePatchContext.commentPhotoLogoMethod by gettingFirstMethodDeclarativelyOrNull {
    returnType("V")
    parameterTypes("Landroid/graphics/Bitmap;")
    instructions("[tiktok_logo]"(String::equals))
}

internal val BytecodePatchContext.downloadUriMethod by gettingFirstMethodDeclaratively(
    "/",
    "/Camera",
    "/Camera/",
    "video/mp4",
) {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/net/Uri;")
    parameterTypes(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
    )
}
