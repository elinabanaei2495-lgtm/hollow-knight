package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.StartGameController;

public class StartGameView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private StartGameController controller;

    public StartGameView(StartGameController controller) {
        this.controller = controller;
        // ۱. تغییر به ScreenViewport برای هماهنگی با منوی اصلی
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));

        setupUI();
    }

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(table);

        // ۲. ساخت همان فونت و لیبل که در MainMenu داشتی
        com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator generator =
            new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator(Gdx.files.internal("assets/skin/TrajanPro-Regular.ttf"));

        com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 60;
        parameter.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        parameter.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

        com.badlogic.gdx.graphics.g2d.BitmapFont largeFont = generator.generateFont(parameter);
        generator.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle(largeFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("SELECT PROFILE", labelStyle); // متن مورد نظر برای این صفحه

        // ۳. دقیقاً همان padهای منوی اصلی
        table.top().padTop(45);
        table.add(titleLabel).padBottom(40).row();

        // ۴. ساخت دکمه‌ها با همان padها
        TextButton newGameBtn = new TextButton("Start New Game", skin);
        TextButton backBtn = new TextButton("Back", skin);

        table.add(newGameBtn).padBottom(18).row();
        table.add(backBtn).padBottom(18).row();

        // اتصال دکمه‌ها
        newGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onStartNewGameClicked(); }
        });

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onBackClicked(); }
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
    }
}
