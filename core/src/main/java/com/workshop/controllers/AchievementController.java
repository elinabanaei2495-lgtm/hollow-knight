package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;

public class AchievementController {

    private final Main mainGame;

    public AchievementController(Main mainGame) {
        this.mainGame = mainGame;
    }


    public void onBackClicked() {

        mainGame.changeScreen(ScreenMode.MAIN_MENU);
    }
}
