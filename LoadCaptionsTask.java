package com.brightcove.player.captioning.tasks;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.AsyncTask;
import android.util.Log;
import com.brightcove.player.captioning.TTMLParser;
import com.brightcove.player.captioning.WebVTTParser;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Component;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.event.RegisteringEventEmitter;
import com.brightcove.player.model.CaptionType;
import com.brightcove.player.model.TTMLDocument;
import com.brightcove.player.model.WebVTTDocument;
import com.google.firebase.perf.network.FirebasePerfUrlConnection;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.HashMap;
import org.xmlpull.v1.XmlPullParserException;

@Emits(events = {EventType.DID_LOAD_CLOSED_CAPTIONS, EventType.CLOSED_CAPTIONING_ERROR})
@ListensFor(events = {})
/* loaded from: classes2.dex */
public class LoadCaptionsTask extends AsyncTask<Uri, Void, Void> implements Component {
    private static final String ANDROID_RESOURCE_PROTOCOL = "android.resource://";
    private static final String HTTPS_PROTOCOL = "https://";
    private static final String HTTP_PROTOCOL = "http://";
    private static final String TAG = "LoadCaptionsTask";
    private CaptionType captionType;
    private ContentResolver contentResolver;
    private TTMLDocument currentTTMLDocument;
    private WebVTTDocument currentWebVTTDocument;
    private EventEmitter eventEmitter;
    private String lastError;
    private Exception lastException;

    public interface ResponseStreamListener {
        void onStreamReady(InputStream inputStream) throws Exception;
    }

    public LoadCaptionsTask(EventEmitter eventEmitter, ContentResolver contentResolver, CaptionType captionType) {
        if (eventEmitter == null) {
            throw new IllegalArgumentException("must provide an EventEmitter");
        }
        this.eventEmitter = RegisteringEventEmitter.build(eventEmitter, LoadCaptionsTask.class);
        this.contentResolver = contentResolver;
        this.captionType = captionType;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public Void doInBackground(Uri... uriArr) {
        if (uriArr.length != 1 || uriArr[0] == null) {
            throw new IllegalArgumentException("must provide a single URI argument");
        }
        this.lastError = null;
        int i = C12491.$SwitchMap$com$brightcove$player$model$CaptionType[this.captionType.ordinal()];
        if (i == 1 || i == 2 || i == 3) {
            try {
                doGetRequestAsStream(uriArr[0], new ResponseStreamListener() { // from class: com.brightcove.player.captioning.tasks.LoadCaptionsTask$$ExternalSyntheticLambda0
                    @Override // com.brightcove.player.captioning.tasks.LoadCaptionsTask.ResponseStreamListener
                    public final void onStreamReady(InputStream inputStream) throws Exception {
                        this.f$0.m138xd29a92b(inputStream);
                    }
                });
            } catch (IOException e) {
                this.lastError = "exception while issuing HTTP request";
                this.lastException = e;
                cancel(true);
            } catch (Exception e2) {
                this.lastError = "unexpected exception parsing WebVTT response";
                this.lastException = e2;
                cancel(true);
            }
        } else if (i == 4) {
            try {
                doGetRequestAsStream(uriArr[0], new ResponseStreamListener() { // from class: com.brightcove.player.captioning.tasks.LoadCaptionsTask$$ExternalSyntheticLambda1
                    @Override // com.brightcove.player.captioning.tasks.LoadCaptionsTask.ResponseStreamListener
                    public final void onStreamReady(InputStream inputStream) throws Exception {
                        this.f$0.m139x32bdb22c(inputStream);
                    }
                });
            } catch (IOException e3) {
                this.lastError = "exception while issuing HTTP request";
                this.lastException = e3;
                cancel(true);
            } catch (XmlPullParserException e4) {
                this.lastError = "exception parsing DFXP TTML response";
                this.lastException = e4;
                cancel(true);
            } catch (Exception e5) {
                this.lastError = "unexpected exception parsing DFXP TTML response";
                this.lastException = e5;
                cancel(true);
            }
        } else {
            Log.e(TAG, "Unexpected captions type: " + this.captionType);
        }
        return null;
    }

    /* renamed from: com.brightcove.player.captioning.tasks.LoadCaptionsTask$1 */
    static /* synthetic */ class C12491 {
        static final /* synthetic */ int[] $SwitchMap$com$brightcove$player$model$CaptionType;

        static {
            int[] iArr = new int[CaptionType.values().length];
            $SwitchMap$com$brightcove$player$model$CaptionType = iArr;
            try {
                iArr[CaptionType.WEBVTT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$CaptionType[CaptionType.CEA608.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$CaptionType[CaptionType.CEA708.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$CaptionType[CaptionType.TTML.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    /* renamed from: lambda$doInBackground$0$com-brightcove-player-captioning-tasks-LoadCaptionsTask */
    /* synthetic */ void m138xd29a92b(InputStream inputStream) throws Exception {
        this.currentWebVTTDocument = WebVTTParser.parse(inputStream, "UTF-8");
    }

    /* renamed from: lambda$doInBackground$1$com-brightcove-player-captioning-tasks-LoadCaptionsTask */
    /* synthetic */ void m139x32bdb22c(InputStream inputStream) throws Exception {
        this.currentTTMLDocument = TTMLParser.parseXml(inputStream, null);
    }

    private void doGetRequestAsStream(Uri uri, ResponseStreamListener responseStreamListener) throws Exception {
        Throwable th;
        HttpURLConnection httpURLConnection;
        if (!uri.toString().startsWith(HTTP_PROTOCOL) && !uri.toString().startsWith(HTTPS_PROTOCOL) && !uri.toString().startsWith(ANDROID_RESOURCE_PROTOCOL)) {
            throw new IllegalArgumentException("Invalid Uri: " + uri);
        }
        if (responseStreamListener == null) {
            throw new NullPointerException("Listener object was null");
        }
        try {
            responseStreamListener.onStreamReady(this.contentResolver.openInputStream(uri));
        } catch (FileNotFoundException unused) {
            URL url = new URI(uri.toString()).toURL();
            Log.d(TAG, "issuing GET request: " + url.toString());
            try {
                httpURLConnection = (HttpURLConnection) ((URLConnection) FirebasePerfUrlConnection.instrument(url.openConnection()));
            } catch (Throwable th2) {
                th = th2;
                httpURLConnection = null;
            }
            try {
                responseStreamListener.onStreamReady(httpURLConnection.getInputStream());
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
            } catch (Throwable th3) {
                th = th3;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(Void r3) {
        WebVTTDocument webVTTDocument;
        HashMap map = new HashMap();
        if (this.captionType == CaptionType.TTML) {
            TTMLDocument tTMLDocument = this.currentTTMLDocument;
            if (tTMLDocument != null) {
                map.put(AbstractEvent.TTML_DOCUMENT, tTMLDocument);
            }
        } else if (this.captionType == CaptionType.WEBVTT && (webVTTDocument = this.currentWebVTTDocument) != null) {
            map.put(AbstractEvent.WEBVTT_DOCUMENT, webVTTDocument);
        }
        this.eventEmitter.emit(EventType.DID_LOAD_CLOSED_CAPTIONS, map);
    }

    @Override // android.os.AsyncTask
    protected void onCancelled() {
        String str = this.lastError;
        if (str != null) {
            emitErrorMessage(str);
        }
    }

    private void emitErrorMessage(String str) {
        Log.e(TAG, str, this.lastException);
        HashMap map = new HashMap();
        map.put("errorMessage", str);
        Exception exc = this.lastException;
        if (exc != null) {
            map.put("error", exc);
        }
        this.eventEmitter.emit(EventType.CLOSED_CAPTIONING_ERROR, map);
    }
}
