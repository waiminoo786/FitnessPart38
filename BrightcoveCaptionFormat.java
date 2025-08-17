package com.brightcove.player.captioning;

import android.media.MediaFormat;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import java.util.List;

/* loaded from: classes2.dex */
public class BrightcoveCaptionFormat {
    public static final String BRIGHTCOVE_SCHEME = "brightcove://";
    private static final String TAG = "BrightcoveCaptionFormat";
    private boolean hasInBandMetadataTrackDispatchType;
    private boolean isDefault;
    private String label;
    private String language;
    private String type;

    public String type() {
        return this.type;
    }

    public String language() {
        return this.language;
    }

    public String label() {
        return this.label;
    }

    public boolean hasInBandMetadataTrackDispatchType() {
        return this.hasInBandMetadataTrackDispatchType;
    }

    public boolean isDefault() {
        return this.isDefault;
    }

    private BrightcoveCaptionFormat(String str, String str2, String str3, boolean z, boolean z2) {
        if (TextUtils.isEmpty(str)) {
            throw new NullPointerException("type property was null");
        }
        this.type = str;
        if (TextUtils.isEmpty(str2)) {
            throw new NullPointerException("language property was null");
        }
        this.language = str2;
        if (!TextUtils.isEmpty(str3)) {
            this.label = str3;
        } else {
            Log.i(TAG, "Label caption property was empty, using the language code as fallback");
            this.label = this.language;
        }
        this.hasInBandMetadataTrackDispatchType = z;
        this.isDefault = z2;
    }

    public static BrightcoveCaptionFormat createCaptionFormat(String str, String str2) {
        return createCaptionFormat(str, str2, "");
    }

    public static BrightcoveCaptionFormat createCaptionFormat(String str, String str2, String str3) {
        return builder().type(str).language(str2).label(str3).hasInBandMetadataTrackDispatchType(false).isDefault(false).build();
    }

    public static MediaFormat convertCaptionFormat(BrightcoveCaptionFormat brightcoveCaptionFormat) {
        return MediaFormat.createSubtitleFormat(brightcoveCaptionFormat.type(), brightcoveCaptionFormat.language());
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean hasInBandMetadataTrackDispatchType;
        private boolean isDefault;
        private String label;
        private String language;
        private String type;

        public Builder type(String str) {
            this.type = str;
            return this;
        }

        public Builder language(String str) {
            this.language = str;
            return this;
        }

        public Builder label(String str) {
            this.label = str;
            return this;
        }

        public Builder hasInBandMetadataTrackDispatchType(boolean z) {
            this.hasInBandMetadataTrackDispatchType = z;
            return this;
        }

        public Builder isDefault(boolean z) {
            this.isDefault = z;
            return this;
        }

        public BrightcoveCaptionFormat build() {
            return new BrightcoveCaptionFormat(this.type, this.language, this.label, this.hasInBandMetadataTrackDispatchType, this.isDefault);
        }
    }

    public String toString() {
        return getClass().getSimpleName() + "{type=" + this.type + ", language=" + this.language + ", label=" + this.label + ", hasInBandMetadataTrackDispatchType=" + this.hasInBandMetadataTrackDispatchType + ", isDefault=" + this.isDefault + "}";
    }

    public void validate() {
        if (language().length() < 2) {
            throw new IllegalStateException("Language Code incorrect. ");
        }
    }

    public static Pair<Uri, BrightcoveCaptionFormat> findMatchingLanguageIgnoreMimeType(List<? extends Pair<Uri, BrightcoveCaptionFormat>> list, BrightcoveCaptionFormat brightcoveCaptionFormat) {
        if (brightcoveCaptionFormat == null || brightcoveCaptionFormat.language() == null || list == null || list.isEmpty()) {
            return null;
        }
        for (Pair<Uri, BrightcoveCaptionFormat> pair : list) {
            BrightcoveCaptionFormat brightcoveCaptionFormat2 = (BrightcoveCaptionFormat) pair.second;
            if (brightcoveCaptionFormat2 != null && brightcoveCaptionFormat2.language().equalsIgnoreCase(brightcoveCaptionFormat.language())) {
                return pair;
            }
        }
        return null;
    }
}
