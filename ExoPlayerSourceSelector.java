package com.brightcove.player.controller;

import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import java.util.Map;

/* loaded from: classes2.dex */
public final class ExoPlayerSourceSelector implements SourceSelector {
    private final BrightcoveSourceSelector mBrightcoveSourceSelector = new BrightcoveSourceSelector();

    @Override // com.brightcove.player.controller.SourceSelector
    public Source selectSource(Video video) throws NoSourceFoundException {
        Source sourceSelectSource;
        SourceCollection sourceCollection;
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        Map<DeliveryType, SourceCollection> sourceCollections = video.getSourceCollections();
        if (sourceCollections == null || sourceCollections.size() == 0) {
            throw new NoSourceFoundException();
        }
        if (!sourceCollections.containsKey(DeliveryType.DASH) || (sourceCollection = sourceCollections.get(DeliveryType.DASH)) == null) {
            sourceSelectSource = null;
        } else {
            SourceCollection sourceCollectionFindHEVCSources = BrightcoveSourceSelector.findHEVCSources(sourceCollection);
            if (sourceCollectionFindHEVCSources != SourceCollection.EMPTY) {
                sourceCollection = sourceCollectionFindHEVCSources;
            }
            sourceSelectSource = BrightcoveSourceSelector.selectSource(sourceCollection.getSources());
        }
        return sourceSelectSource == null ? this.mBrightcoveSourceSelector.selectSource(video) : sourceSelectSource;
    }
}
