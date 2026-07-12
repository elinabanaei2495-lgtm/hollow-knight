package com.workshop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.enums.EventType;
import com.workshop.services.AssetLoader;
import com.workshop.services.eventManagers.AudioManager;
import com.workshop.services.FontManager;
import com.workshop.services.SaveManager;
import com.workshop.services.eventManagers.EventManager;

public class Main extends Game {
// skin from 404106399
    private ScreenMode currentScreenMode;
    private ScreenMode previousScreenMode;

    @Override
    public void create() {
        AssetLoader.loadAll();

        SaveManager.getInstance().loadGlobalData();

        EventManager.getInstance().notify(EventType.WORLD_CHANGED, "MainMenu");

        changeScreen(ScreenMode.MAIN_MENU);
    }

    public void changeScreen(ScreenMode mode) {
        if (this.currentScreenMode != null) {
            this.previousScreenMode = this.currentScreenMode;
        }

        this.currentScreenMode = mode;

        setScreen(mode.getScreenInstance(this));
    }

    public ScreenMode getPreviousScreenMode() {
        if (previousScreenMode == null) {
            return ScreenMode.MAIN_MENU;
        }
        return previousScreenMode;
    }

    @Override
    public void render() {
        AudioManager.getInstance().update(Gdx.graphics.getDeltaTime());
        super.render();
    }

    @Override
    public void dispose() {

        super.dispose();

        AudioManager.getInstance().dispose();
        FontManager.getInstance().dispose();
    }
}
