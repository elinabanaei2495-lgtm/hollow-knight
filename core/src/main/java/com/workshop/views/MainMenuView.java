package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label; // اضافه شد
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.MainMenuController;

public class MainMenuView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private MainMenuController controller;
    private Cursor customCursor; // برای نگهداری کرسر اختصاصی

    public MainMenuView(MainMenuController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));

        // تنظیم کرسر اختصاصی
        // setupCursor();
        setupUI();
    }

    /*private void setupCursor() {
        Pixmap pixmap = new Pixmap(Gdx.files.internal("assets/cursor.png")); // آدرس فایل کرسرت
        customCursor = Gdx.graphics.newCursor(pixmap, pixmap.getWidth() / 2, pixmap.getHeight() / 2);
        Gdx.graphics.setCursor(customCursor);
        pixmap.dispose();
    }*/

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(table);

        // ۱. اضافه کردن عنوان بازی به بالای صفحه
        com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator generator =
            new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator(Gdx.files.internal("assets/skin/TrajanPro-Regular.ttf"));

        com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 60; // سایز واقعی فونت را بزرگ انتخاب کن (به جای اسکیل)
        parameter.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        parameter.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

        com.badlogic.gdx.graphics.g2d.BitmapFont largeFont = generator.generateFont(parameter);
        generator.dispose(); // آزاد کردن حافظه ژنراتور

// ۲. ساختِ لیبل با فونتِ جدید و با کیفیت
        Label.LabelStyle labelStyle = new Label.LabelStyle(largeFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("Hollow Knight", labelStyle);

// ۳. اضافه کردن به جدول (بدون نیاز به setFontScale)
        table.top().padTop(45);
        table.add(titleLabel).padBottom(40).row(); // لیبل در سطر اول

        // ۲. ساخت دکمه‌ها
        TextButton startGameBtn = new TextButton("Start Game", skin);
        TextButton settingsBtn = new TextButton("Settings", skin);
        TextButton guideBtn = new TextButton("Guide", skin);
        TextButton achievementsBtn = new TextButton("Achievements", skin);
        TextButton exitBtn = new TextButton("Quit Game", skin);

        // ۳. اضافه کردن دکمه‌ها به جدول
        table.add(startGameBtn).padBottom(18).row();
        table.add(settingsBtn).padBottom(18).row();
        table.add(guideBtn).padBottom(18).row();
        table.add(achievementsBtn).padBottom(18).row();
        table.add(exitBtn).padBottom(18).row();

        // اتصال دکمه‌ها (به همین ترتیب بقیه دکمه‌ها را هم اضافه کن)
        startGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onStartGameClicked(); }
        });

        exitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onExitClicked(); }
        });
    }

    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
        bgTexture.dispose();
        //customCursor.dispose(); // آزاد کردن حافظه کرسر
    }
}
