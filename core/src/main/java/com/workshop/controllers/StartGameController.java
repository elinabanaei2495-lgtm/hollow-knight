package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;

public class StartGameController {
    private Main game;

    public StartGameController(Main game) {
        this.game = game;
    }

    public void onStartNewGameClicked() {
        game.changeScreen(ScreenMode.Game);
    }

    public void onBackClicked() {
        game.changeScreen(ScreenMode.MAIN_MENU);
    }
}
