package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.AchievementController;
import com.workshop.views.AchievementMenuView;

public class AchievementScreen implements Screen {

    private final AchievementController controller;
    private final AchievementMenuView view;

    public AchievementScreen(Main mainGame) {
        this.controller = new AchievementController(mainGame);

        this.view = new AchievementMenuView(this.controller);
    }

    @Override
    public void show() {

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
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        view.dispose();
    }
}
