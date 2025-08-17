package com.brightcove.player.controller;

import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.MediaController;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes2.dex */
public class MediaControlsVisibilityManager {
    private static final String MEDIA_CONTROLS_VISIBILITY_STATE = "mediaControlsVisibilityState";
    private static final String TAG = "MediaControlsVisibilityManager";
    private BaseVideoView videoView;
    private final Map<String, Integer> visibilityMap = new HashMap();

    public MediaControlsVisibilityManager(BaseVideoView baseVideoView) {
        this.videoView = baseVideoView;
    }

    public void initListeners(EventEmitter eventEmitter) {
        ShowHideEventHandler showHideEventHandler = new ShowHideEventHandler();
        eventEmitter.mo198on(EventType.HIDE_SEEK_CONTROLS, showHideEventHandler);
        eventEmitter.mo198on(EventType.SHOW_SEEK_CONTROLS, showHideEventHandler);
        eventEmitter.mo198on(EventType.ACTIVITY_CREATED, new VisibilityRestoreEventHandler());
        eventEmitter.mo198on(EventType.ACTIVITY_SAVE_INSTANCE_STATE, new VisibilitySaveEventHandler());
    }

    public void setVisibilityState() {
        Resources system = Resources.getSystem();
        MediaController mediaController = this.videoView.getMediaController();
        if (mediaController == null) {
            Log.e(TAG, "The visibility state cannot be restored!  No media controller exists.");
            return;
        }
        Log.v(TAG, "Updating the media controls visibility state...");
        for (String str : this.visibilityMap.keySet()) {
            View viewFindViewById = mediaController.findViewById(system.getIdentifier(str, "id", "android"));
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(this.visibilityMap.get(str).intValue());
            } else {
                Log.w(TAG, "View/button: " + str + " does not exist!");
            }
        }
        mediaController.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveVisibilityState(Bundle bundle) {
        Log.v(TAG, "Saving media controls visibility state...");
        Bundle bundle2 = new Bundle();
        bundle.putBundle(MEDIA_CONTROLS_VISIBILITY_STATE, bundle2);
        for (String str : this.visibilityMap.keySet()) {
            bundle2.putInt(str, this.visibilityMap.get(str).intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreVisibilityState(Bundle bundle) {
        Log.v(TAG, "Restoring media controls visibility state...");
        this.visibilityMap.clear();
        for (String str : bundle.keySet()) {
            int i = bundle.getInt(str);
            if (i == 0) {
                Log.w(TAG, String.format(Locale.getDefault(), "Invalid visibility state (0) detected using key: %s.", str));
            } else {
                this.visibilityMap.put(str, Integer.valueOf(i));
            }
        }
    }

    private class ShowHideEventHandler implements EventListener {
        private ShowHideEventHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.SEEK_CONTROLS_VISIBILITY);
            if (obj == null || !(obj instanceof Map)) {
                return;
            }
            MediaControlsVisibilityManager.this.visibilityMap.clear();
            MediaControlsVisibilityManager.this.visibilityMap.putAll((Map) obj);
            MediaControlsVisibilityManager.this.setVisibilityState();
        }
    }

    private class VisibilitySaveEventHandler implements EventListener {
        private VisibilitySaveEventHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(MediaControlsVisibilityManager.TAG, "Handling an ACTIVITY_SAVE_INSTANCE_STATE event to save the media controls visibility state...");
            Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
            Bundle bundle = (obj == null || !(obj instanceof Bundle)) ? null : (Bundle) obj;
            if (bundle == null || MediaControlsVisibilityManager.this.visibilityMap.size() <= 0) {
                return;
            }
            MediaControlsVisibilityManager.this.saveVisibilityState(bundle);
        }
    }

    private class VisibilityRestoreEventHandler implements EventListener {
        private VisibilityRestoreEventHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(MediaControlsVisibilityManager.TAG, "Handling an ACTIVITY_CREATED event to (possibly) restore the media controls visibility state...");
            Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
            Bundle bundle = (obj == null || !(obj instanceof Bundle)) ? null : (Bundle) obj;
            Bundle bundle2 = bundle != null ? bundle.getBundle(MediaControlsVisibilityManager.MEDIA_CONTROLS_VISIBILITY_STATE) : null;
            if (bundle2 != null) {
                MediaControlsVisibilityManager.this.restoreVisibilityState(bundle2);
            } else {
                Log.v(MediaControlsVisibilityManager.TAG, "No saved visibility state bundle found.  Restoration aborted.");
            }
        }
    }
}
