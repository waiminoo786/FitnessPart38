package com.airbnb.lottie;

/* loaded from: classes2.dex */
public class Lottie {
    private Lottie() {
    }

    public static void initialize(LottieConfig lottieConfig) {
        C1177L.setFetcher(lottieConfig.networkFetcher);
        C1177L.setCacheProvider(lottieConfig.cacheProvider);
        C1177L.setTraceEnabled(lottieConfig.enableSystraceMarkers);
    }
}
