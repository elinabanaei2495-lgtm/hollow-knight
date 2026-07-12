package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.InventoryMenuController;
import com.workshop.views.InventoryMenuView;

public class InventoryMenuScreen implements Screen {

    private final InventoryMenuController controller;
    private final InventoryMenuView view;

    public InventoryMenuScreen(Main mainGame) {
        this.controller = new InventoryMenuController(mainGame);
        this.view = new InventoryMenuView(this.controller);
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
