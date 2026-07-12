package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.SettingsController;
import com.workshop.views.SettingsMenuView;

public class SettingsScreen implements Screen {

    private SettingsMenuView settingsView;
    private SettingsController controller;
    private Main game;

    public SettingsScreen(Main game) {
        this.game = game;

        this.controller = new SettingsController(game);

        this.settingsView = new SettingsMenuView(controller);
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        settingsView.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        settingsView.resize(width, height);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        settingsView.dispose();
    }
}
