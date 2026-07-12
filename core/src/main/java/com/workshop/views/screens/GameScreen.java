package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.GameController;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.views.GameView;
import com.workshop.views.inputHandlers.GameInputHandler;

public class GameScreen implements Screen {

    private Game gameModel;
    private GameController gameController;
    private GameView gameView;
    private Main mainGame;

    public GameScreen(Main main) {
        mainGame= main;
    }

    @Override
    public void show() {
        gameModel = Game.getInstance();
        gameView = new GameView();
        gameController = new GameController(gameModel,mainGame);

        GameInputHandler inputHandler = new GameInputHandler(gameController);
        Gdx.input.setInputProcessor(inputHandler);
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1/30f);

        gameController.update(clampedDelta);

        Room currRoom = gameModel.getCurrRoom();
        if (currRoom != null) {
            gameView.render(
                gameModel.getHollowKnight(),
                currRoom,
                clampedDelta
            );
        }
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) {
            gameView.resize(width, height);
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        gameView.dispose();
    }
}
