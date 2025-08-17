package com.brightcove.player.analytics;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Component;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.model.BrightcoveError;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.LayoutUtil;
import com.brightcove.player.util.NumberUtil;
import com.google.android.exoplayer2.source.rtsp.SessionDescription;
import com.google.android.material.timepicker.TimeModel;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.net.URI;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Emits(events = {EventType.ACCOUNT, EventType.ANALYTICS_METRICS_REQUEST, EventType.DID_SET_ANALYTICS_BASE_PARAMS, "error"})
@ListensFor(events = {EventType.ACCOUNT, EventType.ACTIVITY_STARTED, EventType.ACTIVITY_STOPPED, EventType.ACTIVITY_DESTROYED, EventType.AD_BREAK_STARTED, EventType.AD_BREAK_COMPLETED, EventType.AD_PROGRESS, EventType.ADD_ANALYTICS_BASE_PARAMS, EventType.ANALYTICS_CATALOG_REQUEST, EventType.ANALYTICS_CATALOG_RESPONSE, EventType.ANALYTICS_VIDEO_ENGAGEMENT, EventType.BUFFERING_COMPLETED, EventType.BUFFERING_STARTED, EventType.COMPLETED, EventType.DID_PAUSE, EventType.DID_PLAY, EventType.DID_SEEK_TO, EventType.DID_SET_VIDEO, "error", EventType.FRAGMENT_STARTED, EventType.FRAGMENT_STOPPED, EventType.FRAGMENT_DESTROYED, "play", "progress", EventType.SET_ANALYTICS_BASE_PARAMS, "version", EventType.VIDEO_DURATION_CHANGED, EventType.VIDEO_SIZE_KNOWN, EventType.WILL_CHANGE_VIDEO, EventType.VIDEO_DOWNLOAD_STARTED, EventType.VIDEO_DOWNLOAD_COMPLETED, EventType.VIDEO_DOWNLOAD_CANCELLED, EventType.VIDEO_DOWNLOAD_FAILED})
/* loaded from: classes2.dex */
public class Analytics extends AbstractComponent {
    private static final String DEVICE_OS = "android";
    private static final String DOMAIN = "videocloud";
    private static final int ENGAGEMENT_PERIOD_MS = 10000;
    public static final String TAG = "Analytics";
    private static final int VALUE_NOT_FOUND = -1;
    private static String userAgentDeviceType;
    private String account;
    private long adEndTime;
    private long adProgressTime;
    private long adStartTime;
    private final IAnalyticsErrorListener analyticsErrorListener;
    private final Map<String, String> baseParams;
    private Context context;
    public String destination;
    private String deviceType;
    private long duration;
    private long elapsedRebufferingMs;
    private long endTime;
    private long forwardBufferSeconds;
    private boolean hasStarted;
    private boolean hasTimerStarted;
    private long initiateDataLoadTime;
    private boolean isAdPlaying;
    private boolean isBuffering;
    private boolean isPaused;
    private long liveWindowDuration;
    private int measuredBps;
    private String platform;
    private String platformVersion;
    private int playerHeight;
    private int playerWidth;
    private int rebufferingCount;
    private long rebufferingMs;
    private int renditionHeight;
    private int renditionIndicatedBps;
    private String renditionMimeType;
    private String renditionUrl;
    private int renditionWidth;
    private final Map<String, String> requestParams;
    private String source;
    private long startTime;
    private Handler timerHandler;
    private Runnable timerRunnable;
    private Long totalMediaBytesTransferred;
    private boolean uniqueIdentifierEnabled;
    private boolean videoCompleted;
    private Event videoEngagementDataEvent;
    private long videoViewPlayableTime;
    private long videoViewStartTime;
    private long videoViewTime;

    public static class Fields {
        protected static final String ACCOUNT = "account";
        public static final String APPLICATION_ID = "application";
        public static final String BASE_PARAMS = "baseParams";
        protected static final String CATALOG_URL = "catalog_url";
        protected static final String DESTINATION = "destination";
        protected static final String DEVICE = "device";
        protected static final String DEVICE_CPU = "device_cpu";
        protected static final String DEVICE_HARDWARE = "device_hardware";
        protected static final String DEVICE_MANUFACTURER = "device_manufacturer";
        protected static final String DEVICE_MODEL = "device_model";
        protected static final String DEVICE_OS = "device_os";
        protected static final String DEVICE_OS_VERSION = "device_os_version";
        protected static final String DEVICE_PRODUCT = "device_product";
        protected static final String DEVICE_TYPE = "device_type";
        protected static final String DOMAIN = "domain";
        public static final String DOWNLOAD_CANCEL_TIME = "download_cancel_time";
        public static final String DOWNLOAD_COMPLETION_TIME = "download_completion_time";
        public static final String DOWNLOAD_FAILURE_TIME = "download_failure_time";
        public static final String DOWNLOAD_ID = "download_id";
        public static final String DOWNLOAD_REQUEST_TIME = "download_request_time";
        public static final String DOWNLOAD_SIZE = "file_size_bytes";
        protected static final String ERROR_CODE = "error_code";
        protected static final String ERROR_DESCRIPTION = "error_description";
        protected static final String EVENT = "event";
        protected static final String EVENT_AD_END = "ad_end";
        protected static final String EVENT_AD_START = "ad_start";
        protected static final String EVENT_CATALOG_REQUEST = "catalog_request";
        protected static final String EVENT_CATALOG_RESPONSE = "catalog_response";
        public static final String EVENT_DOWNLOAD_CANCEL = "video_download_cancellation";
        public static final String EVENT_DOWNLOAD_COMPLETE = "video_download_complete";
        public static final String EVENT_DOWNLOAD_FAIL = "video_download_error";
        protected static final String EVENT_DOWNLOAD_PREFIX = "video_download_";
        public static final String EVENT_DOWNLOAD_REQUESTED = "video_download_request";
        public static final String EVENT_DOWNLOAD_START = "video_download_start";
        protected static final String EVENT_ERROR = "error";
        protected static final String EVENT_PLAY_REQUEST = "play_request";
        protected static final String EVENT_VIDEO_COMPLETE = "video_complete";
        protected static final String EVENT_VIDEO_ENGAGEMENT = "video_engagement";
        protected static final String EVENT_VIDEO_IMPRESSION = "video_impression";
        protected static final String EVENT_VIDEO_VIEW = "video_view";
        protected static final String FORWARD_BUFFER_SECONDS = "forward_buffer_seconds";
        protected static final String LOAD_TIME_MS = "load_time_ms";
        protected static final String MEASURED_BPS = "measured_bps";
        protected static final String MEDIA_BYTES_TRANSFERRED = "media_bytes_transferred";
        protected static final String PLATFORM = "platform";
        protected static final String PLATFORM_VERSION = "platform_version";
        protected static final String PLAYER_HEIGHT = "player_height";
        protected static final String PLAYER_WIDTH = "player_width";
        protected static final String RANGE = "range";
        protected static final String REBUFFERING_COUNT = "rebuffering_count";
        protected static final String REBUFFERING_SECONDS = "rebuffering_seconds";
        protected static final String RENDITION_HEIGHT = "rendition_height";
        protected static final String RENDITION_INDICATED_BPS = "rendition_indicated_bps";
        protected static final String RENDITION_MIME_TYPE = "rendition_mime_type";
        protected static final String RENDITION_URL = "rendition_url";
        protected static final String RENDITION_WIDTH = "rendition_width";
        protected static final String RESPONSE_TIME_MS = "response_time_ms";
        protected static final String SESSION = "session";
        protected static final String SOURCE = "source";
        protected static final String START_TIME_MS = "start_time_ms";
        protected static final String TIME = "time";
        public static final String USER = "user";
        protected static final String VIDEO_DURATION = "video_duration";
        protected static final String VIDEO_ID = "video";
        protected static final String VIDEO_NAME = "video_name";
        protected static final String VIDEO_SECONDS_VIEWED = "video_seconds_viewed";
    }

    Map<String, String> getRequestParams() {
        return this.requestParams;
    }

    private static class Lazy {
        public static final String SESSION_KEY = UUID.randomUUID().toString();

        private Lazy() {
        }
    }

    public static String getSessionKey() {
        return Lazy.SESSION_KEY;
    }

    public Analytics(EventEmitter eventEmitter, Context context) {
        this(eventEmitter, context, Analytics.class);
    }

    protected Analytics(EventEmitter eventEmitter, Context context, Class<? extends Component> cls) {
        super(eventEmitter, cls);
        this.baseParams = new HashMap();
        this.requestParams = new HashMap();
        this.platform = "android-native-sdk";
        this.uniqueIdentifierEnabled = true;
        this.analyticsErrorListener = new IAnalyticsErrorListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda14
            @Override // com.brightcove.player.analytics.IAnalyticsErrorListener
            public final void onAnalyticsError(Throwable th) {
                this.f$0.m6094lambda$new$22$combrightcoveplayeranalyticsAnalytics(th);
            }
        };
        this.context = context;
        setDestination(context);
        initializeEvents();
        this.deviceType = getDeviceType(context);
    }

    public String getAccount() {
        return this.account;
    }

    boolean getVideoCompleted() {
        return this.videoCompleted;
    }

    public void setAccount(String str) {
        this.account = str;
        HashMap map = new HashMap();
        map.put("value", str);
        this.eventEmitter.emit(EventType.ACCOUNT, map);
    }

    public void setDestination(String str) {
        this.destination = str;
        Uri uri = Uri.parse(str);
        if (uri.getScheme() == null) {
            Log.e(TAG, "Invalid destination (a scheme is required): " + str);
        }
        if (uri.getAuthority() == null) {
            Log.e(TAG, "Invalid destination (an authority is required): " + str);
        }
    }

    private void setDestination(Context context) {
        Context applicationContext;
        PackageManager packageManager;
        if (context == null || (applicationContext = context.getApplicationContext()) == null || (packageManager = applicationContext.getPackageManager()) == null) {
            return;
        }
        try {
            setDestination("bcsdk://" + ((String) packageManager.getApplicationLabel(packageManager.getApplicationInfo(context.getPackageName(), 0))) + "/" + context.getClass().getPackage().getName());
        } catch (PackageManager.NameNotFoundException unused) {
            Log.w(TAG, "No application name found.");
        }
    }

    public void setSource(String str) {
        this.source = str;
        Uri uri = Uri.parse(str);
        if (uri.getScheme() == null) {
            Log.e(TAG, "Invalid source (a scheme is required): " + str);
        }
        if (uri.getAuthority() == null) {
            Log.e(TAG, "Invalid source (an authority is required): " + str);
        }
    }

    private void initializeEvents() {
        this.eventEmitter.mo198on(EventType.ADD_ANALYTICS_BASE_PARAMS, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Map map = (Map) event.properties.get(Fields.BASE_PARAMS);
                if (map != null) {
                    Analytics.this.baseParams.putAll(map);
                }
                Analytics.this.emitDidSetEvent();
            }
        });
        this.eventEmitter.mo198on(EventType.SET_ANALYTICS_BASE_PARAMS, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.2
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Map map = (Map) event.properties.get(Fields.BASE_PARAMS);
                if (map != null) {
                    Analytics.this.baseParams.clear();
                    Analytics.this.baseParams.putAll(map);
                }
                Analytics.this.emitDidSetEvent();
            }
        });
        this.eventEmitter.mo198on("play", new EventListener() { // from class: com.brightcove.player.analytics.Analytics.3
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Video video = (Video) event.getProperties().get("video");
                if (video != null) {
                    Analytics analytics = Analytics.this;
                    analytics.duration = analytics.maybeGetVideoDurationFromEventVideoObject(video);
                }
                if (Analytics.this.hasStarted) {
                    return;
                }
                Analytics.this.videoViewStartTime = System.currentTimeMillis();
                Analytics.this.sendVideoAnalyticsRequest(event, "play_request", null);
            }
        });
        this.eventEmitter.mo198on(EventType.DID_PLAY, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m112x96f2494d(event);
            }
        });
        this.eventEmitter.mo198on(EventType.DID_PAUSE, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda2
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m113x7c33b80e(event);
            }
        });
        this.eventEmitter.mo198on(EventType.DID_SET_VIDEO, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda5
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m124x617526cf(event);
            }
        });
        this.eventEmitter.mo198on(EventType.ANALYTICS_CATALOG_REQUEST, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda6
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m127x46b69590(event);
            }
        });
        this.eventEmitter.mo198on(EventType.ANALYTICS_CATALOG_RESPONSE, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda7
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m128x2bf80451(event);
            }
        });
        this.eventEmitter.mo198on(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.4
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Video video = (Video) event.properties.get(AbstractEvent.CURRENT_VIDEO);
                if (video != null && Analytics.this.endTime - Analytics.this.startTime > 0) {
                    event.properties.put("video", video);
                    Analytics analytics = Analytics.this;
                    analytics.sendVideoEngagementRequest(event, analytics.startTime, Analytics.this.endTime);
                }
                Video video2 = (Video) event.properties.get(AbstractEvent.NEXT_VIDEO);
                if (video2 != null) {
                    event.properties.put("video", video2);
                    Analytics analytics2 = Analytics.this;
                    analytics2.duration = analytics2.maybeGetVideoDurationFromEventVideoObject(video2);
                    Analytics.this.sendVideoAnalyticsRequest(event, "video_impression", null);
                    event.properties.remove("video");
                }
                Analytics analytics3 = Analytics.this;
                analytics3.endTime = 0L;
                analytics3.startTime = 0L;
                analytics3.duration = 0L;
                Analytics.this.hasStarted = false;
                Analytics.this.videoCompleted = false;
                Analytics analytics4 = Analytics.this;
                analytics4.videoViewPlayableTime = 0L;
                analytics4.videoViewStartTime = 0L;
                analytics4.videoViewTime = 0L;
                Analytics analytics5 = Analytics.this;
                analytics5.initiateDataLoadTime = 0L;
                analytics5.adEndTime = 0L;
                analytics5.adProgressTime = 0L;
                analytics5.adStartTime = 0L;
                Analytics analytics6 = Analytics.this;
                analytics6.renditionMimeType = "";
                analytics6.renditionUrl = "";
                Analytics analytics7 = Analytics.this;
                analytics7.measuredBps = 0;
                analytics7.renditionIndicatedBps = 0;
                Analytics analytics8 = Analytics.this;
                analytics8.renditionWidth = 0;
                analytics8.renditionHeight = 0;
                Analytics.this.totalMediaBytesTransferred = null;
                Analytics analytics9 = Analytics.this;
                analytics9.rebufferingCount = 0;
                long j = 0;
                analytics9.elapsedRebufferingMs = j;
                analytics9.rebufferingMs = j;
                Analytics analytics10 = Analytics.this;
                analytics10.playerWidth = 0;
                analytics10.playerHeight = 0;
                Analytics.this.forwardBufferSeconds = 0L;
            }
        });
        this.eventEmitter.mo198on(EventType.DID_SEEK_TO, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.5
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                long integerProperty;
                if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                }
                if (integerProperty <= 0 || integerProperty - Analytics.this.endTime <= 1000) {
                    return;
                }
                Analytics analytics = Analytics.this;
                analytics.sendVideoEngagementRequest(event, analytics.startTime, Analytics.this.endTime);
                Analytics analytics2 = Analytics.this;
                analytics2.endTime = integerProperty;
                analytics2.startTime = integerProperty;
                Analytics analytics3 = Analytics.this;
                analytics3.rebufferingCount = 0;
                long j = 0;
                analytics3.elapsedRebufferingMs = j;
                analytics3.rebufferingMs = j;
            }
        });
        this.eventEmitter.mo198on("progress", new EventListener() { // from class: com.brightcove.player.analytics.Analytics.6
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                long integerProperty;
                long integerProperty2;
                Video video = (Video) event.properties.get("video");
                if (event.properties.containsKey(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION);
                }
                if (integerProperty == -1) {
                    if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                        integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                    } else {
                        integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                    }
                }
                Analytics analytics = Analytics.this;
                if (event.properties.containsKey("durationLong")) {
                    integerProperty2 = event.getLongProperty("durationLong");
                } else {
                    integerProperty2 = event.getIntegerProperty("duration");
                }
                analytics.duration = integerProperty2;
                if (event.properties.containsKey(AbstractEvent.FORWARD_BUFFER_SECONDS)) {
                    Analytics.this.forwardBufferSeconds = event.getLongProperty(AbstractEvent.FORWARD_BUFFER_SECONDS);
                }
                if (integerProperty >= 0) {
                    if (Math.abs(Analytics.this.endTime - integerProperty) > 5000) {
                        Analytics analytics2 = Analytics.this;
                        analytics2.endTime = integerProperty;
                        analytics2.startTime = integerProperty;
                        return;
                    }
                    Analytics.this.videoEngagementDataEvent = event;
                    if (Analytics.this.endTime - Analytics.this.startTime >= 10000) {
                        Analytics analytics3 = Analytics.this;
                        analytics3.startTime = analytics3.endTime;
                    }
                    Analytics.this.endTime = integerProperty;
                    if (Analytics.this.hasStarted || video == null || Analytics.this.endTime == 0) {
                        return;
                    }
                    Analytics.this.videoViewTime = System.currentTimeMillis();
                    long j = Analytics.this.initiateDataLoadTime != 0 ? Analytics.this.videoViewPlayableTime - Analytics.this.initiateDataLoadTime : 0L;
                    Analytics.this.startVideoEngagementTimer();
                    Analytics.this.hasStarted = true;
                    if (Analytics.this.adEndTime == 0) {
                        Analytics analytics4 = Analytics.this;
                        analytics4.adEndTime = analytics4.adProgressTime;
                    }
                    if (Analytics.this.videoViewStartTime == 0) {
                        Log.e(Analytics.TAG, "videoViewStartTime is 0");
                    } else if (Analytics.this.adStartTime != 0 && Analytics.this.adEndTime == 0) {
                        Log.e(Analytics.TAG, "adEndTime and adProgressTime are 0.");
                    } else {
                        Analytics.this.sendVideoViewRequest(event, j, (Analytics.this.videoViewTime - Analytics.this.videoViewStartTime) - (Analytics.this.adEndTime - Analytics.this.adStartTime));
                    }
                }
            }
        });
        this.eventEmitter.mo198on(EventType.COMPLETED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.7
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                long integerProperty;
                if (event.properties.containsKey(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION);
                }
                if (integerProperty == -1) {
                    if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                        integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                    } else {
                        integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                    }
                }
                if (integerProperty >= 0) {
                    Analytics.this.endTime = integerProperty;
                    Analytics analytics = Analytics.this;
                    analytics.sendVideoEngagementRequest(event, analytics.startTime, Analytics.this.endTime);
                    Analytics analytics2 = Analytics.this;
                    analytics2.startTime = analytics2.endTime;
                    Analytics.this.sendVideoAnalyticsRequest(event, "video_complete", null);
                    Analytics.this.stopVideoEngagementTimer();
                    Analytics.this.videoCompleted = true;
                }
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics.8
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Video video = (Video) event.getProperties().get("video");
                long jMaybeGetVideoDurationFromEventVideoObject = video != null ? Analytics.this.maybeGetVideoDurationFromEventVideoObject(video) : 0L;
                Analytics.this.liveWindowDuration = event.properties.containsKey(AbstractEvent.LIVE_WINDOW_DURATION_LONG) ? event.getLongProperty(AbstractEvent.LIVE_WINDOW_DURATION_LONG) : -1L;
                if (jMaybeGetVideoDurationFromEventVideoObject >= 0) {
                    Analytics.this.duration = jMaybeGetVideoDurationFromEventVideoObject;
                }
            }
        });
        this.eventEmitter.mo198on(EventType.AD_BREAK_STARTED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda8
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m129x11397312(event);
            }
        });
        this.eventEmitter.mo198on(EventType.AD_PROGRESS, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda9
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m130xf67ae1d3(event);
            }
        });
        this.eventEmitter.mo198on(EventType.AD_BREAK_COMPLETED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda10
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m131xdbbc5094(event);
            }
        });
        this.eventEmitter.mo198on("version", new EventListener() { // from class: com.brightcove.player.analytics.Analytics.9
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Analytics.this.platformVersion = (String) event.properties.get(AbstractEvent.BUILD_VERSION);
            }
        });
        this.eventEmitter.mo198on(EventType.ANALYTICS_VIDEO_ENGAGEMENT, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda12
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m132xc0fdbf55(event);
            }
        });
        this.eventEmitter.mo198on(EventType.BUFFERING_STARTED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda13
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m133xa63f2e16(event);
            }
        });
        this.eventEmitter.mo198on(EventType.BUFFERING_COMPLETED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda11
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m114x35e14ff8(event);
            }
        });
        this.eventEmitter.mo198on(EventType.ACCOUNT, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda15
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m115x1b22beb9(event);
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_SIZE_KNOWN, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda16
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m116x642d7a(event);
            }
        });
        this.eventEmitter.mo198on(EventType.ACTIVITY_STOPPED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda17
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m117xe5a59c3b(event);
            }
        });
        this.eventEmitter.mo198on(EventType.ACTIVITY_STARTED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda18
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m118xcae70afc(event);
            }
        });
        this.eventEmitter.mo198on(EventType.FRAGMENT_STOPPED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda19
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m119xb02879bd(event);
            }
        });
        this.eventEmitter.mo198on(EventType.FRAGMENT_STARTED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda20
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m120x9569e87e(event);
            }
        });
        this.eventEmitter.mo198on("error", new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda21
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m121x7aab573f(event);
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_DOWNLOAD_STARTED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda22
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m122x5fecc600(event);
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_DOWNLOAD_COMPLETED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m123x452e34c1(event);
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_DOWNLOAD_CANCELLED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda3
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m125xf8cdb957(event);
            }
        });
        this.eventEmitter.mo198on(EventType.VIDEO_DOWNLOAD_FAILED, new EventListener() { // from class: com.brightcove.player.analytics.Analytics$$ExternalSyntheticLambda4
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m126xde0f2818(event);
            }
        });
    }

    /* renamed from: lambda$initializeEvents$0$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m112x96f2494d(Event event) {
        if (this.isPaused) {
            startVideoEngagementTimer();
            this.isPaused = false;
        }
    }

    /* renamed from: lambda$initializeEvents$1$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m113x7c33b80e(Event event) {
        if (this.isAdPlaying) {
            return;
        }
        stopVideoEngagementTimer();
        sendVideoEngagementRequest(event, this.startTime, this.endTime);
        this.startTime = this.endTime;
        this.isPaused = true;
    }

    /* renamed from: lambda$initializeEvents$2$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m124x617526cf(Event event) {
        this.videoViewPlayableTime = System.currentTimeMillis();
    }

    /* renamed from: lambda$initializeEvents$3$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m127x46b69590(Event event) {
        URI uri = (URI) event.properties.get(AbstractEvent.CATALOG_URL);
        HashMap map = new HashMap();
        map.put("catalog_url", uri.toString());
        sendVideoAnalyticsRequest(event, "catalog_request", map);
    }

    /* renamed from: lambda$initializeEvents$4$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m128x2bf80451(Event event) {
        URI uri = (URI) event.properties.get(AbstractEvent.CATALOG_URL);
        long jLongValue = ((Long) event.properties.get(AbstractEvent.RESPONSE_TIME_MS)).longValue();
        HashMap map = new HashMap();
        map.put("catalog_url", uri.toString());
        map.put("response_time_ms", Long.toString(jLongValue));
        sendVideoAnalyticsRequest(event, "catalog_response", map);
        this.initiateDataLoadTime = System.currentTimeMillis();
    }

    /* renamed from: lambda$initializeEvents$5$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m129x11397312(Event event) {
        this.adStartTime = System.currentTimeMillis();
        sendVideoAnalyticsRequest(event, "ad_start", null);
        stopVideoEngagementTimer();
        sendVideoEngagementRequest(event, this.startTime, this.endTime);
        this.isAdPlaying = true;
        this.startTime = this.endTime;
    }

    /* renamed from: lambda$initializeEvents$6$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m130xf67ae1d3(Event event) {
        this.adProgressTime = System.currentTimeMillis();
    }

    /* renamed from: lambda$initializeEvents$7$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m131xdbbc5094(Event event) {
        this.adEndTime = System.currentTimeMillis();
        sendVideoAnalyticsRequest(event, "ad_end", null);
        startVideoEngagementTimer();
        this.isAdPlaying = false;
        if (this.videoCompleted) {
            stopVideoEngagementTimer();
            this.videoCompleted = false;
        }
    }

    /* renamed from: lambda$initializeEvents$8$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m132xc0fdbf55(Event event) {
        if (event.properties.containsKey(AbstractEvent.RENDITION_URL)) {
            this.renditionUrl = (String) event.properties.get(AbstractEvent.RENDITION_URL);
        }
        if (event.properties.containsKey(AbstractEvent.RENDITION_INDICATED_BPS)) {
            this.renditionIndicatedBps = event.getIntegerProperty(AbstractEvent.RENDITION_INDICATED_BPS);
        }
        if (event.properties.containsKey(AbstractEvent.RENDITION_MIME_TYPE)) {
            this.renditionMimeType = (String) event.properties.get(AbstractEvent.RENDITION_MIME_TYPE);
        }
        if (event.properties.containsKey(AbstractEvent.RENDITION_HEIGHT)) {
            this.renditionHeight = event.getIntegerProperty(AbstractEvent.RENDITION_HEIGHT);
        }
        if (event.properties.containsKey(AbstractEvent.RENDITION_WIDTH)) {
            this.renditionWidth = event.getIntegerProperty(AbstractEvent.RENDITION_WIDTH);
        }
        if (event.properties.containsKey(AbstractEvent.FORWARD_BUFFER_SECONDS)) {
            this.forwardBufferSeconds = event.getLongProperty(AbstractEvent.FORWARD_BUFFER_SECONDS);
        }
        if (event.properties.containsKey(AbstractEvent.MEASURED_BPS)) {
            this.measuredBps = event.getIntegerProperty(AbstractEvent.MEASURED_BPS);
        }
        if (event.properties.containsKey(AbstractEvent.MEDIA_BYTES_TRANSFERRED)) {
            this.totalMediaBytesTransferred = Long.valueOf(Convert.toLong(event.properties.get(AbstractEvent.MEDIA_BYTES_TRANSFERRED)));
        } else {
            this.totalMediaBytesTransferred = null;
        }
    }

    /* renamed from: lambda$initializeEvents$9$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m133xa63f2e16(Event event) {
        this.rebufferingCount++;
        this.rebufferingMs = System.currentTimeMillis();
        this.isBuffering = true;
    }

    /* renamed from: lambda$initializeEvents$10$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m114x35e14ff8(Event event) {
        int i;
        if (this.rebufferingMs == 0) {
            Log.e(TAG, "Buffer complete without buffer start time!");
        } else {
            this.elapsedRebufferingMs += System.currentTimeMillis() - this.rebufferingMs;
        }
        if (this.elapsedRebufferingMs < 1000 && (i = this.rebufferingCount) > 0) {
            this.rebufferingCount = i - 1;
        }
        this.isBuffering = false;
    }

    /* renamed from: lambda$initializeEvents$11$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m115x1b22beb9(Event event) {
        this.account = (String) event.properties.get("value");
    }

    /* renamed from: lambda$initializeEvents$12$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m116x642d7a(Event event) {
        this.playerWidth = event.getIntegerProperty("width");
        this.playerHeight = event.getIntegerProperty("height");
    }

    /* renamed from: lambda$initializeEvents$13$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m117xe5a59c3b(Event event) {
        stopVideoEngagementTimer();
    }

    /* renamed from: lambda$initializeEvents$14$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m118xcae70afc(Event event) {
        startVideoEngagementTimer();
    }

    /* renamed from: lambda$initializeEvents$15$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m119xb02879bd(Event event) {
        stopVideoEngagementTimer();
    }

    /* renamed from: lambda$initializeEvents$16$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m120x9569e87e(Event event) {
        startVideoEngagementTimer();
    }

    /* renamed from: lambda$initializeEvents$17$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m121x7aab573f(Event event) {
        sendErrorRequest(event, (String) event.properties.get("errorCode"), (String) event.properties.get("errorMessage"));
    }

    /* renamed from: lambda$initializeEvents$18$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m122x5fecc600(Event event) {
        sendVideoDownloadAnalyticsRequest(event, Fields.EVENT_DOWNLOAD_REQUESTED);
    }

    /* renamed from: lambda$initializeEvents$19$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m123x452e34c1(Event event) {
        sendVideoDownloadAnalyticsRequest(event, Fields.EVENT_DOWNLOAD_COMPLETE);
    }

    /* renamed from: lambda$initializeEvents$20$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m125xf8cdb957(Event event) {
        sendVideoDownloadAnalyticsRequest(event, Fields.EVENT_DOWNLOAD_CANCEL);
    }

    /* renamed from: lambda$initializeEvents$21$com-brightcove-player-analytics-Analytics */
    /* synthetic */ void m126xde0f2818(Event event) {
        sendVideoDownloadAnalyticsRequest(event, Fields.EVENT_DOWNLOAD_FAIL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long maybeGetVideoDurationFromEventVideoObject(Video video) {
        Long l;
        if (video.getProperties().containsKey("durationLong") || video.getProperties().containsKey("duration")) {
            try {
                if (video.getProperties().get("durationLong") != null) {
                    l = (Long) video.getProperties().get("durationLong");
                } else {
                    l = (Long) video.getProperties().get("duration");
                }
                return l.longValue();
            } catch (NullPointerException | NumberFormatException unused) {
                Log.e(TAG, "Could not get a numeric duration property from the Video Object, returning 0");
            }
        }
        return 0L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendVideoEngagementRequest(Event event, long j, long j2) {
        long jCurrentTimeMillis;
        long jLongValue = j;
        if (jLongValue != 0) {
            jLongValue = Double.valueOf(Math.ceil(jLongValue / 1000.0d)).longValue();
        }
        long jLongValue2 = Double.valueOf(Math.floor(j2 / 1000.0d)).longValue();
        String str = TAG;
        Log.d(str, "sendVideoEngagementRequest: endTime: " + jLongValue2 + " startTime: " + jLongValue + " duration: " + this.duration);
        if (jLongValue2 >= jLongValue && jLongValue2 > 0) {
            long j3 = this.duration;
            if (j3 <= 0 || jLongValue2 <= j3) {
                int i = this.rebufferingCount;
                if (this.isBuffering) {
                    jCurrentTimeMillis = (System.currentTimeMillis() - this.rebufferingMs) / 1000;
                } else {
                    jCurrentTimeMillis = this.elapsedRebufferingMs / 1000;
                }
                HashMap map = new HashMap();
                if (jCurrentTimeMillis < 10) {
                    if (this.duration <= -1 || this.liveWindowDuration >= 0) {
                        map.put("video_seconds_viewed", String.format(Locale.US, TimeModel.NUMBER_FORMAT, Long.valueOf(jLongValue2 - jLongValue)));
                    } else {
                        if (jLongValue != 0) {
                            jLongValue = Double.valueOf(Math.ceil(jLongValue)).longValue();
                        }
                        long jLongValue3 = Double.valueOf(Math.floor(jLongValue2)).longValue();
                        if (jLongValue3 < jLongValue) {
                            Log.e(str, String.format(Locale.getDefault(), "sendVideoEngagementRequest data error, not sending this request: startTime: %d endTime: %d duration: %d", Long.valueOf(jLongValue), Long.valueOf(jLongValue3), Long.valueOf(this.duration)));
                            return;
                        }
                        map.put(SessionDescription.ATTR_RANGE, String.format(Locale.US, "%d..%d", Long.valueOf(jLongValue), Long.valueOf(jLongValue3)));
                    }
                }
                map.put("rendition_url", this.renditionUrl);
                map.put("rendition_indicated_bps", Integer.toString(this.renditionIndicatedBps));
                map.put("rendition_mime_type", this.renditionMimeType);
                map.put("rendition_height", Integer.toString(this.renditionHeight));
                map.put("rendition_width", Integer.toString(this.renditionWidth));
                map.put("rebuffering_seconds", Long.toString(jCurrentTimeMillis));
                map.put("rebuffering_count", Integer.toString(i));
                map.put("forward_buffer_seconds", Long.toString(this.forwardBufferSeconds));
                map.put("measured_bps", Integer.toString(this.measuredBps));
                map.put("player_width", Integer.toString(this.playerWidth));
                map.put("player_height", Integer.toString(this.playerHeight));
                Long l = this.totalMediaBytesTransferred;
                if (l != null) {
                    map.put("media_bytes_transferred", Convert.toString(l));
                }
                sendVideoAnalyticsRequest(event, "video_engagement", map);
                this.startTime = this.endTime;
                return;
            }
        }
        Log.e(str, String.format(Locale.getDefault(), "sendVideoEngagementRequest data error, not sending this request: startTime: %d endTime: %d duration: %d", Long.valueOf(jLongValue), Long.valueOf(jLongValue2), Long.valueOf(this.duration)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendVideoViewRequest(Event event, long j, long j2) {
        HashMap map = new HashMap();
        map.put("load_time_ms", String.format(Locale.US, TimeModel.NUMBER_FORMAT, Long.valueOf(j)));
        map.put("start_time_ms", String.format(Locale.US, TimeModel.NUMBER_FORMAT, Long.valueOf(j2)));
        sendVideoAnalyticsRequest(event, "video_view", map);
    }

    private void sendErrorRequest(Event event, String str, String str2) {
        HashMap map = new HashMap();
        if (str != null && !str.isEmpty()) {
            map.put(BrightcoveError.ERROR_CODE, str);
        }
        if (str2 != null && !str2.isEmpty()) {
            map.put("error_description", str2);
        }
        sendVideoAnalyticsRequest(event, "error", map);
    }

    private void sendVideoDownloadAnalyticsRequest(Event event, String str) {
        HashMap map = new HashMap();
        if (((Video) event.properties.get("video")) != null) {
            HashMap map2 = new HashMap(event.properties);
            if (map2.containsKey("errorCode")) {
                map.put(BrightcoveError.ERROR_CODE, Convert.toString(map2.remove("errorCode")));
            }
            if (map2.containsKey(AbstractEvent.RENDITION_URL)) {
                map.put("rendition_url", Convert.toString(map2.remove(AbstractEvent.RENDITION_URL)));
            }
            if (map2.containsKey(AbstractEvent.RENDITION_WIDTH)) {
                map.put("rendition_width", Convert.toString(map2.remove(AbstractEvent.RENDITION_WIDTH)));
            }
            if (map2.containsKey(AbstractEvent.RENDITION_HEIGHT)) {
                map.put("rendition_height", Convert.toString(map2.remove(AbstractEvent.RENDITION_HEIGHT)));
            }
            if (map2.containsKey(AbstractEvent.RENDITION_MIME_TYPE)) {
                map.put("rendition_mime_type", Convert.toString(map2.remove(AbstractEvent.RENDITION_MIME_TYPE)));
            }
            if (map2.containsKey(AbstractEvent.RENDITION_INDICATED_BPS)) {
                map.put("rendition_indicated_bps", Convert.toString(map2.remove(AbstractEvent.RENDITION_INDICATED_BPS)));
            }
            for (Map.Entry entry : map2.entrySet()) {
                map.put((String) entry.getKey(), Convert.toString(entry.getValue()));
            }
        }
        sendVideoAnalyticsRequest(event, str, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendVideoAnalyticsRequest(Event event, String str, Map<String, String> map) {
        String stringProperty;
        if (map == null) {
            map = new HashMap<>();
        }
        Video video = (Video) event.properties.get("video");
        if (video != null) {
            String id = video.getId();
            if (!id.isEmpty()) {
                map.put("video", id);
            }
            if (this.account == null && (stringProperty = video.getStringProperty(Video.Fields.PUBLISHER_ID)) != null && !stringProperty.isEmpty()) {
                setAccount(stringProperty);
            }
        }
        String str2 = this.account;
        if (str2 != null) {
            map.put(EventType.ACCOUNT, str2);
            sendAnalyticsRequest(event, str, map);
        } else {
            Log.e(TAG, "The account id must be sent with every analytics request.");
        }
    }

    /* renamed from: lambda$new$22$com-brightcove-player-analytics-Analytics, reason: not valid java name */
    /* synthetic */ void m6094lambda$new$22$combrightcoveplayeranalyticsAnalytics(Throwable th) {
        this.eventEmitter.emit("error", Collections.singletonMap("error", th));
    }

    protected Map<String, String> sendAnalyticsRequest(Event event, String str, Map<String, String> map) {
        HashMap map2 = new HashMap();
        map2.putAll(this.baseParams);
        if (map != null) {
            map2.putAll(map);
        }
        Video video = (Video) event.properties.get("video");
        if (video != null) {
            if (video.getId() != null) {
                String stringProperty = video.getStringProperty("name");
                if (!TextUtils.isEmpty(stringProperty)) {
                    map2.put("video_name", stringProperty);
                }
            }
            UUID downloadId = video.getDownloadId();
            if (downloadId != null && !map2.containsKey(Fields.DOWNLOAD_ID)) {
                map2.put(Fields.DOWNLOAD_ID, downloadId.toString());
            }
        }
        if (this.duration > 0 && this.liveWindowDuration <= 0) {
            map2.put("video_duration", "" + (this.duration / 1000));
        }
        map2.put("session", getSessionKey());
        map2.put("domain", DOMAIN);
        map2.put("device_os", "android");
        map2.put("device_type", this.deviceType);
        map2.put("device_os_version", Build.VERSION.RELEASE);
        map2.put("device_cpu", getFirstSupportedAbi());
        map2.put("device", Build.DEVICE);
        map2.put("device_hardware", Build.HARDWARE);
        map2.put("device_manufacturer", Build.MANUFACTURER);
        map2.put("device_model", Build.MODEL);
        map2.put("device_product", Build.PRODUCT);
        map2.put("time", "" + new Date().getTime());
        map2.put("platform", this.platform);
        map2.put("platform_version", this.platformVersion);
        String str2 = this.destination;
        if (str2 != null) {
            map2.put(FirebaseAnalytics.Param.DESTINATION, str2);
        }
        String str3 = this.source;
        if (str3 != null) {
            map2.put("source", str3);
        }
        if (this.uniqueIdentifierEnabled) {
            if (((String) map2.get(Fields.USER)) == null) {
                map2.put(Fields.USER, Settings.Secure.getString(this.context.getContentResolver(), "android_id"));
            }
        } else {
            map2.remove(Fields.USER);
        }
        if (((String) map2.get("application")) == null) {
            map2.remove("application");
        }
        AnalyticsClient.getInstance(this.context).publish(AbstractAnalyticsEvent.create("video_view".equals(str) ? 1 : 0, str, map2), this.analyticsErrorListener);
        this.requestParams.clear();
        this.requestParams.putAll(map2);
        this.requestParams.put(NotificationCompat.CATEGORY_EVENT, str);
        this.eventEmitter.emit(EventType.ANALYTICS_METRICS_REQUEST, new HashMap(this.requestParams));
        return map2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startVideoEngagementTimer() {
        if (this.hasTimerStarted) {
            return;
        }
        this.timerHandler = new Handler();
        Runnable runnable = new Runnable() { // from class: com.brightcove.player.analytics.Analytics.10
            @Override // java.lang.Runnable
            public void run() {
                if (Analytics.this.videoEngagementDataEvent != null) {
                    Analytics analytics = Analytics.this;
                    analytics.sendVideoEngagementRequest(analytics.videoEngagementDataEvent, Analytics.this.startTime, Analytics.this.endTime);
                    Analytics.this.rebufferingCount = 0;
                    if (Analytics.this.isBuffering) {
                        Analytics.this.rebufferingMs = System.currentTimeMillis();
                    } else {
                        Analytics.this.rebufferingMs = 0L;
                    }
                    Analytics.this.elapsedRebufferingMs = 0L;
                }
                Analytics.this.timerHandler.postDelayed(this, 10000L);
            }
        };
        this.timerRunnable = runnable;
        this.timerHandler.postDelayed(runnable, 10000L);
        this.hasTimerStarted = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopVideoEngagementTimer() {
        Handler handler = this.timerHandler;
        if (handler != null) {
            handler.removeCallbacks(this.timerRunnable);
            this.hasTimerStarted = false;
        }
    }

    private String getCpu() {
        return Build.CPU_ABI;
    }

    private String getFirstSupportedAbi() {
        return Build.SUPPORTED_ABIS[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void emitDidSetEvent() {
        HashMap map = new HashMap();
        map.put(Fields.BASE_PARAMS, this.baseParams);
        this.eventEmitter.emit(EventType.DID_SET_ANALYTICS_BASE_PARAMS, map);
    }

    private String getDeviceType(Context context) {
        String str = "tablet";
        if (context != null) {
            try {
                if (BrightcoveMediaController.checkTvMode(context)) {
                    str = "tv";
                } else if (!LayoutUtil.isLargeScreen(context)) {
                    str = "mobile";
                }
            } catch (IllegalStateException | UnsupportedOperationException unused) {
            }
        }
        userAgentDeviceType = str;
        return str;
    }

    public static String getUserAgentDeviceType() {
        return userAgentDeviceType;
    }

    public boolean getUniqueIdentifierEnabled() {
        return this.uniqueIdentifierEnabled;
    }

    boolean hasTimerStarted() {
        return this.hasTimerStarted;
    }

    @Deprecated
    int getEndTime() {
        return NumberUtil.safeLongToInt(this.endTime);
    }

    long getEndTimeLong() {
        return this.endTime;
    }

    public void setUniqueIdentifierEnabled(boolean z) {
        this.uniqueIdentifierEnabled = z;
    }
}
