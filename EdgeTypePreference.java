package com.brightcove.player.captioning.preferences;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import com.brightcove.player.C1217R;
import com.brightcove.player.captioning.BrightcoveCaptionStyle;
import com.brightcove.player.captioning.BrightcoveClosedCaptioningTextView;

/* loaded from: classes2.dex */
public class EdgeTypePreference extends ListDialogPreference {
    private static final int DEFAULT_BACKGROUND_COLOR = 0;
    private static final int DEFAULT_EDGE_COLOR = -16777216;
    private static final float DEFAULT_FONT_SIZE = 32.0f;

    public EdgeTypePreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Resources resources = context.getResources();
        setValues(resources.getIntArray(C1217R.array.captioning_edge_type_selector_values));
        setTitles(resources.getStringArray(C1217R.array.captioning_edge_type_selector_titles));
        setDialogLayoutResource(C1217R.layout.grid_picker_dialog);
        setListItemLayoutResource(C1217R.layout.preset_picker_item);
    }

    @Override // android.preference.Preference
    public boolean shouldDisableDependents() {
        return getValue() == 0 || super.shouldDisableDependents();
    }

    @Override // com.brightcove.player.captioning.preferences.ListDialogPreference
    protected void onBindListItem(View view, int i) {
        BrightcoveClosedCaptioningTextView brightcoveClosedCaptioningTextView = (BrightcoveClosedCaptioningTextView) view.findViewById(C1217R.id.preview);
        brightcoveClosedCaptioningTextView.setStyle(BrightcoveCaptionStyle.updateStyleByPreferenceKey(BrightcoveCaptionStyle.updateStyleByPreferenceKey(BrightcoveCaptionStyle.updateStyleByPreferenceKey(BrightcoveCaptionStyle.createCaptionStyleFromPreset("1.0", 0), CaptionConstants.PREF_BACKGROUND_COLOR, 0), CaptionConstants.PREF_EDGE_COLOR, -16777216), CaptionConstants.PREF_EDGE_TYPE, Integer.valueOf(getValueAt(i))));
        brightcoveClosedCaptioningTextView.setTextSize(getContext().getResources().getDisplayMetrics().density * DEFAULT_FONT_SIZE);
        CharSequence titleAt = getTitleAt(i);
        if (titleAt != null) {
            ((TextView) view.findViewById(C1217R.id.summary)).setText(titleAt);
        }
    }
}
