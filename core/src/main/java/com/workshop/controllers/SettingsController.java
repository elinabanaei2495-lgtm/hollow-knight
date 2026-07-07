package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.services.eventManagers.AudioManager;

public class SettingsController {
    private Main gameMain;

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

    public void onBackPressed() {
        // بازگشت هوشمند به صفحه‌ای که بازیکن از آنجا آمده است
        gameMain.changeScreen(gameMain.getPreviousScreenMode());
    }
}
