package com.brightcove.player.dash;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import com.brightcove.player.edge.OfflineStoreManager;
import com.brightcove.player.util.MediaSourceUtil;
import com.google.android.exoplayer2.offline.StreamKey;
import com.google.android.exoplayer2.source.dash.manifest.AdaptationSet;
import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.source.dash.manifest.Representation;
import com.google.android.exoplayer2.upstream.ParsingLoadable;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes2.dex */
public class OfflineDashManifestParser implements ParsingLoadable.Parser<DashManifest> {
    private final OfflineStoreManager storeManager;
    private final DashManifestParser wrappedManifestParser;

    public OfflineDashManifestParser(DashManifestParser dashManifestParser, Context context) {
        this.wrappedManifestParser = dashManifestParser;
        this.storeManager = OfflineStoreManager.getInstance(context);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.google.android.exoplayer2.upstream.ParsingLoadable.Parser
    public DashManifest parse(Uri uri, InputStream inputStream) throws XmlPullParserException, IOException {
        DashManifest dashManifest = this.wrappedManifestParser.parse(uri, inputStream);
        ArrayList<StreamKey> arrayListCreateOfflineFilter = createOfflineFilter(dashManifest);
        return !arrayListCreateOfflineFilter.isEmpty() ? dashManifest.copy((List<StreamKey>) arrayListCreateOfflineFilter) : dashManifest;
    }

    private ArrayList<StreamKey> createOfflineFilter(DashManifest dashManifest) {
        ArrayList<StreamKey> arrayList = new ArrayList<>();
        int periodCount = dashManifest.getPeriodCount();
        for (int i = 0; i < periodCount; i++) {
            Iterator<AdaptationSet> it = dashManifest.getPeriod(i).adaptationSets.iterator();
            int i2 = 0;
            while (it.hasNext()) {
                Iterator<Representation> it2 = it.next().representations.iterator();
                int i3 = 0;
                while (it2.hasNext()) {
                    String string = MediaSourceUtil.findInitializationUri(it2.next()).toString();
                    if (!TextUtils.isEmpty(string) && this.storeManager.findOfflineAssetUri(Uri.parse(string)) != null) {
                        arrayList.add(new StreamKey(i, i2, i3));
                    }
                    i3++;
                }
                i2++;
            }
        }
        return arrayList;
    }
}
