package com.workshop.models.enums;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.views.screens.*;
import java.util.function.Function;

public enum ScreenMode {
    MAIN_MENU(MainMenuScreen::new),
    START_GAME_MENU(StartGameScreen::new),
    SETTINGS_MENU(SettingsScreen::new),
    GUIDE_MENU(GuideMenuScreen::new),
    ACHIEVEMENTS_MENU(AchievementScreen::new),
    INVENTORY_MENU(InventoryMenuScreen::new),
    GAME(GameScreen::new),
    VICTORY_MENU(VictoryMenuScreen::new),
    PAUSE_MENU(PauseMenuScreen::new);


    private final Function<Main, Screen> screenBuilder;

    ScreenMode(Function<Main, Screen> screenBuilder) {
        this.screenBuilder = screenBuilder;
    }

    public Screen getScreenInstance(Main game) {
        return screenBuilder.apply(game);
    }
}
