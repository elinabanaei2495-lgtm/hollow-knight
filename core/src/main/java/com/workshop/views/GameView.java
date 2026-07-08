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
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.eventManagers.EventListener;
import com.workshop.services.eventManagers.EventManager;
import com.workshop.services.FontManager;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.FalseKnightAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.ZoteAnimator;
import com.workshop.views.animationManager.SlashEffectAnimator;
import com.workshop.views.animationManager.LaserEffectAnimator;
import com.workshop.views.animationManager.ProjectileAnimator;
import com.workshop.views.animationManager.enums.*;

import java.util.HashMap;
import java.util.Map;

public class GameView implements EventListener {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private final OrthographicCamera uiCamera;
    private float visualSoul = 0f;
    private static final float SOUL_TEXTURE_TOP_PADDING = 0.22f;
    private Texture fullMaskTex;
    private Texture emptyMaskTex;
    private Texture fullSoulTex;
    private Texture emptySoulTex;

    private BitmapFont font;
    private GlyphLayout glyphLayout;
    private String popupMessage = "";
    private float popupTimer = 0f;
    private final float POPUP_DURATION = 3f;
    private float popupAlpha = 0f;
    private boolean popupInstant = false;

    // ملزومات نمایش دیالوگ زوت: متن خط فعلی، تایمر تایپ حرف به حرف و فعال بودن جعبه
    private static final float ZOTE_LETTERS_PER_SECOND = 30f;
    private String zoteDialogueLine = "";
    private float zoteVisibleLetters = 0f;
    private boolean zoteDialogueActive = false;

    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap currentActiveMap;

    private final KnightAnimator knightAnimator;
    private final ZoteAnimator zoteAnimator;
    private final SlashEffectAnimator slashEffectAnimator;
    private final FalseKnightAnimator falseKnightAnimator;
    private final ProjectileAnimator projectileAnimator;
    private final LaserEffectAnimator laserEffectAnimator;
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
        EventManager.getInstance().addListener(EventType.ZOTE_DIALOGUE_LINE_CHANGED, this);
        EventManager.getInstance().addListener(EventType.ZOTE_DIALOGUE_ENDED, this);

        falseKnightAnimator = new FalseKnightAnimator();
        knightAnimator = new KnightAnimator();
        zoteAnimator = new ZoteAnimator();
        slashEffectAnimator = new SlashEffectAnimator();
        projectileAnimator = new ProjectileAnimator();
        laserEffectAnimator = new LaserEffectAnimator();
    }

    @Override
    public void onNotify(EventType eventType, Object data) {
        switch (eventType) {
            case SHOW_MESSAGE_POPUP:
                // پیام‌های معمولی (مثل هشدار در) فوری نمایش داده می‌شوند
                showPopup((String) data, true);
                break;
            case ACHIEVEMENT_UNLOCKED:
                // achievement ها با fade-in آرام نمایش داده می‌شوند
                AchievementType achievement = (AchievementType) data;
                showPopup("Achievement Unlocked:\n" + achievement.title, false);
                break;
            case ZOTE_DIALOGUE_LINE_CHANGED:
                // شروع تایپ حرف به حرف خط جدید دیالوگ از اول
                zoteDialogueLine = (String) data;
                zoteVisibleLetters = 0f;
                zoteDialogueActive = true;
                break;
            case ZOTE_DIALOGUE_ENDED:
                zoteDialogueActive = false;
                break;
            default:
                break;
        }
    }

    private void showPopup(String message, boolean instant) {
        popupMessage = message;
        popupTimer = POPUP_DURATION;
        popupInstant = instant;
        popupAlpha = instant ? 1f : 0f;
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

        renderUI(knight, delta);
        renderZoteDialogue(delta);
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

        // زوت بر اساس استیت خودش (IDLE یا TALK) انیمیشن مناسب می‌گیرد
        if (room.getZote() != null) {
            zoteAnimator.render(batch, room.getZote(), delta);
        }

        knightAnimator.render(batch, knight, delta);
        slashEffectAnimator.render(batch, knight, delta);

        for (Projectile proj : room.getActiveProjectiles()) {
            if (proj.isActive()) {
                projectileAnimator.render(batch, proj, delta);
            }
        }

        batch.end();

        renderGuardianLasers(room, delta);
    }

    private void renderGuardianLasers(Room room, float delta) {
        boolean anyAiming = false;
        boolean anyFiring = false;

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!(enemy instanceof GuardianCrystal)) continue;
            GuardianCrystal gc = (GuardianCrystal) enemy;
            if (gc.getLaserHitBox().width <= 0) continue;

            if (gc.isAiming()) anyAiming = true;
            if (gc.isFiring()) anyFiring = true;
        }

        if (anyAiming) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1f, 0.3f, 0.4f, 0.35f);

            for (Enemy enemy : room.getActiveEnemies()) {
                if (!(enemy instanceof GuardianCrystal)) continue;
                GuardianCrystal gc = (GuardianCrystal) enemy;
                if (!gc.isAiming() || gc.getLaserHitBox().width <= 0) continue;

                Rectangle laser = gc.getLaserHitBox();
                shapeRenderer.rect(laser.x, laser.y, laser.width, laser.height);
            }

            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        if (anyFiring) {
            batch.setProjectionMatrix(camera.combined);
            batch.begin();

            for (Enemy enemy : room.getActiveEnemies()) {
                if (!(enemy instanceof GuardianCrystal)) continue;
                GuardianCrystal gc = (GuardianCrystal) enemy;
                if (!gc.isFiring() || gc.getLaserHitBox().width <= 0) continue;

                laserEffectAnimator.render(batch, gc.getLaserHitBox(), gc.isFacingRight(), delta);
            }

            batch.end();
        }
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
        float visibleFraction = percent * (1f - SOUL_TEXTURE_TOP_PADDING);

        if (visibleFraction > 0f) {
            int texWidth = fullSoulTex.getWidth();
            int texHeight = fullSoulTex.getHeight();

            int srcHeight = (int) (texHeight * visibleFraction);
            int srcY = texHeight - srcHeight;

            float drawHeight = 120f * visibleFraction;

            batch.draw(fullSoulTex, soulX, soulY, 140, drawHeight, 0, srcY, texWidth, srcHeight, false, false);
        }

        if (popupTimer > 0) {
            popupTimer -= delta;

            if (popupInstant) {
                // پیام فوری: فقط fade-out در لحظات آخر
                if (popupTimer < 0.5f) {
                    popupAlpha -= delta * 2f;
                } else {
                    popupAlpha = 1f;
                }
            } else {
                // achievement: fade-in آرام در ابتدا و fade-out در انتها
                if (popupTimer > POPUP_DURATION - 0.5f) {
                    popupAlpha += delta * 2f;
                } else if (popupTimer < 0.5f) {
                    popupAlpha -= delta * 2f;
                } else {
                    popupAlpha = 1f;
                }
            }

            popupAlpha = MathUtils.clamp(popupAlpha, 0f, 1f);

            font.setColor(new Color(1f, 1f, 1f, popupAlpha));

            glyphLayout.setText(font, popupMessage, font.getColor(), 0, Align.center, false);

            float textX = uiCamera.viewportWidth / 2f;
            float textY = (uiCamera.viewportHeight) - 80f;

            font.draw(batch, glyphLayout, textX, textY);
        }

        batch.end();
    }

    /** جعبه دیالوگ زوت: متن حرف به حرف تایپ می‌شود و با Enter ورق می‌خورد */
    private void renderZoteDialogue(float delta) {
        if (!zoteDialogueActive) return;

        zoteVisibleLetters = Math.min(zoteDialogueLine.length(), zoteVisibleLetters + ZOTE_LETTERS_PER_SECOND * delta);
        String visibleText = zoteDialogueLine.substring(0, (int) zoteVisibleLetters);

        float boxWidth = uiCamera.viewportWidth * 0.7f;
        float boxHeight = 200f;
        float boxX = (uiCamera.viewportWidth - boxWidth) / 2f;
        float boxY = 60f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // پس‌زمینه نیمه‌شفاف جعبه دیالوگ
        shapeRenderer.setColor(0f, 0f, 0f, 0.75f);
        shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        font.setColor(Color.WHITE);
        glyphLayout.setText(font, "Zote: " + visibleText, Color.WHITE, boxWidth - 80f, Align.left, true);
        font.draw(batch, glyphLayout, boxX + 40f, boxY + boxHeight - 40f);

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
        zoteAnimator.dispose();
        slashEffectAnimator.dispose();
        projectileAnimator.dispose();
        laserEffectAnimator.dispose();
    }
}
