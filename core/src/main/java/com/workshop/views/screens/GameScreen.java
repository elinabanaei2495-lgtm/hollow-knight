package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.workshop.controllers.GameController;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.MapDataService;
import com.workshop.views.GameView;
import com.workshop.views.inputHandlers.GameInputHandler;

public class GameScreen implements Screen {

    private Game gameModel;
    private GameController gameController;
    private GameView gameView;
    private TiledMap map;

    @Override
    public void show() {
        // ۱. ساخت مدل (دنیای بازی)
        gameModel = Game.getInstance();
        map = new TmxMapLoader().load("assets/tileMaps/roomOneOfGreenPath.tmx");
        MapDataService mapDataService = new MapDataService(map);
        Room testRoom = new Room(mapDataService);
        gameModel.setCurrRoom(testRoom);

        // ۲. ساخت ویو (نقاشِ مستقل)
        gameView = new GameView(map);

        // ۳. ساخت کنترلر (فقط به مدل دسترسی دارد)
        gameController = new GameController(gameModel);

        // ۴. معرفی کنترلر کیبورد
        GameInputHandler inputHandler = new GameInputHandler(gameController);
        Gdx.input.setInputProcessor(inputHandler);
    }

    @Override
    public void render(float delta) {

        // مرحله اول: کنترلر، منطق ریاضی و فیزیک رو یک قدم ببر جلو
        gameController.update(delta);

        // مرحله دوم: ویو، وضعیت فعلی مدل رو روی صفحه نقاشی کن
        // (ویو وقتی صدا زده میشه که محاسبات به طور کامل تمام شده)
        if (gameModel.getCurrRoom() != null) {
            gameView.render(
                gameModel.getHollowKnight(),
                gameModel.getCurrRoom().getEnemies(),
                gameModel.getCurrRoom().getMapDataService(),
                delta // ارسال دلتا برای آپدیت فریم‌های انیمیشن که بعداً اضافه می‌کنی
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
        if (map != null) map.dispose();
    }
}
