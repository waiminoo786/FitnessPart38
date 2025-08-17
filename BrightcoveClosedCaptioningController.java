package com.brightcove.player.controller;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.util.Log;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.accessibility.CaptioningManager;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import com.brightcove.player.C1217R;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.captioning.BrightcoveCaptionPropertiesActivity;
import com.brightcove.player.captioning.LoadCaptionsService;
import com.brightcove.player.captioning.preferences.CaptionConstants;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.model.VideoFields;
import com.brightcove.player.view.BaseVideoView;
import com.google.android.exoplayer2.C2040C;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Emits(events = {EventType.CAPTIONS_DIALOG_OK, EventType.CAPTIONS_DIALOG_SETTINGS, EventType.TOGGLE_CLOSED_CAPTIONS, EventType.CAPTIONS_LANGUAGES, EventType.SELECT_CLOSED_CAPTION_TRACK})
@ListensFor(events = {EventType.DID_SET_VIDEO, "stop", EventType.ENTER_TV_MODE, EventType.HIDE_PLAYER_OPTIONS})
/* loaded from: classes2.dex */
public class BrightcoveClosedCaptioningController extends AbstractComponent {
    private static final String TAG = "BrightcoveClosedCaptioningController";
    private List<String> availableLanguages;
    private CaptioningManager captioningManager;
    private final int captionsButtonId;
    protected Context context;
    private int currentLanguage;
    private Source currentSource;
    private Video currentVideo;
    private EventListener didSetVideoListener;
    private boolean isOffline;
    private boolean isTvMode;
    private LoadCaptionsService loadCaptionsService;
    private RadioGroup.OnCheckedChangeListener onCheckedChangeListener;
    private RadioGroup radioGroup;
    private boolean shouldImportSystemSettings;
    private BaseVideoView videoView;

    public BrightcoveClosedCaptioningController(BaseVideoView baseVideoView, Context context) {
        super(baseVideoView.getEventEmitter(), BrightcoveClosedCaptioningController.class);
        this.currentLanguage = 0;
        this.captionsButtonId = C1217R.id.captions;
        this.didSetVideoListener = new EventListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                BrightcoveClosedCaptioningController.this.currentVideo = (Video) event.properties.get("video");
                BrightcoveClosedCaptioningController.this.currentSource = (Source) event.properties.get("source");
                BrightcoveClosedCaptioningController brightcoveClosedCaptioningController = BrightcoveClosedCaptioningController.this;
                brightcoveClosedCaptioningController.isOffline = brightcoveClosedCaptioningController.currentSource != null && BrightcoveClosedCaptioningController.this.currentSource.isLocal();
                String string = PreferenceManager.getDefaultSharedPreferences(BrightcoveClosedCaptioningController.this.context).getString(CaptionConstants.PREF_LOCALE, Locale.getDefault().getLanguage());
                BrightcoveClosedCaptioningController brightcoveClosedCaptioningController2 = BrightcoveClosedCaptioningController.this;
                List<Pair<Uri, BrightcoveCaptionFormat>> captionsListFromVideo = brightcoveClosedCaptioningController2.getCaptionsListFromVideo(brightcoveClosedCaptioningController2.currentVideo);
                if (captionsListFromVideo != null) {
                    Iterator<Pair<Uri, BrightcoveCaptionFormat>> it = captionsListFromVideo.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        Pair<Uri, BrightcoveCaptionFormat> next = it.next();
                        if (!((Uri) next.first).equals(Uri.EMPTY) && ((BrightcoveCaptionFormat) next.second).language().equals(string)) {
                            BrightcoveClosedCaptioningController.this.loadCaptionsService.loadCaptions((Uri) next.first, ((BrightcoveCaptionFormat) next.second).type());
                            break;
                        }
                    }
                }
                if (BrightcoveClosedCaptioningController.this.shouldImportSystemSettings) {
                    BrightcoveClosedCaptioningController.this.importSystemSettings();
                }
            }
        };
        this.onCheckedChangeListener = new RadioGroup.OnCheckedChangeListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda0
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup, int i) {
                this.f$0.m162xd268f71a(radioGroup, i);
            }
        };
        this.context = context;
        this.videoView = baseVideoView;
        this.shouldImportSystemSettings = true;
        addListener(EventType.DID_SET_VIDEO, this.didSetVideoListener);
        this.loadCaptionsService = new LoadCaptionsService(this.eventEmitter, context.getContentResolver());
        initCaptioningManager();
        addListener(EventType.ENTER_TV_MODE, new EventListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m160x628e76d5(event);
            }
        });
        addListener(EventType.HIDE_PLAYER_OPTIONS, new EventListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda2
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m161x45ba2a16(event);
            }
        });
    }

    /* renamed from: lambda$new$0$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m160x628e76d5(Event event) {
        this.isTvMode = true;
    }

    /* renamed from: lambda$new$1$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m161x45ba2a16(Event event) {
        BrightcovePlayerOptionsManager.getInstance().hidePlayerOptions(this.eventEmitter);
        hideCaptionsMenu();
    }

    public void setShouldImportSystemSettings(boolean z) {
        this.shouldImportSystemSettings = z;
    }

    public LoadCaptionsService getLoadCaptionsService() {
        return this.loadCaptionsService;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importSystemSettings() {
        String str = TAG;
        Log.d(str, "Importing and saving caption settings from the system.");
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.context);
        CaptioningManager.CaptionStyle userStyle = this.captioningManager.getUserStyle();
        SharedPreferences.Editor editorEdit = defaultSharedPreferences.edit();
        editorEdit.putInt(CaptionConstants.PREF_PRESET, -1);
        editorEdit.putString(CaptionConstants.PREF_FONT_SIZE, Float.toString(this.captioningManager.getFontScale()));
        editorEdit.putInt(CaptionConstants.PREF_FOREGROUND_COLOR, Color.rgb(Color.red(userStyle.foregroundColor), Color.green(userStyle.foregroundColor), Color.blue(userStyle.foregroundColor)));
        editorEdit.putInt(CaptionConstants.PREF_EDGE_TYPE, userStyle.edgeType).putInt(CaptionConstants.PREF_EDGE_COLOR, userStyle.edgeColor);
        if (Color.alpha(userStyle.backgroundColor) == 0) {
            editorEdit.putInt(CaptionConstants.PREF_BACKGROUND_COLOR, 0);
            editorEdit.putInt(CaptionConstants.PREF_BACKGROUND_OPACITY, 0);
        } else {
            editorEdit.putInt(CaptionConstants.PREF_BACKGROUND_COLOR, Color.rgb(Color.red(userStyle.backgroundColor), Color.green(userStyle.backgroundColor), Color.blue(userStyle.backgroundColor)));
            editorEdit.putInt(CaptionConstants.PREF_BACKGROUND_OPACITY, Color.argb(Color.alpha(userStyle.backgroundColor), 255, 255, 255));
        }
        if (this.captioningManager.getLocale() != null) {
            editorEdit.putString(CaptionConstants.PREF_LOCALE, this.captioningManager.getLocale().getLanguage());
        }
        Typeface typeface = userStyle.getTypeface();
        if (typeface != null) {
            if (typeface.equals(Typeface.DEFAULT)) {
                Log.v(str, "importSystemSettings: default");
                editorEdit.putString(CaptionConstants.PREF_TYPEFACE, null);
            } else if (typeface.equals(Typeface.SANS_SERIF)) {
                Log.v(str, "importSystemSettings: sans serif");
                editorEdit.putString(CaptionConstants.PREF_TYPEFACE, "sans-serif");
            } else if (typeface.equals(Typeface.SERIF)) {
                Log.v(str, "importSystemSettings: serif");
                editorEdit.putString(CaptionConstants.PREF_TYPEFACE, C2040C.SERIF_NAME);
            } else if (typeface.equals(Typeface.MONOSPACE)) {
                Log.v(str, "importSystemSettings: monospace");
                editorEdit.putString(CaptionConstants.PREF_TYPEFACE, "monospace");
            } else {
                Log.w(str, "unexpected typeface: " + typeface);
            }
        }
        editorEdit.apply();
        updateLollipopOptions(defaultSharedPreferences, userStyle);
    }

    private void updateLollipopOptions(SharedPreferences sharedPreferences, CaptioningManager.CaptionStyle captionStyle) {
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        if (Color.alpha(captionStyle.windowColor) == 0) {
            editorEdit.putInt(CaptionConstants.PREF_WINDOW_COLOR, 0);
            editorEdit.putInt(CaptionConstants.PREF_WINDOW_OPACITY, 0);
        } else {
            editorEdit.putInt(CaptionConstants.PREF_WINDOW_COLOR, Color.rgb(Color.red(captionStyle.windowColor), Color.green(captionStyle.windowColor), Color.blue(captionStyle.windowColor)));
            editorEdit.putInt(CaptionConstants.PREF_WINDOW_OPACITY, Color.argb(Color.alpha(captionStyle.windowColor), 255, 255, 255));
        }
        editorEdit.putInt(CaptionConstants.PREF_FOREGROUND_OPACITY, Color.argb(Color.alpha(captionStyle.foregroundColor), 255, 255, 255));
        editorEdit.apply();
    }

    public boolean validateCaptionSourcesField(Object obj) {
        int i;
        if (obj instanceof List) {
            Iterator it = ((List) obj).iterator();
            i = 0;
            while (it.hasNext()) {
                if (!(it.next() instanceof Pair)) {
                    i++;
                }
            }
        } else {
            i = 0;
        }
        return i == 0;
    }

    public boolean checkIfCaptionsExist(Video video) {
        List list;
        if (video == null) {
            Log.e(TAG, "Got null video, cannot load captions.");
            return false;
        }
        Object obj = video.getProperties().get(Video.Fields.CAPTION_SOURCES);
        return validateCaptionSourcesField(obj) && (list = (List) obj) != null && list.size() > 0;
    }

    private List<String> getAvailableLanguages() {
        ArrayList arrayList = new ArrayList();
        List<Pair<Uri, BrightcoveCaptionFormat>> captionsListFromVideo = getCaptionsListFromVideo(this.currentVideo);
        if (captionsListFromVideo != null) {
            for (Pair<Uri, BrightcoveCaptionFormat> pair : captionsListFromVideo) {
                if (pair.second != null) {
                    arrayList.add(((BrightcoveCaptionFormat) pair.second).language());
                }
            }
        }
        return arrayList;
    }

    private CharSequence[] getMenuList(List<String> list) {
        CharSequence[] charSequenceArr = new CharSequence[list.size() + 1];
        int i = 0;
        charSequenceArr[0] = this.context.getString(C1217R.string.color_none);
        while (i < list.size()) {
            int i2 = i + 1;
            charSequenceArr[i2] = new Locale(list.get(i)).getDisplayLanguage();
            i = i2;
        }
        return charSequenceArr;
    }

    public void showCaptionsDialog() {
        List<String> availableLanguages = getAvailableLanguages();
        this.availableLanguages = availableLanguages;
        CharSequence[] menuList = getMenuList(availableLanguages);
        if (!isCaptioningEnabled()) {
            this.currentLanguage = 0;
        } else {
            String displayLanguage = new Locale(PreferenceManager.getDefaultSharedPreferences(this.context).getString(CaptionConstants.PREF_LOCALE, Locale.getDefault().getLanguage())).getDisplayLanguage();
            boolean z = true;
            int i = 1;
            while (true) {
                if (i >= menuList.length) {
                    z = false;
                    break;
                } else {
                    if (menuList[i].toString().equals(displayLanguage)) {
                        this.currentLanguage = i;
                        break;
                    }
                    i++;
                }
            }
            if (!z) {
                this.currentLanguage = 0;
            }
        }
        if (this.isTvMode) {
            showCaptionsMenu();
        } else {
            new AlertDialog.Builder(this.context).setTitle(C1217R.string.brightcove_caption_selection).setSingleChoiceItems(menuList, this.currentLanguage, new DialogInterface.OnClickListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.m163x53fd0963(dialogInterface, i2);
                }
            }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda4
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.m164x3728bca4(dialogInterface, i2);
                }
            }).setNeutralButton(C1217R.string.brightcove_settings, new DialogInterface.OnClickListener() { // from class: com.brightcove.player.controller.BrightcoveClosedCaptioningController$$ExternalSyntheticLambda5
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.m165x1a546fe5(dialogInterface, i2);
                }
            }).show();
        }
    }

    /* renamed from: lambda$showCaptionsDialog$2$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m163x53fd0963(DialogInterface dialogInterface, int i) {
        this.currentLanguage = i;
        selectCaptions(i);
    }

    /* renamed from: lambda$showCaptionsDialog$3$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m164x3728bca4(DialogInterface dialogInterface, int i) {
        this.eventEmitter.emit(EventType.CAPTIONS_DIALOG_OK);
        dialogInterface.dismiss();
    }

    /* renamed from: lambda$showCaptionsDialog$4$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m165x1a546fe5(DialogInterface dialogInterface, int i) {
        this.shouldImportSystemSettings = false;
        Log.d(TAG, "Showing the captions preference activity.");
        this.context.startActivity(new Intent(this.context, (Class<?>) BrightcoveCaptionPropertiesActivity.class));
        this.eventEmitter.emit(EventType.CAPTIONS_DIALOG_SETTINGS);
    }

    public boolean isCaptioningEnabled() {
        return PreferenceManager.getDefaultSharedPreferences(this.context).getBoolean(CaptionConstants.PREF_MASTER_SWITCH, false);
    }

    public void saveClosedCaptioningState(boolean z) {
        HashMap map = new HashMap();
        map.put("boolean", Boolean.valueOf(z));
        this.eventEmitter.emit(EventType.TOGGLE_CLOSED_CAPTIONS, map);
        PreferenceManager.getDefaultSharedPreferences(this.context).edit().putBoolean(CaptionConstants.PREF_MASTER_SWITCH, z).apply();
    }

    private void initCaptioningManager() {
        CaptioningManager captioningManager = (CaptioningManager) this.context.getSystemService(VideoFields.CAPTIONING);
        this.captioningManager = captioningManager;
        if (captioningManager != null) {
            saveClosedCaptioningState(captioningManager.isEnabled());
        }
    }

    private Pair<Uri, BrightcoveCaptionFormat> getCaptionsForLanguageCode(String str) {
        List<Pair<Uri, BrightcoveCaptionFormat>> captionsListFromVideo = getCaptionsListFromVideo(this.currentVideo);
        if (captionsListFromVideo == null) {
            return null;
        }
        for (Pair<Uri, BrightcoveCaptionFormat> pair : captionsListFromVideo) {
            if (((BrightcoveCaptionFormat) pair.second).language().equals(str)) {
                return pair;
            }
        }
        return null;
    }

    List<Pair<Uri, BrightcoveCaptionFormat>> getCaptionsListFromVideo(Video video) {
        Object obj = video.getProperties().get(Video.Fields.CAPTION_SOURCES);
        if (!validateCaptionSourcesField(obj)) {
            return null;
        }
        List<Pair<Uri, BrightcoveCaptionFormat>> list = (List) obj;
        if (list != null && list.size() > 0) {
            ArrayList arrayList = new ArrayList();
            Iterator<Pair<Uri, BrightcoveCaptionFormat>> it = list.iterator();
            while (it.hasNext()) {
                arrayList.add(((BrightcoveCaptionFormat) it.next().second).language());
            }
            if (!this.isOffline) {
                HashMap map = new HashMap();
                map.put(AbstractEvent.LANGUAGES, arrayList);
                getEventEmitter().emit(EventType.CAPTIONS_LANGUAGES, map);
            }
        }
        return list;
    }

    public void setLocaleCode(String str) {
        PreferenceManager.getDefaultSharedPreferences(this.context).edit().putString(CaptionConstants.PREF_LOCALE, str).apply();
    }

    protected void initCaptionsMenu() {
        if (this.radioGroup == null) {
            BrightcovePlayerOptionsManager.getInstance().initPlayerOptions(this.videoView);
            RadioGroup captionsGroup = BrightcovePlayerOptionsManager.getInstance().getCaptionsGroup();
            this.radioGroup = captionsGroup;
            if (captionsGroup != null) {
                captionsGroup.setOnCheckedChangeListener(this.onCheckedChangeListener);
            }
        }
    }

    protected void showCaptionsMenu() {
        LayoutInflater layoutInflater;
        initCaptionsMenu();
        RadioGroup radioGroup = this.radioGroup;
        if (radioGroup == null || radioGroup.getChildCount() > 0 || (layoutInflater = (LayoutInflater) this.videoView.getContext().getSystemService("layout_inflater")) == null) {
            return;
        }
        for (CharSequence charSequence : getMenuList(this.availableLanguages)) {
            RadioButton radioButton = (RadioButton) layoutInflater.inflate(C1217R.layout.tv_player_options_item, (ViewGroup) this.radioGroup, false);
            radioButton.setText(charSequence);
            this.radioGroup.addView(radioButton);
        }
        BrightcovePlayerOptionsManager.getInstance().showPlayerOptions(this.eventEmitter);
        BrightcovePlayerOptionsManager.getInstance().showCaptionsOptions();
        RadioButton radioButton2 = (RadioButton) this.radioGroup.getChildAt(this.currentLanguage);
        if (!BrightcovePlayerOptionsManager.getInstance().isAudioTracksVisible()) {
            radioButton2.requestFocus();
        }
        this.radioGroup.check(radioButton2.getId());
    }

    protected void hideCaptionsMenu() {
        if (this.radioGroup != null) {
            BrightcovePlayerOptionsManager.getInstance().hideAudioTracksOptions();
            this.radioGroup.removeAllViews();
        }
    }

    public void selectCaptions(int i) {
        List<String> list;
        maybeGetAvailableCaptionLanguages();
        if (i == 0 || (list = this.availableLanguages) == null || list.isEmpty()) {
            saveClosedCaptioningState(false);
            return;
        }
        saveClosedCaptioningState(true);
        String str = this.availableLanguages.get(i - 1);
        setLocaleCode(str);
        if (this.loadCaptionsService != null) {
            Pair<Uri, BrightcoveCaptionFormat> captionsForLanguageCode = getCaptionsForLanguageCode(str);
            if (captionsForLanguageCode != null) {
                if (!Uri.EMPTY.equals(captionsForLanguageCode.first) || !((Uri) captionsForLanguageCode.first).toString().startsWith(BrightcoveCaptionFormat.BRIGHTCOVE_SCHEME)) {
                    this.loadCaptionsService.loadCaptions((Uri) captionsForLanguageCode.first, ((BrightcoveCaptionFormat) captionsForLanguageCode.second).type());
                }
                HashMap map = new HashMap();
                map.put(AbstractEvent.CAPTION_FORMAT, captionsForLanguageCode.second);
                map.put(AbstractEvent.CAPTION_URI, captionsForLanguageCode.first);
                this.eventEmitter.emit(EventType.SELECT_CLOSED_CAPTION_TRACK, map);
                return;
            }
            HashMap map2 = new HashMap();
            map2.put("boolean", true);
            this.eventEmitter.emit(EventType.TOGGLE_CLOSED_CAPTIONS, map2);
        }
    }

    /* renamed from: lambda$new$5$com-brightcove-player-controller-BrightcoveClosedCaptioningController */
    /* synthetic */ void m162xd268f71a(RadioGroup radioGroup, int i) {
        radioGroup.check(i);
        int iIndexOfChild = radioGroup.indexOfChild((RadioButton) radioGroup.findViewById(i));
        this.currentLanguage = iIndexOfChild;
        selectCaptions(iIndexOfChild);
    }

    private void maybeGetAvailableCaptionLanguages() {
        if (this.availableLanguages == null) {
            this.availableLanguages = getAvailableLanguages();
        }
    }
}
