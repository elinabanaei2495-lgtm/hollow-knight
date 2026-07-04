package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import com.workshop.controllers.InventoryMenuController;
import com.workshop.models.enums.CharmType;
import com.workshop.services.FontManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryMenuView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private InventoryMenuController controller;

    private BitmapFont titleFont;
    private BitmapFont itemFont;

    private Map<CharmType, Image> charmImages = new HashMap<>();
    private Map<CharmType, Label> charmLabels = new HashMap<>();
    private List<Texture> loadedIcons = new ArrayList<>();

    public InventoryMenuView(InventoryMenuController controller) {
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

        // ۱. ساخت فونت‌ها
        titleFont = FontManager.getInstance().createFont(80);
        itemFont = FontManager.getInstance().createFont(20); // فونت توضیحات

        // ۲. ساخت تیتر
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        Label titleLabel = new Label("INVENTORY", titleStyle);

        mainTable.top().padTop(45);
        mainTable.add(titleLabel).padBottom(40).row();

        // ۳. ساخت لیست چارم‌ها
        Table listTable = new Table();
        Label.LabelStyle textStyle = new Label.LabelStyle(itemFont, Color.WHITE);

        for (CharmType type : CharmType.values()) {
            // لود کردن عکس چارم
            Texture iconTex;
            try {
                iconTex = new Texture(Gdx.files.internal(type.iconPath));
            } catch (Exception e) {
                // در صورت پیدا نشدن عکس، از یک عکس پیش‌فرض استفاده کند
                iconTex = new Texture(Gdx.files.internal("assets/Inventory & UI/select_game_HUD_0002_health_frame.png"));
            }
            loadedIcons.add(iconTex);

            Image charmImage = new Image(iconTex);
            Label charmLabel = new Label(type.title + ": " + type.description, textStyle);

            // ذخیره برای آپدیت رنگ‌ها
            charmImages.put(type, charmImage);
            charmLabels.put(type, charmLabel);

            // اعمال رنگ‌بندی اولیه بر اساس وضعیت فعلی
            updateCharmVisuals(type);

            // اضافه کردن قابلیت کلیک
            charmImage.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    controller.onCharmClicked(type); // پردازش کلیک
                    updateAllCharmVisuals();         // آپدیت گرافیک بلافاصله بعد از کلیک
                }
            });

            // چیدمان لیست: عکس سمت چپ، متن سمت راست
            listTable.add(charmImage).size(50, 50).padRight(20).padBottom(20);
            listTable.add(charmLabel).left().padBottom(20).row();
        }

        mainTable.add(listTable).padBottom(40).row();

        // ۴. ساخت دکمه بازگشت
        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.onBackClicked();
            }
        });
        mainTable.add(backBtn).padBottom(20).row();
    }

    // متد تغییر رنگ چارم بر اساس وضعیت
    private void updateCharmVisuals(CharmType type) {
        Image img = charmImages.get(type);
        Label lbl = charmLabels.get(type);

        if (controller.getKnight().hasCharm(type)) {
            // اگر فعال بود، رنگ‌های اصلی (روشن)
            img.setColor(Color.WHITE);
            lbl.setColor(Color.WHITE);
        } else {
            // اگر غیرفعال بود، تاریک (خاکستری)
            img.setColor(Color.DARK_GRAY);
            lbl.setColor(Color.DARK_GRAY);
        }
    }

    private void updateAllCharmVisuals() {
        for (CharmType type : CharmType.values()) {
            updateCharmVisuals(type);
        }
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
