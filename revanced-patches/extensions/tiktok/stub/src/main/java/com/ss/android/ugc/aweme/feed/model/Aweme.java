package com.ss.android.ugc.aweme.feed.model;

//Dummy class
public class Aweme {
    public boolean isAd() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isLive() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isLiveReplay() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isWithPromotionalMusic() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isSoftAd() {
        throw new UnsupportedOperationException("Stub");
    }

    // Real field: public int adAwemeSource — non-zero marks an ad slot at fetchFeedList
    // time (before awemeRawAd is attached). Key signal for For-You brand-takeover ads.
    public int getAdAwemeSource() {
        throw new UnsupportedOperationException("Stub");
    }

    // Real signature: ()Lcom/ss/android/ugc/aweme/feed/model/AwemeRawAd; — return type must match
    // exactly so the injected invoke-virtual resolves at runtime. Non-null for ad Awemes
    // (including brand-takeover / soft ads where isAd() returns false).
    public AwemeRawAd getAwemeRawAd() {
        throw new UnsupportedOperationException("Stub");
    }

    public PaidContentInfo getMPaidContentInfo() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean getIsTikTokStory() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isImage() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isPhotoMode() {
        throw new UnsupportedOperationException("Stub");
    }

    public AwemeStatistics getStatistics() {
        throw new UnsupportedOperationException("Stub");
    }

    public String getShareUrl() {
        throw new UnsupportedOperationException("Stub");
    }
}
