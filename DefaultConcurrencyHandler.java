package com.brightcove.player.concurrency;

import android.content.Context;
import android.os.Handler;
import com.brightcove.player.concurrency.ConcurrencyNetworkConnector;
import com.brightcove.player.logging.Log;
import com.brightcove.player.network.HttpRequestConfig;
import com.brightcove.player.util.ErrorUtil;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class DefaultConcurrencyHandler {
    private static final String ACCOUNT_ID_HEARTBEAT_PATH_KEY = "{ACCOUNT_ID}";
    private static final String CONCURRENCY_URI_BASE = "https://edge-gsc.api.brightcove.com/api/v1";
    private static final int DEFAULT_HEARTBEAT_PERIOD_MS = 30000;
    private static final int DEFAULT_RETRY_LIMIT = 3;
    static final String HEARTBEAT_INTERVAL_FIELD = "heartbeat_interval";
    private static final String HEARTBEAT_SESSIONS_URL_PATH = "/accounts/{ACCOUNT_ID}/sessions";
    private static final int RETRY_INTERVAL = 60000;
    private static final String TAG = "DefaultConcHandler";
    private static int retryLimitCounter;
    private String accountId;
    private final Listener concurrencyHandlerListener;
    private final Handler heartbeatTimerHandler;
    private final Runnable heartbeatTimerRunnable;
    private String heartbeatUriBase;
    private final HttpRequestConfig httpRequestConfig;
    private boolean isHeartbeatActive;
    private boolean isSessionActive;
    private ConcurrencyNetworkConnector networkConnector;
    private long heartbeatPeriodMs = 30000;
    private final ConcurrencyNetworkConnector.HeartbeatListener networkConnectorListener = new C12511();

    interface Listener {
        void onError(String str);

        void onGetActiveSessions(ArrayList<ConcurrencySession> arrayList);

        void onMaxConcurrencyReached(String str);

        void onServiceUnreachable();

        void onSessionStopped(String str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    interface RetryListener {
        void onRetryFinished();
    }

    /* renamed from: com.brightcove.player.concurrency.DefaultConcurrencyHandler$1 */
    class C12511 implements ConcurrencyNetworkConnector.HeartbeatListener {
        C12511() {
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onStatusOK(JSONObject jSONObject) {
            if (!jSONObject.has(DefaultConcurrencyHandler.HEARTBEAT_INTERVAL_FIELD)) {
                DefaultConcurrencyHandler.this.runRetryProcess(new RetryListener() { // from class: com.brightcove.player.concurrency.DefaultConcurrencyHandler$1$$ExternalSyntheticLambda1
                    @Override // com.brightcove.player.concurrency.DefaultConcurrencyHandler.RetryListener
                    public final void onRetryFinished() {
                        this.f$0.m154xdbc6993d();
                    }
                });
                return;
            }
            try {
                DefaultConcurrencyHandler.this.setHeartbeatPeriod(((Number) jSONObject.get(DefaultConcurrencyHandler.HEARTBEAT_INTERVAL_FIELD)).longValue());
                DefaultConcurrencyHandler.this.startRealHeartbeat();
                DefaultConcurrencyHandler.this.isSessionActive = true;
                DefaultConcurrencyHandler.retryLimitCounter = 0;
            } catch (JSONException e) {
                Log.m205i(DefaultConcurrencyHandler.TAG, "Malformed JSON " + e.toString(), new Object[0]);
            }
        }

        /* renamed from: lambda$onStatusOK$0$com-brightcove-player-concurrency-DefaultConcurrencyHandler$1 */
        /* synthetic */ void m154xdbc6993d() {
            Log.m205i(DefaultConcurrencyHandler.TAG, "The heartbeat_interval is not included in the heartbeat response.", new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onError(ErrorUtil.INVALID_RESPONSE);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onServiceUnreachable() {
            DefaultConcurrencyHandler.this.runRetryProcess(new RetryListener() { // from class: com.brightcove.player.concurrency.DefaultConcurrencyHandler$1$$ExternalSyntheticLambda0
                @Override // com.brightcove.player.concurrency.DefaultConcurrencyHandler.RetryListener
                public final void onRetryFinished() {
                    this.f$0.m153x3b947e0f();
                }
            });
        }

        /* renamed from: lambda$onServiceUnreachable$1$com-brightcove-player-concurrency-DefaultConcurrencyHandler$1 */
        /* synthetic */ void m153x3b947e0f() {
            Log.m205i(DefaultConcurrencyHandler.TAG, "Heartbeat onServiceUnreachable", new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onServiceUnreachable();
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onMaxConcurrencyReached(String str) {
            DefaultConcurrencyHandler.this.stopHeartbeat();
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onMaxConcurrencyReached(str);
            try {
                DefaultConcurrencyHandler.this.networkConnector.getActiveSessions();
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onSessionStopped(String str) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "onSessionStopped " + str, new Object[0]);
            DefaultConcurrencyHandler.this.stopHeartbeat();
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onSessionStopped(str);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onStopSessionSuccess() {
            DefaultConcurrencyHandler.this.isSessionActive = false;
            Log.m205i(DefaultConcurrencyHandler.TAG, "onDeleteSessionSuccess", new Object[0]);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onStopSessionFail(String str) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "onDeleteSessionFail. response:" + str, new Object[0]);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onError(int i, JSONObject jSONObject) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "An error occurred: HTTP response code: " + i + " JSON response: " + jSONObject.toString(), new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onError(jSONObject.toString());
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onError(int i, String str) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "An error occurred: HTTP response code: " + i + " message: " + str, new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onError(str);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onError(String str) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "An error occurred: message: " + str, new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onError(str);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onGetActiveSessions(ArrayList<ConcurrencySession> arrayList) {
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onGetActiveSessions(arrayList);
        }

        @Override // com.brightcove.player.concurrency.ConcurrencyNetworkConnector.HeartbeatListener
        public void onInvalidResponse(final String str) {
            DefaultConcurrencyHandler.this.runRetryProcess(new RetryListener() { // from class: com.brightcove.player.concurrency.DefaultConcurrencyHandler$1$$ExternalSyntheticLambda2
                @Override // com.brightcove.player.concurrency.DefaultConcurrencyHandler.RetryListener
                public final void onRetryFinished() {
                    this.f$0.m152xe235fc51(str);
                }
            });
        }

        /* renamed from: lambda$onInvalidResponse$2$com-brightcove-player-concurrency-DefaultConcurrencyHandler$1 */
        /* synthetic */ void m152xe235fc51(String str) {
            Log.m205i(DefaultConcurrencyHandler.TAG, "Heartbeat onInvalidResponse - The backend response is null or corrupted", new Object[0]);
            DefaultConcurrencyHandler.this.concurrencyHandlerListener.onError(str);
        }
    }

    protected DefaultConcurrencyHandler(Context context, Listener listener) {
        if (context == null) {
            throw new NullPointerException("Context can not be null");
        }
        this.httpRequestConfig = new HttpRequestConfig.Builder().build();
        this.concurrencyHandlerListener = listener;
        this.heartbeatUriBase = CONCURRENCY_URI_BASE;
        this.heartbeatTimerHandler = new Handler();
        this.heartbeatTimerRunnable = new Runnable() { // from class: com.brightcove.player.concurrency.DefaultConcurrencyHandler.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    DefaultConcurrencyHandler.this.networkConnector.sendHeartbeat();
                    DefaultConcurrencyHandler.this.heartbeatTimerHandler.postDelayed(this, DefaultConcurrencyHandler.this.heartbeatPeriodMs);
                } catch (Exception e) {
                    Log.m205i(DefaultConcurrencyHandler.TAG, "An error occurred sending the concurrency heartbeat request: " + e.toString(), new Object[0]);
                    e.printStackTrace();
                }
            }
        };
    }

    void startHeartbeat() {
        if (this.isHeartbeatActive) {
            return;
        }
        if (this.httpRequestConfig.getRequestHeaders().isEmpty()) {
            Log.m209w("StreamConcurrency", "Stream concurrency request headers are empty", new Object[0]);
        }
        this.isSessionActive = false;
        this.networkConnector = new ConcurrencyNetworkConnector(this.httpRequestConfig, configureUri(), this.networkConnectorListener);
        getHeartbeatInterval();
    }

    private void getHeartbeatInterval() {
        this.heartbeatTimerHandler.post(new Runnable() { // from class: com.brightcove.player.concurrency.DefaultConcurrencyHandler$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m151x3b5c04ce();
            }
        });
    }

    /* renamed from: lambda$getHeartbeatInterval$0$com-brightcove-player-concurrency-DefaultConcurrencyHandler */
    /* synthetic */ void m151x3b5c04ce() {
        try {
            this.networkConnector.sendHeartbeat();
        } catch (Exception e) {
            Log.m205i(TAG, "An error occurred sending the concurrency heartbeat request: " + e.toString(), new Object[0]);
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRealHeartbeat() {
        if (this.isHeartbeatActive) {
            return;
        }
        this.heartbeatTimerHandler.removeCallbacksAndMessages(null);
        this.heartbeatTimerHandler.postDelayed(this.heartbeatTimerRunnable, this.heartbeatPeriodMs);
        this.isHeartbeatActive = true;
    }

    boolean isHeartbeatActive() {
        return this.isHeartbeatActive;
    }

    void stopHeartbeat() {
        Handler handler = this.heartbeatTimerHandler;
        if (handler == null || !this.isHeartbeatActive) {
            return;
        }
        handler.removeCallbacksAndMessages(null);
        this.isHeartbeatActive = false;
        retryLimitCounter = 0;
    }

    void finishSession() {
        try {
            ConcurrencyNetworkConnector concurrencyNetworkConnector = this.networkConnector;
            if (concurrencyNetworkConnector == null || !this.isSessionActive) {
                return;
            }
            concurrencyNetworkConnector.stopSession();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private URI configureUri() {
        return URI.create((this.heartbeatUriBase + HEARTBEAT_SESSIONS_URL_PATH).replace(ACCOUNT_ID_HEARTBEAT_PATH_KEY, this.accountId));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHeartbeatPeriod(long j) {
        this.heartbeatPeriodMs = j;
    }

    private void setHeartbeatUri(String str) {
        this.heartbeatUriBase = str;
    }

    void setRequestHeaders(Map<String, String> map) {
        this.httpRequestConfig.getRequestHeaders().putAll(map);
        this.accountId = map.get(ConcurrencyClient.HEARTBEAT_ACCOUNTID_HEADER_KEY);
    }

    void requestActiveSessions() {
        try {
            this.networkConnector.getActiveSessions();
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runRetryProcess(RetryListener retryListener) {
        int i = retryLimitCounter + 1;
        retryLimitCounter = i;
        if (i == 1) {
            this.heartbeatPeriodMs = 60000L;
            startRealHeartbeat();
        } else if (i > 3) {
            stopHeartbeat();
            retryListener.onRetryFinished();
        }
    }

    final HttpRequestConfig getHttpRequestConfig() {
        return this.httpRequestConfig;
    }
}
