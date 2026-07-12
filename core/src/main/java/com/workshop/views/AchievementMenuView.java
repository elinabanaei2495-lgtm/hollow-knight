package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import com.workshop.controllers.AchievementController; // کنترلر این منو
import com.workshop.models.enums.AchievementType;
import com.workshop.services.eventManagers.AchievementManager;
import com.workshop.services.FontManager;

import java.util.ArrayList;
import java.util.List;

public class AchievementMenuView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private AchievementController controller;

    private BitmapFont titleFont;
    private BitmapFont itemFont;


    private List<Texture> loadedIcons = new ArrayList<>();

    public AchievementMenuView(AchievementController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);


        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));

        setupUI();
    }

    private void setupUI() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(mainTable);

        titleFont = FontManager.getInstance().createFont(80);
        itemFont = FontManager.getInstance().createFont(40);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        Label titleLabel = new Label("ACHIEVEMENTS", titleStyle);

        mainTable.top().padTop(45);
        mainTable.add(titleLabel).padBottom(40).row();

        Table listTable = new Table();

        Label.LabelStyle unlockedStyle = new Label.LabelStyle(itemFont, Color.WHITE);
        Label.LabelStyle lockedStyle = new Label.LabelStyle(itemFont, Color.DARK_GRAY); // استایل خاکستری

        for (AchievementType type : AchievementType.values()) {
            boolean isUnlocked = AchievementManager.getInstance().isUnlocked(type);

            Texture iconTex;
            try {
                iconTex = new Texture(Gdx.files.internal(type.iconPath));
                loadedIcons.add(iconTex);
            } catch (Exception e) {
                iconTex = new Texture(Gdx.files.internal("assets/Inventory & UI/select_game_HUD_0002_health_frame.png"));
                loadedIcons.add(iconTex);
            }

            Image iconImage = new Image(iconTex);
            Label nameLabel = new Label(type.title, isUnlocked ? unlockedStyle : lockedStyle);

            if (!isUnlocked) {
                iconImage.setColor(Color.DARK_GRAY);

            }

            listTable.add(iconImage).size(64, 64).padRight(20).padBottom(15);
            listTable.add(nameLabel).left().padBottom(15).row();
        }

        mainTable.add(listTable).padBottom(40).row();

        TextButton backBtn = new TextButton("Back", skin);
        mainTable.add(backBtn).padBottom(20).row();

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onBackClicked();
            }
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
        titleFont.dispose();
        itemFont.dispose();

        for (Texture tex : loadedIcons) {
            tex.dispose();
        }
    }
}
