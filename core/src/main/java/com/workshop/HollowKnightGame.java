package com.workshop; // پکیج اصلی پروژه شما

import com.badlogic.gdx.Game;
import com.workshop.views.screens.GameScreen;

public class HollowKnightGame extends Game {

    @Override
    public void create() {
        // به محض اجرای برنامه، صفحه تست (GameScreen) را روی مانیتور نشان بده
        setScreen(new GameScreen());
    }
}
