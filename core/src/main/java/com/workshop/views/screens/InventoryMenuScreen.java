package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.InventoryMenuController;
import com.workshop.views.InventoryMenuView;

public class InventoryMenuScreen implements Screen {

    private final InventoryMenuController controller;
    private final InventoryMenuView view;

    public InventoryMenuScreen(Main mainGame) {
        // ساختن کنترلر و ویو و وصل کردن آن‌ها به هم
        this.controller = new InventoryMenuController(mainGame);
        this.view = new InventoryMenuView(this.controller);
    }

    @Override
    public void show() {
        // زمانی که اسکرین به نمایش درمی‌آید
    }

    @Override
    public void render(float delta) {
        // رندر کردن گرافیک منو در هر فریم
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        // آپدیت کردن سایز المان‌ها در صورت تغییر سایز پنجره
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
        // وقتی از این منو خارج می‌شویم، بهتر است دیتای گرافیکی آن از گرافیک پاک شود
        dispose();
    }

    @Override
    public void dispose() {
        // پاکسازی تکسچرها و استیج‌ها از حافظه
        view.dispose();
    }
}
