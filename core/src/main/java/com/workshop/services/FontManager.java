package com.workshop.services;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class FontManager {

    private static FontManager instance;
    private FreeTypeFontGenerator generator;


    private FontManager() {
        generator = new FreeTypeFontGenerator(Gdx.files.internal("assets/skin/TrajanPro-Regular.ttf"));
    }

    public static FontManager getInstance() {
        if (instance == null) {
            instance = new FontManager();
        }
        return instance;
    }


    public BitmapFont createFont(int size) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;

        return generator.generateFont(parameter);
    }


    public void dispose() {
        if (generator != null) {
            generator.dispose();
        }
    }
}
