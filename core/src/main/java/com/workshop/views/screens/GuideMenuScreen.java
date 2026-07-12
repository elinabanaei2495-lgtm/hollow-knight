package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.GuideMenuController;
import com.workshop.views.GuideMenuView;

public class GuideMenuScreen implements Screen {

    private Main gameMain;
    private GuideMenuController controller;
    private GuideMenuView view;

    public GuideMenuScreen(Main gameMain) {
        this.gameMain = gameMain;
        this.controller = new GuideMenuController(gameMain);
        this.view = new GuideMenuView(controller);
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
