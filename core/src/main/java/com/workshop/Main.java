package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.models.enums.ScreenMode;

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
}
