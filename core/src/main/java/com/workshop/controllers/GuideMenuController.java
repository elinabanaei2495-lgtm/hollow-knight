package com.workshop.controllers;

import com.workshop.Main;

public class GuideMenuController {
    private Main gameMain;

    public GuideMenuController(Main gameMain) {
        this.gameMain = gameMain;
    }

    public void onBackClicked() {
        // بازگشت هوشمند به صفحه‌ای که بازیکن از آنجا آمده است (مثلا منوی اصلی یا پاز)
        gameMain.changeScreen(gameMain.getPreviousScreenMode());
    }
}
