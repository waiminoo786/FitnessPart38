package com.brightcove.player.controller;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.List;

@Emits(events = {EventType.AUDIO_TRACKS_DIALOG_OK, EventType.SELECT_AUDIO_TRACK})
@ListensFor(events = {EventType.AUDIO_TRACKS, EventType.ENTER_TV_MODE, EventType.HIDE_PLAYER_OPTIONS})
/* loaded from: classes2.dex */
public class BrightcoveAudioTracksController extends AbstractComponent {
    private static final String TAG = "BrightcoveAudioTracksController";
    private final int audioTracksButtonId;
    protected Context context;
    private int currentTrack;
    private boolean isTvMode;
    private RadioGroup.OnCheckedChangeListener onCheckedChangeListener;
    private RadioGroup radioGroup;
    private List<String> tracks;
    private BaseVideoView videoView;

    public BrightcoveAudioTracksController(BaseVideoView baseVideoView, Context context) {
        super(baseVideoView.getEventEmitter(), BrightcoveAudioTracksController.class);
        this.currentTrack = 0;
        this.audioTracksButtonId = C1217R.id.audio_tracks;
        this.onCheckedChangeListener = new RadioGroup.OnCheckedChangeListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController$$ExternalSyntheticLambda2
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup, int i) {
                this.f$0.m157x427255c5(radioGroup, i);
            }
        };
        this.videoView = baseVideoView;
        this.context = context;
        addListener(EventType.AUDIO_TRACKS, new EventListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                List list = (List) event.properties.get(AbstractEvent.TRACKS);
                BrightcoveAudioTracksController.this.tracks = list;
                Log.v(BrightcoveAudioTracksController.TAG, "tracks = " + list);
                String str = (String) event.properties.get(AbstractEvent.SELECTED_TRACK);
                if (str != null) {
                    for (int i = 0; i < list.size(); i++) {
                        if (((String) list.get(i)).equals(str)) {
                            BrightcoveAudioTracksController.this.currentTrack = i;
                            return;
                        }
                    }
                }
            }
        });
        addListener(EventType.ENTER_TV_MODE, new EventListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController$$ExternalSyntheticLambda3
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m155x99b43549(event);
            }
        });
        addListener(EventType.HIDE_PLAYER_OPTIONS, new EventListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController$$ExternalSyntheticLambda4
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m156x3e3bd68(event);
            }
        });
    }

    /* renamed from: lambda$new$0$com-brightcove-player-controller-BrightcoveAudioTracksController */
    /* synthetic */ void m155x99b43549(Event event) {
        this.isTvMode = true;
    }

    /* renamed from: lambda$new$1$com-brightcove-player-controller-BrightcoveAudioTracksController */
    /* synthetic */ void m156x3e3bd68(Event event) {
        BrightcovePlayerOptionsManager.getInstance().hidePlayerOptions(this.eventEmitter);
        hideAudioTracksMenu();
    }

    public void showAudioTracksDialog() {
        CharSequence[] charSequenceArr = new CharSequence[this.tracks.size()];
        for (int i = 0; i < this.tracks.size(); i++) {
            charSequenceArr[i] = this.tracks.get(i);
        }
        if (this.isTvMode) {
            showAudioTracksMenu();
        } else {
            new AlertDialog.Builder(this.context).setTitle(C1217R.string.brightcove_audio_track_selection).setSingleChoiceItems(charSequenceArr, this.currentTrack, new DialogInterface.OnClickListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.m158xf72a17de(dialogInterface, i2);
                }
            }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.brightcove.player.controller.BrightcoveAudioTracksController$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.m159x61599ffd(dialogInterface, i2);
                }
            }).show();
        }
    }

    /* renamed from: lambda$showAudioTracksDialog$2$com-brightcove-player-controller-BrightcoveAudioTracksController */
    /* synthetic */ void m158xf72a17de(DialogInterface dialogInterface, int i) {
        this.currentTrack = i;
        Log.v(TAG, "onClick: which = " + i);
        selectAudioTrack(i);
    }

    /* renamed from: lambda$showAudioTracksDialog$3$com-brightcove-player-controller-BrightcoveAudioTracksController */
    /* synthetic */ void m159x61599ffd(DialogInterface dialogInterface, int i) {
        this.eventEmitter.emit(EventType.AUDIO_TRACKS_DIALOG_OK);
        dialogInterface.dismiss();
    }

    protected void selectAudioTrack(int i) {
        String str = this.tracks.get(i);
        HashMap map = new HashMap();
        map.put(AbstractEvent.SELECTED_TRACK, str);
        this.eventEmitter.emit(EventType.SELECT_AUDIO_TRACK, map);
    }

    protected void initAudioTracksLayout() {
        if (this.radioGroup == null) {
            BrightcovePlayerOptionsManager.getInstance().initPlayerOptions(this.videoView);
            RadioGroup audioTracksGroup = BrightcovePlayerOptionsManager.getInstance().getAudioTracksGroup();
            this.radioGroup = audioTracksGroup;
            if (audioTracksGroup != null) {
                audioTracksGroup.setOnCheckedChangeListener(this.onCheckedChangeListener);
            }
        }
    }

    protected void showAudioTracksMenu() {
        LayoutInflater layoutInflater;
        initAudioTracksLayout();
        RadioGroup radioGroup = this.radioGroup;
        if (radioGroup == null || radioGroup.getChildCount() > 0 || (layoutInflater = (LayoutInflater) this.videoView.getContext().getSystemService("layout_inflater")) == null) {
            return;
        }
        for (String str : this.tracks) {
            RadioButton radioButton = (RadioButton) layoutInflater.inflate(C1217R.layout.tv_player_options_item, (ViewGroup) this.radioGroup, false);
            radioButton.setText(str);
            this.radioGroup.addView(radioButton);
        }
        BrightcovePlayerOptionsManager.getInstance().showPlayerOptions(this.eventEmitter);
        BrightcovePlayerOptionsManager.getInstance().showAudioTracksOptions();
        RadioButton radioButton2 = (RadioButton) this.radioGroup.getChildAt(this.currentTrack);
        radioButton2.requestFocus();
        this.radioGroup.check(radioButton2.getId());
    }

    protected void hideAudioTracksMenu() {
        if (this.radioGroup != null) {
            BrightcovePlayerOptionsManager.getInstance().hideAudioTracksOptions();
            this.radioGroup.removeAllViews();
        }
    }

    /* renamed from: lambda$new$4$com-brightcove-player-controller-BrightcoveAudioTracksController */
    /* synthetic */ void m157x427255c5(RadioGroup radioGroup, int i) {
        radioGroup.check(i);
        int iIndexOfChild = radioGroup.indexOfChild((RadioButton) radioGroup.findViewById(i));
        this.currentTrack = iIndexOfChild;
        selectAudioTrack(iIndexOfChild);
    }
}
