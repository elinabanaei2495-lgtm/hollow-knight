package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.MapDataService;
import com.workshop.views.GameView;
import com.workshop.views.inputHandlers.GameInputHandler;

public class GameScreen implements Screen {

    private Game gameModel;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private TiledMap map;

    @Override
    public void show() {
        gameModel = Game.getInstance();

        // ۱. لود کردن فایل نقشه (مسیر فایل مپ خودت رو اینجا بذار)
        map = new TmxMapLoader().load("assets/tileMaps/roomOneOfGreenPath.tmx");

        // ۲. استخراج دیتا و ساختن Room
        MapDataService mapDataService = new MapDataService(map);
        Room testRoom = new Room(mapDataService);
        gameModel.setCurrRoom(testRoom);

        // ۳. ساختن View و پاس دادن مپ برای رندر شدن تو پس‌زمینه
        gameView = new GameView(map);

        // ۴. معرفی کنترلر کیبورد
        inputHandler = new GameInputHandler(gameModel.getHollowKnight());
        Gdx.input.setInputProcessor(inputHandler);
    }

    @Override
    public void render(float delta) {
        if (gameModel.getHollowKnight().isReadyToEndGame()) {
            System.out.println("GAME OVER!");
            return;
        }

        // آپدیت منطق فیزیک
        gameModel.update(delta);

        // رسم گرافیک
        gameView.render(gameModel);
    }

    @Override
    public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        gameView.dispose();
        if (map != null) map.dispose(); // پاک کردن مپ از مموری کارت گرافیک
    }
}
