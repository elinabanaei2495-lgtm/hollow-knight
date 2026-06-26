package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.workshop.controllers.GameController;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.views.GameView;
import com.workshop.views.inputHandlers.GameInputHandler;

public class GameScreen implements Screen {

    private Game gameModel;
    private GameController gameController;
    private GameView gameView;

    @Override
    public void show() {
        // ۱. دریافت مدل (دنیای بازی که در پس‌زمینه لود و آماده شده است)
        gameModel = Game.getInstance();

        // ۲. ساخت ویو (دیگر مپ را در کانستراکتور نمی‌گیرد، چون مپ مدام عوض می‌شود)
        gameView = new GameView();

        // ۳. ساخت کنترلر
        gameController = new GameController(gameModel);

        // ۴. معرفی کنترلر کیبورد
        GameInputHandler inputHandler = new GameInputHandler(gameController);
        Gdx.input.setInputProcessor(inputHandler);
    }

    @Override
    public void render(float delta) {
        // مرحله اول: آپدیت منطق ریاضی و فیزیک
        gameController.update(delta);

        // مرحله دوم: نقاشی کردن اتاق فعلی
        Room currRoom = gameModel.getCurrRoom();
        if (currRoom != null) {
            // کل آبجکت روم رو پاس می‌دیم تا ویو به زنده‌ها، مرده‌ها و مپ دسترسی داشته باشه
            gameView.render(
                gameModel.getHollowKnight(),
                currRoom,
                delta
            );
        }
    }

    @Override
    public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        gameView.dispose();
    }
}
