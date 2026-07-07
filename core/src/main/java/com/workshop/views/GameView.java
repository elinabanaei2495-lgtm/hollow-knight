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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;

import com.workshop.models.enums.AchievementType;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.GuardianCrystal;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.projectiles.Projectile; // 🌟 ایمپورت کلاس پرتابه
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.eventManagers.EventListener;
import com.workshop.services.eventManagers.EventManager;
import com.workshop.services.FontManager;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.FalseKnightAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.ProjectileAnimator; // 🌟 ایمپورت انیماتور پرتابه
import com.workshop.views.animationManager.enums.*;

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
    private final ProjectileAnimator projectileAnimator; // 🌟 متغیر انیماتور پرتابه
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
        fullSoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/FullHealthBar_005.png"));
        emptySoulTex = new Texture(Gdx.files.internal("assets/animations/HUD/HealthBar_005.png"));

        font = FontManager.getInstance().createFont(45);
        glyphLayout = new GlyphLayout();

        EventManager.getInstance().addListener(EventType.SHOW_MESSAGE_POPUP, this);
        EventManager.getInstance().addListener(EventType.ACHIEVEMENT_UNLOCKED, this);

        falseKnightAnimator = new FalseKnightAnimator();
        knightAnimator = new KnightAnimator();
        projectileAnimator = new ProjectileAnimator(); // 🌟 ساخت انیماتور پرتابه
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
        else if (enemy instanceof GuardianCrystal) {
            animData.put(EnemyState.NORMAL_MOVING, GuardianCrystalAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, GuardianCrystalAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING, GuardianCrystalAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, GuardianCrystalAnimationData.HIT);
            animData.put(EnemyState.DYING, GuardianCrystalAnimationData.DEAD);
            animData.put(EnemyState.DEAD, GuardianCrystalAnimationData.DEAD);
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
        //debug
        //drawDebugHitboxes(knight, room);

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

        // 🌟 رندر کردن پرتابه‌های فعال
        for (Projectile proj : room.getActiveProjectiles()) {
            if (proj.isActive()) {
                projectileAnimator.render(batch, proj, delta);
            }
        }

        batch.end();

        // رندر لیزر گاردین کریستال (قبلا لیزر هیچ رندری نداشت و نامرئی بود)
        renderGuardianLasers(room);
    }

    private void renderGuardianLasers(Room room) {
        boolean anyLaser = false;
        for (Enemy enemy : room.getActiveEnemies()) {
            if (enemy instanceof GuardianCrystal) {
                GuardianCrystal gc = (GuardianCrystal) enemy;
                if ((gc.isAiming() || gc.isFiring()) && gc.getLaserHitBox().width > 0) {
                    anyLaser = true;
                    break;
                }
            }
        }
        if (!anyLaser) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!(enemy instanceof GuardianCrystal)) continue;
            GuardianCrystal gc = (GuardianCrystal) enemy;
            Rectangle laser = gc.getLaserHitBox();
            if (laser.width <= 0) continue;

            if (gc.isAiming()) {
                // خط باریک قرمز هشدار هنگام نشانه‌گیری
                shapeRenderer.setColor(1f, 0.3f, 0.4f, 0.35f);
                shapeRenderer.rect(laser.x, laser.y, laser.width, laser.height);
            } else if (gc.isFiring()) {
                // هاله بیرونی و هسته روشن لیزر
                shapeRenderer.setColor(1f, 0.4f, 0.75f, 0.45f);
                shapeRenderer.rect(laser.x, laser.y - 6f, laser.width, laser.height + 12f);
                shapeRenderer.setColor(1f, 0.85f, 0.95f, 0.95f);
                shapeRenderer.rect(laser.x, laser.y, laser.width, laser.height);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderUI(HollowKnight knight, float delta) {
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        int maxHealth = 8;
        int currentHealth = knight.getHp();
        float maskStartX = 120f;
        float maskStartY = uiCamera.viewportHeight - 100f;
        float maskSpacing = 60f;

        for (int i = 0; i < maxHealth; i++) {
            float x = maskStartX + (i * maskSpacing);
            if (i < currentHealth) {
                batch.draw(fullMaskTex, x, maskStartY, 80, 100);
            } else {
                batch.draw(emptyMaskTex, x, maskStartY, 80, 100);
            }
        }

        float soulX = 10f;
        float soulY = uiCamera.viewportHeight - 110f;

        batch.draw(emptySoulTex, soulX, soulY, 140, 120);

        float maxSoul = knight.getMaxSoul();
        float targetSoul = knight.getSoul();
        visualSoul = MathUtils.lerp(visualSoul, targetSoul, 5f * delta);
        float percent = Math.max(0f, Math.min(1f, visualSoul / maxSoul));

        if (percent > 0f) {
            int texWidth = fullSoulTex.getWidth();
            int texHeight = fullSoulTex.getHeight();

            int srcHeight = (int)(texHeight * percent);
            int srcY = texHeight - srcHeight;

            float drawHeight = 120f * percent;

            batch.draw(fullSoulTex, soulX, soulY, 140, drawHeight, 0, srcY, texWidth, srcHeight, false, false);
        }

        if (popupTimer > 0) {
            popupTimer -= delta;

            if (popupTimer > POPUP_DURATION - 0.5f) {
                popupAlpha += delta * 2f;
            } else if (popupTimer < 0.5f) {
                popupAlpha -= delta * 2f;
            } else {
                popupAlpha = 1f;
            }
            popupAlpha = MathUtils.clamp(popupAlpha, 0f, 1f);

            font.setColor(new Color(1f, 1f, 1f, popupAlpha));

            glyphLayout.setText(font, popupMessage, font.getColor(), 0, Align.center, false);

            float textX = uiCamera.viewportWidth / 2f;
            float textY = (uiCamera.viewportHeight ) - 80f;

            font.draw(batch, glyphLayout, textX, textY);
        }

        batch.end();
    }

    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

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
        font.dispose();

        if (mapRenderer != null) mapRenderer.dispose();
        knightAnimator.dispose();
        projectileAnimator.dispose(); // 🌟 آزادسازی پرتابه از حافظه
    }

    // 🌟 متد رسم هیت‌باکس‌ها برای دیباگ بصری
    private void drawDebugHitboxes(HollowKnight knight, Room room) {
        // تنظیم دوربین برای رسم خطوط دقیقاً روی مختصات دنیای بازی
        shapeRenderer.setProjectionMatrix(camera.combined);

        // فعال کردن حالت محو (Blend) در صورت نیاز به رنگ‌های نیمه‌شفاف
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        // ۱. هیت‌باکس شوالیه (سبز)
        shapeRenderer.setColor(Color.GREEN);
        Rectangle knightBox = knight.getKnightHitBox();
        shapeRenderer.rect(knightBox.x, knightBox.y, knightBox.width, knightBox.height);

        // ۲. هیت‌باکس حمله شوالیه (زرد)
        if (knight.getActionState() == com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState.ATTACK) {
            shapeRenderer.setColor(Color.YELLOW);
            float attackRange = 80f; // همان بردی که در CollisionService دارید
            float attackX = (knight.getDirection() == com.workshop.models.gameModels.entities.livings.enums.Direction.RIGHT) ?
                knightBox.x + 30 : knightBox.x - attackRange;
            shapeRenderer.rect(attackX, knightBox.y, attackRange, 40);
        }

        // ۳. هیت‌باکس دشمنان عادی (قرمز)
        shapeRenderer.setColor(Color.RED);
        for (Enemy enemy : room.getActiveEnemies()) {
            if (enemy.getState() != EnemyState.DEAD) {
                Rectangle eBox = enemy.getEnemyHitBox();
                shapeRenderer.rect(eBox.x, eBox.y, eBox.width, eBox.height);
            }
        }

        // ۴. هیت‌باکس باس‌فایت (بنفش)
        FalseKnight boss = room.getFalseKnight();
        if (boss != null && boss.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            shapeRenderer.setColor(Color.PURPLE);
            Rectangle bossBody = boss.getBodyHitBox();
            shapeRenderer.rect(bossBody.x, bossBody.y, bossBody.width, bossBody.height);

            Rectangle mace = boss.getMaceHitBox();
            if (mace != null) {
                shapeRenderer.rect(mace.x, mace.y, mace.width, mace.height);
            }
        }

        // ۵. هیت‌باکس پرتابه‌ها (آبی فیروزه‌ای)
        shapeRenderer.setColor(Color.CYAN);
        for (Projectile proj : room.getActiveProjectiles()) {
            if (proj.isActive()) {
                Rectangle pBox = proj.getHitbox();
                shapeRenderer.rect(pBox.x, pBox.y, pBox.width, pBox.height);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
}
