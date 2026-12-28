package app.revanced.extension.tiktok.feedfilter;

import app.revanced.extension.tiktok.settings.Settings;
import com.ss.android.ugc.aweme.feed.model.Aweme;
import com.ss.android.ugc.aweme.feed.model.PaidContentInfo;

final class DramaFilter implements IFilter {
    @Override
    public boolean getEnabled() {
        return Settings.HIDE_DRAMA.get();
    }

    @Override
    public boolean getFiltered(Aweme item) {
        // A paid collection alone is not a mini drama. Ignore free text and hashtags.
        final PaidContentInfo info;
        try {
            info = item.getMPaidContentInfo();
        } catch (NoSuchMethodError | NoClassDefFoundError missingModel) {
            return false;
        }
        if (info == null) return false;

        try {
            String raw = info.getMiniDramaInfo();
            if (raw != null) {
                String data = raw.trim();
                if (!data.isEmpty() && !"null".equalsIgnoreCase(data)
                        && !"{}".equals(data) && !"[]".equals(data)) return true;
            }
        } catch (NoSuchMethodError missingRawInfo) {
            // Some builds expose only the parsed form.
        }
        try {
            return info.getPaidContentMiniDramaInfo() != null;
        } catch (NoSuchMethodError | NoClassDefFoundError missingParsedInfo) {
            return false;
        }
    }
}
