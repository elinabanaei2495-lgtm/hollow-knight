package com.workshop.views.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.workshop.Main;
import com.workshop.controllers.MainMenuController;
import com.workshop.views.MainMenuView;

public class MainMenuScreen extends ScreenAdapter {
    private MainMenuController controller;
    private MainMenuView view;

    public MainMenuScreen(Main game) {
        this.controller = new MainMenuController(game);

        this.view = new MainMenuView(controller);
    }

    @Override
    public void render(float delta) {
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        view.resize(width, height);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (view != null) {
            view.dispose();
        }
    }
}
