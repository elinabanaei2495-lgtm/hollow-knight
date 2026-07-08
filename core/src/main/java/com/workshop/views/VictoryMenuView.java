package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.VictoryMenuController;
import com.workshop.models.gameModels.Game;
import com.workshop.services.FontManager;

public class VictoryMenuView {
    private Stage stage;
    private Skin skin;
    private VictoryMenuController controller;

    private BitmapFont titleFont;
    private BitmapFont statsFont;

    public VictoryMenuView(VictoryMenuController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // لود کردن اسکین دکمه‌ها
        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));

        setupUI();
    }

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        // چون بک‌گراند مشکی خالص می‌خواهیم، هیچ عکسی به پس‌زمینه تیبل نمی‌دهیم
        stage.addActor(table);

        // ۱. ساخت فونت‌ها با سایز درخواستی
        titleFont = FontManager.getInstance().createFont(80);
        statsFont = FontManager.getInstance().createFont(40);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.WHITE );
        Label.LabelStyle statsStyle = new Label.LabelStyle(statsFont, Color.WHITE);

        // ۲. ساخت تیتر پیروزی
        Label titleLabel = new Label("You Won!", titleStyle);
        titleLabel.setAlignment(Align.center);

        // ۳. دریافت و فرمت‌بندی اطلاعات آمار از مدل Game
        // فرض بر این است که متغیرهای deaths و kills را در Game.java اضافه کرده‌ای
        int deaths = Game.getInstance().getDeathCount();
        int kills = Game.getInstance().getKillCount();
        float totalTime = Game.getInstance().getTotalPlayTime();

        // تبدیل زمان به فرمت دقیقه و ثانیه (MM:SS)
        int minutes = (int) (totalTime / 60);
        int seconds = (int) (totalTime % 60);
        String timeString = String.format("%02d:%02d", minutes, seconds);

        String statsText =
            "Total Deaths: " + deaths + "\n\n" +
                "Enemies Killed: " + kills + "\n\n" +
                "Total Playtime: " + timeString;

        Label statsLabel = new Label(statsText, statsStyle);
        statsLabel.setAlignment(Align.center);

        // ۴. ساخت دکمه‌ها
        TextButton restartBtn = new TextButton("Start a New Game", skin);
        TextButton mainMenuBtn = new TextButton("Back to Main Menu", skin);

        restartBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onRestartClicked();
            }
        });

        mainMenuBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onMainMenuClicked();
            }
        });

        // ۵. چیدمان المان‌ها در صفحه
        table.center();
        table.add(titleLabel).padBottom(60).row();
        table.add(statsLabel).padBottom(80).row();
        table.add(restartBtn).padBottom(20).width(300).height(60).row();
        table.add(mainMenuBtn).padBottom(20).width(300).height(60).row();
    }

    public void render(float delta) {
        // ایجاد پس‌زمینه کاملاً مشکی خالص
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
        titleFont.dispose();
        statsFont.dispose();
    }
}
