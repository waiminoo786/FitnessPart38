package com.brightcove.player.concurrency;

import android.os.AsyncTask;
import com.brightcove.player.concurrency.ConcurrencyNetworkConnector;
import com.brightcove.player.network.HttpRequestConfig;
import com.brightcove.player.network.HttpResponse;
import com.brightcove.player.network.HttpService;
import com.transistorsoft.locationmanager.adapter.TSConfig;
import java.net.URI;

/* loaded from: classes2.dex */
public abstract class HeartbeatTask extends AsyncTask<URI, Void, HttpResponse> {
    protected final HttpRequestConfig httpRequestConfig;
    protected final HttpService httpService = new HttpService(TSConfig.DEFAULT_HTTP_TIMEOUT, TSConfig.DEFAULT_HTTP_TIMEOUT);
    protected final ConcurrencyNetworkConnector.HeartbeatListener listener;

    public HeartbeatTask(HttpRequestConfig httpRequestConfig, ConcurrencyNetworkConnector.HeartbeatListener heartbeatListener) {
        this.httpRequestConfig = httpRequestConfig;
        this.listener = heartbeatListener;
    }
}
