package com.brightcove.player.controller;

import android.os.Build;
import android.text.TextUtils;
import android.util.Pair;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.Objects;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/* loaded from: classes2.dex */
public class BrightcoveSourceSelector implements SourceSelector {
    private static final String HEVC_CODEC_NAME = "hvc1";
    private final Integer DEFAULT_BIT_RATE;
    private final HlsSourceSelector hlsSourceSelector;
    private boolean preferHls;

    private int getMinimumHLSVersion() {
        return 14;
    }

    public BrightcoveSourceSelector() {
        this.preferHls = Build.VERSION.SDK_INT >= getMinimumHLSVersion();
        this.hlsSourceSelector = new HlsSourceSelector();
        this.DEFAULT_BIT_RATE = 262144;
    }

    public boolean isPreferHls() {
        return this.preferHls;
    }

    public void setPreferHls(boolean z) {
        this.preferHls = z;
    }

    @Override // com.brightcove.player.controller.SourceSelector
    public Source selectSource(Video video) throws NoSourceFoundException {
        Source sourceSelectSource;
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        Map<DeliveryType, SourceCollection> sourceCollections = video.getSourceCollections();
        if (sourceCollections == null || sourceCollections.size() == 0) {
            throw new NoSourceFoundException();
        }
        if (this.preferHls) {
            try {
                sourceSelectSource = this.hlsSourceSelector.selectSource(video);
            } catch (NoSourceFoundException unused) {
            }
        } else {
            sourceSelectSource = null;
        }
        if (sourceSelectSource == null && sourceCollections.containsKey(DeliveryType.MP4)) {
            Pair<SourceCollection, SourceCollection> pairSplitSourceCollectionByHTTPS = splitSourceCollectionByHTTPS(sourceCollections.get(DeliveryType.MP4));
            sourceSelectSource = findBestSourceByBitRate((SourceCollection) (!((SourceCollection) pairSplitSourceCollectionByHTTPS.first).getSources().isEmpty() ? pairSplitSourceCollectionByHTTPS.first : pairSplitSourceCollectionByHTTPS.second), this.DEFAULT_BIT_RATE);
        }
        if (sourceSelectSource == null) {
            SourceCollection sourceCollection = sourceCollections.get(DeliveryType.UNKNOWN);
            sourceSelectSource = sourceCollection != null ? selectSource(sourceCollection.getSources()) : null;
        }
        if (sourceSelectSource == null || sourceSelectSource.getUrl() == null) {
            throw new NoSourceFoundException();
        }
        return sourceSelectSource;
    }

    private Pair<SourceCollection, SourceCollection> splitSourceCollectionByHTTPS(SourceCollection sourceCollection) {
        HashSet hashSet = new HashSet();
        HashSet hashSet2 = new HashSet();
        Set<Source> sources = sourceCollection != null ? sourceCollection.getSources() : null;
        if (sources != null && !sources.isEmpty()) {
            for (Source source : sources) {
                if (source != null && source.getUrl() != null) {
                    if (source.getUrl().startsWith("https")) {
                        hashSet.add(source);
                    } else {
                        hashSet2.add(source);
                    }
                }
            }
        }
        return Pair.create(new SourceCollection(hashSet, DeliveryType.MP4), new SourceCollection(hashSet2, DeliveryType.MP4));
    }

    public static Source findBestSourceByBitRate(SourceCollection sourceCollection, Integer num) {
        int iAbs;
        if (sourceCollection == null || sourceCollection.getSources().size() == 0) {
            return null;
        }
        Source next = sourceCollection.getSources().iterator().next();
        int i = Integer.MAX_VALUE;
        for (Source source : sourceCollection.getSources()) {
            if (source.getBitRate() != null && source.getBitRate().intValue() > 0 && (iAbs = Math.abs(source.getBitRate().intValue() - num.intValue())) <= i) {
                next = source;
                i = iAbs;
            }
        }
        return next;
    }

    public static Set<Source> findSourcesByProfileVersion(SourceCollection sourceCollection, String str) {
        Object obj;
        Objects.requireNonNull(sourceCollection, "SourceCollection must not be null");
        Objects.requireNonNull(str, "ProfileVersion must not be null");
        HashSet hashSet = new HashSet();
        DeliveryType deliveryType = sourceCollection.getDeliveryType();
        for (Source source : sourceCollection.getSources()) {
            Map<String, Object> properties = source.getProperties();
            if (deliveryType == DeliveryType.HLS && (obj = properties.get(Source.Fields.EXT_X_VERSION)) != null && obj.equals(str)) {
                hashSet.add(source);
            }
        }
        return hashSet;
    }

    public static Source selectSource(Set<Source> set) {
        Source source = null;
        if (set != null && !set.isEmpty()) {
            for (Source source2 : set) {
                if (source == null || source2.getUrl().startsWith("https")) {
                    source = source2;
                }
            }
        }
        return source;
    }

    public static SourceCollection findHEVCSources(SourceCollection sourceCollection) {
        Objects.requireNonNull(sourceCollection, "SourceCollection must not be null");
        HashSet hashSet = new HashSet();
        DeliveryType deliveryType = sourceCollection.getDeliveryType();
        for (Source source : sourceCollection.getSources()) {
            String url = source.getUrl();
            if (!TextUtils.isEmpty(url) && url.contains(HEVC_CODEC_NAME)) {
                hashSet.add(source);
            }
        }
        return !hashSet.isEmpty() ? new SourceCollection(hashSet, deliveryType) : SourceCollection.EMPTY;
    }

    public static SourceCollection findNonHEVCSources(SourceCollection sourceCollection) {
        Objects.requireNonNull(sourceCollection, "SourceCollection must not be null");
        HashSet hashSet = new HashSet();
        DeliveryType deliveryType = sourceCollection.getDeliveryType();
        for (Source source : sourceCollection.getSources()) {
            String url = source.getUrl();
            if (!TextUtils.isEmpty(url) && !url.contains(HEVC_CODEC_NAME)) {
                hashSet.add(source);
            }
        }
        return !hashSet.isEmpty() ? new SourceCollection(hashSet, deliveryType) : SourceCollection.EMPTY;
    }
}
