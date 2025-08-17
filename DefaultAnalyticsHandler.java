package com.brightcove.player.analytics;

import android.content.Context;
import android.net.NetworkInfo;
import android.text.TextUtils;
import androidx.core.app.NotificationCompat;
import com.brightcove.player.analytics.IAnalyticsHandler;
import com.brightcove.player.logging.Log;
import com.brightcove.player.network.ConnectivityMonitor;
import com.brightcove.player.network.HttpService;
import com.transistorsoft.locationmanager.adapter.TSConfig;
import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;
import java.net.UnknownServiceException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/* loaded from: classes2.dex */
public class DefaultAnalyticsHandler implements IAnalyticsHandler {
    private static final String BASE_URL = "https://metrics.brightcove.com/v2/tracker";
    private static final int CONNECTION_TIMEOUT_MS = 60000;
    private static volatile DefaultAnalyticsHandler INSTANCE = null;
    private static final int READ_TIMEOUT_MS = 60000;
    private static final String TAG = "DefaultAnalyticsHandler";
    private final AnalyticsStore analyticsStore;
    private final ConnectivityMonitor connectivityMonitor;
    private final AtomicBoolean sendingBacklog = new AtomicBoolean();
    private final ConnectivityMonitor.Listener connectivityListener = new ConnectivityMonitor.Listener() { // from class: com.brightcove.player.analytics.DefaultAnalyticsHandler$$ExternalSyntheticLambda1
        @Override // com.brightcove.player.network.ConnectivityMonitor.Listener
        public final void onConnectivityChanged(boolean z, NetworkInfo networkInfo) {
            this.f$0.m134xdf2edfc9(z, networkInfo);
        }
    };
    private AtomicReference<IAnalyticsHandler.ProcessListener> processListener = new AtomicReference<>();
    private final HttpService httpService = new HttpService(TSConfig.DEFAULT_HTTP_TIMEOUT, TSConfig.DEFAULT_HTTP_TIMEOUT);

    /* renamed from: lambda$new$0$com-brightcove-player-analytics-DefaultAnalyticsHandler */
    /* synthetic */ void m134xdf2edfc9(boolean z, NetworkInfo networkInfo) {
        if (z) {
            Log.m201d(TAG, "Host is connected to a network. Analytics transmission will resume", new Object[0]);
            processBacklog();
        } else {
            Log.m201d(TAG, "Host is not connected to a network. Analytics events will be save and transmitted later", new Object[0]);
        }
    }

    public DefaultAnalyticsHandler setProcessListener(IAnalyticsHandler.ProcessListener processListener) {
        this.processListener.set(processListener);
        return this;
    }

    public IAnalyticsHandler.ProcessListener getProcessListener() {
        return this.processListener.get();
    }

    private DefaultAnalyticsHandler(Context context) {
        this.connectivityMonitor = ConnectivityMonitor.getInstance(context);
        this.analyticsStore = AnalyticsStore.getInstance(context);
        processBacklog();
    }

    public static DefaultAnalyticsHandler getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (DefaultAnalyticsHandler.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DefaultAnalyticsHandler(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    private static Exception notifyRetryLimitError(IAnalyticsErrorListener iAnalyticsErrorListener, AnalyticsEvent analyticsEvent, long j, Exception exc) {
        AnalyticsRetryLimitException analyticsRetryLimitException = new AnalyticsRetryLimitException(analyticsEvent, j, exc);
        if (iAnalyticsErrorListener == null) {
            Log.m208w(TAG, "Retry limit reached: retryLimit = %d, event = %s", exc, Long.valueOf(j), analyticsEvent);
        } else {
            iAnalyticsErrorListener.onAnalyticsError(analyticsRetryLimitException);
        }
        return analyticsRetryLimitException;
    }

    private static Exception notifyOutOfSpaceError(IAnalyticsErrorListener iAnalyticsErrorListener, AnalyticsEvent analyticsEvent, long j, long j2, Exception exc) {
        AnalyticsOutOfSpaceException analyticsOutOfSpaceException = new AnalyticsOutOfSpaceException(analyticsEvent, j, j2, exc);
        if (iAnalyticsErrorListener == null) {
            Log.m209w(TAG, "Event dropped because analytics backlog is full: backlogSize = %d bytes,  backlogLimit = %d bytes, event = %s", Long.valueOf(j), Long.valueOf(j2), analyticsEvent);
        } else {
            iAnalyticsErrorListener.onAnalyticsError(analyticsOutOfSpaceException);
        }
        return analyticsOutOfSpaceException;
    }

    @Override // com.brightcove.player.network.IHandler
    public void onAttached() {
        this.connectivityMonitor.addListener(this.connectivityListener);
    }

    @Override // com.brightcove.player.network.IHandler
    public void onRemoved() {
        this.connectivityMonitor.removeListener(this.connectivityListener);
    }

    @Override // com.brightcove.player.analytics.IAnalyticsHandler
    public void onAnalyticsEvent(final AnalyticsEvent analyticsEvent, final IAnalyticsErrorListener iAnalyticsErrorListener) {
        Observable.fromCallable(new Callable() { // from class: com.brightcove.player.analytics.DefaultAnalyticsHandler$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m135xb71954f7(iAnalyticsErrorListener, analyticsEvent);
            }
        }).subscribeOn(Schedulers.m5709io()).subscribe();
    }

    /* renamed from: lambda$onAnalyticsEvent$1$com-brightcove-player-analytics-DefaultAnalyticsHandler */
    /* synthetic */ Boolean m135xb71954f7(IAnalyticsErrorListener iAnalyticsErrorListener, AnalyticsEvent analyticsEvent) throws Exception {
        submitEvents(true, iAnalyticsErrorListener, analyticsEvent);
        return true;
    }

    @Override // com.brightcove.player.analytics.IAnalyticsHandler
    public void onNetworkEntitlementChanged(int i, boolean z) {
        if (z && this.connectivityMonitor.isConnected(i)) {
            processBacklog();
        }
    }

    private void processBacklog() {
        if (this.sendingBacklog.get()) {
            return;
        }
        this.sendingBacklog.set(true);
        Observable.fromCallable(new Callable() { // from class: com.brightcove.player.analytics.DefaultAnalyticsHandler$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m136xdd504e93();
            }
        }).subscribeOn(Schedulers.m5709io()).subscribe();
    }

    /* renamed from: lambda$processBacklog$2$com-brightcove-player-analytics-DefaultAnalyticsHandler */
    /* synthetic */ Boolean m136xdd504e93() throws Exception {
        List<AnalyticsEvent> listEmptyList;
        int size;
        do {
            if (this.connectivityMonitor.isConnected()) {
                listEmptyList = this.analyticsStore.getCriticalEvents(AnalyticsClient.getBatchSize());
                if (listEmptyList.size() == 0 && this.connectivityMonitor.isConnected(AnalyticsClient.getNetworkEntitlements())) {
                    listEmptyList = this.analyticsStore.getBacklog(AnalyticsClient.getBatchSize());
                }
            } else {
                listEmptyList = Collections.emptyList();
            }
            size = listEmptyList.size();
            if (size > 0) {
                submitEvents(false, null, (AnalyticsEvent[]) listEmptyList.toArray(new AnalyticsEvent[0]));
            }
        } while (size > 0);
        this.sendingBacklog.set(false);
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0066  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x0072  */
    /* JADX WARN: Removed duplicated region for block: B:40:0x009c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void submitEvents(boolean r11, com.brightcove.player.analytics.IAnalyticsErrorListener r12, com.brightcove.player.analytics.AnalyticsEvent... r13) {
        /*
            r10 = this;
            int r0 = r13.length
            r1 = 0
            r2 = r1
        L3:
            if (r2 >= r0) goto La4
            r3 = r13[r2]
            int r4 = r3.getPriority()
            int r5 = r3.getAttemptsMade()
            com.brightcove.player.network.ConnectivityMonitor r6 = r10.connectivityMonitor
            boolean r6 = r6.isConnected()
            r7 = 1
            if (r6 == 0) goto L5c
            if (r11 != 0) goto L44
            if (r4 > r7) goto L44
            com.brightcove.player.network.ConnectivityMonitor r6 = r10.connectivityMonitor
            android.util.SparseArray r8 = com.brightcove.player.analytics.AnalyticsClient.getNetworkEntitlements()
            boolean r6 = r6.isConnected(r8)
            if (r6 == 0) goto L29
            goto L44
        L29:
            java.lang.Exception r6 = new java.lang.Exception
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            java.lang.String r9 = "Network Not Allowed: "
            r8.<init>(r9)
            com.brightcove.player.network.ConnectivityMonitor r9 = r10.connectivityMonitor
            java.lang.String r9 = r9.getActiveNetworkName()
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.String r8 = r8.toString()
            r6.<init>(r8)
            goto L63
        L44:
            r10.trySubmit(r3)     // Catch: java.lang.Throwable -> L4f java.lang.Exception -> L55
            int r5 = r5 + 1
            r3.setAttemptsMade(r5)
            r6 = 0
            r8 = r7
            goto L64
        L4f:
            r10 = move-exception
            int r5 = r5 + r7
            r3.setAttemptsMade(r5)
            throw r10
        L55:
            r6 = move-exception
            int r5 = r5 + 1
            r3.setAttemptsMade(r5)
            goto L63
        L5c:
            java.lang.Exception r6 = new java.lang.Exception
            java.lang.String r8 = "No Network"
            r6.<init>(r8)
        L63:
            r8 = r1
        L64:
            if (r8 == 0) goto L72
            java.lang.Long r4 = r3.getKey()
            if (r4 == 0) goto L9d
            com.brightcove.player.analytics.AnalyticsStore r4 = r10.analyticsStore
            r4.deleteEntity(r3)
            goto L9d
        L72:
            r7 = -1
            if (r4 <= r7) goto L9c
            int r7 = com.brightcove.player.analytics.AnalyticsClient.getRetryLimit()
            long r7 = (long) r7
            if (r4 > 0) goto L90
            long r4 = (long) r5
            int r4 = (r4 > r7 ? 1 : (r4 == r7 ? 0 : -1))
            if (r4 >= 0) goto L82
            goto L90
        L82:
            com.brightcove.player.analytics.AnalyticsStore r4 = r10.analyticsStore
            r4.deleteEntity(r3)
            java.lang.Exception r4 = notifyRetryLimitError(r12, r3, r7, r6)
            if (r4 == 0) goto L9c
            r7 = r1
            r6 = r4
            goto L9d
        L90:
            java.lang.Exception r4 = r10.saveEvent(r3, r12, r6)
            if (r4 != 0) goto L98
            r4 = 2
            goto L9a
        L98:
            r6 = r4
            r4 = r1
        L9a:
            r7 = r4
            goto L9d
        L9c:
            r7 = r1
        L9d:
            r10.notifyProcessListener(r3, r7, r6)
            int r2 = r2 + 1
            goto L3
        La4:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.analytics.DefaultAnalyticsHandler.submitEvents(boolean, com.brightcove.player.analytics.IAnalyticsErrorListener, com.brightcove.player.analytics.AnalyticsEvent[]):void");
    }

    private void notifyProcessListener(final AnalyticsEvent analyticsEvent, final int i, final Exception exc) {
        final IAnalyticsHandler.ProcessListener processListener = getProcessListener();
        if (processListener != null) {
            Observable.fromCallable(new Callable() { // from class: com.brightcove.player.analytics.DefaultAnalyticsHandler$$ExternalSyntheticLambda2
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return DefaultAnalyticsHandler.lambda$notifyProcessListener$3(processListener, analyticsEvent, i, exc);
                }
            }).subscribeOn(Schedulers.computation()).subscribe();
        }
    }

    static /* synthetic */ Boolean lambda$notifyProcessListener$3(IAnalyticsHandler.ProcessListener processListener, AnalyticsEvent analyticsEvent, int i, Exception exc) throws Exception {
        processListener.onProcessed(analyticsEvent, i, exc);
        return true;
    }

    private void trySubmit(AnalyticsEvent analyticsEvent) throws Exception {
        HashMap map = new HashMap();
        map.put(NotificationCompat.CATEGORY_EVENT, analyticsEvent.type);
        for (Map.Entry<String, String> entry : analyticsEvent.parameters.entrySet()) {
            map.put(entry.getKey(), entry.getValue());
        }
        String strDoGetRequest = this.httpService.doGetRequest(HttpService.buildURIWithQueryParameters(BASE_URL, map));
        if (TextUtils.isEmpty(strDoGetRequest) || !strDoGetRequest.startsWith("GIF89a")) {
            throw new UnknownServiceException(strDoGetRequest);
        }
    }

    private Exception saveEvent(AnalyticsEvent analyticsEvent, IAnalyticsErrorListener iAnalyticsErrorListener, Exception exc) {
        if (analyticsEvent.getKey() == null) {
            long fileSize = this.analyticsStore.getFileSize();
            long backlogLimit = AnalyticsClient.getBacklogLimit();
            if (backlogLimit > 0 && fileSize >= backlogLimit) {
                this.analyticsStore.deleteNonEssentialEvents();
                if (this.analyticsStore.compact()) {
                    fileSize = this.analyticsStore.getFileSize();
                }
            }
            long j = fileSize;
            if (backlogLimit > 0 && j >= backlogLimit) {
                return notifyOutOfSpaceError(iAnalyticsErrorListener, analyticsEvent, j, backlogLimit, exc);
            }
        }
        this.analyticsStore.saveEntity(analyticsEvent);
        return null;
    }
}
