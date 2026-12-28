package app.revanced.patches.tiktok.feedfilter

import app.revanced.patcher.*
import app.revanced.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import app.revanced.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val BytecodePatchContext.feedApiServiceLIZMethod by gettingFirstMethodDeclaratively {
    name("fetchFeedList")
    definingClass("/FeedApiService;")
}

internal val BytecodePatchContext.followFeedMethod by gettingFirstMethodDeclaratively {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Lcom/ss/android/ugc/aweme/follow/presenter/FollowFeedList;")
    // Trill 37 uses the API call label instead of the literal "feed".
    custom {
        implementation?.instructions?.any { insn ->
            val value = insn.getReference<StringReference>()?.string
            value == "feed" || value?.startsWith("api.getFollowFeedListNew") == true
        } == true
    }
}
