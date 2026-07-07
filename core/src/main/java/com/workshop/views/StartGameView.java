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

// ایمپورت‌های جدید برای سیستم سیو
import com.workshop.services.SaveManager;
import com.workshop.models.save.GameState;

public class StartGameView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private Texture frameIconTexture;
    private StartGameController controller;

    private BitmapFont titleFont;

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

        titleFont = FontManager.getInstance().createFont(80);

        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("SELECT PROFILE", labelStyle);

        table.top().padTop(45);
        table.add(titleLabel).padBottom(40).row();

        // دکمه شروع بازی جدید
        ImageTextButton newGameBtn = createIconButton("Start New Game", frameIconTexture);
        table.add(newGameBtn).fillX().padBottom(30).row();

        newGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onStartNewGameClicked();
            }
        });

        // خواندن فایل‌های ذخیره از SaveManager
        GameState[] slots = SaveManager.getInstance().getAllSaveSlots();

        // ساخت ۴ دکمه برای اسلات‌ها به صورت داینامیک
        for (int i = 0; i < 4; i++) {
            final int slotIndex = i + 1;
            final GameState state = slots[i];

            // اگر اسلات پر بود نام مکان را بنویس، اگر نه بنویس Empty Slot
            String buttonText = (state != null) ? "Game " + slotIndex + " - " + state.currentWorldName : "Empty Game";

            ImageTextButton slotBtn = createIconButton(buttonText, frameIconTexture);

            // تنظیم فاصله برای دکمه آخر
            float bottomPad = (i == 3) ? 30f : 15f;
            table.add(slotBtn).fillX().padBottom(bottomPad).row();

            slotBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (state != null) {
                        // فقط اگر اسلات پر بود، دستور لود کردن را به کنترلر بفرست
                        controller.onLoadGameClicked(slotIndex);
                    }
                }
            });
        }

        // دکمه بازگشت
        TextButton backBtn = new TextButton("Back", skin);
        table.add(backBtn).padBottom(18).row();

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onBackClicked();
            }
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
        titleFont.dispose();
    }
}
