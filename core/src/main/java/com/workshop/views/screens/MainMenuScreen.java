package com.workshop.views.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.workshop.Main;
import com.workshop.controllers.MainMenuController;
import com.workshop.views.MainMenuView;

public class MainMenuScreen extends ScreenAdapter {
    private MainMenuController controller;
    private MainMenuView view;

    public MainMenuScreen(Main game) {
        // ۱. ساخت کنترلر و پاس دادن مرجع کلاس اصلی (Game) به آن
        // تا کنترلر بتواند دستور تغییر صفحه را به Main بدهد
        this.controller = new MainMenuController(game);

        // ۲. ساخت ویو و اتصال آن به کنترلر
        // تا ویو بداند وقتی روی دکمه‌ای کلیک شد، به چه کسی خبر بدهد
        this.view = new MainMenuView(controller);
    }

    @Override
    public void render(float delta) {
        // موتور بازی این متد را ۶۰ بار در ثانیه صدا می‌زند
        // ما هم زحمتِ کشیدنِ دکمه‌ها و پس‌زمینه را به گردن View می‌اندازیم
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        // وقتی کاربر اندازه پنجره را تغییر داد، View هم باید خودش را تطبیق دهد
        view.resize(width, height);
    }

    @Override
    public void hide() {
        // متد hide زمانی صدا زده می‌شود که با changeScreen از این صفحه به صفحه دیگری (مثلاً Settings) می‌رویم.
        // برای اینکه حافظه RAM اشغال نماند، به محض خروج از صفحه، آن را پاک (dispose) می‌کنیم.
        dispose();
    }

    @Override
    public void dispose() {
        // پاکسازی تمام عکس‌ها و اسکین‌ها برای جلوگیری از Memory Leak
        if (view != null) {
            view.dispose();
        }
    }
}
