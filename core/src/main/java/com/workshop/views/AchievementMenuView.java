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

    // فونت‌ها
    private BitmapFont titleFont;
    private BitmapFont itemFont; // فونت کوچکتر برای اسم دستاوردها

    // لیستی برای نگهداری عکس‌های لود شده تا در انتها پاکسازی (Dispose) شوند
    private List<Texture> loadedIcons = new ArrayList<>();

    public AchievementMenuView(AchievementController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // لود کردن فایل‌های گرافیکی پایه
        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));

        setupUI();
    }

    private void setupUI() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(mainTable);

        // ۱. ساخت فونت‌ها از طریق مدیر فونت
        titleFont = FontManager.getInstance().createFont(80); // فونت تیتر
        itemFont = FontManager.getInstance().createFont(40);  // فونت آیتم‌ها

        // ۲. ساخت تیتر منو
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        Label titleLabel = new Label("ACHIEVEMENTS", titleStyle);

        mainTable.top().padTop(45);
        mainTable.add(titleLabel).padBottom(40).row();

        // ۳. ساخت لیست دستاوردها
        // یک جدول داخلی می‌سازیم تا چیدمان عکس و متن تمیزتر دربیاید
        Table listTable = new Table();

        Label.LabelStyle unlockedStyle = new Label.LabelStyle(itemFont, Color.WHITE);
        Label.LabelStyle lockedStyle = new Label.LabelStyle(itemFont, Color.DARK_GRAY); // استایل خاکستری

        for (AchievementType type : AchievementType.values()) {
            boolean isUnlocked = AchievementManager.getInstance().isUnlocked(type);

            Texture iconTex;
            try {
                // 🌟 اینجا مستقیماً کل آدرس رو از اینام می‌خونیم
                iconTex = new Texture(Gdx.files.internal(type.iconPath));
                loadedIcons.add(iconTex);
            } catch (Exception e) {
                // عکس پیش‌فرض در صورت پیدا نشدن فایل اصلی
                iconTex = new Texture(Gdx.files.internal("assets/Inventory & UI/select_game_HUD_0002_health_frame.png"));
                loadedIcons.add(iconTex);
            }

            // ... بقیه کدهای ل

            Image iconImage = new Image(iconTex);
            Label nameLabel = new Label(type.title, isUnlocked ? unlockedStyle : lockedStyle);

            if (!isUnlocked) {
                // 🌟 ترفند جادویی: اگر قفل بود، عکس هم تاریک و خاکستری می‌شود
                iconImage.setColor(Color.DARK_GRAY);

                // (اختیاری) اگر خواستی اسم دستاوردهای باز نشده مخفی بماند، این خط را از کامنت در بیاور:
                // nameLabel.setText("???");
            }

            // چیدمانِ یک سطر: عکس در سمت چپ، متن در سمت راست
            listTable.add(iconImage).size(64, 64).padRight(20).padBottom(15);
            listTable.add(nameLabel).left().padBottom(15).row();
        }

        // اضافه کردن جدول لیست به جدول اصلی
        mainTable.add(listTable).padBottom(40).row();

        // ۴. ساخت دکمه برگشت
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
        itemFont.dispose(); // آزاد کردن فونت سایز ۴۰

        // آزاد کردن تک‌تکِ عکس‌های دستاوردها از حافظه کارت گرافیک
        for (Texture tex : loadedIcons) {
            tex.dispose();
        }
    }
}
