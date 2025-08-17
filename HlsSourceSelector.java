package com.brightcove.player.controller;

import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.Objects;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class HlsSourceSelector implements SourceSelector {
    private static final String VERSION_NOT_FOUND = "-1";

    @Override // com.brightcove.player.controller.SourceSelector
    public Source selectSource(Video video) throws NoSourceFoundException {
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        Map<DeliveryType, SourceCollection> sourceCollections = video.getSourceCollections();
        SourceCollection sourceCollection = (sourceCollections == null || sourceCollections.size() <= 0) ? null : sourceCollections.get(DeliveryType.HLS);
        if (sourceCollection != null && !sourceCollection.getSources().isEmpty()) {
            SourceCollection sourceCollectionFilterHEVCSourcesIfAvailable = filterHEVCSourcesIfAvailable(sourceCollection);
            SortedMap<String, SourceCollection> sortedMapSplitByVersion = splitByVersion(sourceCollectionFilterHEVCSourcesIfAvailable);
            SourceCollection sourceCollection2 = sortedMapSplitByVersion.get(sortedMapSplitByVersion.lastKey());
            sourceSelectSource = sourceCollection2 != null ? BrightcoveSourceSelector.selectSource(sourceCollection2.getSources()) : null;
            if (sourceSelectSource == null) {
                sourceSelectSource = BrightcoveSourceSelector.selectSource(sourceCollectionFilterHEVCSourcesIfAvailable.getSources());
            }
        }
        if (sourceSelectSource != null) {
            return sourceSelectSource;
        }
        throw new NoSourceFoundException();
    }

    private SourceCollection filterHEVCSourcesIfAvailable(SourceCollection sourceCollection) {
        Objects.requireNonNull(sourceCollection, "SourceCollection cannot be null");
        SourceCollection sourceCollectionFindHEVCSources = BrightcoveSourceSelector.findHEVCSources(sourceCollection);
        return sourceCollectionFindHEVCSources == SourceCollection.EMPTY ? sourceCollection : sourceCollectionFindHEVCSources;
    }

    private SortedMap<String, SourceCollection> splitByVersion(SourceCollection sourceCollection) {
        Objects.requireNonNull(sourceCollection, "SourceCollection must not be null");
        if (sourceCollection.getDeliveryType() != DeliveryType.HLS) {
            throw new IllegalArgumentException("The Source collection must be of type HLS");
        }
        TreeMap treeMap = new TreeMap();
        for (Source source : sourceCollection.getSources()) {
            Object obj = source.getProperties().get(Source.Fields.EXT_X_VERSION);
            String string = obj == null ? VERSION_NOT_FOUND : obj.toString();
            SourceCollection sourceCollection2 = (SourceCollection) treeMap.get(string);
            if (sourceCollection2 == null) {
                sourceCollection2 = new SourceCollection(sourceCollection.getProperties());
                treeMap.put(string, sourceCollection2);
            }
            sourceCollection2.getSources().add(source);
        }
        return treeMap;
    }
}
