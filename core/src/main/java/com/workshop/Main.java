package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.testing.MapTestScreen;
import com.workshop.views.screens.GameScreen;

public class Main extends Game {

    @Override
    public void create() {
        // رفتن به صفحه تست هنگام اجرای بازی
        setScreen(new GameScreen());
    }
}
