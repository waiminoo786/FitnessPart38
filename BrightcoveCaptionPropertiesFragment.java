package com.brightcove.player.captioning;

import android.content.res.Resources;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.preference.SwitchPreference;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.brightcove.player.C1217R;
import com.brightcove.player.captioning.preferences.CaptionConstants;
import com.brightcove.player.captioning.preferences.ColorPreference;
import com.brightcove.player.captioning.preferences.EdgeTypePreference;
import com.brightcove.player.captioning.preferences.ListDialogPreference;
import com.brightcove.player.captioning.preferences.ListPreferenceWithSummary;
import com.brightcove.player.captioning.preferences.PresetPreference;
import com.brightcove.player.management.BrightcoveClosedCaptioningManager;

/* loaded from: classes2.dex */
public class BrightcoveCaptionPropertiesFragment extends PreferenceFragment implements Preference.OnPreferenceChangeListener, ListDialogPreference.OnValueChangedListener {
    public static final String TAG = "BrightcoveCaptionPropertiesFragment";
    private ColorPreference backgroundColor;
    private ColorPreference backgroundOpacity;
    private SwitchPreference captionsEnabled;
    private PreferenceCategory custom;
    private boolean customShowing;
    private ColorPreference edgeColor;
    private EdgeTypePreference edgeType;
    private ListPreferenceWithSummary fontSize;
    private ColorPreference foregroundColor;
    private ColorPreference foregroundOpacity;
    private PresetPreference preset;
    private BrightcoveClosedCaptioningTextView previewText;
    private PreferenceCategory standard;
    private ListPreferenceWithSummary typeface;
    private ColorPreference windowColor;
    private ColorPreference windowOpacity;

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onCreate(Bundle bundle) throws Resources.NotFoundException {
        super.onCreate(bundle);
        addPreferencesFromResource(C1217R.xml.brightcove_captioning_settings);
        setupPreferences();
        refreshShowingCustom();
        initializeListeners();
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(C1217R.layout.captioning_preview, viewGroup, false);
        ((ViewGroup) viewInflate.findViewById(C1217R.id.properties_fragment)).addView(super.onCreateView(layoutInflater, viewGroup, bundle), -1, -1);
        BrightcoveClosedCaptioningTextView brightcoveClosedCaptioningTextView = (BrightcoveClosedCaptioningTextView) viewInflate.findViewById(C1217R.id.preview_text);
        this.previewText = brightcoveClosedCaptioningTextView;
        brightcoveClosedCaptioningTextView.setStyle(BrightcoveClosedCaptioningManager.getInstance(getActivity()).getStyle());
        updatePreferencesEnabled(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean(CaptionConstants.PREF_MASTER_SWITCH, false));
        return viewInflate;
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
    }

    private void updatePreferencesEnabled(boolean z) {
        this.custom.setEnabled(z);
        this.standard.setEnabled(z);
        this.captionsEnabled.setEnabled(true);
        if (this.previewText.getParent() != null) {
            ((ViewGroup) this.previewText.getParent()).setVisibility(z ? 0 : 4);
        }
    }

    @Override // android.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object obj) {
        if (preference.getKey().equals(CaptionConstants.PREF_MASTER_SWITCH)) {
            updatePreferencesEnabled(((Boolean) obj).booleanValue());
            return true;
        }
        BrightcoveCaptionStyle brightcoveCaptionStyleUpdateStyleByPreferenceKey = BrightcoveCaptionStyle.updateStyleByPreferenceKey(BrightcoveClosedCaptioningManager.getInstance(getActivity()).getStyle(), preference.getKey(), obj);
        this.previewText.setStyle(brightcoveCaptionStyleUpdateStyleByPreferenceKey);
        BrightcoveClosedCaptioningManager.getInstance(getActivity()).setStyle(brightcoveCaptionStyleUpdateStyleByPreferenceKey);
        return true;
    }

    @Override // com.brightcove.player.captioning.preferences.ListDialogPreference.OnValueChangedListener
    public void onValueChanged(ListDialogPreference listDialogPreference, int i) {
        BrightcoveCaptionStyle brightcoveCaptionStyleUpdateStyleByPreferenceKey;
        if (listDialogPreference.getKey().equals(CaptionConstants.PREF_PRESET)) {
            brightcoveCaptionStyleUpdateStyleByPreferenceKey = ((PresetPreference) listDialogPreference).getStyleForPreset(i);
            refreshShowingCustom();
        } else {
            brightcoveCaptionStyleUpdateStyleByPreferenceKey = BrightcoveCaptionStyle.updateStyleByPreferenceKey(BrightcoveClosedCaptioningManager.getInstance(getActivity()).getStyle(), listDialogPreference.getKey(), Integer.valueOf(i));
        }
        this.previewText.setStyle(brightcoveCaptionStyleUpdateStyleByPreferenceKey);
        BrightcoveClosedCaptioningManager.getInstance(getActivity()).setStyle(brightcoveCaptionStyleUpdateStyleByPreferenceKey);
    }

    private void setupPreferences() throws Resources.NotFoundException {
        this.captionsEnabled = (SwitchPreference) findPreference(CaptionConstants.PREF_MASTER_SWITCH);
        this.fontSize = (ListPreferenceWithSummary) findPreference(CaptionConstants.PREF_FONT_SIZE);
        int[] intArray = getResources().getIntArray(C1217R.array.captioning_preset_selector_values);
        String[] stringArray = getResources().getStringArray(C1217R.array.captioning_preset_selector_titles);
        PresetPreference presetPreference = (PresetPreference) findPreference(CaptionConstants.PREF_PRESET);
        this.preset = presetPreference;
        presetPreference.setValues(intArray);
        this.preset.setTitles(stringArray);
        this.standard = (PreferenceCategory) findPreference("standard");
        this.custom = (PreferenceCategory) findPreference("custom");
        this.customShowing = true;
        int[] intArray2 = getResources().getIntArray(C1217R.array.captioning_color_selector_values);
        String[] stringArray2 = getResources().getStringArray(C1217R.array.captioning_color_selector_titles);
        ColorPreference colorPreference = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_FOREGROUND_COLOR);
        this.foregroundColor = colorPreference;
        colorPreference.setTitles(stringArray2);
        this.foregroundColor.setValues(intArray2);
        int[] intArray3 = getResources().getIntArray(C1217R.array.captioning_opacity_selector_values);
        String[] stringArray3 = getResources().getStringArray(C1217R.array.captioning_opacity_selector_titles);
        ColorPreference colorPreference2 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_FOREGROUND_OPACITY);
        this.foregroundOpacity = colorPreference2;
        colorPreference2.setTitles(stringArray3);
        this.foregroundOpacity.setValues(intArray3);
        ColorPreference colorPreference3 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_EDGE_COLOR);
        this.edgeColor = colorPreference3;
        colorPreference3.setTitles(stringArray2);
        this.edgeColor.setValues(intArray2);
        int[] iArr = new int[intArray2.length + 1];
        String[] strArr = new String[stringArray2.length + 1];
        System.arraycopy(intArray2, 0, iArr, 1, intArray2.length);
        System.arraycopy(stringArray2, 0, strArr, 1, stringArray2.length);
        iArr[0] = 0;
        strArr[0] = getString(C1217R.string.color_none);
        ColorPreference colorPreference4 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_BACKGROUND_COLOR);
        this.backgroundColor = colorPreference4;
        colorPreference4.setTitles(strArr);
        this.backgroundColor.setValues(iArr);
        ColorPreference colorPreference5 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_BACKGROUND_OPACITY);
        this.backgroundOpacity = colorPreference5;
        colorPreference5.setTitles(stringArray3);
        this.backgroundOpacity.setValues(intArray3);
        ColorPreference colorPreference6 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_WINDOW_COLOR);
        this.windowColor = colorPreference6;
        colorPreference6.setTitles(strArr);
        this.windowColor.setValues(iArr);
        ColorPreference colorPreference7 = (ColorPreference) this.custom.findPreference(CaptionConstants.PREF_WINDOW_OPACITY);
        this.windowOpacity = colorPreference7;
        colorPreference7.setTitles(stringArray3);
        this.windowOpacity.setValues(intArray3);
        this.edgeType = (EdgeTypePreference) this.custom.findPreference(CaptionConstants.PREF_EDGE_TYPE);
        this.typeface = (ListPreferenceWithSummary) this.custom.findPreference(CaptionConstants.PREF_TYPEFACE);
    }

    private void initializeListeners() {
        this.preset.setOnValueChangedListener(this);
        this.foregroundColor.setOnValueChangedListener(this);
        this.foregroundOpacity.setOnValueChangedListener(this);
        this.edgeColor.setOnValueChangedListener(this);
        this.backgroundColor.setOnValueChangedListener(this);
        this.backgroundOpacity.setOnValueChangedListener(this);
        this.windowColor.setOnValueChangedListener(this);
        this.windowOpacity.setOnValueChangedListener(this);
        this.edgeType.setOnValueChangedListener(this);
        this.typeface.setOnPreferenceChangeListener(this);
        this.fontSize.setOnPreferenceChangeListener(this);
        this.captionsEnabled.setOnPreferenceChangeListener(this);
    }

    private void refreshShowingCustom() {
        boolean z = ((float) this.preset.getValue()) == -1.0f;
        if (!z && this.customShowing) {
            getPreferenceScreen().removePreference(this.custom);
            this.customShowing = false;
        } else {
            if (!z || this.customShowing) {
                return;
            }
            getPreferenceScreen().addPreference(this.custom);
            this.customShowing = true;
        }
    }
}
