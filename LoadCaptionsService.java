package com.brightcove.player.captioning;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.AsyncTask;
import com.brightcove.player.captioning.tasks.LoadCaptionsTask;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.model.CaptionType;

@Emits(events = {})
@ListensFor(events = {})
/* loaded from: classes2.dex */
public class LoadCaptionsService extends AbstractComponent {
    private ContentResolver contentResolver;

    public LoadCaptionsService(EventEmitter eventEmitter, ContentResolver contentResolver) {
        super(eventEmitter, LoadCaptionsService.class);
        if (eventEmitter == null) {
            throw new IllegalArgumentException("must provide an EventEmitter");
        }
        this.contentResolver = contentResolver;
    }

    public void loadCaptions(Uri uri, String str) {
        if (uri != null) {
            CaptionType captionTypeFromString = CaptionType.fromString(str);
            if (captionTypeFromString == null) {
                captionTypeFromString = determineCaptionType(uri);
            }
            if (captionTypeFromString != null) {
                new LoadCaptionsTask(this.eventEmitter, this.contentResolver, captionTypeFromString).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, uri);
                return;
            }
            throw new IllegalArgumentException("unknown caption type");
        }
        throw new IllegalArgumentException("must provide a valid Uri");
    }

    private CaptionType determineCaptionType(Uri uri) {
        String path = uri.getPath();
        if (path.endsWith(".ttml") || path.endsWith(".dfxp") || path.endsWith(".xml")) {
            return CaptionType.TTML;
        }
        if (path.endsWith(".vtt")) {
            return CaptionType.WEBVTT;
        }
        return CaptionType.UNKNOWN;
    }
}
