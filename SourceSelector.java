package com.brightcove.player.controller;

import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;

/* loaded from: classes2.dex */
public interface SourceSelector {
    Source selectSource(Video video) throws NoSourceFoundException;
}
