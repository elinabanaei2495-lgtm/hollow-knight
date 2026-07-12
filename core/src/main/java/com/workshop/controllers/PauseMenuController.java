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

        gameMain.changeScreen(ScreenMode.GAME);
    }

    public void onSettingsClicked() {
        gameMain.changeScreen(ScreenMode.SETTINGS_MENU);
    }

    public void onSaveAndExitClicked() {
        SaveManager.getInstance().saveGame(Game.getInstance());

        gameMain.changeScreen(ScreenMode.MAIN_MENU);
    }
}
