package com.brightcove.player.controller;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.RegisteringEventEmitter;
import com.brightcove.player.mediacontroller.ShowHideController;

/* loaded from: classes2.dex */
public class BrightcovePlayerOptionsManager {
    private static final BrightcovePlayerOptionsManager instance = new BrightcovePlayerOptionsManager();
    private RadioGroup audioTracksGroup;
    private TextView audioTracksTitle;
    private RadioGroup captionsGroup;
    private TextView captionsTitle;
    private View playerOptionsView;

    private BrightcovePlayerOptionsManager() {
    }

    public static BrightcovePlayerOptionsManager getInstance() {
        return instance;
    }

    public View initPlayerOptions(ViewGroup viewGroup) {
        if (viewGroup == null) {
            return null;
        }
        View viewFindViewById = viewGroup.findViewById(C1217R.id.playerOptions);
        this.playerOptionsView = viewFindViewById;
        if (viewFindViewById == null) {
            View viewInflate = ((LayoutInflater) viewGroup.getContext().getSystemService("layout_inflater")).inflate(C1217R.layout.tv_player_options, viewGroup, false);
            this.playerOptionsView = viewInflate;
            if (viewInflate != null) {
                viewGroup.addView(viewInflate);
                viewGroup.invalidate();
                this.audioTracksGroup = (RadioGroup) this.playerOptionsView.findViewById(C1217R.id.audioTracksGroup);
                this.audioTracksTitle = (TextView) this.playerOptionsView.findViewById(C1217R.id.audioTracksTitle);
                this.captionsGroup = (RadioGroup) this.playerOptionsView.findViewById(C1217R.id.captionsGroup);
                this.captionsTitle = (TextView) this.playerOptionsView.findViewById(C1217R.id.captionsTitle);
            }
        }
        return this.playerOptionsView;
    }

    public boolean isPlayerOptionsVisible() {
        View view = this.playerOptionsView;
        return view != null && view.getVisibility() == 0;
    }

    public void showPlayerOptions(EventEmitter eventEmitter) {
        View view = this.playerOptionsView;
        if (view != null) {
            view.setVisibility(0);
            emitEvent(eventEmitter, ShowHideController.HIDE_MEDIA_CONTROLS);
        }
    }

    public void hidePlayerOptions(EventEmitter eventEmitter) {
        View view = this.playerOptionsView;
        if (view != null) {
            view.setVisibility(8);
            emitEvent(eventEmitter, ShowHideController.SHOW_MEDIA_CONTROLS);
        }
    }

    public boolean isAudioTracksVisible() {
        RadioGroup radioGroup;
        return (this.playerOptionsView == null || (radioGroup = this.audioTracksGroup) == null || radioGroup.getVisibility() != 0) ? false : true;
    }

    public void hideAudioTracksOptions() {
        RadioGroup radioGroup = this.audioTracksGroup;
        if (radioGroup != null) {
            radioGroup.setVisibility(8);
        }
        TextView textView = this.audioTracksTitle;
        if (textView != null) {
            textView.setVisibility(8);
        }
    }

    public void showAudioTracksOptions() {
        RadioGroup radioGroup = this.audioTracksGroup;
        if (radioGroup != null) {
            radioGroup.setVisibility(0);
        }
        TextView textView = this.audioTracksTitle;
        if (textView != null) {
            textView.setVisibility(0);
        }
    }

    public boolean isCaptionsVisible() {
        RadioGroup radioGroup;
        return (this.playerOptionsView == null || (radioGroup = this.captionsGroup) == null || radioGroup.getVisibility() != 0) ? false : true;
    }

    public void hideCaptionsOptions() {
        RadioGroup radioGroup = this.captionsGroup;
        if (radioGroup != null) {
            radioGroup.setVisibility(8);
        }
        TextView textView = this.captionsTitle;
        if (textView != null) {
            textView.setVisibility(8);
        }
    }

    public void showCaptionsOptions() {
        RadioGroup radioGroup = this.captionsGroup;
        if (radioGroup != null) {
            radioGroup.setVisibility(0);
        }
        TextView textView = this.captionsTitle;
        if (textView != null) {
            textView.setVisibility(0);
        }
    }

    public View getPlayerOptionsView() {
        return this.playerOptionsView;
    }

    public TextView getAudioTracksTitle() {
        return this.audioTracksTitle;
    }

    public RadioGroup getAudioTracksGroup() {
        return this.audioTracksGroup;
    }

    public TextView getCaptionsTitle() {
        return this.captionsTitle;
    }

    public RadioGroup getCaptionsGroup() {
        return this.captionsGroup;
    }

    private void emitEvent(EventEmitter eventEmitter, String str) {
        if (eventEmitter instanceof RegisteringEventEmitter) {
            ((RegisteringEventEmitter) eventEmitter).getRootEmitter().emit(str);
        } else {
            eventEmitter.emit(str);
        }
    }
}
