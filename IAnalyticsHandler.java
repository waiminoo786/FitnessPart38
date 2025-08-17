package com.brightcove.player.analytics;

import com.brightcove.player.network.IHandler;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes2.dex */
public interface IAnalyticsHandler extends IHandler {

    public interface ProcessListener {
        public static final int OUTCOME_DROPPED = 0;
        public static final int OUTCOME_FAILED = 3;
        public static final int OUTCOME_SAVED = 2;
        public static final int OUTCOME_SUBMITTED = 1;

        @Retention(RetentionPolicy.SOURCE)
        public @interface Outcome {
        }

        void onProcessed(AnalyticsEvent analyticsEvent, int i, Exception exc);
    }

    void onAnalyticsEvent(AnalyticsEvent analyticsEvent, IAnalyticsErrorListener iAnalyticsErrorListener);

    void onNetworkEntitlementChanged(int i, boolean z);
}
