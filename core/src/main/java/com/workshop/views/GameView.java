package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align; // 🌟 ایمپورت اضافه شده برای وسط‌چین کردن

import com.workshop.models.enums.AchievementType;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.eventManagers.EventListener;
import com.workshop.services.eventManagers.EventManager;
import com.workshop.services.FontManager; // 🌟 ایمپورت مدیر فونت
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

public class GameView implements EventListener {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private final OrthographicCamera uiCamera;
    private float visualSoul = 0f;
    private Texture fullMaskTex;
    private Texture emptyMaskTex;
    private Texture fullSoulTex;
    private Texture emptySoulTex;

    // ملزومات نمایش پاپ‌آپ
    private BitmapFont font;
    private GlyphLayout glyphLayout;
    private String popupMessage = "";
    private float popupTimer = 0f;
    private final float POPUP_DURATION = 3f;
    private float popupAlpha = 0f;

    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap currentActiveMap;

    private final KnightAnimator knightAnimator;
    private final FalseKnightAnimator falseKnightAnimator;
    private final Map<Enemy, EnemyAnimator> enemyAnimators = new HashMap<>();

    public GameView() {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1920, 1080);

        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, 1920, 1080);

        fullMaskTex = new Texture(Gdx.files.internal("assets/animations/HUD/FilledHealthShine_000.png"));
        emptyMaskTex = new Texture(Gdx.files.internal("assets/animations/HUD/EmptyHealth.png"));
        fullSoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/HUD Cln_254.png"));
        emptySoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/HealthBar_005.png"));

        // 🌟 ساخت فونت با سایز ۵۵ از FontManager
        font = FontManager.getInstance().createFont(45);
        glyphLayout = new GlyphLayout();

        EventManager.getInstance().addListener(EventType.SHOW_MESSAGE_POPUP, this);
        EventManager.getInstance().addListener(EventType.ACHIEVEMENT_UNLOCKED, this);

        falseKnightAnimator = new FalseKnightAnimator();
        knightAnimator = new KnightAnimator();
    }

    @Override
    public void onNotify(EventType eventType, Object data) {
        if (eventType == EventType.SHOW_MESSAGE_POPUP) {
            popupMessage = (String) data;
        }
        else if (eventType == EventType.ACHIEVEMENT_UNLOCKED) {
            AchievementType achievement = (AchievementType) data;
            popupMessage = "Achievement Unlocked:\n" + achievement.title;
        }

        // فقط تایمر رو ریست می‌کنیم (محاسبه چیدمان رو به رندر منتقل کردیم تا داینامیک بشه)
        popupTimer = POPUP_DURATION;
        popupAlpha = 0f;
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
        mapRenderer.render(mapData.getMainLayers());
        mapRenderer.render(mapData.getForegroundLayers());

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
            if (!enemyAnimators.containsKey(corpse)) autoRegisterEnemy(corpse);
            if (enemyAnimators.containsKey(corpse)) enemyAnimators.get(corpse).render(batch, corpse, delta);
        }

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!enemyAnimators.containsKey(enemy)) autoRegisterEnemy(enemy);
            if (enemyAnimators.containsKey(enemy)) enemyAnimators.get(enemy).render(batch, enemy, delta);
        }

        FalseKnight boss = room.getFalseKnight();
        if (boss != null) {
            falseKnightAnimator.render(batch, boss, delta);
        }

        knightAnimator.render(batch, knight, delta);
        batch.end();
    }

    private void renderUI(HollowKnight knight, float delta) {
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        int maxHealth = 5;
        int currentHealth = knight.getHp();
        float maskStartX = 120f;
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

        float soulX = 20f;
        float soulY = uiCamera.viewportHeight - 120f;
        batch.draw(emptySoulTex, soulX, soulY, 80, 80);

        float maxSoul = knight.getMaxSoul();
        float targetSoul = knight.getSoul();
        visualSoul = MathUtils.lerp(visualSoul, targetSoul, 5f * delta);
        float percent = Math.max(0f, Math.min(1f, visualSoul / maxSoul));

        if (percent > 0f) {
            int texWidth = fullSoulTex.getWidth();
            int texHeight = fullSoulTex.getHeight();
            int srcHeight = (int)(texHeight * percent);
            int srcY = texHeight - srcHeight;
            float drawHeight = 80f * percent;

            batch.draw(fullSoulTex, soulX, soulY, 80, drawHeight, 0, srcY, texWidth, srcHeight, false, false);
        }

        // 🌟 ۴. رسم پاپ‌آپ‌های پیام با چینش جدید
        // 🌟 ۴. رسم پاپ‌آپ‌های پیام با کنترل دقیق رنگ و مکان
        if (popupTimer > 0) {
            popupTimer -= delta;

            // افکت Fade (محاسبه شفافیت)
            if (popupTimer > POPUP_DURATION - 0.5f) {
                popupAlpha += delta * 2f;
            } else if (popupTimer < 0.5f) {
                popupAlpha -= delta * 2f;
            } else {
                popupAlpha = 1f;
            }
            popupAlpha = MathUtils.clamp(popupAlpha, 0f, 1f);

            // 🎨 تنظیم رنگ:
            // اعداد به ترتیب: (قرمز، سبز، آبی، شفافیت)
            // اگر رنگ کاملاً سفید می‌خوای، سه تای اول رو 1f بذار.
            // اگر همون زرد/طلایی رو دوست داشتی: (1f, 0.9f, 0.5f, popupAlpha)
            font.setColor(new Color(1f, 1f, 1f, popupAlpha));

            // 📐 تنظیم چینش متن (بدون باگ برای چند خطی‌ها):
            // وقتی عرض هدف رو 0 می‌دیم و از Align.center استفاده می‌کنیم،
            // LibGDX متن رو دقیقاً حول محور Xای که بهش می‌دیم وسط‌چین می‌کنه.
            glyphLayout.setText(font, popupMessage, font.getColor(), 0, Align.center, false);

            // 🎯 تنظیم مکان دقیق روی صفحه (X و Y):

            // X: دقیقاً وسط عرض مانیتور
            float textX = uiCamera.viewportWidth / 2f;

            // Y: وسطِ ارتفاع مانیتور.
            // برای اینکه یکم بیاد پایین‌تر، یه مقدار ازش کم می‌کنیم (مثلاً 50 پیکسل).
            // هرچی عدد 50f رو بیشتر کنی، متن پایین‌تر میاد.
            float textY = (uiCamera.viewportHeight ) - 80f;

            font.draw(batch, glyphLayout, textX, textY);
        }

        batch.end();
    }

    public void resize(int width, int height) {
        // ۱. آپدیت سایز دوربین دنیای بازی (چون مرکزش دنبال شوالیه است، همین براش کافیه)
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        // 🌟 ۲. آپدیت دوربین رابط کاربری (UI)
        // استفاده از setToOrtho باعث میشه هم سایز جدید رو بگیره و هم نقطه صفر و صفر رو بندازه گوشه پایین-چپ مانیتور!
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
    }

    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        fullMaskTex.dispose();
        emptyMaskTex.dispose();
        fullSoulTex.dispose();
        emptySoulTex.dispose();
        font.dispose(); // آزادسازی فونت ۵۵

        if (mapRenderer != null) mapRenderer.dispose();
        knightAnimator.dispose();
    }
}
