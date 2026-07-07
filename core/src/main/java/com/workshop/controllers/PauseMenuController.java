package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.EventType;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.gameModels.Game;
import com.workshop.services.SaveManager;
import com.workshop.services.eventManagers.EventManager;

public class PauseMenuController {
    private Main gameMain;

    public PauseMenuController(Main gameMain) {
        this.gameMain = gameMain;
    }

    public void onResumeClicked() {
        String currentWorld = Game.getInstance().getCurrWorld().getWorldName();
       EventManager.getInstance().notify(EventType.WORLD_CHANGED, currentWorld);
        // برگشت به صفحه بازی (ادامه بازی)
        gameMain.changeScreen(ScreenMode.GAME);
    }

    public void onCheatsClicked() {
        System.out.println("Cheats Menu Opened!");
        // gameMain.changeScreen(ScreenMode.CHEATS_MENU);
    }

    public void onSettingsClicked() {
        // باز کردن منوی تنظیمات
        System.out.println("Settings Menu Opened!");
        gameMain.changeScreen(ScreenMode.SETTINGS_MENU);
    }

    public void onSaveAndExitClicked() {
        // ۱. ذخیره دقیق وضعیت فعلی بازی در اسلات انتخاب شده
        SaveManager.getInstance().saveGame(Game.getInstance());
        System.out.println("Game saved successfully.");

        // ۲. بازگشت به منوی اصلی
        gameMain.changeScreen(ScreenMode.MAIN_MENU);
    }
}
