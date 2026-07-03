package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.models.enums.ScreenMode;
import com.workshop.services.FontManager; // ایمپورت مدیر فونت

public class Main extends Game {

    // یک متد تمیز برای تعویض اسکرین با استفاده از Enum
    public void changeScreen(ScreenMode mode) {
        setScreen(mode.getScreenInstance(this));
    }

    @Override
    public void create() {
        // شروع بازی با منوی اصلی
        changeScreen(ScreenMode.MAIN_MENU);
    }

    // 🌟 اضافه کردن متد dispose برای پاکسازی نهایی حافظه
    @Override
    public void dispose() {
        super.dispose(); // ابتدا بستن اسکرین فعلی و ملزومات پیش‌فرض LibGDX

        // نابود کردن جنریتور فونت برای جلوگیری از نشت حافظه (Memory Leak)
        FontManager.getInstance().dispose();
    }
}
