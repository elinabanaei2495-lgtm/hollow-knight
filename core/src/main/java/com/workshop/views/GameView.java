package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.FalseKnightAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.enums.AnimationMetaData;
import com.workshop.views.animationManager.enums.CrawlidAnimationData;
import com.workshop.views.animationManager.enums.HuskHornHeadAnimationData;
import com.workshop.views.animationManager.enums.MossflyAnimationData;

import java.util.HashMap;
import java.util.Map;

public class GameView {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    // 🌟 ملزومات UI
    private final OrthographicCamera uiCamera;
    private float visualSoul = 0f;
    private Texture fullMaskTex;
    private Texture emptyMaskTex;
    private Texture fullSoulTex;
    private Texture emptySoulTex;

    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap currentActiveMap;

    private final KnightAnimator knightAnimator;
    private final FalseKnightAnimator falseKnightAnimator;
    private final Map<Enemy, EnemyAnimator> enemyAnimators = new HashMap<>();

    public GameView() {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);

        // تنظیمات دوربین رابط کاربری
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, 800, 600);

        // 🌟 لود کردن عکس‌ها (لطفا نام پوشه و فایل‌ها را با فایل‌های اصلی پروژه‌ات هماهنگ کن)
        fullMaskTex = new Texture(Gdx.files.internal("assets/animations/HUD/FilledHealthShine_000.png"));
        emptyMaskTex = new Texture(Gdx.files.internal("assets/animations/HUD/EmptyHealth.png"));
        fullSoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/HUD Cln_254.png"));
        emptySoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/HealthBar_005.png"));

        falseKnightAnimator = new FalseKnightAnimator();
        knightAnimator = new KnightAnimator();
    }

    public void registerEnemy(Enemy enemy, Map<EnemyState, AnimationMetaData> enemyData) {
        EnemyAnimator animator = new EnemyAnimator(enemyData, 0.1f);
        enemyAnimators.put(enemy, animator);
    }

    private void autoRegisterEnemy(Enemy enemy) {
        Map<EnemyState, AnimationMetaData> animData = new HashMap<>();

        if (enemy instanceof Crawlid) {
            animData.put(EnemyState.NORMAL_MOVING, CrawlidAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, CrawlidAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING, CrawlidAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, CrawlidAnimationData.HIT);
            animData.put(EnemyState.DYING, CrawlidAnimationData.DEAD);
            animData.put(EnemyState.DEAD, CrawlidAnimationData.DEAD);
        }
        else if (enemy instanceof HuskHornhead) {
            animData.put(EnemyState.NORMAL_MOVING, HuskHornHeadAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, HuskHornHeadAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING, HuskHornHeadAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, HuskHornHeadAnimationData.HIT);
            animData.put(EnemyState.DYING, HuskHornHeadAnimationData.DEAD);
            animData.put(EnemyState.DEAD, HuskHornHeadAnimationData.DEAD);
        }
        else if (enemy instanceof Mossfly) {
            animData.put(EnemyState.NORMAL_MOVING, MossflyAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, MossflyAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING, MossflyAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, MossflyAnimationData.HIT);
            animData.put(EnemyState.DYING, MossflyAnimationData.DEAD);
            animData.put(EnemyState.DEAD, MossflyAnimationData.DEAD);
        }

        if (!animData.isEmpty()) {
            registerEnemy(enemy, animData);
        }
    }

    public void render(HollowKnight knight, Room room, float delta) {
        MapDataService mapData = room.getMapDataService();
        TiledMap roomMap = mapData.getTiledMap();

        boolean isMapChanged = updateMap(roomMap);

        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        updateCamera(knight, roomMap, isMapChanged);

        mapRenderer.render(mapData.getBackgroundLayers());

        renderEntities(knight, room, delta);

        drawDebugShapes(room);

        mapRenderer.render(mapData.getMainLayers());
        mapRenderer.render(mapData.getForegroundLayers());

        // 🌟 در آخر، رسم رابط کاربری روی بقیه لایه‌ها
        renderUI(knight, delta);
    }

    private boolean updateMap(TiledMap roomMap) {
        boolean isMapChanged = false;
        if (this.currentActiveMap != roomMap) {
            this.currentActiveMap = roomMap;
            isMapChanged = true;

            if (mapRenderer == null) {
                mapRenderer = new OrthogonalTiledMapRenderer(currentActiveMap);
            } else {
                mapRenderer.setMap(currentActiveMap);
            }
        }
        return isMapChanged;
    }

    private void updateCamera(HollowKnight knight, TiledMap roomMap, boolean isMapChanged) {
        float targetX = knight.getPosition().x + (knight.getKnightHitBox().width / 2f);
        float targetY = knight.getPosition().y + (knight.getKnightHitBox().height / 2f) + 50f;

        if (isMapChanged) {
            camera.position.set(targetX, targetY, 0);
        } else {
            camera.position.lerp(new Vector3(targetX, targetY, 0), 0.1f);
        }

        MapProperties prop = roomMap.getProperties();
        int mapWidthInTiles = prop.get("width", Integer.class);
        int mapHeightInTiles = prop.get("height", Integer.class);
        int tilePixelWidth = prop.get("tilewidth", Integer.class);
        int tilePixelHeight = prop.get("tileheight", Integer.class);

        float mapPixelWidth = mapWidthInTiles * tilePixelWidth;
        float mapPixelHeight = mapHeightInTiles * tilePixelHeight;

        float cameraHalfWidth = camera.viewportWidth / 2f;
        float cameraHalfHeight = camera.viewportHeight / 2f;

        float minCameraX = cameraHalfWidth;
        float maxCameraX = Math.max(mapPixelWidth - cameraHalfWidth, minCameraX);

        float minCameraY = cameraHalfHeight;
        float maxCameraY = Math.max(mapPixelHeight - cameraHalfHeight, minCameraY);

        camera.position.x = MathUtils.clamp(camera.position.x, minCameraX, maxCameraX);
        camera.position.y = MathUtils.clamp(camera.position.y, minCameraY, maxCameraY);

        camera.update();
        mapRenderer.setView(camera);
    }

    private void renderEntities(HollowKnight knight, Room room, float delta) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (Enemy corpse : room.getGraveyardService().getDeadCorpses()) {
            if (!enemyAnimators.containsKey(corpse)) {
                autoRegisterEnemy(corpse);
            }
            if (enemyAnimators.containsKey(corpse)) {
                enemyAnimators.get(corpse).render(batch, corpse, delta);
            }
        }

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!enemyAnimators.containsKey(enemy)) {
                autoRegisterEnemy(enemy);
            }
            if (enemyAnimators.containsKey(enemy)) {
                enemyAnimators.get(enemy).render(batch, enemy, delta);
            }
        }

        FalseKnight boss = room.getFalseKnight();
        if (boss != null) {
            falseKnightAnimator.render(batch, boss, delta);
        }

        knightAnimator.render(batch, knight, delta);

        batch.end();
    }

    private void drawDebugShapes(Room room) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!enemyAnimators.containsKey(enemy)) {
                shapeRenderer.setColor(Color.RED);
                shapeRenderer.rect(enemy.getEnemyHitBox().x, enemy.getEnemyHitBox().y,
                    enemy.getEnemyHitBox().width, enemy.getEnemyHitBox().height);
            }
        }

        shapeRenderer.end();
    }

    // 🌟 متد رسم رابط کاربری با استفاده از UI Camera و سیستم Lerp و بُرش دایره
    private void renderUI(HollowKnight knight, float delta) {
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        // 1. رسم ماسک‌های سلامتی
        int maxHealth = 5; // اگر در آینده داینامیک شد، knight.getMaxHp() را صدا بزن
        int currentHealth = knight.getHp();

        float maskStartX = 120f; // فاصله ماسک‌ها از لبه چپ (کنار سول کشیده شود)
        float maskStartY = uiCamera.viewportHeight - 80f;
        float maskSpacing = 60f;

        for (int i = 0; i < maxHealth; i++) {
            float x = maskStartX + (i * maskSpacing);
            if (i < currentHealth) {
                batch.draw(fullMaskTex, x, maskStartY, 50, 50);
            } else {
                batch.draw(emptyMaskTex, x, maskStartY, 50, 50);
            }
        }

        // 2. رسم دایره سول با افکت بالا آمدن نرم
        float soulX = 20f;
        float soulY = uiCamera.viewportHeight - 120f;

        // الف) رسم شیشه خالی پس‌زمینه
        batch.draw(emptySoulTex, soulX, soulY, 80, 80);

        // ب) Lerp نرم به سمت مقدار واقعی
        float maxSoul = knight.getMaxSoul();
        float targetSoul = knight.getSoul();

        visualSoul = MathUtils.lerp(visualSoul, targetSoul, 5f * delta);
        float percent = visualSoul / maxSoul;
        percent = Math.max(0f, Math.min(1f, percent));

        // ج) قیچی کردن عکس دایره پر
        if (percent > 0f) {
            int texWidth = fullSoulTex.getWidth();
            int texHeight = fullSoulTex.getHeight();

            int srcHeight = (int)(texHeight * percent);
            int srcY = texHeight - srcHeight;

            float drawHeight = 80f * percent;

            batch.draw(
                fullSoulTex,
                soulX, soulY,
                80, drawHeight,
                0, srcY,
                texWidth, srcHeight,
                false, false
            );
        }

        batch.end();
    }

    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        // 🌟 آپدیت دوربین UI
        uiCamera.viewportWidth = width;
        uiCamera.viewportHeight = height;
        uiCamera.update();
    }

    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();

        // 🌟 آزادسازی حافظه تکسچرهای UI
        fullMaskTex.dispose();
        emptyMaskTex.dispose();
        fullSoulTex.dispose();
        emptySoulTex.dispose();

        if (mapRenderer != null) mapRenderer.dispose();
        knightAnimator.dispose();
    }
}
