package com.brightcove.player.controller;

import android.util.Log;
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
import com.brightcove.player.model.CuePoint;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.EventUtil;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Emits(events = {EventType.COMPLETED, EventType.CUE_POINT, EventType.DID_SELECT_SOURCE, EventType.DID_SET_VIDEO, "play", EventType.SELECT_SOURCE, EventType.SET_SOURCE, EventType.SET_VIDEO_STILL})
@ListensFor(events = {EventType.COMPLETED, EventType.CUE_POINT, EventType.SEEK_TO, EventType.DID_SEEK_TO, EventType.DID_SET_SOURCE, "play", EventType.DID_PLAY, "progress", EventType.READY_TO_PLAY, EventType.REMOVE_CUE_POINT, EventType.SET_CUE_POINT, EventType.SET_CUE_POINTS, EventType.SET_VIDEO, EventType.WILL_CHANGE_VIDEO})
/* loaded from: classes2.dex */
public class VideoPlaybackController extends AbstractComponent implements Component {
    public static final String TAG = "VideoPlaybackController";
    protected boolean adsDisabled;
    private List<CuePoint> cuePoints;
    private long currentTime;
    private boolean hasSeenPlayerReadyEvent;
    protected int liveWindowTimeMs;
    OnDidSeekToListener onDidSeekToListener;
    OnDidSetSourceListener onDidSetSourceListener;
    OnPlayListener onPlayListener;
    OnPlayerReadyListener onPlayerReadyListener;
    OnProgressUpdateListener onProgressUpdateListener;
    OnRemoveCuePointListener onRemoveCuePointListener;
    OnSeekToListener onSeekToListener;
    OnSetCuePointListener onSetCuePointListener;
    OnSetCuePointsListener onSetCuePointsListener;
    OnSetVideoListener onSetVideoListener;
    OnVideoCompletedListener onVideoCompletedListener;
    OnWillChangeVideoListener onWillChangeVideoListener;
    private List<Source> pendingSourcesToLoad;
    private boolean seekWithoutAds;
    private Map<Source, Video> sourceToVideoMapping;
    private boolean videoStarted;

    public boolean isAdsDisabled() {
        return this.adsDisabled;
    }

    public void setAdsDisabled(boolean z) {
        this.adsDisabled = z;
    }

    @Deprecated
    public int getLiveWindowTimeMs() {
        return this.liveWindowTimeMs;
    }

    @Deprecated
    public void setLiveWindowTimeMs(int i) {
        if (i >= 0) {
            this.liveWindowTimeMs = i;
        }
    }

    public VideoPlaybackController(EventEmitter eventEmitter) {
        super(eventEmitter, VideoPlaybackController.class);
        this.liveWindowTimeMs = 0;
        initialize();
    }

    public void initialize() {
        Log.i(TAG, "Initializing VideoPlaybackController");
        this.hasSeenPlayerReadyEvent = false;
        this.pendingSourcesToLoad = new ArrayList();
        this.sourceToVideoMapping = new HashMap();
        this.cuePoints = new ArrayList();
        initializeListeners();
    }

    public boolean hasPendingSourcesToLoad() {
        return this.pendingSourcesToLoad.size() > 0;
    }

    protected class OnPlayListener implements EventListener {
        protected OnPlayListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(final Event event) {
            Log.v(VideoPlaybackController.TAG, "OnPlayListener: playEvent = " + event + ", currentTime = " + VideoPlaybackController.this.currentTime);
            if ((!VideoPlaybackController.this.videoStarted || VideoPlaybackController.this.currentTime == 0) && !event.properties.containsKey(AbstractEvent.SKIP_CUE_POINTS)) {
                Log.i(VideoPlaybackController.TAG, "cuePoints = " + VideoPlaybackController.this.cuePoints);
                ArrayList arrayList = new ArrayList();
                for (CuePoint cuePoint : VideoPlaybackController.this.cuePoints) {
                    if (cuePoint.getPositionType().equals(CuePoint.PositionType.BEFORE) || (cuePoint.getPositionType().equals(CuePoint.PositionType.POINT_IN_TIME) && cuePoint.getPositionLong() == 0)) {
                        arrayList.add(cuePoint);
                    }
                }
                if (VideoPlaybackController.this.seekWithoutAds || arrayList.isEmpty()) {
                    return;
                }
                Log.i(VideoPlaybackController.TAG, "batch = " + arrayList);
                event.preventDefault();
                event.stopPropagation();
                event.properties.put(AbstractEvent.SKIP_CUE_POINTS, true);
                final UUID uuidRandomUUID = UUID.randomUUID();
                VideoPlaybackController.this.eventEmitter.once(EventType.CUE_POINT, new EventListener() { // from class: com.brightcove.player.controller.VideoPlaybackController.OnPlayListener.1
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event2) {
                        if (uuidRandomUUID.equals(event2.properties.get("uuid"))) {
                            VideoPlaybackController.this.eventEmitter.emit(event.getType(), event.properties);
                        }
                    }
                });
                HashMap map = new HashMap();
                map.put(AbstractEvent.CUE_POINTS, arrayList);
                map.put(AbstractEvent.END_TIME, 0);
                map.put(AbstractEvent.END_TIME_LONG, 0);
                map.put(AbstractEvent.START_TIME, 0);
                map.put(AbstractEvent.START_TIME_LONG, 0);
                map.put(AbstractEvent.ORIGINAL_EVENT, event);
                map.put("uuid", uuidRandomUUID);
                VideoPlaybackController.this.eventEmitter.emit(EventType.CUE_POINT, map);
            }
        }
    }

    protected class OnSetVideoListener implements EventListener {
        protected OnSetVideoListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Video video = (Video) event.properties.get("video");
            Log.v(VideoPlaybackController.TAG, "OnSetVideoListener: " + video);
            HashMap map = new HashMap();
            URI posterImage = video.getPosterImage();
            if (posterImage != null) {
                map.put(AbstractEvent.VIDEO_STILL, posterImage);
            }
            VideoPlaybackController.this.eventEmitter.emit(EventType.SET_VIDEO_STILL, map);
            List<CuePoint> cuePoints = video.getCuePoints();
            if (cuePoints != null) {
                VideoPlaybackController.this.cuePoints.addAll(cuePoints);
            }
            HashMap map2 = new HashMap();
            map2.put("video", video);
            OnSourceSelectedListener onSourceSelectedListener = VideoPlaybackController.this.new OnSourceSelectedListener();
            onSourceSelectedListener.currentVideo = video;
            VideoPlaybackController.this.eventEmitter.request(EventType.SELECT_SOURCE, map2, onSourceSelectedListener);
        }
    }

    protected class OnSourceSelectedListener implements EventListener {
        public Video currentVideo;

        protected OnSourceSelectedListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(VideoPlaybackController.TAG, "OnSourceSelectedListener");
            Source source = (Source) event.properties.get("source");
            VideoPlaybackController.this.sourceToVideoMapping.put(source, this.currentVideo);
            EventUtil.emit(VideoPlaybackController.this.eventEmitter, EventType.DID_SELECT_SOURCE, this.currentVideo, source);
            if (VideoPlaybackController.this.hasSeenPlayerReadyEvent) {
                EventUtil.emit(VideoPlaybackController.this.eventEmitter, EventType.SET_SOURCE, this.currentVideo, source);
            } else {
                VideoPlaybackController.this.pendingSourcesToLoad.add(source);
            }
        }
    }

    protected class OnDidSetSourceListener implements EventListener {
        protected OnDidSetSourceListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Video video = (Video) event.properties.get("video");
            Source source = (Source) event.properties.get("source");
            if (video == null || source == null) {
                return;
            }
            EventUtil.emit(VideoPlaybackController.this.eventEmitter, EventType.DID_SET_VIDEO, video, source);
        }
    }

    protected class OnPlayerReadyListener implements EventListener {
        protected OnPlayerReadyListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (VideoPlaybackController.this.hasSeenPlayerReadyEvent) {
                return;
            }
            VideoPlaybackController.this.hasSeenPlayerReadyEvent = true;
            if (VideoPlaybackController.this.pendingSourcesToLoad.size() > 0) {
                while (VideoPlaybackController.this.pendingSourcesToLoad.size() > 0) {
                    Source source = (Source) VideoPlaybackController.this.pendingSourcesToLoad.remove(0);
                    EventUtil.emit(VideoPlaybackController.this.eventEmitter, EventType.SET_SOURCE, (Video) VideoPlaybackController.this.sourceToVideoMapping.remove(source), source);
                }
            }
        }
    }

    protected class OnWillChangeVideoListener implements EventListener {
        protected OnWillChangeVideoListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            VideoPlaybackController.this.videoStarted = false;
            VideoPlaybackController.this.cuePoints.clear();
            VideoPlaybackController.this.currentTime = 0L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void emitCuePoints(long j, long j2) {
        ArrayList arrayList = new ArrayList();
        for (CuePoint cuePoint : this.cuePoints) {
            if (cuePoint.getPositionType() != null && cuePoint.getPositionType().equals(CuePoint.PositionType.POINT_IN_TIME)) {
                long positionLong = cuePoint.getPositionLong();
                if (j <= positionLong && positionLong <= j2) {
                    arrayList.add(cuePoint);
                }
            }
        }
        if (this.seekWithoutAds || arrayList.isEmpty()) {
            return;
        }
        Collections.sort(arrayList);
        HashMap map = new HashMap();
        map.put(AbstractEvent.START_TIME, Long.valueOf(j));
        map.put(AbstractEvent.END_TIME, Long.valueOf(j2));
        map.put(AbstractEvent.START_TIME_LONG, Long.valueOf(j));
        map.put(AbstractEvent.END_TIME_LONG, Long.valueOf(j2));
        map.put(AbstractEvent.CUE_POINTS, arrayList);
        this.eventEmitter.emit(EventType.CUE_POINT, map);
    }

    private class OnProgressUpdateListener implements EventListener {
        private OnProgressUpdateListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
            }
            if (VideoPlaybackController.this.currentTime != -1 && VideoPlaybackController.this.currentTime < integerProperty) {
                long j = VideoPlaybackController.this.currentTime;
                VideoPlaybackController.this.currentTime = integerProperty;
                VideoPlaybackController videoPlaybackController = VideoPlaybackController.this;
                videoPlaybackController.emitCuePoints(j, videoPlaybackController.currentTime);
            }
            VideoPlaybackController.this.seekWithoutAds = false;
        }
    }

    protected class OnVideoCompletedListener implements EventListener {
        protected OnVideoCompletedListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(VideoPlaybackController.TAG, "OnVideoCompletedListener: " + event);
            VideoPlaybackController.this.videoStarted = false;
            VideoPlaybackController.this.currentTime = 0L;
            if (event.properties.containsKey(AbstractEvent.SKIP_CUE_POINTS)) {
                return;
            }
            ArrayList arrayList = new ArrayList();
            for (CuePoint cuePoint : VideoPlaybackController.this.cuePoints) {
                if (cuePoint.getPositionType().equals(CuePoint.PositionType.AFTER)) {
                    arrayList.add(cuePoint);
                }
            }
            if (arrayList.isEmpty()) {
                return;
            }
            event.preventDefault();
            event.stopPropagation();
            event.properties.put(AbstractEvent.SKIP_CUE_POINTS, true);
            HashMap map = new HashMap();
            map.put(AbstractEvent.CUE_POINTS, arrayList);
            map.put(AbstractEvent.END_TIME, 0);
            map.put(AbstractEvent.END_TIME_LONG, 0);
            map.put(AbstractEvent.START_TIME, 0);
            map.put(AbstractEvent.START_TIME_LONG, 0);
            map.put(AbstractEvent.ORIGINAL_EVENT, event);
            VideoPlaybackController.this.eventEmitter.emit(EventType.CUE_POINT, map);
        }
    }

    protected class OnSeekToListener implements EventListener {
        protected OnSeekToListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            if (VideoPlaybackController.this.adsDisabled) {
                VideoPlaybackController.this.seekWithoutAds = true;
            }
        }
    }

    protected class OnDidSeekToListener implements EventListener {
        protected OnDidSeekToListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            long j = VideoPlaybackController.this.currentTime;
            if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
            }
            VideoPlaybackController videoPlaybackController = VideoPlaybackController.this;
            if (integerProperty == -1) {
                integerProperty = 0;
            }
            videoPlaybackController.currentTime = integerProperty;
            if (j < VideoPlaybackController.this.currentTime) {
                VideoPlaybackController videoPlaybackController2 = VideoPlaybackController.this;
                videoPlaybackController2.emitCuePoints(j, videoPlaybackController2.currentTime);
            } else {
                VideoPlaybackController videoPlaybackController3 = VideoPlaybackController.this;
                videoPlaybackController3.emitCuePoints(videoPlaybackController3.currentTime, j);
            }
        }
    }

    protected class OnRemoveCuePointListener implements EventListener {
        protected OnRemoveCuePointListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.CUE_POINT);
            if (obj != null && (obj instanceof CuePoint)) {
                VideoPlaybackController.this.cuePoints.remove((CuePoint) obj);
            } else {
                Log.e(VideoPlaybackController.TAG, "could not remove CuePoint");
            }
        }
    }

    protected class OnSetCuePointListener implements EventListener {
        protected OnSetCuePointListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.CUE_POINT);
            if (obj != null && (obj instanceof CuePoint)) {
                VideoPlaybackController.this.cuePoints.add((CuePoint) obj);
            } else {
                Log.e(VideoPlaybackController.TAG, "could not find CuePoint in given Event");
            }
        }
    }

    protected class OnSetCuePointsListener implements EventListener {
        protected OnSetCuePointsListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.CUE_POINTS);
            if (obj != null && (obj instanceof List)) {
                VideoPlaybackController.this.cuePoints.clear();
                VideoPlaybackController.this.cuePoints.addAll((List) obj);
                return;
            }
            Log.e(VideoPlaybackController.TAG, "could not find List of CuePoints in given Event");
        }
    }

    protected void initializeListeners() {
        this.onSetVideoListener = new OnSetVideoListener();
        this.onPlayerReadyListener = new OnPlayerReadyListener();
        this.onDidSetSourceListener = new OnDidSetSourceListener();
        this.onPlayListener = new OnPlayListener();
        this.onProgressUpdateListener = new OnProgressUpdateListener();
        this.onVideoCompletedListener = new OnVideoCompletedListener();
        this.onRemoveCuePointListener = new OnRemoveCuePointListener();
        this.onSetCuePointListener = new OnSetCuePointListener();
        this.onSetCuePointsListener = new OnSetCuePointsListener();
        this.onSeekToListener = new OnSeekToListener();
        this.onDidSeekToListener = new OnDidSeekToListener();
        this.onWillChangeVideoListener = new OnWillChangeVideoListener();
        addListener(EventType.READY_TO_PLAY, this.onPlayerReadyListener);
        addListener(EventType.SET_VIDEO, this.onSetVideoListener);
        addListener(EventType.DID_SET_SOURCE, this.onDidSetSourceListener);
        addListener("play", this.onPlayListener);
        addListener("progress", this.onProgressUpdateListener);
        addListener(EventType.COMPLETED, this.onVideoCompletedListener);
        addListener(EventType.REMOVE_CUE_POINT, this.onRemoveCuePointListener);
        addListener(EventType.SET_CUE_POINT, this.onSetCuePointListener);
        addListener(EventType.SET_CUE_POINTS, this.onSetCuePointsListener);
        addListener(EventType.SEEK_TO, this.onSeekToListener);
        addListener(EventType.DID_SEEK_TO, this.onDidSeekToListener);
        addListener(EventType.WILL_CHANGE_VIDEO, this.onWillChangeVideoListener);
        addListener(EventType.DID_PLAY, new EventListener() { // from class: com.brightcove.player.controller.VideoPlaybackController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m168xb7c267c7(event);
            }
        });
    }

    /* renamed from: lambda$initializeListeners$0$com-brightcove-player-controller-VideoPlaybackController */
    /* synthetic */ void m168xb7c267c7(Event event) {
        this.videoStarted = true;
    }
}
