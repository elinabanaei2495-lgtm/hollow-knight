package com.workshop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.enums.EventType;
import com.workshop.services.AssetLoader;
import com.workshop.services.eventManagers.AudioManager;
import com.workshop.services.FontManager;
import com.workshop.services.SaveManager;
import com.workshop.services.eventManagers.EventManager;

public class Main extends Game {

    // متغیرهای مربوط به حافظه مسیر (UI Backstack) برای دکمه‌های Back
    private ScreenMode currentScreenMode;
    private ScreenMode previousScreenMode;

    @Override
    public void create() {
        // ۱. بارگیری تمامی منابع صوتی در حافظه رم قبل از هر چیز
        AssetLoader.loadAll();

        // ۲. لود کردن داده‌های سراسری و اچیومنت‌ها
        SaveManager.getInstance().loadGlobalData();

        // ۳. شلیک رویداد ورود به منوی اصلی برای پخش بلافاصله‌ی موسیقیِ منو
        EventManager.getInstance().notify(EventType.WORLD_CHANGED, "MainMenu");

        // ۴. شروع بازی و نمایش منوی اصلی
        changeScreen(ScreenMode.MAIN_MENU);
    }

    // متد تمیز برای تعویض اسکرین که مسیرها را هم به خاطر می‌سپارد
    public void changeScreen(ScreenMode mode) {
        // الف) قبل از رفتن به صفحه جدید، صفحه فعلی را در حافظه ذخیره می‌کنیم
        if (this.currentScreenMode != null) {
            this.previousScreenMode = this.currentScreenMode;
        }

        // ب) صفحه جدید را به عنوان صفحه فعلی ثبت می‌کنیم
        this.currentScreenMode = mode;

        // ج) اجرای تعویض اسکرین
        setScreen(mode.getScreenInstance(this));
    }

    // این متد در کنترلرها (مثل SettingsMenuController) برای دکمه Back استفاده می‌شود
    public ScreenMode getPreviousScreenMode() {
        // اگر به هر دلیلی صفحه قبلی خالی بود (مثلا ابتدای بازی)، امن‌ترین راه بازگشت به منوی اصلی است
        if (previousScreenMode == null) {
            return ScreenMode.MAIN_MENU;
        }
        return previousScreenMode;
    }

    @Override
    public void render() {
        // 🌟 آپدیت کردن موتور صوتی در هر فریم برای محاسبات Crossfade
        AudioManager.getInstance().update(Gdx.graphics.getDeltaTime());

        // سپردن ادامه رندر به اسکرینی که الان فعال است
        super.render();
    }

    @Override
    public void dispose() {
        // بستن اسکرین فعلی و ملزومات پیش‌فرض LibGDX
        super.dispose();

        // 🌟 نابود کردن تمام سرویس‌ها برای جلوگیری از نشت حافظه (Memory Leak)
        AudioManager.getInstance().dispose();
        FontManager.getInstance().dispose();
    }
}
