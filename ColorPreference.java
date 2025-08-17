package com.brightcove.player.captioning.preferences;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.brightcove.player.C1217R;

/* loaded from: classes2.dex */
public class ColorPreference extends ListDialogPreference {
    private ColorDrawable previewColor;
    private boolean previewEnabled;

    public ColorPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setDialogLayoutResource(C1217R.layout.grid_picker_dialog);
        setListItemLayoutResource(C1217R.layout.color_picker_item);
    }

    public void setPreviewEnabled(boolean z) {
        if (this.previewEnabled != z) {
            this.previewEnabled = z;
            if (z) {
                setWidgetLayoutResource(C1217R.layout.preference_color);
            } else {
                setWidgetLayoutResource(0);
            }
        }
    }

    @Override // android.preference.Preference
    public boolean shouldDisableDependents() {
        return Color.alpha(getValue()) == 0 || super.shouldDisableDependents();
    }

    @Override // com.brightcove.player.captioning.preferences.ListDialogPreference
    protected CharSequence getTitleAt(int i) {
        CharSequence titleAt = super.getTitleAt(i);
        if (titleAt != null) {
            return titleAt;
        }
        int valueAt = getValueAt(i);
        return getContext().getString(C1217R.string.color_custom, Integer.valueOf(Color.red(valueAt)), Integer.valueOf(Color.green(valueAt)), Integer.valueOf(Color.blue(valueAt)));
    }

    @Override // android.preference.Preference
    protected void onBindView(View view) {
        super.onBindView(view);
        if (this.previewEnabled) {
            ImageView imageView = (ImageView) view.findViewById(C1217R.id.color_preview);
            int value = getValue();
            if (Color.alpha(value) < 255) {
                imageView.setBackgroundResource(C1217R.drawable.transparency_tileable);
            } else {
                imageView.setBackground(null);
            }
            ColorDrawable colorDrawable = this.previewColor;
            if (colorDrawable == null) {
                ColorDrawable colorDrawable2 = new ColorDrawable(value);
                this.previewColor = colorDrawable2;
                imageView.setImageDrawable(colorDrawable2);
            } else {
                colorDrawable.setColor(value);
            }
            CharSequence summary = getSummary();
            if (!TextUtils.isEmpty(summary)) {
                imageView.setContentDescription(summary);
            } else {
                imageView.setContentDescription(null);
            }
            imageView.setAlpha(isEnabled() ? 1.0f : 0.2f);
        }
    }

    @Override // com.brightcove.player.captioning.preferences.ListDialogPreference
    protected void onBindListItem(View view, int i) {
        int valueAt = getValueAt(i);
        int iAlpha = Color.alpha(valueAt);
        ImageView imageView = (ImageView) view.findViewById(C1217R.id.color_swatch);
        if (iAlpha < 255) {
            imageView.setBackgroundResource(C1217R.drawable.transparency_tileable);
        } else {
            imageView.setBackground(null);
        }
        Drawable drawable = imageView.getDrawable();
        if (drawable instanceof ColorDrawable) {
            ((ColorDrawable) drawable).setColor(valueAt);
        } else {
            imageView.setImageDrawable(new ColorDrawable(valueAt));
        }
        CharSequence titleAt = getTitleAt(i);
        if (titleAt != null) {
            ((TextView) view.findViewById(C1217R.id.summary)).setText(titleAt);
        }
    }
}
