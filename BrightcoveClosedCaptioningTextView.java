package com.brightcove.player.captioning;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.brightcove.player.C1217R;
import com.brightcove.player.pictureinpicture.PictureInPictureManager;

/* loaded from: classes2.dex */
public class BrightcoveClosedCaptioningTextView extends TextView {
    public static final String TAG = "BrightcoveClosedCaptioningTextView";
    private int edgeAttribute;

    public BrightcoveClosedCaptioningTextView(Context context) {
        super(context);
        this.edgeAttribute = 0;
        initCaptionsTextView();
    }

    public BrightcoveClosedCaptioningTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.edgeAttribute = 0;
        initCaptionsTextView();
    }

    public BrightcoveClosedCaptioningTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.edgeAttribute = 0;
        initCaptionsTextView();
    }

    protected void initCaptionsTextView() {
        setSingleLine(false);
    }

    public void setStyle(BrightcoveCaptionStyle brightcoveCaptionStyle) {
        int iEdgeColor = brightcoveCaptionStyle.edgeColor();
        this.edgeAttribute = brightcoveCaptionStyle.edgeType();
        setTypeface(Typeface.create(brightcoveCaptionStyle.typeface(), 0));
        int iRound = Math.round((getResources().getDisplayMetrics().densityDpi * 2.0f) / 160.0f);
        int i = this.edgeAttribute;
        if (i == 0) {
            setShadowLayer(0.0f, 0.0f, 0.0f, 0);
        } else if (i == 3) {
            float f = iRound;
            setShadowLayer(f, f / 2.0f, 0.0f, iEdgeColor);
        } else if (i == 4) {
            setShadowLayer(iRound, (-iRound) / 2.0f, 0.0f, iEdgeColor);
        } else if (i == 1) {
            setShadowLayer(iRound, 0.0f, 0.0f, iEdgeColor);
        } else if (i == 2) {
            float f2 = iRound;
            setShadowLayer(f2, f2, f2, iEdgeColor);
        }
        if (getText().equals("")) {
            return;
        }
        int opacityColor = getOpacityColor(brightcoveCaptionStyle.windowColor(), brightcoveCaptionStyle.windowOpacity());
        ViewParent parent = getParent();
        if (parent != null && ((ViewGroup) parent).getId() == C1217R.id.caption_block) {
            ((LinearLayout) parent).setBackgroundColor(opacityColor);
        } else {
            if (this.edgeAttribute == 1) {
                opacityColor = Color.argb(Color.alpha(opacityColor) / 5, Color.red(opacityColor), Color.green(opacityColor), Color.blue(opacityColor));
            }
            setBackgroundColor(opacityColor);
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        SpannableString spannableString = new SpannableString(getText());
        int length = getText().length();
        int opacityColor2 = getOpacityColor(brightcoveCaptionStyle.foregroundColor(), brightcoveCaptionStyle.foregroundOpacity());
        int opacityColor3 = getOpacityColor(brightcoveCaptionStyle.backgroundColor(), brightcoveCaptionStyle.backgroundOpacity());
        if (this.edgeAttribute == 1) {
            opacityColor3 = Color.argb(Color.alpha(opacityColor3) / 4, Color.red(opacityColor3), Color.green(opacityColor3), Color.blue(opacityColor3));
        }
        spannableString.setSpan(new ForegroundColorSpan(opacityColor2), 0, length, 33);
        spannableString.setSpan(new BackgroundColorSpan(opacityColor3), 0, length, 33);
        Float fValueOf = Float.valueOf(24.0f);
        Float fValueOf2 = Float.valueOf(Float.parseFloat(brightcoveCaptionStyle.fontSize()));
        PictureInPictureManager pictureInPictureManager = PictureInPictureManager.getInstance();
        if (pictureInPictureManager.isInPictureInPictureMode()) {
            fValueOf2 = Float.valueOf(fValueOf2.floatValue() * pictureInPictureManager.getBrightcovePictureInPictureParams().getClosedCaptionsReductionScaleFactor());
        }
        if (fValueOf2.floatValue() > 0.0f && fValueOf.floatValue() > 0.0f) {
            setTextSize(fValueOf2.floatValue() * fValueOf.floatValue());
        }
        spannableStringBuilder.append((CharSequence) spannableString);
        setText(spannableStringBuilder);
    }

    private int getOpacityColor(int i, int i2) {
        return Color.argb(Color.alpha(i2), Color.red(i), Color.green(i), Color.blue(i));
    }

    @Override // android.widget.TextView, android.view.View
    public void onDraw(Canvas canvas) {
        if (this.edgeAttribute == 1) {
            for (int i = 0; i < 4; i++) {
                super.onDraw(canvas);
            }
        }
        super.onDraw(canvas);
    }
}
