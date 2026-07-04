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
        // ۱. حل باگ Delta Spike: نهایتاً زمانِ یک فریم را به 0.033 ثانیه (۳۰ فریم) محدود می‌کنیم
        // این کار باعث می‌شود حتی اگر بازی لگ زد یا منو دیر لود شد، شوالیه از زمین رد نشود!
        float clampedDelta = Math.min(delta, 1/30f);

        // استفاده از زمانِ کنترل شده برای آپدیت فیزیک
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
        // ۲. حل مشکل کوری دوربین: پاس دادن سایز صفحه به کلاس GameView
        if (gameView != null) {
            // نکته: حتماً باید متد resize در GameView را نوشته باشی
            // تا camera و viewport خودشان را با width و height جدید آپدیت کنند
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
