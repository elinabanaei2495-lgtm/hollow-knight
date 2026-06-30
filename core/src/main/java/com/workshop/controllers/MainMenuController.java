package com.workshop.controllers;

import com.badlogic.gdx.Gdx;
import com.workshop.Main;
import com.workshop.models.enums.ScreenMode;

public class MainMenuController {
    private final Main game;

    public MainMenuController(Main game) {
        this.game = game;
    }

    public void onStartGameClicked() {
        game.changeScreen(ScreenMode.START_GAME_MENU);
    }

    public void onSettingsClicked() {
        game.changeScreen(ScreenMode.SETTINGS_MENU);
    }

    public void onGuideClicked() {
        game.changeScreen(ScreenMode.GUIDE_MENU);
    }

    public void onAchievementsClicked() {
        game.changeScreen(ScreenMode.ACHIEVEMENTS_MENU);
    }

    public void onExitClicked() {
        Gdx.app.exit();
    }
}
