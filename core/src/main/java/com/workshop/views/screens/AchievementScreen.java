package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.AchievementController;
import com.workshop.views.AchievementMenuView;

public class AchievementScreen implements Screen {

    private final AchievementController controller;
    private final AchievementMenuView view;

    public AchievementScreen(Main mainGame) {
        // ساخت کنترلر و پاس دادن بازی اصلی به آن
        this.controller = new AchievementController(mainGame);

        // ساخت ویو و پاس دادن کنترلر به آن
        this.view = new AchievementMenuView(this.controller);
    }

    @Override
    public void show() {
        // زمانی که این اسکرین روی صفحه نمایش داده می‌شود
    }

    @Override
    public void render(float delta) {
        // رندر کردن ویو در هر فریم
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        // آپدیت کردن سایز دوربین‌های ویو هنگام تغییر ابعاد پنجره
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
        // زمانی که بازی به یک اسکرین دیگر می‌رود، بهتر است این اسکرین از حافظه پاک شود
        dispose();
    }

    @Override
    public void dispose() {
        // پاکسازی تمام عکس‌ها و فونت‌ها از کارت گرافیک
        view.dispose();
    }
}
