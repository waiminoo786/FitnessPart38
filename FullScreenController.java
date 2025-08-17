package com.brightcove.player.controller;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.util.Objects;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes2.dex */
public final class FullScreenController {
    private static final String TAG = "FullScreenController";
    private ActionBar actionBar;
    private Window activityWindow;
    private EventEmitter eventEmitter;
    private boolean isFullscreen = false;
    private Integer originalLayoutParamsHeight;
    private Integer originalLayoutParamsWidth;
    private final BaseVideoView videoView;

    public FullScreenController(BaseVideoView baseVideoView) {
        this.videoView = (BaseVideoView) Objects.requireNonNull(baseVideoView, "BaseVideoView cannot be null");
        this.eventEmitter = baseVideoView.getEventEmitter();
        Activity activity = getActivity(baseVideoView.getContext());
        if (activity == null || this.eventEmitter == null) {
            Log.wtf(TAG, getErrorMessage(activity, this.eventEmitter));
            return;
        }
        this.actionBar = activity.getActionBar();
        this.activityWindow = activity.getWindow();
        this.eventEmitter.mo198on(EventType.ENTER_FULL_SCREEN, new EnterFullScreenHandler());
        this.eventEmitter.mo198on(EventType.EXIT_FULL_SCREEN, new ExitFullScreenHandler());
        this.eventEmitter.mo198on(EventType.DID_ENTER_FULL_SCREEN, new EventListener() { // from class: com.brightcove.player.controller.FullScreenController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m166x532d7a33(event);
            }
        });
        this.eventEmitter.mo198on(EventType.DID_EXIT_FULL_SCREEN, new EventListener() { // from class: com.brightcove.player.controller.FullScreenController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m167x7c81cf74(event);
            }
        });
    }

    /* renamed from: lambda$new$0$com-brightcove-player-controller-FullScreenController */
    /* synthetic */ void m166x532d7a33(Event event) {
        this.isFullscreen = true;
    }

    /* renamed from: lambda$new$1$com-brightcove-player-controller-FullScreenController */
    /* synthetic */ void m167x7c81cf74(Event event) {
        this.isFullscreen = false;
    }

    private Activity getActivity(Context context) {
        Objects.requireNonNull(context, "Context cannot be null");
        if (context instanceof Activity) {
            return (Activity) context;
        }
        if (context instanceof ContextWrapper) {
            return getActivity(((ContextWrapper) context).getBaseContext());
        }
        return null;
    }

    public boolean isFullScreen() {
        return this.isFullscreen;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setActionBarVisibility(boolean z) {
        ActionBar actionBar = this.actionBar;
        if (actionBar != null) {
            if (z) {
                actionBar.show();
            } else {
                actionBar.hide();
            }
        }
    }

    private String getErrorMessage(Activity activity, EventEmitter eventEmitter) {
        StringBuilder sb = new StringBuilder("Aborting because ");
        if (activity == null && eventEmitter != null) {
            sb.append("the video view context is invalid (not an Activity)");
        } else if (activity != null && eventEmitter == null) {
            sb.append("the event emitter is invalid, it is null");
        } else {
            sb.append("both the video view context is invalid (not an Activity) and the event emitter is invalid, it is null");
        }
        sb.append(".");
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Map<String, Object> getPropertiesWithPlayheadPosition() {
        HashMap map = new HashMap();
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(this.videoView.getCurrentPosition()));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.videoView.getCurrentPositionLong()));
        return map;
    }

    private class EnterFullScreenHandler implements EventListener {
        private EnterFullScreenHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            onEnterFullScreen();
            FullScreenController.this.eventEmitter.emit(EventType.DID_ENTER_FULL_SCREEN, FullScreenController.this.getPropertiesWithPlayheadPosition());
        }

        private void onEnterFullScreen() {
            FullScreenController.this.setActionBarVisibility(false);
            WindowManager.LayoutParams attributes = FullScreenController.this.activityWindow.getAttributes();
            attributes.flags |= 1024;
            FullScreenController.this.activityWindow.setAttributes(attributes);
            ViewGroup.LayoutParams layoutParams = FullScreenController.this.videoView.getLayoutParams();
            FullScreenController.this.originalLayoutParamsWidth = Integer.valueOf(layoutParams.width);
            FullScreenController.this.originalLayoutParamsHeight = Integer.valueOf(layoutParams.height);
            Log.v(FullScreenController.TAG, String.format(Locale.getDefault(), "Saving normal screen size: %dx%d.", FullScreenController.this.originalLayoutParamsWidth, FullScreenController.this.originalLayoutParamsHeight));
            layoutParams.width = -1;
            layoutParams.height = -1;
            FullScreenController.this.videoView.setLayoutParams(layoutParams);
        }
    }

    private class ExitFullScreenHandler implements EventListener {
        private ExitFullScreenHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (FullScreenController.this.videoView.getRenderView() != null) {
                if (FullScreenController.this.videoView.getRenderView().isVrMode()) {
                    Log.d(FullScreenController.TAG, "Cannot exit fullscreen mode, when VR mode is active!");
                } else {
                    onExitFullScreen();
                    FullScreenController.this.eventEmitter.emit(EventType.DID_EXIT_FULL_SCREEN, FullScreenController.this.getPropertiesWithPlayheadPosition());
                }
            }
        }

        private void onExitFullScreen() {
            Log.v(FullScreenController.TAG, "Back to normal screen: " + FullScreenController.this.originalLayoutParamsWidth + "x" + FullScreenController.this.originalLayoutParamsHeight);
            if (FullScreenController.this.originalLayoutParamsWidth == null || FullScreenController.this.originalLayoutParamsHeight == null) {
                return;
            }
            FullScreenController.this.setActionBarVisibility(true);
            WindowManager.LayoutParams attributes = FullScreenController.this.activityWindow.getAttributes();
            attributes.flags ^= 1024;
            FullScreenController.this.activityWindow.setAttributes(attributes);
            ViewGroup.LayoutParams layoutParams = FullScreenController.this.videoView.getLayoutParams();
            layoutParams.width = FullScreenController.this.originalLayoutParamsWidth.intValue();
            layoutParams.height = FullScreenController.this.originalLayoutParamsHeight.intValue();
            FullScreenController.this.videoView.setLayoutParams(layoutParams);
            FullScreenController.this.originalLayoutParamsWidth = null;
            FullScreenController.this.originalLayoutParamsHeight = null;
        }
    }
}
