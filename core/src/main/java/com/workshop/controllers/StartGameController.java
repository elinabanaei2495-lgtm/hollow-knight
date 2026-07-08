package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.gameModels.Game;
import com.workshop.services.SaveManager;

public class StartGameController {
    private Main game;

    public StartGameController(Main game) {
        this.game = game;
    }

    public void onStartNewGameClicked() {
        // تنظیم عدد -1 به معنی شروع یک بازی کاملا جدید است
        SaveManager.getInstance().setCurrentSaveSlot(-1);
        Game gameData= Game.getInstance();
        if (gameData != null) {
            SaveManager.getInstance().startNewGame(gameData);
        } else {
            SaveManager.getInstance().setCurrentSaveSlot(-1);
        }
        game.changeScreen(ScreenMode.GAME);
    }

    public void onLoadGameClicked(int slotIndex) {
        // لود کردن اطلاعات از روی فایل به داخل مدل مرکزی بازی
        SaveManager.getInstance().loadGame(Game.getInstance(), slotIndex);

        game.changeScreen(ScreenMode.GAME);
    }

    public void onBackClicked() {
        game.changeScreen(ScreenMode.MAIN_MENU);
    }
}
