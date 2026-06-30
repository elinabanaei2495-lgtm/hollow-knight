package com.workshop.testing;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class SkinPreview extends ScreenAdapter {
    private Stage stage;
    private Skin mainSkin;   // HollowSkin
    private Skin sliderSkin; // slider
    private Skin scrollSkin; // VerticalScroller

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // لود کردن هر سه اسکین از پوشه skin
        mainSkin = new Skin(Gdx.files.internal("assets/skin/HollowKnight-Skins-main/ui/General/HollowSkin.json"));
        sliderSkin = new Skin(Gdx.files.internal("assets/skin/HollowKnight-Skins-main/ui/Slider/slider.json"));
        scrollSkin = new Skin(Gdx.files.internal("assets/skin/HollowKnight-Skins-main/ui/VerticalScroller/VerticalScroller.json"));

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.top().pad(50); // چیدمان از بالا
        stage.addActor(rootTable);

        // ۱. اضافه کردن دکمه از اسکین اصلی (HollowSkin)
        TextButton testButton = new TextButton("Click Me!", mainSkin, "default");
        rootTable.add(testButton).width(200).height(50).padBottom(20);
        rootTable.row();

        // ۲. اضافه کردن اسلایدر از اسکین دوم (slider)
        // استایل "menuSlider" در فایل slider.json تعریف شده است
        Slider testSlider = new Slider(0, 100, 1, false, sliderSkin, "menuSlider");
        rootTable.add(testSlider).width(300).padBottom(20);
        rootTable.row();

        // ۳. اضافه کردن اسکرول‌بار از اسکین سوم (VerticalScroller)
        Table scrollContent = new Table();
        for (int i = 0; i < 10; i++) {
            scrollContent.add(new Label("Item " + i, mainSkin)).pad(10).row();
        }
        ScrollPane scrollPane = new ScrollPane(scrollContent, scrollSkin, "default");
        rootTable.add(scrollPane).size(150, 150);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1); // رنگ پس‌زمینه طوسی برای اینکه اسکین‌های روشن دیده شوند
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        mainSkin.dispose();
        sliderSkin.dispose();
        scrollSkin.dispose();
    }
}
