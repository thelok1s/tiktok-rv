package app.revanced.extension.tiktok.download;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import app.revanced.extension.tiktok.settings.Settings;

@SuppressWarnings("unused")
public class DownloadsPatch {
    public static String getDownloadPath() {
        return Settings.DOWNLOAD_PATH.get();
    }

    // Only the logo draw in TikTok's comment photo exporter is redirected here.
    public static void drawCommentLogo(Canvas canvas, Bitmap logo, float x, float y, Paint paint) {
        if (!shouldRemoveWatermark()) {
            canvas.drawBitmap(logo, x, y, paint);
        }
    }

    public static boolean shouldRemoveWatermark() {
        return Settings.DOWNLOAD_WATERMARK.get();
    }
}
