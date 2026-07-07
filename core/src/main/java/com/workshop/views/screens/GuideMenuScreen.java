package com.workshop.views.screens;

import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.GuideMenuController;
import com.workshop.views.GuideMenuView;

public class GuideMenuScreen implements Screen {

    private Main gameMain;
    private GuideMenuController controller;
    private GuideMenuView view;

    public GuideMenuScreen(Main gameMain) {
        this.gameMain = gameMain;
        // ساخت کنترلر و ویو و اتصال آن‌ها به یکدیگر
        this.controller = new GuideMenuController(gameMain);
        this.view = new GuideMenuView(controller);
    }

    @Override
    public void show() {
        // این متد زمانی اجرا می‌شود که این اسکرین روی صفحه نمایش داده شود
        // چون پردازش ورودی‌ها را در سازنده View تنظیم کردیم، اینجا نیاز به کد اضافه‌ای نیست
    }

    @Override
    public void render(float delta) {
        // سپردن وظیفه رندر و آپدیت فریم‌ها به ویو
        view.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        // آپدیت کردن سایز صفحه برای جلوگیری از به هم ریختن UI
        view.resize(width, height);
    }

    @Override
    public void pause() {
        // برای منوها معمولاً استفاده نمی‌شود
    }

    @Override
    public void resume() {
        // برای منوها معمولاً استفاده نمی‌شود
    }

    @Override
    public void hide() {
        // این متد زمانی اجرا می‌شود که از این اسکرین به یک اسکرین دیگر برویم
    }

    @Override
    public void dispose() {
        // پاکسازی حافظه رم با صدا زدن متد dispose در ویو
        view.dispose();
    }
}
