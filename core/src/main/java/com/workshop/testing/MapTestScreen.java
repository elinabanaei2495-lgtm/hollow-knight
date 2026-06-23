package com.workshop.testing;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class MapTestScreen extends ScreenAdapter {
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;

    @Override
    public void show() {
        try {
            // ۱. لود مستقیم فایل مپ Tiled توسط خود LibGDX
            // آدرس فایل tmx خودت را اینجا دقیقاً چک کن
            map = new TmxMapLoader().load("assets/tileMaps/roomOneOfCrossRoads.tmx");

            // ۲. ساخت رندرر داخلی LibGDX برای مپ‌های لایه‌ای
            mapRenderer = new OrthogonalTiledMapRenderer(map);

            // ۳. تنظیم دوربین بازی برای نمایش مپ
            camera = new OrthographicCamera();
            // ۱۲۸۰ در ۷۲۰ رزولوشن استاندارد برای تست است
            camera.setToOrtho(false, 1280, 720);

            // قرار دادن دوربین در موقعیت مناسب برای دیدن شروع مپ
            camera.position.set(640, 360, 0);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void render(float delta) {
        // ۴. پاک کردن صفحه و رنگ‌آمیزی پس‌زمینه با سرمه‌ای تیره اتمسفریک (Crossroads)
        // مقادیر رنگ (RGB) تقسیم بر ۲۵۵ شده‌اند تا در محدوده 0.0 تا 1.0 قرار بگیرند
        Gdx.gl.glClearColor(16f / 255f, 20f / 255f, 36f / 255f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (mapRenderer != null) {
            // ۵. به‌روزرسانی ماتریس‌های دوربین و متصل کردن آن به رندرر مپ
            camera.update();
            mapRenderer.setView(camera);

            // ۶. رندر و ترسیم خودکار تمام لایه‌های تایل و تصاویر (مثل لایه مه)
            mapRenderer.render();
        }
    }

    @Override
    public void resize(int width, int height) {
        // هماهنگ نگه داشتن ابعاد دوربین در صورت تغییر سایز پنجره
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void dispose() {
        // آزاد کردن حافظه رم پس از بستن بازی برای جلوگیری از Memory Leak
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
    }
}
