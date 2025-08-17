package com.brightcove.player.analytics;

import io.requery.meta.EntityModel;
import io.requery.meta.EntityModelBuilder;

/* loaded from: classes2.dex */
public class Models {
    public static final EntityModel DEFAULT = new EntityModelBuilder("default").addType(AnalyticsEvent.$TYPE).build();

    private Models() {
    }
}
