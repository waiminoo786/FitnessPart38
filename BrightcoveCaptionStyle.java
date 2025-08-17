package com.brightcove.player.captioning;

import android.util.Log;
import androidx.core.view.InputDeviceCompat;
import com.brightcove.player.captioning.AutoParcel_BrightcoveCaptionStyle;

/* loaded from: classes2.dex */
public abstract class BrightcoveCaptionStyle {

    public interface Builder {
        Builder backgroundColor(int i);

        Builder backgroundOpacity(int i);

        BrightcoveCaptionStyle build();

        Builder edgeColor(int i);

        Builder edgeType(int i);

        Builder fontSize(String str);

        Builder foregroundColor(int i);

        Builder foregroundOpacity(int i);

        Builder preset(int i);

        Builder typeface(String str);

        Builder windowColor(int i);

        Builder windowOpacity(int i);
    }

    public abstract int backgroundColor();

    public abstract int backgroundOpacity();

    public abstract int edgeColor();

    public abstract int edgeType();

    public abstract String fontSize();

    public abstract int foregroundColor();

    public abstract int foregroundOpacity();

    public abstract int preset();

    public abstract String typeface();

    public void validate() {
    }

    public abstract int windowColor();

    public abstract int windowOpacity();

    public static BrightcoveCaptionStyle createCaptionStyle(String str, String str2, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        return builder().preset(-1).fontSize(str).typeface(str2).foregroundColor(i).foregroundOpacity(i2).edgeType(i3).edgeColor(i4).backgroundColor(i5).backgroundOpacity(i6).windowColor(i7).windowOpacity(i8).build();
    }

    public static BrightcoveCaptionStyle createCaptionStyleFromPreset(String str, int i) {
        int i2;
        int i3;
        if (i != 1) {
            i2 = InputDeviceCompat.SOURCE_ANY;
            if (i == 2) {
                i3 = -16777216;
            } else if (i != 3) {
                i3 = -16777216;
                i2 = -1;
            } else {
                i3 = -16776961;
            }
        } else {
            i2 = -16777216;
            i3 = -1;
        }
        return builder().preset(i).fontSize(str).typeface("sans-serif").foregroundColor(i2).foregroundOpacity(-1).edgeType(0).edgeColor(-16777216).backgroundColor(i3).backgroundOpacity(-1).windowColor(0).windowOpacity(0).build();
    }

    public static BrightcoveCaptionStyle updateStyleByPreferenceKey(BrightcoveCaptionStyle brightcoveCaptionStyle, String str, Object obj) {
        String strTypeface;
        String strFontSize;
        int iForegroundColor;
        int iForegroundOpacity;
        int iEdgeType;
        int iEdgeColor;
        int iBackgroundColor;
        int iBackgroundOpacity;
        int iWindowColor;
        int iWindowOpacity;
        strTypeface = brightcoveCaptionStyle.typeface();
        strFontSize = brightcoveCaptionStyle.fontSize();
        iForegroundColor = brightcoveCaptionStyle.foregroundColor();
        iForegroundOpacity = brightcoveCaptionStyle.foregroundOpacity();
        iEdgeType = brightcoveCaptionStyle.edgeType();
        iEdgeColor = brightcoveCaptionStyle.edgeColor();
        iBackgroundColor = brightcoveCaptionStyle.backgroundColor();
        iBackgroundOpacity = brightcoveCaptionStyle.backgroundOpacity();
        iWindowColor = brightcoveCaptionStyle.windowColor();
        iWindowOpacity = brightcoveCaptionStyle.windowOpacity();
        str.hashCode();
        switch (str) {
            case "captioning_window_color":
                iWindowColor = ((Integer) obj).intValue();
                break;
            case "captioning_window_opacity":
                iWindowOpacity = ((Integer) obj).intValue();
                break;
            case "captioning_background_opacity":
                iBackgroundOpacity = ((Integer) obj).intValue();
                break;
            case "captioning_font_size":
                strFontSize = (String) obj;
                break;
            case "captioning_background_color":
                iBackgroundColor = ((Integer) obj).intValue();
                break;
            case "captioning_foreground_color":
                iForegroundColor = ((Integer) obj).intValue();
                break;
            case "captioning_typeface":
                strTypeface = (String) obj;
                break;
            case "captioning_edge_color":
                iEdgeColor = ((Integer) obj).intValue();
                break;
            case "captioning_edge_type":
                iEdgeType = ((Integer) obj).intValue();
                break;
            case "captioning_foreground_opacity":
                iForegroundOpacity = ((Integer) obj).intValue();
                break;
            default:
                Log.v("BrightcoveCaptionStyle", "Unexpected preference: " + str);
                break;
        }
        if (iBackgroundColor == 0) {
            iBackgroundOpacity = 0;
        }
        return builder().preset(brightcoveCaptionStyle.preset()).fontSize(strFontSize).typeface(strTypeface).foregroundColor(iForegroundColor).foregroundOpacity(iForegroundOpacity).edgeType(iEdgeType).edgeColor(iEdgeColor).backgroundColor(iBackgroundColor).backgroundOpacity(iBackgroundOpacity).windowColor(iWindowColor).windowOpacity(iWindowColor != 0 ? iWindowOpacity : 0).build();
    }

    public static Builder builder() {
        return new AutoParcel_BrightcoveCaptionStyle.Builder();
    }
}
