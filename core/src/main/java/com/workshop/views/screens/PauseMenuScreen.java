package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.PauseMenuController;
import com.workshop.views.PauseMenuView;

public class PauseMenuScreen implements Screen {
    private PauseMenuController controller;
    private PauseMenuView view;

    public PauseMenuScreen(Main gameMain) {
        controller = new PauseMenuController(gameMain);
        view = new PauseMenuView(controller);
    }

    @Override
    public void show() {
        // موس و کیبورد را در اختیار این منو قرار می‌دهیم
        view.setInputProcessor();
    }

    @Override
    public void render(float delta) {
        // نکته بسیار مهم: ما در اینجا Gdx.gl.glClear را صدا نمی‌زنیم!
        // به این ترتیب، آخرین فریمِ کلاس GameScreen روی مانیتور باقی می‌ماند
        // و این منو مانند یک لایه شیشه‌ای روی آن قرار می‌گیرد.
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        view.resize(width, height);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        view.dispose();
    }
}
