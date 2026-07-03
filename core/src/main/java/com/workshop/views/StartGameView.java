package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageTextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.StartGameController;
import com.workshop.services.FontManager;

public class StartGameView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private Texture frameIconTexture;
    private StartGameController controller;

    private BitmapFont titleFont; // 🌟 متغیر فونت

    public StartGameView(StartGameController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));
        frameIconTexture = new Texture(Gdx.files.internal("assets/Inventory & UI/select_game_HUD_0002_health_frame.png"));

        setupUI();
    }

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(table);

        // 🌟 دریافت فونت با سایز 80
        titleFont = FontManager.getInstance().createFont(80);

        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("SELECT PROFILE", labelStyle);

        table.top().padTop(45);
        table.add(titleLabel).padBottom(40).row();

        ImageTextButton newGameBtn = createIconButton("Start New Game", frameIconTexture);
        ImageTextButton btnGame1   = createIconButton("First Game", frameIconTexture);
        ImageTextButton btnGame2   = createIconButton("Second Game", frameIconTexture);
        ImageTextButton btnGame3   = createIconButton("Third Game", frameIconTexture);
        ImageTextButton btnGame4   = createIconButton("Fourth Game", frameIconTexture);

        TextButton backBtn = new TextButton("Back", skin);

        table.add(newGameBtn).fillX().padBottom(30).row();
        table.add(btnGame1).fillX().padBottom(15).row();
        table.add(btnGame2).fillX().padBottom(15).row();
        table.add(btnGame3).fillX().padBottom(15).row();
        table.add(btnGame4).fillX().padBottom(30).row();
        table.add(backBtn).padBottom(18).row();

        newGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onStartNewGameClicked(); }
        });

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { controller.onBackClicked(); }
        });
    }

    private ImageTextButton createIconButton(String text, Texture iconTex) {
        ImageTextButton.ImageTextButtonStyle baseStyle = skin.get(ImageTextButton.ImageTextButtonStyle.class);
        ImageTextButton.ImageTextButtonStyle customStyle = new ImageTextButton.ImageTextButtonStyle(baseStyle);
        customStyle.imageUp = new TextureRegionDrawable(new TextureRegion(iconTex));

        ImageTextButton button = new ImageTextButton(text, customStyle);
        button.getImageCell().padRight(15f);
        button.left();

        return button;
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
        frameIconTexture.dispose();
        titleFont.dispose(); // 🌟 آزادسازی حافظه فونت
    }
}
