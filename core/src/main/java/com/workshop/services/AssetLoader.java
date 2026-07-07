package com.workshop.services;

import com.workshop.services.eventManagers.AudioManager;

public class AssetLoader {

    public static void loadAll() {
        AudioManager audio = AudioManager.getInstance();

        // ۱. موسیقی‌های محیطی
        audio.loadMusic("main_menu", "assets/audio/music/Title.wav");
        audio.loadMusic("crossroads", "assets/audio/music/S19 Crossroads Main.wav");
        audio.loadMusic("greenpath", "assets/audio/music/S5 Green Path Main.wav");

        audio.loadSound("nail_slash", "assets/audio/sfx/hero_nail_art_charge_complete.wav");
        audio.loadSound("take_damage", "assets/audio/sfx/enemy_damage.wav");
        audio.loadSound("soul_gain", "assets/audio/sfx/focus_health_heal.wav");
        audio.loadSound("focus_cast", "assets/audio/sfx/focus_ready.wav");
    }
}
