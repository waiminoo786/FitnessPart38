package com.brightcove.player.controller;

import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import java.util.Map;

@Deprecated
/* loaded from: classes2.dex */
public class ExoPlayerSourceSelectionController extends DefaultSourceSelectionController {
    public ExoPlayerSourceSelectionController(EventEmitter eventEmitter) {
        super(eventEmitter);
    }

    @Override // com.brightcove.player.controller.DefaultSourceSelectionController, com.brightcove.player.controller.SourceSelector
    public Source selectSource(Video video) throws NoSourceFoundException {
        SourceCollection sourceCollection;
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        Map<DeliveryType, SourceCollection> sourceCollections = video.getSourceCollections();
        if (sourceCollections == null || sourceCollections.size() == 0) {
            throw new NoSourceFoundException();
        }
        Source sourceSelectSource = (!sourceCollections.containsKey(DeliveryType.DASH) || (sourceCollection = sourceCollections.get(DeliveryType.DASH)) == null) ? null : selectSource(sourceCollection.getSources());
        return sourceSelectSource == null ? super.selectSource(video) : sourceSelectSource;
    }
}
