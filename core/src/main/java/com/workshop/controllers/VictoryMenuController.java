package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.gameModels.Game;

public class VictoryMenuController {
    private Main gameMain;

    public VictoryMenuController(Main gameMain) {
        this.gameMain = gameMain;
    }

    public void onRestartClicked() {
        // ریست کردن کل وضعیت بازی (بدون نیاز به سیو)
        Game.getInstance().reset();

        gameMain.changeScreen(ScreenMode.GAME);
    }

    public void onMainMenuClicked() {
        gameMain.changeScreen(ScreenMode.MAIN_MENU);
    }
}
