package com.workshop.views.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.workshop.Main;
import com.workshop.controllers.StartGameController;
import com.workshop.views.StartGameView;

public class StartGameScreen extends ScreenAdapter {
    private StartGameView view;

    public StartGameScreen(Main game) {
        StartGameController controller = new StartGameController(game);
        this.view = new StartGameView(controller);
    }

    @Override
    public void render(float delta) {
        view.render(delta);
    }

    @Override
    public void dispose() {
        view.dispose();
    }
}
