package com.brightcove.player.ads;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.ViewParent;
import com.brightcove.exoplayer.C1215R;
import com.brightcove.player.C1216C;
import com.brightcove.player.ads.AdAsset;
import com.brightcove.player.ads.AdPlayer;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.network.PlayerBandwidthMeter;
import com.brightcove.player.offline.MultiDataSource;
import com.brightcove.player.util.Objects;
import com.brightcove.player.view.BaseVideoView;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.ForwardingPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Timeline;
import com.google.android.exoplayer2.p008ui.StyledPlayerView;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.upstream.BandwidthMeter;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.HttpDataSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Emits(events = {EventType.AD_BREAK_STARTED, EventType.AD_STARTED, EventType.AD_COMPLETED, EventType.AD_BREAK_COMPLETED, EventType.AD_RESUMED, EventType.AD_PAUSED, EventType.AD_PROGRESS, EventType.AD_ERROR, EventType.WILL_INTERRUPT_CONTENT, EventType.WILL_RESUME_CONTENT, "play"})
@ListensFor(events = {EventType.ACTIVITY_PAUSED, EventType.ACTIVITY_RESUMED, EventType.FRAGMENT_PAUSED, EventType.FRAGMENT_RESUMED, EventType.AD_BREAK_STARTED, EventType.AD_BREAK_COMPLETED})
/* loaded from: classes2.dex */
public final class ExoAdPlayer extends AbstractComponent implements AdPlayer<AdAsset> {
    private static final Companion COMPANION = new Companion();
    private static final long DELAY_IN_MS = 250;
    private static final String TAG = "ExoAdPlayer";
    private AdAsset mAdAsset;
    private final AdPlayer.AdPlayerSettings mAdPlayerSettings;
    private final StyledPlayerView mAdPlayerView;
    private EventEmitter mContentEventEmitter;
    Context mContext;
    private final Player.Listener mEventListener;
    ExoPlayer mExoplayer;
    private boolean mHasAdStarted;
    private boolean mIsInAdBreak;
    private final List<AdPlayer.Listener<AdAsset>> mListeners;
    private final PlayerBandwidthMeter mPlayerBandwidthMeter;
    private ProgressTracker mProgressTracker;

    static /* synthetic */ void lambda$create$0(int i, long j, long j2) {
    }

    public static ExoAdPlayer create(BaseVideoView baseVideoView) {
        return create(baseVideoView, new AdPlayer.AdPlayerSettings.Builder().build());
    }

    public static ExoAdPlayer create(BaseVideoView baseVideoView, AdPlayer.AdPlayerSettings adPlayerSettings) {
        return create(baseVideoView, baseVideoView.getEventEmitter(), adPlayerSettings);
    }

    public static ExoAdPlayer create(ViewGroup viewGroup, EventEmitter eventEmitter, AdPlayer.AdPlayerSettings adPlayerSettings) {
        ViewGroup viewGroup2 = (ViewGroup) Objects.requireNonNull(viewGroup, "ViewGroup cannot be null");
        if (adPlayerSettings == null) {
            adPlayerSettings = new AdPlayer.AdPlayerSettings.Builder().build();
        }
        AdPlayer.AdPlayerSettings adPlayerSettings2 = adPlayerSettings;
        Context context = viewGroup2.getContext();
        ExoPlayer exoPlayerBuild = new ExoPlayer.Builder(context).build();
        StyledPlayerView styledPlayerView = (StyledPlayerView) LayoutInflater.from(context).inflate(C1215R.layout.brightcove_ad_player, viewGroup2).findViewById(C1215R.id.player_view);
        styledPlayerView.setPlayer(exoPlayerBuild);
        return new ExoAdPlayer(context, styledPlayerView, eventEmitter, exoPlayerBuild, new PlayerBandwidthMeter(context, new Handler(), new BandwidthMeter.EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda2
            @Override // com.google.android.exoplayer2.upstream.BandwidthMeter.EventListener
            public final void onBandwidthSample(int i, long j, long j2) {
                ExoAdPlayer.lambda$create$0(i, j, j2);
            }
        }), adPlayerSettings2);
    }

    ExoAdPlayer(Context context, StyledPlayerView styledPlayerView, EventEmitter eventEmitter, ExoPlayer exoPlayer, PlayerBandwidthMeter playerBandwidthMeter, AdPlayer.AdPlayerSettings adPlayerSettings) {
        super(eventEmitter, ExoAdPlayer.class);
        this.mListeners = new ArrayList();
        this.mIsInAdBreak = false;
        this.mContext = (Context) Objects.requireNonNull(context, "Context cannot be null");
        StyledPlayerView styledPlayerView2 = (StyledPlayerView) Objects.requireNonNull(styledPlayerView, "PlayerView cannot be null");
        this.mAdPlayerView = styledPlayerView2;
        this.mExoplayer = (ExoPlayer) Objects.requireNonNull(exoPlayer, "ExoPlayer cannot be null");
        this.mContentEventEmitter = (EventEmitter) Objects.requireNonNull(eventEmitter, "EventEmitter cannot be null");
        this.mPlayerBandwidthMeter = (PlayerBandwidthMeter) Objects.requireNonNull(playerBandwidthMeter, "PlayerBandwidthMeter cannot be null");
        AdPlayer.AdPlayerSettings adPlayerSettings2 = (AdPlayer.AdPlayerSettings) Objects.requireNonNull(adPlayerSettings, "AdPlayerSettings cannot be null");
        this.mAdPlayerSettings = adPlayerSettings2;
        styledPlayerView2.setVisibility(4);
        styledPlayerView2.setUseController(adPlayerSettings2.shouldShowPlayPauseButton());
        addListener(EventType.AD_BREAK_STARTED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6043lambda$new$1$combrightcoveplayeradsExoAdPlayer(event);
            }
        });
        addListener(EventType.AD_BREAK_COMPLETED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6044lambda$new$2$combrightcoveplayeradsExoAdPlayer(event);
            }
        });
        ForwardingPlayer forwardingPlayer = new ForwardingPlayer(this.mExoplayer) { // from class: com.brightcove.player.ads.ExoAdPlayer.1
            @Override // com.google.android.exoplayer2.ForwardingPlayer, com.google.android.exoplayer2.Player
            public void pause() {
                ExoAdPlayer.this.handleAdPaused();
                super.pause();
            }
        };
        ExoplayerListener exoplayerListener = new ExoplayerListener();
        this.mEventListener = exoplayerListener;
        this.mExoplayer.addListener(exoplayerListener);
        styledPlayerView2.setPlayer(forwardingPlayer);
        handleLifecycleEvents();
    }

    /* renamed from: lambda$new$1$com-brightcove-player-ads-ExoAdPlayer, reason: not valid java name */
    /* synthetic */ void m6043lambda$new$1$combrightcoveplayeradsExoAdPlayer(Event event) {
        this.mAdPlayerView.setVisibility(0);
        this.mIsInAdBreak = true;
        this.mAdPlayerView.setKeepScreenOn(true);
    }

    /* renamed from: lambda$new$2$com-brightcove-player-ads-ExoAdPlayer, reason: not valid java name */
    /* synthetic */ void m6044lambda$new$2$combrightcoveplayeradsExoAdPlayer(Event event) {
        this.mAdPlayerView.setVisibility(4);
        this.mIsInAdBreak = false;
        this.mAdPlayerView.setKeepScreenOn(false);
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void loadAd(AdAsset adAsset) {
        if (this.mExoplayer == null || this.mContext == null) {
            HashMap map = new HashMap();
            map.put("error", "The ad cannot be played because the ExoPlayer or the context is null");
            this.eventEmitter.emit(EventType.AD_ERROR, map);
            return;
        }
        this.mHasAdStarted = false;
        this.mAdAsset = adAsset;
        this.mProgressTracker = new ProgressTracker(this.mExoplayer);
        DefaultHttpDataSource.Factory factory = new DefaultHttpDataSource.Factory();
        factory.setUserAgent(C1216C.HTTP_USER_AGENT);
        factory.setTransferListener(this.mPlayerBandwidthMeter);
        factory.setConnectTimeoutMs(8000);
        factory.setReadTimeoutMs(8000);
        factory.setAllowCrossProtocolRedirects(true);
        Companion companion = COMPANION;
        MediaSource mediaSource = companion.getMediaSource(adAsset, companion.buildDataSourceFactory(this.mContext, factory, this.mPlayerBandwidthMeter));
        maybeEmitAdEvent(EventType.WILL_INTERRUPT_CONTENT);
        this.mExoplayer.setMediaSource(mediaSource);
        this.mExoplayer.prepare();
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void addListener(AdPlayer.Listener<AdAsset> listener) {
        this.mListeners.add(listener);
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void removeListener(AdPlayer.Listener<AdAsset> listener) {
        this.mListeners.remove(listener);
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void playAd() {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer == null || this.mProgressTracker == null) {
            return;
        }
        if (exoPlayer.getCurrentPosition() == 0) {
            startAd();
        } else {
            resumeAd();
        }
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void pauseAd() {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer == null || !exoPlayer.getPlayWhenReady()) {
            return;
        }
        this.mExoplayer.setPlayWhenReady(false);
        handleAdPaused();
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void seekTo(long j) {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer != null) {
            exoPlayer.seekTo(j);
        }
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void release() {
        removePlayerView(this.mAdPlayerView);
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer != null) {
            exoPlayer.removeListener(this.mEventListener);
            this.mExoplayer.release();
        }
        this.mListeners.clear();
        this.mContext = null;
        this.mExoplayer = null;
        this.mContentEventEmitter = null;
    }

    @Override // com.brightcove.player.ads.AdPlayer
    public void skipAd() {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer != null) {
            exoPlayer.seekTo(exoPlayer.getDuration());
        }
        AdAsset adAsset = this.mAdAsset;
        if (adAsset != null) {
            adCompleted(adAsset);
            Iterator<AdPlayer.Listener<AdAsset>> it = this.mListeners.iterator();
            while (it.hasNext()) {
                it.next().onAdSkipped(this.mAdAsset);
            }
        }
    }

    public void stop() {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer != null) {
            exoPlayer.stop();
        }
    }

    private void maybeEmitAdEvent(String str) {
        maybeEmitAdEvent(str, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maybeEmitAdEvent(String str, Map<String, Object> map) {
        if (this.mContentEventEmitter == null || !this.mAdPlayerSettings.shouldHandleAdEvents()) {
            return;
        }
        if (map != null) {
            this.mContentEventEmitter.emit(str, map);
        } else {
            this.mContentEventEmitter.emit(str);
        }
    }

    private void startAd() {
        if (this.mExoplayer != null) {
            AdAsset adAsset = this.mAdAsset;
            if (adAsset != null && adAsset.isFirstAdInAdBreak() && !this.mIsInAdBreak && this.mContentEventEmitter != null) {
                this.mAdPlayerView.setVisibility(0);
                HashMap map = new HashMap(1);
                map.put(AbstractEvent.AD_ID, this.mAdAsset.getAdId());
                maybeEmitAdEvent(EventType.AD_BREAK_STARTED, map);
            }
            this.mExoplayer.setPlayWhenReady(true);
            this.mProgressTracker.start();
        }
    }

    private void resumeAd() {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer == null || exoPlayer.getPlayWhenReady()) {
            return;
        }
        this.mExoplayer.setPlayWhenReady(true);
    }

    private Map<String, Object> getAdAssetProperties(AdAsset adAsset, long j, long j2) {
        HashMap map = new HashMap(4);
        map.put(AbstractEvent.PLAYHEAD_POSITION, Long.valueOf(j));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(j));
        map.put("duration", Long.valueOf(j2));
        map.put("durationLong", Long.valueOf(j2));
        map.put(AbstractEvent.AD_ID, adAsset.getAdId());
        map.put(AbstractEvent.AD_TITLE, adAsset.getAdTitle());
        return map;
    }

    private void handleLifecycleEvents() {
        addListener(EventType.ACTIVITY_PAUSED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda3
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m108xc6584a4c(event);
            }
        });
        addListener(EventType.FRAGMENT_PAUSED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda4
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m109x8f59418d(event);
            }
        });
        addListener(EventType.ACTIVITY_RESUMED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda5
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m110x585a38ce(event);
            }
        });
        addListener(EventType.FRAGMENT_RESUMED, new EventListener() { // from class: com.brightcove.player.ads.ExoAdPlayer$$ExternalSyntheticLambda6
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m111x215b300f(event);
            }
        });
    }

    /* renamed from: lambda$handleLifecycleEvents$3$com-brightcove-player-ads-ExoAdPlayer */
    /* synthetic */ void m108xc6584a4c(Event event) {
        pauseAd();
    }

    /* renamed from: lambda$handleLifecycleEvents$4$com-brightcove-player-ads-ExoAdPlayer */
    /* synthetic */ void m109x8f59418d(Event event) {
        pauseAd();
    }

    /* renamed from: lambda$handleLifecycleEvents$5$com-brightcove-player-ads-ExoAdPlayer */
    /* synthetic */ void m110x585a38ce(Event event) {
        playAd();
    }

    /* renamed from: lambda$handleLifecycleEvents$6$com-brightcove-player-ads-ExoAdPlayer */
    /* synthetic */ void m111x215b300f(Event event) {
        playAd();
    }

    private void removePlayerView(StyledPlayerView styledPlayerView) {
        styledPlayerView.setVisibility(4);
        ViewParent parent = styledPlayerView.getParent();
        while (parent != null && !(parent instanceof ViewGroup)) {
            parent = parent.getParent();
        }
        if (parent != null) {
            styledPlayerView.removeAllViews();
            ((ViewGroup) parent).removeView(styledPlayerView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void adCompleted(AdAsset adAsset) {
        ExoPlayer exoPlayer = this.mExoplayer;
        if (exoPlayer != null) {
            exoPlayer.setPlayWhenReady(false);
        }
        if (this.mContentEventEmitter != null) {
            maybeEmitAdEvent(EventType.AD_COMPLETED);
            if (!adAsset.isLastAdInAdBreak() || this.mContentEventEmitter == null) {
                return;
            }
            this.mAdPlayerView.setVisibility(4);
            HashMap map = new HashMap(1);
            map.put(AbstractEvent.AD_ID, adAsset.getAdId());
            maybeEmitAdEvent(EventType.AD_BREAK_COMPLETED, map);
            maybeEmitAdEvent(EventType.WILL_RESUME_CONTENT);
            if (adAsset.getAdType() != AdAsset.AdType.POSTROLL) {
                maybeEmitAdEvent("play");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdStarted() {
        if (this.mExoplayer == null || this.mAdAsset == null) {
            return;
        }
        Iterator<AdPlayer.Listener<AdAsset>> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onAdStarted(this.mAdAsset);
        }
        if (this.mContentEventEmitter != null) {
            maybeEmitAdEvent(EventType.AD_STARTED);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdResumed() {
        if (this.mExoplayer == null || this.mAdAsset == null) {
            return;
        }
        Iterator<AdPlayer.Listener<AdAsset>> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onAdResumed(this.mAdAsset);
        }
        AdAsset adAsset = this.mAdAsset;
        if (adAsset == null || this.mContentEventEmitter == null) {
            return;
        }
        maybeEmitAdEvent(EventType.AD_RESUMED, getAdAssetProperties(adAsset, this.mExoplayer.getCurrentPosition(), this.mExoplayer.getDuration()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdPaused() {
        if (this.mExoplayer == null || this.mAdAsset == null) {
            return;
        }
        Iterator<AdPlayer.Listener<AdAsset>> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onAdPaused(this.mAdAsset);
        }
        AdAsset adAsset = this.mAdAsset;
        if (adAsset != null) {
            maybeEmitAdEvent(EventType.AD_PAUSED, getAdAssetProperties(adAsset, this.mExoplayer.getCurrentPosition(), this.mExoplayer.getDuration()));
        }
    }

    private class ProgressTracker implements Runnable {
        private final Handler handler = new Handler();
        private final Player player;

        ProgressTracker(Player player) {
            this.player = player;
        }

        public void start() {
            this.handler.post(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            Player player = this.player;
            int playbackState = player == null ? 1 : player.getPlaybackState();
            if (ExoAdPlayer.this.mAdAsset != null) {
                if (playbackState == 1 || playbackState == 4) {
                    if (playbackState == 4) {
                        ExoAdPlayer exoAdPlayer = ExoAdPlayer.this;
                        exoAdPlayer.adCompleted(exoAdPlayer.mAdAsset);
                        Iterator it = ExoAdPlayer.this.mListeners.iterator();
                        while (it.hasNext()) {
                            ((AdPlayer.Listener) it.next()).onAdCompleted(ExoAdPlayer.this.mAdAsset);
                        }
                        return;
                    }
                    return;
                }
                if (this.player.getPlayWhenReady() && playbackState == 3) {
                    long currentPosition = this.player.getCurrentPosition();
                    Iterator it2 = ExoAdPlayer.this.mListeners.iterator();
                    while (it2.hasNext()) {
                        ((AdPlayer.Listener) it2.next()).onAdProgress(currentPosition, ExoAdPlayer.this.mAdAsset);
                    }
                    if (ExoAdPlayer.this.mExoplayer != null) {
                        HashMap map = new HashMap(4);
                        map.put(AbstractEvent.PLAYHEAD_POSITION, Long.valueOf(ExoAdPlayer.this.mExoplayer.getCurrentPosition()));
                        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(ExoAdPlayer.this.mExoplayer.getCurrentPosition()));
                        map.put("duration", Long.valueOf(ExoAdPlayer.this.mExoplayer.getDuration()));
                        map.put("durationLong", Long.valueOf(ExoAdPlayer.this.mExoplayer.getDuration()));
                        map.put(AbstractEvent.AD_ID, ExoAdPlayer.this.mAdAsset.getAdId());
                        map.put(AbstractEvent.AD_TITLE, ExoAdPlayer.this.mAdAsset.getAdTitle());
                        ExoAdPlayer.this.maybeEmitAdEvent(EventType.AD_PROGRESS, map);
                    }
                }
                this.handler.postDelayed(this, ExoAdPlayer.DELAY_IN_MS);
            }
        }
    }

    private class ExoplayerListener implements Player.Listener {
        private ExoplayerListener() {
        }

        @Override // com.google.android.exoplayer2.Player.Listener
        public void onPlayWhenReadyChanged(boolean z, int i) {
            if (ExoAdPlayer.this.mAdAsset == null || !z || ExoAdPlayer.this.mExoplayer == null) {
                return;
            }
            if (!ExoAdPlayer.this.mHasAdStarted) {
                ExoAdPlayer.this.mHasAdStarted = true;
                ExoAdPlayer.this.handleAdStarted();
            } else {
                ExoAdPlayer.this.handleAdResumed();
            }
        }

        @Override // com.google.android.exoplayer2.Player.Listener
        public void onTimelineChanged(Timeline timeline, int i) {
            if (ExoAdPlayer.this.mExoplayer == null || ExoAdPlayer.this.mExoplayer.getDuration() == -9223372036854775807L) {
                return;
            }
            Iterator it = ExoAdPlayer.this.mListeners.iterator();
            while (it.hasNext()) {
                ((AdPlayer.Listener) it.next()).onDurationChanged(ExoAdPlayer.this.mExoplayer.getDuration());
            }
        }

        @Override // com.google.android.exoplayer2.Player.Listener
        public void onPlayerError(PlaybackException playbackException) {
            if (ExoAdPlayer.this.mAdAsset != null) {
                for (AdPlayer.Listener listener : ExoAdPlayer.this.mListeners) {
                    listener.onError(playbackException);
                    listener.onError(ExoAdPlayer.this.mAdAsset, playbackException);
                }
            }
        }
    }

    private static final class Companion {
        private Companion() {
        }

        MediaSource getMediaSource(AdAsset adAsset, DataSource.Factory factory) {
            DeliveryType deliveryType = adAsset.getDeliveryType();
            int i = C12192.$SwitchMap$com$brightcove$player$model$DeliveryType[deliveryType.ordinal()];
            if (i == 1) {
                return new ProgressiveMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(Uri.parse(adAsset.getUrl())));
            }
            if (i == 2) {
                return new HlsMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(Uri.parse(adAsset.getUrl())));
            }
            if (i == 3) {
                return new DashMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(Uri.parse(adAsset.getUrl())));
            }
            Log.e(ExoAdPlayer.TAG, "Error creating MediaSource", new IllegalStateException("Unsupported type: " + deliveryType));
            return null;
        }

        DataSource.Factory buildDataSourceFactory(Context context, HttpDataSource.Factory factory, PlayerBandwidthMeter playerBandwidthMeter) {
            return new MultiDataSource.Factory(context, factory, playerBandwidthMeter);
        }
    }

    /* renamed from: com.brightcove.player.ads.ExoAdPlayer$2 */
    static /* synthetic */ class C12192 {
        static final /* synthetic */ int[] $SwitchMap$com$brightcove$player$model$DeliveryType;

        static {
            int[] iArr = new int[DeliveryType.values().length];
            $SwitchMap$com$brightcove$player$model$DeliveryType = iArr;
            try {
                iArr[DeliveryType.MP4.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$DeliveryType[DeliveryType.HLS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$DeliveryType[DeliveryType.DASH.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }
}
