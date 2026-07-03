package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;

public class AchievementController {

    private final Main mainGame;

    public AchievementController(Main mainGame) {
        this.mainGame = mainGame;
    }

    // متدی که با کلیک روی دکمه Back در View صدا زده می‌شود
    public void onBackClicked() {
        // بازگشت به منوی اصلی
        mainGame.changeScreen(ScreenMode.MAIN_MENU);
    }
}
