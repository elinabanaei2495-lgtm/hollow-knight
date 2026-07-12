package com.workshop.controllers;

import com.workshop.Main;

public class GuideMenuController {
    private Main gameMain;

    public GuideMenuController(Main gameMain) {
        this.gameMain = gameMain;
    }

    public void onBackClicked() {

        gameMain.changeScreen(gameMain.getPreviousScreenMode());
    }
}
