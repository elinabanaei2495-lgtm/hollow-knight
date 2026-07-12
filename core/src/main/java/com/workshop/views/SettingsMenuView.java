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
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.SettingsController;
import com.workshop.services.eventManagers.AudioManager;
import com.workshop.services.FontManager;

public class SettingsMenuView {
    private Stage stage;
    private Skin skin;
    private Texture bgTexture;
    private BitmapFont titleFont;
    private SettingsController controller;

    // 🌟 المان‌های تعاملی را به متغیرهای کلاس تبدیل کردیم تا در هر دو تابع در دسترس باشند
    private Slider musicSlider;
    private TextButton toggleSfxBtn;
    private TextButton toggleMusicBtn;
    private TextButton resetBtn;
    private TextButton backBtn;

    public SettingsMenuView(SettingsController controller) {
        this.controller = controller;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("assets/skin/Hollow Knight Skin.json"));
        bgTexture = new Texture(Gdx.files.internal("assets/Backgrounds/main_background.png"));

        setupUI();
    }

    // ==========================================
    // تابع اول: فقط برای ساخت المان‌ها و چیدمان
    // ==========================================
    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        stage.addActor(table);

        titleFont = FontManager.getInstance().createFont(80);
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("SETTINGS", titleStyle);
        Label musicLabel = new Label("Music Volume", skin);

        // مقداردهی المان‌ها
        musicSlider = new Slider(0f, 1f, 0.05f, false, skin);
        musicSlider.setValue(AudioManager.getInstance().isMusicMuted() ? 0f : AudioManager.getInstance().getMusicVolume());

        String sfxInitialText = AudioManager.getInstance().isSfxMuted() ? "SFX: OFF" : "SFX: ON";
        toggleSfxBtn = new TextButton(sfxInitialText, skin);

        String musicInitialText = AudioManager.getInstance().isMusicMuted() ? "Music: OFF" : "Music: ON";
        toggleMusicBtn = new TextButton(musicInitialText, skin);

        resetBtn = new TextButton("Reset Default", skin);
        backBtn = new TextButton("Back", skin);

        // 🌟 صدا زدن تابع دوم برای اتصال رویدادها
        setupListeners();

        // چیدمان در جدول
        table.top().padTop(55);
        table.add(titleLabel).colspan(2).padBottom(80).row();
        table.add(musicLabel).right().padRight(20).padBottom(60);
        table.add(musicSlider).width(300).left().padBottom(60).row();
        table.add(toggleSfxBtn).colspan(2).padBottom(35).row();
        table.add(toggleMusicBtn).colspan(2).padBottom(35).row();
        table.add(resetBtn).colspan(2).padBottom(45).row();
        table.add(backBtn).colspan(2).padBottom(18).row();
    }

    // ==========================================
    // تابع دوم: فقط برای مدیریت کلیک‌ها و تغییرات
    // ==========================================
    private void setupListeners() {
        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!AudioManager.getInstance().isMusicMuted()) {
                    controller.onMusicVolumeChanged(musicSlider.getValue());
                }
            }
        });

        toggleSfxBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onToggleSfxClicked();
                toggleSfxBtn.setText(AudioManager.getInstance().isSfxMuted() ? "SFX: OFF" : "SFX: ON");
            }
        });

        toggleMusicBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onToggleMusicClicked();
                toggleMusicBtn.setText(AudioManager.getInstance().isMusicMuted() ? "Music: OFF" : "Music: ON");

                if (AudioManager.getInstance().isMusicMuted()) {
                    musicSlider.setValue(0f);
                } else {
                    musicSlider.setValue(AudioManager.getInstance().getMusicVolume());
                }
            }
        });

        resetBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onResetClicked();
                musicSlider.setValue(SettingsController.DEFAULT_VOLUME);
                toggleSfxBtn.setText("SFX: ON");
                toggleMusicBtn.setText("Music: ON");
            }
        });

        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.onBackPressed();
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
    }
}
