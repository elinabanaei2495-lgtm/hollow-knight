package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.services.eventManagers.AudioManager;

public class SettingsController {
    private Main gameMain;

    public static final float DEFAULT_VOLUME = 0.6f;

    public SettingsController(Main gameMain) {
        this.gameMain = gameMain;
    }

    public void onMusicVolumeChanged(float volume) {
        AudioManager.getInstance().setMusicVolume(volume);
    }

    public void onToggleSfxClicked() {
        AudioManager.getInstance().toggleSfxMute();
    }

    public void onToggleMusicClicked() {
        AudioManager.getInstance().toggleMusicMute();
    }


    public void onResetClicked() {
        if (AudioManager.getInstance().isSfxMuted()) {
            AudioManager.getInstance().toggleSfxMute();
        }

        if (AudioManager.getInstance().isMusicMuted()) {
            AudioManager.getInstance().toggleMusicMute();
        }

        AudioManager.getInstance().setMusicVolume(DEFAULT_VOLUME);
    }

    public void onBackPressed() {
        gameMain.changeScreen(gameMain.getPreviousScreenMode());
    }
}
