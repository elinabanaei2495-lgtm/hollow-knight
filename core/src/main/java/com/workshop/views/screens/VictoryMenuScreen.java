package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.VictoryMenuController;
import com.workshop.views.VictoryMenuView;

public class VictoryMenuScreen implements Screen {

    private Main gameMain;
    private VictoryMenuController controller;
    private VictoryMenuView view;

    public VictoryMenuScreen(Main gameMain) {
        this.gameMain = gameMain;
        this.controller = new VictoryMenuController(gameMain);
        this.view = new VictoryMenuView(controller);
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
    }

    @Override
    public void dispose() {
        view.dispose();
    }
}
