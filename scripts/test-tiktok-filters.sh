#!/usr/bin/env bash
# Offline JVM checks for the extension. The dex hook still needs an APK smoke test.
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
ext=revanced-patches/extensions/tiktok
src=$ext/src/main/java/app/revanced/extension/tiktok
models=$ext/stub/src/main/java/com/ss/android/ugc/aweme/feed/model

cat > "$tmp/Settings.java" <<'JAVA'
package app.revanced.extension.tiktok.settings;
public class Settings {
    public static class Flag {
        public boolean value;
        public boolean get() { return value; }
    }
    public static final Flag HIDE_DRAMA = new Flag(), DOWNLOAD_WATERMARK = new Flag();
    public static final Flag REMOVE_ADS = new Flag(), HIDE_LIVE = new Flag(),
            HIDE_IMAGE = new Flag(), HIDE_STORY = new Flag(), HIDE_SHOP = new Flag();
    public static final ThreadLocal<String> DOWNLOAD_PATH = new ThreadLocal<>();
}
JAVA
for type in Bitmap Paint; do
    echo "package android.graphics; public class $type {}" > "$tmp/$type.java"
done
cat > "$tmp/Canvas.java" <<'JAVA'
package android.graphics;
public class Canvas {
    public int calls;
    public Bitmap image;
    public void drawBitmap(Bitmap b, float x, float y, Paint p) {
        if (x != 2.5f || y != 7f || p != null) throw new AssertionError();
        calls++;
        image = b;
    }
}
JAVA
cat > "$tmp/Check.java" <<'JAVA'
package app.revanced.extension.tiktok.feedfilter;
import android.graphics.*;
import app.revanced.extension.tiktok.download.DownloadsPatch;
import app.revanced.extension.tiktok.settings.Settings;
import com.ss.android.ugc.aweme.feed.model.*;
import com.ss.android.ugc.aweme.follow.presenter.*;
import java.util.ArrayList;
import java.util.List;

public class Check {
    static Aweme post(PaidContentInfo info) {
        return new Aweme() {
            public PaidContentInfo getMPaidContentInfo() { return info; }
        };
    }
    static Aweme series(String raw, PaidContentMiniDramaInfo parsed) {
        return post(new PaidContentInfo() {
            public String getMiniDramaInfo() { return raw; }
            public PaidContentMiniDramaInfo getPaidContentMiniDramaInfo() { return parsed; }
        });
    }
    public static void main(String[] args) {
        DramaFilter filter = new DramaFilter();
        assert !filter.getEnabled();
        Aweme plain = post(null);
        Aweme episode = series(null, new PaidContentMiniDramaInfo());
        FeedItemList forYou = new FeedItemList();
        forYou.items = new ArrayList<>(List.of(episode, plain));
        FollowFeed normal = new FollowFeed();
        normal.aweme = plain;
        FollowFeed drama = new FollowFeed();
        drama.aweme = episode;
        FollowFeedList following = new FollowFeedList();
        following.mItems = new ArrayList<>(List.of(normal, drama));
        FeedItemsFilter.filter(forYou);
        FeedItemsFilter.filter(following);
        assert forYou.items.size() == 2 && following.mItems.size() == 2;
        Settings.HIDE_DRAMA.value = true;
        FeedItemsFilter.filter(forYou);
        FeedItemsFilter.filter(following);
        assert forYou.items.equals(List.of(plain));
        assert following.mItems.equals(List.of(normal));
        assert filter.getEnabled();
        assert !filter.getFiltered(post(null));
        for (String raw : new String[]{null, "", "  ", "null", "{}", "[]"}) {
            assert !filter.getFiltered(series(raw, null));
        }
        assert filter.getFiltered(series("{\"episode\":2}", null));
        assert filter.getFiltered(series(null, new PaidContentMiniDramaInfo()));
        assert !filter.getFiltered(new Aweme() {
            public PaidContentInfo getMPaidContentInfo() { throw new NoSuchMethodError(); }
        });
        Canvas canvas = new Canvas();
        Bitmap b = new Bitmap();
        Settings.DOWNLOAD_WATERMARK.value = true;
        DownloadsPatch.drawCommentLogo(canvas, b, 2.5f, 7f, null);
        assert canvas.calls == 0;
        Settings.DOWNLOAD_WATERMARK.value = false;
        DownloadsPatch.drawCommentLogo(canvas, b, 2.5f, 7f, null);
        assert canvas.calls == 1 && canvas.image == b;
        System.out.println("Comment logo and drama checks passed");
    }
}
JAVA
javac -d "$tmp" "$tmp"/*.java "$models"/*.java "$models"/../../follow/presenter/*.java \
    "$src"/feedfilter/{DramaFilter,IFilter,AdsFilter,LiveFilter,ImageVideoFilter,ShopFilter,StoryFilter,FeedItemsFilter}.java "$src"/download/DownloadsPatch.java
java -ea -cp "$tmp" app.revanced.extension.tiktok.feedfilter.Check
