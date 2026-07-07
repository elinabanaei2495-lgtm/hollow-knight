package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.GuideMenuController;
import com.workshop.services.FontManager;

public class GuideMenuView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private GuideMenuController controller;

    private BitmapFont titleFont;
    private BitmapFont contentFont; // 🌟 فونت جدید برای متن‌های راهنما

    public GuideMenuView(GuideMenuController controller) {
        this.controller = controller;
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

        // ۱. ساخت فونت‌ها
        titleFont = FontManager.getInstance().createFont(80);
        contentFont = FontManager.getInstance().createFont(23); // سایز ۳۰ برای خوانایی بهتر متن‌های طولانی

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle contentStyle = new Label.LabelStyle(contentFont, com.badlogic.gdx.graphics.Color.LIGHT_GRAY);

        // ۲. ساخت تیتر
        Label titleLabel = new Label("GUIDE", titleStyle);

        // ۳. ساخت متن‌های راهنما (بر اساس ۲۰ نمره پروژه)
        // از \n برای رفتن به خط بعدی استفاده شده است
        String guideText =
            "--- CONTROLS ---\n" +
                "Move: Arrow Keys (Left / Right)\n" +
                "Jump: Z\n" +
                "Attack (Nail): X  |  Dash: C\n\n" +

                "--- ABILITIES & MECHANICS ---\n" +
                "Health: You start with 5 Masks. Taking damage removes a mask.\n" +
                "Soul: Striking enemies with your Nail fills your Soul vessel.\n" +
                "Focus (Heal): Hold 'A' to consume Soul and restore Health.\n\n" +

                "--- CHEAT CODES ---\n" +
                "Noclip: Press 'ctrl + N' to walk through walls.\n" +
                "God Mode: Press 'ctrl + G' to become invincible.\n" +
                "Refill Soul Vessel: Press 'ctrl + S' to instantly fill your Soul vessel.\n"+
                "Boss Arena Teleport: Press 'ctrl + T' to fight with boss directly.\n"+
                "Heal Emergency: Press 'ctrl + H' to increase your health once before death.\n"+
                "Kill Insta: Press 'ctrl + K' to kill all enemies in room.";

        Label contentLabel = new Label(guideText, contentStyle);
        contentLabel.setAlignment(Align.center); // وسط‌چین کردن متن‌ها

        // ۴. ساخت دکمه برگشت
        TextButton backBtn = new TextButton("Back", skin);

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onBackClicked();
            }
        });

        // ۵. چیدمان در Table
        table.top().padTop(30);
        table.add(titleLabel).padBottom(25).row();
        table.add(contentLabel).padBottom(40).row(); // قرار دادن متن راهنما در وسط
        table.add(backBtn).padBottom(15).row();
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
        contentFont.dispose(); // 🌟 حتما باید فونت دوم هم از حافظه پاک شود
    }
}
