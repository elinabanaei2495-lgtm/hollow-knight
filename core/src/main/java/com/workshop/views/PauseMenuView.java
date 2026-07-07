package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.PauseMenuController;
import com.workshop.services.FontManager;

public class PauseMenuView {
    private Stage stage;
    private Skin skin;
    private PauseMenuController controller;
    private ShapeRenderer shapeRenderer;

    // 🌟 متغیرهای فونت
    private BitmapFont titleFont;
    private BitmapFont contentFont;

    public PauseMenuView(PauseMenuController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        shapeRenderer = new ShapeRenderer();

        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));

        setupUI();
    }

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // ۱. ساخت فونت‌ها با سایز مناسب
        titleFont = FontManager.getInstance().createFont(35); // تیتر کمی کوچکتر برای منوی پاز
        contentFont = FontManager.getInstance().createFont(23);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle contentStyle = new Label.LabelStyle(contentFont, com.badlogic.gdx.graphics.Color.LIGHT_GRAY);

        // ۲. ساخت دکمه‌ها
        TextButton continueBtn = new TextButton("Continue", skin);
        TextButton settingsBtn = new TextButton("Settings", skin);
        TextButton saveExitBtn = new TextButton("Save & Exit", skin);

        // ۳. ساخت متن‌های کدهای تقلب
        Label titleLabel = new Label("CHEAT CODES", titleStyle);

        String cheatsText =
            "Noclip: Press 'ctrl + N' to walk through walls.\n" +
                "God Mode: Press 'ctrl + G' to become invincible.\n" +
                "Refill Soul Vessel: Press 'ctrl + S' to instantly fill your Soul vessel.\n"+
                "Boss Arena Teleport: Press 'ctrl + T' to fight with boss directly.\n"+
                "Heal Emergency: Press 'ctrl + H' to increase your health once before death.\n"+
                "Kill Insta: Press 'ctrl + K' to kill all enemies in room.";

        Label contentLabel = new Label(cheatsText, contentStyle);
        contentLabel.setAlignment(Align.center);

        // ۴. چیدمان در صفحه (دکمه‌ها بالا، متن پایین)
        table.top().padTop(85); // چسباندن کل جدول به بالای صفحه

        // دکمه‌ها
        table.add(continueBtn).fillX().padBottom(15).row();
        table.add(settingsBtn).fillX().padBottom(15).row();
        table.add(saveExitBtn).fillX().padBottom(75).row(); // فاصله بیشتر قبل از شروع متن تقلب

        // متن کدهای تقلب
        table.add(titleLabel).padBottom(30).row();
        table.add(contentLabel).row();

        // ۵. اتصال رویدادها
        continueBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onResumeClicked();
            }
        });

        settingsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onSettingsClicked();
            }
        });

        saveExitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onSaveAndExitClicked();
            }
        });
    }

    public void render(float delta) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f); // پس‌زمینه نیمه‌شفاف
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void setInputProcessor() {
        Gdx.input.setInputProcessor(stage);
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
        shapeRenderer.dispose();
        // 🌟 حتماً فونت‌ها باید اینجا آزاد شوند
        titleFont.dispose();
        contentFont.dispose();
    }
}
